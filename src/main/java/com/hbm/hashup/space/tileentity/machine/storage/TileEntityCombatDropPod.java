// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/storage/TileEntityCombatDropPod.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine.storage;

import com.hbm.hashup.space.config.SpaceConfig;
import com.hbm.tileentity.IBufPacketReceiver;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

public class TileEntityCombatDropPod extends TileEntity implements IBufPacketReceiver {
   public NBTTagCompound entityType;
   public int amount;
   public int color;
   public int delay = 40;
   public double hatchopen;
   public double hatchopen2;
   public double prevHatchopen;
   public double prevHatchopen2;

   public void setPayload(NBTTagCompound entityType, int amount, int color) {
      this.entityType = entityType;
      this.amount = amount;
      this.color = color;
   }

   public int getColor() {
      return this.color;
   }

   public void setColor(int color) {
      this.color = color;
   }

   public void updateEntity() {
      this.prevHatchopen = this.hatchopen;
      this.prevHatchopen2 = this.hatchopen2;
      if (this.delay > 0) {
         this.delay--;
      } else {
         if (this.delay == 0) {
            this.hatchopen = this.hatchopen + (90.0 - this.hatchopen) * 0.2;
            this.hatchopen2 = this.hatchopen2 + (-90.0 - this.hatchopen2) * 0.2;
         }

         if (this.entityType != null && this.amount > 0 && !this.worldObj.isRemote) {
            for (int i = 0; i < this.amount; i++) {
               Entity entity = EntityList.createEntityFromNBT(this.entityType, this.worldObj);
               if (entity != null) {
                  entity.setPosition(this.xCoord + 0.5, this.yCoord + 1, this.zCoord + 0.5);
                  this.worldObj.spawnEntityInWorld(entity);
               }
            }

            this.amount = 0;
            this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbmhashup:block.hatchOpen", 10.0F, 0.9F);
         } else {
            if (SpaceConfig.combatPodDespawn && this.worldObj.getTotalWorldTime() % 1000L == 0L) {
               this.worldObj.setBlockToAir(this.xCoord, this.yCoord, this.zCoord);
            }
         }
      }
   }

   public Packet getDescriptionPacket() {
      NBTTagCompound nbt = new NBTTagCompound();
      this.writeToNBT(nbt);
      return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 1, nbt);
   }

   public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
      this.readFromNBT(pkt.func_148857_g());
   }

   @SideOnly(Side.CLIENT)
   public AxisAlignedBB getRenderBoundingBox() {
      return AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord - 1, this.zCoord - 1, this.xCoord + 2, this.yCoord + 3, this.zCoord + 2);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.color = buf.readInt();
      this.hatchopen = buf.readDouble();
      this.hatchopen2 = buf.readDouble();
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeInt(this.color);
      buf.writeDouble(this.hatchopen);
      buf.writeDouble(this.hatchopen2);
   }

   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      if (this.entityType != null) {
         nbt.setTag("EntityType", this.entityType);
      }

      nbt.setInteger("amount", this.amount);
      nbt.setInteger("color", this.color);
      nbt.setInteger("delay", this.delay);
      nbt.setDouble("hatchopen", this.hatchopen);
      nbt.setDouble("hatchopen2", this.hatchopen2);
   }

   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.entityType = nbt.getCompoundTag("EntityType");
      this.amount = nbt.getInteger("amount");
      this.color = nbt.getInteger("color");
      this.delay = nbt.getInteger("delay");
      this.hatchopen = nbt.getDouble("hatchopen");
      this.hatchopen2 = nbt.getDouble("hatchopen2");
   }
}
