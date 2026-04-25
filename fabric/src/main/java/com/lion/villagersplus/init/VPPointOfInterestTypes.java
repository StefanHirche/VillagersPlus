package com.lion.villagersplus.init;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.lion.villagersplus.VillagersPlus;
import com.lion.villagersplus.platform.RegistryHelper;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.RegistryKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;

import java.util.HashMap;
import java.util.Set;
import java.util.function.Supplier;

public class VPPointOfInterestTypes {
    private static final HashMap<String, Supplier<PoiType>> REGISTERED_POINT_OF_INTEREST_TYPES;

    public final static Supplier<PoiType> HORTICULTURIST_WARPED_POI;
    public final static Supplier<PoiType> HORTICULTURIST_CRIMSON_POI;
    public final static Supplier<PoiType> HORTICULTURIST_OAK_POI;
    public final static Supplier<PoiType> HORTICULTURIST_DARK_OAK_POI;
    public final static Supplier<PoiType> HORTICULTURIST_BIRCH_POI;
    public final static Supplier<PoiType> HORTICULTURIST_JUNGLE_POI;
    public final static Supplier<PoiType> HORTICULTURIST_ACACIA_POI;
    public final static Supplier<PoiType> HORTICULTURIST_SPRUCE_POI;
    public final static Supplier<PoiType> HORTICULTURIST_CHERRY_POI;
    public final static Supplier<PoiType> HORTICULTURIST_BAMBOO_POI;
    public final static Supplier<PoiType> HORTICULTURIST_MANGROVE_POI;
    public final static Supplier<PoiType> OCCULTIST_POI;
    public final static Supplier<PoiType> OCEANOGRAPHER_POI;
    public final static Supplier<PoiType> ALCHEMIST_POI;

    static {
        REGISTERED_POINT_OF_INTEREST_TYPES = new HashMap<>();


        HORTICULTURIST_WARPED_POI = registerPointOfInterest("horticulturist_warped", () -> new PoiType(PoiTypes.getStatesOfBlock(VPBlocks.WARPED_HORTICULTURIST_TABLE_BLOCK.get()), 1, 1));
        HORTICULTURIST_CRIMSON_POI = registerPointOfInterest("horticulturist_crimson", () -> new PoiType(PoiTypes.getStatesOfBlock(VPBlocks.CRIMSON_HORTICULTURIST_TABLE_BLOCK.get()), 1, 1));
        HORTICULTURIST_OAK_POI = registerPointOfInterest("horticulturist_oak", () -> new PoiType(PoiTypes.getStatesOfBlock(VPBlocks.OAK_HORTICULTURIST_TABLE_BLOCK.get()), 1, 1));
        HORTICULTURIST_DARK_OAK_POI = registerPointOfInterest("horticulturist_dark_oak", () -> new PoiType(PoiTypes.getStatesOfBlock(VPBlocks.DARK_OAK_HORTICULTURIST_TABLE_BLOCK.get()), 1, 1));
        HORTICULTURIST_BIRCH_POI = registerPointOfInterest("horticulturist_birch", () -> new PoiType(PoiTypes.getStatesOfBlock(VPBlocks.BIRCH_HORTICULTURIST_TABLE_BLOCK.get()), 1, 1));
        HORTICULTURIST_JUNGLE_POI = registerPointOfInterest("horticulturist_jungle", () -> new PoiType(PoiTypes.getStatesOfBlock(VPBlocks.JUNGLE_HORTICULTURIST_TABLE_BLOCK.get()), 1, 1));
        HORTICULTURIST_ACACIA_POI = registerPointOfInterest("horticulturist_acacia", () -> new PoiType(PoiTypes.getStatesOfBlock(VPBlocks.ACACIA_HORTICULTURIST_TABLE_BLOCK.get()), 1, 1));
        HORTICULTURIST_SPRUCE_POI = registerPointOfInterest("horticulturist_spruce", () -> new PoiType(PoiTypes.getStatesOfBlock(VPBlocks.SPRUCE_HORTICULTURIST_TABLE_BLOCK.get()), 1, 1));
        HORTICULTURIST_CHERRY_POI = registerPointOfInterest("horticulturist_cherry", () -> new PoiType(PoiTypes.getStatesOfBlock(VPBlocks.CHERRY_HORTICULTURIST_TABLE_BLOCK.get()), 1, 1));
        HORTICULTURIST_BAMBOO_POI = registerPointOfInterest("horticulturist_bamboo", () -> new PoiType(PoiTypes.getStatesOfBlock(VPBlocks.BAMBOO_HORTICULTURIST_TABLE_BLOCK.get()), 1, 1));
        HORTICULTURIST_MANGROVE_POI = registerPointOfInterest("horticulturist_mangrove", () -> new PoiType(PoiTypes.getStatesOfBlock(VPBlocks.MANGROVE_HORTICULTURIST_TABLE_BLOCK.get()), 1, 1));

        OCCULTIST_POI = registerPointOfInterest("occultist", () -> new PoiType(PoiTypes.getStatesOfBlock(VPBlocks.OCCULTIST_TABLE_BLOCK.get()), 1, 1));
        OCEANOGRAPHER_POI = registerPointOfInterest("oceanographer", () -> new PoiType(PoiTypes.getStatesOfBlock(VPBlocks.OCEANOGRAPHER_TABLE_BLOCK.get()), 1, 1));
        ALCHEMIST_POI = registerPointOfInterest("alchemist", () -> new PoiType(PoiTypes.getStatesOfBlock(VPBlocks.ALCHEMIST_TABLE_BLOCK.get()), 1, 1));
    }

    public static void init() {
    }

    public static void postInit() {
        fillMissingPointOfInterestMapValues();
    }

    private static Supplier<PoiType> registerPointOfInterest(String name, Supplier<PoiType> pointOfInterestType) {
        REGISTERED_POINT_OF_INTEREST_TYPES.put(name, pointOfInterestType);
        return RegistryHelper.registerPointOfInterestType(name, pointOfInterestType);
    }

    private static void fillMissingPointOfInterestMapValues() {
        REGISTERED_POINT_OF_INTEREST_TYPES.forEach((name, pointOfInterestType) -> fillMissingPointOfInterestMapValueForBlock(name, pointOfInterestType.get().blockStates().iterator().next().getBlock()));
    }

    private static void fillMissingPointOfInterestMapValueForBlock(String name, Block pointOfInterestBlock) {
        var blockStates = PoiTypes.getStatesOfBlock(pointOfInterestBlock);
        blockStates.forEach((state) -> PoiTypes.POI_STATES_TO_TYPE.put(state, Registries.POINT_OF_INTEREST_TYPE.getEntry(RegistryKey.of(RegistryKeys.POINT_OF_INTEREST_TYPE, new Identifier(VillagersPlus.MOD_ID, name))).get()));
    }
}
