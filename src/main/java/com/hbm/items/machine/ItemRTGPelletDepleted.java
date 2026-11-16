package com.hbm.items.machine;

import com.hbm.items.ItemEnumMulti;

public class ItemRTGPelletDepleted extends ItemEnumMulti {
   public ItemRTGPelletDepleted() {
      super(ItemRTGPelletDepleted.DepletedRTGMaterial.class, true, true);
   }

   public static enum DepletedRTGMaterial {
      BISMUTH,
      MERCURY,
      NEPTUNIUM,
      LEAD,
      ZIRCONIUM,
      NICKEL;
   }
}
