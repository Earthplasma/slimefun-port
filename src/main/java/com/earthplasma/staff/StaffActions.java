package com.earthplasma.staff;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * PDC 数据驱动的法杖效果分发。
 *
 * 任意物品只要在 custom_data 的 PublicBukkitValues 里写上
 * slimefun:slimefun_item，右键即触发对应法杖效果：
 *   STAFF_ELEMENTAL_STORM  雷法杖：看向 26 格处召闪电，次数用完爆耐久
 *   STAFF_ELEMENTAL_WIND   风法杖：向前冲刺，每次扣 1 点饥饿
 *   STAFF_ELEMENTAL_WATER  水法杖：熄灭身上的火
 *   STAFF_ELEMENTAL_FIRE   火法杖：近战点燃（右键无主动，由注册物品处理）
 */
public final class StaffActions {

    private StaffActions() {}

    /**
     * 右键处理。返回非 null 则覆盖原交互结果；返回 null 表示不干预、走原逻辑。
     */
    public static InteractionResult handleUse(Level level, Player player, InteractionHand hand, ItemStack stack) {
        if (level.isClientSide() || stack.isEmpty()) {
            return null;
        }
        String id = StaffData.slimefunId(stack);
        if (id == null || id.isEmpty()) {
            return null;
        }
        return switch (id) {
            case "STAFF_ELEMENTAL_STORM" -> storm(level, player, stack);
            case "STAFF_ELEMENTAL_WIND" -> wind(player);
            case "STAFF_ELEMENTAL_WATER" -> water(player);
            default -> null;
        };
    }

    /** 雷法杖：召闪电；stormstaff_usage 为数字则递减，归零损坏；Infinity 无限。 */
    private static InteractionResult storm(Level level, Player player, ItemStack stack) {
        String usage = StaffData.usage(stack);
        boolean infinite = usage == null || usage.isBlank() || usage.equalsIgnoreCase("Infinity");
        long left = -1;
        if (!infinite) {
            try {
                left = Long.parseLong(usage.trim());
            } catch (NumberFormatException e) {
                infinite = true;
            }
        }
        if (!infinite && left <= 0) {
            // 次数已耗尽：右键时播放物品耐久用完爆裂的声音
            player.playSound(SoundEvents.ITEM_BREAK.value(), 1.0f, 1.0f);
            player.sendSystemMessage(Component.literal("法杖已用完").withStyle(ChatFormatting.RED));
            return InteractionResult.FAIL;
        }

        spawnLightning(level, aimPoint(player, 26.0));

        if (!infinite) {
            long remain = left - 1;
            StaffData.writeUsage(stack, String.valueOf(Math.max(remain, 0)));
            if (remain <= 0) {
                breakItem(stack, player);
                player.playSound(SoundEvents.ITEM_BREAK.value(), 1.0f, 1.0f);
            }
        }
        return InteractionResult.SUCCESS;
    }

    /** 风法杖：按视角方向突然冲刺；仅生存/冒险模式扣 1 点饥饿，创造/旁观不扣。 */
    private static InteractionResult wind(Player player) {
        // 仅生存、冒险模式扣饥饿；创造、旁观不扣也不消耗
        boolean consume = !player.isCreative() && !player.isSpectator();
        if (consume) {
            if (player.getFoodData().getFoodLevel() <= 0) {
                player.sendSystemMessage(Component.literal("饥饿值不足").withStyle(ChatFormatting.RED));
                return InteractionResult.FAIL;
            }
            player.getFoodData().setFoodLevel(player.getFoodData().getFoodLevel() - 1);
        }
        // 取视线水平方向：低头/抬头不削弱水平冲量
        Vec3 look = player.getLookAngle();
        double hx = look.x;
        double hz = look.z;
        double len = Math.sqrt(hx * hx + hz * hz);
        if (len < 1.0e-4) {
            hx = 0;
            hz = 0;
        } else {
            hx /= len;
            hz /= len;
        }
        // 用原版击退（服务端权威、needsSync 同步），避免本地预测覆盖推不动。
        // knockback 内部为 old*0.5 - normalize(ratio)*strength，故传负视线方向，
        // 减号后即为正向，把玩家朝视角前方推出。
        ServerPlayer sp = (ServerPlayer) player;
        sp.knockback(1.6, -hx, -hz, sp.damageSources().generic(), 0.0f, false);
        return InteractionResult.SUCCESS;
    }

    /** 水法杖：熄灭身上的火。 */
    private static InteractionResult water(Player player) {
        player.clearFire();
        return InteractionResult.SUCCESS;
    }

    /** 用完损坏：有耐久则耐久打满破裂，无耐久则直接消失。 */
    private static void breakItem(ItemStack stack, Player player) {
        Integer max = stack.get(DataComponents.MAX_DAMAGE);
        if (max != null && max > 0) {
            stack.set(DataComponents.DAMAGE, max);
        } else {
            stack.shrink(1);
        }
    }

    /** 沿准星视线取目标点：命中方块落接触面，未命中则取视线末端（原版交互距离）。 */
    public static Vec3 aimPoint(Player player, double distance) {
        HitResult hit = player.pick(distance, 1.0f, false);
        if (hit.getType() == HitResult.Type.BLOCK) {
            return hit.getLocation();
        }
        Vec3 eye = player.getEyePosition(1.0f);
        Vec3 dir = player.getLookAngle().normalize();
        return eye.add(dir.scale(distance));
    }

    @SuppressWarnings("unchecked")
    public static void spawnLightning(Level level, Vec3 target) {
        var type = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.parse("minecraft:lightning_bolt"));
        if (type == null) {
            return;
        }
        LightningBolt bolt = new LightningBolt(
                (net.minecraft.world.entity.EntityType<? extends LightningBolt>) type, level);
        bolt.setPos(target);
        level.addFreshEntity(bolt);
    }
}
