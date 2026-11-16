package com.hbm.blocks.fluid;

import com.hbm.blocks.ModBlocks;
import com.hbm.lib.ModDamageSource;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidClassic;
import net.minecraftforge.fluids.Fluid;

public class AcidBlock extends BlockFluidClassic {
   @SideOnly(Side.CLIENT)
   public static IIcon stillIcon;
   @SideOnly(Side.CLIENT)
   public static IIcon flowingIcon;
   public Random rand = new Random();
   public static DamageSource damageSource;

   public AcidBlock(Fluid fluid, Material material, DamageSource damage) {
      super(fluid, material);
      damageSource = damage;
      this.setQuantaPerBlock(4);
      this.setCreativeTab(null);
      this.displacements.put(this, false);
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int meta) {
      return side != 0 && side != 1 ? flowingIcon : stillIcon;
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister register) {
      stillIcon = register.registerIcon("hbm:acid_still");
      flowingIcon = register.registerIcon("hbm:acid_flowing");
   }

   public boolean canDisplace(IBlockAccess world, int x, int y, int z) {
      return world.getBlock(x, y, z).getMaterial().isLiquid() ? false : super.canDisplace(world, x, y, z);
   }

   public boolean displaceIfPossible(World world, int x, int y, int z) {
      return world.getBlock(x, y, z).getMaterial().isLiquid() ? false : super.displaceIfPossible(world, x, y, z);
   }

   public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
      entity.setInWeb();
      entity.attackEntityFrom(ModDamageSource.acid, 10000.0F);
   }

   public void updateTick(World world, int x, int y, int z, Random rand) {
      super.updateTick(world, x, y, z, rand);
      this.reactToBlocks(world, x + 1, y, z);
      this.reactToBlocks(world, x - 1, y, z);
      this.reactToBlocks(world, x, y + 1, z);
      this.reactToBlocks(world, x, y - 1, z);
      this.reactToBlocks(world, x, y, z + 1);
      this.reactToBlocks(world, x, y, z - 1);
   }

   public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
      super.onNeighborBlockChange(world, x, y, z, block);
      this.reactToBlocks(world, x + 1, y, z);
      this.reactToBlocks(world, x - 1, y, z);
      this.reactToBlocks(world, x, y + 1, z);
      this.reactToBlocks(world, x, y - 1, z);
      this.reactToBlocks(world, x, y, z + 1);
      this.reactToBlocks(world, x, y, z - 1);
   }

   public void reactToBlocks(World world, int x, int y, int z) {
      if (world.getBlock(x, y, z) != ModBlocks.acid_block) {
         world.setBlock(x, y, z, Blocks.air);
      }
   }

   public int tickRate(World p_149738_1_) {
      return 5;
   }
}
