package com.lion.villagersplus.client.renderer;

import com.lion.villagersplus.blockentities.OceanographerTableBlockEntity;
import com.lion.villagersplus.blocks.OceanographerTableBlock;
import com.lion.villagersplus.mixin.EntityAccessorMixin;
import com.lion.villagersplus.util.DuckBucketable;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.animal.fish.TropicalFish;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BaseCoralFanBlock;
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
 *   <li>Bucket-stored entity data is split between two locations in MC 26.1.x:
 *       (a) {@link DataComponents#BUCKET_ENTITY_DATA} for misc fields (custom name, age, no-AI flag)
 *       — applied via {@link Bucketable#loadFromBucketTag};
 *       (b) per-type data components on the bucket ItemStack for variant data
 *       (TROPICAL_FISH_PATTERN/BASE_COLOR/PATTERN_COLOR, AXOLOTL_VARIANT, SALMON_SIZE, …) —
 *       applied via {@link Entity#applyComponentsFromItemStack(ItemStack)}, the same call vanilla
 *       MobBucketItem.spawn uses (through EntityType.createDefaultStackConfig).</li>
 *   <li>The transient client-side fish entity is created with a client {@link Level} but is NEVER added
 *       to the world; it exists only to drive its renderer's animation and state extraction. We cache one
 *       instance per BE position to keep tickCount monotonic between frames so the swimming animation
 *       reads naturally. The cache is invalidated when the bucket stack changes (item or component data).</li>
 *   <li>Coral/plant slots 0..3 are rendered via {@link BlockModelResolver} into per-slot
 *       {@link BlockModelRenderState}s, then submitted at fixed positions on the sand floor
 *       (rotated by FACING). Same pattern Horticulturist uses for its plant slots.</li>
 * </ul>
 */
public class OceanographerTableBlockEntityRenderer
        implements BlockEntityRenderer<OceanographerTableBlockEntity, OceanographerTableBlockEntityRenderer.AquariumRenderState> {

    private static final int FISH_SLOT = 4;

    // --- Coral/plant slot positions, ported verbatim from the legacy 1.20_multiloader renderer.
    //     The aquarium's static block model has irregular sand bumps (small mounds at varying
    //     heights) on different sides, so each FACING orientation gets its own Y array. Slots
    //     2 and 3 also need X/Z tweaks for EAST/WEST so the corals don't clip into the bumps.
    //     Values are in PRE-SCALE coordinates — translate happens AFTER scale(0.4) in poseStack.
    //     World position of a coral's model origin is therefore (0.4 * translate). ---

    private static final float CORAL_SCALE = 0.4F;

    /** Y offsets per FACING (slot index 0..3 → height above block bottom, pre-scale).
     *  Base values from legacy multiloader renderer + a global +0.15625 bump (= 1 model unit
     *  in world space after scale 0.4). Without the bump, normal corals and fans clipped 1 pixel
     *  into the sand floor in the 26.1.x BlockModelResolver path — sea pickle/seagrass were
     *  unaffected because their geometry doesn't reach the very bottom of the model. */
    private static final float Y_BUMP = 0.0390625F;  // 0.25 pixel world
    private static final float[] Y_OFFSET_NORTH = {0.45F + Y_BUMP, 0.75F + Y_BUMP, 0.3F + Y_BUMP, 0.45F + Y_BUMP};
    private static final float[] Y_OFFSET_SOUTH = {0.75F + Y_BUMP, 0.45F + Y_BUMP, 0.45F + Y_BUMP, 0.3F + Y_BUMP};
    private static final float[] Y_OFFSET_EAST  = {0.45F + Y_BUMP, 0.3F + Y_BUMP,  0.45F + Y_BUMP, 0.75F + Y_BUMP};
    private static final float[] Y_OFFSET_WEST  = {0.3F + Y_BUMP,  0.45F + Y_BUMP, 0.75F + Y_BUMP, 0.45F + Y_BUMP};

    /** X/Z offsets for coral BLOCKS (slot index 0..3, pre-scale). N/S share defaults; E/W tweak. */
    private static final float[] X_OFFSET_DEFAULT = {0.06F, 1.5F, 1.3F, 0.1F};
    private static final float[] Z_OFFSET_DEFAULT = {0.06F, 1.5F, 0.3F, 1.45F};
    private static final float[] X_OFFSET_EAST    = {0.06F, 1.5F, 1.3F,  0.015F};
    private static final float[] Z_OFFSET_EAST    = {0.06F, 1.5F, 0.3F,  1.5F};
    private static final float[] X_OFFSET_WEST    = {0.06F, 1.5F, 1.55F, 0.1F};
    private static final float[] Z_OFFSET_WEST    = {0.06F, 1.5F, 0.15F, 1.45F};

    /** X/Z offsets for coral FANS (smaller geometry, different anchor positions). */
    private static final float[] X_OFFSET_FAN_DEFAULT = {0.2F, 1.25F, 1.2F, 0.2F};
    private static final float[] Z_OFFSET_FAN_DEFAULT = {0.17F, 1.25F, 0.3F, 1.2F};
    private static final float[] X_OFFSET_FAN_EAST    = {0.2F, 1.25F, 1.2F,  0.115F};
    private static final float[] Z_OFFSET_FAN_EAST    = {0.17F, 1.25F, 0.3F, 1.3F};
    private static final float[] X_OFFSET_FAN_WEST    = {0.2F, 1.25F, 1.45F, 0.2F};
    private static final float[] Z_OFFSET_FAN_WEST    = {0.17F, 1.25F, 0.15F, 1.2F};

    private static final BlockDisplayContext DISPLAY_CONTEXT = BlockDisplayContext.create();

    private final EntityRenderDispatcher entityRenderDispatcher;
    private final BlockModelResolver blockModelResolver;

    /**
     * Per-block-position cache of the transient client entity we render. The entity is kept across
     * frames so that its {@code tickCount} grows monotonically and animation keeps phase. The cache
     * key is the bucket {@link ItemStack}'s identity; we rebuild whenever the bucket changes.
     */
    private final Map<BlockPos, CachedFish> fishCache = new HashMap<>();

    public OceanographerTableBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
        this.entityRenderDispatcher = ctx.entityRenderer();
        this.blockModelResolver = ctx.blockModelResolver();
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

        // Override default lightCoords (from the table block itself, which may have low interior
        // light) with light from the air block above. Without this, the fish entity inherits
        // near-zero light and renders as black-and-white silhouette. Same fix Horticulturist uses.
        Level level = blockEntity.getLevel();
        if (level != null) {
            state.lightCoords = LevelRenderer.getLightCoords(
                    LevelRenderer.BrightnessGetter.DEFAULT,
                    level,
                    blockState,
                    blockEntity.getBlockPos().above()
            );
        }

        state.fishRenderState = null;
        state.fishWidth = 0.0F;
        state.fishHeight = 0.0F;
        state.animTime = 0.0F;

        // Resolve coral / plant slots 0..3 as block models. Same path Horticulturist uses.
        // All entries in the aquarium_plantable_items tag are BlockItems (corals, fans, kelp,
        // seagrass, sea pickle). Track whether each slot is a fan, so submit() can pick the
        // right offset arrays.
        for (int slot = 0; slot < state.corals.length; slot++) {
            BlockModelRenderState modelState = state.corals[slot];
            if (modelState == null) {
                modelState = new BlockModelRenderState();
                state.corals[slot] = modelState;
            }
            ItemStack stack = blockEntity.getInventory().get(slot);
            if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem blockItem)) {
                modelState.clear();
                state.coralIsFan[slot] = false;
                continue;
            }
            this.blockModelResolver.update(modelState, blockItem.getBlock().defaultBlockState(), DISPLAY_CONTEXT);
            state.coralIsFan[slot] = blockItem.getBlock() instanceof BaseCoralFanBlock;
        }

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

        state.fishRenderState = this.entityRenderDispatcher.extractEntity(fish, partialTicks);
        // The transient client entity isn't placed in the world, so its renderer-computed
        // lightCoords are unusable. Override with the BE's lightCoords — same trick vanilla
        // TrialSpawnerRenderer.extractSpawnerData uses (state.displayEntity.lightCoords = state.lightCoords).
        state.fishRenderState.lightCoords = state.lightCoords;
        state.fishWidth = fish.getBbWidth();
        state.fishHeight = fish.getBbHeight();
        state.animTime = level.getGameTime() + partialTicks;
    }

    @Override
    public void submit(AquariumRenderState state, PoseStack poseStack,
                       SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        // Render corals / plants in slots 0..3. Per-facing offset arrays are baked from the
        // legacy multiloader renderer — they account for the static aquarium model's irregular
        // sand bumps. Note: scale(0.4) is applied BEFORE translate so the translate values are
        // in pre-scale coordinates (world position = 0.4 × translate value).
        float[] xOffsets;
        float[] zOffsets;
        float[] xOffsetsFan;
        float[] zOffsetsFan;
        float[] yOffsets;
        switch (state.facing) {
            case EAST -> {
                xOffsets = X_OFFSET_EAST;     zOffsets = Z_OFFSET_EAST;
                xOffsetsFan = X_OFFSET_FAN_EAST; zOffsetsFan = Z_OFFSET_FAN_EAST;
                yOffsets = Y_OFFSET_EAST;
            }
            case WEST -> {
                xOffsets = X_OFFSET_WEST;     zOffsets = Z_OFFSET_WEST;
                xOffsetsFan = X_OFFSET_FAN_WEST; zOffsetsFan = Z_OFFSET_FAN_WEST;
                yOffsets = Y_OFFSET_WEST;
            }
            case NORTH -> {
                xOffsets = X_OFFSET_DEFAULT;  zOffsets = Z_OFFSET_DEFAULT;
                xOffsetsFan = X_OFFSET_FAN_DEFAULT; zOffsetsFan = Z_OFFSET_FAN_DEFAULT;
                yOffsets = Y_OFFSET_NORTH;
            }
            default -> { // SOUTH (and any other direction — shouldn't occur)
                xOffsets = X_OFFSET_DEFAULT;  zOffsets = Z_OFFSET_DEFAULT;
                xOffsetsFan = X_OFFSET_FAN_DEFAULT; zOffsetsFan = Z_OFFSET_FAN_DEFAULT;
                yOffsets = Y_OFFSET_SOUTH;
            }
        }

        for (int slot = 0; slot < state.corals.length; slot++) {
            BlockModelRenderState modelState = state.corals[slot];
            if (modelState == null || modelState.isEmpty()) {
                continue;
            }
            boolean isFan = state.coralIsFan[slot];
            float xo = isFan ? xOffsetsFan[slot] : xOffsets[slot];
            float zo = isFan ? zOffsetsFan[slot] : zOffsets[slot];
            float yo = yOffsets[slot];
            poseStack.pushPose();
            poseStack.scale(CORAL_SCALE, CORAL_SCALE, CORAL_SCALE);
            poseStack.translate(xo, yo, zo);
            modelState.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }

        EntityRenderState fishState = state.fishRenderState;
        if (fishState == null) {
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

        // Use the dispatcher's submit (not renderer.submit directly) so that getRenderOffset,
        // shadow pieces, and fire-animation handling all run — same call vanilla SpawnerRenderer
        // makes via submitEntityInSpawner.
        this.entityRenderDispatcher.submit(fishState, camera, 0.0, 0.0, 0.0, poseStack, submitNodeCollector);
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

        // Apply ALL bucket-stored components onto the transient entity. Same call vanilla
        // MobBucketItem.spawn() makes (via EntityType.createDefaultStackConfig). Handles
        // per-type variant data: tropical-fish pattern/colors, axolotl variant, salmon size,
        // pufferfish puff state. Then BUCKET_ENTITY_DATA gets applied for remaining fields
        // (age, custom name, no-AI flag).
        entity.applyComponentsFromItemStack(bucketStack);
        if (entity instanceof Bucketable bucketable) {
            bucketable.loadFromBucketTag(currentTag);
            bucketable.setFromBucket(true);
        }

        // Creative-mode tropical-fish buckets have no variant components stored. Vanilla
        // MobBucketItem would call finalizeSpawn(BUCKET) which (for tropical fish) randomizes
        // a common variant — but finalizeSpawn requires a ServerLevel which we don't have on
        // the client. Replicate the variant-randomization manually so a fresh Creative bucket
        // shows a colored fish instead of the default white-on-white.
        if (entity instanceof TropicalFish && bucketStack.get(DataComponents.TROPICAL_FISH_PATTERN) == null) {
            TropicalFish.Variant variant = TropicalFish.COMMON_VARIANTS.get(
                    level.getRandom().nextInt(TropicalFish.COMMON_VARIANTS.size()));
            entity.setComponent(DataComponents.TROPICAL_FISH_PATTERN, variant.pattern());
            entity.setComponent(DataComponents.TROPICAL_FISH_BASE_COLOR, variant.baseColor());
            entity.setComponent(DataComponents.TROPICAL_FISH_PATTERN_COLOR, variant.patternColor());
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
        /** Resolved coral/plant block models for inventory slots 0..3. */
        public final BlockModelRenderState[] corals = new BlockModelRenderState[4];
        /** Per-slot flag indicating whether the resolved block is a coral fan (uses different
         *  X/Z offset arrays — fans have smaller geometry and need a tighter anchor point). */
        public final boolean[] coralIsFan = new boolean[4];
    }
}
