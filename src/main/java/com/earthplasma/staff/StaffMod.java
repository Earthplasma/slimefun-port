package com.earthplasma.staff;

import net.fabricmc.api.ModInitializer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.WrittenBookItem;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.WrittenBookContent;

import java.util.List;

/**
 * 模组主类。
 *
 * 键名约定（与 Slimefun Bukkit PDC 字面保持一致，不改名、不改类型）：
 *   slimefun:slimefun_item   字符串  物品注册 ID，例如 STAFF_ELEMENTAL_STORM
 *   slimefun:charge          浮点数  当前电量（J），可充电物品用
 *   slimefun:soulbound       字节    1 = 灵魂绑定，死亡不掉落
 *   slimefun:stormstaff_usage 字符串 使用次数计数，"Infinity" 表示无限使用
 *
 * 说明：Bukkit 的 PersistentDataContainer 是服务端抽象，模组里没有这个类，
 * 这里用 Fabric/原版 DataComponents 承载同样的键名与值，做到字面语法一致。
 *
 * 全套元素法杖（Slimefun 原版五根）：
 *   STAFF_ELEMENTAL        元素法杖（材料，无效果）
 *   STAFF_ELEMENTAL_WIND   风法杖：右键向前冲刺，每次扣 1 饥饿
 *   STAFF_ELEMENTAL_WATER  水法杖：右键熄灭身上的火
 *   STAFF_ELEMENTAL_FIRE   火法杖：近战攻击附带火焰附加 V
 *   STAFF_ELEMENTAL_STORM  雷法杖：右键看向处召闪电，原版共 8 次
 */
public class StaffMod implements ModInitializer {

    public static final String MOD_ID = "staffmod";

