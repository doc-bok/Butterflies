package com.bokmcdok.butterflies;

import com.bokmcdok.butterflies.config.ButterfliesConfig;
import com.bokmcdok.butterflies.registries.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

/**
 * Main mod class for Butterflies.
 * Handles mod setup including registries, event listeners, and configs.
 */
@Mod(ButterfliesMod.MOD_ID)
public final class ButterfliesMod {

    // The Mod's ID.
    public static final String MOD_ID = "butterflies";

    // The list of registries in the mod.
    private static final List<DeferredRegister<?>> REGISTRIES = List.of(
            BannerPatternRegistry.BANNER_PATTERNS,
            BlockEntityTypeRegistry.BLOCK_ENTITY_TYPES,
            BlockRegistry.BLOCKS,
            ButterflyEntityTypeRegistry.BUTTERFLY_ENTITY_TYPES,
            CreativeTabRegistry.CREATIVE_TABS,
            DecoratedPotPatternsRegistry.DECORATED_POT_PATTERNS,
            EntityTypeRegistry.ENTITY_TYPES,
            FeatureRegistry.FEATURES,
            ItemRegistry.ITEMS,
            LootModifierRegistry.LOOT_MODIFIERS,
            MenuTypeRegistry.MENU_TYPES,
            PeacemakerEntityTypeRegistry.PEACEMAKER_ENTITY_TYPES,
            PoiTypeRegistry.POI_TYPES,
            SpawnEggRegistry.SPAWN_EGGS,
            VillagerProfessionRegistry.VILLAGER_PROFESSIONS
    );

    /**
     * Initialize and configure the mod.
     */
    public ButterfliesMod() {
        registerRegistries(ModLoadingContext.get().getActiveContainer().getEventBus());
        registerConfigs();
    }

    /**
     * Register the mod-specific registries.
     * @param modEventBus The mod's event bus.
     */
    private void registerRegistries(IEventBus modEventBus) {
        REGISTRIES.forEach(registry -> registry.register(modEventBus));
    }

    /**
     * Register the mod's configs.
     */
    private void registerConfigs() {
        ModContainer modLoadingContext = ModLoadingContext.get().getActiveContainer();
        modLoadingContext.registerConfig(ModConfig.Type.COMMON, ButterfliesConfig.COMMON_CONFIG);
        modLoadingContext.registerConfig(ModConfig.Type.SERVER, ButterfliesConfig.SERVER_CONFIG);
    }
}
