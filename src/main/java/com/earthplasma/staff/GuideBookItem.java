package com.earthplasma.staff;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/**
 * 粘液科技指南书（staffmod:guide_book）。
 *
 * 基础材质 minecraft:book（模型继承 minecraft:item/book），附魔光效，
 * lore「右键打开」；右键在服务端打开两页指南菜单。
 * 鸣谢与声明书由 GiveCommandMixin 在 /give guide_book 时一并发放，此处不再自动补书。
 */
public class GuideBookItem extends Item {

    public GuideBookItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        player.openMenu(new GuideBookMenu.Provider());
        player.playSound(SoundEvents.BOOK_PAGE_TURN, 1.0f, 1.0f);
        return InteractionResult.SUCCESS;
    }
}
