package net.archaeoia.item;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class HarrisMatrixItem extends Item {

    public HarrisMatrixItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        if (!world.isClientSide()) {
            world.playSound(null, user.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0f, 1.2f);

            user.sendSystemMessage(Component.literal("§6=== Harris Matrix Stratigraphic Diagram ==="));
            user.sendSystemMessage(Component.literal("§e[Top Layer]    Context (101) Topsoil / Turf"));
            user.sendSystemMessage(Component.literal("                     | (above)"));
            user.sendSystemMessage(Component.literal("§e[Horizon A]    Context (102) Occupation Layer"));
            user.sendSystemMessage(Component.literal("                     |---| (contemporary with) Context (103) Hearth Fill"));
            user.sendSystemMessage(Component.literal("                     | (above)"));
            user.sendSystemMessage(Component.literal("§e[Horizon B]    Context (104) Structural Foundation Wall"));
            user.sendSystemMessage(Component.literal("                     | (above)"));
            user.sendSystemMessage(Component.literal("§e[Natural]      Context (105) Natural Bedrock / Subsoil"));
            user.sendSystemMessage(Component.literal("§6=========================================="));
        }

        return InteractionResult.SUCCESS;
    }
}
