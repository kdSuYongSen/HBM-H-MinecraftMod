package com.hbm.inventory.container;

import api.hbm.energymk2.IBatteryItem;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.trait.FT_Combustible;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.tileentity.machine.TileEntityMachineTurbineGas;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerMachineTurbineGas extends Container {
   private TileEntityMachineTurbineGas turbinegas;

   public ContainerMachineTurbineGas(InventoryPlayer invPlayer, TileEntityMachineTurbineGas te) {
      this.turbinegas = te;
      this.addSlotToContainer(new Slot(te, 0, 8, 109));
      this.addSlotToContainer(new Slot(te, 1, 36, 17));

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 9; j++) {
            this.addSlotToContainer(new Slot(invPlayer, j + i * 9 + 9, 8 + j * 18, 141 + i * 18));
         }
      }

      for (int i = 0; i < 9; i++) {
         this.addSlotToContainer(new Slot(invPlayer, i, 8 + i * 18, 199));
      }
   }

   public ItemStack transferStackInSlot(EntityPlayer p_82846_1_, int par2) {
      ItemStack var3 = null;
      Slot var4 = (Slot)this.inventorySlots.get(par2);
      if (var4 != null && var4.getHasStack()) {
         ItemStack var5 = var4.getStack();
         var3 = var5.copy();
         if (par2 <= 1) {
            if (!this.mergeItemStack(var5, 2, this.inventorySlots.size(), true)) {
               return null;
            }
         } else if (var5.getItem() instanceof IBatteryItem) {
            if (!this.mergeItemStack(var5, 0, 1, true)) {
               return null;
            }
         } else {
            if (!(var5.getItem() instanceof IItemFluidIdentifier)) {
               return null;
            }

            IItemFluidIdentifier id = (IItemFluidIdentifier)var5.getItem();
            FluidType type = id.getType(this.turbinegas.getWorldObj(), this.turbinegas.xCoord, this.turbinegas.yCoord, this.turbinegas.zCoord, var5);
            if (!type.hasTrait(FT_Combustible.class) || type.getTrait(FT_Combustible.class).getGrade() != FT_Combustible.FuelGrade.GAS) {
               return null;
            }

            if (!this.mergeItemStack(var5, 1, 2, true)) {
               return null;
            }
         }

         if (var5.stackSize == 0) {
            var4.putStack((ItemStack)null);
         } else {
            var4.onSlotChanged();
         }
      }

      return var3;
   }

   public boolean canInteractWith(EntityPlayer player) {
      return this.turbinegas.isUseableByPlayer(player);
   }
}
