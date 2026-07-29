package net.archaeoia.registry;

import net.archaeoia.item.*;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;

import java.util.function.Function;

public class ModItems {

    public static final ResourceKey<CreativeModeTab> TOOLS_AND_UTILITIES_KEY =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath("minecraft", "tools_and_utilities"));

    public static final Item TROWEL = registerItem("trowel", key -> new TrowelItem(new Item.Properties().stacksTo(1).setId(key)));
    public static final Item SHOVEL = registerItem("modified_shovel", key -> new ShovelItem(new Item.Properties().stacksTo(1).setId(key)));
    public static final Item BRUSH = registerItem("archaeological_brush", key -> new BrushItem(new Item.Properties().stacksTo(1).setId(key)));
    public static final Item GPR_SCANNER = registerItem("gpr_scanner", key -> new GPRScannerItem(new Item.Properties().stacksTo(1).setId(key)));
    public static final Item MAGNETOMETER = registerItem("magnetometer", key -> new MagnetometerItem(new Item.Properties().stacksTo(1).setId(key)));

    // Field Recording & Harris Matrix Items
    public static final Item CONTEXT_SHEET = registerItem("context_sheet", key -> new ContextSheetItem(new Item.Properties().stacksTo(16).setId(key)));
    public static final Item HARRIS_MATRIX = registerItem("harris_matrix", key -> new HarrisMatrixItem(new Item.Properties().stacksTo(1).setId(key)));

    // Artifact Finds Items
    public static final Item POTTERY_SHERD = registerItem("pottery_sherd", key -> new Item(new Item.Properties().setId(key)));
    public static final Item FLINT_DEBITAGE = registerItem("flint_debitage", key -> new Item(new Item.Properties().setId(key)));
    public static final Item ANIMAL_BONE = registerItem("animal_bone", key -> new Item(new Item.Properties().setId(key)));
    public static final Item BRONZE_PIN = registerItem("bronze_pin", key -> new Item(new Item.Properties().setId(key)));

    // Reconstructed Display Artifacts
    public static final Item RECONSTRUCTED_VESSEL = registerItem("reconstructed_vessel",
            key -> new ReconstructedArtifactItem(new Item.Properties().stacksTo(1).setId(key), "Bronze Age / Neolithic", "Hand-coiled ceramic vessel assembled from sherds."));

    private static Item registerItem(String name, Function<ResourceKey<Item>, Item> factory) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("archaeoia", name));
        Item item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(key));
        CreativeModeTabEvents.modifyOutputEvent(TOOLS_AND_UTILITIES_KEY).register(output -> output.accept(item));
        return item;
    }

    public static void registerModItems() {
        // Class loading trigger
    }
}
