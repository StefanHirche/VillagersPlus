package com.lion.villagersplus.init;

import com.lion.villagersplus.VillagersPlus;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.Identifier;


public class VPTags {
    public static final TagKey<Item> TALL_PLANTABLE_ITEMS = TagKey.of(RegistryKeys.ITEM, new Identifier(VillagersPlus.MOD_ID, "flower_tub_tall_plantable_items"));
    public static final TagKey<Item> SMALL_PLANTABLE_ITEMS = TagKey.of(RegistryKeys.ITEM, new Identifier(VillagersPlus.MOD_ID, "flower_tub_small_plantable_items"));

    public static final TagKey<Item> AQUARIUM_PLANTABLE_ITEMS = TagKey.of(RegistryKeys.ITEM, new Identifier(VillagersPlus.MOD_ID, "aquarium_plantable_items"));
}
