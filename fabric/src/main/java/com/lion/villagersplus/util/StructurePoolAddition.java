package com.lion.villagersplus.util;

import com.lion.villagersplus.VillagersPlus;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Injects mod-defined village houses into vanilla village template pools at server-start.
 *
 * Modern MC (26.1.2) makes the StructureTemplatePool fields private and final, so we
 * use Java reflection to mutate {@code rawTemplates} and {@code templates} directly
 * (same pattern as IceCreamVendor's VillageStructures).
 */
public class StructurePoolAddition {
    private static final Identifier plainsPoolLocation = Identifier.parse("minecraft:village/plains/houses");
    private static final Identifier desertPoolLocation = Identifier.parse("minecraft:village/desert/houses");
    private static final Identifier savannaPoolLocation = Identifier.parse("minecraft:village/savanna/houses");
    private static final Identifier snowyPoolLocation = Identifier.parse("minecraft:village/snowy/houses");
    private static final Identifier taigaPoolLocation = Identifier.parse("minecraft:village/taiga/houses");

    public static void registerJigsaws(MinecraftServer server) {
        Registry<StructureTemplatePool> templatePoolRegistry =
                server.registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL);

        addBuildingToPool(templatePoolRegistry, plainsPoolLocation, "villagersplus:village/plains/plains_alchemist", VillagersPlus.CONFIG.plains_alchemist_weight);
        addBuildingToPool(templatePoolRegistry, plainsPoolLocation, "villagersplus:village/plains/plains_oceanographer", VillagersPlus.CONFIG.plains_oceanographer_weight);
        addBuildingToPool(templatePoolRegistry, plainsPoolLocation, "villagersplus:village/plains/plains_horticulturist", VillagersPlus.CONFIG.plains_horticulturist_weight);
        addBuildingToPool(templatePoolRegistry, plainsPoolLocation, "villagersplus:village/plains/plains_occultist", VillagersPlus.CONFIG.plains_occultist_weight);

        addBuildingToPool(templatePoolRegistry, taigaPoolLocation, "villagersplus:village/taiga/taiga_alchemist", VillagersPlus.CONFIG.taiga_alchemist_weight);
        addBuildingToPool(templatePoolRegistry, taigaPoolLocation, "villagersplus:village/taiga/taiga_oceanographer", VillagersPlus.CONFIG.taiga_oceanographer_weight);
        addBuildingToPool(templatePoolRegistry, taigaPoolLocation, "villagersplus:village/taiga/taiga_horticulturist", VillagersPlus.CONFIG.taiga_horticulturist_weight);
        addBuildingToPool(templatePoolRegistry, taigaPoolLocation, "villagersplus:village/taiga/taiga_occultist", VillagersPlus.CONFIG.taiga_occultist_weight);

        addBuildingToPool(templatePoolRegistry, savannaPoolLocation, "villagersplus:village/savanna/savanna_alchemist", VillagersPlus.CONFIG.savanna_alchemist_weight);
        addBuildingToPool(templatePoolRegistry, savannaPoolLocation, "villagersplus:village/savanna/savanna_oceanographer", VillagersPlus.CONFIG.savanna_oceanographer_weight);
        addBuildingToPool(templatePoolRegistry, savannaPoolLocation, "villagersplus:village/savanna/savanna_horticulturist", VillagersPlus.CONFIG.savanna_horticulturist_weight);
        addBuildingToPool(templatePoolRegistry, savannaPoolLocation, "villagersplus:village/savanna/savanna_occultist", VillagersPlus.CONFIG.savanna_occultist_weight);

        addBuildingToPool(templatePoolRegistry, snowyPoolLocation, "villagersplus:village/snowy/snowy_alchemist", VillagersPlus.CONFIG.snowy_alchemist_weight);
        addBuildingToPool(templatePoolRegistry, snowyPoolLocation, "villagersplus:village/snowy/snowy_oceanographer", VillagersPlus.CONFIG.snowy_oceanographer_weight);
        addBuildingToPool(templatePoolRegistry, snowyPoolLocation, "villagersplus:village/snowy/snowy_horticulturist", VillagersPlus.CONFIG.snowy_horticulturist_weight);
        addBuildingToPool(templatePoolRegistry, snowyPoolLocation, "villagersplus:village/snowy/snowy_occultist", VillagersPlus.CONFIG.snowy_occultist_weight);

        addBuildingToPool(templatePoolRegistry, desertPoolLocation, "villagersplus:village/desert/desert_alchemist", VillagersPlus.CONFIG.desert_alchemist_weight);
        addBuildingToPool(templatePoolRegistry, desertPoolLocation, "villagersplus:village/desert/desert_oceanographer", VillagersPlus.CONFIG.desert_oceanographer_weight);
        addBuildingToPool(templatePoolRegistry, desertPoolLocation, "villagersplus:village/desert/desert_horticulturist", VillagersPlus.CONFIG.desert_horticulturist_weight);
        addBuildingToPool(templatePoolRegistry, desertPoolLocation, "villagersplus:village/desert/desert_occultist", VillagersPlus.CONFIG.desert_occultist_weight);
    }

    public static void addBuildingToPool(Registry<StructureTemplatePool> templatePoolRegistry, Identifier poolRL, String nbtPieceRL, int weight) {
        StructureTemplatePool pool = templatePoolRegistry.getValue(poolRL);
        if (pool == null) {
            VillagersPlus.LOGGER.warn("Could not find village pool: {}", poolRL);
            return;
        }

        StructurePoolElement piece = StructurePoolElement.legacy(nbtPieceRL)
                .apply(StructureTemplatePool.Projection.RIGID);

        // Mutate rawTemplates (the weighted definition list) via reflection — it's private final.
        try {
            Field rawField = StructureTemplatePool.class.getDeclaredField("rawTemplates");
            rawField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<Pair<StructurePoolElement, Integer>> rawTemplates =
                    (List<Pair<StructurePoolElement, Integer>>) rawField.get(pool);
            try {
                rawTemplates.add(Pair.of(piece, weight));
            } catch (UnsupportedOperationException e) {
                List<Pair<StructurePoolElement, Integer>> mutableList = new ArrayList<>(rawTemplates);
                mutableList.add(Pair.of(piece, weight));
                rawField.set(pool, mutableList);
            }
        } catch (ReflectiveOperationException ex) {
            VillagersPlus.LOGGER.error("Failed to inject into village pool: {}", poolRL, ex);
            return;
        }

        // Mutate the expanded templates list (used for weighted random selection).
        try {
            Field templatesField = StructureTemplatePool.class.getDeclaredField("templates");
            templatesField.setAccessible(true);
            @SuppressWarnings("unchecked")
            ObjectArrayList<StructurePoolElement> templates =
                    (ObjectArrayList<StructurePoolElement>) templatesField.get(pool);
            for (int i = 0; i < weight; i++) {
                templates.add(piece);
            }
        } catch (ReflectiveOperationException ex) {
            VillagersPlus.LOGGER.error("Failed to add to templates list for pool: {}", poolRL, ex);
        }

        VillagersPlus.LOGGER.info("Added {} to village pool: {}", nbtPieceRL, poolRL);
    }
}
