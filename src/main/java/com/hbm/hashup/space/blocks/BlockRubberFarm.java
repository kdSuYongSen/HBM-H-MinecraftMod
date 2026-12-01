// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/BlockRubberFarm.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFarmland;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public class BlockRubberFarm extends BlockFarmland {
   private IIcon iconDry;
   private IIcon iconWet;

   public BlockRubberFarm(Material material) {
   }

   public void registerBlockIcons(IIconRegister iconRegister) {
      this.iconDry = iconRegister.registerIcon("hbmhashup:rubber_farmland");
      this.iconWet = iconRegister.registerIcon("hbmhashup:rubber_farmland_moist");
   }

   public IIcon getIcon(int side, int meta) {
      if (side == 1) {
         return meta > 0 ? this.iconWet : this.iconDry;
      } else {
         return SpacePlanetBlocks.rubber_silt.getBlockTextureFromSide(side);
      }
   }

   public void updateTick(World world, int x, int y, int z, Random random) {
      if (!this.func_149821_m(world, x, y, z) && !world.canLightningStrikeAt(x, y + 1, z)) {
         world.setBlockMetadataWithNotify(x, y, z, 0, 2);
      } else {
         world.setBlockMetadataWithNotify(x, y, z, 1, 2);
      }
   }

   private boolean func_149821_m(World world, int x, int y, int z) {
      for (int i = x - 4; i <= x + 4; i++) {
         for (int j = y; j <= y + 1; j++) {
            for (int k = z - 4; k <= z + 4; k++) {
               if (world.getBlock(i, j, k) == SpacePlanetBlocks.ccl_block) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public boolean canSustainPlant(IBlockAccess world, int x, int y, int z, ForgeDirection direction, IPlantable plantable) {
      return true;
   }

   public Item getItem(World world, int x, int y, int z) {
      return Item.getItemFromBlock(this);
   }

   public void onFallenUpon(World world, int x, int y, int z, Entity entity, float fallDistance) {
      if (!world.isRemote && world.rand.nextFloat() < fallDistance - 0.5F) {
         if (!(entity instanceof EntityPlayer) && !world.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
            return;
         }

         world.setBlock(x, y, z, SpacePlanetBlocks.rubber_silt);
      }
   }

   public void onNeighborBlockChange(World world, int x, int y, int z, Block butt) {
      super.onNeighborBlockChange(world, x, y, z, butt);
      Material material = world.getBlock(x, y + 1, z).getMaterial();
      if (material.isSolid()) {
         world.setBlock(x, y, z, SpacePlanetBlocks.rubber_silt);
      }
   }

   public Item getItemDropped(int p_149650_1_, Random p_149650_2_, int p_149650_3_) {
      return SpacePlanetBlocks.rubber_silt.getItemDropped(0, p_149650_2_, p_149650_3_);
   }
}
