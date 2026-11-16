package com.hbm.tileentity.machine.rbmk;

import com.hbm.handler.neutron.RBMKNeutronHandler;
import com.hbm.inventory.container.ContainerRBMKStorage;
import com.hbm.inventory.gui.GUIRBMKStorage;
import com.hbm.items.machine.ItemRBMKRod;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class TileEntityRBMKStorage extends TileEntityRBMKSlottedBase implements IRBMKLoadable {
   public TileEntityRBMKStorage() {
      super(12);
   }

   @Override
   public String getName() {
      return "container.rbmkStorage";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote && this.worldObj.getTotalWorldTime() % 10L == 0L) {
         for (int i = 0; i < this.slots.length - 1; i++) {
            if (this.slots[i] == null && this.slots[i + 1] != null) {
               this.slots[i] = this.slots[i + 1];
               this.slots[i + 1] = null;
            }
         }
      }

      super.updateEntity();
   }

   @Override
   public RBMKNeutronHandler.RBMKType getRBMKType() {
      return RBMKNeutronHandler.RBMKType.OTHER;
   }

   @Override
   public TileEntityRBMKConsole.ColumnType getConsoleType() {
      return TileEntityRBMKConsole.ColumnType.STORAGE;
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack itemStack) {
      return itemStack.getItem() instanceof ItemRBMKRod;
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return true;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int p_94128_1_) {
      return new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11};
   }

   @Override
   public boolean canLoad(ItemStack toLoad) {
      return this.slots[11] == null;
   }

   @Override
   public void load(ItemStack toLoad) {
      this.slots[11] = toLoad.copy();
   }

   @Override
   public boolean canUnload() {
      return this.slots[0] != null;
   }

   @Override
   public ItemStack provideNext() {
      return this.slots[0];
   }

   @Override
   public void unload() {
      this.slots[0] = null;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerRBMKStorage(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIRBMKStorage(player.inventory, this);
   }
}
