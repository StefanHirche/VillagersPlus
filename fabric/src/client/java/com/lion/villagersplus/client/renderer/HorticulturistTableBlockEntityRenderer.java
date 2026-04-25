package com.lion.villagersplus.client.renderer;

import com.lion.villagersplus.blockentities.HorticulturistTableBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;

/**
 * NOTE (26.1.2 port): The renderer was previously drawing arbitrary block models
 * (flowers, including tall plants) at runtime through {@code BlockRenderDispatcher.getModelRenderer()}.
 * In 26.1.2 the BlockEntityRenderer contract is now state-based ({@code createRenderState},
 * {@code extractRenderState}, {@code submit}) and uses {@link SubmitNodeCollector}, and the
 * model-rendering pipeline has been overhauled. Re-implementing flower-on-table rendering is
 * a separate task; this stub satisfies the new contract so the mod compiles. See the original
 * 1.20.1 source in version control for the previous renderer logic.
 */
public class HorticulturistTableBlockEntityRenderer
        implements BlockEntityRenderer<HorticulturistTableBlockEntity, BlockEntityRenderState> {

    public HorticulturistTableBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
    }

    @Override
    public BlockEntityRenderState createRenderState() {
        return new BlockEntityRenderState();
    }

    @Override
    public void submit(BlockEntityRenderState state, PoseStack poseStack,
                       SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        // TODO: re-implement flower rendering with new submit/render-state pipeline
    }
}
