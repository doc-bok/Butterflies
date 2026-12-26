package com.bokmcdok.butterflies.butterfly_data;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;

/**
 * Represents the rarity of a butterfly. Note that this only affects the
 * description. The actual rarity is defined by biome modifiers.
 */
public enum ButterflyRarity {
    COMMON("common"), UNCOMMON("uncommon"), RARE("rare");
    private final String key;

    /**
     * Initialize the enumeration's key.
     * @param key The string key to set.
     */
    ButterflyRarity(String key) {
        this.key = key;
    }

    /**
     * Get the translation key for this enumeration.
     * @return The display name as a translation key.
     */
    public Component getDisplayName() {
        return new TranslatableComponent("gui.butterflies.rarity." + key);
    }
}
