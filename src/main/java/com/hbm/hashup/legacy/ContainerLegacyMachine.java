package com.hbm.hashup.legacy;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/**
 * 历史机器的通用容器。
 *
 * <p>布局按机器类型区分：加工机是「输入区 + 输出槽 + 电池槽」，
 * 发电机是「燃料/水/升级槽 + 电池槽」，容器机则是整片槽位。</p>
 */
public class ContainerLegacyMachine extends Container {

    private final TileEntityLegacyMachine te;

    public ContainerLegacyMachine(InventoryPlayer playerInv, TileEntityLegacyMachine te) {
        this.te = te;

        int inputs = te.getInputSlots();
        LegacyMachineKind kind = te.getDef().kind;
        boolean processor = kind == LegacyMachineKind.PROCESSOR;

        if (processor && inputs >= 9) {
            // 装配机：3×3 输入
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 3; col++) {
                    this.addSlotToContainer(new Slot(te, row * 3 + col, 26 + col * 18, 17 + row * 18));
                }
            }
        } else if (inputs == 1) {
            this.addSlotToContainer(new Slot(te, 0, 44, 35));
        } else {
            // 核能熔炉（燃料 + 待烧）、煤发电机（水 + 燃料）、涡轮风扇（燃料 + 升级）
            for (int i = 0; i < inputs; i++) {
                this.addSlotToContainer(new Slot(te, i, 35, 22 + i * 20));
            }
        }

        if (processor) {
            this.addSlotToContainer(new Slot(te, te.getOutputSlot(), 116, 35) {

                @Override
                public boolean isItemValid(ItemStack stack) {
                    return false;
                }
            });
            this.addSlotToContainer(new Slot(te, te.getBatterySlot(), 116, 55) {

                @Override
                public boolean isItemValid(ItemStack stack) {
                    return te.isItemValidForSlot(te.getBatterySlot(), stack);
                }
            });
        } else if (kind == LegacyMachineKind.GENERATOR || kind == LegacyMachineKind.SOLAR) {
            this.addSlotToContainer(new Slot(te, te.getBatterySlot(), 116, 35) {

                @Override
                public boolean isItemValid(ItemStack stack) {
                    return te.isItemValidForSlot(te.getBatterySlot(), stack);
                }
            });
        } else {
            // 容器机：多出来的槽位继续按 3 列排布
            for (int i = inputs; i < te.getSizeInventory(); i++) {
                int idx = i - inputs;
                this.addSlotToContainer(new Slot(te, i, 98 + (idx % 3) * 18, 17 + (idx / 3) * 18));
            }
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlotToContainer(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlotToContainer(new Slot(playerInv, col, 8 + col * 18, 142));
        }
    }

    public TileEntityLegacyMachine getTileEntity() {
        return te;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return te.isUseableByPlayer(player);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        ItemStack result = null;
        Slot slot = index >= 0 && index < this.inventorySlots.size() ? (Slot) this.inventorySlots.get(index) : null;
        if (slot == null || !slot.getHasStack()) {
            return null;
        }

        ItemStack stack = slot.getStack();
        result = stack.copy();
        int machineSlots = te.getSizeInventory();

        if (index < machineSlots) {
            if (!this.mergeItemStack(stack, machineSlots, this.inventorySlots.size(), true)) {
                return null;
            }
        } else if (te.getDef().kind == LegacyMachineKind.STORAGE) {
            if (!this.mergeItemStack(stack, 0, machineSlots, false)) {
                return null;
            }
        } else if (te.isItemValidForSlot(te.getBatterySlot(), stack)) {
            if (!this.mergeItemStack(stack, te.getBatterySlot(), te.getBatterySlot() + 1, false)
                && !this.mergeItemStack(stack, 0, te.getInputSlots(), false)) {
                return null;
            }
        } else if (!this.mergeItemStack(stack, 0, te.getInputSlots(), false)) {
            return null;
        }

        if (stack.stackSize == 0) {
            slot.putStack(null);
        } else {
            slot.onSlotChanged();
        }

        if (stack.stackSize == result.stackSize) {
            return null;
        }
        slot.onPickupFromSlot(player, stack);
        return result;
    }
}
