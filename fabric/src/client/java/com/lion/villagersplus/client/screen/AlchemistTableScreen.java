package com.lion.villagersplus.client.screen;

import com.lion.villagersplus.VillagersPlus;
import com.lion.villagersplus.menu.AlchemistTableMenu;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

/**
 * Client-side screen for the alchemist table. Lives in the client source set
 * because {@code splitEnvironmentSourceSets()} bans client classes
 * ({@link AbstractContainerScreen}, {@link GuiGraphicsExtractor}) from main.
 *
 * <p>Port notes (1.20.1 → 26.1.2):
 * <ul>
 *   <li>{@code HandledScreen} → {@link AbstractContainerScreen}; generic param
 *       is the new {@link AlchemistTableMenu}.</li>
 *   <li>{@code Identifier} ctor is private; use {@link Identifier#fromNamespaceAndPath}.</li>
 *   <li>{@code Text} → {@link Component}; {@code MathHelper} → {@link Mth}.</li>
 *   <li>{@code titleX} → {@code titleLabelX}; {@code textRenderer} → {@code font};
 *       {@code backgroundWidth/Height} → {@code imageWidth/imageHeight}.</li>
 *   <li>{@code DrawContext} is replaced by {@link GuiGraphicsExtractor} in the
 *       new "extract render state" rendering model. Background drawing moves
 *       from {@code drawBackground} into {@link #extractBackground}, and the
 *       texture is drawn via {@code blit(RenderPipelines.GUI_TEXTURED, …)}.</li>
 *   <li>{@code render}/{@code drawMouseoverTooltip}/{@code renderBackground}
 *       overrides are no longer needed — the base class wires up tooltips and
 *       slot rendering through {@code extractRenderState}.</li>
 * </ul>
 */
@Environment(EnvType.CLIENT)
public class AlchemistTableScreen extends AbstractContainerScreen<AlchemistTableMenu> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            VillagersPlus.MOD_ID, "textures/gui/container/alchemist_table.png");
    private static final int[] BUBBLE_PROGRESS = new int[]{29, 24, 20, 16, 11, 6, 0};

    public AlchemistTableScreen(AlchemistTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int xo = (this.width - this.imageWidth) / 2;
        int yo = (this.height - this.imageHeight) / 2;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, xo, yo, 0.0F, 0.0F,
                this.imageWidth, this.imageHeight, 256, 256);

        int fuel = this.menu.getFuel();
        int fuelWidth = Mth.clamp((18 * fuel + 20 - 1) / 20, 0, 18);
        if (fuelWidth > 0) {
            // Fuel-bar overlay: u=176, v=29 in alchemist_table.png (matches 1.20.1 atlas).
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE,
                    xo + 60, yo + 44, 176.0F, 29.0F, fuelWidth, 4, 256, 256);
        }

        int brewTime = this.menu.getBrewTime();
        if (brewTime > 0) {
            int progress = (int) (28.0F * (1.0F - (float) brewTime / 400.0F));
            if (progress > 0) {
                graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE,
                        xo + 97, yo + 16, 176.0F, 0.0F, 9, progress, 256, 256);
            }

            int bubble = BUBBLE_PROGRESS[brewTime / 2 % 7];
            if (bubble > 0) {
                graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE,
                        xo + 63, yo + 14 + 29 - bubble, 185.0F, (float) (29 - bubble),
                        12, bubble, 256, 256);
            }
        }
    }
}
