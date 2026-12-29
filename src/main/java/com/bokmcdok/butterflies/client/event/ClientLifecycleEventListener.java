package com.bokmcdok.butterflies.client.event;

import com.bokmcdok.butterflies.ButterfliesMod;
import com.bokmcdok.butterflies.client.gui.screens.inventory.ButterflyFeederScreen;
import com.bokmcdok.butterflies.client.gui.screens.inventory.ButterflyMicroscopeScreen;
import com.bokmcdok.butterflies.registries.MenuTypeRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Events fired during the overall life cycle of the mod. */
@Mod.EventBusSubscriber(
        modid = ButterfliesMod.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT)
public class ClientLifecycleEventListener {

    /**
     * Register the screens with their respective menus.
     *
     * @param event The client setup event.
     */
    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(
                () ->
                        MenuScreens.register(
                                MenuTypeRegistry.BUTTERFLY_FEEDER_MENU.get(),
                                ButterflyFeederScreen::new));

        event.enqueueWork(
                () ->
                        MenuScreens.register(
                                MenuTypeRegistry.BUTTERFLY_MICROSCOPE_MENU.get(),
                                ButterflyMicroscopeScreen::new));
    }
}
