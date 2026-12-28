package com.bokmcdok.butterflies;

import com.bokmcdok.butterflies.config.ButterfliesConfig;
import com.bokmcdok.butterflies.registries.*;
import java.util.List;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;

/**
 * Main mod class for Butterflies. Handles mod setup including registries, event listeners, and
 * configs.
 */
@Mod(ButterfliesMod.MOD_ID)
public final class ButterfliesMod {

    // The Mod's ID.
    public static final String MOD_ID = "butterflies";

    // The list of registries in the mod.
    private static final List<DeferredRegister<?>> REGISTRIES =
            List.of(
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
                    VillagerProfessionRegistry.VILLAGER_PROFESSIONS);

    /** Initialize and configure the mod. */
    public ButterfliesMod() {
        registerRegistries(FMLJavaModLoadingContext.get().getModEventBus());
        registerConfigs();
    }

    /**
     * Register the mod-specific registries.
     *
     * @param modEventBus The mod's event bus.
     */
    private void registerRegistries(IEventBus modEventBus) {
        REGISTRIES.forEach(registry -> registry.register(modEventBus));
    }

    /** Register the mod's configs. */
    private void registerConfigs() {
        ModLoadingContext modLoadingContext = ModLoadingContext.get();
        modLoadingContext.registerConfig(ModConfig.Type.COMMON, ButterfliesConfig.COMMON_CONFIG);
        modLoadingContext.registerConfig(ModConfig.Type.SERVER, ButterfliesConfig.SERVER_CONFIG);
    }
}
