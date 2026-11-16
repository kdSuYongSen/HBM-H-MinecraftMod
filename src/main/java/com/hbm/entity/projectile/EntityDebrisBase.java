package com.hbm.entity.projectile;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ReportedException;
import net.minecraft.world.World;

public abstract class EntityDebrisBase extends Entity {
   public float rot;
   public float lastRot;
   protected boolean hasSizeSet = false;

   public EntityDebrisBase(World world) {
      super(world);
   }

   protected void entityInit() {
      this.dataWatcher.addObject(20, 0);
      this.rot = this.lastRot = this.rand.nextFloat() * 360.0F;
   }

   public boolean canBeCollidedWith() {
      return true;
   }

   public abstract boolean interactFirst(EntityPlayer var1);

   protected abstract int getLifetime();

   protected void readEntityFromNBT(NBTTagCompound nbt) {
      this.dataWatcher.updateObject(20, nbt.getInteger("debtype"));
   }

   protected void writeEntityToNBT(NBTTagCompound nbt) {
      nbt.setInteger("debtype", this.dataWatcher.getWatchableObjectInt(20));
   }

   public void moveEntity(double moX, double moY, double moZ) {
      this.worldObj.theProfiler.startSection("move");
      this.ySize *= 0.4F;
      if (this.isInWeb) {
         this.isInWeb = false;
      }

      double initMoX = moX;
      double initMoY = moY;
      double initMoZ = moZ;
      AxisAlignedBB axisalignedbb = this.boundingBox.copy();
      List list = this.worldObj.getCollidingBoundingBoxes(this, this.boundingBox.addCoord(moX, moY, moZ));

      for (int i = 0; i < list.size(); i++) {
         moY = ((AxisAlignedBB)list.get(i)).calculateYOffset(this.boundingBox, moY);
      }

      this.boundingBox.offset(0.0, moY, 0.0);
      if (!this.field_70135_K && initMoY != moY) {
         moZ = 0.0;
         moY = 0.0;
         moX = 0.0;
      }

      boolean isGoingDown = this.onGround || initMoY != moY && initMoY < 0.0;

      for (int j = 0; j < list.size(); j++) {
         moX = ((AxisAlignedBB)list.get(j)).calculateXOffset(this.boundingBox, moX);
      }

      this.boundingBox.offset(moX, 0.0, 0.0);
      if (!this.field_70135_K && initMoX != moX) {
         moZ = 0.0;
         moY = 0.0;
         moX = 0.0;
      }

      for (int var31 = 0; var31 < list.size(); var31++) {
         moZ = ((AxisAlignedBB)list.get(var31)).calculateZOffset(this.boundingBox, moZ);
      }

      this.boundingBox.offset(0.0, 0.0, moZ);
      if (!this.field_70135_K && initMoZ != moZ) {
         moZ = 0.0;
         moY = 0.0;
         moX = 0.0;
      }

      if (this.stepHeight > 0.0F && isGoingDown && this.ySize < 0.05F && (initMoX != moX || initMoZ != moZ)) {
         double d12 = moX;
         double d10 = moY;
         double d11 = moZ;
         moX = initMoX;
         moY = this.stepHeight;
         moZ = initMoZ;
         AxisAlignedBB axisalignedbb1 = this.boundingBox.copy();
         this.boundingBox.setBB(axisalignedbb);
         list = this.worldObj.getCollidingBoundingBoxes(this, this.boundingBox.addCoord(initMoX, moY, initMoZ));

         for (int k = 0; k < list.size(); k++) {
            moY = ((AxisAlignedBB)list.get(k)).calculateYOffset(this.boundingBox, moY);
         }

         this.boundingBox.offset(0.0, moY, 0.0);
         if (!this.field_70135_K && initMoY != moY) {
            moZ = 0.0;
            moY = 0.0;
            moX = 0.0;
         }

         for (int var32 = 0; var32 < list.size(); var32++) {
            moX = ((AxisAlignedBB)list.get(var32)).calculateXOffset(this.boundingBox, moX);
         }

         this.boundingBox.offset(moX, 0.0, 0.0);
         if (!this.field_70135_K && initMoX != moX) {
            moZ = 0.0;
            moY = 0.0;
            moX = 0.0;
         }

         for (int var33 = 0; var33 < list.size(); var33++) {
            moZ = ((AxisAlignedBB)list.get(var33)).calculateZOffset(this.boundingBox, moZ);
         }

         this.boundingBox.offset(0.0, 0.0, moZ);
         if (!this.field_70135_K && initMoZ != moZ) {
            moZ = 0.0;
            moY = 0.0;
            moX = 0.0;
         }

         if (!this.field_70135_K && initMoY != moY) {
            moZ = 0.0;
            moY = 0.0;
            moX = 0.0;
         } else {
            moY = -this.stepHeight;

            for (int var34 = 0; var34 < list.size(); var34++) {
               moY = ((AxisAlignedBB)list.get(var34)).calculateYOffset(this.boundingBox, moY);
            }

            this.boundingBox.offset(0.0, moY, 0.0);
         }

         if (d12 * d12 + d11 * d11 >= moX * moX + moZ * moZ) {
            moX = d12;
            moY = d10;
            moZ = d11;
            this.boundingBox.setBB(axisalignedbb1);
         }
      }

      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("rest");
      this.posX = (this.boundingBox.minX + this.boundingBox.maxX) / 2.0;
      this.posY = this.boundingBox.minY + this.yOffset - this.ySize;
      this.posZ = (this.boundingBox.minZ + this.boundingBox.maxZ) / 2.0;
      this.isCollidedHorizontally = initMoX != moX || initMoZ != moZ;
      this.isCollidedVertically = initMoY != moY;
      this.onGround = initMoY != moY && initMoY < 0.0;
      this.isCollided = this.isCollidedHorizontally || this.isCollidedVertically;
      this.updateFallState(moY, this.onGround);
      if (initMoX != moX) {
         this.motionX *= -0.75;
      }

      if (initMoY != moY) {
         this.motionY = 0.0;
      }

      if (initMoZ != moZ) {
         this.motionZ *= -0.75;
      }

      try {
         this.func_145775_I();
      } catch (Throwable var27) {
         CrashReport crashreport = CrashReport.makeCrashReport(var27, "Checking entity block collision");
         CrashReportCategory crashreportcategory = crashreport.makeCategory("Entity being checked for collision");
         this.addEntityCrashInfo(crashreportcategory);
         throw new ReportedException(crashreport);
      }

      this.worldObj.theProfiler.endSection();
   }

   @SideOnly(Side.CLIENT)
   public boolean isInRangeToRenderDist(double dist) {
      int range = 128;
      return dist < range * range;
   }
}
