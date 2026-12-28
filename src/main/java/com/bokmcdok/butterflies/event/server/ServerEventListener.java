package com.bokmcdok.butterflies.event.server;

import com.bokmcdok.butterflies.ButterfliesMod;
import com.bokmcdok.butterflies.butterfly_data.ButterflyDataLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Listens for events on starting a server. */
@Mod.EventBusSubscriber(modid = ButterfliesMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ServerEventListener {

    /**
     * Load butterfly mod-specific data when a level loads.
     *
     * @param event The level load event.
     */
    @SubscribeEvent
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {

        // Get the resource manager.
        MinecraftServer server = event.getServer();
        ResourceManager resourceManager;
        if (server == null) {
            resourceManager = Minecraft.getInstance().getResourceManager();
        } else {
            resourceManager = server.getResourceManager();
        }

        ButterflyDataLoader.load(resourceManager);
    }
}
