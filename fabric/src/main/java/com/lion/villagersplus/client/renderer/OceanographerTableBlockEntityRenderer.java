package com.lion.villagersplus.client.renderer;

import com.lion.villagersplus.blockentities.OceanographerTableBlockEntity;
import com.lion.villagersplus.blocks.OceanographerTableBlock;
import com.lion.villagersplus.mixin.EntityAccessorMixin;
import com.lion.villagersplus.mixin.TropicalFishEntityInvoker;
import com.lion.villagersplus.util.DuckBucketable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.CoralFanBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.TropicalFish;
import net.minecraft.world.item.EntityBucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.DyeColor;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.core.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class OceanographerTableBlockEntityRenderer implements BlockEntityRenderer<OceanographerTableBlockEntity> {
    private final BlockRenderDispatcher manager;
    private final EntityRenderDispatcher entityRenderDispatcher;
    private float prevValue = 0.0F;

    private float[] xOffset = new float[]{0.06F, 1.5F, 1.3F, 0.1F};
    private final float[] yOffsetNorth = new float[]{0.45F, 0.75F, 0.3F, 0.45F};
    private final float[] yOffsetSouth = new float[]{0.75F, 0.45F, 0.45F, 0.3F};
    private final float[] yOffsetEast = new float[]{0.45F, 0.3F, 0.45F, 0.75F};
    private final float[] yOffsetWest = new float[]{0.3F, 0.45F, 0.75F, 0.45F};
    private float[] zOffset = new float[]{0.06F, 1.5F, 0.3F, 1.45F};

    private float[] xOffsetFan = new float[]{0.2F, 1.25F, 1.2F, 0.2F};
    private float[] zOffsetFan = new float[]{0.17F, 1.25F, 0.3F, 1.2F};

    public OceanographerTableBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
        this.manager = ctx.getRenderManager();
        this.entityRenderDispatcher = ctx.getEntityRenderDispatcher();
    }

    public void render(OceanographerTableBlockEntity blockEntity, float f, PoseStack matrixStack, MultiBufferSource vertexConsumerProvider, int i, int j) {
        BlockState blockState = blockEntity.getCachedState();
        BlockPos pos = blockEntity.getPos();
        World world = blockEntity.getWorld();
        DefaultedList<ItemStack> defaultedList = blockEntity.getInventory();

        if (blockState.getBlock() instanceof OceanographerTableBlock) {
            float rotation = 0;
            float[] yOffset = new float[4];
            switch (blockState.get(OceanographerTableBlock.FACING)) {
                case EAST -> {
                    rotation = 90.0F;
                    yOffset = yOffsetEast;
                    xOffset = new float[]{0.06F, 1.5F, 1.3F, 0.015F}; // offset adjustments
                    zOffset = new float[]{0.06F, 1.5F, 0.3F, 1.5F};
                    xOffsetFan = new float[]{0.2F, 1.25F, 1.2F, 0.115F};
                    zOffsetFan = new float[]{0.17F, 1.25F, 0.3F, 1.3F};
                }
                case WEST -> {
                    rotation = 270.0F;
                    yOffset = yOffsetWest;
                    xOffset = new float[]{0.06F, 1.5F, 1.55F, 0.1F}; // offset adjustments
                    zOffset = new float[]{0.06F, 1.5F, 0.15F, 1.45F};
                    xOffsetFan = new float[]{0.2F, 1.25F, 1.45F, 0.2F};
                    zOffsetFan = new float[]{0.17F, 1.25F, 0.15F, 1.2F};
                }
                case NORTH -> {
                    rotation = 180.0F;
                    yOffset = yOffsetNorth;
                }
                case SOUTH -> {
                    rotation = 0.0F;
                    yOffset = yOffsetSouth;
                }
            }

            for (int it = 0; it < 4; it++) {
                matrixStack.push();
                Block coral = Block.getBlockFromItem(defaultedList.get(it).getItem());
                Vec3 offset = coral.getDefaultState().getModelOffset(world, pos);
                matrixStack.scale(0.4F, 0.4F, 0.4F);
                if (coral instanceof CoralFanBlock) {
                    matrixStack.translate(-offset.x + xOffsetFan[it], -offset.y + yOffset[it], -offset.z + zOffsetFan[it]);
                } else {
                    matrixStack.translate(-offset.x + xOffset[it], -offset.y + yOffset[it], -offset.z + zOffset[it]);
                }
                renderCoral(coral, world, pos, matrixStack, vertexConsumerProvider, j);
                matrixStack.pop();
            }

            ItemStack itemStack = defaultedList.get(4);
            if (itemStack.getItem() instanceof EntityBucketItem bucketItem) {
                EntityType<?> type = ((DuckBucketable)bucketItem).getEntityType();
                if (type != null) {
                    Entity fish = type.create(world);

                    if (fish != null && itemStack.getNbt() != null) {
                        if (fish instanceof Axolotl axolotl && itemStack.getNbt().contains("Variant")) {
                            axolotl.setVariant(Axolotl.Variant.byId(itemStack.getNbt().getInt("Variant")));
                        }

                        if (fish instanceof TropicalFish && itemStack.getNbt().contains("BucketVariantTag")) {
                            fish.readNbt(itemStack.getOrCreateNbt());

                            int id = itemStack.getNbt().getInt("BucketVariantTag");
                            DyeColor pattern = TropicalFish.getPatternDyeColor(id);
                            DyeColor base = TropicalFish.getBaseDyeColor(id);
                            TropicalFish.Variant variant = new TropicalFish.Variant(TropicalFish.getVariety(id), base, pattern);
                            ((TropicalFishEntityInvoker) fish).setTropicalFishVariantMixin(variant.getId());
                        }
                    }

                    matrixStack.push();

                    if (fish != null && world != null) {
                        ((EntityAccessorMixin)fish).setTouchingWater(true);

                        long time = world.getTime();
                        float g = 0.53125F;
                        float h = Math.max(fish.getWidth(), fish.getHeight());
                        if ((double) h > 1.0D) {
                            g /= h;
                        }

                        float k = MathHelper.sin(time * 0.1F) / 2.0F + 0.5F;
                        k += k * k;
                        matrixStack.translate(0.5D, (double) (0.5F + k * 0.05F), 0.5D);

                        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(rotation));
                        Vector3f vec3f = new Vector3f(0.5F, 1.0F, 0.5F);
                        vec3f.normalize();
                        matrixStack.multiply((new Quaternionf()).rotationAxis(h * 0.017453292F, vec3f));
                        matrixStack.scale(g, g, g);
                        matrixStack.translate(0.0D, -0.2F, 0.0D);

                        if (!(fish instanceof Axolotl axolotlEntity)) {
                            f = (float) world.getTime() / 4;

                            this.entityRenderDispatcher.render(fish, 0.0D, 0.0D, 0.0D, 0.0F, f, matrixStack, vertexConsumerProvider, i);
                        } else {
                            matrixStack.scale(0.8F, 0.8F, 0.8F);

                            float animationProgress = world.getTime() % 20 / 20.0F;
                            float targetValue = 2.15F * MathHelper.sin(animationProgress * (float) Math.PI * 4F);
                            float smoothedValue = prevValue + 0.002F * (targetValue - prevValue);
                            prevValue = smoothedValue;

                            if (Minecraft.getInstance().isPaused()) {
                                smoothedValue = 0.0F;
                                prevValue = 0.0F;
                            }

                            this.entityRenderDispatcher.getRenderer(axolotlEntity).render(axolotlEntity, 0.0F, smoothedValue, matrixStack, vertexConsumerProvider, i);
                        }
                    }

                    matrixStack.pop();
                }
            }
        }
    }

    private void renderCoral(Block coral, World world, BlockPos pos, PoseStack matrixStack, MultiBufferSource vertexConsumerProvider, int overlay) {
        this.manager.getModelRenderer().render(world, this.manager.getModel(coral.getDefaultState()), coral.getDefaultState(), pos, matrixStack, vertexConsumerProvider.getBuffer(RenderType.getCutoutMipped()), false, Random.create(), coral.getDefaultState().getRenderingSeed(pos), overlay);
    }
}

