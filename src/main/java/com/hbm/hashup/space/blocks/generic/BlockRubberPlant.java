// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/generic/BlockRubberPlant.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.generic;

import com.hbm.blocks.BlockEnumMulti;
import com.hbm.blocks.ModBlocks;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public class BlockRubberPlant extends BlockEnumMulti {
   public BlockRubberPlant() {
      super(Material.vine, BlockRubberPlant.EnumRubberPlantType.class, false, true);
   }

   public boolean canPlaceBlockAt(World world, int x, int y, int z) {
      return super.canPlaceBlockAt(world, x, y, z) && this.canBlockStay(world, x, y, z);
   }

   protected boolean canPlaceBlockOn(Block block) {
      return block == SpacePlanetBlocks.rubber_grass || block == SpacePlanetBlocks.rubber_silt || block == SpacePlanetBlocks.rubber_farmland;
   }

   public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
      super.onNeighborBlockChange(world, x, y, z, block);
      this.checkAndDropBlock(world, x, y, z);
   }

   protected void checkAndDropBlock(World world, int x, int y, int z) {
      if (!this.canBlockStay(world, x, y, z)) {
         this.dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
         world.setBlock(x, y, z, getBlockById(0), 0, 2);
      }
   }

   public boolean canBlockStay(World world, int x, int y, int z) {
      return this.canPlaceBlockOn(world.getBlock(x, y - 1, z));
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      return null;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public int getRenderType() {
      return 1;
   }

   @Override
   public int damageDropped(int meta) {
      return meta;
   }

   public Item getItemDropped(int meta, Random rand, int fortune) {
      return null;
   }

   public static enum EnumRubberPlantType {
      GRASS,
      FERN,
      SHRUB;
   }
}
