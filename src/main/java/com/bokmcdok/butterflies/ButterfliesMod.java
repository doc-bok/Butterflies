package com.bokmcdok.butterflies;

import com.bokmcdok.butterflies.config.ButterfliesConfig;
import com.bokmcdok.butterflies.event.ForgeEventListener;
import com.bokmcdok.butterflies.event.ModEventListener;
import com.bokmcdok.butterflies.event.entity.EntityEventListener;
import com.bokmcdok.butterflies.event.entity.living.LivingEventListener;
import com.bokmcdok.butterflies.event.entity.living.MobSpawnEventListener;
import com.bokmcdok.butterflies.event.entity.player.PlayerEventListener;
import com.bokmcdok.butterflies.event.server.ServerEventListener;
import com.bokmcdok.butterflies.event.lifecycle.LifecycleEventListener;
import com.bokmcdok.butterflies.event.network.NetworkEventListener;
import com.bokmcdok.butterflies.event.village.VillageEventListener;
import com.bokmcdok.butterflies.event.world.level.LevelEventListener;
import com.bokmcdok.butterflies.registries.*;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;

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
    @SuppressWarnings("removal")
    public ButterfliesMod() {
        // Create a banner pattern
        BannerPattern.create("BUTTERFLY", "banner_pattern_butterfly", "banner_pattern_butterfly", true);

        registerRegistries(FMLJavaModLoadingContext.get().getModEventBus());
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
    @SuppressWarnings("removal")
    private void registerConfigs() {
        ModLoadingContext modLoadingContext = ModLoadingContext.get();
        modLoadingContext.registerConfig(ModConfig.Type.COMMON, ButterfliesConfig.COMMON_CONFIG);
        modLoadingContext.registerConfig(ModConfig.Type.SERVER, ButterfliesConfig.SERVER_CONFIG);
    }
}
