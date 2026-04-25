package com.lion.villagersplus.platform;

import java.util.function.Supplier;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Client-only registration helpers (renderers, screens). Lives in the client
 * source set because {@code splitEnvironmentSourceSets()} bans these imports
 * from main.
 */
public final class RegistryHelperClient {

	private RegistryHelperClient() {
	}

	public static <T extends BlockEntity, S extends BlockEntityRenderState> void registerBlockEntityRenderer(
			Supplier<BlockEntityType<T>> type,
			BlockEntityRendererProvider<T, S> provider) {
		BlockEntityRenderers.register(type.get(), provider);
	}

	public static <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void registerScreen(
			MenuType<? extends M> type, ScreenConstructor<M, U> factory) {
		MenuScreens.register(type, factory);
	}
}
