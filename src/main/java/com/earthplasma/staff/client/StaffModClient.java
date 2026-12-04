package com.earthplasma.staff.client;

import com.earthplasma.staff.GuideBookMenu;
import com.earthplasma.staff.GuideBookMenus;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.Map;

/**
 * 客户端 entrypoint：把指南书菜单类型绑定到 Screen。
 *
 * 26.3 编译 classpath 中 MenuScreens.register 为 private、ScreenConstructor 为
 * 包级私有接口，这里反射读取私有静态 SCREENS 表，并用动态代理实现
 * ScreenConstructor（create 构造屏幕；fromPacket 复刻原版建菜单/挂容器/开屏）。
 */
public class StaffModClient implements ClientModInitializer {

    @Override
    @SuppressWarnings("unchecked")
    public void onInitializeClient() {
        try {
            Class<?> constructorIf = null;
            for (Class<?> c : MenuScreens.class.getDeclaredClasses()) {
                if (c.getSimpleName().equals("ScreenConstructor")) {
                    constructorIf = c;
                    break;
                }
            }
            if (constructorIf == null) {
                throw new IllegalStateException("未找到 MenuScreens.ScreenConstructor");
            }

            Object factory = Proxy.newProxyInstance(
                    StaffModClient.class.getClassLoader(),
                    new Class<?>[]{constructorIf},
                    (proxy, method, args) -> switch (method.getName()) {
                        case "create" -> new GuideBookScreen(
                                (GuideBookMenu) args[0],
                                (Inventory) args[1],
                                (Component) args[2]);
                        case "fromPacket" -> {
                            Component title = (Component) args[0];
                            MenuType<?> type = (MenuType<?>) args[1];
                            Minecraft mc = (Minecraft) args[2];
                            int syncId = (Integer) args[3];
                            var player = mc.player;
                            GuideBookMenu menu = (GuideBookMenu) type.create(syncId, player.getInventory());
                            player.containerMenu = menu;
                            mc.gui.setScreen(new GuideBookScreen(menu, player.getInventory(), title));
                            yield null;
                        }
                        case "toString" -> "StaffmodGuideBookScreenFactory";
                        case "hashCode" -> System.identityHashCode(proxy);
                        case "equals" -> proxy == args[0];
                        default -> null;
                    });

            Field screensField = MenuScreens.class.getDeclaredField("SCREENS");
            screensField.setAccessible(true);
            Map<MenuType<?>, Object> screens =
                    (Map<MenuType<?>, Object>) screensField.get(null);
            screens.put(GuideBookMenus.GUIDE_BOOK, factory);
        } catch (Exception e) {
            throw new RuntimeException("注册指南书屏幕失败", e);
        }
    }
}
