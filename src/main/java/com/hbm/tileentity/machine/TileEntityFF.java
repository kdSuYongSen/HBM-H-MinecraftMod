package com.hbm.tileentity.machine;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;

public class TileEntityFF extends TileEntity {
   List<Entity> outside = new ArrayList<>();
   List<Entity> inside = new ArrayList<>();

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   public void updateEntity() {
      this.prototype(10.0F);
   }

   public void prototype(float rad) {
      List<Entity> oLegacy = new ArrayList<>(this.outside);
      List<Entity> iLegacy = new ArrayList<>(this.inside);
      this.outside.clear();
      this.inside.clear();

      for (Object o : this.worldObj
         .getEntitiesWithinAABBExcludingEntity(
            null,
            AxisAlignedBB.getBoundingBox(
               this.xCoord + 0.5 - (rad + 25.0F),
               this.yCoord + 0.5 - (rad + 25.0F),
               this.zCoord + 0.5 - (rad + 25.0F),
               this.xCoord + 0.5 + (rad + 25.0F),
               this.yCoord + 0.5 + (rad + 25.0F),
               this.zCoord + 0.5 + (rad + 25.0F)
            )
         )) {
         if (o instanceof Entity && !(o instanceof EntityPlayer)) {
            Entity entity = (Entity)o;
            double dist = Math.sqrt(
               Math.pow(this.xCoord + 0.5 - entity.posX, 2.0) + Math.pow(this.yCoord + 0.5 - entity.posY, 2.0) + Math.pow(this.zCoord + 0.5 - entity.posZ, 2.0)
            );
            boolean out = dist > rad;
            if (!oLegacy.contains(entity) && !iLegacy.contains(entity)) {
               if (out) {
                  this.outside.add(entity);
               } else {
                  this.inside.add(entity);
               }
            } else if (oLegacy.contains(entity) && !out) {
               Vec3 vec = Vec3.createVectorHelper(this.xCoord + 0.5 - entity.posX, this.yCoord + 0.5 - entity.posY, this.zCoord + 0.5 - entity.posZ);
               vec = vec.normalize();
               double mx = -vec.xCoord * (rad + 1.0F);
               double my = -vec.yCoord * (rad + 1.0F);
               double mz = -vec.zCoord * (rad + 1.0F);
               entity.setLocationAndAngles(this.xCoord + 0.5 + mx, this.yCoord + 0.5 + my, this.zCoord + 0.5 + mz, 0.0F, 0.0F);
               double mo = Math.sqrt(Math.pow(entity.motionX, 2.0) + Math.pow(entity.motionY, 2.0) + Math.pow(entity.motionZ, 2.0));
               entity.motionX = vec.xCoord * -mo;
               entity.motionY = vec.yCoord * -mo;
               entity.motionZ = vec.zCoord * -mo;
               entity.posX = entity.posX - entity.motionX;
               entity.posY = entity.posY - entity.motionY;
               entity.posZ = entity.posZ - entity.motionZ;
               this.worldObj.playSoundAtEntity(entity, "hbm:weapon.sparkShoot", 2.5F, 1.0F);
               this.outside.add(entity);
            } else if (iLegacy.contains(entity) && out) {
               Vec3 vec = Vec3.createVectorHelper(this.xCoord + 0.5 - entity.posX, this.yCoord + 0.5 - entity.posY, this.zCoord + 0.5 - entity.posZ);
               vec = vec.normalize();
               double mx = -vec.xCoord * (rad - 1.0F);
               double my = -vec.yCoord * (rad - 1.0F);
               double mz = -vec.zCoord * (rad - 1.0F);
               entity.setLocationAndAngles(this.xCoord + 0.5 + mx, this.yCoord + 0.5 + my, this.zCoord + 0.5 + mz, 0.0F, 0.0F);
               double mo = Math.sqrt(Math.pow(entity.motionX, 2.0) + Math.pow(entity.motionY, 2.0) + Math.pow(entity.motionZ, 2.0));
               entity.motionX = vec.xCoord * mo;
               entity.motionY = vec.yCoord * mo;
               entity.motionZ = vec.zCoord * mo;
               entity.posX = entity.posX - entity.motionX;
               entity.posY = entity.posY - entity.motionY;
               entity.posZ = entity.posZ - entity.motionZ;
               this.worldObj.playSoundAtEntity(entity, "hbm:weapon.sparkShoot", 2.5F, 1.0F);
               this.inside.add(entity);
            } else if (out) {
               this.outside.add(entity);
            } else {
               this.inside.add(entity);
            }
         }
      }
   }
}
