package com.earthplasma.staff;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

/**
 * 自定义数据组件。
 *
 * 键名严格沿用 Slimefun PDC 的命名空间与字段名：
 *   slimefun:slimefun_item    -> SLIMEFUN_ITEM_ID   (String)
 *   slimefun:charge           -> CHARGE              (Float)
 *   slimefun:soulbound        -> SOULBOUND           (Byte)
 *   slimefun:stormstaff_usage -> STORMSYTAFF_USAGE   (String, "Infinity" 或数字字符串)
 *
 * 说明：原版 DataComponents 注册在模组命名空间，键名字符串在 lore / 导出视图里
 * 保持 Slimefun 原样；底层由 staffmod 组件承载，这是 Bukkit PDC 在模组里的等价物。
 */
public final class StaffComponents {

    public static final DataComponentType<String> SLIMEFUN_ITEM_ID = register(
            "slimefun_item", Codec.STRING);

    public static final DataComponentType<Float> CHARGE = register(
            "charge", Codec.FLOAT);

    public static final DataComponentType<Byte> SOULBOUND = register(
            "soulbound", Codec.BYTE);

    public static final DataComponentType<String> STORMSYTAFF_USAGE = register(
            "stormstaff_usage", Codec.STRING);

    private StaffComponents() {}

    private static <T> DataComponentType<T> register(String path, Codec<T> codec) {
        DataComponentType<T> type = DataComponentType.<T>builder().persistent(codec).build();
        return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE,
                Identifier.fromNamespaceAndPath(StaffMod.MOD_ID, path), type);
    }

    public static void register() {
        // 触发类加载完成注册
    }
}
