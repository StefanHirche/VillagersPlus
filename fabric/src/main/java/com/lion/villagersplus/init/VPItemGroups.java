package com.lion.villagersplus.init;

import com.lion.villagersplus.VillagersPlus;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class VPItemGroups {

    public static final ResourceKey<CreativeModeTab> ITEM_GROUP = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath(VillagersPlus.MOD_ID, "group"));

    public static void init() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ITEM_GROUP,
                FabricCreativeModeTab.builder()
                        .title(Component.literal("VillagersPlus"))
                        .icon(() -> new ItemStack(VPItems.MANGROVE_HORTICULTURIST_TABLE_BLOCK.get()))
                        .displayItems((context, output) -> {
                            output.accept(VPItems.OAK_HORTICULTURIST_TABLE_BLOCK.get());
                            output.accept(VPItems.BIRCH_HORTICULTURIST_TABLE_BLOCK.get());
                            output.accept(VPItems.SPRUCE_HORTICULTURIST_TABLE_BLOCK.get());
                            output.accept(VPItems.DARK_OAK_HORTICULTURIST_TABLE_BLOCK.get());
                            output.accept(VPItems.JUNGLE_HORTICULTURIST_TABLE_BLOCK.get());
                            output.accept(VPItems.ACACIA_HORTICULTURIST_TABLE_BLOCK.get());
                            output.accept(VPItems.MANGROVE_HORTICULTURIST_TABLE_BLOCK.get());
                            output.accept(VPItems.CRIMSON_HORTICULTURIST_TABLE_BLOCK.get());
                            output.accept(VPItems.WARPED_HORTICULTURIST_TABLE_BLOCK.get());
                            output.accept(VPItems.CHERRY_HORTICULTURIST_TABLE_BLOCK.get());
                            output.accept(VPItems.BAMBOO_HORTICULTURIST_TABLE_BLOCK.get());
                            output.accept(VPItems.OCEANOGRAPHER_TABLE_BLOCK.get());
                            output.accept(VPItems.ALCHEMIST_TABLE_BLOCK.get());
                            output.accept(VPItems.OCCULTIST_TABLE_BLOCK.get());
                        })
                        .build());
    }
}
