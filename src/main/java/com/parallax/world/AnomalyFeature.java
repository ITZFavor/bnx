package com.parallax.world;

import com.mojang.serialization.Codec;
import com.parallax.ModBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

/**
 * Surface anomalies. Everything stays within ~14 blocks of the origin (worldgen region limit).
 *  - Closet:    a tiny shed whose back wall is a door into a vast interior
 *  - Doorway:   a freestanding frame in the middle of nowhere
 *  - Island:    a chunk of terrain floating high in the air (sometimes with a drift door on top)
 *  - Echo arches: seven identical arches in a row. One of them is very slightly different.
 *  - Drift doorway: a freestanding frame that leads somewhere far away
 * Any of them may have the Tall Figure standing nearby, watching.
 */
public class AnomalyFeature extends Feature<DefaultFeatureConfig> {
    private static final BlockState SAND = Blocks.SMOOTH_SANDSTONE.getDefaultState();
    private static final BlockState FRAME = Blocks.QUARTZ_PILLAR.getDefaultState();
    private static final BlockState AIR = Blocks.AIR.getDefaultState();
    private static final BlockState BRICKS = Blocks.STONE_BRICKS.getDefaultState();
    private static final BlockState CRACKED = Blocks.CRACKED_STONE_BRICKS.getDefaultState();

    public AnomalyFeature(Codec<DefaultFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> ctx) {
        StructureWorldAccess w = ctx.getWorld();
        BlockPos o = ctx.getOrigin();
        Random r = ctx.getRandom();

        BlockState below = w.getBlockState(o.down());
        if (below.isAir() || !w.getFluidState(o.down()).isEmpty()
                || below.isIn(BlockTags.LEAVES) || below.isIn(BlockTags.LOGS)) return false;

        Placer b = new Placer(w);
        int roll = r.nextInt(100);
        if (roll < 38) closet(b, o);
        else if (roll < 52) doorway(b, o, ModBlocks.THRESHOLD);
        else if (roll < 70) island(b, o, r);
        else if (roll < 88) arches(b, o, r);
        else doorway(b, o, ModBlocks.DRIFT_DOOR);

        if (r.nextInt(100) < 35) {
            int fx = o.getX() + (r.nextBoolean() ? 10 : -10);
            int fz = o.getZ() + r.nextInt(7) - 3;
            int fy = w.getTopY(Heightmap.Type.WORLD_SURFACE_WG, fx, fz);
            if (w.getFluidState(new BlockPos(fx, fy - 1, fz)).isEmpty()) {
                Interiors.spawnFigure(w, fx + 0.5, fy, fz + 0.5, r.nextInt(360));
            }
        }
        return true;
    }

    private void foundation(Placer b, int x, int y, int z, BlockState s) {
        for (int d = 1; d <= 8; d++) {
            BlockPos p = new BlockPos(x, y - d, z);
            BlockState cur = b.world.getBlockState(p);
            if (cur.isAir() || cur.isReplaceable() || !b.world.getFluidState(p).isEmpty()) b.set(x, y - d, z, s);
            else break;
        }
    }

    /** 3x3x3 closet. Back wall is a door. Inside is a hall 100x bigger than the shed. */
    private void closet(Placer b, BlockPos o) {
        int x = o.getX(), y = o.getY(), z = o.getZ();
        b.box(x - 2, y, z, x + 2, y + 3, z + 3, SAND);
        b.box(x - 1, y, z + 1, x + 1, y + 2, z + 3, AIR);
        b.box(x - 2, y - 1, z, x + 2, y - 1, z + 3, Blocks.SMOOTH_SANDSTONE.getDefaultState());
        for (int dx = -2; dx <= 2; dx++)
            for (int dz = 0; dz <= 3; dz++) foundation(b, x + dx, y - 1, z + dz, SAND);
        b.door(ModBlocks.THRESHOLD, x, y, z, Direction.Axis.X, FRAME);
    }

    /** A door frame standing alone in the world. */
    private void doorway(Placer b, BlockPos o, net.minecraft.block.Block pane) {
        int x = o.getX(), y = o.getY(), z = o.getZ();
        b.box(x - 1, y, z - 1, x + 1, y + 3, z + 2, AIR);
        for (int dx = -1; dx <= 1; dx++) foundation(b, x + dx, y, z, SAND);
        b.door(pane, x, y, z, Direction.Axis.X, FRAME);
    }

    private void island(Placer b, BlockPos o, Random r) {
        int x0 = o.getX(), z0 = o.getZ();
        int by = Math.min(o.getY() + 22 + r.nextInt(8), b.world.getTopY() - 14);
        int rad = 5 + r.nextInt(3);
        BlockState grass = Blocks.GRASS_BLOCK.getDefaultState();
        BlockState dirt = Blocks.DIRT.getDefaultState();
        BlockState stone = Blocks.STONE.getDefaultState();
        for (int dx = -rad; dx <= rad; dx++) {
            for (int dz = -rad; dz <= rad; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > rad + 0.3) continue;
                int depth = (int) Math.round((rad - d) * 1.4 + r.nextInt(2));
                b.set(x0 + dx, by, z0 + dz, grass);
                for (int k = 1; k <= depth; k++) b.set(x0 + dx, by - k, z0 + dz, k <= 2 ? dirt : stone);
                if (d > 1.5 && r.nextInt(10) == 0) b.set(x0 + dx, by + 1, z0 + dz, Blocks.SHORT_GRASS.getDefaultState());
            }
        }
        if (r.nextInt(100) < 50) {
            net.minecraft.block.Block pane = r.nextBoolean() ? ModBlocks.THRESHOLD : ModBlocks.DRIFT_DOOR;
            b.door(pane, x0, by + 1, z0, Direction.Axis.X, FRAME);
        }
    }

    private void arches(Placer b, BlockPos o, Random r) {
        int x = o.getX(), y = o.getY(), z = o.getZ();
        int odd = r.nextInt(7);
        for (int i = 0; i < 7; i++) {
            int az = z - 12 + i * 4;
            b.box(x - 2, y, az, x + 2, y + 5, az, AIR);
            for (int side : new int[]{-2, 2}) {
                foundation(b, x + side, y, az, BRICKS);
                b.box(x + side, y, az, x + side, y + 3, az, BRICKS);
            }
            b.box(x - 2, y + 4, az, x + 2, y + 4, az, BRICKS);
            if (i == odd) b.set(x - 2 + r.nextInt(5), y + 4, az, CRACKED); // the one that's different
        }
    }
}
