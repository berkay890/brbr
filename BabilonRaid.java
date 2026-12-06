package de.babilon;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Der Raid "Babilon Inversion".
 * Welle 1: 4 Dieter mit Holzschwert
 * Welle 2: 4 Gabis mit Steinschwert
 * Welle 3: Ingo mit Diamantschwert und Babilodon-Ruestung
 * Belohnung: Ticket "Gobi".
 *
 * Hinweis: Der Raid-Zustand liegt nur im Speicher. Beim Neustart des Servers
 * wird ein laufender Raid abgebrochen.
 */
public final class BabilonRaid {
    private static final int WAVES = 3;
    private static final Map<UUID, Raid> RAIDS = new HashMap<>();

    private BabilonRaid() {}

    public static boolean start(ServerPlayerEntity player) {
        if (RAIDS.containsKey(player.getUuid())) {
            player.sendMessage(Text.literal("Du steckst schon in einem Raid!").formatted(Formatting.RED), true);
            return false;
        }
        Raid raid = new Raid(player);
        RAIDS.put(player.getUuid(), raid);
        player.getServerWorld().playSound(null, player.getBlockPos(), SoundEvents.ENTITY_WITHER_SPAWN,
                SoundCategory.HOSTILE, 0.6f, 1.4f);
        player.sendMessage(Text.literal("BABILON INVERSION! Der Raid beginnt gleich...").formatted(Formatting.DARK_PURPLE), false);
        return true;
    }

    public static void tick(ServerWorld world) {
        if (RAIDS.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, Raid>> it = RAIDS.entrySet().iterator();
        while (it.hasNext()) {
            Raid raid = it.next().getValue();
            if (raid.world != world) {
                continue;
            }
            if (raid.tick()) {
                raid.bar.clearPlayers();
                it.remove();
            }
        }
    }

    public static void clearAll() {
        for (Raid raid : RAIDS.values()) {
            raid.removeMobs();
            raid.bar.clearPlayers();
        }
        RAIDS.clear();
    }

    private static final class Raid {
        final ServerWorld world;
        final UUID playerId;
        final BlockPos center;
        final ServerBossBar bar;
        final List<UUID> mobs = new ArrayList<>();
        int wave = 0;
        int delay = 100; // 5 Sekunden bis zur ersten Welle
        int total = 1;

        Raid(ServerPlayerEntity player) {
            this.world = player.getServerWorld();
            this.playerId = player.getUuid();
            this.center = player.getBlockPos();
            this.bar = new ServerBossBar(Text.literal("Babilon Inversion"), BossBar.Color.PURPLE, BossBar.Style.NOTCHED_6);
            this.bar.setPercent(1.0f);
            this.bar.addPlayer(player);
        }

        /** @return true, wenn der Raid vorbei ist. */
        boolean tick() {
            ServerPlayerEntity player = world.getServer().getPlayerManager().getPlayer(playerId);
            if (player == null || player.getServerWorld() != world) {
                removeMobs();
                return true;
            }
            if (!player.isAlive()) {
                player.sendMessage(Text.literal("Der Raid hat dich besiegt!").formatted(Formatting.RED), false);
                removeMobs();
                return true;
            }
            if (player.squaredDistanceTo(center.getX() + 0.5, center.getY(), center.getZ() + 0.5) > 96.0 * 96.0) {
                player.sendMessage(Text.literal("Du bist vor dem Raid geflohen!").formatted(Formatting.RED), false);
                removeMobs();
                return true;
            }

            if (mobs.isEmpty()) {
                if (delay > 0) {
                    delay--;
                    return false;
                }
                wave++;
                if (wave > WAVES) {
                    victory(player);
                    return true;
                }
                spawnWave(player);
                return false;
            }

            // Lebende zaehlen
            mobs.removeIf(id -> {
                Entity e = world.getEntity(id);
                return e == null || !e.isAlive();
            });
            bar.setPercent(Math.max(0f, Math.min(1f, mobs.size() / (float) total)));

            if (mobs.isEmpty()) {
                if (wave < WAVES) {
                    player.sendMessage(Text.literal("Welle " + wave + " geschafft!").formatted(Formatting.GREEN), false);
                    world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0f, 1.0f);
                    delay = 80;
                } else {
                    delay = 0;
                }
            } else if (world.getTime() % 40 == 0) {
                for (UUID id : mobs) {
                    Entity e = world.getEntity(id);
                    if (e instanceof MobEntity mob && mob.getTarget() == null) {
                        mob.setTarget(player);
                    }
                }
            }
            return false;
        }

        void spawnWave(ServerPlayerEntity player) {
            EntityType<ShopkeeperEntity> type;
            int count;
            ItemStack weapon;
            switch (wave) {
                case 1 -> { type = BabilonExtras.RAID_DIETER; count = 4; weapon = new ItemStack(Items.WOODEN_SWORD); }
                case 2 -> { type = BabilonExtras.RAID_GABI; count = 4; weapon = new ItemStack(Items.STONE_SWORD); }
                default -> { type = BabilonExtras.INGO_BOSS; count = 1; weapon = new ItemStack(Items.DIAMOND_SWORD); }
            }
            boolean boss = wave == WAVES;

            mobs.clear();
            for (int i = 0; i < count; i++) {
                ShopkeeperEntity mob = type.create(world);
                if (mob == null) {
                    continue;
                }
                double angle = (Math.PI * 2.0 / count) * i + world.getRandom().nextDouble() * 0.6;
                double dist = boss ? 8.0 : 9.0 + world.getRandom().nextDouble() * 4.0;
                int x = (int) Math.floor(center.getX() + Math.cos(angle) * dist);
                int z = (int) Math.floor(center.getZ() + Math.sin(angle) * dist);
                BlockPos pos = findStandPos(x, z);

                mob.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5,
                        world.getRandom().nextFloat() * 360f, 0f);
                mob.equipStack(EquipmentSlot.MAINHAND, weapon.copy());
                mob.setEquipmentDropChance(EquipmentSlot.MAINHAND, 0f);
                if (boss) {
                    mob.equipStack(EquipmentSlot.HEAD, new ItemStack(BabilonExtras.BABILODON_HELMET));
                    mob.equipStack(EquipmentSlot.CHEST, new ItemStack(BabilonExtras.BABILODON_CHESTPLATE));
                    mob.equipStack(EquipmentSlot.LEGS, new ItemStack(BabilonExtras.BABILODON_LEGGINGS));
                    mob.equipStack(EquipmentSlot.FEET, new ItemStack(BabilonExtras.BABILODON_BOOTS));
                    for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                            EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                        mob.setEquipmentDropChance(slot, 0f);
                    }
                    mob.setCustomName(Text.literal("Ingo"));
                    mob.setCustomNameVisible(true);
                }
                mob.setPersistent();
                mob.addCommandTag("babilon_raid");
                mob.setTarget(player);
                world.spawnEntity(mob);
                mobs.add(mob.getUuid());
            }
            total = Math.max(1, mobs.size());

