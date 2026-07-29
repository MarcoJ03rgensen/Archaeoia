package net.archaeoia.item;

import net.archaeoia.block.entity.ExcavationBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public class GPRScannerItem extends Item {

    public GPRScannerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();

        if (!world.isClientSide() && player != null) {
            world.playSound(null, pos, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 0.8f, 1.8f);

            int anomaliesFound = 0;
            int deepestAnomaly = 0;

            // Scan 10 blocks down
            for (int depth = 1; depth <= 10; depth++) {
                BlockPos scanPos = pos.below(depth);
                BlockEntity be = world.getBlockEntity(scanPos);
                if (be instanceof ExcavationBlockEntity excBE) {
                    if (excBE.hasEmbeddedFind() || !excBE.getFeatureId().isEmpty()) {
                        anomaliesFound++;
                        deepestAnomaly = depth;
                    }
                }
            }

            if (anomaliesFound > 0) {
                player.sendSystemMessage(Component.literal("§b[GPR Readout] Detected " + anomaliesFound + " dielectric contrast anomalies down to " + deepestAnomaly + "m depth."));
            } else {
                player.sendSystemMessage(Component.literal("§7[GPR Readout] Uniform soil response; no distinct anomalies detected in signal slice."));
            }
        }

        return InteractionResult.SUCCESS;
    }
}
