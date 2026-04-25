package com.lion.villagersplus.init;

import com.lion.villagersplus.menu.AlchemistTableMenu;
import com.lion.villagersplus.platform.RegistryHelper;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public class VPScreens {

    public static final MenuType<AlchemistTableMenu> ALCHEMIST_TABLE_MENU =
            new MenuType<>(AlchemistTableMenu::new, FeatureFlags.DEFAULT_FLAGS);

    static {
        RegistryHelper.registerScreenHandlerType("alchemist_table_screen_handler", ALCHEMIST_TABLE_MENU);
    }

    public static void init() {}
}
