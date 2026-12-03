package com.parallax.world;

import com.parallax.ModAttachments;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;

public final class InteriorTicker {
    public static void tick(ServerWorld world) {
        if (world.getRegistryKey() != Teleports.INTERIOR) return;
        for (ServerPlayerEntity p : world.getPlayers()) {
            BlockPos o = p.getAttached(ModAttachments.ORIGIN);
            if (o == null) continue;

            // Infinite corridor: slide the player back one period once they're deep enough.
            if (Interiors.typeFor(o.getX(), o.getZ()) == Interiors.Type.CORRIDOR) {
                double rel = p.getZ() - o.getZ();
                if (rel > 44 && rel < 60 && Math.abs(p.getX() - o.getX()) < 3.5) {
                    p.requestTeleport(p.getX(), p.getY(), p.getZ() - 16);
                }
            }

            // Barely-there ambience.
            if (world.getRandom().nextInt(900) == 0) {
                world.playSound(null, p.getBlockPos(), SoundEvents.AMBIENT_CAVE.value(),
                        SoundCategory.AMBIENT, 0.5f, 0.5f);
            }
        }
    }

    private InteriorTicker() {}
}
