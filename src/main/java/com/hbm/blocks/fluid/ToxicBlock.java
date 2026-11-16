package com.hbm.blocks.fluid;

import com.hbm.blocks.ModBlocks;
import com.hbm.util.ContaminationUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidClassic;
import net.minecraftforge.fluids.Fluid;

public class ToxicBlock extends BlockFluidClassic {
   @SideOnly(Side.CLIENT)
   public static IIcon stillIcon;
   @SideOnly(Side.CLIENT)
   public static IIcon flowingIcon;
   public Random rand = new Random();
   public static DamageSource damageSource;

   public ToxicBlock(Fluid fluid, Material material, DamageSource damage) {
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
      stillIcon = register.registerIcon("hbm:toxic_still");
      flowingIcon = register.registerIcon("hbm:toxic_flowing");
   }

   public boolean canDisplace(IBlockAccess world, int x, int y, int z) {
      return world.getBlock(x, y, z).getMaterial().isLiquid() ? false : super.canDisplace(world, x, y, z);
   }

   public boolean displaceIfPossible(World world, int x, int y, int z) {
      return world.getBlock(x, y, z).getMaterial().isLiquid() ? false : super.displaceIfPossible(world, x, y, z);
   }

   public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
      entity.setInWeb();
      if (entity instanceof EntityLivingBase) {
         ContaminationUtil.contaminate((EntityLivingBase)entity, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.CREATIVE, 1.0F);
      }
   }

   public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
      super.onNeighborBlockChange(world, x, y, z, block);
      if (this.reactToBlocks(world, x + 1, y, z)) {
         world.setBlock(x, y, z, ModBlocks.sellafield_slaked);
      }

      if (this.reactToBlocks(world, x - 1, y, z)) {
         world.setBlock(x, y, z, ModBlocks.sellafield_slaked);
      }

      if (this.reactToBlocks(world, x, y + 1, z)) {
         world.setBlock(x, y, z, ModBlocks.sellafield_slaked);
      }

      if (this.reactToBlocks(world, x, y - 1, z)) {
         world.setBlock(x, y, z, ModBlocks.sellafield_slaked);
      }

      if (this.reactToBlocks(world, x, y, z + 1)) {
         world.setBlock(x, y, z, ModBlocks.sellafield_slaked);
      }

      if (this.reactToBlocks(world, x, y, z - 1)) {
         world.setBlock(x, y, z, ModBlocks.sellafield_slaked);
      }
   }

   public boolean reactToBlocks(World world, int x, int y, int z) {
      return world.getBlock(x, y, z).getMaterial() != ModBlocks.fluidtoxic && world.getBlock(x, y, z).getMaterial().isLiquid();
   }

   public int tickRate(World p_149738_1_) {
      return 15;
   }
}
