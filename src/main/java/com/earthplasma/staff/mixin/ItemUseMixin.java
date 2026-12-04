package com.earthplasma.staff.mixin;

import com.earthplasma.staff.StaffActions;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 拦截任意物品的右键使用：若手持物在 custom_data 的 PublicBukkitValues 里
 * 写了 slimefun:slimefun_item，则由 StaffActions 触发对应法杖效果。
 * 未写数据的物品不干预，走原版逻辑。
 */
@Mixin(Item.class)
public abstract class ItemUseMixin {

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void staffmod$use(Level level, Player player, InteractionHand hand,
                              CallbackInfoReturnable<InteractionResult> cir) {
        ItemStack stack = player.getItemInHand(hand);
        InteractionResult result = StaffActions.handleUse(level, player, hand, stack);
        if (result != null) {
            cir.setReturnValue(result);
        }
    }
}
