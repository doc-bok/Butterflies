package com.bokmcdok.butterflies.client.gui.screens;

import com.bokmcdok.butterflies.butterfly_data.ButterflyData;
import com.bokmcdok.butterflies.butterfly_data.ButterflyHabitat;
import com.bokmcdok.butterflies.butterfly_data.ButterflyRegistry;
import com.bokmcdok.butterflies.butterfly_data.ButterflyType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Class to format Butterfly information for display in a GUI.
 */
@OnlyIn(Dist.CLIENT)
public final class ButterflyTextFormatter {

    /**
     * Returns formatted text containing a Butterfly's information.
     * @param butterflyIndex The butterfly index.
     * @return Formatted, localized text.
     */
    public static FormattedText getFormattedButterflyData(int butterflyIndex) {
        ButterflyData entry = ButterflyRegistry.getEntry(butterflyIndex);
        if (entry == null) {
            return null;
        }

        //  Butterfly name
        MutableComponent component = new TranslatableComponent("entity.butterflies." + entry.speciesId());

        // Special butterflies are shown entirely in dark blue; appended
        // components inherit this style.
        if (entry.type() == ButterflyType.SPECIAL) {
            component.withStyle(ChatFormatting.DARK_BLUE);
        }

        // Rarity
        component.append("\n\n");
        component.append(new TranslatableComponent("gui.butterflies.rarity",
                entry.rarity().getDisplayName()));

        // Size
        component.append("\n");
        component.append(new TranslatableComponent("gui.butterflies.size",
                entry.size().getDisplayName()));

        // Speed
        component.append("\n");
        component.append(new TranslatableComponent("gui.butterflies.speed",
                entry.speed().getDisplayName()));

        // Lifespan
        component.append("\n");
        component.append(new TranslatableComponent("gui.butterflies.lifespan",
                entry.getOverallLifeSpan().getDisplayName()));

        // Habitat
        Component habitat = new TranslatableComponent("gui.butterflies.habitat.none");
        if (!entry.habitats().isEmpty()) {
            habitat = ComponentUtils.formatList(entry.habitats(),
                    new TranslatableComponent("gui.butterflies.habitat.comma"),
                    ButterflyHabitat::getDisplayName);
        }

        component.append("\n");
        component.append(new TranslatableComponent("gui.butterflies.habitat", habitat));

        // Food
        Component food = new TranslatableComponent("gui.butterflies.preferred_flower.unknown");

        Item item = ForgeRegistries.ITEMS.getValue(entry.foodItem());
        if (item != null) {
            food = item.getDescription();
        }

        component.append("\n");
        component.append(new TranslatableComponent("gui.butterflies.preferred_flower", food));

        // Fact
        component.append("\n\n");
        component.append(new TranslatableComponent("gui.butterflies.fact." + entry.speciesId()));

        return component;
    }

    /**
     * Prevent construction.
     */
    private ButterflyTextFormatter() {}
}
