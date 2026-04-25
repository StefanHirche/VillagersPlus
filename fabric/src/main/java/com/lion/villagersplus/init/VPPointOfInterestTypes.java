package com.lion.villagersplus.init;

import com.google.common.collect.ImmutableSet;
import com.lion.villagersplus.VillagersPlus;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Set;
import java.util.function.Supplier;

/**
 * POI registration for the 26.1.2 port.
 *
 * <p>Design notes: in 26.1.2 {@link PoiType} is an immutable record and the
 * vanilla {@link PoiTypes#register(Registry, ResourceKey, Set, int, int)}
 * helper is private. We open it via the mod's accesswidener so we can both
 * register the {@link PoiType} into {@link BuiltInRegistries#POINT_OF_INTEREST_TYPE}
 * <em>and</em> populate the private {@code TYPE_BY_STATE} map that backs
 * {@link PoiTypes#forState(BlockState)} (which is what villagers actually
 * consult when looking for job sites). The previous reflection-based dance
 * over {@code PoiType.blockStates / ticketCount} no longer applies.
 */
public class VPPointOfInterestTypes {

    public static final Supplier<PoiType> HORTICULTURIST_WARPED_POI;
    public static final Supplier<PoiType> HORTICULTURIST_CRIMSON_POI;
    public static final Supplier<PoiType> HORTICULTURIST_OAK_POI;
    public static final Supplier<PoiType> HORTICULTURIST_DARK_OAK_POI;
    public static final Supplier<PoiType> HORTICULTURIST_BIRCH_POI;
    public static final Supplier<PoiType> HORTICULTURIST_JUNGLE_POI;
    public static final Supplier<PoiType> HORTICULTURIST_ACACIA_POI;
    public static final Supplier<PoiType> HORTICULTURIST_SPRUCE_POI;
    public static final Supplier<PoiType> HORTICULTURIST_CHERRY_POI;
    public static final Supplier<PoiType> HORTICULTURIST_BAMBOO_POI;
    public static final Supplier<PoiType> HORTICULTURIST_MANGROVE_POI;
    public static final Supplier<PoiType> OCCULTIST_POI;
    public static final Supplier<PoiType> OCEANOGRAPHER_POI;
    public static final Supplier<PoiType> ALCHEMIST_POI;

    static {
        HORTICULTURIST_WARPED_POI   = register("horticulturist_warped",   VPBlocks.WARPED_HORTICULTURIST_TABLE_BLOCK.get());
        HORTICULTURIST_CRIMSON_POI  = register("horticulturist_crimson",  VPBlocks.CRIMSON_HORTICULTURIST_TABLE_BLOCK.get());
        HORTICULTURIST_OAK_POI      = register("horticulturist_oak",      VPBlocks.OAK_HORTICULTURIST_TABLE_BLOCK.get());
        HORTICULTURIST_DARK_OAK_POI = register("horticulturist_dark_oak", VPBlocks.DARK_OAK_HORTICULTURIST_TABLE_BLOCK.get());
        HORTICULTURIST_BIRCH_POI    = register("horticulturist_birch",    VPBlocks.BIRCH_HORTICULTURIST_TABLE_BLOCK.get());
        HORTICULTURIST_JUNGLE_POI   = register("horticulturist_jungle",   VPBlocks.JUNGLE_HORTICULTURIST_TABLE_BLOCK.get());
        HORTICULTURIST_ACACIA_POI   = register("horticulturist_acacia",   VPBlocks.ACACIA_HORTICULTURIST_TABLE_BLOCK.get());
        HORTICULTURIST_SPRUCE_POI   = register("horticulturist_spruce",   VPBlocks.SPRUCE_HORTICULTURIST_TABLE_BLOCK.get());
        HORTICULTURIST_CHERRY_POI   = register("horticulturist_cherry",   VPBlocks.CHERRY_HORTICULTURIST_TABLE_BLOCK.get());
        HORTICULTURIST_BAMBOO_POI   = register("horticulturist_bamboo",   VPBlocks.BAMBOO_HORTICULTURIST_TABLE_BLOCK.get());
        HORTICULTURIST_MANGROVE_POI = register("horticulturist_mangrove", VPBlocks.MANGROVE_HORTICULTURIST_TABLE_BLOCK.get());

        OCCULTIST_POI     = register("occultist",     VPBlocks.OCCULTIST_TABLE_BLOCK.get());
        OCEANOGRAPHER_POI = register("oceanographer", VPBlocks.OCEANOGRAPHER_TABLE_BLOCK.get());
        ALCHEMIST_POI     = register("alchemist",     VPBlocks.ALCHEMIST_TABLE_BLOCK.get());
    }

    public static void init() {
    }

    public static void postInit() {
    }

    private static Supplier<PoiType> register(String name, Block block) {
        Set<BlockState> states = ImmutableSet.copyOf(block.getStateDefinition().getPossibleStates());
        ResourceKey<PoiType> key = ResourceKey.create(
                Registries.POINT_OF_INTEREST_TYPE,
                Identifier.fromNamespaceAndPath(VillagersPlus.MOD_ID, name));
        // PoiTypes.register handles both the registry entry and the
        // BlockState -> PoiType map needed by villager AI. Opened via AW.
        PoiType value = PoiTypes.register(BuiltInRegistries.POINT_OF_INTEREST_TYPE, key, states, 1, 1);
        return () -> value;
    }
}
