package com.hbm.blocks.fluid;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.util.IIcon;
import net.minecraftforge.fluids.Fluid;

public class GenericFluid extends Fluid {
   public GenericFluid(String name) {
      super(name);
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon() {
      return this.getStillIcon();
   }

   @SideOnly(Side.CLIENT)
   public IIcon getStillIcon() {
      return this.block.getIcon(0, 0);
   }

   @SideOnly(Side.CLIENT)
   public IIcon getFlowingIcon() {
      return this.block.getIcon(1, 0);
   }
}
