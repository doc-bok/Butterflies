package com.bokmcdok.butterflies.butterfly_data;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;

/**
 * Represents the possible sizes of the butterflies.
 */
public enum ButterflySize {
    TINY("tiny"), SMALL("small"), MEDIUM("medium"), LARGE("large"), HUGE("huge");
    private final String key;

    /**
     * Initialize the enumeration's key.
     * @param key The string key to set.
     */
    ButterflySize(String key) {
        this.key = key;
    }

    /**
     * Get the translation key for this enumeration.
     * @return The display name as a translation key.
     */
    public Component getDisplayName() {
        return new TranslatableComponent("gui.butterflies.size." + key);
    }
}