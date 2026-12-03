package com.parallax.world;

import com.parallax.ModBlocks;
import com.parallax.ModEntities;
import com.parallax.entity.VoidFigureEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.ServerWorldAccess;

/**
 * Builds the pocket rooms. Each room is anchored at (ox, 64, oz): the return door sits exactly there,
 * and the room extends toward +Z. The room type and everything else is derived from (ox, oz) alone,
 * so nothing needs to be saved.
 */
public final class Interiors {
    public enum Type { HALL, CORRIDOR, POOL }

    public static final int FLOOR_Y = 64;

    private static final BlockState AIR = Blocks.AIR.getDefaultState();
    private static final BlockState WALL = Blocks.SMOOTH_SANDSTONE.getDefaultState();
    private static final BlockState FLOOR = Blocks.LIGHT_GRAY_WOOL.getDefaultState();
    private static final BlockState CEIL = Blocks.SMOOTH_QUARTZ.getDefaultState();
    private static final BlockState LIGHT = Blocks.SEA_LANTERN.getDefaultState();
    private static final BlockState TILE = Blocks.SMOOTH_QUARTZ.getDefaultState();
    private static final BlockState WATER = Blocks.WATER.getDefaultState();
    private static final BlockState QUARTZ_PILLAR = Blocks.QUARTZ_PILLAR.getDefaultState();
    private static final BlockState FRAME = Blocks.QUARTZ_PILLAR.getDefaultState();

    public static long mix(long z) {
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    private static long key(int ox, int oz) {
        return ((long) ox * 341873128712L) ^ ((long) oz * 132897987541L);
    }

    public static Type typeFor(int ox, int oz) {
        return Type.values()[Math.floorMod(mix(key(ox, oz)), Type.values().length)];
    }

    public static void ensureBuilt(ServerWorld world, int ox, int oz) {
        if (world.getBlockState(new BlockPos(ox, FLOOR_Y, oz)).isOf(ModBlocks.THRESHOLD)) return;
        Placer b = new Placer(world);
        Type type = typeFor(ox, oz);
        switch (type) {
            case HALL -> hall(b, ox, oz);
            case CORRIDOR -> corridor(b, ox, oz);
            case POOL -> pool(b, ox, oz);
        }
        // About half of all interiors contain the Figure, always far from the entrance.
        if (Math.floorMod(mix(key(ox, oz) + 99), 100) < 55) {
            double depth = switch (type) { case HALL -> 27.5; case CORRIDOR -> 34.5; case POOL -> 22.5; };
            spawnFigure(world, ox + 0.5, FLOOR_Y, oz + depth, 180f);
        }
    }

    public static void spawnFigure(ServerWorldAccess world, double x, double y, double z, float yaw) {
        VoidFigureEntity e = ModEntities.VOID_FIGURE.create(world.toServerWorld());
        if (e == null) return;
        e.refreshPositionAndAngles(x, y, z, yaw, 0f);
        e.setHeadYaw(yaw);
        e.setBodyYaw(yaw);
        world.spawnEntityAndPassengers(e);
    }

    /** A hall far bigger than any building that could have led to it. Three exits lead elsewhere. */
    private static void hall(Placer b, int ox, int oz) {
        b.box(ox - 17, 62, oz - 1, ox + 17, 71, oz + 32, WALL);
        b.box(ox - 15, 64, oz + 1, ox + 15, 69, oz + 30, AIR);
        b.box(ox - 15, 63, oz + 1, ox + 15, 63, oz + 30, FLOOR);
        b.box(ox - 15, 70, oz + 1, ox + 15, 70, oz + 30, CEIL);
        for (int x : new int[]{-12, -6, 0, 6, 12})
            for (int z : new int[]{3, 9, 15, 21, 27})
                b.box(ox + x - 1, 70, oz + z - 1, ox + x + 1, 70, oz + z + 1, LIGHT);
        for (int x : new int[]{-12, -6, 6, 12})
            for (int z : new int[]{6, 12, 18, 24})
                b.box(ox + x, 64, oz + z, ox + x, 69, oz + z, WALL);
        b.door(ModBlocks.THRESHOLD, ox, FLOOR_Y, oz, Direction.Axis.X, FRAME);
        b.door(ModBlocks.DRIFT_DOOR, ox - 8, FLOOR_Y, oz + 31, Direction.Axis.X, FRAME);
        b.door(ModBlocks.DRIFT_DOOR, ox + 8, FLOOR_Y, oz + 31, Direction.Axis.X, FRAME);
        b.door(ModBlocks.DRIFT_DOOR, ox + 16, FLOOR_Y, oz + 15, Direction.Axis.Z, FRAME);
    }

    /**
     * A corridor that repeats every 16 blocks. Only 56 blocks are built, but {@link InteriorTicker}
     * quietly slides you back 16 blocks whenever you get far enough, so it never ends.
     */
    private static void corridor(Placer b, int ox, int oz) {
        b.box(ox - 4, 62, oz - 1, ox + 4, 70, oz + 58, WALL);
        b.box(ox - 2, 64, oz + 1, ox + 2, 68, oz + 56, AIR);
        b.box(ox - 2, 63, oz + 1, ox + 2, 63, oz + 56, FLOOR);
        b.box(ox - 2, 69, oz + 1, ox + 2, 69, oz + 56, CEIL);
        for (int rel = 1; rel <= 56; rel++) {
            int m = (rel - 1) % 16;
            if (m == 3 || m == 11) b.box(ox - 1, 69, oz + rel, ox + 1, 69, oz + rel, LIGHT);
            if (m == 8) b.box(ox - 3, 64, oz + rel, ox - 3, 65, oz + rel, AIR); // a pointless little alcove
        }
        b.door(ModBlocks.THRESHOLD, ox, FLOOR_Y, oz, Direction.Axis.X, FRAME);
    }

    /** Tiled, silent, waist-deep. One drift door at the far end. */
    private static void pool(Placer b, int ox, int oz) {
        b.box(ox - 14, 60, oz - 1, ox + 14, 70, oz + 26, TILE);
        b.box(ox - 12, 64, oz + 1, ox + 12, 68, oz + 24, AIR);
        b.box(ox - 8, 62, oz + 6, ox + 8, 63, oz + 19, WATER);
        for (int x : new int[]{-8, 0, 8})
            for (int z : new int[]{4, 12, 20})
                b.box(ox + x - 1, 69, oz + z - 1, ox + x + 1, 69, oz + z + 1, LIGHT);
        for (int x : new int[]{-4, 4})
            for (int z : new int[]{9, 16})
                b.box(ox + x, 62, oz + z, ox + x, 68, oz + z, QUARTZ_PILLAR);
        b.door(ModBlocks.THRESHOLD, ox, FLOOR_Y, oz, Direction.Axis.X, FRAME);
        b.door(ModBlocks.DRIFT_DOOR, ox, FLOOR_Y, oz + 25, Direction.Axis.X, FRAME);
    }

    private Interiors() {}
}
