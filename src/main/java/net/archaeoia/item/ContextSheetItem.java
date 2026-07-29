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

public class ContextSheetItem extends Item {

    public ContextSheetItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();

        if (!world.isClientSide() && player != null) {
            BlockEntity be = world.getBlockEntity(pos);
            int contextNo = 100 + Math.abs(pos.getY() % 50);

            world.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0f, 1.0f);

            if (be instanceof ExcavationBlockEntity excBE) {
                player.sendSystemMessage(Component.literal("§b=== Field Recording Context Sheet ==="));
                player.sendSystemMessage(Component.literal("§eContext (" + contextNo + "): §7" + excBE.getSiteType().getDisplayName()));
                player.sendSystemMessage(Component.literal("§7Stratigraphic Depth: §fLevel " + excBE.getLayerDepth()));
                player.sendSystemMessage(Component.literal("§7Soil Matrix: §fSandy Clay Silt (Munsell 10YR 4/3 Dark Brown)"));
                player.sendSystemMessage(Component.literal("§7Embedded Feature: §f" + (excBE.getFeatureId().isEmpty() ? "None recorded" : excBE.getFeatureId())));
                player.sendSystemMessage(Component.literal("§7Finds Present: §f" + (excBE.hasEmbeddedFind() ? excBE.getEmbeddedFindId() : "None")));
                player.sendSystemMessage(Component.literal("§b==================================="));
            } else {
                player.sendSystemMessage(Component.literal("§e[Context Sheet] Context (" + contextNo + "): Topsoil / Unexcavated Horizon at " + pos.toShortString()));
            }
        }

        return InteractionResult.SUCCESS;
    }
}
