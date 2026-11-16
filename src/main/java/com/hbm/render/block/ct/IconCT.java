package com.hbm.render.block.ct;

import net.minecraft.util.IIcon;

public class IconCT implements IIcon {
   private IIcon parent;
   private int type;
   private float minU;
   private float maxU;
   private float minV;
   private float maxV;

   public IconCT(IIcon parent, int type) {
      this.parent = parent;
      this.type = type;
      int sub = type < 4 ? 2 : 4;
      float lenU = (parent.getMaxU() - parent.getMinU()) / sub;
      float lenV = (parent.getMaxV() - parent.getMinV()) / sub;
      float du = parent.getMinU();
      float dv = parent.getMinV();
      if (CT.isV(type) || CT.isJ(type)) {
         du += lenU * 2.0F;
      }

      if (CT.isH(type) || CT.isJ(type)) {
         dv += lenV * 2.0F;
      }

      if (CT.isR(type)) {
         du += lenU;
      }

      if (CT.isB(type)) {
         dv += lenV;
      }

      this.minU = du;
      this.maxU = du + lenU;
      this.minV = dv;
      this.maxV = dv + lenV;
   }

   public int getIconWidth() {
      return this.parent.getIconWidth();
   }

   public int getIconHeight() {
      return this.parent.getIconHeight();
   }

   public float getMinU() {
      return this.minU;
   }

   public float getMaxU() {
      return this.maxU;
   }

   public float getMinV() {
      return this.minV;
   }

   public float getMaxV() {
      return this.maxV;
   }

   public float getInterpolatedU(double interp) {
      return (float)(this.minU + (this.maxU - this.minU) * interp / 16.0);
   }

   public float getInterpolatedV(double interp) {
      return (float)(this.minV + (this.maxV - this.minV) * interp / 16.0);
   }

   public String getIconName() {
      return this.parent.getIconName() + "_" + this.type;
   }
}
