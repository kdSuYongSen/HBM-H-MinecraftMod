package com.hbm.explosion;

import com.hbm.util.ContaminationUtil;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class ExplosionHurtUtil {
   public static void doRadiation(World world, double x, double y, double z, float outer, float inner, double radius) {
      for (EntityLivingBase entity : world.getEntitiesWithinAABB(
         EntityLivingBase.class, AxisAlignedBB.getBoundingBox(x - radius, y - radius, z - radius, x + radius, y + radius, z + radius)
      )) {
         Vec3 vec = Vec3.createVectorHelper(x - entity.posX, y - entity.posY, z - entity.posZ);
         double dist = vec.lengthVector();
         if (!(dist > radius)) {
            double interpolation = 1.0 - dist / radius;
            float rad = (float)(outer + (inner - outer) * interpolation);
            ContaminationUtil.contaminate(entity, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.CREATIVE, rad);
         }
      }
   }
}
