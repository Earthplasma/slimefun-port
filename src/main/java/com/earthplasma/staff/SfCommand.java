package com.earthplasma.staff;

import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * 自定义指令 /sf guide：直接往原版命令树注册，输入 /sf guide 即领取指南书与鸣谢书。
 * 不再依赖拦截聊天包，命令由服务端命令树原生分发，必然生效。
 */
public final class SfCommand {

    private SfCommand() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(
                    Commands.literal("sf")
                            .executes(SfCommand::giveBooks)
                            .then(Commands.literal("guide").executes(SfCommand::giveBooks))
            );
        });
    }

    private static int giveBooks(CommandContext<CommandSourceStack> ctx) {
        ServerPlayer player;
        try {
            player = ctx.getSource().getPlayerOrException();
        } catch (Exception e) {
            ctx.getSource().sendFailure(Component.literal("仅玩家可使用该指令"));
            return 0;
        }

        ItemStack guide = new ItemStack(StaffMod.GUIDE_BOOK);
        if (!player.getInventory().add(guide)) {
            player.containerMenu.setCarried(guide);
        }
        ItemStack ack = new ItemStack(StaffMod.ACKNOWLEDGMENT_BOOK);
        if (!player.getInventory().add(ack)) {
            player.containerMenu.setCarried(ack);
        }
        ctx.getSource().sendSuccess(() -> Component.literal("已获得指南书与鸣谢书"), false);
        return 1;
    }
}
