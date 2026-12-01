// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/BlockNTSapling.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks;

import com.hbm.hashup.space.dim.tekto.TTree;
import com.hbm.hashup.space.dim.trait.CBT_Atmosphere;
import com.hbm.hashup.space.handler.atmosphere.IPlantableBreathing;
import com.hbm.inventory.fluid.Fluids;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSapling;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.blocks.IBlockMulti;
import com.hbm.hashup.space.content.SpaceFluids;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public class BlockNTSapling extends BlockSapling implements IBlockMulti, IPlantableBreathing {
   private IIcon[] textures;

   @Override
   public boolean canBreathe(CBT_Atmosphere atmosphere) {
      return atmosphere != null && (atmosphere.hasFluid(SpaceFluids.TEKTOAIR, 0.1) || atmosphere.hasFluid(Fluids.CHLORINE, 0.1));
   }

   protected boolean canPlaceBlockOn(Block block) {
      return block == SpacePlanetBlocks.rubber_silt || block == SpacePlanetBlocks.rubber_grass || block == SpacePlanetBlocks.rubber_farmland;
   }

   public void registerBlockIcons(IIconRegister iconRegister) {
      this.textures = new IIcon[BlockNTSapling.EnumSapling.values().length];

      for (int i = 0; i < BlockNTSapling.EnumSapling.values().length; i++) {
         BlockNTSapling.EnumSapling sapling = BlockNTSapling.EnumSapling.values()[i];
         this.textures[i] = iconRegister.registerIcon("hbmhashup:sapling_" + sapling.name().toLowerCase(Locale.US));
      }
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int meta) {
      return this.textures[meta];
   }

   public void getSubBlocks(Item item, CreativeTabs tab, List list) {
      for (int i = 0; i < BlockNTSapling.EnumSapling.values().length; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   public boolean canPlaceBlockOnSide(World world, int x, int y, int z, int side) {
      Block soil = world.getBlock(x, y - 1, z);
      return soil == SpacePlanetBlocks.rubber_grass || soil == SpacePlanetBlocks.rubber_silt || soil.canSustainPlant(world, x, y - 1, z, ForgeDirection.UP, this);
   }

   public boolean canBlockStay(World world, int x, int y, int z) {
      Block soil = world.getBlock(x, y - 1, z);
      return (world.getFullBlockLightValue(x, y, z) >= 8 || world.canBlockSeeTheSky(x, y, z))
         && soil != null
         && soil.canSustainPlant(world, x, y - 1, z, ForgeDirection.UP, this);
   }

   public void updateTick(World world, int x, int y, int z, Random random) {
      if (!world.isRemote && world.getBlockLightValue(x, y + 1, z) >= 9 && random.nextInt(7) == 0) {
         this.func_149878_d(world, x, y, z, random);
      }
   }

   public void func_149878_d(World world, int x, int y, int z, Random rand) {
      int meta = world.getBlockMetadata(x, y, z);
      WorldGenAbstractTree treeGen = new TTree(true, 3, 4, 6, 3, 2, false, SpacePlanetBlocks.vinyl_log, SpacePlanetBlocks.pet_leaves);
      switch (meta) {
         case 0:
            treeGen = new TTree(false, 2, 4, 5, 3, 2, false, SpacePlanetBlocks.vinyl_log, SpacePlanetBlocks.pet_leaves);
            break;
         case 1:
            treeGen = new TTree(true, 2, 5, 7, 4, 3, false, SpacePlanetBlocks.pvc_log, SpacePlanetBlocks.rubber_leaves);
      }

      if (treeGen != null) {
         world.setBlockToAir(x, y, z);
         if (!treeGen.generate(world, rand, x, y, z)) {
            world.setBlock(x, y, z, this, meta, 2);
         }
      }
   }

   public int damageDropped(int meta) {
      return meta;
   }

   public int getDamageValue(World world, int x, int y, int z) {
      return world.getBlockMetadata(x, y, z);
   }

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase entity, ItemStack stack) {
      world.setBlockMetadataWithNotify(x, y, z, stack.getItemDamage(), 2);
   }

   public void func_149853_b(World world, Random random, int x, int y, int z) {
      this.func_149878_d(world, x, y, z, random);
   }

   @Override
   public int getSubCount() {
      return BlockNTSapling.EnumSapling.values().length;
   }

   @Override
   public String getUnlocalizedName(ItemStack stack) {
      BlockNTSapling.EnumSapling sapling = BlockNTSapling.EnumSapling.values()[stack.getItemDamage()];
      return super.getUnlocalizedName() + "_" + sapling.name().toLowerCase(Locale.US);
   }

   public static enum EnumSapling {
      VINYL,
      PVC;
   }
}
