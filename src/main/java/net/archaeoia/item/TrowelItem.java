package net.archaeoia.item;

import net.archaeoia.block.entity.ExcavationBlockEntity;
import net.archaeoia.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.phys.Vec3;

public class TrowelItem extends Item {

    public TrowelItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        Vec3 clickLoc = context.getClickLocation();
        Direction side = context.getClickedFace();

        BlockEntity be = world.getBlockEntity(pos);
        if (be instanceof ExcavationBlockEntity excavationBE) {
            if (!world.isClientSide()) {
                double rx = clickLoc.x - pos.getX();
                double ry = clickLoc.y - pos.getY();
                double rz = clickLoc.z - pos.getZ();

                // Scrape 1 sub-voxel height step (1/16th block depth) on the targeted sub-column
                boolean fullyScraped = excavationBE.scrapeSubVoxel(rx, ry, rz, side, 1);

                world.playSound(null, pos, SoundEvents.SHOVEL_FLATTEN, SoundSource.BLOCKS, 1.0f, 1.2f);

                if (excavationBE.hasEmbeddedFind()) {
                    String findId = excavationBE.getEmbeddedFindId();
                    boolean isFragile = excavationBE.isFragile();

                    Item findItem = BuiltInRegistries.ITEM.getValue(Identifier.parse(findId));
                    Item actualItem = (findItem != null && findItem != net.minecraft.world.item.Items.AIR) ? findItem : ModItems.POTTERY_SHERD;
                    ItemStack dropStack = new ItemStack(actualItem);

                    if (isFragile) {
                        if (player != null) {
                            player.sendSystemMessage(Component.literal("§eCareful! A fragile find has been partially exposed visually in the trench. Use a Brush to extract it without damage."));
                        }
                    } else {
                        ItemEntity entity = new ItemEntity(world, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, dropStack);
                        world.addFreshEntity(entity);
                        if (player != null) {
                            player.sendSystemMessage(Component.literal("§aExhumed artifact: " + actualItem.getName(dropStack).getString()));
                        }
                        excavationBE.setEmbeddedFind("", false);
                    }
                }

                if (fullyScraped) {
                    world.destroyBlock(pos, false);
                }
            }
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }
}
