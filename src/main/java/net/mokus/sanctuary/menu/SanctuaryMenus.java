package net.mokus.sanctuary.menu;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.mokus.sanctuary.Sanctuary;

public class SanctuaryMenus {

    public static final MenuType<GlintTableMenu> GLINT_TABLE = Registry.register(
            BuiltInRegistries.MENU,
            Identifier.fromNamespaceAndPath(Sanctuary.MOD_ID, "glint_table"),
            new MenuType<>(GlintTableMenu::new, FeatureFlags.VANILLA_SET));

    public static void init() {
    }
}
