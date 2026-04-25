package com.lion.villagersplus.init;

import com.google.common.collect.ImmutableSet;
import com.lion.villagersplus.VillagersPlus;
import com.lion.villagersplus.platform.RegistryHelper;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.trading.TradeSet;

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

    /** Build the level → trade_set ResourceKey map for a profession. */
    private static Int2ObjectMap<ResourceKey<TradeSet>> tradeSetsFor(String profession) {
        Int2ObjectOpenHashMap<ResourceKey<TradeSet>> m = new Int2ObjectOpenHashMap<>(5);
        for (int level = 1; level <= 5; level++) {
            m.put(level, ResourceKey.create(Registries.TRADE_SET,
                    Identifier.fromNamespaceAndPath(VillagersPlus.MOD_ID, profession + "/level_" + level)));
        }
        return Int2ObjectMaps.unmodifiable(m);
    }

    static {
        HORTICULTURIST = RegistryHelper.registerVillagerProfession("horticulturist", () -> new VillagerProfession(
                name("horticulturist"),
                HORTICULTURIST_PREDICATE,
                HORTICULTURIST_PREDICATE,
                ImmutableSet.of(),
                ImmutableSet.of(),
                SoundEvents.VILLAGER_WORK_FARMER,
                tradeSetsFor("horticulturist")
        ));

        OCCULTIST = RegistryHelper.registerVillagerProfession("occultist", () -> new VillagerProfession(
                name("occultist"),
                holder -> holder.value().equals(VPPointOfInterestTypes.OCCULTIST_POI.get()),
                holder -> holder.value().equals(VPPointOfInterestTypes.OCCULTIST_POI.get()),
                ImmutableSet.of(),
                ImmutableSet.of(),
                SoundEvents.VILLAGER_WORK_CLERIC,
                tradeSetsFor("occultist")
        ));

        OCEANOGRAPHER = RegistryHelper.registerVillagerProfession("oceanographer", () -> new VillagerProfession(
                name("oceanographer"),
                holder -> holder.value().equals(VPPointOfInterestTypes.OCEANOGRAPHER_POI.get()),
                holder -> holder.value().equals(VPPointOfInterestTypes.OCEANOGRAPHER_POI.get()),
                ImmutableSet.of(),
                ImmutableSet.of(),
                SoundEvents.BUCKET_FILL,
                tradeSetsFor("oceanographer")
        ));

        ALCHEMIST = RegistryHelper.registerVillagerProfession("alchemist", () -> new VillagerProfession(
                name("alchemist"),
                holder -> holder.value().equals(VPPointOfInterestTypes.ALCHEMIST_POI.get()),
                holder -> holder.value().equals(VPPointOfInterestTypes.ALCHEMIST_POI.get()),
                ImmutableSet.of(),
                ImmutableSet.of(),
                SoundEvents.VILLAGER_WORK_CLERIC,
                tradeSetsFor("alchemist")
        ));
    }
}
