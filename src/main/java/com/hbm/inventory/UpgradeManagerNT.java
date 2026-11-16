package com.hbm.inventory;

import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.tileentity.IUpgradeInfoProvider;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

public class UpgradeManagerNT {
   public TileEntity owner;
   public ItemStack[] cachedSlots;
   private ItemMachineUpgrade.UpgradeType mutexType;
   public Map<ItemMachineUpgrade.UpgradeType, Integer> upgrades = new HashMap<>();

   public UpgradeManagerNT(TileEntity te) {
      this.owner = te;
   }

   @Deprecated
   public UpgradeManagerNT() {
   }

   public void checkSlots(ItemStack[] slots, int start, int end) {
      this.checkSlotsInternal(this.owner, slots, start, end);
   }

   @Deprecated
   public void checkSlots(TileEntity te, ItemStack[] slots, int start, int end) {
      this.checkSlotsInternal(te, slots, start, end);
   }

   private void checkSlotsInternal(TileEntity te, ItemStack[] slots, int start, int end) {
      if (te instanceof IUpgradeInfoProvider && slots != null) {
         ItemStack[] upgradeSlots = Arrays.copyOfRange(slots, start, end + 1);
         if (!Arrays.equals((Object[])upgradeSlots, (Object[])this.cachedSlots)) {
            this.cachedSlots = (ItemStack[])upgradeSlots.clone();
            this.upgrades.clear();

            for (int i = 0; i <= end - start; i++) {
               if (upgradeSlots[i] != null && upgradeSlots[i].getItem() instanceof ItemMachineUpgrade) {
                  ItemMachineUpgrade item = (ItemMachineUpgrade)upgradeSlots[i].getItem();
                  IUpgradeInfoProvider upgradable = (IUpgradeInfoProvider)te;
                  if (upgradable.getValidUpgrades() == null) {
                     return;
                  }

                  if (upgradable.getValidUpgrades().containsKey(item.type)) {
                     if (item.type.mutex) {
                        if (this.mutexType == null) {
                           this.upgrades.put(item.type, 1);
                           this.mutexType = item.type;
                        } else if (item.type.ordinal() > this.mutexType.ordinal()) {
                           this.upgrades.remove(this.mutexType);
                           this.upgrades.put(item.type, 1);
                           this.mutexType = item.type;
                        }
                     } else {
                        Integer levelBefore = this.upgrades.get(item.type);
                        int upgradeLevel = levelBefore == null ? 0 : levelBefore;
                        upgradeLevel += item.tier;
                        this.upgrades.put(item.type, Math.min(upgradeLevel, upgradable.getValidUpgrades().get(item.type)));
                     }
                  }
               }
            }
         }
      }
   }

   public int getLevel(ItemMachineUpgrade.UpgradeType type) {
      return this.upgrades.getOrDefault(type, 0);
   }
}
