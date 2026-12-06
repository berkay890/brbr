package de.babilon;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SignText;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.registry.tag.StructureTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Heightmap;
import net.minecraft.world.gen.structure.StructureStart;

/**
 * Baut in jedem Dorf (einmal) den "Babilon Inversion Shop" mit Ingo darin,
 * ca. 20 Bloecke vom Dorfzentrum entfernt.
 */
public final class InversionShopBuilder {
    /** Abstand vom Dorfzentrum. Hier kannst du "ca. 20 Bloecke" aendern. */
    private static final int DISTANCE = 20;

    private static final int W = 11; // Breite (x)
    private static final int D = 9;  // Tiefe (z)

    private InversionShopBuilder() {}

    public static void tick(ServerWorld world) {
        if (world.getTime() % 100 != 0) {
            return;
        }
        for (ServerPlayerEntity player : world.getPlayers()) {
            StructureStart village = world.getStructureAccessor()
                    .getStructureContaining(player.getBlockPos(), StructureTags.VILLAGE);
            if (!village.hasChildren()) {
                continue;
            }
            InversionState state = InversionState.get(world);
            long key = village.getPos().toLong();
            if (state.has(key)) {
                continue;
            }
            BlockBox box = village.getBoundingBox();
            BlockPos c = box.getCenter();

            int[][] offsets = {{-DISTANCE, 0}, {DISTANCE, 0}, {0, -DISTANCE}, {0, DISTANCE}};
            boolean built = false;
            boolean waitingForChunks = false;
            for (int[] off : offsets) {
                int ox = c.getX() + off[0] - W / 2;
                int oz = c.getZ() + off[1] - D / 2;
                if (!chunksLoaded(world, ox, oz)) {
                    waitingForChunks = true;
                    continue;
                }
                int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ox + W / 2, oz + D / 2);
                BlockPos origin = new BlockPos(ox, y, oz);
                if (!world.getFluidState(origin.down()).isEmpty()) {
                    continue; // Wasser: andere Seite probieren
                }
                build(world, origin);
                built = true;
                break;
            }
            if (built) {
                state.add(key);
                player.sendMessage(Text.literal("Babilon Inversion Shop gebaut bei X " + c.getX() + " Z " + c.getZ()
                        + " (ca. " + DISTANCE + " Bloecke vom Dorfzentrum)"), false);
            } else if (!waitingForChunks) {
                state.add(key); // nirgends Platz (nur Wasser): nicht endlos neu versuchen
            }
        }
    }

    private static boolean chunksLoaded(ServerWorld world, int x, int z) {
        for (int cx = (x - 2) >> 4; cx <= (x + W + 2) >> 4; cx++) {
            for (int cz = (z - 2) >> 4; cz <= (z + D + 2) >> 4; cz++) {
                if (!world.isChunkLoaded(cx, cz)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static void set(ServerWorld w, BlockPos o, int x, int y, int z, Block block) {
        set(w, o, x, y, z, block.getDefaultState());
    }

    private static void set(ServerWorld w, BlockPos o, int x, int y, int z, BlockState state) {
        w.setBlockState(o.add(x, y, z), state);
    }

    /** origin = Ecke (x=0,z=0) auf Bodenhoehe. Eingang liegt bei z = 0 (Norden). */
    private static void build(ServerWorld w, BlockPos o) {
        // 1) Platz freiraeumen + Fundament auffuellen
        for (int x = -1; x <= W; x++) {
            for (int z = -1; z <= D; z++) {
                for (int y = 0; y <= 8; y++) {
                    set(w, o, x, y, z, Blocks.AIR);
                }
                for (int y = -1; y >= -6; y--) {
                    BlockState s = w.getBlockState(o.add(x, y, z));
                    if (s.isAir() || s.isReplaceable() || !s.getFluidState().isEmpty()) {
                        set(w, o, x, y, z, y == -1 ? Blocks.DIRT : Blocks.STONE);
                    }
                }
            }
        }
        // 2) Boden
        for (int x = 0; x < W; x++) {
            for (int z = 0; z < D; z++) {
                set(w, o, x, 0, z, (x + z) % 2 == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS);
            }
        }
        // 3) Waende (Y 1..4), Ecken als Baumstamm
        for (int y = 1; y <= 4; y++) {
            for (int x = 0; x < W; x++) {
                set(w, o, x, y, 0, Blocks.PURPLE_TERRACOTTA);
                set(w, o, x, y, D - 1, Blocks.PURPLE_TERRACOTTA);
            }
            for (int z = 0; z < D; z++) {
                set(w, o, 0, y, z, Blocks.PURPLE_TERRACOTTA);
                set(w, o, W - 1, y, z, Blocks.PURPLE_TERRACOTTA);
            }
            set(w, o, 0, y, 0, Blocks.STRIPPED_DARK_OAK_LOG);
            set(w, o, W - 1, y, 0, Blocks.STRIPPED_DARK_OAK_LOG);
            set(w, o, 0, y, D - 1, Blocks.STRIPPED_DARK_OAK_LOG);
            set(w, o, W - 1, y, D - 1, Blocks.STRIPPED_DARK_OAK_LOG);
        }
        // 4) Fenster
        for (int x : new int[]{2, 8}) {
            set(w, o, x, 2, 0, Blocks.GLASS_PANE);
            set(w, o, x, 2, D - 1, Blocks.GLASS_PANE);
        }
        for (int z : new int[]{3, 5}) {
            set(w, o, 0, 2, z, Blocks.GLASS_PANE);
            set(w, o, W - 1, 2, z, Blocks.GLASS_PANE);
        }
        // 5) Dach (gestuft)
        for (int x = -1; x <= W; x++) {
            for (int z = -1; z <= D; z++) {
                set(w, o, x, 5, z, Blocks.DARK_OAK_PLANKS);
            }
        }
        for (int x = 1; x < W - 1; x++) {
            for (int z = 1; z < D - 1; z++) {
                set(w, o, x, 6, z, Blocks.DARK_OAK_SLAB);
            }
        }
        // 6) Tuer (Mitte der Nordwand)
        int doorX = W / 2;
        BlockState doorLower = Blocks.DARK_OAK_DOOR.getDefaultState()
                .with(DoorBlock.FACING, Direction.NORTH).with(DoorBlock.HALF, DoubleBlockHalf.LOWER);
        BlockState doorUpper = Blocks.DARK_OAK_DOOR.getDefaultState()
                .with(DoorBlock.FACING, Direction.NORTH).with(DoorBlock.HALF, DoubleBlockHalf.UPPER);
        set(w, o, doorX, 1, 0, doorLower);
        set(w, o, doorX, 2, 0, doorUpper);
        // 7) Theke, Deko, Licht
        for (int x = 3; x <= 7; x++) {
            set(w, o, x, 1, 4, Blocks.STRIPPED_DARK_OAK_LOG);
        }
        set(w, o, 3, 2, 4, Blocks.EMERALD_BLOCK);
        set(w, o, 7, 2, 4, Blocks.AMETHYST_BLOCK);
        set(w, o, 5, 2, 4, Blocks.LANTERN);
        for (int x = 1; x <= 3; x++) {
            set(w, o, x, 1, D - 2, Blocks.BOOKSHELF);
            set(w, o, x, 2, D - 2, Blocks.BOOKSHELF);
        }
        set(w, o, W - 2, 1, D - 2, Blocks.CRAFTING_TABLE);
        BlockState hanging = Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true);
        set(w, o, 3, 4, 2, hanging);
        set(w, o, 7, 4, 2, hanging);
        set(w, o, 5, 4, 6, hanging);
        // 8) Schild ueber der Tuer (aussen)
        sign(w, o.add(doorX, 3, -1), "BABILON", "Inversion Shop", "Raid-Tickets");
        // 9) Ingo hinter die Theke
        IngoEntity ingo = null;
        var made = BabilonExtras.INGO.create(w);
        if (made instanceof IngoEntity i) {
            ingo = i;
        }
        if (ingo != null) {
            BlockPos p = o.add(W / 2, 1, 6);
            ingo.refreshPositionAndAngles(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0f, 0f);
            ingo.setPersistent();
            ingo.setAiDisabled(true); // bleibt im Laden stehen
            w.spawnEntity(ingo);
        }
    }

    private static void sign(ServerWorld w, BlockPos pos, String l1, String l2, String l3) {
        w.setBlockState(pos, Blocks.DARK_OAK_WALL_SIGN.getDefaultState().with(WallSignBlock.FACING, Direction.NORTH));
        if (w.getBlockEntity(pos) instanceof SignBlockEntity sign) {
            SignText text = new SignText()
                    .withMessage(0, Text.literal(""))
                    .withMessage(1, Text.literal(l1))
                    .withMessage(2, Text.literal(l2))
                    .withMessage(3, Text.literal(l3))
                    .withColor(DyeColor.WHITE)
                    .withGlowing(true);
            sign.setText(text, true);
        }
    }
}
