package com.earthplasma.staff.mixin;

import com.earthplasma.staff.StaffMod;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;

/**
 * /give @s staffmod:guide_book 时，除指南书外一并发放《鸣谢与声明》书，
 * 实现一条指令获得两本书。仅在给出的物品是指南书时触发，其余 give 不受影响。
 */
@Mixin(targets = "net.minecraft.server.commands.GiveCommand")
public abstract class GiveCommandMixin {

    @Inject(method = "giveItem", at = @At("RETURN"))
    private static void staffmod$giveBoth(CommandSourceStack source, ItemInput item,
                                           Collection<ServerPlayer> players, int count,
                                           CallbackInfoReturnable<Integer> cir) {
        if (item.item().value() != StaffMod.GUIDE_BOOK) {
            return;
        }
        for (ServerPlayer player : players) {
            ItemStack ack = new ItemStack(StaffMod.ACKNOWLEDGMENT_BOOK);
            if (!player.getInventory().add(ack)) {
                player.containerMenu.setCarried(ack);
            }
        }
    }
}
