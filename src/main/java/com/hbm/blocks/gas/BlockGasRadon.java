package com.hbm.blocks.gas;

import com.hbm.extprop.HbmLivingProps;
import com.hbm.util.ArmorRegistry;
import com.hbm.util.ArmorUtil;
import com.hbm.util.ContaminationUtil;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockGasRadon extends BlockGasBase {
   public BlockGasRadon() {
      super(0.1F, 0.8F, 0.1F);
   }

   public void onEntityCollidedWithBlock(World world, int p_149670_2_, int p_149670_3_, int p_149670_4_, Entity entity) {
      if (entity instanceof EntityLivingBase) {
         EntityLivingBase entityLiving = (EntityLivingBase)entity;
         if (ArmorRegistry.hasAllProtection(entityLiving, 3, ArmorRegistry.HazardClass.PARTICLE_FINE)) {
            ArmorUtil.damageGasMaskFilter(entityLiving, 1);
         } else {
            ContaminationUtil.contaminate(
               (EntityLivingBase)entity, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.RAD_BYPASS, 0.05F
            );
            HbmLivingProps.incrementAsbestos((EntityLivingBase)entity, 1);
         }
      }
   }

   @Override
   public ForgeDirection getFirstDirection(World world, int x, int y, int z) {
      return world.rand.nextInt(5) == 0 ? ForgeDirection.UP : ForgeDirection.DOWN;
   }

   @Override
   public ForgeDirection getSecondDirection(World world, int x, int y, int z) {
      return this.randomHorizontal(world);
   }

   @Override
   public void updateTick(World world, int x, int y, int z, Random rand) {
      if (!world.isRemote && rand.nextInt(50) == 0) {
         world.setBlockToAir(x, y, z);
      } else {
         super.updateTick(world, x, y, z, rand);
      }
   }
}
