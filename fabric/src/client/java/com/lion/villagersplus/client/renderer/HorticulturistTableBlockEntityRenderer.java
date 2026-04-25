package com.lion.villagersplus.client.renderer;

import com.lion.villagersplus.blockentities.HorticulturistTableBlockEntity;
import com.lion.villagersplus.blocks.HorticulturistTableBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Renders the flowers stored in a {@link HorticulturistTableBlockEntity} on top of the table.
 *
 * <p>26.1.2 API notes: this follows the new state-based renderer contract — see
 * {@code CampfireRenderer}/{@code ShelfRenderer}/{@code BrushableBlockRenderer} for the canonical
 * pattern. Direct {@code BlockRenderDispatcher.renderSingleBlock} calls in {@code submit} are no
 * longer supported; instead we resolve each inventory {@link ItemStack} into an
 * {@link ItemStackRenderState} via {@link ItemModelResolver#updateForTopItem} during
 * {@code extractRenderState} and submit them through the {@link SubmitNodeCollector} in
 * {@code submit}. We use {@link ItemDisplayContext#FIXED}, which is the same context vanilla uses
 * for item frames / brushable blocks — for {@link net.minecraft.world.item.BlockItem}s this draws
 * the underlying block model (so the flower's actual cross-plane geometry is rendered).
 */
public class HorticulturistTableBlockEntityRenderer
        implements BlockEntityRenderer<HorticulturistTableBlockEntity,
                                       HorticulturistTableBlockEntityRenderer.RenderState> {

    /** Scale applied to small flowers so four fit on the table top comfortably. */
    private static final float SMALL_FLOWER_SCALE = 0.5F;

    /** Y offset of the table top (block units). */
    private static final float TABLE_TOP_Y = 1.0F;

    /** Block-local XZ offsets (in block units) for the four small-flower slots. */
    private static final float[][] SMALL_SLOT_OFFSETS = new float[][] {
            {0.25F, 0.25F},
            {0.75F, 0.25F},
            {0.25F, 0.75F},
            {0.75F, 0.75F},
    };

    private final ItemModelResolver itemModelResolver;

    public HorticulturistTableBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
        this.itemModelResolver = ctx.itemModelResolver();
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

        NonNullList<ItemStack> inventory = blockEntity.getInventory();
        int seed = (int) blockEntity.getBlockPos().asLong();

        for (int slot = 0; slot < state.flowers.length; slot++) {
            ItemStack stack = slot < inventory.size() ? inventory.get(slot) : ItemStack.EMPTY;
            if (stack.isEmpty()) {
                state.flowers[slot] = null;
            } else {
                ItemStackRenderState itemRenderState = state.flowers[slot];
                if (itemRenderState == null) {
                    itemRenderState = new ItemStackRenderState();
                    state.flowers[slot] = itemRenderState;
                }
                this.itemModelResolver.updateForTopItem(
                        itemRenderState,
                        stack,
                        ItemDisplayContext.FIXED,
                        blockEntity.getLevel(),
                        null,
                        seed + slot
                );
            }
        }
    }

    @Override
    public void submit(RenderState state,
                       PoseStack poseStack,
                       SubmitNodeCollector submitNodeCollector,
                       CameraRenderState camera) {
        if (state.isTallFlower) {
            ItemStackRenderState itemRenderState = state.flowers[0];
            if (itemRenderState != null && !itemRenderState.isEmpty()) {
                poseStack.pushPose();
                // Centre on the table top; FIXED context renders the BlockItem at unit size,
                // so the flower already sits on the surface (y = TABLE_TOP_Y) and the upper half
                // extends above as expected for tall plants.
                poseStack.translate(0.5F, TABLE_TOP_Y, 0.5F);
                itemRenderState.submit(
                        poseStack,
                        submitNodeCollector,
                        state.lightCoords,
                        OverlayTexture.NO_OVERLAY,
                        0
                );
                poseStack.popPose();
            }
            return;
        }

        for (int slot = 0; slot < state.flowers.length; slot++) {
            ItemStackRenderState itemRenderState = state.flowers[slot];
            if (itemRenderState == null || itemRenderState.isEmpty()) {
                continue;
            }
            float[] offset = SMALL_SLOT_OFFSETS[slot];
            poseStack.pushPose();
            poseStack.translate(offset[0], TABLE_TOP_Y, offset[1]);
            poseStack.scale(SMALL_FLOWER_SCALE, SMALL_FLOWER_SCALE, SMALL_FLOWER_SCALE);
            // After scale, the model's local origin (0,0,0) sits at the corner offset. Shift back
            // by half a unit on X/Z so the flower's footprint is centred on its slot point.
            poseStack.translate(-0.5F, 0.0F, -0.5F);
            itemRenderState.submit(
                    poseStack,
                    submitNodeCollector,
                    state.lightCoords,
                    OverlayTexture.NO_OVERLAY,
                    0
            );
            poseStack.popPose();
        }
    }

    /**
     * Render-state for the horticulturist table. Holds resolved {@link ItemStackRenderState}s
     * for up to four flower slots and the {@code IS_TALL_FLOWER} flag.
     */
    public static final class RenderState extends BlockEntityRenderState {
        public final ItemStackRenderState[] flowers = new ItemStackRenderState[4];
        public boolean isTallFlower;
    }
}
