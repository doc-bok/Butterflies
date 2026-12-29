package com.bokmcdok.butterflies.client.gui.screens;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Wrapper for opening client screens to keep client code isolated. */
@OnlyIn(Dist.CLIENT)
public final class ClientScreens {

    /**
     * Opens the specified screen.
     *
     * @param screen The screen to open.
     */
    public static void open(Screen screen) {
        Minecraft.getInstance().setScreen(screen);
    }
}
