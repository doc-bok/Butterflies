package com.bokmcdok.butterflies.client.gui.screens;

import com.bokmcdok.butterflies.butterfly_data.ButterflyData;
import com.bokmcdok.butterflies.butterfly_data.ButterflyHabitat;
import com.bokmcdok.butterflies.butterfly_data.ButterflyRegistry;
import com.bokmcdok.butterflies.butterfly_data.ButterflyType;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Class to format Butterfly information for display in a GUI. */
@OnlyIn(Dist.CLIENT)
public final class ButterflyTextFormatter {

    /**
     * Returns formatted text containing a Butterfly's information.
     *
     * @param butterflyIndex The butterfly index.
     * @return Formatted, localized text.
     */
    public static FormattedText getFormattedButterflyData(int butterflyIndex) {
        ButterflyData entry = ButterflyRegistry.getEntry(butterflyIndex);
        if (entry == null) {
            return Component.empty();
        }

        //  Butterfly name
        MutableComponent component =
                Component.translatable("entity.butterflies." + entry.speciesId());

        // Special butterflies are shown entirely in dark blue; appended
        // components inherit this style.
        if (entry.type() == ButterflyType.SPECIAL) {
            component.withStyle(ChatFormatting.DARK_BLUE);
        }

        // Rarity
        component.append("\n\n");
        component.append(
                Component.translatable("gui.butterflies.rarity", entry.rarity().getDisplayName()));

        // Size
        component.append("\n");
        component.append(
                Component.translatable("gui.butterflies.size", entry.size().getDisplayName()));

        // Speed
        component.append("\n");
        component.append(
                Component.translatable("gui.butterflies.speed", entry.speed().getDisplayName()));

        // Lifespan
        component.append("\n");
        component.append(
                Component.translatable(
                        "gui.butterflies.lifespan", entry.getOverallLifeSpan().getDisplayName()));

        // Habitat
        Component habitat = Component.translatable("gui.butterflies.habitat.none");
        if (!entry.habitats().isEmpty()) {
            habitat =
                    ComponentUtils.formatList(
                            entry.habitats(),
                            Component.translatable("gui.butterflies.habitat.comma"),
                            ButterflyHabitat::getDisplayName);
        }

        component.append("\n");
        component.append(Component.translatable("gui.butterflies.habitat", habitat));

        // Food
        Component food = Component.translatable("gui.butterflies.preferred_flower.unknown");

        @SuppressWarnings("deprecation")
        Optional<Item> item = BuiltInRegistries.ITEM.getOptional(entry.foodItem());
        if (item.isPresent()) {
            food = item.get().getDescription();
        }

        component.append("\n");
        component.append(Component.translatable("gui.butterflies.preferred_flower", food));

        // Fact
        component.append("\n\n");
        component.append(Component.translatable("gui.butterflies.fact." + entry.speciesId()));

        return component;
    }

    /** Prevent construction. */
    private ButterflyTextFormatter() {}
}
