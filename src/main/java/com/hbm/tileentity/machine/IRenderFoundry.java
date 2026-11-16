package com.hbm.tileentity.machine;

import com.hbm.inventory.material.NTMMaterial;

public interface IRenderFoundry {
   boolean shouldRender();

   double getLevel();

   NTMMaterial getMat();

   double minX();

   double maxX();

   double minZ();

   double maxZ();

   double moldHeight();

   double outHeight();
}
