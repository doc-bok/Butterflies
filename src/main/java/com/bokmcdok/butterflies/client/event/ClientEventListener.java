package com.bokmcdok.butterflies.client.event;

import com.bokmcdok.butterflies.ButterfliesMod;
import com.bokmcdok.butterflies.butterfly_data.ButterflyInfo;
import com.bokmcdok.butterflies.client.model.*;
import com.bokmcdok.butterflies.client.renderer.blockentity.ButterflyFeederEntityRenderer;
import com.bokmcdok.butterflies.client.renderer.entity.*;
import com.bokmcdok.butterflies.registries.BlockEntityTypeRegistry;
import com.bokmcdok.butterflies.registries.ButterflyEntityTypeRegistry;
import com.bokmcdok.butterflies.registries.EntityTypeRegistry;
import com.bokmcdok.butterflies.registries.PeacemakerEntityTypeRegistry;
import com.bokmcdok.butterflies.world.entity.animal.Butterfly;
import com.bokmcdok.butterflies.world.entity.animal.ButterflyEgg;
import com.bokmcdok.butterflies.world.entity.animal.Caterpillar;
import com.bokmcdok.butterflies.world.entity.animal.Chrysalis;
import com.bokmcdok.butterflies.world.entity.decoration.ButterflyScroll;
import java.util.List;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

/** Listens for client only events. */
@Mod.EventBusSubscriber(
        modid = ButterfliesMod.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT)
public class ClientEventListener {

    /**
     * Registers models to be used for rendering
     *
     * @param event The event information
     */
    @SubscribeEvent
    public static void onRegisterLayerDefinitions(
            EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(
                ButterflyModel.LAYER_LOCATION, ButterflyModel::createBodyLayer);
        event.registerLayerDefinition(
                ButterflyModel.DETAILED_LAYER_LOCATION, ButterflyModel::createDetailedBodyLayer);
        event.registerLayerDefinition(
                CaterpillarModel.LAYER_LOCATION, CaterpillarModel::createBodyLayer);
        event.registerLayerDefinition(
                ChrysalisModel.LAYER_LOCATION, ChrysalisModel::createBodyLayer);
        event.registerLayerDefinition(
                ButterflyEggModel.LAYER_LOCATION, ButterflyEggModel::createBodyLayer);
        event.registerLayerDefinition(
                ButterflyScrollModel.LAYER_LOCATION, ButterflyScrollModel::createBodyLayer);
        event.registerLayerDefinition(
                ButterflyGolemModel.LAYER_LOCATION, ButterflyGolemModel::createBodyLayer);
        event.registerLayerDefinition(
                HummingbirdMothModel.LAYER_LOCATION, HummingbirdMothModel::createBodyLayer);
        event.registerLayerDefinition(
                PeacemakerButterflyModel.LAYER_LOCATION, PeacemakerButterflyModel::createBodyLayer);
        event.registerLayerDefinition(
                PeacemakerCowModel.LAYER_LOCATION, PeacemakerCowModel::createBodyLayer);
    }

    /**
     * Register the renderers for our entities
     *
     * @param event The event information
     */
    @SubscribeEvent
    public static void onRegisterRenderers(final EntityRenderersEvent.RegisterRenderers event) {
        // Register the butterfly renderers.
        List<RegistryObject<EntityType<Butterfly>>> butterflies =
                ButterflyEntityTypeRegistry.BUTTERFLIES;
        for (int i = 0; i < butterflies.size(); ++i) {

            // Get the renderer provider.
            EntityRendererProvider<Butterfly> rendererProvider =
                    getButterflyEntityRendererProvider(i);

            // Register the selected renderer provider.
            event.registerEntityRenderer(butterflies.get(i).get(), rendererProvider);
        }

        // Register the butterfly egg renderers.
        for (RegistryObject<EntityType<ButterflyEgg>> i :
                ButterflyEntityTypeRegistry.BUTTERFLY_EGGS) {
            event.registerEntityRenderer(i.get(), ButterflyEggRenderer::new);
        }

        // Register the butterfly feeder renderer.
        event.registerBlockEntityRenderer(
                BlockEntityTypeRegistry.BUTTERFLY_FEEDER.get(), ButterflyFeederEntityRenderer::new);

        // Register the butterfly golem renderer.
        event.registerEntityRenderer(
                EntityTypeRegistry.BUTTERFLY_GOLEM.get(), ButterflyGolemRenderer::new);

        // Register the butterfly scroll renderers.
        event.registerEntityRenderer(
                EntityTypeRegistry.BUTTERFLY_SCROLL.get(), ButterflyScrollRenderer::new);

        List<RegistryObject<EntityType<ButterflyScroll>>> scrolls =
                EntityTypeRegistry.BUTTERFLY_SCROLLS;
        for (RegistryObject<EntityType<ButterflyScroll>> scroll : scrolls) {
            event.registerEntityRenderer(scroll.get(), ButterflyScrollRenderer::new);
        }

        // Register the caterpillar renderers.
        for (RegistryObject<EntityType<Caterpillar>> i : ButterflyEntityTypeRegistry.CATERPILLARS) {
            event.registerEntityRenderer(i.get(), CaterpillarRenderer::new);
        }

        // Register the chrysalis renderers.
        for (RegistryObject<EntityType<Chrysalis>> i : ButterflyEntityTypeRegistry.CHRYSALISES) {
            event.registerEntityRenderer(i.get(), ChrysalisRenderer::new);
        }

        // Register the peacemaker renderers.
        event.registerEntityRenderer(
                PeacemakerEntityTypeRegistry.PEACEMAKER_BUTTERFLY.get(),
                PeacemakerButterflyRenderer::new);
        event.registerEntityRenderer(
                PeacemakerEntityTypeRegistry.PEACEMAKER_COW.get(), PeacemakerCowRenderer::new);
        event.registerEntityRenderer(
                PeacemakerEntityTypeRegistry.PEACEMAKER_EVOKER.get(), EvokerRenderer::new);
        event.registerEntityRenderer(
                PeacemakerEntityTypeRegistry.PEACEMAKER_ILLUSIONER.get(), IllusionerRenderer::new);
        event.registerEntityRenderer(
                PeacemakerEntityTypeRegistry.PEACEMAKER_PILLAGER.get(), PillagerRenderer::new);
        event.registerEntityRenderer(
                PeacemakerEntityTypeRegistry.PEACEMAKER_VILLAGER.get(), VillagerRenderer::new);
        event.registerEntityRenderer(
                PeacemakerEntityTypeRegistry.PEACEMAKER_VINDICATOR.get(), VindicatorRenderer::new);
        event.registerEntityRenderer(
                PeacemakerEntityTypeRegistry.PEACEMAKER_WANDERING_TRADER.get(),
                WanderingTraderRenderer::new);
        event.registerEntityRenderer(
                PeacemakerEntityTypeRegistry.PEACEMAKER_WITCH.get(), WitchRenderer::new);
    }

    /**
     * Get the render provider for the specified butterfly index.
     *
     * @param butterflyIndex The index of the butterfly.
     * @return The renderer provider to use.
     */
    private static @NotNull EntityRendererProvider<Butterfly> getButterflyEntityRendererProvider(
            int butterflyIndex) {
        switch (ButterflyInfo.getModelType(butterflyIndex)) {
            case GLOW -> {
                return GlowButterflyRenderer::new;
            }

            case HUMMINGBIRD -> {
                return HummingbirdMothRenderer::new;
            }

            case DETAILED -> {
                return DetailedButterflyRenderer::new;
            }

            default -> {
                return ButterflyRenderer::new;
            }
        }
    }
}
