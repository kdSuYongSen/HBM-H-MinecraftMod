package com.hbm.blocks.fluid;

import com.hbm.blocks.ModBlocks;
import com.hbm.lib.ModDamageSource;
import com.hbm.util.ContaminationUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidClassic;
import net.minecraftforge.fluids.Fluid;

public class CoriumBlock extends BlockFluidClassic {
   @SideOnly(Side.CLIENT)
   public static IIcon stillIcon;
   @SideOnly(Side.CLIENT)
   public static IIcon flowingIcon;
   public Random rand = new Random();

   public CoriumBlock(Fluid fluid, Material material) {
      super(fluid, material);
      this.setQuantaPerBlock(5);
      this.setCreativeTab(null);
      this.displacements.put(this, false);
      this.tickRate = 30;
      this.setTickRandomly(true);
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int meta) {
      return side != 0 && side != 1 ? flowingIcon : stillIcon;
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister register) {
      stillIcon = register.registerIcon("hbm:corium_still");
      flowingIcon = register.registerIcon("hbm:corium_flowing");
   }

   public boolean canDisplace(IBlockAccess world, int x, int y, int z) {
      Block b = world.getBlock(x, y, z);
      float res = (float)(Math.sqrt(b.getExplosionResistance(null)) * 3.0);
      if (res < 1.0F) {
         return true;
      } else {
         Random rand = new Random();
         return b.getMaterial().isLiquid() || rand.nextInt((int)(res * res)) == 0;
      }
   }

   public boolean displaceIfPossible(World world, int x, int y, int z) {
      return world.getBlock(x, y, z).getMaterial().isLiquid() ? false : this.canDisplace(world, x, y, z);
   }

   public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
      entity.setInWeb();
      entity.setFire(3);
      entity.attackEntityFrom(ModDamageSource.radiation, 2.0F);
      if (entity instanceof EntityLivingBase) {
         ContaminationUtil.contaminate((EntityLivingBase)entity, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.CREATIVE, 1.0F);
      }
   }

   public void updateTick(World world, int x, int y, int z, Random rand) {
      super.updateTick(world, x, y, z, rand);
      if (!world.isRemote && rand.nextInt(10) == 0) {
         if (this.isSourceBlock(world, x, y, z)) {
            world.setBlock(x, y, z, ModBlocks.block_corium);
         } else {
            world.setBlock(x, y, z, ModBlocks.block_corium_cobble);
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public int getRenderBlockPass() {
      return 0;
   }

   public boolean isReplaceable(IBlockAccess world, int x, int y, int z) {
      return false;
   }
}
