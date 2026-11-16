package com.hbm.blocks.fluid;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.util.IIcon;
import net.minecraftforge.fluids.Fluid;

public class CoriumFluid extends Fluid {
   public CoriumFluid() {
      super("corium_fluid");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon() {
      return this.getStillIcon();
   }

   @SideOnly(Side.CLIENT)
   public IIcon getStillIcon() {
      return CoriumBlock.stillIcon;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getFlowingIcon() {
      return CoriumBlock.flowingIcon;
   }
}
