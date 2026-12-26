package com.bokmcdok.butterflies.butterfly_data;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;

/**
 * Helper enum to determine a butterflies overall lifespan.
 */
public enum ButterflyLifespan {
    SHORT(0, "short"), MEDIUM(1, "average"), LONG(2, "long"), IMMORTAL(3, "immortal");

    private final int index;
    private final String key;

    /**
     * Initialize the enumerations values.
     * @param index The index of the enumeration.
     * @param key The string key of the enumeration.
     */
    ButterflyLifespan(int index, String key) {
        this.index = index;
        this.key = key;
    }

    /**
     * Get the enumeration's index.
     * @return The index.
     */
    public int getIndex() {
        return this.index;
    }

    /**
     * Get the translation key for this enumeration.
     * @return The display name as a translation key.
     */
    public Component getDisplayName() {
        return new TranslatableComponent("gui.butterflies.lifespan." + key);
    }
}
