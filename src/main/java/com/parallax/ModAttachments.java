package com.parallax;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.util.math.BlockPos;

/** Per-player persistent data: where the player's current interior starts, and where they came from. */
public final class ModAttachments {
    public static final AttachmentType<BlockPos> ORIGIN =
            AttachmentRegistry.createPersistent(ParallaxMod.id("origin"), BlockPos.CODEC);
    public static final AttachmentType<BlockPos> RETURN =
            AttachmentRegistry.createPersistent(ParallaxMod.id("return"), BlockPos.CODEC);

    public static void init() {}
    private ModAttachments() {}
}
