package api.hbm.ntl;

import com.hbm.uninos.networkproviders.PneumaticNetwork;
import net.minecraft.item.ItemStack;

public interface ISlotMonitorProvider {
   SlotMonitor[] getMonitors();

   ItemStack getSlotAt(int var1);

   long getAmountAt(int var1);

   long useUpItem(int var1, long var2);

   long addItem(int var1, long var2);

   long setupType(int var1, ItemStack var2, long var3);

   boolean allowTypeSetting();

   boolean isAvailableToCache(StackCache var1);

   PneumaticNetwork getRelevantNetwork();

   default void onNewCacheHasJoined(StackCache stackCache, PneumaticNetwork network) {
      for (SlotMonitor monitor : this.getMonitors()) {
         if (!stackCache.hasExpired && this.isAvailableToCache(stackCache)) {
            stackCache.addToCache(monitor);
         }
      }
   }

   default void updateMonitors() {
      for (SlotMonitor monitor : this.getMonitors()) {
         monitor.checkUpdate();
      }
   }
}
