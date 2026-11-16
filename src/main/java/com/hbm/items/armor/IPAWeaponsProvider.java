package com.hbm.items.armor;

import com.hbm.main.MainRegistry;
import net.minecraft.entity.player.EntityPlayer;

public interface IPAWeaponsProvider {
   IPAMelee getMeleeComponent(EntityPlayer var1);

   static IPAMelee getMeleeComponentClient() {
      return getMeleeComponentCommon(MainRegistry.proxy.me());
   }

   static IPAMelee getMeleeComponentCommon(EntityPlayer player) {
      if (player.inventory.armorInventory[2] != null && player.inventory.armorInventory[2].getItem() instanceof IPAWeaponsProvider) {
         IPAWeaponsProvider prov = (IPAWeaponsProvider)player.inventory.armorInventory[2].getItem();
         return prov.getMeleeComponent(player);
      } else {
         return null;
      }
   }

   IPARanged getRangedComponent(EntityPlayer var1);

   static IPARanged getRangedComponentClient() {
      return getRangedComponentCommon(MainRegistry.proxy.me());
   }

   static IPARanged getRangedComponentCommon(EntityPlayer player) {
      if (player.inventory.armorInventory[2] != null && player.inventory.armorInventory[2].getItem() instanceof IPAWeaponsProvider) {
         IPAWeaponsProvider prov = (IPAWeaponsProvider)player.inventory.armorInventory[2].getItem();
         return prov.getRangedComponent(player);
      } else {
         return null;
      }
   }
}
