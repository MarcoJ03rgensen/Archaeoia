package net.archaeoia.item;

import net.archaeoia.block.entity.ExcavationBlockEntity;
import net.archaeoia.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

public class BrushItem extends Item {

    public BrushItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        Vec3 clickLoc = context.getClickLocation();

        BlockEntity be = world.getBlockEntity(pos);
        if (be instanceof ExcavationBlockEntity excavationBE) {
            world.playSound(player, pos, SoundEvents.BRUSH_GENERIC, SoundSource.BLOCKS, 1.0f, 1.0f);

            // Spawn visual dusting dirt particles at the brush impact point
            if (world.isClientSide()) {
                BlockParticleOption dirtParticle = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DIRT.defaultBlockState());
                for (int i = 0; i < 16; i++) {
                    double px = clickLoc.x + (world.getRandom().nextDouble() - 0.5) * 0.4;
                    double py = clickLoc.y + 0.05;
                    double pz = clickLoc.z + (world.getRandom().nextDouble() - 0.5) * 0.4;
                    world.addParticle(dirtParticle, px, py, pz, 0.0, 0.08, 0.0);
                }
            }

            if (!world.isClientSide()) {
                if (excavationBE.isFindExposed()) {
                    excavationBE.incrementBrushProgress();
                    int progress = excavationBE.getBrushProgress();

                    String findId = excavationBE.getEmbeddedFindId();
                    Item findItem = BuiltInRegistries.ITEM.getValue(Identifier.parse(findId));
                    Item actualItem = (findItem != null && findItem != net.minecraft.world.item.Items.AIR) ? findItem : ModItems.POTTERY_SHERD;
                    ItemStack dropStack = new ItemStack(actualItem);

                    if (progress < 3) {
                        if (player != null) {
                            player.sendSystemMessage(Component.literal("§e[Brushing] Dislodging sediment around " + actualItem.getName(dropStack).getString() + " (" + (progress * 33) + "% revealed)..."));
                        }
                    } else {
                        ItemEntity entity = new ItemEntity(world, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, dropStack);
                        world.addFreshEntity(entity);

                        if (player != null) {
                            player.sendSystemMessage(Component.literal("§a[Unburied] Safely extracted pristine " + actualItem.getName(dropStack).getString() + "!"));
                        }
                        excavationBE.setEmbeddedFind("", false);
                    }
                } else if (excavationBE.hasEmbeddedFind()) {
                    if (player != null) {
                        player.sendSystemMessage(Component.literal("§7[Brushing] Surface dirt brushed away. An artifact is buried deeper in this block!"));
                    }
                } else {
                    if (player != null) {
                        player.sendSystemMessage(Component.literal("§7[Brushing] Brushed away surface sediment; no artifacts found."));
                    }
                }
            }
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }
}
