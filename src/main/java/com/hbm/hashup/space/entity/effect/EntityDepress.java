// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/entity/effect/EntityDepress.java（1:1，仅重写包名）
package com.hbm.hashup.space.entity.effect;

import com.hbm.extprop.HbmLivingProps;
import com.hbm.main.MainRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.util.SpaceLivingProps;

public class EntityDepress extends Entity {
   public int timeToLive;
   public static double range = 8.0;

   public EntityDepress(World world) {
      this(world, ForgeDirection.DOWN, 100);
   }

   public EntityDepress(World world, ForgeDirection dir, int timeToLive) {
      super(world);
      this.ignoreFrustumCheck = true;
      this.isImmuneToFire = true;
      this.noClip = true;
      this.timeToLive = timeToLive;
      this.setDir(dir);
   }

   protected void setDir(ForgeDirection dir) {
      this.dataWatcher.updateObject(10, (byte)dir.ordinal());
   }

   protected ForgeDirection getDir() {
      return ForgeDirection.getOrientation(this.dataWatcher.getWatchableObjectByte(10));
   }

   protected void entityInit() {
      this.dataWatcher.addObject(10, new Byte((byte)0));
   }

   public void onUpdate() {
      super.onUpdate();
      ForgeDirection dir = this.getDir();
      NBTTagCompound data = new NBTTagCompound();
      data.setDouble("posX", this.posX + this.worldObj.rand.nextGaussian() * 0.25);
      data.setDouble("posY", this.posY + this.worldObj.rand.nextGaussian() * 0.25);
      data.setDouble("posZ", this.posZ + this.worldObj.rand.nextGaussian() * 0.25);
      data.setString("type", "depress");
      data.setFloat("scale", 0.5F);
      data.setDouble("moX", dir.offsetX * 0.5 + this.worldObj.rand.nextGaussian() * 0.25);
      data.setDouble("moY", dir.offsetY * 0.5 + this.worldObj.rand.nextGaussian() * 0.25);
      data.setDouble("moZ", dir.offsetZ * 0.5 + this.worldObj.rand.nextGaussian() * 0.25);
      data.setInteger("maxAge", 100 + this.worldObj.rand.nextInt(20));
      data.setInteger("color", 16777215);
      MainRegistry.proxy.effectNT(data);

      for (Entity entity : this.worldObj
         .getEntitiesWithinAABBExcludingEntity(
            this,
            AxisAlignedBB.getBoundingBox(this.posX - range, this.posY - range, this.posZ - range, this.posX + range, this.posY + range, this.posZ + range)
         )) {
         Vec3 vec = Vec3.createVectorHelper(this.posX - entity.posX, this.posY - entity.posY, this.posZ - entity.posZ);
         if (!(entity instanceof EntityPlayer) || !SpaceLivingProps.hasGravity((EntityLivingBase) entity)) {
            double dist = vec.lengthVector();
            if (!(dist > range)) {
               boolean succ = true;
               switch (dir) {
                  case UP:
                     succ = entity.posY < this.posY;
                     break;
                  case DOWN:
                     succ = entity.posY > this.posY;
                     break;
                  case EAST:
                     succ = entity.posX < this.posX;
                     break;
                  case WEST:
                     succ = entity.posX > this.posX;
                     break;
                  case SOUTH:
                     succ = entity.posZ < this.posZ;
                     break;
                  case NORTH:
                     succ = entity.posZ > this.posZ;
               }

               vec = vec.normalize();
               double speed = succ ? 0.1 : -0.1;
               entity.motionX = entity.motionX + vec.xCoord * speed;
               entity.motionY = entity.motionY + vec.yCoord * speed;
               entity.motionZ = entity.motionZ + vec.zCoord * speed;
            }
         }
      }

      this.timeToLive--;
      if (this.timeToLive <= 0) {
         this.setDead();
      }
   }

   protected void readEntityFromNBT(NBTTagCompound nbt) {
      this.timeToLive = nbt.getInteger("ttl");
   }

   protected void writeEntityToNBT(NBTTagCompound nbt) {
      nbt.setInteger("ttl", this.timeToLive);
   }
}
