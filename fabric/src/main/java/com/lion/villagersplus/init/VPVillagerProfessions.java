package com.lion.villagersplus.init;

import com.google.common.collect.ImmutableSet;
import com.lion.villagersplus.VillagersPlus;
import com.lion.villagersplus.platform.RegistryHelper;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;

import java.util.function.Predicate;
import java.util.function.Supplier;

public class VPVillagerProfessions {

    public static void init() {
    }

    public static Supplier<VillagerProfession> HORTICULTURIST;
    public static Supplier<VillagerProfession> OCCULTIST;
    public static Supplier<VillagerProfession> OCEANOGRAPHER;
    public static Supplier<VillagerProfession> ALCHEMIST;

    public static final Predicate<Holder<PoiType>> HORTICULTURIST_PREDICATE = (holder) -> holder.value() ==
            VPPointOfInterestTypes.HORTICULTURIST_ACACIA_POI.get()
                    || holder.value() == VPPointOfInterestTypes.HORTICULTURIST_BAMBOO_POI.get()
                    || holder.value() == VPPointOfInterestTypes.HORTICULTURIST_OAK_POI.get()
                    || holder.value() == VPPointOfInterestTypes.HORTICULTURIST_BIRCH_POI.get()
                    || holder.value() == VPPointOfInterestTypes.HORTICULTURIST_CHERRY_POI.get()
                    || holder.value() == VPPointOfInterestTypes.HORTICULTURIST_CRIMSON_POI.get()
                    || holder.value() == VPPointOfInterestTypes.HORTICULTURIST_DARK_OAK_POI.get()
                    || holder.value() == VPPointOfInterestTypes.HORTICULTURIST_JUNGLE_POI.get()
                    || holder.value() == VPPointOfInterestTypes.HORTICULTURIST_MANGROVE_POI.get()
                    || holder.value() == VPPointOfInterestTypes.HORTICULTURIST_SPRUCE_POI.get()
                    || holder.value() == VPPointOfInterestTypes.HORTICULTURIST_WARPED_POI.get();

    private static Component name(String id) {
        return Component.translatable("entity." + VillagersPlus.MOD_ID + ".villager." + id);
    }

    static {
        HORTICULTURIST = RegistryHelper.registerVillagerProfession("horticulturist", () -> new VillagerProfession(
                name("horticulturist"),
                HORTICULTURIST_PREDICATE,
                HORTICULTURIST_PREDICATE,
                ImmutableSet.of(),
                ImmutableSet.of(),
                SoundEvents.VILLAGER_WORK_FARMER,
                Int2ObjectMap.ofEntries()
        ));

        OCCULTIST = RegistryHelper.registerVillagerProfession("occultist", () -> new VillagerProfession(
                name("occultist"),
                holder -> holder.value().equals(VPPointOfInterestTypes.OCCULTIST_POI.get()),
                holder -> holder.value().equals(VPPointOfInterestTypes.OCCULTIST_POI.get()),
                ImmutableSet.of(),
                ImmutableSet.of(),
                SoundEvents.VILLAGER_WORK_CLERIC,
                Int2ObjectMap.ofEntries()
        ));

        OCEANOGRAPHER = RegistryHelper.registerVillagerProfession("oceanographer", () -> new VillagerProfession(
                name("oceanographer"),
                holder -> holder.value().equals(VPPointOfInterestTypes.OCEANOGRAPHER_POI.get()),
                holder -> holder.value().equals(VPPointOfInterestTypes.OCEANOGRAPHER_POI.get()),
                ImmutableSet.of(),
                ImmutableSet.of(),
                SoundEvents.BUCKET_FILL,
                Int2ObjectMap.ofEntries()
        ));

        ALCHEMIST = RegistryHelper.registerVillagerProfession("alchemist", () -> new VillagerProfession(
                name("alchemist"),
                holder -> holder.value().equals(VPPointOfInterestTypes.ALCHEMIST_POI.get()),
                holder -> holder.value().equals(VPPointOfInterestTypes.ALCHEMIST_POI.get()),
                ImmutableSet.of(),
                ImmutableSet.of(),
                SoundEvents.VILLAGER_WORK_CLERIC,
                Int2ObjectMap.ofEntries()
        ));
    }
}
