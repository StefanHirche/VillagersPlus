package com.lion.villagersplus.init;

import com.lion.villagersplus.VillagersPlus;
import com.google.common.collect.ImmutableSet;
import com.lion.villagersplus.init.VPPointOfInterestTypes;
import com.lion.villagersplus.platform.RegistryHelper;
import net.minecraft.world.item.Items;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.core.entry.RegistryEntry;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;

import java.util.function.Predicate;
import java.util.function.Supplier;

public class VPVillagerProfessions {

    public static void init() {
    }

    public static Supplier<VillagerProfession> HORTICULTURIST;
    public static Supplier<VillagerProfession> OCCULTIST;
    public static Supplier<VillagerProfession> OCEANOGRAPHER;
    public static Supplier<VillagerProfession> ALCHEMIST;

    public static final Predicate<RegistryEntry<PoiType>> HORTICULTURIST_PREDICATE = (registryEntry) -> registryEntry.value() ==
            VPPointOfInterestTypes.HORTICULTURIST_ACACIA_POI.get()
                    || registryEntry.value() == VPPointOfInterestTypes.HORTICULTURIST_BAMBOO_POI.get()
                    || registryEntry.value() == VPPointOfInterestTypes.HORTICULTURIST_OAK_POI.get()
                    || registryEntry.value() == VPPointOfInterestTypes.HORTICULTURIST_BIRCH_POI.get()
                    || registryEntry.value() == VPPointOfInterestTypes.HORTICULTURIST_CHERRY_POI.get()
                    || registryEntry.value() == VPPointOfInterestTypes.HORTICULTURIST_CRIMSON_POI.get()
                    || registryEntry.value() == VPPointOfInterestTypes.HORTICULTURIST_DARK_OAK_POI.get()
                    || registryEntry.value() == VPPointOfInterestTypes.HORTICULTURIST_JUNGLE_POI.get()
                    || registryEntry.value() == VPPointOfInterestTypes.HORTICULTURIST_MANGROVE_POI.get()
                    || registryEntry.value() == VPPointOfInterestTypes.HORTICULTURIST_SPRUCE_POI.get()
                    || registryEntry.value() == VPPointOfInterestTypes.HORTICULTURIST_WARPED_POI.get();

    static {
        HORTICULTURIST = RegistryHelper.registerVillagerProfession("horticulturist", () -> new VillagerProfession(
                VillagersPlus.createStringID("horticulturist"),
                HORTICULTURIST_PREDICATE,
                HORTICULTURIST_PREDICATE,
                ImmutableSet.of(), ImmutableSet.of(), SoundEvents.ENTITY_VILLAGER_WORK_FARMER
        ));

        OCCULTIST = RegistryHelper.registerVillagerProfession("occultist", () -> new VillagerProfession(
                VillagersPlus.createStringID("occultist"),
                holder -> holder.value().equals(VPPointOfInterestTypes.OCCULTIST_POI.get()),
                holder -> holder.value().equals(VPPointOfInterestTypes.OCCULTIST_POI.get()),
                ImmutableSet.of(), ImmutableSet.of(), SoundEvents.ENTITY_VILLAGER_WORK_CLERIC
        ));

        OCEANOGRAPHER = RegistryHelper.registerVillagerProfession("oceanographer", () -> new VillagerProfession(
                VillagersPlus.createStringID("oceanographer"),
                holder -> holder.value().equals(VPPointOfInterestTypes.OCEANOGRAPHER_POI.get()),
                holder -> holder.value().equals(VPPointOfInterestTypes.OCEANOGRAPHER_POI.get()),
                ImmutableSet.of(), ImmutableSet.of(), SoundEvents.ITEM_BUCKET_FILL
        ));

        ALCHEMIST = RegistryHelper.registerVillagerProfession("alchemist", () -> new VillagerProfession(
                VillagersPlus.createStringID("alchemist"),
                holder -> holder.value().equals(VPPointOfInterestTypes.ALCHEMIST_POI.get()),
                holder -> holder.value().equals(VPPointOfInterestTypes.ALCHEMIST_POI.get()),
                ImmutableSet.of(), ImmutableSet.of(), SoundEvents.ENTITY_VILLAGER_WORK_CLERIC
        ));
    }
}
