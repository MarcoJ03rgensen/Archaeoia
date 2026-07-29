package net.archaeoia.registry;

import net.archaeoia.block.entity.ExcavationBlockEntity;
import net.archaeoia.block.entity.FindsProcessingTableBlockEntity;
import net.archaeoia.block.entity.SitePoleBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class ModBlockEntities {

    public static final BlockEntityType<SitePoleBlockEntity> SITE_POLE_BLOCK_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Identifier.fromNamespaceAndPath("archaeoia", "site_pole_be"),
                    FabricBlockEntityTypeBuilder.create(SitePoleBlockEntity::new, ModBlocks.SITE_POLE).build());

    public static final BlockEntityType<ExcavationBlockEntity> EXCAVATION_BLOCK_ENTITY =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Identifier.fromNamespaceAndPath("archaeoia", "excavation_block_be"),
                    FabricBlockEntityTypeBuilder.create(ExcavationBlockEntity::new, ModBlocks.EXCAVATION_BLOCK).build());

    public static final BlockEntityType<FindsProcessingTableBlockEntity> FINDS_PROCESSING_TABLE_BE =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Identifier.fromNamespaceAndPath("archaeoia", "finds_processing_table_be"),
                    FabricBlockEntityTypeBuilder.create(FindsProcessingTableBlockEntity::new, ModBlocks.FINDS_PROCESSING_TABLE).build());

    public static void registerBlockEntities() {
        // Class loading trigger
    }
}
