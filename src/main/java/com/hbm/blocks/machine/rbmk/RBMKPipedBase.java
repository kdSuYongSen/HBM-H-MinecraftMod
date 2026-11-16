package com.hbm.blocks.machine.rbmk;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

public abstract class RBMKPipedBase extends RBMKBase {
   public static boolean renderPipes = false;
   public IIcon pipeTextureTop;
   public IIcon pipeTextureSide;

   @SideOnly(Side.CLIENT)
   @Override
   public void registerBlockIcons(IIconRegister reg) {
      super.registerBlockIcons(reg);
      this.pipeTextureTop = reg.registerIcon(this.getTextureName() + "_pipe_top");
      this.pipeTextureSide = reg.registerIcon(this.getTextureName() + "_pipe_side");
   }

   @SideOnly(Side.CLIENT)
   @Override
   public IIcon getIcon(int side, int meta) {
      if (!renderPipes) {
         return super.getIcon(side, meta);
      } else {
         return side != 0 && side != 1 ? this.pipeTextureSide : this.pipeTextureTop;
      }
   }

   @Override
   public int getRenderType() {
      return renderIDControl;
   }
}
