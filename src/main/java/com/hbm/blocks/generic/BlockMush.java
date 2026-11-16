package com.hbm.blocks.generic;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.GeneralConfig;
import com.hbm.world.feature.HugeMush;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockMush extends Block implements IGrowable, IPlantable {
   private static final Set<Block> canGrowOn = new HashSet<>();

   public BlockMush(Material p_i45394_1_) {
      super(p_i45394_1_);
      float f = 0.2F;
      this.setBlockBounds(0.5F - f, 0.0F, 0.5F - f, 0.5F + f, f * 2.0F, 0.5F + f);
      this.setTickRandomly(true);
   }

   protected boolean canPlaceBlockOn(Block block) {
      return block.func_149730_j();
   }

   public boolean canPlaceBlockAt(World world, int x, int y, int z) {
      return super.canPlaceBlockAt(world, x, y, z) && this.canBlockStay(world, x, y, z);
   }

   public boolean canBlockStay(World world, int x, int y, int z) {
      if (y >= 0 && y < 256) {
         Block block = world.getBlock(x, y - 1, z);
         return block.canSustainPlant(world, x, y - 1, z, ForgeDirection.UP, this) || this.canMushGrowHere(world, x, y, z);
      } else {
         return false;
      }
   }

   public boolean canMushGrowHere(World world, int x, int y, int z) {
      if (canGrowOn.isEmpty()) {
         canGrowOn.add(ModBlocks.waste_earth);
         canGrowOn.add(ModBlocks.waste_mycelium);
         canGrowOn.add(ModBlocks.waste_trinitite);
         canGrowOn.add(ModBlocks.waste_trinitite_red);
         canGrowOn.add(ModBlocks.block_waste);
         canGrowOn.add(ModBlocks.block_waste_painted);
         canGrowOn.add(ModBlocks.block_waste_vitrified);
      }

      Block block = world.getBlock(x, y - 1, z);
      return canGrowOn.contains(block);
   }

   public boolean growHuge(World world, int x, int y, int z, Random rand) {
      world.getBlockMetadata(x, y, z);
      world.setBlockToAir(x, y, z);
      new HugeMush().generate(world, rand, x, y, z);
      return true;
   }

   public boolean func_149851_a(World world, int x, int y, int z, boolean b) {
      return this.canBlockStay(world, x, y, z);
   }

   public boolean func_149852_a(World p_149852_1_, Random p_149852_2_, int p_149852_3_, int p_149852_4_, int p_149852_5_) {
      return p_149852_2_.nextFloat() < 0.4;
   }

   public void func_149853_b(World world, Random rand, int x, int y, int z) {
      this.growHuge(world, x, y, z, rand);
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

   public void onNeighborBlockChange(World world, int x, int y, int z, Block b) {
      super.onNeighborBlockChange(world, x, y, z, b);
      this.checkAndDropBlock(world, x, y, z);
   }

   protected void checkAndDropBlock(World world, int x, int y, int z) {
      if (!this.canBlockStay(world, x, y, z)) {
         this.dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
         world.setBlockToAir(x, y, z);
      }
   }

   public void updateTick(World world, int x, int y, int z, Random rand) {
      this.checkAndDropBlock(world, x, y, z);
      if (GeneralConfig.enableMycelium && world.getBlock(x, y - 1, z) == ModBlocks.waste_earth && rand.nextInt(5) == 0) {
         world.setBlock(x, y - 1, z, ModBlocks.waste_mycelium);
      }

      if (rand.nextInt(25) == 0) {
         byte range = 4;
         int maxShroom = 3;

         for (int ix = x - range; ix <= x + range; ix++) {
            for (int iy = y - range; iy <= y + range; iy++) {
               for (int iz = z - 1; iz <= z + 1; iz++) {
                  if (world.getBlock(ix, iz, iy) == this) {
                     if (--maxShroom <= 0) {
                        return;
                     }
                  }
               }
            }
         }

         int var12 = x + rand.nextInt(5) - 2;
         int iy = z + rand.nextInt(2) - rand.nextInt(2);
         int izx = y + rand.nextInt(5) - 2;

         for (int l1 = 0; l1 < 4; l1++) {
            if (world.isAirBlock(var12, iy, izx) && this.canMushGrowHere(world, var12, iy, izx)) {
               x = var12;
               z = iy;
               y = izx;
            }

            var12 = x + rand.nextInt(5) - 2;
            iy = z + rand.nextInt(2) - rand.nextInt(2);
            izx = y + rand.nextInt(5) - 2;
         }

         if (world.isAirBlock(var12, iy, izx) && this.canMushGrowHere(world, var12, iy, izx)) {
            world.setBlock(var12, iy, izx, this, 0, 2);
         }
      }
   }

   public EnumPlantType getPlantType(IBlockAccess world, int x, int y, int z) {
      return EnumPlantType.Cave;
   }

   public Block getPlant(IBlockAccess world, int x, int y, int z) {
      return this;
   }

   public int getPlantMetadata(IBlockAccess world, int x, int y, int z) {
      return world.getBlockMetadata(x, y, z);
   }
}
