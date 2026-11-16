package com.hbm.items;

import com.hbm.interfaces.IOrderedEnum;

public class ItemEnums {
   public static enum EnumAchievementType {
      GOFISH,
      ACID,
      BALLS,
      DIGAMMASEE,
      DIGAMMAFEEL,
      DIGAMMAKNOW,
      DIGAMMAKAUAIMOHO,
      DIGAMMAUPONTOP,
      DIGAMMAFOROURRIGHT,
      QUESTIONMARK;
   }

   public static enum EnumAshType {
      WOOD,
      COAL,
      MISC,
      FLY,
      SOOT,
      FULLERENE;
   }

   public static enum EnumBriquetteType {
      COAL,
      LIGNITE,
      WOOD;
   }

   public static enum EnumCasingType {
      SMALL,
      LARGE,
      SMALL_STEEL,
      LARGE_STEEL,
      SHOTSHELL,
      BUCKSHOT,
      BUCKSHOT_ADVANCED;
   }

   public static enum EnumChunkType implements IOrderedEnum {
      RARE,
      MALACHITE,
      CRYOLITE,
      MOONSTONE,
      ILMENITE;

      @Override
      public Enum[] getOrder() {
         return new Enum[]{MALACHITE, CRYOLITE, ILMENITE, RARE, MOONSTONE};
      }
   }

   public static enum EnumCokeType {
      COAL,
      LIGNITE,
      PETROLEUM;
   }

   public static enum EnumExpensiveType {
      STEEL_PLATING,
      HEAVY_FRAME,
      CIRCUIT,
      LEAD_PLATING,
      FERRO_PLATING,
      COMPUTER,
      BRONZE_TUBES,
      PLASTIC,
      GOLD_DUST,
      DEGENERATE_MATTER,
      CMB_TUBES;
   }

   public static enum EnumFuelAdditive {
      ANTIKNOCK,
      DEICER;
   }

   public static enum EnumIngotMetal {
      SCRAP,
      INGOT,
      COUNTER,
      KEY,
      BEACON,
      CASING,
      CLOCKWORK,
      BAR,
      DETECTOR;
   }

   public static enum EnumLegendaryType {
      TIER1,
      TIER2,
      TIER3;
   }

   public static enum EnumPages {
      PAGE1,
      PAGE2,
      PAGE3,
      PAGE4,
      PAGE5,
      PAGE6,
      PAGE7,
      PAGE8;
   }

   public static enum EnumPlantType {
      TOBACCO,
      ROPE,
      MUSTARDWILLOW;
   }

   public static enum EnumSecretType {
      CANISTER,
      CONTROLLER,
      SELENIUM_STEEL,
      ABERRATOR,
      FOLLY;
   }

   public static enum EnumTarType {
      CRUDE,
      CRACK,
      COAL,
      WOOD,
      WAX,
      PARAFFIN;
   }
}
