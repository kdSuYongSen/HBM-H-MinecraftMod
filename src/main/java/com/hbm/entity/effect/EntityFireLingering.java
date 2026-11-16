package com.hbm.entity.effect;

import com.hbm.extprop.HbmLivingProps;
import com.hbm.particle.helper.FlameCreator;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;

public class EntityFireLingering extends Entity {
   public static int TYPE_DIESEL = 0;
   public static int TYPE_BALEFIRE = 1;
   public static int TYPE_PHOSPHORUS = 2;
   public static int TYPE_OXY = 3;
   public static int TYPE_BLACK = 4;
   public int maxAge = 150;

   public EntityFireLingering(World world) {
      super(world);
   }

   public EntityFireLingering setArea(float width, float height) {
      this.dataWatcher.updateObject(11, width);
      this.dataWatcher.updateObject(12, height);
      return this;
   }

   public EntityFireLingering setDuration(int duration) {
      this.maxAge = duration;
      return this;
   }

   protected void entityInit() {
      this.dataWatcher.addObject(10, new Integer(0));
      this.dataWatcher.addObject(11, new Float(0.0F));
      this.dataWatcher.addObject(12, new Float(0.0F));
   }

   public EntityFireLingering setType(int type) {
      this.dataWatcher.updateObject(10, type);
      return this;
   }

   public int getType() {
      return this.dataWatcher.getWatchableObjectInt(10);
   }

   public void onEntityUpdate() {
      float height = this.dataWatcher.getWatchableObjectFloat(12);
      this.yOffset = 0.0F;
      this.setSize(this.dataWatcher.getWatchableObjectFloat(11), height);
      this.setPosition(this.posX, this.posY, this.posZ);
      if (!this.worldObj.isRemote) {
         if (this.ticksExisted >= this.maxAge) {
            this.setDead();
         }

         for (Entity e : this.worldObj
            .getEntitiesWithinAABBExcludingEntity(
               this,
               AxisAlignedBB.getBoundingBox(
                  this.posX - this.width / 2.0F,
                  this.posY,
                  this.posZ - this.width / 2.0F,
                  this.posX + this.width / 2.0F,
                  this.posY + height,
                  this.posZ + this.width / 2.0F
               )
            )) {
            if (e instanceof EntityLivingBase) {
               EntityLivingBase livng = (EntityLivingBase)e;
               HbmLivingProps props = HbmLivingProps.getData(livng);
               if (this.getType() == TYPE_DIESEL && props.fire < 60) {
                  props.fire = 60;
               }

               if (this.getType() == TYPE_PHOSPHORUS && props.fire < 300) {
                  props.fire = 300;
               }

               if (this.getType() == TYPE_BALEFIRE && props.balefire < 100) {
                  props.balefire = 100;
               }

               if (this.getType() == TYPE_BLACK) {
                  if (props.blackFire < 200) {
                     props.blackFire = 200;
                  } else {
                     props.blackFire += 5;
                  }
               }
            } else {
               e.setFire(4);
            }
         }
      } else {
         for (int i = 0; i < (this.width >= 5.0F ? 2 : 1); i++) {
            double x = this.posX - this.width / 2.0F + this.rand.nextDouble() * this.width;
            double z = this.posZ - this.width / 2.0F + this.rand.nextDouble() * this.width;
            Vec3 up = Vec3.createVectorHelper(x, this.posY + height, z);
            Vec3 down = Vec3.createVectorHelper(x, this.posY - height, z);
            MovingObjectPosition mop = this.worldObj.func_147447_a(up, down, false, true, true);
            if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK) {
               down = mop.hitVec;
            }

            if (this.getType() == TYPE_DIESEL) {
               FlameCreator.composeEffectClient(this.worldObj, x, down.yCoord, z, FlameCreator.META_FIRE);
            }

            if (this.getType() == TYPE_PHOSPHORUS) {
               FlameCreator.composeEffectClient(this.worldObj, x, down.yCoord, z, FlameCreator.META_FIRE);
            }

            if (this.getType() == TYPE_BALEFIRE) {
               FlameCreator.composeEffectClient(this.worldObj, x, down.yCoord, z, FlameCreator.META_BALEFIRE);
            }

            if (this.getType() == TYPE_BLACK) {
               FlameCreator.composeEffectClient(this.worldObj, x, down.yCoord, z, FlameCreator.META_BLACK);
            }
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public boolean canRenderOnFire() {
      return false;
   }

   protected void writeEntityToNBT(NBTTagCompound nbt) {
   }

   public boolean writeToNBTOptional(NBTTagCompound nbt) {
      return false;
   }

   public void writeToNBT(NBTTagCompound nbt) {
   }

   public void readEntityFromNBT(NBTTagCompound nbt) {
      this.setDead();
   }
}
