package com.hbm.items.tool;

import api.hbm.item.IGasMask;
import com.hbm.handler.ArmorModHandler;
import com.hbm.main.MainRegistry;
import com.hbm.util.ArmorUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemFilter extends Item {
   public ItemFilter() {
      this.setMaxDamage(20000);
      this.setCreativeTab(MainRegistry.consumableTab);
      this.setMaxStackSize(1);
   }

   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      ItemStack helmet = player.inventory.armorItemInSlot(3);
      if (helmet == null) {
         return stack;
      } else {
         if (!(helmet.getItem() instanceof IGasMask) && ArmorModHandler.hasMods(helmet)) {
            ItemStack[] mods = ArmorModHandler.pryMods(helmet);
            if (mods[0] != null) {
               ItemStack mask = mods[0];
               ItemStack ret = this.installFilterOn(mask, stack, world, player);
               ArmorModHandler.applyMod(helmet, mask);
               return ret;
            }
         }

         return this.installFilterOn(helmet, stack, world, player);
      }
   }

   private ItemStack installFilterOn(ItemStack helmet, ItemStack filter, World world, EntityPlayer player) {
      if (!(helmet.getItem() instanceof IGasMask)) {
         return filter;
      } else {
         IGasMask mask = (IGasMask)helmet.getItem();
         if (!mask.isFilterApplicable(helmet, player, filter)) {
            return filter;
         } else {
            ItemStack copy = filter.copy();
            ItemStack current = ArmorUtil.getGasMaskFilter(helmet);
            if (current != null) {
               filter = current;
            } else {
               filter.stackSize = 0;
            }

            ArmorUtil.installGasMaskFilter(helmet, copy);
            world.playSoundAtEntity(player, "hbm:item.gasmaskScrew", 1.0F, 1.0F);
            return filter;
         }
      }
   }
}
