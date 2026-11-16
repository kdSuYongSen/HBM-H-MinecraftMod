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
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;

public class RadBlock extends VolcanicBlock {
   @SideOnly(Side.CLIENT)
   public static IIcon stillIconRad;
   @SideOnly(Side.CLIENT)
   public static IIcon flowingIconRad;

   public RadBlock(Fluid fluid, Material material) {
      super(fluid, material);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void registerBlockIcons(IIconRegister register) {
      stillIconRad = register.registerIcon("hbm:rad_lava_still");
      flowingIconRad = register.registerIcon("hbm:rad_lava_flowing");
   }

   @SideOnly(Side.CLIENT)
   @Override
   public IIcon getIcon(int side, int meta) {
      return side != 0 && side != 1 ? flowingIconRad : stillIconRad;
   }

   public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
      if (entity instanceof EntityLivingBase) {
         ContaminationUtil.contaminate((EntityLivingBase)entity, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.CREATIVE, 5.0F);
      }
   }

   @Override
   public void onSolidify(World world, int x, int y, int z, int lavaCount, int basaltCount, Random rand) {
      int r = rand.nextInt(400);
      Block above = world.getBlock(x, y + 10, z);
      boolean canMakeGem = lavaCount + basaltCount == 6 && lavaCount < 3 && (above == ModBlocks.sellafield_slaked || above == ModBlocks.rad_lava_block);
      int meta = 5 + rand.nextInt(3);
      if (r < 2) {
         world.setBlock(x, y, z, ModBlocks.ore_sellafield_diamond, meta, 3);
      } else if (r == 2) {
         world.setBlock(x, y, z, ModBlocks.ore_sellafield_emerald, meta, 3);
      } else if (r < 20 && canMakeGem) {
         world.setBlock(x, y, z, ModBlocks.ore_sellafield_radgem, meta, 3);
      } else {
         world.setBlock(x, y, z, ModBlocks.sellafield_slaked, meta, 3);
      }
   }

   @Override
   public Block getBasaltForCheck() {
      return ModBlocks.sellafield_slaked;
   }

   @Override
   public Block getReaction(World world, int x, int y, int z) {
      Block b = world.getBlock(x, y, z);
      if (b.getMaterial() == Material.water) {
         return Blocks.stone;
      } else if (b == Blocks.log || b == Blocks.log2) {
         return ModBlocks.waste_log;
      } else if (b == Blocks.planks) {
         return ModBlocks.waste_planks;
      } else if (b == Blocks.leaves || b == Blocks.leaves2) {
         return Blocks.fire;
      } else if (b == Blocks.diamond_ore) {
         return ModBlocks.ore_sellafield_radgem;
      } else if (b != ModBlocks.ore_uranium && b != ModBlocks.ore_gneiss_uranium) {
         return null;
      } else {
         return world.rand.nextInt(5) == 0 ? ModBlocks.ore_sellafield_schrabidium : ModBlocks.ore_sellafield_uranium_scorched;
      }
   }
}
