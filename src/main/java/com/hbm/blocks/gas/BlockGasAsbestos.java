package com.hbm.blocks.gas;

import com.hbm.extprop.HbmLivingProps;
import com.hbm.util.ArmorRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockGasAsbestos extends BlockGasBase {
   public BlockGasAsbestos() {
      super(0.6F, 0.6F, 0.5F);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
      super.randomDisplayTick(world, x, y, z, rand);
      if (world.rand.nextInt(5) == 0) {
         world.spawnParticle("townaura", x + rand.nextFloat(), y + rand.nextFloat(), z + rand.nextFloat(), 0.0, 0.0, 0.0);
      }
   }

   public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
      if (entity instanceof EntityLivingBase) {
         EntityLivingBase living = (EntityLivingBase)entity;
         if (!ArmorRegistry.hasProtection(living, 3, ArmorRegistry.HazardClass.PARTICLE_FINE)) {
            HbmLivingProps.incrementAsbestos(living, 1);
         }
      }
   }

   @Override
   public ForgeDirection getFirstDirection(World world, int x, int y, int z) {
      return world.rand.nextInt(5) == 0 ? ForgeDirection.DOWN : ForgeDirection.getOrientation(world.rand.nextInt(6));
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
