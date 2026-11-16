package com.hbm.tileentity.deco;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.HashSet;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class TileEntityDecoBlockAltF extends TileEntity {
   public void updateEntity() {
      int strength = 4;
      float f = strength;
      new HashSet();
      double wat = 8.0;
      strength = (int)(strength * 2.0F);
      int i = MathHelper.floor_double(this.xCoord - wat - 1.0);
      int j = MathHelper.floor_double(this.xCoord + wat + 1.0);
      int k = MathHelper.floor_double(this.yCoord - wat - 1.0);
      int i2 = MathHelper.floor_double(this.yCoord + wat + 1.0);
      int l = MathHelper.floor_double(this.zCoord - wat - 1.0);
      int j2 = MathHelper.floor_double(this.zCoord + wat + 1.0);
      List list = this.worldObj.getEntitiesWithinAABBExcludingEntity(null, AxisAlignedBB.getBoundingBox(i, k, l, j, i2, j2));
      Vec3.createVectorHelper(this.xCoord, this.yCoord, this.zCoord);

      for (int i1 = 0; i1 < list.size(); i1++) {
         Entity entity = (Entity)list.get(i1);
         double d4 = entity.getDistance(this.xCoord, this.yCoord, this.zCoord) / 4.0;
         if (d4 <= 1.0) {
            double d5 = entity.posX - this.xCoord;
            double d6 = entity.posY + entity.getEyeHeight() - this.yCoord;
            double d7 = entity.posZ - this.zCoord;
            double d9 = MathHelper.sqrt_double(d5 * d5 + d6 * d6 + d7 * d7);
            if (d9 < wat && entity instanceof EntityPlayer) {
               ((EntityPlayer)entity).addPotionEffect(new PotionEffect(Potion.heal.id, 5, 99));
               ((EntityPlayer)entity).addPotionEffect(new PotionEffect(Potion.field_76443_y.id, 5, 99));
            }
         }
      }

      strength = (int)f;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
