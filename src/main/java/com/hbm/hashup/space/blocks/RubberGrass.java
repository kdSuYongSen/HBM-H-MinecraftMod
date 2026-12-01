// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/RubberGrass.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.BlockFluidBase;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public class RubberGrass extends Block {
   @SideOnly(Side.CLIENT)
   private IIcon iconTop;
   @SideOnly(Side.CLIENT)
   private IIcon iconBottom;

   public RubberGrass(Material mat, boolean tick) {
      super(mat);
      this.setTickRandomly(tick);
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister iconRegister) {
      this.iconTop = iconRegister.registerIcon("hbmhashup:rubber_grass_top");
      this.iconBottom = iconRegister.registerIcon("hbmhashup:rubber_silt");
      this.blockIcon = iconRegister.registerIcon("hbmhashup:rubber_grass_side");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      return side == 1 ? this.iconTop : (side == 0 ? this.iconBottom : this.blockIcon);
   }

   public Item getItemDropped(int p_149650_1_, Random p_149650_2_, int p_149650_3_) {
      return Item.getItemFromBlock(this);
   }

   public int quantityDropped(Random p_149745_1_) {
      return 1;
   }

   public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
      if (this == SpacePlanetBlocks.rubber_grass) {
         Block b = world.getBlock(x, y + 1, z);
         if (b instanceof BlockLiquid || b instanceof BlockFluidBase || b.isNormalCube()) {
            world.setBlock(x, y, z, SpacePlanetBlocks.rubber_silt);
         }
      }
   }

   public boolean canSustainPlant(IBlockAccess world, int x, int y, int z, ForgeDirection direction, IPlantable plantable) {
      return false;
   }
}
