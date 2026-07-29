package net.archaeoia.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class ReconstructedArtifactItem extends Item {

    private final String period;
    private final String description;

    public ReconstructedArtifactItem(Properties properties, String period, String description) {
        super(properties);
        this.period = period;
        this.description = description;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltipBuilder, TooltipFlag flag) {
        tooltipBuilder.accept(Component.literal("§6Period: " + period));
        tooltipBuilder.accept(Component.literal("§7" + description));
        tooltipBuilder.accept(Component.literal("§a✔ Fully Reconstructed Archaeological Vessel"));
    }
}
