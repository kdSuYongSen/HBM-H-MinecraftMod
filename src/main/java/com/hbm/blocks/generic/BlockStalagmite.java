package com.hbm.blocks.generic;

import com.hbm.blocks.BlockEnumMulti;
import com.hbm.blocks.BlockEnums;
import com.hbm.blocks.ModBlocks;
import com.hbm.items.ModItems;
import java.util.ArrayList;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockStalagmite extends BlockEnumMulti {
   public BlockStalagmite() {
      super(Material.rock, BlockEnums.EnumStalagmiteType.class, true, true);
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

   public Item getItemDropped(int meta, Random rang, int fortune) {
      switch (meta) {
         case 0:
            return ModItems.sulfur;
         case 1:
            return ModItems.powder_asbestos;
         case 2:
            return ModItems.powder_ice;
         case 3:
            return Items.snowball;
         default:
            return null;
      }
   }

   public static int getMetaFromResource(int meta) {
      return meta;
   }

   public boolean canPlaceBlockAt(World world, int x, int y, int z) {
      if (this == ModBlocks.stalagmite) {
         return World.doesBlockHaveSolidTopSurface(world, x, y - 1, z);
      } else {
         return this == ModBlocks.stalactite ? world.isSideSolid(x, y + 1, z, ForgeDirection.DOWN) : true;
      }
   }

   public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
      if (!this.canPlaceBlockAt(world, x, y, z)) {
         world.func_147480_a(x, y, z, true);
      }
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      return null;
   }

   public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
      return ModBlocks.getDropsWithoutDamage(world, this, metadata, fortune);
   }
}
