package com.hbm.hashup.legacy.iter;

import com.hbm.inventory.SlotTakeOnly;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/**
 * 等离子加热器的容器：电池槽 + 两组「进气槽 / 空罐回收槽」。
 * 槽位坐标照旧版 {@code ContainerPlasmaHeater}，与 {@code gui_fusion_heater.png} 对齐。
 */
public class ContainerPlasmaHeater extends Container {

    private final TileEntityPlasmaHeater heater;

    public ContainerPlasmaHeater(InventoryPlayer invPlayer, TileEntityPlasmaHeater heater) {
        this.heater = heater;

        this.addSlotToContainer(new Slot(heater, TileEntityPlasmaHeater.SLOT_BATTERY, 8, 53));
        this.addSlotToContainer(new Slot(heater, TileEntityPlasmaHeater.SLOT_GAS_A_IN, 44, 17));
        this.addSlotToContainer(new SlotTakeOnly(heater, TileEntityPlasmaHeater.SLOT_GAS_A_OUT, 44, 53));
        this.addSlotToContainer(new Slot(heater, TileEntityPlasmaHeater.SLOT_GAS_B_IN, 152, 17));
        this.addSlotToContainer(new SlotTakeOnly(heater, TileEntityPlasmaHeater.SLOT_GAS_B_OUT, 152, 53));

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                this.addSlotToContainer(new Slot(invPlayer, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }
        for (int i = 0; i < 9; i++) {
            this.addSlotToContainer(new Slot(invPlayer, i, 8 + i * 18, 142));
        }
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        ItemStack copy = null;
        Slot slot = (Slot) this.inventorySlots.get(index);

        if (slot != null && slot.getHasStack()) {
            ItemStack stack = slot.getStack();
            copy = stack.copy();

            if (index <= TileEntityPlasmaHeater.SLOT_GAS_B_OUT) {
                if (!this.mergeItemStack(stack, 5, this.inventorySlots.size(), true)) {
                    return null;
                }
            } else if (!this.mergeItemStack(stack, 0, 1, false)) {
                // 只有电池槽能自动收，气体罐让玩家自己放（避免把任意物品塞进进气槽）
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
        return this.heater.isUseableByPlayer(player);
    }
}
