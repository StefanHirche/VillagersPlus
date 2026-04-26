package com.lion.villagersplus.client.renderer;

import com.lion.villagersplus.blockentities.HorticulturistTableBlockEntity;
import com.lion.villagersplus.blocks.HorticulturistTableBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Renders the flowers stored in a {@link HorticulturistTableBlockEntity} on top of the table.
 *
 * <p>26.1.2 API notes: this follows the new state-based renderer contract. Flowers are
 * resolved as <em>block models</em> (not item models) so the cross-plane geometry of vanilla
 * flowers renders properly in 3D — same path vanilla {@code FlowerPotBlock} uses, except we
 * resolve the model at runtime per inventory slot via {@link BlockModelResolver} instead of
 * baking each variant into a static block-model file.
 *
 * <p>Each inventory {@link ItemStack} is cast to a {@link BlockItem} and its default
 * {@link BlockState} is fed to {@code blockModelResolver.update(...)} during
 * {@code extractRenderState}; the resulting {@link BlockModelRenderState} is submitted via
 * {@link SubmitNodeCollector} in {@code submit}. Non-{@code BlockItem} inventory entries are
 * skipped (currently impossible — both plant tags only contain block items).
 *
 * <p>Light: we override the default {@code lightCoords} (which {@code extractBase} computes from
 * this block's own position — a solid block, so dark interior) with light from the air block above
 * the table, where the flower actually sits. Without this override, flowers render almost-black.
 */
public class HorticulturistTableBlockEntityRenderer
        implements BlockEntityRenderer<HorticulturistTableBlockEntity,
                                       HorticulturistTableBlockEntityRenderer.RenderState> {

    // --- Block model bounds (read once from
    //     `assets/villagersplus/models/block/<wood>_horticulturist_table.json`).
    //     The soil element is `{from:[2,0,2], to:[14,15,14]}` — so soil sits between the four
    //     corner posts (X/Z 0..2 and 14..16) and its top is one model-unit below the block top
    //     (Y=15). Numbers below convert from 16-unit model coords to 1.0-unit world coords. ---

    private static final float SOIL_MIN = 2F / 16F;     // 0.125
    private static final float SOIL_MAX = 14F / 16F;    // 0.875
    private static final float SOIL_TOP_Y = 15F / 16F;  // 0.9375


    // --- Slot grid: 4 small flowers in a 2×2 grid on the soil. Cell size + slot positions
    //     are derived from SOIL_MIN/MAX so layout follows the model.

    private static final int GRID_DIM = 2;
    private static final float SOIL_WIDTH = SOIL_MAX - SOIL_MIN;             // 0.75
    private static final float CELL = SOIL_WIDTH / GRID_DIM;                 // 0.375
    /** Per-flower scale: each flower fills its cell horizontally. */
    private static final float SMALL_FLOWER_SCALE = CELL;                    // 0.375

    /** Block-local XZ offsets (centers of the 4 cells), derived from the soil bounds. */
    private static final float[][] SMALL_SLOT_OFFSETS = new float[][] {
            {SOIL_MIN + 0.5F * CELL, SOIL_MIN + 0.5F * CELL},                // (0.3125, 0.3125)
            {SOIL_MIN + 1.5F * CELL, SOIL_MIN + 0.5F * CELL},                // (0.6875, 0.3125)
            {SOIL_MIN + 0.5F * CELL, SOIL_MIN + 1.5F * CELL},                // (0.3125, 0.6875)
            {SOIL_MIN + 1.5F * CELL, SOIL_MIN + 1.5F * CELL},                // (0.6875, 0.6875)
    };

    /** Tall flower scale: full block width, ~2 blocks tall (model is the lower half only). */
    private static final float TALL_FLOWER_SCALE = 1.0F;

    /** Single immutable display-context instance — vanilla {@code BlockDisplayContext.create()} is
     *  parameterless but returns a fresh instance each call, which would allocate per-frame. */
    private static final BlockDisplayContext DISPLAY_CONTEXT = BlockDisplayContext.create();

    private final BlockModelResolver blockModelResolver;

    public HorticulturistTableBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
        this.blockModelResolver = ctx.blockModelResolver();
    }

    @Override
    public RenderState createRenderState() {
        return new RenderState();
    }

    @Override
    public void extractRenderState(HorticulturistTableBlockEntity blockEntity,
                                   RenderState state,
                                   float partialTicks,
                                   Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);

        BlockState blockState = blockEntity.getBlockState();
        state.isTallFlower = blockState.getValue(HorticulturistTableBlock.IS_TALL_FLOWER);

        // Override default lightCoords (from the table block itself, which is solid → dark interior)
        // with light from the air block above, where the flower actually sits.
        Level level = blockEntity.getLevel();
        if (level != null) {
            state.lightCoords = LevelRenderer.getLightCoords(
                    LevelRenderer.BrightnessGetter.DEFAULT,
                    level,
                    blockState,
                    blockEntity.getBlockPos().above()
            );
        }

        NonNullList<ItemStack> inventory = blockEntity.getInventory();

        // Lazy-init the upper-half slot for tall flowers.
        if (state.tallFlowerUpper == null) {
            state.tallFlowerUpper = new BlockModelRenderState();
        }
        state.tallFlowerHasUpperHalf = false;

        for (int slot = 0; slot < state.flowers.length; slot++) {
            ItemStack stack = slot < inventory.size() ? inventory.get(slot) : ItemStack.EMPTY;
            BlockModelRenderState modelState = state.flowers[slot];
            if (modelState == null) {
                modelState = new BlockModelRenderState();
                state.flowers[slot] = modelState;
            }

            if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem blockItem)) {
                modelState.clear();
                continue;
            }

            BlockState plantState = blockItem.getBlock().defaultBlockState();
            this.blockModelResolver.update(modelState, plantState, DISPLAY_CONTEXT);

            // For tall flowers (sunflower, lilac, peony, rose bush, large fern, tall grass), the
            // BlockItem represents the LOWER half only. The upper half (flower head etc.) is the
            // SAME block with HALF=UPPER. Resolve and stash it so submit() can stack it on top.
            if (slot == 0 && state.isTallFlower
                    && plantState.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
                BlockState upperState = plantState.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER);
                this.blockModelResolver.update(state.tallFlowerUpper, upperState, DISPLAY_CONTEXT);
                state.tallFlowerHasUpperHalf = true;
            }
        }
    }

    @Override
    public void submit(RenderState state,
                       PoseStack poseStack,
                       SubmitNodeCollector submitNodeCollector,
                       CameraRenderState camera) {
        if (state.isTallFlower) {
            BlockModelRenderState lowerHalf = state.flowers[0];
            if (lowerHalf != null && !lowerHalf.isEmpty()) {
                // Lower half (stem with leaves) — sits on the soil.
                poseStack.pushPose();
                poseStack.translate(0.5F, SOIL_TOP_Y, 0.5F);
                poseStack.scale(TALL_FLOWER_SCALE, TALL_FLOWER_SCALE, TALL_FLOWER_SCALE);
                // Block models have origin at corner (0,0,0)..(1,1,1). Center horizontally on the
                // block midpoint by shifting -0.5 in X/Z. Y stays at 0 since the model already
                // starts at y=0 (we translated to soil top).
                poseStack.translate(-0.5F, 0.0F, -0.5F);
                lowerHalf.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
                poseStack.popPose();

                // Upper half (flower head) — only present for double plants like sunflower. Stacked
                // one block above the lower half so the full two-block plant is visible.
                if (state.tallFlowerHasUpperHalf
                        && state.tallFlowerUpper != null && !state.tallFlowerUpper.isEmpty()) {
                    poseStack.pushPose();
                    poseStack.translate(0.5F, SOIL_TOP_Y + TALL_FLOWER_SCALE, 0.5F);
                    poseStack.scale(TALL_FLOWER_SCALE, TALL_FLOWER_SCALE, TALL_FLOWER_SCALE);
                    poseStack.translate(-0.5F, 0.0F, -0.5F);
                    state.tallFlowerUpper.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
                    poseStack.popPose();
                }
            }
            return;
        }

        for (int slot = 0; slot < state.flowers.length; slot++) {
            BlockModelRenderState modelState = state.flowers[slot];
            if (modelState == null || modelState.isEmpty()) {
                continue;
            }
            float[] offset = SMALL_SLOT_OFFSETS[slot];
            poseStack.pushPose();
            poseStack.translate(offset[0], SOIL_TOP_Y, offset[1]);
            poseStack.scale(SMALL_FLOWER_SCALE, SMALL_FLOWER_SCALE, SMALL_FLOWER_SCALE);
            // Center horizontally on the slot point. Block model origin is the corner.
            poseStack.translate(-0.5F, 0.0F, -0.5F);
            modelState.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }
    }

    /**
     * Render-state for the horticulturist table. Holds a {@link BlockModelRenderState} per slot
     * (resolved from the slot's {@link BlockItem}) plus the {@code IS_TALL_FLOWER} flag.
     */
    public static final class RenderState extends BlockEntityRenderState {
        public final BlockModelRenderState[] flowers = new BlockModelRenderState[4];
        public boolean isTallFlower;
        /** Resolved upper-half block model (flower head) for double-plant tall flowers. */
        public BlockModelRenderState tallFlowerUpper;
        /** True when the current tall flower has a separate upper-half block (e.g. sunflower). */
        public boolean tallFlowerHasUpperHalf;
    }
}
