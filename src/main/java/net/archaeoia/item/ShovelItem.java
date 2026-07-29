package net.archaeoia.item;

import net.archaeoia.block.entity.ExcavationBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public class ShovelItem extends Item {

    public ShovelItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();

        BlockEntity be = world.getBlockEntity(pos);
        if (be instanceof ExcavationBlockEntity excavationBE) {
            if (!world.isClientSide()) {
                world.playSound(null, pos, SoundEvents.GRAVEL_BREAK, SoundSource.BLOCKS, 1.0f, 0.8f);

                if (excavationBE.hasEmbeddedFind()) {
                    boolean fragile = excavationBE.isFragile();
                    String findId = excavationBE.getEmbeddedFindId();
                    Item findItem = BuiltInRegistries.ITEM.getValue(Identifier.parse(findId));

                    if (fragile) {
                        if (player != null) {
                            player.sendSystemMessage(Component.literal("§cWarning: The shovel crushed a fragile " + (findItem != null ? findItem.getName(new ItemStack(findItem)).getString() : findId) + " into fragments!"));
                        }
                    } else {
                        ItemEntity entity = new ItemEntity(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, new ItemStack(findItem != null ? findItem : this));
                        world.addFreshEntity(entity);
                    }
                }

                world.destroyBlock(pos, false);
            }
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }
}
