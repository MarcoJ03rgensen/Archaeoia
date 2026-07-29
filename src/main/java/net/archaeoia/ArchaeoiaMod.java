package net.archaeoia;

import net.archaeoia.registry.ModBlockEntities;
import net.archaeoia.registry.ModBlocks;
import net.archaeoia.registry.ModItemGroups;
import net.archaeoia.registry.ModItems;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ArchaeoiaMod implements ModInitializer {
    public static final String MOD_ID = "archaeoia";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Initializing Archaeoia: Archaeological Excavation Mod...");

        ModItems.registerModItems();
        ModBlocks.registerModBlocks();
        ModBlockEntities.registerBlockEntities();
        ModItemGroups.registerItemGroups();

        LOGGER.info("Archaeoia initialization complete.");
    }
}
