package api.hbm.ntl;

import com.hbm.uninos.networkproviders.PneumaticNetwork;
import java.util.Iterator;
import java.util.LinkedHashSet;
import javax.annotation.Nullable;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public class SlotMonitor {
   public final int index;
   public final ISlotMonitorProvider parent;
   public LinkedHashSet<StackCache.CacheSlot> viewedBy = new LinkedHashSet<>();
   @Nullable
   public Item item;
   public long stacksize;
   public int meta;
   public NBTTagCompound nbt;
   protected boolean hasAvailabilityChanged = false;
   protected boolean forceTypeUpdate = false;

   public SlotMonitor(int index, ISlotMonitorProvider parent) {
      this.hasAvailabilityChanged = true;
      this.forceTypeUpdate = true;
      this.index = index;
      this.parent = parent;
   }

   public ItemStack toZeroStack() {
      if (this.item == null) {
         return null;
      } else {
         ItemStack stack = new ItemStack(this.item, 0, this.meta);
         stack.stackTagCompound = this.nbt;
         return stack;
      }
   }

   public void availabilityHasChanged() {
      this.hasAvailabilityChanged = true;
   }

   public void checkUpdate() {
      PneumaticNetwork pneumoNet = this.parent.getRelevantNetwork();
      if (this.hasAvailabilityChanged) {
         if (pneumoNet != null) {
            for (StackCache cache : pneumoNet.accessors) {
               if (!cache.hasExpired && this.parent.isAvailableToCache(cache)) {
                  cache.addToCache(this);
               }
            }
         }

         Iterator<StackCache.CacheSlot> iterator = this.viewedBy.iterator();

         while (iterator.hasNext()) {
            StackCache.CacheSlot slot = iterator.next();
            StackCache cachex = slot.getStackCache();
            if (cachex.hasExpired || !this.parent.isAvailableToCache(cachex)) {
               slot.removeMonitor(this);
               iterator.remove();
            }
         }

         this.hasAvailabilityChanged = false;
      }

      ItemStack stack = this.parent.getSlotAt(this.index);
      long amount = this.parent.getAmountAt(this.index);
      boolean hasTypeChanged = false;
      if (stack != null && this.item != null) {
         if (this.item != stack.getItem() || this.meta != stack.getItemDamage()) {
            hasTypeChanged = true;
         } else if (this.nbt == null && stack.hasTagCompound()) {
            hasTypeChanged = true;
         } else if (this.nbt != null && !stack.hasTagCompound()) {
            hasTypeChanged = true;
         } else if (this.nbt != null && stack.hasTagCompound() && !this.nbt.equals(stack.stackTagCompound)) {
            hasTypeChanged = true;
         }
      } else {
         if (stack == null && this.item != null) {
            hasTypeChanged = true;
         }

         if (stack != null && this.item == null) {
            hasTypeChanged = true;
         }
      }

      if (!hasTypeChanged && !this.forceTypeUpdate) {
         if (this.stacksize != amount) {
            long delta = amount - this.stacksize;

            for (StackCache.CacheSlot slot : this.viewedBy) {
               slot.changeAmounts(delta);
            }

            this.stacksize = amount;
         }
      } else {
         Iterator<StackCache.CacheSlot> iterator = this.viewedBy.iterator();

         while (iterator.hasNext()) {
            StackCache.CacheSlot slot = iterator.next();
            slot.removeMonitor(this);
            iterator.remove();
         }

         if (stack == null) {
            this.item = null;
            this.stacksize = 0L;
            this.meta = 0;
            this.nbt = null;
         } else {
            this.item = stack.getItem();
            this.stacksize = amount;
            this.meta = stack.getItemDamage();
            this.nbt = stack.hasTagCompound() ? (NBTTagCompound)stack.stackTagCompound.copy() : null;
         }

         if (pneumoNet != null) {
            for (StackCache cachex : pneumoNet.accessors) {
               if (!cachex.hasExpired && this.parent.isAvailableToCache(cachex)) {
                  cachex.addToCache(this);
               }
            }
         }

         this.forceTypeUpdate = false;
      }
   }
}