    /** 元素法杖（通用材料） STAFF_ELEMENTAL */
    public static final Item ELEMENTAL_STAFF = register(
            "elemental_staff",
            new ElementalStaffItem.GenericStaff(baseProps("elemental_staff")
                    .stacksTo(1)
                    .component(DataComponents.CUSTOM_NAME,
                            Component.literal("元素法杖").withStyle(ChatFormatting.YELLOW))
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, Boolean.TRUE)
                    .component(StaffComponents.SLIMEFUN_ITEM_ID, "STAFF_ELEMENTAL")
                    .component(StaffComponents.CHARGE, 0.0f)
                    .component(StaffComponents.SOULBOUND, (byte) 0)
                    .component(StaffComponents.STORMSYTAFF_USAGE, "Infinity")
            )
    );

    /** 风法杖 STAFF_ELEMENTAL_WIND */
    public static final Item WIND_STAFF = register(
            "wind_staff",
            new ElementalStaffItem.WindStaff(baseProps("wind_staff")
                    .stacksTo(1)
                    .component(DataComponents.CUSTOM_NAME,
                            Component.literal("元素法杖").withStyle(ChatFormatting.YELLOW)
                                    .append(Component.literal(" - ").withStyle(ChatFormatting.WHITE))
                                    .append(Component.literal("风").withStyle(ChatFormatting.AQUA)))
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, Boolean.TRUE)
                    .component(StaffComponents.SLIMEFUN_ITEM_ID, "STAFF_ELEMENTAL_WIND")
                    .component(StaffComponents.CHARGE, 0.0f)
                    .component(StaffComponents.SOULBOUND, (byte) 0)
                    .component(StaffComponents.STORMSYTAFF_USAGE, "Infinity")
            )
    );

    /** 水法杖 STAFF_ELEMENTAL_WATER */
    public static final Item WATER_STAFF = register(
            "water_staff",
            new ElementalStaffItem.WaterStaff(baseProps("water_staff")
                    .stacksTo(1)
                    .component(DataComponents.CUSTOM_NAME,
                            Component.literal("元素法杖").withStyle(ChatFormatting.YELLOW)
                                    .append(Component.literal(" - ").withStyle(ChatFormatting.WHITE))
                                    .append(Component.literal("水").withStyle(ChatFormatting.BLUE)))
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, Boolean.TRUE)
                    .component(StaffComponents.SLIMEFUN_ITEM_ID, "STAFF_ELEMENTAL_WATER")
                    .component(StaffComponents.CHARGE, 0.0f)
                    .component(StaffComponents.SOULBOUND, (byte) 0)
                    .component(StaffComponents.STORMSYTAFF_USAGE, "Infinity")
            )
    );

    /** 火法杖 STAFF_ELEMENTAL_FIRE */
    public static final Item FIRE_STAFF = register(
            "fire_staff",
            new ElementalStaffItem.FireStaff(baseProps("fire_staff")
                    .stacksTo(1)
                    .component(DataComponents.CUSTOM_NAME,
                            Component.literal("元素法杖").withStyle(ChatFormatting.YELLOW)
                                    .append(Component.literal(" - ").withStyle(ChatFormatting.WHITE))
                                    .append(Component.literal("火").withStyle(ChatFormatting.RED)))
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, Boolean.TRUE)
                    .component(StaffComponents.SLIMEFUN_ITEM_ID, "STAFF_ELEMENTAL_FIRE")
                    .component(StaffComponents.CHARGE, 0.0f)
                    .component(StaffComponents.SOULBOUND, (byte) 0)
                    .component(StaffComponents.STORMSYTAFF_USAGE, "Infinity")
            )
    );

    /** 雷法杖 STAFF_ELEMENTAL_STORM（原版 8 次；自定义 Infinity 可改组件） */
    public static final Item ELEMENTAL_STORM_STAFF = register(
            "elemental_storm_staff",
            new ElementalStaffItem.StormStaff(baseProps("elemental_storm_staff")
                    .stacksTo(1)
                    .rarity(Rarity.RARE)
                    .component(DataComponents.CUSTOM_NAME,
                            Component.literal("元素法杖").withStyle(ChatFormatting.YELLOW)
                                    .append(Component.literal(" - ").withStyle(ChatFormatting.WHITE))
                                    .append(Component.literal("雷").withStyle(ChatFormatting.GRAY)))
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, Boolean.TRUE)
                    .component(StaffComponents.SLIMEFUN_ITEM_ID, "STAFF_ELEMENTAL_STORM")
                    .component(StaffComponents.CHARGE, 0.0f)
                    .component(StaffComponents.SOULBOUND, (byte) 0)
                    .component(StaffComponents.STORMSYTAFF_USAGE, "8")
            )
    );

    /** 粘液科技指南书 staffmod:guide_book（book 材质、附魔光效、右键打开菜单） */
    public static final Item GUIDE_BOOK = register(
            "guide_book",
            new GuideBookItem(baseProps("guide_book")
                    .stacksTo(1)
                    .component(DataComponents.CUSTOM_NAME,
                            Component.literal("粘液科技元素法杖-移植版"))
                    .component(DataComponents.LORE, new ItemLore(List.of(
                            Component.literal("右键打开").withStyle(ChatFormatting.GRAY))))
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, Boolean.TRUE)
            )
    );

    /** 鸣谢与声明书 staffmod:acknowledgment_book（written_book 外观，附魔光效，三行逐字内容） */
    public static final Item ACKNOWLEDGMENT_BOOK = register(
            "acknowledgment_book",
            new WrittenBookItem(baseProps("acknowledgment_book")
                    .stacksTo(1)
                    .component(DataComponents.CUSTOM_NAME,
                            Component.literal("鸣谢与声明"))
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, Boolean.TRUE)
                    .component(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(
                            Filterable.passThrough("鸣谢与声明"),
                            "Earthplasma",
                            0,
                            List.of(
                                    Filterable.passThrough(Component.literal(
                                            "模组是第三方移植\n作者是 Earthplasma\n有问题 可以在QQ群留言"))),
                            false))
            )
    );

    /** 26.3 要求构造 Item 前在 Properties 上预置 id，否则构造期抛 "Item id not set"。 */
    private static Item.Properties baseProps(String path) {
        return new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, path)));
    }

    private static Item register(String path, Item item) {
        return Registry.register(BuiltInRegistries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, path), item);
    }

    @Override
    public void onInitialize() {
        StaffComponents.register();
        GuideBookMenus.register();
        SfCommand.register();

        // 不注册任何创造模式物品栏：五法杖与两本书一律不能在创造背包直接拿，
        // 必须先执行 /sf guide 获得指南书，再由指南书菜单取用法杖。
    }

    private static void staffmod$addToOutput(Object output, Item item) {
        try {
            java.lang.reflect.Method acceptLike = output.getClass()
                    .getMethod("accept", net.minecraft.world.level.ItemLike.class);
            acceptLike.setAccessible(true);
            acceptLike.invoke(output, item);
            return;
        } catch (Throwable ignored) {
        }
        try {
            java.lang.reflect.Method acceptStack = output.getClass()
                    .getMethod("accept", ItemStack.class);
            acceptStack.setAccessible(true);
            acceptStack.invoke(output, new ItemStack(item));
        } catch (Throwable ignored) {
        }
    }
}
