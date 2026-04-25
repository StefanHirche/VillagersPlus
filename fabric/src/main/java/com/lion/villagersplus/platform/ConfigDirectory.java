package com.lion.villagersplus.platform;

import java.nio.file.Path;

import net.fabricmc.loader.api.FabricLoader;

public final class ConfigDirectory {

	private ConfigDirectory() {
	}

	public static Path getConfigDirectory() {
		return FabricLoader.getInstance().getConfigDir();
	}
}
