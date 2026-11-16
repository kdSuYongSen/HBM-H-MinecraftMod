package com.hbm.blocks.generic;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

public class BlockTrinitite extends BlockOre {
   public IIcon[] icons;

   public BlockTrinitite(Material mat) {
      super(mat);
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int meta) {
      return this.icons[0];
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister reg) {
      this.icons = new IIcon[4];

      for (int i = 0; i < 4; i++) {
         this.icons[i] = reg.registerIcon(this.getTextureName() + "." + i);
      }

      this.blockIcon = this.icons[0];
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
      long l = x * 3129871 ^ y * 116129781L ^ z;
      l = l * l * 42317861L + l * 11L;
      int i = (int)(l >> 16 & 3L);
      return this.icons[Math.abs(i) % this.icons.length];
   }
}
