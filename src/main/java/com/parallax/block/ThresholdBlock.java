package com.parallax.block;

import com.mojang.serialization.MapCodec;
import com.parallax.world.Teleports;
import net.minecraft.block.Block;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class ThresholdBlock extends DoorPaneBlock {
    public static final MapCodec<ThresholdBlock> CODEC = createCodec(ThresholdBlock::new);

    public ThresholdBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected MapCodec<? extends Block> getCodec() {
        return CODEC;
    }

    @Override
    protected void activate(ServerPlayerEntity player, ServerWorld world, BlockPos pos) {
        Teleports.useThreshold(player, world, pos);
    }
}
