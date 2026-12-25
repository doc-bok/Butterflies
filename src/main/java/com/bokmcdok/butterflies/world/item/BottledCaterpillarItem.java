package com.bokmcdok.butterflies.world.item;

import com.bokmcdok.butterflies.butterfly_data.ButterflyData;
import com.bokmcdok.butterflies.butterfly_data.ButterflyInfo;
import com.bokmcdok.butterflies.butterfly_data.ButterflyRegistry;
import com.bokmcdok.butterflies.butterfly_data.ButterflyType;
import com.bokmcdok.butterflies.world.entity.animal.Caterpillar;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.function.Consumer;

/**
 * Represents a bottled butterfly held in a player's hand.
 */
public class BottledCaterpillarItem extends BlockItem {

    //  The name this item is registered under.
    //  The name this item is registered under.
    public static String getRegistryId(int butterflyIndex) {
        return "bottled_caterpillar_" + ButterflyInfo.SPECIES[butterflyIndex];
    }

    //  The localisation strings.
    public static final String BOTTLED_CATERPILLAR_STRING = "block.butterflies.bottled_caterpillar";
    public static final String BOTTLED_LARVA_STRING = "block.butterflies.bottled_larva";

    // The butterfly index for this species.
    private final int butterflyIndex;

    /**
     * Construction
     * @param properties The item's properties.
     * @param block The block to place in the world.
     * @param butterflyIndex The butterfly index of the species.
     */
    public BottledCaterpillarItem(Properties properties,
                                  DeferredBlock<Block> block,
                                  int butterflyIndex) {
        super(block.get(), properties);

        this.butterflyIndex = butterflyIndex;
    }

    /**
     * Adds some helper text.
     * @param stack The item stack.
     * @param context The context of the tooltip.
     * @param tooltipComponents The current text components.
     * @param tooltipFlag Is this a tooltip?
     */
    @SuppressWarnings("deprecation")
    @Override
    public void appendHoverText(@NotNull ItemStack stack,
                                @NotNull Item.TooltipContext context,
                                @NotNull TooltipDisplay display,
                                @NotNull Consumer<Component> tooltipComponents,
                                @NotNull TooltipFlag tooltipFlag) {
        ButterflyData data = ButterflyRegistry.getEntry(this.butterflyIndex);
        if (data != null) {
            ResourceLocation caterpillarEntity = data.getCaterpillarEntity();
            String translatable = "entity." + caterpillarEntity.toString().replace(':', '.');

            MutableComponent speciesComponent = Component.translatable(translatable);
            Style speciesStyle = speciesComponent.getStyle().withColor(TextColor.fromLegacyFormat(ChatFormatting.DARK_RED))
                    .withItalic(true);
            speciesComponent.setStyle(speciesStyle);
            tooltipComponents.accept(speciesComponent);

            MutableComponent tooltipComponent = Component.translatable("tooltip.butterflies.release_caterpillar");
            Style tooltipStyle = tooltipComponent.getStyle().withColor(TextColor.fromLegacyFormat(ChatFormatting.GRAY))
                    .withItalic(true);
            tooltipComponent.setStyle(tooltipStyle);
            tooltipComponents.accept(tooltipComponent);

            super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        }
    }

    /**
     * Overridden so we can use a single localisation string for all instances.
     * @param itemStack The stack to get the name for.
     * @return The description ID, which is a reference to the localisation
     *         string.
     */
    @NotNull
    @Override
    public Component getName(@NotNull ItemStack itemStack) {
        ButterflyData data = ButterflyRegistry.getEntry(butterflyIndex);
        if (data != null && data.type() == ButterflyType.MOTH) {
            return Component.translatable(BOTTLED_LARVA_STRING);
        } else {
            return Component.translatable(BOTTLED_CATERPILLAR_STRING);
        }
    }

    /**
     * Placing the item will create an in-world bottle with a butterfly inside.
     * @param context The context in which the block is being placed.
     * @return The interaction result.
     */
    @Override
    @NotNull
    public InteractionResult place(@NotNull BlockPlaceContext context) {

        InteractionResult result = super.place(context);
        if (result == InteractionResult.SUCCESS) {

            Level level = context.getLevel();
            if (level instanceof ServerLevel serverLevel) {

                ButterflyData data = ButterflyRegistry.getEntry(this.butterflyIndex);
                if (data != null) {
                    ResourceLocation entity = data.getCaterpillarEntity();

                    BlockPos position = context.getClickedPos();
                    Caterpillar.spawn(
                            serverLevel,
                            entity,
                            position,
                            Direction.DOWN,
                            true);
                }
            }
        }

        return result;
    }

    /**
     * Right-clicking with a full bottle will release the caterpillar.
     * @param level The current level.
     * @param player The player holding the net.
     * @param hand The player's hand.
     * @return The result of the action, if any.
     */
    @Override
    @NotNull
    public InteractionResult use(@NotNull Level level,
                                 @NotNull Player player,
                                 @NotNull InteractionHand hand) {

        ButterflyData data = ButterflyRegistry.getEntry(this.butterflyIndex);
        if (data != null) {
            ResourceLocation location = data.getCaterpillarItem();
            if (location != null) {
                Optional<Holder.Reference<Item>> caterpillarItem = BuiltInRegistries.ITEM.get(location);
                if (caterpillarItem.isPresent()) {
                    ItemStack caterpillarStack = new ItemStack(caterpillarItem.get(), 1);
                    player.addItem(caterpillarStack);

                    ItemStack newItemStack = new ItemStack(Items.GLASS_BOTTLE);
                    player.setItemInHand(hand, newItemStack);
                    return InteractionResult.SUCCESS.heldItemTransformedTo(newItemStack);
                }
            }
        }

        return InteractionResult.FAIL;
    }
}
