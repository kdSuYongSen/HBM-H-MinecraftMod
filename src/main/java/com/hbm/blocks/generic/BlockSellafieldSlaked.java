package com.hbm.blocks.generic;

import com.hbm.blocks.ModBlocks;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.awt.Color;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

public class BlockSellafieldSlaked extends Block {
   public IIcon[] icons;

   public BlockSellafieldSlaked(Material mat) {
      super(mat);
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
      long l = x * 3129871 ^ y * 116129781L ^ z;
      l = l * l * 42317861L + l * 11L;
      int i = (int)(l >> 16 & 3L);
      return this.icons[Math.abs(i) % this.icons.length];
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int meta) {
      return this.icons[0];
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister reg) {
      this.icons = new IIcon[4];
      this.blockIcon = this.icons[0] = reg.registerIcon("hbm:sellafield_slaked");
      this.icons[1] = reg.registerIcon("hbm:sellafield_slaked_1");
      this.icons[2] = reg.registerIcon("hbm:sellafield_slaked_2");
      this.icons[3] = reg.registerIcon("hbm:sellafield_slaked_3");
   }

   @SideOnly(Side.CLIENT)
   public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
      int meta = world.getBlockMetadata(x, y, z);
      return Color.HSBtoRGB(0.0F, 0.0F, 1.0F - meta / 15.0F);
   }

   public boolean canCreatureSpawn(EnumCreatureType type, IBlockAccess world, int x, int y, int z) {
      return this == ModBlocks.sellafield_bedrock ? false : super.canCreatureSpawn(type, world, x, y, z);
   }
}
