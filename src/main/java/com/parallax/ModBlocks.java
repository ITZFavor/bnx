package com.parallax;

import com.parallax.block.DriftDoorBlock;
import com.parallax.block.ThresholdBlock;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;

public final class ModBlocks {
    /** Leads into a pocket interior (or back out of one). */
    public static final Block THRESHOLD = register("threshold", new ThresholdBlock(settings()));
    /** Leads somewhere unfamiliar in the overworld. One way. */
    public static final Block DRIFT_DOOR = register("drift_door", new DriftDoorBlock(settings()));

    private static AbstractBlock.Settings settings() {
        return AbstractBlock.Settings.create()
                .noCollision().nonOpaque()
                .strength(-1.0f, 3600000.0f)
                .dropsNothing()
                .luminance(s -> 10)
                .sounds(BlockSoundGroup.AMETHYST_BLOCK)
                .pistonBehavior(PistonBehavior.BLOCK);
    }

    private static Block register(String name, Block block) {
        Registry.register(Registries.BLOCK, ParallaxMod.id(name), block);
        Registry.register(Registries.ITEM, ParallaxMod.id(name), new BlockItem(block, new Item.Settings()));
        return block;
    }

    public static void init() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(e -> {
            e.add(THRESHOLD);
            e.add(DRIFT_DOOR);
        });
    }

    private ModBlocks() {}
}
