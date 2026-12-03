package com.parallax;

import com.parallax.command.ParallaxCommands;
import com.parallax.world.InteriorTicker;
import com.parallax.world.ModFeatures;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.util.Identifier;

public class ParallaxMod implements ModInitializer {
    public static final String MOD_ID = "parallax";

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModBlocks.init();
        ModEntities.init();
        ModAttachments.init();
        ModFeatures.init();
        ServerTickEvents.END_WORLD_TICK.register(InteriorTicker::tick);
        CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> ParallaxCommands.register(dispatcher));
    }
}
