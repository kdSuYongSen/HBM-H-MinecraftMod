// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/generic/BlockFallingTint.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.generic;

import com.hbm.blocks.BlockFallingNT;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.awt.Color;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

public class BlockFallingTint extends BlockFallingNT {
   private final String[] textureNames;
   public IIcon[] icons;

   public BlockFallingTint(Material mat) {
      super(mat);
      this.textureNames = new String[0];
   }

   public BlockFallingTint(Material mat, String... extraTextures) {
      super(mat);
      this.textureNames = extraTextures;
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
      this.icons = new IIcon[this.textureNames.length + 1];
      this.icons[0] = reg.registerIcon(this.textureName);

      for (int i = 0; i < this.textureNames.length; i++) {
         this.icons[i + 1] = reg.registerIcon("hbmhashup:" + this.textureNames[i]);
      }
   }

   @SideOnly(Side.CLIENT)
   public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
      int meta = world.getBlockMetadata(x, y, z);
      return Color.HSBtoRGB(0.0F, 0.0F, 1.0F - meta / 15.0F);
   }
}
