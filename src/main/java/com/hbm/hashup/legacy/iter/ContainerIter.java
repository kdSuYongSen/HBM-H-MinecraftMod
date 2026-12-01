package com.hbm.hashup.legacy.iter;

import com.hbm.inventory.SlotTakeOnly;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/**
 * ITER 控制器容器（X5491 的 {@code ContainerITER}，1:1）。
 *
 * <p>
 * 5 个槽：电池、增殖进料、增殖产物、等离子覆层、副产物；
 * 玩家背包从 y=140 开始，快捷栏 y=198 —— 所以界面高 222。
 * </p>
 */
public class ContainerIter extends Container {

    private final TileEntityIter iter;

    public ContainerIter(InventoryPlayer invPlayer, TileEntityIter iter) {
        this.iter = iter;

        // 电池
        this.addSlotToContainer(new Slot(iter, TileEntityIter.SLOT_BATTERY, 107, 108));
        // 增殖进料
        this.addSlotToContainer(new Slot(iter, TileEntityIter.SLOT_BREED_IN, 26, 18));
        // 增殖产物
        this.addSlotToContainer(new SlotTakeOnly(iter, TileEntityIter.SLOT_BREED_OUT, 62, 18));
        // 等离子覆层
        this.addSlotToContainer(new Slot(iter, TileEntityIter.SLOT_SHIELD, 98, 18));
        // 副产物
        this.addSlotToContainer(new SlotTakeOnly(iter, TileEntityIter.SLOT_BYPRODUCT, 134, 18));

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                this.addSlotToContainer(new Slot(invPlayer, j + i * 9 + 9, 8 + j * 18, 84 + i * 18 + 56));
            }
        }

        for (int i = 0; i < 9; i++) {
            this.addSlotToContainer(new Slot(invPlayer, i, 8 + i * 18, 142 + 56));
        }
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        ItemStack copy = null;
        Slot slot = (Slot) this.inventorySlots.get(index);

        if (slot != null && slot.getHasStack()) {
            ItemStack stack = slot.getStack();
            copy = stack.copy();

            if (index <= TileEntityIter.SLOT_BYPRODUCT) {
                if (!this.mergeItemStack(stack, 5, this.inventorySlots.size(), true)) {
                    return null;
                }
            } else {
                // 原版就是只出不进：背包里的东西不能一键塞进机器
                return null;
            }

            if (stack.stackSize == 0) {
                slot.putStack((ItemStack) null);
            } else {
                slot.onSlotChanged();
            }
        }
        return copy;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return this.iter.isUseableByPlayer(player);
    }
}