            String name = switch (wave) {
                case 1 -> "Welle 1/3: Dieters";
                case 2 -> "Welle 2/3: Gabis";
                default -> "Welle 3/3: INGO";
            };
            bar.setName(Text.literal("Babilon Inversion - " + name));
            bar.setPercent(1.0f);
            player.sendMessage(Text.literal(name + "!").formatted(Formatting.LIGHT_PURPLE), false);
            world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_ENDER_DRAGON_GROWL,
                    SoundCategory.HOSTILE, 0.5f, 1.2f);
        }

        /** Sucht in der Naehe der Raid-Mitte einen Boden mit 2 Bloecken Luft darueber. */
        BlockPos findStandPos(int x, int z) {
            for (int d = 0; d <= 10; d++) {
                for (int sign : new int[]{1, -1}) {
                    int y = center.getY() + d * sign;
                    BlockPos p = new BlockPos(x, y, z);
                    if (world.getBlockState(p).isAir() && world.getBlockState(p.up()).isAir()
                            && world.getBlockState(p.down()).isSolidBlock(world, p.down())) {
                        return p;
                    }
                }
            }
            return center; // Notfall: direkt neben dem Spieler
        }

        void victory(ServerPlayerEntity player) {
            ItemStack gobi = new ItemStack(BabilonExtras.GOBI);
            if (!player.getInventory().insertStack(gobi)) {
                player.dropItem(gobi, false);
            }
            world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0f, 0.8f);
            player.sendMessage(Text.literal("Raid geschafft! Du bekommst das Ticket \"Gobi\" - loes es ein und alle tanzen!")
                    .formatted(Formatting.GOLD), false);
        }

        void removeMobs() {
            for (UUID id : mobs) {
                Entity e = world.getEntity(id);
                if (e != null) {
                    e.discard();
                }
            }
            mobs.clear();
        }
    }
}
