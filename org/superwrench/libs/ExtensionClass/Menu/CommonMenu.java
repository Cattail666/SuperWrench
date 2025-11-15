package org.superwrench.libs.ExtensionClass.Menu;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.adaptation.Adaptationsforstarrysky;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class CommonMenu extends AbstractContainerMenu{
    // 使用原版标准位置
    private static final int PLAYER_INVENTORY_X = 8;
    private static final int PLAYER_INVENTORY_Y = 84;
    private static final int HOTBAR_X = 8;
    private static final int HOTBAR_Y = 142;

    public ContainerLevelAccess access;
    public Inventory playerInventory;
    public Container container;
    public BlockPos blockPos;

    //SERVER
    public CommonMenu(@Nullable MenuType<?> menuType, int containerId, Inventory playerInventory, Container containers, ContainerLevelAccess assessor, BlockPos blockPos) {
        super(menuType, containerId);
        this.access = assessor;
        this.playerInventory = playerInventory;
        this.container = containers;
        this.blockPos = blockPos;
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int slotIndex) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);

        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack rawStack = slot.getItem();
        itemstack = rawStack.copy();

        // 获取容器中的槽位总数
        int totalSlots = this.slots.size();

        // 定义机器槽位和玩家槽位的分界点
        // 假设前 machineSlotCount 个槽位是机器槽位，其余是玩家槽位
        int playerInventoryStart = 2; // 根据你的实际情况调整这个数字
        int playerInventoryEnd = totalSlots - 1;

        // 计算玩家主库存和快捷栏的分界
        int hotbarStart = playerInventoryEnd - 8; // 快捷栏通常是最后9个槽位

        // 如果点击的是机器槽位
        if (slotIndex < playerInventoryStart) {
            // 尝试将物品移到玩家库存（包括快捷栏）
            if (!this.moveItemStackTo(rawStack, playerInventoryStart, totalSlots, true)) {
                return ItemStack.EMPTY;
            }
        }
        // 如果点击的是玩家库存槽位
        else {
            // 先尝试将物品移到机器槽位
            boolean movedToMachine = false;
            for (int i = 0; i < playerInventoryStart; i++) {
                Slot machineSlot = this.slots.get(i);
                if (machineSlot.mayPlace(rawStack)) {
                    if (this.moveItemStackTo(rawStack, i, i + 1, false)) {
                        movedToMachine = true;
                        break;
                    }
                }
            }

            // 如果无法移到机器槽位，处理玩家库存内部的转移
            if (!movedToMachine) {
                // 如果点击的是玩家主库存（不是快捷栏）
                if (slotIndex < hotbarStart) {
                    // 尝试移到快捷栏
                    if (!this.moveItemStackTo(rawStack, hotbarStart, totalSlots, false)) {
                        return ItemStack.EMPTY;
                    }
                }
                // 如果点击的是快捷栏
                else if (slotIndex <= playerInventoryEnd) {
                    // 尝试移到玩家主库存
                    if (!this.moveItemStackTo(rawStack, playerInventoryStart, hotbarStart, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            }
        }

        if (rawStack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        if (rawStack.getCount() == itemstack.getCount()) {
            return ItemStack.EMPTY;
        }

        slot.onTake(player, rawStack);
        return itemstack;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return AbstractContainerMenu.stillValid(this.access, player, Adaptationsforstarrysky.Hurricane_Killer.get());
    }

    public void addPlayerInventory(Inventory playerInventory) {
        // 添加玩家主库存 (27个槽位) - 使用精确的原版布局
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                int index = col + row * 9 + 9; // +9 跳过快捷栏
                int x = PLAYER_INVENTORY_X + col * 18;
                int y = PLAYER_INVENTORY_Y + row * 18;
                this.addSlot(new Slot(playerInventory, index, x, y));
            }
        }

        // 添加快捷栏 (9个槽位) - 使用精确的原版布局
        for (int col = 0; col < 9; ++col) {
            int x = HOTBAR_X + col * 18;
            int y = HOTBAR_Y;
            this.addSlot(new Slot(playerInventory, col, x, y));
        }
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
    }

    public void addOutputSlot(Container container, int index, int inScreenX, int inScreenY){
        if(container instanceof SimpleContainer simpleContainer){
            if(simpleContainer.getContainerSize() < index + 1){
                System.out.println("add err! ,Your index go over this range!");
                return;
            }
        }
        this.addSlot(new Slot(container, index,inScreenX, inScreenY ){
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return false;
            }
        });
    }
    public void addInputSlot(Container container, int index, int outScreenX, int outScreenY){
        if(container instanceof SimpleContainer simpleContainer){
            if(simpleContainer.getContainerSize() < index+1){
                System.out.println("add err! ,Your index go over this range!");
                return;
            }
        }
        this.addSlot(new Slot(container, index,outScreenX, outScreenY ));
    }
    public void addFuleSlot(Container container, int index, int outScreenX, int outScreenY){
        if(container instanceof SimpleContainer simpleContainer){
            if(simpleContainer.getContainerSize() < index+1){
                System.out.println("add err! ,Your index go over this range!");
                return;
            }
        }
        this.addSlot(new Slot(container, index,outScreenX, outScreenY ){
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.getBurnTime(null) > 0;
            }
        });
    }
}
