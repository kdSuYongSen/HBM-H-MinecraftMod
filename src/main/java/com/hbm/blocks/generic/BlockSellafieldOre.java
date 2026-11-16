package com.hbm.blocks.generic;

import com.hbm.blocks.IBlockMultiPass;
import com.hbm.blocks.ModBlocks;
import com.hbm.items.ModItems;
import com.hbm.render.block.RenderBlockMultipass;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;

public class BlockSellafieldOre extends BlockSellafieldSlaked implements IBlockMultiPass {
   private Random rand = new Random();

   public BlockSellafieldOre(Material mat) {
      super(mat);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void registerBlockIcons(IIconRegister reg) {
      super.registerBlockIcons(reg);
      this.blockIcon = reg.registerIcon(this.getTextureName());
   }

   public int getRenderType() {
      return IBlockMultiPass.getRenderType();
   }

   @SideOnly(Side.CLIENT)
   @Override
   public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
      return RenderBlockMultipass.currentPass == 1 ? this.blockIcon : super.getIcon(world, x, y, z, side);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public IIcon getIcon(int side, int meta) {
      return RenderBlockMultipass.currentPass == 1 ? this.blockIcon : this.icons[0];
   }

   @SideOnly(Side.CLIENT)
   @Override
   public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
      return RenderBlockMultipass.currentPass == 1 ? 16777215 : super.colorMultiplier(world, x, y, z);
   }

   @Override
   public int getPasses() {
      return 2;
   }

   @Override
   public boolean shouldRenderItemMulti() {
      return true;
   }

   public Item getItemDropped(int meta, Random rand, int fortune) {
      if (this == ModBlocks.ore_sellafield_diamond) {
         return Items.diamond;
      } else if (this == ModBlocks.ore_sellafield_emerald) {
         return Items.emerald;
      } else {
         return this == ModBlocks.ore_sellafield_radgem ? ModItems.gem_rad : Item.getItemFromBlock(this);
      }
   }

   public int quantityDropped(Random rand) {
      return 1;
   }

   public int quantityDroppedWithBonus(int fortune, Random rand) {
      if (fortune > 0 && Item.getItemFromBlock(this) != this.getItemDropped(0, rand, fortune)) {
         int j = rand.nextInt(fortune + 2) - 1;
         if (j < 0) {
            j = 0;
         }

         return this.quantityDropped(rand) * (j + 1);
      } else {
         return this.quantityDropped(rand);
      }
   }

   public int getExpDrop(IBlockAccess world, int meta, int fortune) {
      if (this.getItemDropped(meta, this.rand, fortune) != Item.getItemFromBlock(this)) {
         int j1 = 0;
         if (this == ModBlocks.ore_sellafield_diamond) {
            j1 = MathHelper.getRandomIntegerInRange(this.rand, 3, 7);
         }

         if (this == ModBlocks.ore_sellafield_emerald) {
            j1 = MathHelper.getRandomIntegerInRange(this.rand, 3, 7);
         }

         if (this == ModBlocks.ore_sellafield_radgem) {
            j1 = MathHelper.getRandomIntegerInRange(this.rand, 3, 7);
         }

         return j1;
      } else {
         return 0;
      }
   }
}
