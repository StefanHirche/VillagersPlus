package com.lion.villagersplus.client.renderer;

import com.lion.villagersplus.blockentities.OceanographerTableBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;

/**
 * NOTE (26.1.2 port): The renderer was previously drawing coral block models at runtime
 * via {@code BlockRenderDispatcher.getModelRenderer()} AND rendering live fish/axolotl
 * entities from bucket NBT (using mixins {@code EntityAccessorMixin}, {@code TropicalFishEntityInvoker}
 * and the {@code DuckBucketable} interface). 26.1.2 changed:
 *  - BlockEntityRenderer is now state-based (createRenderState / extractRenderState / submit)
 *    and uses {@link SubmitNodeCollector} instead of {@code MultiBufferSource}.
 *  - The block model rendering pipeline (BlockRenderDispatcher / BlockModelRenderer) was overhauled.
 *  - Item NBT for entity buckets moved to data components (ItemStack#getNbt and friends are gone).
 *  - TropicalFish bucket variant API and Axolotl variant API both changed.
 * Re-implementing this is a substantial task; this stub satisfies the new contract so the
 * mod compiles. See the original 1.20.1 source in version control for the previous renderer logic.
 */
public class OceanographerTableBlockEntityRenderer
        implements BlockEntityRenderer<OceanographerTableBlockEntity, BlockEntityRenderState> {

    public OceanographerTableBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
    }

    @Override
    public BlockEntityRenderState createRenderState() {
        return new BlockEntityRenderState();
    }

    @Override
    public void submit(BlockEntityRenderState state, PoseStack poseStack,
                       SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        // TODO: re-implement coral + fish-in-bucket rendering with new submit/render-state pipeline
    }
}
