package vao.somethings.register;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Identifier;
import vao.somethings.SomethingsMonstery;
import vao.somethings.block.SoothingLanternBlock;

public final class ModBlocks {
    public static final SoothingLanternBlock SOOTHING_LANTERN = new SoothingLanternBlock(
            AbstractBlock.Settings.create()
                    .requiresTool()
                    .strength(1.5F)
                    .sounds(BlockSoundGroup.LANTERN)
                    .luminance(state -> state.get(Properties.LIT) ? 10 : 0)
                    .allowsSpawning((state, world, pos, type) -> false)
                    .ticksRandomly()
                    .nonOpaque()
    );

    private ModBlocks() {
    }

    public static void init() {
        Identifier id = SomethingsMonstery.id("soothing_lantern");
        Registry.register(Registries.BLOCK, id, SOOTHING_LANTERN);
        Registry.register(Registries.ITEM, id, new BlockItem(SOOTHING_LANTERN, new Item.Settings().maxCount(16)));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.REDSTONE).register(entries -> entries.add(SOOTHING_LANTERN));
    }
}
