package com.hbm.tileentity.bomb;

import com.hbm.lib.ModDamageSource;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

public class TileEntitySellafield extends TileEntity {
   public double radius = 7.5;

   public void updateEntity() {
      for (Object o : this.worldObj
         .getEntitiesWithinAABBExcludingEntity(
            null,
            AxisAlignedBB.getBoundingBox(
               this.xCoord + 0.5 - this.radius,
               this.yCoord + 0.5 - this.radius,
               this.zCoord + 0.5 - this.radius,
               this.xCoord + 0.5 + this.radius,
               this.yCoord + 0.5 + this.radius,
               this.zCoord + 0.5 + this.radius
            )
         )) {
         if (o instanceof EntityLivingBase) {
            EntityLivingBase entity = (EntityLivingBase)o;
            if (Math.sqrt(
                  Math.pow(this.xCoord + 0.5 - entity.posX, 2.0)
                     + Math.pow(this.yCoord + 0.5 - entity.posY, 2.0)
                     + Math.pow(this.zCoord + 0.5 - entity.posZ, 2.0)
               )
               <= this.radius) {
               entity.attackEntityFrom(ModDamageSource.radiation, entity.getHealth() * 0.5F);
            }
         }
      }
   }

   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.radius = nbt.getDouble("radius");
   }

   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setDouble("radius", this.radius);
   }
}
