package de.babilon;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Gobi-Effekt: Alle Lebewesen in der Naehe tanzen (huepfen, drehen sich, winken). */
public final class BabilonDance {
    private static final int DURATION = 400; // 20 Sekunden
    private static final double RADIUS = 48.0;
    private static final List<Dance> ACTIVE = new ArrayList<>();

    private BabilonDance() {}

    public static void start(ServerWorld world, Vec3d center) {
        ACTIVE.add(new Dance(world, center));
        for (ServerPlayerEntity p : world.getPlayers()) {
            if (p.squaredDistanceTo(center) <= RADIUS * RADIUS) {
                p.sendMessage(Text.literal("GOBI! Alle tanzen!").formatted(Formatting.GOLD, Formatting.BOLD), true);
            }
        }
    }

    public static void tick(ServerWorld world) {
        if (ACTIVE.isEmpty()) {
            return;
        }
        Iterator<Dance> it = ACTIVE.iterator();
        while (it.hasNext()) {
            Dance dance = it.next();
            if (dance.world != world) {
                continue;
            }
            dance.age++;
            dance.tick();
            if (dance.age >= DURATION) {
                it.remove();
            }
        }
    }

    private static final class Dance {
        final ServerWorld world;
        final Vec3d center;
        int age = 0;

        Dance(ServerWorld world, Vec3d center) {
            this.world = world;
            this.center = center;
        }

        void tick() {
            Box box = new Box(center, center).expand(RADIUS);
            List<LivingEntity> list = world.getEntitiesByClass(LivingEntity.class, box,
                    e -> e.isAlive() && !(e instanceof ArmorStandEntity));
            boolean beat = age % 10 == 0;

            for (LivingEntity e : list) {
                if (e instanceof MobEntity mob) {
                    float yaw = mob.getYaw() + 24.0f;
                    mob.getNavigation().stop();
                    mob.setYaw(yaw);
                    mob.setBodyYaw(yaw);
                    mob.setHeadYaw(yaw);
                }
                if (beat) {
                    if (e.isOnGround()) {
                        e.addVelocity(0.0, 0.38, 0.0);
                        e.velocityModified = true;
                    }
                    e.swingHand(Hand.MAIN_HAND);
                    world.spawnParticles(ParticleTypes.NOTE, e.getX(), e.getBodyY(1.2), e.getZ(), 1, 0.3, 0.2, 0.3, 1.0);
                }
            }
            if (age % 20 == 0) {
                BlockPos pos = BlockPos.ofFloored(center);
                world.playSound(null, pos, SoundEvents.ENTITY_VILLAGER_CELEBRATE, SoundCategory.NEUTRAL, 1.5f, 1.0f);
                world.playSound(null, pos, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.NEUTRAL, 1.0f, 0.8f + (age % 40) / 80f);
            }
        }
    }
}
