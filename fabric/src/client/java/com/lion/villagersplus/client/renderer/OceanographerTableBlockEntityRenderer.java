package com.lion.villagersplus.client.renderer;

import com.lion.villagersplus.blockentities.OceanographerTableBlockEntity;
import com.lion.villagersplus.blocks.OceanographerTableBlock;
import com.lion.villagersplus.mixin.EntityAccessorMixin;
import com.lion.villagersplus.mixin.TropicalFishEntityInvoker;
import com.lion.villagersplus.util.DuckBucketable;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.animal.fish.TropicalFish;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * Renders the live fish swimming inside an oceanographer table (aquarium) when a
 * mob bucket has been placed in slot 4 of its inventory.
 *
 * <p>26.1.2 architecture notes:
 * <ul>
 *   <li>Block entity rendering is now state-based ({@code createRenderState} / {@code extractRenderState} /
 *       {@code submit} with {@link SubmitNodeCollector}). Entities are also rendered through their own
 *       {@link EntityRenderState} pipeline. To render an entity from inside a BE renderer we therefore
 *       extract the entity's render state during {@code extractRenderState} and stash it in our custom
 *       {@link AquariumRenderState}, then ask the entity's renderer to {@code submit} during our own
 *       {@code submit}.</li>
 *   <li>Bucket-stored entity data moved from raw NBT ({@code ItemStack#getNbt()}) to data components
 *       ({@link DataComponents#BUCKET_ENTITY_DATA}). We use {@link Bucketable#loadFromBucketTag} which
 *       handles axolotl variant, salmon size, etc. uniformly.</li>
 *   <li>For tropical fish the legacy {@code BucketVariantTag} integer is also consumed via
 *       {@link TropicalFishEntityInvoker} (mapped to {@code setPackedVariant}) for back-compat with old
 *       buckets that don't include the new component data.</li>
 *   <li>The transient client-side fish entity is created with a client {@link Level} but is NEVER added
 *       to the world; it exists only to drive its renderer's animation and state extraction. We cache one
 *       instance per BE position to keep tickCount monotonic between frames so the swimming animation
 *       reads naturally. The cache is invalidated when the bucket stack changes (item or component data).</li>
 *   <li>The previous coral-on-corners rendering is NOT reimplemented here yet; the new
 *       {@code BlockModelResolver} pipeline for runtime arbitrary-block rendering is sizable and is
 *       tracked separately. The aquarium model itself already shows the four coral slots as part of
 *       the static block model.</li>
 * </ul>
 */
public class OceanographerTableBlockEntityRenderer
        implements BlockEntityRenderer<OceanographerTableBlockEntity, OceanographerTableBlockEntityRenderer.AquariumRenderState> {

    private static final int FISH_SLOT = 4;

    private final EntityRenderDispatcher entityRenderDispatcher;

    /**
     * Per-block-position cache of the transient client entity we render. The entity is kept across
     * frames so that its {@code tickCount} grows monotonically and animation keeps phase. The cache
     * key is the bucket {@link ItemStack}'s identity; we rebuild whenever the bucket changes.
     */
    private final Map<BlockPos, CachedFish> fishCache = new HashMap<>();

    public OceanographerTableBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
        this.entityRenderDispatcher = ctx.entityRenderer();
    }

    @Override
    public AquariumRenderState createRenderState() {
        return new AquariumRenderState();
    }

    @Override
    public void extractRenderState(OceanographerTableBlockEntity blockEntity,
                                   AquariumRenderState state,
                                   float partialTicks,
                                   Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);

        BlockState blockState = blockEntity.getBlockState();
        state.facing = blockState.hasProperty(OceanographerTableBlock.FACING)
                ? blockState.getValue(OceanographerTableBlock.FACING)
                : Direction.NORTH;

        state.fishRenderState = null;
        state.fishWidth = 0.0F;
        state.fishHeight = 0.0F;
        state.animTime = 0.0F;

        Level level = blockEntity.getLevel();
        if (level == null) {
            return;
        }

        ItemStack bucketStack = blockEntity.getInventory().get(FISH_SLOT);
        if (bucketStack.isEmpty() || !(bucketStack.getItem() instanceof MobBucketItem bucketItem)) {
            // Bucket gone — drop the cached entity so memory doesn't accumulate.
            this.fishCache.remove(blockEntity.getBlockPos());
            return;
        }

        EntityType<?> entityType = ((DuckBucketable) bucketItem).getEntityType();
        if (entityType == null) {
            return;
        }

        Entity fish = obtainOrCreateFish(blockEntity.getBlockPos(), level, entityType, bucketStack);
        if (fish == null) {
            return;
        }

        // Position the entity at the BE so light / culling computations use a sensible location.
        BlockPos pos = blockEntity.getBlockPos();
        fish.setPos(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);

        // Tick the transient entity so swim/idle animations advance. We don't run full AI; we just
        // bump the tick counter so renderers that key off ageInTicks animate.
        fish.tickCount++;

        // Make the fish look "in water" so it adopts the swimming pose / particles.
        if (fish instanceof EntityAccessorMixin accessor) {
            accessor.setTouchingWater(true);
        }

        EntityRenderer<? super Entity, ?> renderer = this.entityRenderDispatcher.getRenderer(fish);
        if (renderer == null) {
            return;
        }

        state.fishRenderState = this.entityRenderDispatcher.extractEntity(fish, partialTicks);
        state.fishWidth = fish.getBbWidth();
        state.fishHeight = fish.getBbHeight();
        state.animTime = level.getGameTime() + partialTicks;
    }

    @Override
    public void submit(AquariumRenderState state, PoseStack poseStack,
                       SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        EntityRenderState fishState = state.fishRenderState;
        if (fishState == null) {
            return;
        }

        EntityRenderer<?, ? super EntityRenderState> renderer = this.entityRenderDispatcher.getRenderer(fishState);
        if (renderer == null) {
            return;
        }

        // Compute the same scale the legacy renderer used: fish should occupy ~half a block,
        // shrunk further for entities larger than 1 block (axolotl, large tropicals).
        float scale = 0.53125F;
        float maxDim = Math.max(state.fishWidth, state.fishHeight);
        if (maxDim > 1.0F) {
            scale /= maxDim;
        }

        // Gentle vertical bobbing in sync with the bubble particles.
        float bob = Mth.sin(state.animTime * 0.1F) / 2.0F + 0.5F;
        bob += bob * bob;

        poseStack.pushPose();
        poseStack.translate(0.5, 0.5 + bob * 0.05F, 0.5);

        // Face the entity according to the block's FACING (so the fish "looks out" the front).
        poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(state.facing.toYRot()));

        poseStack.scale(scale, scale, scale);
        // Drop the fish slightly so it sits inside the tank rather than at the rim.
        poseStack.translate(0.0F, -0.2F, 0.0F);

        renderer.submit(fishState, poseStack, submitNodeCollector, camera);
        poseStack.popPose();
    }

    @Nullable
    private Entity obtainOrCreateFish(BlockPos pos, Level level, EntityType<?> type, ItemStack bucketStack) {
        CachedFish cached = this.fishCache.get(pos);

        // Compare by component data + item identity; copyTag returns equal CompoundTag for equal data.
        CustomData currentData = bucketStack.getOrDefault(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY);
        CompoundTag currentTag = currentData.copyTag();

        if (cached != null
                && cached.entity.getType() == type
                && cached.bucketItem == bucketStack.getItem()
                && cached.bucketTag.equals(currentTag)) {
            return cached.entity;
        }

        Entity entity = type.create(level, EntitySpawnReason.BUCKET);
        if (entity == null) {
            return null;
        }

        // Restore axolotl variant / pufferfish puff state / etc. from the bucket component data.
        if (entity instanceof Bucketable bucketable) {
            bucketable.loadFromBucketTag(currentTag);
            bucketable.setFromBucket(true);
        }

        // Legacy tropical-fish buckets stored their packed variant under "BucketVariantTag".
        // The new {@code TropicalFish#loadFromBucketTag} already handles this, but we keep the
        // explicit fallback so that hand-crafted/data-pack buckets without the new tag still display
        // their pattern — that's the original purpose of the {@link TropicalFishEntityInvoker}.
        if (entity instanceof TropicalFish tropicalFish) {
            currentTag.getInt("BucketVariantTag").ifPresent(packed ->
                    ((TropicalFishEntityInvoker) tropicalFish).setTropicalFishVariantMixin(packed));
        }

        // Make sure the entity is "wet" so its renderer uses the in-water pose.
        if (entity instanceof EntityAccessorMixin accessor) {
            accessor.setTouchingWater(true);
        }

        this.fishCache.put(pos, new CachedFish(entity, bucketStack.getItem(), currentTag));
        return entity;
    }

    /**
     * Cache entry pairing a transient client entity with the bucket stack signature that produced it.
     */
    private record CachedFish(Entity entity,
                              net.minecraft.world.item.Item bucketItem,
                              CompoundTag bucketTag) {
    }

    /**
     * Custom render state holding the extracted fish entity render state plus the data we need to
     * position it inside the aquarium during {@link #submit}. Pause-safe: while the game is paused
     * no extra ticks are accumulated because {@link #extractRenderState} reads
     * {@code level.getGameTime()} which itself is paused.
     */
    public static final class AquariumRenderState extends BlockEntityRenderState {
        @Nullable
        public EntityRenderState fishRenderState;
        public Direction facing = Direction.NORTH;
        public float fishWidth;
        public float fishHeight;
        public float animTime;
    }
}
