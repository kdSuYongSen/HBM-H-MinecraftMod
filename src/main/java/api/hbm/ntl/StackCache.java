package api.hbm.ntl;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public class StackCache {
   public int x;
   public int y;
   public int z;
   public boolean hasExpired = false;
   public LinkedHashMap<Long, StackCache.CacheSlot> cacheSlots = new LinkedHashMap<>();

   public StackCache(int x, int y, int z) {
      this.x = x;
      this.y = y;
      this.z = z;
   }

   public void addToCache(SlotMonitor monitor) {
      long monitorIdentity = getStackIdentity(monitor.item, monitor.meta, monitor.nbt);
      StackCache.CacheSlot cache = this.cacheSlots.get(monitorIdentity);
      if (cache == null) {
         cache = new StackCache.CacheSlot(monitor.toZeroStack());
         this.cacheSlots.put(monitorIdentity, cache);
      }

      cache.addMonitor(monitor);
   }

   public StackCache.CacheSlot getSlotFromStack(ItemStack stack) {
      return this.getSlotFromStack(stack.getItem(), stack.getItemDamage(), stack.stackTagCompound);
   }

   public StackCache.CacheSlot getSlotFromStack(Item item, int meta, NBTTagCompound nbt) {
      long monitorIdentity = getStackIdentity(item, meta, nbt);
      return this.cacheSlots.get(monitorIdentity);
   }

   public long consumeItemsAndReturnQuantity(ItemStack stack, long amount) {
      long stackIdentity = getStackIdentity(stack.getItem(), stack.getItemDamage(), stack.stackTagCompound);
      StackCache.CacheSlot cache = this.cacheSlots.get(stackIdentity);
      if (cache == null) {
         return 0L;
      } else {
         long originalAmount = amount;

         for (SlotMonitor monitor : cache.monitors) {
            ItemStack original = monitor.parent.getSlotAt(monitor.index);
            long checkIdentity = getStackIdentity(original);
            if (checkIdentity == stackIdentity) {
               amount = monitor.parent.useUpItem(monitor.index, amount);
               if (amount <= 0L) {
                  break;
               }
            }
         }

         return originalAmount - amount;
      }
   }

   public long addItemsAndReturnQuantity(ItemStack stack, long amount) {
      long stackIdentity = getStackIdentity(stack.getItem(), stack.getItemDamage(), stack.stackTagCompound);
      StackCache.CacheSlot cache = this.cacheSlots.get(stackIdentity);
      if (cache != null) {
         for (SlotMonitor monitor : cache.monitors) {
            ItemStack original = monitor.parent.getSlotAt(monitor.index);
            long checkIdentity = getStackIdentity(original);
            if (checkIdentity == stackIdentity) {
               amount = monitor.parent.addItem(monitor.index, amount);
               if (amount <= 0L) {
                  break;
               }
            }
         }
      }

      if (amount > 0L) {
         StackCache.CacheSlot nullCache = this.cacheSlots.get(getNullIdentity());
         if (nullCache != null) {
            for (SlotMonitor monitorx : nullCache.monitors) {
               if (monitorx.parent.allowTypeSetting() && monitorx.parent.getSlotAt(monitorx.index) == null) {
                  amount = monitorx.parent.setupType(monitorx.index, stack, amount);
                  if (amount <= 0L) {
                     break;
                  }
               }
            }
         }
      }

      return amount;
   }

   public void dissolveCache() {
      for (Entry<Long, StackCache.CacheSlot> cacheEntry : this.cacheSlots.entrySet()) {
         cacheEntry.getValue().destroy();
      }

      this.cacheSlots.clear();
      this.hasExpired = true;
   }

   public static long getNullIdentity() {
      return 0L;
   }

   public static long getStackIdentity(ItemStack stack) {
      return stack == null ? getNullIdentity() : getStackIdentity(stack.getItem(), stack.getItemDamage(), stack.stackTagCompound);
   }

   public static long getStackIdentity(Item item, int meta, NBTTagCompound nbt) {
      return item == null ? getNullIdentity() : getStackIdentity(Item.getIdFromItem(item), meta, nbt);
   }

   public static long getStackIdentity(int item, int meta, NBTTagCompound nbt) {
      long identity = item * 27644437;
      identity += meta;
      identity *= 27644437L;
      if (nbt != null) {
         identity += nbt.hashCode();
      }

      return identity;
   }

   public class CacheSlot {
      @Nullable
      public final ItemStack displayStack;
      public final int itemId;
      public final int meta;
      public final NBTTagCompound nbt;
      public long stacksize;
      public LinkedHashSet<SlotMonitor> monitors = new LinkedHashSet<>();

      public CacheSlot(ItemStack stack) {
         if (stack != null) {
            this.displayStack = stack.copy();
            this.stacksize = stack.stackSize;
            this.displayStack.stackSize = 1;
            this.itemId = Item.getIdFromItem(stack.getItem());
            this.meta = stack.getItemDamage();
            if (stack.hasTagCompound()) {
               this.nbt = (NBTTagCompound)stack.stackTagCompound.copy();
            } else {
               this.nbt = null;
            }
         } else {
            this.displayStack = null;
            this.stacksize = 0L;
            this.itemId = 0;
            this.meta = 0;
            this.nbt = null;
         }
      }

      public void addMonitor(SlotMonitor monitor) {
         if (this.monitors.add(monitor)) {
            monitor.viewedBy.add(this);
            this.changeAmounts(monitor.stacksize);
         }
      }

      public void removeMonitor(SlotMonitor monitor) {
         if (this.monitors.remove(monitor)) {
            this.changeAmounts(-monitor.stacksize);
         }
      }

      public void destroy() {
         for (SlotMonitor monitor : this.monitors) {
            monitor.viewedBy.remove(this);
         }

         this.stacksize = 0L;
      }

      public void changeAmounts(long delta) {
         this.stacksize += delta;
      }

      public StackCache getStackCache() {
         return StackCache.this;
      }

      public void reCount() {
         this.stacksize = 0L;

         for (SlotMonitor monitor : this.monitors) {
            this.stacksize = this.stacksize + monitor.stacksize;
         }
      }
   }
}
