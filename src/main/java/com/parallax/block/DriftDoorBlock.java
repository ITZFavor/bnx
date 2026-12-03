package com.parallax.block;

import com.mojang.serialization.MapCodec;
import com.parallax.world.Teleports;
import net.minecraft.block.Block;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class DriftDoorBlock extends DoorPaneBlock {
    public static final MapCodec<DriftDoorBlock> CODEC = createCodec(DriftDoorBlock::new);

    public DriftDoorBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected MapCodec<? extends Block> getCodec() {
        return CODEC;
    }

    @Override
    protected void activate(ServerPlayerEntity player, ServerWorld world, BlockPos pos) {
        Teleports.useDrift(player, world, pos);
    }
}
