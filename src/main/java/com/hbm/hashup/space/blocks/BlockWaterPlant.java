// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/BlockWaterPlant.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks;

import com.hbm.items.ModItems;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import com.hbm.hashup.space.content.SpaceMiscItems;

public class BlockWaterPlant extends Block {
   public BlockWaterPlant() {
      super(Material.water);
   }

   public int getRenderType() {
      return 6;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      return null;
   }

   public Item getItemDropped(int parMetadata, Random parRand, int parFortune) {
      return SpaceMiscItems.saltleaf;
   }

   public int quantityDropped(int meta, int fortune, Random random) {
      return random.nextInt(4);
   }

   public boolean canPlaceBlockAt(World world, int x, int y, int z) {
      return super.canPlaceBlockAt(world, x, y, z) && this.canBlockStay(world, x, y, z) && world.getBlock(x, y + 1, z).getMaterial().isLiquid();
   }
}
