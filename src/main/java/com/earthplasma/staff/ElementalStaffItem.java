package com.earthplasma.staff;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/**
 * 元素法杖通用基类。
 *
 * 数据键（与 Slimefun PDC 字面一致，不改）：
 *   slimefun:slimefun_item    String  物品注册 ID（STAFF_ELEMENTAL_STORM / WIND / WATER / FIRE / ELEMENTAL）
 *   slimefun:stormstaff_usage String  "Infinity" 或使用次数（雷法杖为 8）
 *
 * 右键效果统一由 StaffActions.handleUse 按 PDC 分发（雷 26 格召闪电 / 风冲刺扣饥饿 /
 * 水灭火），基类 use() 只做「带 PDC 才触发」的门控；火法杖右键无主动，近战命中点燃由
 * hurtEnemy 处理。裸物品贴同样 PDC 时由 ItemUseMixin 接管到同一入口。
 */
public abstract class ElementalStaffItem extends Item {

    protected final String slimefunId;
    protected final int maxUses; // -1 = Infinity；原版雷法杖为 8

    protected ElementalStaffItem(Properties properties, String slimefunId, int maxUses) {
        super(properties);
        this.slimefunId = slimefunId;
        this.maxUses = maxUses;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        // 门控：物品必须携带 PDC 自定义数据（PublicBukkitValues.slimefun:slimefun_item）才触发；
        // 无数据的裸物品右键不召唤。
        if (StaffData.slimefunId(stack).isEmpty()) {
            return InteractionResult.PASS;
        }
        // 效果与扣次数全部委托 StaffActions（雷 26 格、风、水）；火 / 元素法杖无主动返回 null。
        InteractionResult result = StaffActions.handleUse(level, player, hand, stack);
        return result != null ? result : InteractionResult.FAIL;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        addHoverText(stack, tooltip);
    }

    /** 子类追加 tooltip 行；基础元素法杖无附加行（仅名称 + PDC 自带 ID）。 */
    protected void addHoverText(ItemStack stack, Consumer<Component> tooltip) {
    }

    /** `元素: X`：前缀灰，元素字按元素配色。 */
    protected static Component elementLine(String element, ChatFormatting color) {
        return Component.literal("元素: ").withStyle(ChatFormatting.GRAY)
                .append(Component.literal(element).withStyle(color));
    }

    /** `右键 X`：右键黄，说明白。 */
    protected static Component actionLine(String text) {
        return Component.literal("右键").withStyle(ChatFormatting.YELLOW)
                .append(Component.literal(" " + text).withStyle(ChatFormatting.WHITE));
    }

    /** 风法杖：右键向前发射、每次扣 1 饥饿（StaffActions 处理）。 */
    public static class WindStaff extends ElementalStaffItem {
        public WindStaff(Properties p) {
            super(p, "STAFF_ELEMENTAL_WIND", -1);
        }
        @Override
        protected void addHoverText(ItemStack stack, Consumer<Component> tooltip) {
            tooltip.accept(Component.literal("海之眷顾 I").withStyle(ChatFormatting.WHITE));
            tooltip.accept(elementLine("风", ChatFormatting.AQUA));
            tooltip.accept(actionLine("以将你吹飞"));
        }
    }

    /** 水法杖：右键熄灭身上的火（StaffActions 处理）。 */
    public static class WaterStaff extends ElementalStaffItem {
        public WaterStaff(Properties p) {
            super(p, "STAFF_ELEMENTAL_WATER", -1);
        }
        @Override
        protected void addHoverText(ItemStack stack, Consumer<Component> tooltip) {
            tooltip.accept(Component.literal("水下速掘").withStyle(ChatFormatting.WHITE));
            tooltip.accept(elementLine("水", ChatFormatting.BLUE));
            tooltip.accept(actionLine("以灭掉你身上的火"));
        }
    }

    /** 火法杖：带火焰附加 V，近战命中点燃目标；右键无主动。 */
    public static class FireStaff extends ElementalStaffItem {
        public FireStaff(Properties p) {
            super(p, "STAFF_ELEMENTAL_FIRE", -1);
        }
        @Override
        public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            super.hurtEnemy(stack, target, attacker);
            target.setRemainingFireTicks(160); // 火焰附加 V，约 8 秒
        }
        @Override
        protected void addHoverText(ItemStack stack, Consumer<Component> tooltip) {
            tooltip.accept(Component.literal("火焰附加 V").withStyle(ChatFormatting.WHITE));
            tooltip.accept(elementLine("火", ChatFormatting.RED));
            tooltip.accept(Component.literal("让火焰净化一切!").withStyle(ChatFormatting.RED));
        }
    }

    /** 雷法杖：右键看向处召闪电，仅 8 次（StaffActions 26 格视线射线处理）。 */
    public static class StormStaff extends ElementalStaffItem {
        public StormStaff(Properties p) {
            super(p, "STAFF_ELEMENTAL_STORM", 8);
        }
        @Override
        protected void addHoverText(ItemStack stack, Consumer<Component> tooltip) {
            tooltip.accept(Component.literal("耐久 I").withStyle(ChatFormatting.WHITE));
            tooltip.accept(elementLine("雷", ChatFormatting.GRAY));
            tooltip.accept(actionLine("召唤一道闪电"));

            String usage = StaffData.usage(stack);
            boolean infinite = usage == null || usage.isBlank() || usage.equalsIgnoreCase("Infinity");
            if (infinite) {
                tooltip.accept(Component.literal("还可以使用 ").withStyle(ChatFormatting.WHITE)
                        .append(Component.literal("无限制").withStyle(ChatFormatting.YELLOW)));
                return;
            }
            try {
                long left = Long.parseLong(usage.trim());
                tooltip.accept(Component.literal("还可以使用 ").withStyle(ChatFormatting.WHITE)
                        .append(Component.literal(String.valueOf(left)).withStyle(ChatFormatting.YELLOW))
                        .append(Component.literal(" 次").withStyle(ChatFormatting.YELLOW)));
            } catch (NumberFormatException ignored) {
                tooltip.accept(Component.literal("还可以使用 ").withStyle(ChatFormatting.WHITE)
                        .append(Component.literal("无限制").withStyle(ChatFormatting.YELLOW)));
            }
        }
    }

    /** 元素法杖（通用材料，无主动效果）。 */
    public static class GenericStaff extends ElementalStaffItem {
        public GenericStaff(Properties p) {
            super(p, "STAFF_ELEMENTAL", -1);
        }
    }
}
