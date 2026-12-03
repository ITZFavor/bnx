package com.parallax.world;

import com.parallax.ModAttachments;
import com.parallax.ModBlocks;
import com.parallax.ParallaxMod;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class Teleports {
    public static final RegistryKey<World> INTERIOR =
            RegistryKey.of(RegistryKeys.WORLD, ParallaxMod.id("interior"));

    private static final Map<UUID, Integer> COOLDOWN = new HashMap<>();

    private static boolean onCooldown(ServerPlayerEntity p, MinecraftServer server) {
        Integer last = COOLDOWN.get(p.getUuid());
        int now = server.getTicks();
        if (last != null && now - last < 40) return true;
        COOLDOWN.put(p.getUuid(), now);
        return false;
    }

    private static BlockPos lowerHalf(ServerWorld world, BlockPos pos, net.minecraft.block.Block block) {
        return world.getBlockState(pos.down()).isOf(block) ? pos.down() : pos;
    }

    /** Overworld -> interior, or interior -> overworld, depending on where the door is. */
    public static void useThreshold(ServerPlayerEntity p, ServerWorld world, BlockPos pos) {
        MinecraftServer server = world.getServer();
        if (onCooldown(p, server)) return;
        BlockPos door = lowerHalf(world, pos, ModBlocks.THRESHOLD);

        if (world.getRegistryKey() == INTERIOR) {
            ServerWorld overworld = server.getOverworld();
            BlockPos origin = p.getAttached(ModAttachments.ORIGIN);
            BlockPos ret = p.getAttached(ModAttachments.RETURN);
            double x, y, z;
            if (origin != null && ret != null && origin.getX() == door.getX() && origin.getZ() == door.getZ()) {
                x = ret.getX() + 0.5; y = ret.getY(); z = ret.getZ() + 1.5;
            } else {
                x = door.getX() + 0.5; z = door.getZ() + 0.5;
                y = overworld.getTopY(Heightmap.Type.MOTION_BLOCKING, door.getX(), door.getZ());
            }
            p.removeAttached(ModAttachments.ORIGIN);
            p.removeAttached(ModAttachments.RETURN);
            p.teleport(overworld, x, y, z, 0f, 0f);
        } else {
            ServerWorld interior = server.getWorld(INTERIOR);
            if (interior == null) {
                p.sendMessage(Text.literal("The other side isn't there. (Interior dimension missing.)"), true);
                return;
            }
            enter(p, interior, door.getX(), door.getZ(), door);
        }
    }

    public static void enter(ServerPlayerEntity p, ServerWorld interior, int ox, int oz, BlockPos returnTo) {
        Interiors.ensureBuilt(interior, ox, oz);
        p.setAttached(ModAttachments.ORIGIN, new BlockPos(ox, Interiors.FLOOR_Y, oz));
        p.setAttached(ModAttachments.RETURN, returnTo.toImmutable());
        p.teleport(interior, ox + 0.5, Interiors.FLOOR_Y, oz + 2.5, 0f, 0f);
    }

    /** Every drift door always leads to the same, far-away, unfamiliar spot in the overworld. */
    public static void useDrift(ServerPlayerEntity p, ServerWorld world, BlockPos pos) {
        MinecraftServer server = world.getServer();
        if (onCooldown(p, server)) return;
        ServerWorld overworld = server.getOverworld();
        BlockPos door = lowerHalf(world, pos, ModBlocks.DRIFT_DOOR);
        BlockPos spawn = overworld.getSpawnPos();

        int x = spawn.getX(), z = spawn.getZ(), y = 100;
        for (int attempt = 0; attempt < 16; attempt++) {
            long h = Interiors.mix(door.asLong() + attempt * 7919L);
            double angle = (Interiors.mix(h) & 0xFFFF) / 65536.0 * Math.PI * 2;
            double dist = 500 + Math.floorMod(Interiors.mix(h + 1), 1500);
            x = spawn.getX() + (int) (Math.cos(angle) * dist);
            z = spawn.getZ() + (int) (Math.sin(angle) * dist);
            y = overworld.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (overworld.getFluidState(new BlockPos(x, y - 1, z)).isEmpty()) break;
        }
        p.removeAttached(ModAttachments.ORIGIN);
        p.removeAttached(ModAttachments.RETURN);
        p.teleport(overworld, x + 0.5, y, z + 0.5, p.getYaw(), 0f);
    }

    private Teleports() {}
}
