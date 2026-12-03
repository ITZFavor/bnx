package com.parallax;

import com.parallax.entity.VoidFigureEntity;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ModEntities {
    public static final EntityType<VoidFigureEntity> VOID_FIGURE = Registry.register(
            Registries.ENTITY_TYPE, ParallaxMod.id("void_figure"),
            EntityType.Builder.create(VoidFigureEntity::new, SpawnGroup.MISC)
                    .dimensions(0.7f, 3.3f)
                    .maxTrackingRange(10)
                    .build("void_figure"));

    public static final Item VOID_FIGURE_EGG = Registry.register(
            Registries.ITEM, ParallaxMod.id("void_figure_spawn_egg"),
            new SpawnEggItem(VOID_FIGURE, 0x000000, 0x101010, new Item.Settings()));

    public static void init() {
        FabricDefaultAttributeRegistry.register(VOID_FIGURE, VoidFigureEntity.createAttributes());
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(e -> e.add(VOID_FIGURE_EGG));
    }

    private ModEntities() {}
}
