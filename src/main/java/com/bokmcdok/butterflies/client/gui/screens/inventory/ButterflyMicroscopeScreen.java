package com.bokmcdok.butterflies.client.gui.screens.inventory;

import com.bokmcdok.butterflies.client.gui.screens.ButterflyTextFormatter;
import com.bokmcdok.butterflies.client.texture.ButterflyTextures;
import com.bokmcdok.butterflies.world.inventory.ButterflyMicroscopeMenu;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;

/**
 * The GUI screen for a butterfly microscope.
 */
@OnlyIn(Dist.CLIENT)
public class ButterflyMicroscopeScreen extends AbstractContainerScreen<ButterflyMicroscopeMenu> {

    // The position of the scroll.
    private static final int SCROLL_SIZE = 192;
    private static final int SCROLL_X = -88;       // relative to leftPos
    private static final int SCROLL_Y = -32;       // relative to topPos

    // The position of the entire panel
    private static final int PANEL_X = 88;         // relative to leftPos

    // The text position and width.
    private static final int TEXT_X = 36;
    private static final int TEXT_Y = 18;
    private static final int TEXT_WIDTH = 114;

    // A cache for the page components.
    private List<FormattedCharSequence> cachedPageComponents = Collections.emptyList();

    // The currently cached page.
    private int cachedButterflyIndex = -1;

    /**
     * Construction
     * @param menu The menu.
     * @param inventory The player inventory.
     * @param title The menu title.
     */
    public ButterflyMicroscopeScreen(ButterflyMicroscopeMenu menu,
                                     Inventory inventory,
                                     Component title) {
        super(menu, inventory, title);

        this.imageHeight = 128;
        this.inventoryLabelY = this.imageHeight - 92;
        this.titleLabelX = 96;
        this.inventoryLabelX = 96;
    }

    /**
     * Render the tool tip.
     * @param guiGraphics The graphics object.
     * @param mouseX Mouse x-position.
     * @param mouseY Mouse y-position.
     * @param partialTick The number of partial ticks for this call.
     */
    @Override
    public void render(@NotNull PoseStack guiGraphics,
                       int mouseX,
                       int mouseY,
                       float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }

    /**
     * Update loop for the container.
     */
    @Override
    protected void containerTick() {
        super.containerTick();
        updatePageCache();
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
        return mouseX < guiLeft + SCROLL_X
                || mouseX >= guiLeft + PANEL_X + imageWidth
                || mouseY < guiTop + SCROLL_Y
                || mouseY >= guiTop + SCROLL_Y + SCROLL_SIZE;
    }

    /**
     * Render the background.
     * @param guiGraphics The graphics object.
     * @param unknown Unknown.
     * @param mouseX Mouse x-position.
     * @param mouseY Mouse y-position.
     */
    @Override
    protected void renderBg(@NotNull PoseStack guiGraphics,
                            float unknown,
                            int mouseX,
                            int mouseY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, ButterflyTextures.MICROSCOPE);

        this.blit(guiGraphics, leftPos + PANEL_X, topPos, 0, 0, this.imageWidth, this.imageHeight);

        int scrollX = leftPos + SCROLL_X;
        int scrollY = topPos + SCROLL_Y;

        RenderSystem.setShaderTexture(0, ButterflyTextures.SCROLL);
        this.blit(guiGraphics, scrollX, scrollY, 0, 0, SCROLL_SIZE, SCROLL_SIZE);
        int cachedPageSize = Math.min(128 / font.lineHeight, this.cachedPageComponents.size());
        for (int line = 0; line < cachedPageSize; ++line) {
            FormattedCharSequence formattedCharSequence = this.cachedPageComponents.get(line);
            this.font.draw(guiGraphics, formattedCharSequence, scrollX + TEXT_X, scrollY + TEXT_Y + line * font.lineHeight, 0xFF000000);
        }
    }

    /**
     * Update the page information based on the scroll under the microscope.
     */
    private void updatePageCache() {
        int index = this.menu.getButterflyScrollIndex();
        if (index == this.cachedButterflyIndex) {
            return;
        }

        this.cachedButterflyIndex = index;

        FormattedText text = index >= 0 ? ButterflyTextFormatter.getFormattedButterflyData(index) : null;
        this.cachedPageComponents = text != null
                ? this.font.split(text, TEXT_WIDTH)
                : Collections.emptyList();
    }
}
