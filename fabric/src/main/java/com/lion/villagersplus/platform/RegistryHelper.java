package com.lion.villagersplus.platform;

import java.util.function.Supplier;

import com.lion.villagersplus.VillagersPlus;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Concrete Fabric registration helpers. Architectury abstraction was removed
 * during the 26.1.2 port. Client-side rendering helpers live in
 * {@code RegistryHelperClient} (client source set).
 */
public final class RegistryHelper {

	private RegistryHelper() {
	}

	private static Identifier id(String name) {
		return Identifier.fromNamespaceAndPath(VillagersPlus.MOD_ID, name);
	}

	public static <T extends Block> Supplier<T> registerBlock(String name, Supplier<T> block) {
		T value = Registry.register(BuiltInRegistries.BLOCK, id(name), block.get());
		return () -> value;
	}

	public static <T extends Item> Supplier<T> registerItem(String name, Supplier<T> item) {
		T value = Registry.register(BuiltInRegistries.ITEM, id(name), item.get());
		return () -> value;
	}

	public static <T extends BlockEntity> Supplier<BlockEntityType<T>> registerBlockEntity(String name, Supplier<BlockEntityType<T>> blockEntity) {
		BlockEntityType<T> value = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id(name), blockEntity.get());
		return () -> value;
	}

	public static void registerItemGroup(ResourceKey<CreativeModeTab> key, String name, String literalName, Supplier<Item> icon) {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, key,
				FabricCreativeModeTab.builder()
						.title(Component.literal(literalName))
						.icon(() -> new ItemStack(icon.get()))
						.build());
	}

	public static void addToItemGroup(ResourceKey<CreativeModeTab> itemGroup, Item item) {
		CreativeModeTabEvents.modifyOutputEvent(itemGroup).register(output -> output.accept(item));
	}

	public static void registerParticleType(String name, SimpleParticleType particleType) {
		Registry.register(BuiltInRegistries.PARTICLE_TYPE, id(name), particleType);
	}

	public static void registerScreenHandlerType(String name, MenuType<?> menuType) {
		Registry.register(BuiltInRegistries.MENU, id(name), menuType);
	}

	public static <T extends PoiType> Supplier<T> registerPointOfInterestType(String name, Supplier<T> poi) {
		T value = Registry.register(BuiltInRegistries.POINT_OF_INTEREST_TYPE, id(name), poi.get());
		return () -> value;
	}

	public static <T extends VillagerProfession> Supplier<T> registerVillagerProfession(String name, Supplier<T> profession) {
		T value = Registry.register(BuiltInRegistries.VILLAGER_PROFESSION, id(name), profession.get());
		return () -> value;
	}
}
