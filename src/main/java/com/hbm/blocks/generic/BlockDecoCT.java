package com.hbm.blocks.generic;

import com.hbm.blocks.ModBlocks;
import com.hbm.render.block.ct.CT;
import com.hbm.render.block.ct.CTStitchReceiver;
import com.hbm.render.block.ct.IBlockCT;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

public class BlockDecoCT extends BlockOre implements IBlockCT {
   @SideOnly(Side.CLIENT)
   public CTStitchReceiver rec;

   public BlockDecoCT(Material mat) {
      super(mat);
   }

   public int getRenderType() {
      return CT.renderID;
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister reg) {
      this.blockIcon = reg.registerIcon(this.getTextureName());
      this.rec = IBlockCT.primeReceiver(reg, this.getTextureName(), this.blockIcon);
   }

   @Override
   public IIcon[] getFragments(IBlockAccess world, int x, int y, int z, int side) {
      return this.rec.fragCache;
   }

   @Override
   public boolean canConnect(IBlockAccess world, int x, int y, int z, Block block) {
      if (this == ModBlocks.deco_steel && block == ModBlocks.deco_rusty_steel) {
         return true;
      } else {
         return this == ModBlocks.deco_rusty_steel && block == ModBlocks.deco_steel ? true : this == block;
      }
   }
}
