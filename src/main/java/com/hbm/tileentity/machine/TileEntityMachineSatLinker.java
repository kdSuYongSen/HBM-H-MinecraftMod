package com.hbm.tileentity.machine;

import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.inventory.container.ContainerMachineSatLinker;
import com.hbm.inventory.gui.GUIMachineSatLinker;
import com.hbm.items.ISatChip;
import com.hbm.saveddata.SatelliteSavedData;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class TileEntityMachineSatLinker extends TileEntityMachineBase implements IGUIProvider, IRORValueProvider, IRORInteractive {
   public static final int SAT_ID_RANGE = 10000000;

   public TileEntityMachineSatLinker() {
      super(3);
   }

   @Override
   public String getName() {
      return "container.satLinker";
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack stack) {
      return stack.getItem() instanceof ISatChip;
   }

   @Override
   public boolean canExtractItem(int slot, ItemStack stack, int side) {
      return ISatChip.getFreqS(this.slots[0]) == ISatChip.getFreqS(this.slots[1]);
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{1};
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.slots[0] != null && this.slots[1] != null && this.slots[0].getItem() instanceof ISatChip && this.slots[1].getItem() instanceof ISatChip) {
            ISatChip.setFreqS(this.slots[1], ISatChip.getFreqS(this.slots[0]));
         }

         if (this.slots[2] != null && this.slots[2].getItem() instanceof ISatChip) {
            SatelliteSavedData satelliteData = SatelliteSavedData.getData(this.worldObj);
            int newId = this.worldObj.rand.nextInt(10000000);
            if (!satelliteData.isFreqTaken(newId)) {
               ISatChip.setFreqS(this.slots[2], newId);
            }
         }
      }
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:freq", "FUN:setfreq!freq"};
   }

   @Override
   public String provideRORValue(String name) {
      return "VAL:freq".equals(name) ? "" + ISatChip.getFreqS(this.slots[0]) : null;
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:setfreq".equals(name) && params.length == 1) {
         ISatChip.setFreqS(this.slots[0], IRORInteractive.parseInt(params[0], 1, 10000000));
         return null;
      } else {
         return null;
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineSatLinker(player.inventory, this);
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineSatLinker(player.inventory, this);
   }
}
