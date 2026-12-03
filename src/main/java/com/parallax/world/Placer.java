package com.parallax.world;

import com.parallax.block.DoorPaneBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;

/** Tiny block-placing helper that works for both worldgen regions and live worlds. */
public final class Placer {
    private static final int FLAGS = Block.NOTIFY_LISTENERS | Block.FORCE_STATE;
    public final WorldAccess world;
    private final BlockPos.Mutable m = new BlockPos.Mutable();

    public Placer(WorldAccess world) {
        this.world = world;
    }

    public void set(int x, int y, int z, BlockState s) {
        world.setBlockState(m.set(x, y, z), s, FLAGS);
    }

    public void box(int x1, int y1, int z1, int x2, int y2, int z2, BlockState s) {
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++)
            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++)
                for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++)
                    set(x, y, z, s);
    }

    /** A 1-wide, 2-tall pane with a 3-tall frame around it. (x,y,z) is the lower pane block. */
    public void door(Block pane, int x, int y, int z, Direction.Axis axis, BlockState frame) {
        BlockState s = pane.getDefaultState().with(DoorPaneBlock.AXIS, axis);
        int dx = axis == Direction.Axis.X ? 1 : 0;
        int dz = axis == Direction.Axis.Z ? 1 : 0;
        for (int i = 0; i < 3; i++) {
            set(x - dx, y + i, z - dz, frame);
            set(x + dx, y + i, z + dz, frame);
        }
        set(x, y + 2, z, frame);
        set(x, y, z, s);
        set(x, y + 1, z, s);
    }
}
