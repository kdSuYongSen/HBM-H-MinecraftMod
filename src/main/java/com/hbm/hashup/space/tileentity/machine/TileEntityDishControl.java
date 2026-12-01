// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityDishControl.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.blocks.machine.MachineStardar;
import com.hbm.tileentity.TileEntityMachineBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import com.hbm.hashup.space.content.SpaceMachineBlocks;

public class TileEntityDishControl extends TileEntityMachineBase {
   private TileEntityMachineStardar dish;
   public int[] linkPosition = new int[3];
   public boolean isLinked;
   private boolean foundLink = false;
   AxisAlignedBB bb = null;

   public TileEntityDishControl() {
      super(0);
   }

   @Override
   public String getName() {
      return "container.dishControl";
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.isLinked = nbt.getBoolean("isLinked");
      this.linkPosition[0] = nbt.getInteger("linkPosX");
      this.linkPosition[1] = nbt.getInteger("linkPosY");
      this.linkPosition[2] = nbt.getInteger("linkPosZ");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("isLinked", this.isLinked);
      if (this.linkPosition[0] != 0 || this.linkPosition[1] != 0 || this.linkPosition[2] != 0) {
         nbt.setInteger("linkPosX", this.linkPosition[0]);
         nbt.setInteger("linkPosY", this.linkPosition[1]);
         nbt.setInteger("linkPosZ", this.linkPosition[2]);
      }
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (!this.foundLink && this.isLinked) {
            this.isLinked = this.establishLink(this.linkPosition[0], this.linkPosition[1], this.linkPosition[2]);
            this.foundLink = true;
         }

         this.networkPackNT(15);
      }
   }

   @SideOnly(Side.CLIENT)
   public TileEntityMachineStardar getLinkedDishClientSafe() {
      if (this.dish == null && this.isLinked) {
         TileEntity te = this.worldObj.getTileEntity(this.linkPosition[0], this.linkPosition[1], this.linkPosition[2]);
         if (te instanceof TileEntityMachineStardar) {
            this.dish = (TileEntityMachineStardar)te;
         }
      }

      return this.dish;
   }

   @SideOnly(Side.CLIENT)
   public boolean starDarHasDisk() {
      TileEntityMachineStardar link = this.getLinkedDishClientSafe();
      return link != null && link.slots[0] != null;
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(this.isLinked);
      buf.writeInt(this.linkPosition[0]);
      buf.writeInt(this.linkPosition[1]);
      buf.writeInt(this.linkPosition[2]);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.isLinked = buf.readBoolean();
      this.linkPosition[0] = buf.readInt();
      this.linkPosition[1] = buf.readInt();
      this.linkPosition[2] = buf.readInt();
   }

   public Packet getDescriptionPacket() {
      NBTTagCompound nbt = new NBTTagCompound();
      this.writeToNBT(nbt);
      return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 0, nbt);
   }

   public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
      this.readFromNBT(pkt.func_148857_g());
   }

   public void TryLink(ItemStack stack) {
      this.isLinked = this.linkWithSensor(stack);
   }

   private boolean linkWithSensor(ItemStack stack) {
      if (stack.getItem() != null && stack.stackTagCompound != null) {
         int x = stack.stackTagCompound.getInteger("x");
         int y = stack.stackTagCompound.getInteger("y");
         int z = stack.stackTagCompound.getInteger("z");
         return this.establishLink(x, y, z);
      } else {
         return false;
      }
   }

   private boolean establishLink(int x, int y, int z) {
      Block b = this.worldObj.getBlock(x, y, z);
      if (b == SpaceMachineBlocks.machine_stardar) {
         int[] pos = ((MachineStardar)SpaceMachineBlocks.machine_stardar).findCore(this.worldObj, x, y, z);
         if (pos != null) {
            TileEntity tile = this.worldObj.getTileEntity(pos[0], pos[1], pos[2]);
            if (tile instanceof TileEntityMachineStardar) {
               this.linkPosition = pos;
               return true;
            }
         }
      }

      return false;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 1, this.zCoord + 2);
      }

      return this.bb;
   }
}
