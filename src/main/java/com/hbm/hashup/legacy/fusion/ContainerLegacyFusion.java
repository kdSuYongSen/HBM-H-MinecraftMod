package com.hbm.hashup.legacy.fusion;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/**
 * 旧聚变堆控制器的容器：12 个机器槽 + 玩家背包。
 *
 * <p>
 * 槽位坐标与上游 {@code ContainerFusionMultiblock} 完全一致（GUI 坐标）：
 * 0 水入 (8,90) / 1 电池 (26,90) / 2 氘入 (134,90) / 3 氚入 (152,90) /
 * 4–7 点火核心 (53,45)(107,45)(53,81)(107,81) / 8 保险丝 (80,63) /
 * 9 水出 (8,108) / 10 氘出 (134,108) / 11 氚出 (152,108)。
 * </p>
 *
 * <p>
 * Shift 键方向也照上游：机器里的东西只能 Shift 到玩家背包，
 * 玩家背包里的东西<b>不能</b> Shift 回机器（上游直接返回 null）。
 * 上游那个「先 copy 再 merge、返回原始副本」的老写法也原样保留。
 * </p>
 */
public class ContainerLegacyFusion extends Container {

    private final TileEntityLegacyFusion fusion;

    /** 上游的进度条 1 号位：0 = 熄火（清等离子），1 = 点火（铺等离子）。 */
    private boolean isRunning;

    public ContainerLegacyFusion(InventoryPlayer inventory, TileEntityLegacyFusion fusion) {
        this.fusion = fusion;

        this.addSlotToContainer(new Slot(fusion, 0, 8, 90));
        this.addSlotToContainer(new Slot(fusion, 1, 26, 90));
        this.addSlotToContainer(new Slot(fusion, 2, 134, 90));
        this.addSlotToContainer(new Slot(fusion, 3, 152, 90));
        this.addSlotToContainer(new Slot(fusion, 4, 53, 45));
        this.addSlotToContainer(new Slot(fusion, 5, 107, 45));
        this.addSlotToContainer(new Slot(fusion, 6, 53, 81));
        this.addSlotToContainer(new Slot(fusion, 7, 107, 81));
        this.addSlotToContainer(new Slot(fusion, 8, 80, 63));
        this.addSlotToContainer(new Slot(fusion, 9, 8, 108));
        this.addSlotToContainer(new Slot(fusion, 10, 134, 108));
        this.addSlotToContainer(new Slot(fusion, 11, 152, 108));

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlotToContainer(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 140 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlotToContainer(new Slot(inventory, col, 8 + col * 18, 198));
        }
    }

    public TileEntityLegacyFusion getFusion() {
        return this.fusion;
    }

    /** 上游：界面打开时先把运行状态推给客户端。 */
    @Override
    public void addCraftingToCrafters(ICrafting crafting) {
        super.addCraftingToCrafters(crafting);
        crafting.sendProgressBarUpdate(this, 1, this.isRunning ? 1 : 0);
    }

    /** 上游：运行状态变了就通知客户端（进度条 1 号位）。 */
    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();

        for (int i = 0; i < this.crafters.size(); i++) {
            ICrafting crafting = (ICrafting) this.crafters.get(i);
            if (this.isRunning != this.fusion.isRunning()) {
                crafting.sendProgressBarUpdate(this, 1, this.fusion.isRunning() ? 1 : 0);
            }
        }
        this.isRunning = this.fusion.isRunning();
    }

    /** 上游：进度条 1 号位，0 = 清掉环上等离子，1 = 铺满环上等离子。 */
    @Override
    public void updateProgressBar(int id, int progress) {
        if (id != 1) {
            return;
        }
        if (progress == 0) {
            this.fusion.emptyPlasma();
        } else {
            this.fusion.fillPlasma();
        }
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = (Slot) this.inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) {
            return null;
        }
        ItemStack stack = slot.getStack();
        ItemStack copy = stack.copy();

        if (index <= 11) {
            if (!this.mergeItemStack(stack, 12, this.inventorySlots.size(), true)) {
                return null;
            }
        } else {
            // 上游：玩家背包里的东西不能 Shift 进机器
            return null;
        }

        if (stack.stackSize == 0) {
            slot.putStack(null);
        } else {
            slot.onSlotChanged();
        }
        return copy;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return this.fusion.isUseableByPlayer(player);
    }
}
