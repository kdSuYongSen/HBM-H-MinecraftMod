package com.hbm.tileentity.machine;

import api.hbm.block.ICrucibleAcceptor;
import com.hbm.interfaces.ICopiable;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.NTMMaterial;
import com.hbm.tileentity.TileEntityLoadedBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public abstract class TileEntityFoundryBase extends TileEntityLoadedBase implements ICrucibleAcceptor, ICopiable {
   public NTMMaterial type;
   protected NTMMaterial lastType;
   public int amount;
   protected int lastAmount;

   public void updateEntity() {
      if (this.worldObj.isRemote) {
         if (this.shouldClientReRender() && this.lastType != this.type || this.lastAmount != this.amount) {
            this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
            this.lastType = this.type;
            this.lastAmount = this.amount;
         }
      } else if (this.lastType != this.type || this.lastAmount != this.amount) {
         this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
         this.lastType = this.type;
         this.lastAmount = this.amount;
      }
   }

   protected boolean shouldClientReRender() {
      return true;
   }

   public Packet getDescriptionPacket() {
      NBTTagCompound nbt = new NBTTagCompound();
      this.writeToNBT(nbt);
      return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 0, nbt);
   }

   public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
      this.readFromNBT(pkt.func_148857_g());
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.type = Mats.matById.get(nbt.getInteger("type"));
      this.amount = nbt.getInteger("amount");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      if (this.type == null) {
         nbt.setInteger("type", -1);
      } else {
         nbt.setInteger("type", this.type.id);
      }

      nbt.setInteger("amount", this.amount);
   }

   public abstract int getCapacity();

   public boolean standardCheck(World world, int x, int y, int z, ForgeDirection side, Mats.MaterialStack stack) {
      return this.type != null && this.type != stack.material && this.amount > 0 ? false : this.amount < this.getCapacity();
   }

   public Mats.MaterialStack standardAdd(World world, int x, int y, int z, ForgeDirection side, Mats.MaterialStack stack) {
      this.type = stack.material;
      if (stack.amount + this.amount <= this.getCapacity()) {
         this.amount = this.amount + stack.amount;
         return null;
      } else {
         int required = this.getCapacity() - this.amount;
         this.amount = this.getCapacity();
         stack.amount -= required;
         return stack;
      }
   }

   @Override
   public boolean canAcceptPartialFlow(World world, int x, int y, int z, ForgeDirection side, Mats.MaterialStack stack) {
      return this.standardCheck(world, x, y, z, side, stack);
   }

   @Override
   public Mats.MaterialStack flow(World world, int x, int y, int z, ForgeDirection side, Mats.MaterialStack stack) {
      return this.standardAdd(world, x, y, z, side, stack);
   }

   @Override
   public boolean canAcceptPartialPour(World world, int x, int y, int z, double dX, double dY, double dZ, ForgeDirection side, Mats.MaterialStack stack) {
      return side != ForgeDirection.UP ? false : this.standardCheck(world, x, y, z, side, stack);
   }

   @Override
   public Mats.MaterialStack pour(World world, int x, int y, int z, double dX, double dY, double dZ, ForgeDirection side, Mats.MaterialStack stack) {
      return this.standardAdd(world, x, y, z, side, stack);
   }

   @Override
   public NBTTagCompound getSettings(World world, int x, int y, int z) {
      NBTTagCompound nbt = new NBTTagCompound();
      if (this.type != null) {
         nbt.setIntArray("matFilter", new int[]{this.type.id});
      }

      return nbt;
   }

   @Override
   public void pasteSettings(NBTTagCompound nbt, int index, World world, EntityPlayer player, int x, int y, int z) {
   }
}
