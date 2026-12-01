// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/BlockRubberLeaves.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks;

import com.hbm.items.ModItems;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.BlockLeaves;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import com.hbm.hashup.space.content.SpacePlanetBlocks;
import com.hbm.hashup.space.content.SpaceMiscItems;

public class BlockRubberLeaves extends BlockLeaves {
   public Item getItemDropped(int p_149650_1_, Random p_149650_2_, int p_149650_3_) {
      return this == SpacePlanetBlocks.pet_leaves ? SpaceMiscItems.leaf_pet : SpaceMiscItems.leaf_rubber;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   protected boolean canSilkHarvest() {
      return false;
   }

   public void dropBlockAsItemWithChance(World world, int x, int y, int z, int metadata, float chance, int fortune) {
      super.dropBlockAsItemWithChance(world, x, y, z, metadata, chance, fortune);
      if (!world.isRemote) {
         Random rand = world.rand;
         if (this == SpacePlanetBlocks.rubber_leaves && rand.nextFloat() < 0.3F) {
            this.dropBlockAsItem(world, x, y, z, new ItemStack(SpaceMiscItems.leaf_rubber));
            if (rand.nextFloat() < 0.5F) {
               this.dropBlockAsItem(world, x, y, z, new ItemStack(SpacePlanetBlocks.sapling_pvc, 1, 1));
            }
         }

         if (this == SpacePlanetBlocks.pet_leaves && rand.nextFloat() < 0.3F) {
            this.dropBlockAsItem(world, x, y, z, new ItemStack(SpaceMiscItems.leaf_pet));
            if (rand.nextFloat() < 0.5F) {
               this.dropBlockAsItem(world, x, y, z, new ItemStack(SpacePlanetBlocks.sapling_pvc, 1, 0));
            }
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public int getBlockColor() {
      return 16777215;
   }

   @SideOnly(Side.CLIENT)
   public int getRenderColor(int meta) {
      return 16777215;
   }

   @SideOnly(Side.CLIENT)
   public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
      return 16777215;
   }

   public IIcon getIcon(int side, int meta) {
      return this.blockIcon;
   }

   public String[] func_150125_e() {
      return null;
   }

   @SideOnly(Side.CLIENT)
   public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
      return side == 0 && this.minY > 0.0
         ? true
         : (
            side == 1 && this.maxY < 1.0
               ? true
               : (
                  side == 2 && this.minZ > 0.0
                     ? true
                     : (
                        side == 3 && this.maxZ < 1.0
                           ? true
                           : (side == 4 && this.minX > 0.0 ? true : (side == 5 && this.maxX < 1.0 ? true : !world.getBlock(x, y, z).isOpaqueCube()))
                     )
               )
         );
   }
}
