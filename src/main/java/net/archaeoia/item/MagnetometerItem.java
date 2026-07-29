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

public class MagnetometerItem extends Item {

    public MagnetometerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();

        if (!world.isClientSide() && player != null) {
            world.playSound(null, pos, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 0.7f, 1.5f);

            int magneticHighs = 0;
            int radius = 4;

            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    for (int y = -3; y <= 0; y++) {
                        BlockPos check = pos.offset(x, y, z);
                        BlockEntity be = world.getBlockEntity(check);
                        if (be instanceof ExcavationBlockEntity excBE) {
                            String findId = excBE.getEmbeddedFindId();
                            if (findId.contains("bronze") || findId.contains("iron") || excBE.getFeatureId().contains("hearth")) {
                                magneticHighs++;
                            }
                        }
                    }
                }
            }

            if (magneticHighs > 0) {
                player.sendSystemMessage(Component.literal("§6[Magnetometry] Grayscale Plan Scan: Ferrous / thermoremanent magnetic response (+ " + magneticHighs * 15 + " nT anomaly)."));
            } else {
                player.sendSystemMessage(Component.literal("§7[Magnetometry] Grayscale Plan Scan: Quiet magnetic background field (0 nT)."));
            }
        }

        return InteractionResult.SUCCESS;
    }
}
