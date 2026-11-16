package com.hbm.tileentity.network;

import api.hbm.conveyor.IConveyorBelt;
import com.hbm.entity.item.EntityMovingPackage;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerCraneBoxer;
import com.hbm.inventory.gui.GUICraneBoxer;
import com.hbm.tileentity.IGUIProvider;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityCraneBoxer extends TileEntityCraneBase implements IGUIProvider, IControlReceiver {
   public byte mode = 0;
   public static final byte MODE_4 = 0;
   public static final byte MODE_8 = 1;
   public static final byte MODE_16 = 2;
   public static final byte MODE_REDSTONE = 3;
   private boolean lastRedstone = false;

   public TileEntityCraneBoxer() {
      super(21);
   }

   @Override
   public String getName() {
      return "container.craneBoxer";
   }

   @Override
   public void updateEntity() {
      super.updateEntity();
      if (!this.worldObj.isRemote) {
         boolean redstone = this.worldObj.isBlockIndirectlyGettingPowered(this.xCoord, this.yCoord, this.zCoord);
         if (this.mode == 3 && redstone && !this.lastRedstone) {
            ForgeDirection outputSide = this.getOutputSide();
            Block b = this.worldObj.getBlock(this.xCoord + outputSide.offsetX, this.yCoord + outputSide.offsetY, this.zCoord + outputSide.offsetZ);
            IConveyorBelt belt = null;
            if (b instanceof IConveyorBelt) {
               belt = (IConveyorBelt)b;
            }

            int pack = 0;

            for (int i = 0; i < this.slots.length; i++) {
               if (this.slots[i] != null) {
                  pack++;
               }
            }

            if (belt != null && pack > 0) {
               ItemStack[] box = new ItemStack[pack];

               for (int ix = 0; ix < this.slots.length && pack > 0; ix++) {
                  if (this.slots[ix] != null) {
                     box[--pack] = this.slots[ix].copy();
                     this.slots[ix] = null;
                  }
               }

               EntityMovingPackage moving = new EntityMovingPackage(this.worldObj);
               Vec3 pos = Vec3.createVectorHelper(
                  this.xCoord + 0.5 + outputSide.offsetX * 0.55, this.yCoord + 0.5 + outputSide.offsetY * 0.55, this.zCoord + 0.5 + outputSide.offsetZ * 0.55
               );
               Vec3 snap = belt.getClosestSnappingPosition(
                  this.worldObj, this.xCoord + outputSide.offsetX, this.yCoord + outputSide.offsetY, this.zCoord + outputSide.offsetZ, pos
               );
               moving.setPosition(snap.xCoord, snap.yCoord, snap.zCoord);
               moving.setItemStacks(box);
               this.worldObj.spawnEntityInWorld(moving);
            }
         }

         this.lastRedstone = redstone;
         if (this.mode != 3 && this.worldObj.getTotalWorldTime() % 2L == 0L) {
            int pack = 1;
            switch (this.mode) {
               case 0:
                  pack = 4;
                  break;
               case 1:
                  pack = 8;
                  break;
               case 2:
                  pack = 16;
            }

            int fullStacks = 0;

            for (int ixx = 0; ixx < this.slots.length; ixx++) {
               if (this.slots[ixx] != null && this.slots[ixx].stackSize == this.slots[ixx].getMaxStackSize()) {
                  fullStacks++;
               }
            }

            ForgeDirection outputSidex = this.getOutputSide();
            Block bx = this.worldObj.getBlock(this.xCoord + outputSidex.offsetX, this.yCoord + outputSidex.offsetY, this.zCoord + outputSidex.offsetZ);
            IConveyorBelt beltx = null;
            if (bx instanceof IConveyorBelt) {
               beltx = (IConveyorBelt)bx;
            }

            if (beltx != null && fullStacks >= pack) {
               ItemStack[] box = new ItemStack[pack];

               for (int ixxx = 0; ixxx < this.slots.length && pack > 0; ixxx++) {
                  if (this.slots[ixxx] != null && this.slots[ixxx].stackSize == this.slots[ixxx].getMaxStackSize()) {
                     box[--pack] = this.slots[ixxx].copy();
                     this.slots[ixxx] = null;
                  }
               }

               EntityMovingPackage moving = new EntityMovingPackage(this.worldObj);
               Vec3 pos = Vec3.createVectorHelper(
                  this.xCoord + 0.5 + outputSidex.offsetX * 0.55,
                  this.yCoord + 0.5 + outputSidex.offsetY * 0.55,
                  this.zCoord + 0.5 + outputSidex.offsetZ * 0.55
               );
               Vec3 snap = beltx.getClosestSnappingPosition(
                  this.worldObj, this.xCoord + outputSidex.offsetX, this.yCoord + outputSidex.offsetY, this.zCoord + outputSidex.offsetZ, pos
               );
               moving.setPosition(snap.xCoord, snap.yCoord, snap.zCoord);
               moving.setItemStacks(box);
               this.worldObj.spawnEntityInWorld(moving);
            }
         }

         this.networkPackNT(15);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeByte(this.mode);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.mode = buf.readByte();
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int p_94128_1_) {
      return new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20};
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack itemStack) {
      return true;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.mode = nbt.getByte("mode");
      this.lastRedstone = nbt.getBoolean("lastRedstone");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setByte("mode", this.mode);
      nbt.setBoolean("lastRedstone", this.lastRedstone);
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerCraneBoxer(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUICraneBoxer(player.inventory, this);
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return Vec3.createVectorHelper(this.xCoord - player.posX, this.yCoord - player.posY, this.zCoord - player.posZ).lengthVector() < 20.0;
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("toggle")) {
         this.mode = (byte)((this.mode + 1) % 4);
      }
   }
}
