package net.archaeoia.registry;

import net.archaeoia.block.ExcavationBlock;
import net.archaeoia.block.FindsProcessingTableBlock;
import net.archaeoia.block.SitePoleBlock;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

public class ModBlocks {

    public static final ResourceKey<CreativeModeTab> FUNCTIONAL_BLOCKS_KEY =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath("minecraft", "functional_blocks"));
    public static final ResourceKey<CreativeModeTab> BUILDING_BLOCKS_KEY =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath("minecraft", "building_blocks"));

    public static final Block SITE_POLE = registerBlock("site_pole",
            key -> new SitePoleBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE).noOcclusion().setId(key)), FUNCTIONAL_BLOCKS_KEY);

    public static final Block EXCAVATION_BLOCK = registerBlock("excavation_block",
            key -> new ExcavationBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).strength(1.5f).noOcclusion().setId(key)), BUILDING_BLOCKS_KEY);

    public static final Block FINDS_PROCESSING_TABLE = registerBlock("finds_processing_table",
            key -> new FindsProcessingTableBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE).strength(2.5f).setId(key)), FUNCTIONAL_BLOCKS_KEY);

    private static Block registerBlock(String name, Function<ResourceKey<Block>, Block> factory, ResourceKey<CreativeModeTab> tabKey) {
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("archaeoia", name));
        Block block = factory.apply(blockKey);
        registerBlockItem(name, block, tabKey);
        return Registry.register(BuiltInRegistries.BLOCK, blockKey, block);
    }

    private static Item registerBlockItem(String name, Block block, ResourceKey<CreativeModeTab> tabKey) {
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("archaeoia", name));
        Item item = Registry.register(BuiltInRegistries.ITEM, itemKey,
                new BlockItem(block, new Item.Properties().setId(itemKey)));
        CreativeModeTabEvents.modifyOutputEvent(tabKey).register(output -> output.accept(item));
        return item;
    }

    public static void registerModBlocks() {
        // Class loading trigger
    }
}
