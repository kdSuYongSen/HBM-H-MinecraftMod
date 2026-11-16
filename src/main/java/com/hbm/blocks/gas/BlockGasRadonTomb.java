package com.hbm.blocks.gas;

import com.hbm.blocks.ModBlocks;
import com.hbm.extprop.HbmLivingProps;
import com.hbm.potion.HbmPotion;
import com.hbm.util.ContaminationUtil;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockGasRadonTomb extends BlockGasBase {
   public BlockGasRadonTomb() {
      super(0.1F, 0.3F, 0.1F);
   }

   public void onEntityCollidedWithBlock(World world, int p_149670_2_, int p_149670_3_, int p_149670_4_, Entity entity) {
      if (entity instanceof EntityLivingBase) {
         EntityLivingBase living = (EntityLivingBase)entity;
         living.removePotionEffect(HbmPotion.radaway.id);
         living.removePotionEffect(HbmPotion.radx.id);
         ContaminationUtil.contaminate(living, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.RAD_BYPASS, 0.5F);
         HbmLivingProps.incrementAsbestos(living, 10);
      }
   }

   @Override
   public ForgeDirection getFirstDirection(World world, int x, int y, int z) {
      return world.rand.nextInt(3) == 0 ? ForgeDirection.UP : ForgeDirection.DOWN;
   }

   @Override
   public ForgeDirection getSecondDirection(World world, int x, int y, int z) {
      return this.randomHorizontal(world);
   }

   @Override
   public void updateTick(World world, int x, int y, int z, Random rand) {
      if (!world.isRemote) {
         if (rand.nextInt(10) == 0) {
            Block b = world.getBlock(x, y - 1, z);
            if (b == Blocks.grass) {
               if (rand.nextInt(5) == 0) {
                  world.setBlock(x, y - 1, z, Blocks.dirt, 1, 3);
               } else {
                  world.setBlock(x, y - 1, z, ModBlocks.waste_earth);
               }
            }

            if ((
                  b.getMaterial() == Material.grass
                     || b.getMaterial() == Material.leaves
                     || b.getMaterial() == Material.plants
                     || b.getMaterial() == Material.vine
               )
               && !b.isNormalCube()) {
               world.setBlock(x, y - 1, z, Blocks.air);
            }
         }

         if (rand.nextInt(600) == 0) {
            world.setBlockToAir(x, y, z);
            return;
         }
      }

      super.updateTick(world, x, y, z, rand);
   }
}
