package com.hbm.blocks.fluid;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.MainRegistry;
import com.hbm.util.ContaminationUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.BlockFluidClassic;
import net.minecraftforge.fluids.Fluid;

public class SchrabidicBlock extends BlockFluidClassic {
   @SideOnly(Side.CLIENT)
   public static IIcon stillIcon;
   @SideOnly(Side.CLIENT)
   public static IIcon flowingIcon;
   public Random rand = new Random();
   public static DamageSource damageSource;

   public SchrabidicBlock(Fluid fluid, Material material, DamageSource damage) {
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
      stillIcon = register.registerIcon("hbm:schrabidic_acid_still");
      flowingIcon = register.registerIcon("hbm:schrabidic_acid_flowing");
   }

   public boolean canDisplace(IBlockAccess world, int x, int y, int z) {
      return world.getBlock(x, y, z).getMaterial().isLiquid() ? false : super.canDisplace(world, x, y, z);
   }

   public boolean displaceIfPossible(World world, int x, int y, int z) {
      return world.getBlock(x, y, z).getMaterial().isLiquid() ? false : super.displaceIfPossible(world, x, y, z);
   }

   public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
      if (this.getMaterial() == ModBlocks.fluidschrabidic) {
         entity.setInWeb();
      }

      if (entity instanceof EntityLivingBase) {
         ContaminationUtil.contaminate((EntityLivingBase)entity, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.CREATIVE, 1.0F);
      }
   }

   public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
      super.onNeighborBlockChange(world, x, y, z, block);

      for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
         if (this.reactToBlocks(world, x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ)) {
            world.setBlock(x, y, z, ModBlocks.sellafield_slaked);
            break;
         }
      }
   }

   public boolean reactToBlocks(World world, int x, int y, int z) {
      return world.getBlock(x, y, z).getMaterial() != this.getMaterial() && world.getBlock(x, y, z).getMaterial().isLiquid();
   }

   public int tickRate(World p_149738_1_) {
      return 15;
   }

   @SideOnly(Side.CLIENT)
   public int getRenderBlockPass() {
      return 0;
   }

   @SideOnly(Side.CLIENT)
   public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
      super.randomDisplayTick(world, x, y, z, rand);
      double ix = x + 0.5F + rand.nextDouble() * 2.0 - 1.0;
      double iy = y + 0.5F + rand.nextDouble() * 2.0 - 1.0;
      double iz = z + 0.5F + rand.nextDouble() * 2.0 - 1.0;
      NBTTagCompound data = new NBTTagCompound();
      data.setString("type", "schrabfog");
      data.setDouble("posX", ix);
      data.setDouble("posY", iy);
      data.setDouble("posZ", iz);
      MainRegistry.proxy.effectNT(data);
   }
}
