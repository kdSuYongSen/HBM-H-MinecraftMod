package com.hbm.blocks.generic;

import com.hbm.blocks.BlockEnumMulti;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.blocks.ModBlocks;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.ColorizerGrass;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.common.IPlantable;

public class BlockNTMFlower extends BlockEnumMulti implements IPlantable, IGrowable, ITooltipProvider {
   public BlockNTMFlower() {
      super(Material.plants, BlockNTMFlower.EnumFlowerType.class, true, true);
      this.setTickRandomly(true);
   }

   public EnumPlantType getPlantType(IBlockAccess world, int x, int y, int z) {
      return EnumPlantType.Plains;
   }

   public Block getPlant(IBlockAccess world, int x, int y, int z) {
      return this;
   }

   public int getPlantMetadata(IBlockAccess world, int x, int y, int z) {
      return world.getBlockMetadata(x, y, z);
   }

   public boolean canPlaceBlockAt(World world, int x, int y, int z) {
      return super.canPlaceBlockAt(world, x, y, z) && this.canBlockStay(world, x, y, z);
   }

   protected boolean canPlaceBlockOn(Block block) {
      return block == Blocks.grass || block == Blocks.dirt || block == Blocks.farmland || block == ModBlocks.dirt_dead || block == ModBlocks.dirt_oily;
   }

   public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
      super.onNeighborBlockChange(world, x, y, z, block);
      this.checkAndDropBlock(world, x, y, z);
   }

   protected void checkAndDropBlock(World world, int x, int y, int z) {
      if (!this.canBlockStay(world, x, y, z)) {
         this.dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
         world.setBlock(x, y, z, Blocks.air, 0, 2);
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
      return meta == BlockNTMFlower.EnumFlowerType.CD1.ordinal() ? BlockNTMFlower.EnumFlowerType.CD0.ordinal() : meta;
   }

   public void updateTick(World world, int x, int y, int z, Random rand) {
      if (!world.isRemote) {
         int meta = world.getBlockMetadata(x, y, z);
         BlockNTMFlower.EnumFlowerType type = BlockNTMFlower.EnumFlowerType.values()[this.rectify(meta)];
         if (type == BlockNTMFlower.EnumFlowerType.WEED || type == BlockNTMFlower.EnumFlowerType.CD0 || type == BlockNTMFlower.EnumFlowerType.CD1) {
            if (this.func_149851_a(world, x, y, z, false) && this.func_149852_a(world, rand, x, y, z) && rand.nextInt(3) == 0) {
               this.func_149853_b(world, rand, x, y, z);
            }
         }
      }
   }

   public boolean func_149851_a(World world, int x, int y, int z, boolean b) {
      int meta = world.getBlockMetadata(x, y, z);
      if ((meta == BlockNTMFlower.EnumFlowerType.CD0.ordinal() || meta == BlockNTMFlower.EnumFlowerType.CD1.ordinal())
         && world.getBlock(x + 1, y - 1, z).getMaterial() != Material.water
         && world.getBlock(x - 1, y - 1, z).getMaterial() != Material.water
         && world.getBlock(x, y - 1, z + 1).getMaterial() != Material.water
         && world.getBlock(x, y - 1, z - 1).getMaterial() != Material.water) {
         return false;
      } else {
         return meta != BlockNTMFlower.EnumFlowerType.WEED.ordinal() && meta != BlockNTMFlower.EnumFlowerType.CD1.ordinal()
            ? true
            : world.isAirBlock(x, y + 1, z);
      }
   }

   public boolean func_149852_a(World world, Random rand, int x, int y, int z) {
      int meta = world.getBlockMetadata(x, y, z);
      return meta != BlockNTMFlower.EnumFlowerType.WEED.ordinal()
            && meta != BlockNTMFlower.EnumFlowerType.CD0.ordinal()
            && meta != BlockNTMFlower.EnumFlowerType.CD1.ordinal()
         ? true
         : rand.nextFloat() < 0.33F;
   }

   public void func_149853_b(World world, Random rand, int x, int y, int z) {
      int meta = world.getBlockMetadata(x, y, z);
      Block onTop = world.getBlock(x, y - 1, z);
      if (meta != BlockNTMFlower.EnumFlowerType.WEED.ordinal() || onTop != ModBlocks.dirt_dead && onTop != ModBlocks.dirt_oily) {
         if (meta == BlockNTMFlower.EnumFlowerType.WEED.ordinal()) {
            world.setBlock(x, y, z, ModBlocks.plant_tall, BlockTallPlant.EnumTallFlower.WEED.ordinal(), 3);
            world.setBlock(x, y + 1, z, ModBlocks.plant_tall, BlockTallPlant.EnumTallFlower.WEED.ordinal() + 8, 3);
         } else if (meta == BlockNTMFlower.EnumFlowerType.CD0.ordinal()) {
            world.setBlock(x, y, z, ModBlocks.plant_flower, BlockNTMFlower.EnumFlowerType.CD1.ordinal(), 3);
         } else if (meta == BlockNTMFlower.EnumFlowerType.CD1.ordinal()) {
            world.setBlock(x, y, z, ModBlocks.plant_tall, BlockTallPlant.EnumTallFlower.CD2.ordinal(), 3);
            world.setBlock(x, y + 1, z, ModBlocks.plant_tall, BlockTallPlant.EnumTallFlower.CD2.ordinal() + 8, 3);
         } else {
            this.dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
         }
      } else {
         world.setBlock(x, y, z, ModBlocks.plant_dead, BlockDeadPlant.EnumDeadPlantType.GENERIC.ordinal(), 3);
      }
   }

   @SideOnly(Side.CLIENT)
   public int getRenderColor(int meta) {
      return meta != 1 && meta != 3 ? 16777215 : ColorizerGrass.getGrassColor(0.5, 1.0);
   }

   @SideOnly(Side.CLIENT)
   public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
      int l = 0;
      int i1 = 0;
      int j1 = 0;

      for (int k1 = -1; k1 <= 1; k1++) {
         for (int l1 = -1; l1 <= 1; l1++) {
            int i2 = world.getBiomeGenForCoords(x + l1, z + k1).getBiomeFoliageColor(x + l1, y, z + k1);
            l += (i2 & 0xFF0000) >> 16;
            i1 += (i2 & 0xFF00) >> 8;
            j1 += i2 & 0xFF;
         }
      }

      int meta = world.getBlockMetadata(x, y, z);
      return meta != 1 && meta != 3 ? 16777215 : (l / 9 & 0xFF) << 16 | (i1 / 9 & 0xFF) << 8 | j1 / 9 & 0xFF;
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
   }

   public static enum EnumFlowerType {
      FOXGLOVE(false),
      TOBACCO(false),
      NIGHTSHADE(false),
      WEED(false),
      CD0(true),
      CD1(true);

      public boolean needsOil;

      private EnumFlowerType(boolean needsOil) {
         this.needsOil = needsOil;
      }
   }
}
