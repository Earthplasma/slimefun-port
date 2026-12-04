package com.earthplasma.staff;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.List;

/**
 * 粘液科技指南书两页 54 格箱子菜单。
 *
 * 主页（page 0）：
 *   slot 1  红石比较器「设置」（占位，点击无反应）
 *   slot 22 附魔光效鞘翅「魔法道具」（点击翻列表页 + 翻页音效）
 *   其余空格浅灰玻璃，无名称无 lore，点击无反应。
 *
 * 列表页（page 1）：
 *   slot 0  附魔书「返回」（点击回主页 + 翻页音效）
 *   slot 9~13 五根附魔光效木棍，依次对应五法杖。
 *
 * 有效按钮一律播 SoundEvents.BOOK_PAGE_TURN（1.0f, 1.0f）；
 * 灰玻璃与占位按钮不翻页、不发声、不关闭。
 */
public class GuideBookMenu extends AbstractContainerMenu {

    public static final int SIZE = 54;

    private final SimpleContainer container = new SimpleContainer(SIZE);
    private int page = 0;

    public GuideBookMenu(int syncId, Inventory inventory) {
        super(GuideBookMenus.GUIDE_BOOK, syncId);
        for (int i = 0; i < SIZE; i++) {
            int col = i % 9;
            int row = i / 9;
            addSlot(new DisplaySlot(container, i, 8 + col * 18, 18 + row * 18));
        }
        // 玩家背包 27 格（y=139 起三行）+ 快捷栏 9 格（y=197），对齐原版 6 行箱子
        // ChestMenu: addStandardInventorySlots(container, 8, 18 + rows*18 + 13) = 18+108+13 = 139
        addStandardInventorySlots(inventory, 8, 139);
        fillHome();
    }

    @Override
    public void clicked(int slotId, int button, ContainerInput input, Player player) {
        // 玩家背包槽（54~89）与越界槽：交给原版默认处理拿起/放下/合并/光标；
        // 只有菜单展示槽（0~53）走我们自己的按钮分支。DisplaySlot 的 mayPickup/mayPlace=false
        // 保证菜单格仍不会被移动。
        if (slotId < 0 || slotId >= SIZE) {
            super.clicked(slotId, button, input, player);
            return;
        }
        if (page == 0) {
            // slot 1「设置」：中键（button==2）拾取复制该按钮物品，等同创造模式中键拿物品；
            // 左/右键无反应、不翻页、不发声。
            if (slotId == 1 && button == 2) {
                ItemStack settings = container.getItem(1).copy();
                if (!player.getInventory().add(settings)) {
                    player.containerMenu.setCarried(settings);
                }
                return;
            }
            // slot 22「魔法道具」：翻到列表页并翻页
            if (slotId == 22) {
                page = 1;
                fillList();
                player.playSound(SoundEvents.BOOK_PAGE_TURN, 1.0f, 1.0f);
            }
            // slot 1 左/右键、灰玻璃同理：不翻页、不发声
            return;
        }
        // 列表页（page==1）
        // slot 0「返回」：回主页并翻页
        if (slotId == 0) {
            page = 0;
            fillHome();
            player.playSound(SoundEvents.BOOK_PAGE_TURN, 1.0f, 1.0f);
            return;
        }
        // slot 9~13 五法杖条目：左键点击无限拿取对应真实法杖（中键 CLONE 不稳定，改左键直接给）；
        // 给包前写入完整 PDC 自定义数据，带数据右键才触发效果。
        if (slotId >= 9 && slotId <= 13 && button == 0) {
            StaffEntry entry = StaffEntry.ENTRIES[slotId - 9];
            ItemStack staff = new ItemStack(entry.item());
            StaffData.writePdc(staff, entry.pdcId(), entry.usage());
            if (!player.getInventory().add(staff)) {
                player.containerMenu.setCarried(staff);
            }
            player.playSound(SoundEvents.ITEM_PICKUP, 0.6f, 1.0f);
        }
    }

