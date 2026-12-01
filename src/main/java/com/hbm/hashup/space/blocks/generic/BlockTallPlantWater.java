// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/generic/BlockTallPlantWater.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.generic;

import com.hbm.blocks.BlockEnumMulti;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.OreDictManager;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.common.IPlantable;
import com.hbm.blocks.generic.BlockNTMFlower;
import com.hbm.blocks.generic.BlockTallPlant;
import com.hbm.hashup.space.content.SpacePlanetBlocks;
import com.hbm.hashup.space.content.SpaceMiscItems;

public class BlockTallPlantWater extends BlockEnumMulti implements IPlantable, IGrowable {
   protected IIcon[] bottomIcons;
   public static boolean detectCut = true;

   public BlockTallPlantWater() {
      super(Material.water, BlockTallPlantWater.EnumTallPlantWater.class, true, true);
      this.setTickRandomly(true);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void registerBlockIcons(IIconRegister reg) {
      Enum[] enums = this.theEnum.getEnumConstants();
      this.icons = new IIcon[enums.length];
      this.bottomIcons = new IIcon[enums.length];

      for (int i = 0; i < this.icons.length; i++) {
         Enum num = enums[i];
         this.icons[i] = reg.registerIcon(this.getTextureName() + "." + num.name().toLowerCase(Locale.US) + ".upper");
         this.bottomIcons[i] = reg.registerIcon(this.getTextureName() + "." + num.name().toLowerCase(Locale.US) + ".lower");
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public IIcon getIcon(int side, int meta) {
      return meta > 7 ? this.icons[meta % this.icons.length] : this.bottomIcons[meta % this.icons.length];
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
      return 6;
   }

   public boolean canReplace(World world, int x, int y, int z, int side, ItemStack itemStack) {
      return world.getBlock(x, y + 1, z) == Blocks.water && this.canBlockStay(world, x, y, z);
   }

   public boolean canPlaceBlockAt(World world, int x, int y, int z) {
      return super.canPlaceBlockAt(world, x, y, z) && this.canBlockStay(world, x, y, z) && world.getBlock(x, y + 1, z).getMaterial().isLiquid();
   }

   protected boolean canPlaceBlockOn(Block block) {
      return block == SpacePlanetBlocks.laythe_silt;
   }

   public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
      super.onNeighborBlockChange(world, x, y, z, block);
      this.checkAndDropBlock(world, x, y, z);
   }

   protected void checkAndDropBlock(World world, int x, int y, int z) {
      if (!this.canBlockStay(world, x, y, z)) {
         if (world.getBlockMetadata(x, y, z) < 8) {
            this.dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
         }

         world.setBlock(x, y, z, Blocks.water, 0, 3);
      }

      if (detectCut) {
         Block block = world.getBlock(x, y + 1, z);
         int meta = world.getBlockMetadata(x, y + 1, z);
         int ownMeta = world.getBlockMetadata(x, y, z);
         if (ownMeta < 8 && (meta != ownMeta + 8 || block != this) && ModBlocks.plant_flower.canBlockStay(world, x, y, z)) {
            if (ownMeta == BlockTallPlantWater.EnumTallPlantWater.LAYTHE.ordinal()) {
               world.setBlock(x, y, z, Blocks.water);
            } else {
               world.setBlock(x, y, z, ModBlocks.plant_flower, BlockNTMFlower.EnumFlowerType.CD0.ordinal(), 3);
            }
         }
      }
   }

   public boolean canBlockStay(World world, int x, int y, int z) {
      int meta = world.getBlockMetadata(x, y, z);
      return meta <= 7
         ? this.canPlaceBlockOn(world.getBlock(x, y - 1, z))
         : world.getBlock(x, y - 1, z) == this && world.getBlockMetadata(x, y - 1, z) == meta - 8;
   }

   public int getDamageValue(World world, int x, int y, int z) {
      return world.getBlockMetadata(x, y, z) % 8;
   }

   public void onBlockHarvested(World world, int x, int y, int z, int meta, EntityPlayer player) {
      if (meta > 7) {
         if (world.getBlock(x, y - 1, z) == this) {
            world.setBlockToAir(x, y - 1, z);
         }
      } else if (world.getBlock(x, y + 1, z) == this) {
         world.setBlockToAir(x, y + 1, z);
      }

      if (player.capabilities.isCreativeMode) {
         world.setBlock(x, y + 1, z, Blocks.air, 0, 2);
      } else {
         this.dropBlockAsItem(world, x, y + 1, z, world.getBlockMetadata(x, y + 1, z), 0);
      }

      super.onBlockHarvested(world, x, y, z, meta, player);
   }

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase entity, ItemStack stack) {
      world.setBlock(x, y + 1, z, this, stack.getItemDamage() + 8, 2);
   }

   public void updateTick(World world, int x, int y, int z, Random rand) {
   }

   public boolean func_149851_a(World world, int x, int y, int z, boolean b) {
      return false;
   }

   public boolean func_149852_a(World world, Random rand, int x, int y, int z) {
      int meta = this.rectify(world.getBlockMetadata(x, y, z));
      return meta == BlockTallPlant.EnumTallFlower.CD3.ordinal() ? true : rand.nextFloat() < 0.33F;
   }

   public void func_149853_b(World world, Random rand, int x, int y, int z) {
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

   public int quantityDropped(int parMetadata, int parFortune, Random parRand) {
      return parRand.nextInt(4);
   }

   public Item getItemDropped(int parMetadata, Random parRand, int parFortune) {
      return SpaceMiscItems.saltleaf;
   }

   public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
      ArrayList<ItemStack> ret = super.getDrops(world, x, y, z, metadata, fortune);
      if (metadata == BlockTallPlant.EnumTallFlower.CD4.ordinal() + 8) {
         ret.add(OreDictManager.DictFrame.fromOne(ModItems.plant_item, ItemEnums.EnumPlantType.MUSTARDWILLOW, 3 + world.rand.nextInt(4)));
      }

      return ret;
   }

   public static enum EnumTallPlantWater {
      LAYTHE;
   }
}
