// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/BlockCrop.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks;

import com.hbm.hashup.space.dim.trait.CBT_Atmosphere;
import com.hbm.hashup.space.handler.atmosphere.IPlantableBreathing;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.Random;
import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.IGrowable;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.content.SpacePlanetBlocks;
import com.hbm.hashup.space.content.SpaceMiscItems;

public class BlockCrop extends BlockBush implements IGrowable, IPlantableBreathing {
   protected int maxGrowthStage = 7;
   protected Block soilBlock;
   @SideOnly(Side.CLIENT)
   protected IIcon[] blockIcons;
   private Predicate<CBT_Atmosphere> atmospherePredicate;
   public boolean canHydro;

   public BlockCrop(Block block, Predicate<CBT_Atmosphere> atmospherePredicate, boolean canHydro) {
      this.setTickRandomly(true);
      float f = 0.5F;
      this.setBlockBounds(0.5F - f, 0.0F, 0.5F - f, 0.5F + f, 0.25F, 0.5F + f);
      this.setHardness(0.0F);
      this.setStepSound(soundTypeGrass);
      this.disableStats();
      this.soilBlock = block;
      this.atmospherePredicate = atmospherePredicate;
      this.canHydro = canHydro;
   }

   @Override
   public boolean canBreathe(CBT_Atmosphere atmosphere) {
      return atmosphere == null ? false : this.atmospherePredicate.test(atmosphere);
   }

   protected boolean canPlaceBlockOn(Block block) {
      return block == this.soilBlock;
   }

   public void incrementGrowStage(World world, Random rand, int x, int y, int z) {
      int growStage = world.getBlockMetadata(x, y, z) + MathHelper.getRandomIntegerInRange(rand, 2, 5);
      if (growStage > this.maxGrowthStage) {
         growStage = this.maxGrowthStage;
      }

      world.setBlockMetadataWithNotify(x, y, z, growStage, 2);
   }

   public Item getItemDropped(int meta, Random rand, int fortune) {
      if (this == SpacePlanetBlocks.crop_strawberry) {
         return SpaceMiscItems.strawberry;
      } else if (this == SpacePlanetBlocks.crop_mint) {
         return SpaceMiscItems.mint_leaves;
      } else if (this == SpacePlanetBlocks.crop_coffee) {
         return SpaceMiscItems.bean_raw;
      } else if (this == SpacePlanetBlocks.crop_tea) {
         return meta == 7 ? SpaceMiscItems.tea_leaf : SpaceMiscItems.teaseeds;
      } else {
         return this == SpacePlanetBlocks.crop_paraffin ? SpaceMiscItems.paraffin_seeds : Item.getItemFromBlock(this);
      }
   }

   public int getRenderType() {
      return 1;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int growthStage) {
      return this.blockIcons[growthStage];
   }

   protected void checkAndDropBlock(World world, int x, int y, int z) {
      if (!this.canBlockStay(world, x, y, z)) {
         this.dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
         world.setBlock(x, y, z, getBlockById(0), 0, 2);
      }
   }

   public boolean canBlockStay(World world, int x, int y, int z) {
      return world.getBlock(x, y - 1, z).canSustainPlant(world, x, y - 1, z, ForgeDirection.UP, this);
   }

   public void updateTick(World world, int x, int y, int z, Random rand) {
      super.updateTick(world, x, y, z, rand);
      int growStage = world.getBlockMetadata(x, y, z) + 1;
      if (growStage > 7) {
         growStage = 7;
      }

      world.setBlockMetadataWithNotify(x, y, z, growStage, 2);
   }

   public boolean func_149851_a(World world, int x, int y, int z, boolean p_149851_5_) {
      return world.getBlockMetadata(x, y, z) != 7;
   }

   public boolean func_149852_a(World world, Random rand, int x, int y, int z) {
      return true;
   }

   public void func_149853_b(World world, Random rand, int x, int y, int z) {
      this.incrementGrowStage(world, rand, x, y, z);
   }

   public int quantityDropped(int meta, int fortune, Random rand) {
      return meta == 7 ? 4 : meta / 2;
   }

   public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
      ArrayList<ItemStack> ret = super.getDrops(world, x, y, z, metadata, fortune);
      if (this == SpacePlanetBlocks.crop_tea && metadata >= 7) {
         for (int i = 0; i < 3 + fortune; i++) {
            if (world.rand.nextInt(15) <= metadata) {
               ret.add(new ItemStack(SpaceMiscItems.teaseeds, 1, 0));
            }
         }
      }

      if (this == SpacePlanetBlocks.crop_paraffin && metadata >= 7) {
         for (int ix = 0; ix < 3 + fortune; ix++) {
            if (world.rand.nextInt(15) <= metadata) {
               ret.add(new ItemStack(SpaceMiscItems.paraffin_seeds));
               ret.add(new ItemStack(ModItems.oil_tar, 1, ItemEnums.EnumTarType.WAX.ordinal()));
            }
         }
      }

      return ret;
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister parIIconRegister) {
      this.blockIcons = new IIcon[this.maxGrowthStage + 2];
      this.blockIcons[0] = parIIconRegister.registerIcon(this.getTextureName() + "_1");
      this.blockIcons[1] = parIIconRegister.registerIcon(this.getTextureName() + "_1");
      this.blockIcons[2] = parIIconRegister.registerIcon(this.getTextureName() + "_2");
      this.blockIcons[3] = parIIconRegister.registerIcon(this.getTextureName() + "_2");
      this.blockIcons[4] = parIIconRegister.registerIcon(this.getTextureName() + "_3");
      this.blockIcons[5] = parIIconRegister.registerIcon(this.getTextureName() + "_3");
      this.blockIcons[6] = parIIconRegister.registerIcon(this.getTextureName() + "_4");
      this.blockIcons[7] = parIIconRegister.registerIcon(this.getTextureName() + "_5");
      this.blockIcons[8] = parIIconRegister.registerIcon(this.getTextureName() + "_5");
   }
}
