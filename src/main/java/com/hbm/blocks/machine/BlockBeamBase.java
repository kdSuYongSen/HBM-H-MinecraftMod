package com.hbm.blocks.machine;

import java.util.Random;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public abstract class BlockBeamBase extends BlockContainer {
   public BlockBeamBase() {
      super(Material.air);
      this.setLightLevel(1.0F);
      this.setLightOpacity(0);
      this.setHardness(-1.0F);
      this.setResistance(1000000.0F);
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public int getRenderType() {
      return -1;
   }

   public Item getItemDropped(int i, Random rand, int j) {
      return null;
   }

   public int quantityDropped(Random rand) {
      return 0;
   }

   public boolean isAir(IBlockAccess world, int x, int y, int z) {
      return true;
   }

   public boolean canBeReplacedByLeaves(IBlockAccess world, int x, int y, int z) {
      return true;
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World par1World, int x, int y, int z) {
      return null;
   }

   public boolean isLeaves(IBlockAccess world, int x, int y, int z) {
      return true;
   }
}
