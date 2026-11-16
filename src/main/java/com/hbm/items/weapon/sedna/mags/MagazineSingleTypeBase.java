package com.hbm.items.weapon.sedna.mags;

import com.hbm.items.ModItems;
import com.hbm.items.tool.ItemAmmoBag;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.particle.SpentCasing;
import com.hbm.util.BobMathUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

public abstract class MagazineSingleTypeBase implements IMagazine<BulletConfig> {
   public static final String KEY_MAG_COUNT = "magcount";
   public static final String KEY_MAG_TYPE = "magtype";
   public static final String KEY_MAG_PREV = "magprev";
   public static final String KEY_MAG_AFTER = "magafter";
   public List<BulletConfig> acceptedBullets = new ArrayList<>();
   public int index;
   public int capacity;

   public MagazineSingleTypeBase(int index, int capacity) {
      this.index = index;
      this.capacity = capacity;
   }

   public MagazineSingleTypeBase addConfigs(BulletConfig... cfgs) {
      for (BulletConfig cfg : cfgs) {
         this.acceptedBullets.add(cfg);
      }

      return this;
   }

   public BulletConfig getType(ItemStack stack, IInventory inventory) {
      int type = getMagType(stack, this.index);
      if (type >= 0 && type < BulletConfig.configs.size()) {
         BulletConfig cfg = BulletConfig.configs.get(type);
         return this.acceptedBullets.contains(cfg) ? cfg : this.acceptedBullets.get(0);
      } else {
         return null;
      }
   }

   public void setType(ItemStack stack, BulletConfig type) {
      int i = BulletConfig.configs.indexOf(type);
      if (i >= 0) {
         setMagType(stack, this.index, i);
      }
   }

   @Override
   public ItemStack getIconForHUD(ItemStack stack, EntityPlayer player) {
      BulletConfig config = this.getType(stack, player.inventory);
      return config != null ? config.ammo.toStack() : null;
   }

   @Override
   public String reportAmmoStateForHUD(ItemStack stack, EntityPlayer player) {
      return this.getAmount(stack, player.inventory) + " / " + this.getCapacity(stack);
   }

   @Override
   public SpentCasing getCasing(ItemStack stack, IInventory inventory) {
      return this.getType(stack, inventory).casing;
   }

   @Override
   public void useUpAmmo(ItemStack stack, IInventory inventory, int amount) {
      if (IMagazine.shouldUseUpTrenchie(inventory) || this.getCapacity(stack) == 1) {
         this.setAmount(stack, this.getAmount(stack, inventory) - amount);
         IMagazine.handleAmmoBag(inventory, this.getType(stack, inventory), amount);
      }
   }

   @Override
   public boolean canReload(ItemStack stack, IInventory inventory) {
      if (this.getAmount(stack, inventory) >= this.getCapacity(stack)) {
         return false;
      } else if (inventory == null) {
         return true;
      } else {
         BulletConfig nextConfig = this.getFirstConfig(stack, inventory);
         return nextConfig != null;
      }
   }

