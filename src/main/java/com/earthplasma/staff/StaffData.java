package com.earthplasma.staff;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * 读取 / 写回 Slimefun Bukkit PDC 风格数据。
 *
 * 原版（粘液科技）把自定义数据存在物品 custom_data 复合标签的
 * PublicBukkitValues 子节点下，字面语法为：
 * {
 *   "PublicBukkitValues": {
 *     "slimefun:slimefun_item": "STAFF_ELEMENTAL_STORM",
 *     "slimefun:stormstaff_usage": "Infinity"
 *   }
 * }
 *
 * slimefun:slimefun_item    String  物品注册 ID（STAFF_ELEMENTAL_STORM / WIND / WATER / FIRE）
 * slimefun:stormstaff_usage String  使用次数；"Infinity" 表示无限，数字字符串表示剩余次数
 */
public final class StaffData {

    public static final String PDC_ROOT = "PublicBukkitValues";
    public static final String KEY_ITEM = "slimefun:slimefun_item";
    public static final String KEY_USAGE = "slimefun:stormstaff_usage";

    private StaffData() {}

    /** 取 PublicBukkitValues 子复合标签；没有则返回空复合标签。 */
    public static CompoundTag pdc(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return new CompoundTag();
        }
        return data.copyTag().getCompoundOrEmpty(PDC_ROOT);
    }

    /**
     * slimefun:slimefun_item 的值。优先读 PDC（菜单拿取 / 指令贴数据），
     * 读不到则回退 staffmod 自带组件 SLIMEFUN_ITEM_ID（创造栏直接拖出的注册物品），
     * 两条途径都能识别法杖。无数据返回空串。
     */
    public static String slimefunId(ItemStack stack) {
        String id = pdc(stack).getStringOr(KEY_ITEM, "");
        if (id.isEmpty()) {
            id = stack.get(StaffComponents.SLIMEFUN_ITEM_ID);
            if (id == null) {
                id = "";
            }
        }
        return id;
    }

    /** slimefun:stormstaff_usage 的值；优先 PDC，回退 staffmod 组件；无数据返回空串。 */
    public static String usage(ItemStack stack) {
        String usage = pdc(stack).getStringOr(KEY_USAGE, "");
        if (usage.isEmpty()) {
            usage = stack.get(StaffComponents.STORMSYTAFF_USAGE);
            if (usage == null) {
                usage = "";
            }
        }
        return usage;
    }

    /** 把剩余使用次数写回 PublicBukkitValues.stormstaff_usage。 */
    public static void writeUsage(ItemStack stack, String value) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, root -> {
            CompoundTag pdc = root.getCompoundOrEmpty(PDC_ROOT);
            pdc.putString(KEY_USAGE, value);
            root.put(PDC_ROOT, pdc);
        });
    }

    /**
     * 给物品写入完整 Slimefun PDC：slimefun:slimefun_item 与 slimefun:stormstaff_usage。
     * 菜单拿取法杖时调用，使物品携带自定义数据，带数据右键才触发法杖效果。
     */
    public static void writePdc(ItemStack stack, String slimefunId, String usage) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, root -> {
            CompoundTag pdc = root.getCompoundOrEmpty(PDC_ROOT);
            pdc.putString(KEY_ITEM, slimefunId);
            pdc.putString(KEY_USAGE, usage);
            root.put(PDC_ROOT, pdc);
        });
    }
}