    /** 主页布局。 */
    private void fillHome() {
        container.clearContent();
        ItemStack pane = paneStack();
        for (int i = 0; i < SIZE; i++) {
            container.setItem(i, pane.copy());
        }

        // slot 1：红石比较器「设置」（暂未开发，点击无反应）
        ItemStack settings = new ItemStack(Items.COMPARATOR);
        settings.set(DataComponents.CUSTOM_NAME,
                Component.literal("设置").withStyle(ChatFormatting.YELLOW));
        settings.set(DataComponents.LORE, new ItemLore(List.of(
                Component.literal("暂未开发").withStyle(ChatFormatting.YELLOW),
                Component.literal("详情").withStyle(ChatFormatting.GRAY),
                Component.literal("单击打开").withStyle(ChatFormatting.GRAY)
        )));
        container.setItem(1, settings);

        // slot 22：附魔光效鞘翅「魔法道具」（点击翻列表页）
        ItemStack magic = new ItemStack(Items.ELYTRA);
        magic.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, Boolean.TRUE);
        magic.set(DataComponents.CUSTOM_NAME,
                Component.literal("魔法道具").withStyle(ChatFormatting.YELLOW));
        magic.set(DataComponents.LORE, new ItemLore(List.of(
                Component.literal("→").withStyle(ChatFormatting.GRAY),
                Component.literal("单击打开").withStyle(ChatFormatting.GREEN)
        )));
        container.setItem(22, magic);

