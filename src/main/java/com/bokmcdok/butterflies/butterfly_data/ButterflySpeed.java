package com.bokmcdok.butterflies.butterfly_data;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;

/**
 * Represents the speed of a butterfly.
 */
public enum ButterflySpeed {
    SLOW("slow"), MODERATE("moderate"), FAST("fast");
    private final String key;

    /**
     * Initialize the enumeration's key.
     * @param key The string key to set.
     */
    ButterflySpeed(String key) {
        this.key = key;
    }

    /**
     * Get the translation key for this enumeration.
     * @return The display name as a translation key.
     */
    public Component getDisplayName() {
        return new TranslatableComponent("gui.butterflies.speed." + key);
    }
}

