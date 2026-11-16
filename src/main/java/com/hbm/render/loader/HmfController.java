package com.hbm.render.loader;

@Deprecated
public class HmfController {
   public static double modoloMod = 100000.0;
   public static double quotientMod = 5000.0;

   public static void setMod(double modolo, double quotient) {
      modoloMod = modolo;
      quotientMod = quotient;
   }

   public static void resetMod() {
      modoloMod = 100000.0;
      quotientMod = 5000.0;
   }
}