        broadcastChanges();
    }

    /** 列表页布局：返回按钮 + 五法杖条目。 */
    private void fillList() {
        container.clearContent();
        ItemStack pane = paneStack();
        for (int i = 0; i < SIZE; i++) {
            container.setItem(i, pane.copy());
        }

        // slot 0：附魔书「返回」
        ItemStack back = new ItemStack(Items.ENCHANTED_BOOK);
        back.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, Boolean.TRUE);
        back.set(DataComponents.CUSTOM_NAME,
                Component.literal("返回").withStyle(ChatFormatting.YELLOW));
        back.set(DataComponents.LORE, new ItemLore(List.of(
                Component.literal("←").withStyle(ChatFormatting.GRAY),
                Component.literal("左键：返回上一页").withStyle(ChatFormatting.WHITE)
        )));
        container.setItem(0, back);

        // slot 9~13：五根附魔光效木棍，依次对应五法杖
        StaffEntry[] entries = StaffEntry.ENTRIES;
        for (int i = 0; i < entries.length; i++) {
            container.setItem(9 + i, entries[i].toDisplayStack());
        }

        broadcastChanges();
    }

    /** 灰色染色玻璃板（gray_stained_glass_pane）。无自定义名/lore，TOOLTIP_DISPLAY 彻底隐藏悬停文本。 */
    private static ItemStack paneStack() {
        ItemStack stack = new ItemStack(Items.STAINED_GLASS_PANE.pick(DyeColor.GRAY));
        stack.set(DataComponents.TOOLTIP_DISPLAY,
                new TooltipDisplay(true, new java.util.LinkedHashSet<>()));
        return stack;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    /** 展示槽：禁止取物、禁止放物。 */
    private static class DisplaySlot extends Slot {
        DisplaySlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean mayPickup(Player player) {
            return false;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }
    }

    /** 菜单提供者：服务端 openMenu 时使用。 */
    public record Provider() implements MenuProvider {
        @Override
        public Component getDisplayName() {
            return Component.literal("粘液科技元素法杖-移植版");
        }

        @Override
        public AbstractContainerMenu createMenu(int syncId, Inventory inventory, Player player) {
            return new GuideBookMenu(syncId, inventory);
        }
    }

    /**
     * 法杖条目元数据。名称/附魔行/元素行/操作行/次数行/ID 行，
     * 与物品 tooltip（ElementalStaffItem.appendHoverText）逐行一致。
     */
    private record StaffEntry(Component title, List<Component> lore, String slimefunId,
                               String pdcId, String usage, Item item) {

        /** 条目名称：元素法杖黄，` - ` 白，元素字按元素配色。 */
        static Component staffName(String element, ChatFormatting color) {
            return Component.literal("元素法杖").withStyle(ChatFormatting.YELLOW)
                    .append(Component.literal(" - ").withStyle(ChatFormatting.WHITE))
                    .append(Component.literal(element).withStyle(color));
        }

        /** `元素: X`：前缀灰，元素字按元素配色。 */
        static Component elementLine(String element, ChatFormatting color) {
            return Component.literal("元素: ").withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(element).withStyle(color));
        }

        /** `右键 X`：右键黄，说明白。 */
        static Component actionLine(String text) {
            return Component.literal("右键").withStyle(ChatFormatting.YELLOW)
                    .append(Component.literal(" " + text).withStyle(ChatFormatting.WHITE));
        }

        static final StaffEntry[] ENTRIES = {
                // 元素法杖（基础材料）：仅名称 + ID
                new StaffEntry(
                        Component.literal("元素法杖").withStyle(ChatFormatting.YELLOW),
                        List.of(),
                        "slimefun:staff_elemental", "STAFF_ELEMENTAL", "Infinity", StaffMod.ELEMENTAL_STAFF),
                // 风法杖
                new StaffEntry(
                        staffName("风", ChatFormatting.AQUA),
                        List.of(
                                Component.literal("海之眷顾 I").withStyle(ChatFormatting.WHITE),
                                elementLine("风", ChatFormatting.AQUA),
                                actionLine("以将你吹飞")),
                        "slimefun:staff_elemental_wind", "STAFF_ELEMENTAL_WIND", "Infinity", StaffMod.WIND_STAFF),
                // 水法杖
                new StaffEntry(
                        staffName("水", ChatFormatting.BLUE),
                        List.of(
                                Component.literal("水下速掘").withStyle(ChatFormatting.WHITE),
                                elementLine("水", ChatFormatting.BLUE),
                                actionLine("以灭掉你身上的火")),
                        "slimefun:staff_elemental_water", "STAFF_ELEMENTAL_WATER", "Infinity", StaffMod.WATER_STAFF),
                // 火法杖
                new StaffEntry(
                        staffName("火", ChatFormatting.RED),
                        List.of(
                                Component.literal("火焰附加 V").withStyle(ChatFormatting.WHITE),
                                elementLine("火", ChatFormatting.RED),
                                Component.literal("让火焰净化一切!").withStyle(ChatFormatting.RED)),
                        "slimefun:staff_elemental_fire", "STAFF_ELEMENTAL_FIRE", "Infinity", StaffMod.FIRE_STAFF),
                // 雷法杖
                new StaffEntry(
                        staffName("雷", ChatFormatting.GRAY),
                        List.of(
                                Component.literal("耐久 I").withStyle(ChatFormatting.WHITE),
                                elementLine("雷", ChatFormatting.GRAY),
                                actionLine("召唤一道闪电"),
                                Component.literal("还可以使用 ").withStyle(ChatFormatting.WHITE)
                                        .append(Component.literal("8").withStyle(ChatFormatting.YELLOW))
                                        .append(Component.literal(" 次").withStyle(ChatFormatting.YELLOW))),
                        "slimefun:staff_elemental_storm", "STAFF_ELEMENTAL_STORM", "8", StaffMod.ELEMENTAL_STORM_STAFF),
        };

        ItemStack toDisplayStack() {
            ItemStack stack = new ItemStack(Items.STICK);
            stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, Boolean.TRUE);
            stack.set(DataComponents.CUSTOM_NAME, title);

            List<Component> lore = new java.util.ArrayList<>(this.lore);
            lore.add(Component.literal(slimefunId).withStyle(ChatFormatting.GRAY));
            stack.set(DataComponents.LORE, new ItemLore(lore));
            return stack;
        }
    }
}
