package net.archaeoia.block.entity;

import net.archaeoia.registry.ModBlockEntities;
import net.archaeoia.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class FindsProcessingTableBlockEntity extends BlockEntity {

    private final NonNullList<ItemStack> inventory = NonNullList.withSize(4, ItemStack.EMPTY);
    private int sherdsAssembled = 0;

    public FindsProcessingTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FINDS_PROCESSING_TABLE_BE, pos, state);
    }

    public boolean processSherd(Level world, Player player, ItemStack heldStack) {
        if (world.isClientSide()) return true;

        if (heldStack.is(ModItems.POTTERY_SHERD) || heldStack.is(ModItems.FLINT_DEBITAGE) || heldStack.is(ModItems.BRONZE_PIN)) {
            heldStack.shrink(1);
            sherdsAssembled++;

            player.sendSystemMessage(Component.literal("§a[Processing Table] Added sherd to assembly grid (" + sherdsAssembled + " / 4 fragments)."));

            if (sherdsAssembled >= 4) {
                sherdsAssembled = 0;
                ItemStack reconstructed = new ItemStack(ModItems.RECONSTRUCTED_VESSEL);
                player.getInventory().placeItemBackInInventory(reconstructed);
                player.sendSystemMessage(Component.literal("§6✨ Archaeological Reconstruction Complete! Assembled Reconstructed Pottery Vessel."));
            }
            setChanged();
            return true;
        } else {
            player.sendSystemMessage(Component.literal("§c[Processing Table] Place ceramic sherds, lithic debitage, or bronze fragments to reconstruct."));
            return false;
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, inventory);
        this.sherdsAssembled = input.getIntOr("SherdsAssembled", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, inventory);
        output.putInt("SherdsAssembled", sherdsAssembled);
    }
}
