package net.archaeoia.registry;

import net.archaeoia.ArchaeoiaMod;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class ModItemGroups {

    public static final ResourceKey<CreativeModeTab> ARCHAEOIA_TAB_KEY =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath(ArchaeoiaMod.MOD_ID, "archaeoia_tab"));

    public static final CreativeModeTab ARCHAEOIA_TAB = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            ARCHAEOIA_TAB_KEY,
            FabricCreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.TROWEL))
                    .title(Component.literal("Archaeoia"))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.TROWEL);
                        output.accept(ModItems.SHOVEL);
                        output.accept(ModItems.BRUSH);
                        output.accept(ModItems.GPR_SCANNER);
                        output.accept(ModItems.MAGNETOMETER);
                        output.accept(ModItems.CONTEXT_SHEET);
                        output.accept(ModItems.HARRIS_MATRIX);
                        output.accept(ModItems.POTTERY_SHERD);
                        output.accept(ModItems.FLINT_DEBITAGE);
                        output.accept(ModItems.ANIMAL_BONE);
                        output.accept(ModItems.BRONZE_PIN);
                        output.accept(ModItems.RECONSTRUCTED_VESSEL);
                        output.accept(ModBlocks.SITE_POLE);
                        output.accept(ModBlocks.EXCAVATION_BLOCK);
                        output.accept(ModBlocks.FINDS_PROCESSING_TABLE);
                    })
                    .build()
    );

    public static void registerItemGroups() {
        // Class loading trigger
    }
}
