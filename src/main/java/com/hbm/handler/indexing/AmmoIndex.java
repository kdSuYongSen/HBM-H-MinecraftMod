package com.hbm.handler.indexing;

import com.google.common.collect.Sets;
import com.hbm.inventory.RecipesCommon;
import java.util.HashMap;
import java.util.Set;
import net.minecraft.item.Item;

public class AmmoIndex {
   private static final HashMap<RecipesCommon.ComparableStack, Set<AmmoIndex.AmmoTrait>> ammo = new HashMap<>();

   public static void registerAmmo(Item ammo, AmmoIndex.AmmoTrait... traits) {
      registerAmmo(new RecipesCommon.ComparableStack(ammo), traits);
   }

   public static void registerAmmo(RecipesCommon.ComparableStack ammo, AmmoIndex.AmmoTrait... traits) {
      AmmoIndex.ammo.put(ammo, Sets.newHashSet(traits));
   }

   public static enum AmmoTrait {
      CALIBER_357,
      CALIBER_44,
      CALIBER_22LR,
      CALIBER_9MM,
      CALIBER_556MM,
      CALIBER_50BMG,
      CALIBER_50AE,
      CALIBER_4GA,
      CALIBER_12GA,
      CALIBER_20GA,
      CALIBER_240MM,
      BULLET,
      FLECHETTE,
      PELLET,
      SLUG,
      SHELL,
      GRENADE,
      ROCKET,
      CATAPULT,
      DART,
      EXPLOSIVE,
      INCENDIARY,
      POISONOUS,
      NUCLEAR,
      NO_CONTAINER,
      NO_HANDHELD,
      RARE,
      VERY_RARE;
   }
}
