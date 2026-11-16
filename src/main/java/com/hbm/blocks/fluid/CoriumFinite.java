package com.hbm.blocks.fluid;

import com.hbm.blocks.ModBlocks;
import com.hbm.lib.ModDamageSource;
import com.hbm.util.ContaminationUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;

public class CoriumFinite extends GenericFiniteFluid {
   public CoriumFinite(Fluid fluid, Material material) {
      super(fluid, material, "corium_still", "corium_flowing");
      this.setQuantaPerBlock(5);
      this.tickRate = 30;
   }

   public boolean canDisplace(IBlockAccess world, int x, int y, int z) {
      Block b = world.getBlock(x, y, z);
      float res = (float)(Math.sqrt(b.getExplosionResistance(null)) * 3.0);
      if (res < 1.0F) {
         return true;
      } else {
         Random rand = new Random();
         return b.getMaterial().isLiquid() || rand.nextInt((int)res) == 0;
      }
   }

   public boolean displaceIfPossible(World world, int x, int y, int z) {
      return world.getBlock(x, y, z).getMaterial().isLiquid() ? false : this.canDisplace(world, x, y, z);
   }

   public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
      entity.setInWeb();
      entity.setFire(3);
      entity.attackEntityFrom(ModDamageSource.radiation, 2.0F);
      if (entity instanceof EntityLivingBase) {
         ContaminationUtil.contaminate((EntityLivingBase)entity, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.CREATIVE, 1.0F);
      }
   }

   public void updateTick(World world, int x, int y, int z, Random rand) {
      try {
         super.updateTick(world, x, y, z, rand);
      } catch (ClassCastException var7) {
         if (!world.isRemote) {
            world.setBlockToAir(x, y, z);
         }
      }

      if (!world.isRemote && rand.nextInt(10) == 0 && world.getBlock(x, y - 1, z) != this) {
         if (rand.nextInt(3) == 0) {
            world.setBlock(x, y, z, ModBlocks.block_corium);
         } else {
            world.setBlock(x, y, z, ModBlocks.block_corium_cobble);
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public int getRenderBlockPass() {
      return 0;
   }

   public boolean isReplaceable(IBlockAccess world, int x, int y, int z) {
      return false;
   }
}
