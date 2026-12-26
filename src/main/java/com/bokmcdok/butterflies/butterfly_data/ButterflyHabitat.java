package com.bokmcdok.butterflies.butterfly_data;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;

/**
 * Represents a butterflies preferred habitat.Note that like rarity, this
 * only affects the description. The biome modifiers will determine where
 * they will actually spawn.
 */
public enum ButterflyHabitat {
    FORESTS("forests"), HILLS("hills"), ICE("ice"), JUNGLES("jungles"),
    NETHER("nether"), PLAINS("plains"), PLATEAUS("plateaus"),
    SAVANNAS("savannas"), VILLAGES("villages"), WETLANDS("wetlands"), END("end");
    private final String key;

    /**
     * Initialize the enumeration's key.
     * @param key The string key to set.
     */
    ButterflyHabitat(String key) {
        this.key = key;
    }

    /**
     * Get the translation key for this enumeration.
     * @return The display name as a translation key.
     */
    public Component getDisplayName() {
        return new TranslatableComponent("gui.butterflies.habitat." + key);
    }
}