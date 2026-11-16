package com.hbm.items.machine;

import com.hbm.items.ItemEnumMulti;

public class ItemBreedingRod extends ItemEnumMulti {
   public ItemBreedingRod() {
      super(ItemBreedingRod.BreedingRodType.class, true, true);
   }

   public static enum BreedingRodType {
      LITHIUM,
      TRITIUM,
      CO,
      CO60,
      TH232,
      THF,
      U235,
      NP237,
      U238,
      PU238,
      PU239,
      RGP,
      WASTE,
      LEAD,
      URANIUM,
      RA226,
      AC227;
   }
}
