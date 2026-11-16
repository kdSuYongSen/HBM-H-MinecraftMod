package com.hbm.blocks.generic;

import com.hbm.blocks.IBlockMulti;
import com.hbm.main.MainRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

public class BlockGlyphid extends Block implements IBlockMulti {
   public IIcon[] iconsStandard = new IIcon[2];
   public IIcon[] iconsInfested = new IIcon[2];
   public IIcon[] iconsRad = new IIcon[2];

   public BlockGlyphid(Material mat) {
      super(mat);
      this.setCreativeTab(MainRegistry.blockTab);
   }

   public Item getItemDropped(int meta, Random rand, int fortune) {
      return null;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
      long l = x * 3129871 ^ y * 116129781L ^ z;
      l = l * l * 42317861L + l * 11L;
      int i = (int)(l >> 16 & 3L);
      IIcon[] icons = this.getIconArray(world.getBlockMetadata(x, y, z));
      return icons[Math.abs(i) % icons.length];
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int meta) {
      IIcon[] icons = this.getIconArray(meta);
      return icons[meta % icons.length];
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister reg) {
      this.iconsStandard[0] = reg.registerIcon("hbm:glyphid_base");
      this.iconsStandard[1] = reg.registerIcon("hbm:glyphid_base_alt");
      this.iconsInfested[0] = reg.registerIcon("hbm:glyphid_base_infested");
      this.iconsInfested[1] = reg.registerIcon("hbm:glyphid_base_infested_alt");
      this.iconsRad[0] = reg.registerIcon("hbm:glyphid_base_rad");
      this.iconsRad[1] = reg.registerIcon("hbm:glyphid_base_rad_alt");
   }

   protected IIcon[] getIconArray(int meta) {
      if (meta == 1) {
         return this.iconsInfested;
      } else {
         return meta == 2 ? this.iconsRad : this.iconsStandard;
      }
   }

   @Override
   public int getSubCount() {
      return 3;
   }

   @SideOnly(Side.CLIENT)
   public void getSubBlocks(Item item, CreativeTabs tab, List list) {
      for (int i = 0; i < this.getSubCount(); i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }
}
