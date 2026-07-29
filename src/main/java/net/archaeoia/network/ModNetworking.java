package net.archaeoia.network;

import net.archaeoia.ArchaeoiaMod;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public class ModNetworking {

    public static final Identifier BITMASK_SYNC_PACKET = Identifier.fromNamespaceAndPath(ArchaeoiaMod.MOD_ID, "bitmask_sync");

    public static void registerC2SPackets() {
        // Register client to server packets if needed
    }

    public static void sendBitmaskSync(ServerPlayer player, BlockPos pos, int bitmask, int scrapedLayers) {
        // Bitmask sync packet placeholder
    }
}
