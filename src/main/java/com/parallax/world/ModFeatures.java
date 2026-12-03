package com.parallax.world;

import com.parallax.ParallaxMod;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.PlacedFeature;

public final class ModFeatures {
    public static final Feature<DefaultFeatureConfig> ANOMALY = Registry.register(
            Registries.FEATURE, ParallaxMod.id("anomaly"), new AnomalyFeature(DefaultFeatureConfig.CODEC));

    public static final RegistryKey<PlacedFeature> ANOMALY_PLACED =
            RegistryKey.of(RegistryKeys.PLACED_FEATURE, ParallaxMod.id("anomaly"));

    public static void init() {
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(),
                GenerationStep.Feature.SURFACE_STRUCTURES, ANOMALY_PLACED);
    }

    private ModFeatures() {}
}
