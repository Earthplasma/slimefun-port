package com.earthplasma.staff;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

import java.lang.reflect.Constructor;
import java.lang.reflect.Proxy;

/**
 * 指南书菜单类型注册。
 *
 * 26.3 编译 classpath 中 MenuType 构造器为 private、MenuSupplier 为包级私有，
 * 这里反射拿到构造器并用动态代理实现 MenuSupplier，注册进 BuiltInRegistries.MENU。
 */
public final class GuideBookMenus {

    public static MenuType<GuideBookMenu> GUIDE_BOOK;

    private GuideBookMenus() {}

    public static void register() {
        try {
            Class<?> supplierIf = Class.forName("net.minecraft.world.inventory.MenuType$MenuSupplier");
            Constructor<?> ctor = MenuType.class.getDeclaredConstructor(supplierIf, FeatureFlagSet.class);
            ctor.setAccessible(true);

            Object supplier = Proxy.newProxyInstance(
                    GuideBookMenus.class.getClassLoader(),
                    new Class<?>[]{supplierIf},
                    (proxy, method, args) -> {
                        if (method.getName().equals("create")) {
                            return new GuideBookMenu((Integer) args[0],
                                    (net.minecraft.world.entity.player.Inventory) args[1]);
                        }
                        return null;
                    });

            GUIDE_BOOK = (MenuType<GuideBookMenu>) ctor.newInstance(supplier, FeatureFlags.VANILLA_SET);
        } catch (Exception e) {
            throw new RuntimeException("注册指南书菜单类型失败", e);
        }

        Registry.register(BuiltInRegistries.MENU,
                Identifier.fromNamespaceAndPath(StaffMod.MOD_ID, "guide_book"), GUIDE_BOOK);
    }
}
