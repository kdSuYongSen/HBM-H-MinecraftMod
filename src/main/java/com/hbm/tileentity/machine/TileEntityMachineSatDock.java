package com.hbm.tileentity.machine;

import com.hbm.blocks.ModBlocks;
import com.hbm.handler.MultiblockHandlerXR;
import com.hbm.inventory.container.ContainerSatDock;
import com.hbm.inventory.gui.GUISatDock;
import com.hbm.items.ISatChip;
import com.hbm.items.ModItems;
import com.hbm.saveddata.SatelliteSavedData;
import com.hbm.saveddata.satellites.SatelliteBase;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.fauxpointtwelve.BlockPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineSatDock extends TileEntityMachineBase implements IGUIProvider {
   private static final int[] access = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14};
   private AxisAlignedBB aabb;

   public TileEntityMachineSatDock() {
      super(16);
   }

   @Override
   public String getName() {
      return "container.satDock";
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int p_94128_1_) {
      return access;
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack itemStack) {
      return i == 15;
   }

   @Override
   public boolean canInsertItem(int i, ItemStack itemStack, int j) {
      return this.isItemValidForSlot(i, itemStack);
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return true;
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.getBlockMetadata() < 12) {
            MultiblockHandlerXR.fillSpace(
               this.worldObj, this.xCoord, this.yCoord, this.zCoord, new int[]{0, 0, 1, 1, 1, 1}, ModBlocks.sat_dock, ForgeDirection.NORTH
            );
            return;
         }

         long time = this.worldObj.getTotalWorldTime() + BlockPos.getIdentity(this.xCoord, this.yCoord, this.zCoord);
         if (time % 20L == 0L && this.slots[15] != null && this.slots[15].getItem() == ModItems.sat_chip) {
            int freq = ISatChip.getFreqS(this.slots[15]);
            SatelliteSavedData data = SatelliteSavedData.getData(this.worldObj);
            SatelliteBase sat = data.getSatFromFreq(freq);
            if (sat != null) {
               sat.tryRequestItems(this.worldObj, this.xCoord, this.yCoord, this.zCoord);
            }
         }
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.aabb == null) {
         this.aabb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 1, this.zCoord + 2);
      }

      return this.aabb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerSatDock(player.inventory, this);
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUISatDock(player.inventory, this);
   }
}
