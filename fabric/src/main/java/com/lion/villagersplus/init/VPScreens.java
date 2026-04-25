package com.lion.villagersplus.init;

import com.lion.villagersplus.VillagersPlus;
import com.lion.villagersplus.client.screen.AlchemistTableScreenHandler;
import com.lion.villagersplus.platform.RegistryHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.resources.Identifier;

public class VPScreens {

    public static void init() {}

    public static final MenuType<AlchemistTableScreenHandler> ALCHEMIST_TABLE_SCREEN_HANDLER = new MenuType<>(AlchemistTableScreenHandler::new, FeatureFlags.VANILLA_FEATURES);

    static {
        RegistryHelper.registerScreenHandlerType("alchemist_table_screen_handler", ALCHEMIST_TABLE_SCREEN_HANDLER);
    }

}
