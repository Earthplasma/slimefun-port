package com.earthplasma.staff.client;

import com.earthplasma.staff.GuideBookMenu;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;

/**
 * 指南书 6 行箱子界面（176x222，generic_54 背景）。
 *
 * 生存模式下客户端默认吞掉鼠标中键（仅创造模式转发），服务端 clicked() 收不到 button==2。
 * 这里在中键命中设置槽（slot 1）时直接以 CLONE 类型发点击包，触发服务端拾取复制。
 */
public class GuideBookScreen extends AbstractContainerScreen<GuideBookMenu> {

    private static final Identifier CONTAINER_BACKGROUND =
            Identifier.fromNamespaceAndPath("minecraft", "textures/gui/container/generic_54.png");

    public GuideBookScreen(GuideBookMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 222);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        // 中键（button==2）命中设置槽 slot 1：按原版创造 pick-block 的 CLONE 路径发包复制。
        // 不依赖 this.hoveredSlot（点击时刻可能为 null/过期），直接用槽位几何矩形命中。
        if (event.button() == 2) {
            Slot settings = null;
            for (Slot slot : this.menu.slots) {
                if (slot.index == 1) {
                    settings = slot;
                    break;
                }
            }
            if (settings != null) {
                int mx = (int) event.x();
                int my = (int) event.y();
                int sx = this.leftPos + settings.x;
                int sy = this.topPos + settings.y;
                if (mx >= sx && mx < sx + 16 && my >= sy && my < sy + 16) {
                    // 绕过 mayPickup/创造门检：直接以 CLONE 输入把中键点击发给服务端，
                    // 服务端 clicked() 把设置按钮副本 add 进背包，加不进则 setCarried 放光标。
                    this.minecraft.gameMode.handleContainerInput(
                            this.menu.containerId, settings.index, 2,
                            ContainerInput.CLONE, this.minecraft.player);
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(extractor, mouseX, mouseY, partialTick);
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        RenderPipeline pipeline = RenderPipelines.GUI_TEXTURED;
        // 顶部：标题栏 + 6 行槽位区（rows*18+17 = 125）
        extractor.blit(pipeline, CONTAINER_BACKGROUND, x, y, 0.0f, 0.0f,
                this.imageWidth, 125, 256, 256);
        // 底部条：v=126，高 96（玩家背包三行 + 快捷栏）
        extractor.blit(pipeline, CONTAINER_BACKGROUND, x, y + 125, 0.0f, 126.0f,
                this.imageWidth, 96, 256, 256);
    }
}
