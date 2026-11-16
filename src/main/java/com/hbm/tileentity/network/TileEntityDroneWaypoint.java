package com.hbm.tileentity.network;

import com.hbm.entity.item.EntityDeliveryDrone;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.util.ParticleUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityDroneWaypoint extends TileEntityLoadedBase implements IDroneLinkable {
   public int height = 5;
   public int nextX = -1;
   public int nextY = -1;
   public int nextZ = -1;

   public void updateEntity() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata());
      if (!this.worldObj.isRemote) {
         if (this.nextY != -1) {
            for (EntityDeliveryDrone drone : this.worldObj
               .getEntitiesWithinAABB(
                  EntityDeliveryDrone.class,
                  AxisAlignedBB.getBoundingBox(this.xCoord, this.yCoord, this.zCoord, this.xCoord + 1, this.yCoord + 1, this.zCoord + 1)
                     .offset(dir.offsetX * this.height, dir.offsetY * this.height, dir.offsetZ * this.height)
               )) {
               if (Vec3.createVectorHelper(drone.motionX, drone.motionY, drone.motionZ).lengthVector() < 0.05) {
                  drone.setTarget(this.nextX + 0.5, this.nextY, this.nextZ + 0.5);
               }
            }
         }

         this.networkPackNT(15);
      } else {
         BlockPos pos = this.getCoord(dir);
         if (this.nextY != -1 && this.worldObj.getTotalWorldTime() % 2L == 0L) {
            double x = this.xCoord + this.height * dir.offsetX + 0.5;
            double y = this.yCoord + this.height * dir.offsetY + 0.5;
            double z = this.zCoord + this.height * dir.offsetZ + 0.5;
            this.worldObj.spawnParticle("reddust", x, y, z, 0.0, 0.0, 0.0);
            ParticleUtil.spawnDroneLine(
               this.worldObj,
               pos.getX() + 0.5,
               pos.getY() + 0.5,
               pos.getZ() + 0.5,
               this.nextX - pos.getX(),
               this.nextY - pos.getY(),
               this.nextZ - pos.getZ(),
               255
            );
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeInt(this.height);
      buf.writeInt(this.nextX);
      buf.writeInt(this.nextY);
      buf.writeInt(this.nextZ);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.height = buf.readInt();
      this.nextX = buf.readInt();
      this.nextY = buf.readInt();
      this.nextZ = buf.readInt();
   }

   @Override
   public BlockPos getPoint() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata());
      return new BlockPos(this.xCoord, this.yCoord, this.zCoord).offset(dir, this.height);
   }

   @Override
   public void setNextTarget(int x, int y, int z) {
      this.nextX = x;
      this.nextY = y;
      this.nextZ = z;
      this.markDirty();
   }

   public void addHeight(int h) {
      this.height += h;
      this.height = MathHelper.clamp_int(this.height, 1, 15);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.height = nbt.getInteger("height");
      int[] pos = nbt.getIntArray("pos");
      this.nextX = pos[0];
      this.nextY = pos[1];
      this.nextZ = pos[2];
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("height", this.height);
      nbt.setIntArray("pos", new int[]{this.nextX, this.nextY, this.nextZ});
   }

   public BlockPos getCoord(ForgeDirection dir) {
      return new BlockPos(
         this.xCoord + this.height * dir.offsetX + 0.5, this.yCoord + this.height * dir.offsetY + 0.5, this.zCoord + this.height * dir.offsetZ + 0.5
      );
   }
}
