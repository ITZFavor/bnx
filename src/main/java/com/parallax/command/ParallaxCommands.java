package com.parallax.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.parallax.world.Interiors;
import com.parallax.world.Teleports;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

public final class ParallaxCommands {
    /** /parallax enter [hall|corridor|pool] : jump straight into an interior (op only; handy for testing). */
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        LiteralArgumentBuilder<ServerCommandSource> enter = CommandManager.literal("enter")
                .executes(c -> enter(c.getSource(), null));
        for (Interiors.Type t : Interiors.Type.values()) {
            enter.then(CommandManager.literal(t.name().toLowerCase())
                    .executes(c -> enter(c.getSource(), t)));
        }
        dispatcher.register(CommandManager.literal("parallax")
                .requires(s -> s.hasPermissionLevel(2))
                .then(enter));
    }

    private static int enter(ServerCommandSource src, Interiors.Type wanted) throws CommandSyntaxException {
        ServerPlayerEntity p = src.getPlayerOrThrow();
        ServerWorld interior = src.getServer().getWorld(Teleports.INTERIOR);
        if (interior == null) {
            src.sendError(Text.literal("Interior dimension not loaded."));
            return 0;
        }
        int ox = p.getBlockX(), oz = p.getBlockZ();
        for (int i = 0; i < 300 && wanted != null && Interiors.typeFor(ox, oz) != wanted; i++) {
            ox += 64;
        }
        Teleports.enter(p, interior, ox, oz, p.getBlockPos());
        return 1;
    }

    private ParallaxCommands() {}
}