   public void standardReload(ItemStack stack, IInventory inventory, int loadLimit) {
      if (inventory == null) {
         BulletConfig config = this.getType(stack, inventory);
         if (config == null) {
            config = this.acceptedBullets.get(0);
            this.setType(stack, config);
         }

         this.setAmount(stack, this.capacity);
      } else {
         for (int i = 0; i < inventory.getSizeInventory(); i++) {
            ItemStack slot = inventory.getStackInSlot(i);
            if (loadLimit <= 0) {
               return;
            }

            if (slot != null) {
               if (this.getAmount(stack, null) == 0) {
                  for (BulletConfig config : this.acceptedBullets) {
                     if (config.ammo.matchesRecipe(slot, true)) {
                        this.setType(stack, config);
                        int wantsToLoad = (int)Math.ceil((double)this.getCapacity(stack) / config.ammoReloadCount);
                        int toLoad = BobMathUtil.min(wantsToLoad, slot.stackSize, loadLimit);
                        this.setAmount(stack, Math.min(toLoad * config.ammoReloadCount, this.capacity));
                        inventory.decrStackSize(i, toLoad);
                        loadLimit -= toLoad;
                        break;
                     }
                  }
               } else {
                  BulletConfig configx = this.getType(stack, null);
                  if (configx == null) {
                     configx = this.acceptedBullets.get(0);
                     this.setType(stack, configx);
                  }

                  if (configx.ammo.matchesRecipe(slot, true)) {
                     int alreadyLoaded = this.getAmount(stack, null);
                     int wantsToLoad = (int)Math.ceil((double)(this.getCapacity(stack) - alreadyLoaded) / configx.ammoReloadCount);
                     int toLoad = BobMathUtil.min(wantsToLoad, slot.stackSize, loadLimit);
                     this.setAmount(stack, Math.min(toLoad * configx.ammoReloadCount + alreadyLoaded, this.capacity));
                     inventory.decrStackSize(i, toLoad);
                     loadLimit -= toLoad;
                  }
               }

               boolean infBag = slot.getItem() == ModItems.ammo_bag_infinite;
               if (slot.getItem() == ModItems.ammo_bag || infBag) {
                  ItemAmmoBag.InventoryAmmoBag bag = new ItemAmmoBag.InventoryAmmoBag(slot);

                  for (int j = 0; j < bag.getSizeInventory(); j++) {
                     ItemStack bagslot = bag.getStackInSlot(j);
                     if (bagslot != null) {
                        if (this.getAmount(stack, null) == 0) {
                           for (BulletConfig configxx : this.acceptedBullets) {
                              if (configxx.ammo.matchesRecipe(bagslot, true)) {
                                 this.setType(stack, configxx);
                                 int wantsToLoad = (int)Math.ceil((double)this.getCapacity(stack) / configxx.ammoReloadCount);
                                 int toLoad = BobMathUtil.min(wantsToLoad, infBag ? 9999 : bagslot.stackSize, loadLimit);
                                 this.setAmount(stack, Math.min(toLoad * configxx.ammoReloadCount, this.capacity));
                                 if (!infBag) {
                                    bag.decrStackSize(j, toLoad);
                                 }

                                 loadLimit -= toLoad;
                                 break;
                              }
                           }
                        } else {
                           BulletConfig configxxx = this.getType(stack, null);
                           if (configxxx == null) {
                              configxxx = this.acceptedBullets.get(0);
                              this.setType(stack, configxxx);
                           }

                           if (configxxx.ammo.matchesRecipe(bagslot, true)) {
                              int alreadyLoaded = this.getAmount(stack, bag);
                              int wantsToLoad = (int)Math.ceil((double)(this.getCapacity(stack) - alreadyLoaded) / configxxx.ammoReloadCount);
                              int toLoad = BobMathUtil.min(wantsToLoad, infBag ? 9999 : bagslot.stackSize, loadLimit);
                              this.setAmount(stack, Math.min(toLoad * configxxx.ammoReloadCount + alreadyLoaded, this.capacity));
                              if (!infBag) {
                                 bag.decrStackSize(j, toLoad);
                              }

                              loadLimit -= toLoad;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public BulletConfig getFirstConfig(ItemStack stack, IInventory inventory) {
      if (inventory == null) {
         return null;
      } else {
         for (int i = 0; i < inventory.getSizeInventory(); i++) {
            ItemStack slot = inventory.getStackInSlot(i);
            if (slot != null) {
               if (this.getAmount(stack, null) == 0) {
                  for (BulletConfig config : this.acceptedBullets) {
                     if (config.ammo.matchesRecipe(slot, true)) {
                        return config;
                     }
                  }
               } else {
                  BulletConfig configx = this.getType(stack, null);
                  if (configx == null) {
                     configx = this.acceptedBullets.get(0);
                     this.setType(stack, configx);
                  }

                  if (configx.ammo.matchesRecipe(slot, true)) {
                     return configx;
                  }
               }

               if (slot.getItem() == ModItems.ammo_bag || slot.getItem() == ModItems.ammo_bag_infinite) {
                  ItemAmmoBag.InventoryAmmoBag bag = new ItemAmmoBag.InventoryAmmoBag(slot);

                  for (int j = 0; j < bag.getSizeInventory(); j++) {
                     ItemStack bagslot = bag.getStackInSlot(j);
                     if (bagslot != null) {
                        if (this.getAmount(stack, null) == 0) {
                           for (BulletConfig configxx : this.acceptedBullets) {
                              if (configxx.ammo.matchesRecipe(bagslot, true)) {
                                 return configxx;
                              }
                           }
                        } else {
                           BulletConfig configxxx = this.getType(stack, null);
                           if (configxxx == null) {
                              configxxx = this.acceptedBullets.get(0);
                              this.setType(stack, configxxx);
                           }

                           if (configxxx.ammo.matchesRecipe(bagslot, true)) {
                              return configxxx;
                           }
                        }
                     }
                  }
               }
            }
         }

         return null;
      }
   }

   @Override
   public void initNewType(ItemStack stack, IInventory inventory) {
      if (inventory != null) {
         BulletConfig nextConfig = this.getFirstConfig(stack, inventory);
         if (nextConfig != null) {
            int i = BulletConfig.configs.indexOf(nextConfig);
            setMagType(stack, this.index, i);
         }
      }
   }

   @Override
   public int getCapacity(ItemStack stack) {
      return this.capacity;
   }

   @Override
   public int getAmount(ItemStack stack, IInventory inventory) {
      return getMagCount(stack, this.index);
   }

   @Override
   public void setAmount(ItemStack stack, int amount) {
      setMagCount(stack, this.index, Math.max(amount, 0));
   }

   @Override
   public void setAmountBeforeReload(ItemStack stack, int amount) {
      ItemGunBaseNT.setValueInt(stack, "magprev" + this.index, amount);
   }

   @Override
   public int getAmountBeforeReload(ItemStack stack) {
      return ItemGunBaseNT.getValueInt(stack, "magprev" + this.index);
   }

   @Override
   public void setAmountAfterReload(ItemStack stack, int amount) {
      ItemGunBaseNT.setValueInt(stack, "magafter" + this.index, amount);
   }

   @Override
   public int getAmountAfterReload(ItemStack stack) {
      return ItemGunBaseNT.getValueInt(stack, "magafter" + this.index);
   }

   public static int getMagType(ItemStack stack, int index) {
      return ItemGunBaseNT.getValueInt(stack, "magtype" + index);
   }

   public static void setMagType(ItemStack stack, int index, int value) {
      ItemGunBaseNT.setValueInt(stack, "magtype" + index, value);
   }

   public static int getMagCount(ItemStack stack, int index) {
      return ItemGunBaseNT.getValueInt(stack, "magcount" + index);
   }

   public static void setMagCount(ItemStack stack, int index, int value) {
      ItemGunBaseNT.setValueInt(stack, "magcount" + index, value);
   }
}
