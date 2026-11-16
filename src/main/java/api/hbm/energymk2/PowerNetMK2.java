package api.hbm.energymk2;

import com.hbm.uninos.NodeNet;
import com.hbm.util.Tuple;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class PowerNetMK2 extends NodeNet<IEnergyReceiverMK2, IEnergyProviderMK2, Nodespace.PowerNode> {
   public long energyTracker = 0L;
   protected static int timeout = 3000;

   @Override
   public void resetTrackers() {
      this.energyTracker = 0L;
   }

   @Override
   public void update() {
      if (!this.providerEntries.isEmpty()) {
         if (!this.receiverEntries.isEmpty()) {
            List<Tuple.Pair<IEnergyProviderMK2, Long>> providers = new ArrayList<>();
            long totalPowerInNetwork = 0L;
            long powerAvailable = 0L;
            Iterator<IEnergyProviderMK2> provIt = this.providerEntries.iterator();

            while (provIt.hasNext()) {
               IEnergyProviderMK2 entry = provIt.next();
               if (isBadLink(entry)) {
                  provIt.remove();
               } else {
                  long src = Math.min(entry.getPower(), entry.getProviderSpeed());
                  if (src > 0L) {
                     providers.add(new Tuple.Pair<>(entry, src));
                     powerAvailable += src;
                     totalPowerInNetwork += entry.getPower();
                  }
               }
            }

            List<Tuple.Pair<IEnergyReceiverMK2, Long>>[] receivers = new ArrayList[IEnergyReceiverMK2.ConnectionPriority.values().length];

            for (int i = 0; i < receivers.length; i++) {
               receivers[i] = new ArrayList<>();
            }

            long[] demand = new long[IEnergyReceiverMK2.ConnectionPriority.values().length];
            long totalDemand = 0L;
            Iterator<IEnergyReceiverMK2> recIt = this.receiverEntries.iterator();

            while (recIt.hasNext()) {
               IEnergyReceiverMK2 entry = recIt.next();
               if (isBadLink(entry)) {
                  recIt.remove();
               } else {
                  long rec = Math.min(entry.getMaxPower() - entry.getPower(), entry.getReceiverSpeed());
                  if (rec > 0L) {
                     int p = entry.getPriority().ordinal();
                     receivers[p].add(new Tuple.Pair<>(entry, rec));
                     demand[p] += rec;
                     totalDemand += rec;
                  }
               }
            }

            long toTransfer = Math.min(powerAvailable, totalDemand);
            long energyUsed = 0L;

            for (int i = IEnergyReceiverMK2.ConnectionPriority.values().length - 1; i >= 0; i--) {
               List<Tuple.Pair<IEnergyReceiverMK2, Long>> list = receivers[i];
               long priorityDemand = demand[i];

               for (Tuple.Pair<IEnergyReceiverMK2, Long> entry : list) {
                  double weight = (double)entry.getValue().longValue() / priorityDemand;
                  long toSend = (long)Math.min(Math.max(toTransfer * weight, 0.0), (double)entry.getValue().longValue());
                  energyUsed += toSend - entry.getKey().transferPower(toSend);
               }

               toTransfer -= energyUsed;
            }

            long leftover = energyUsed;

            for (Tuple.Pair<IEnergyProviderMK2, Long> entry : providers) {
               double weight = (double)entry.getValue().longValue() / powerAvailable;
               long toUse = (long)Math.max(energyUsed * weight, 0.0);
               entry.getKey().usePower(toUse);
               leftover -= toUse;
            }

            int iterationsLeft = 100;

            while (iterationsLeft > 0 && leftover > 0L && providers.size() > 0) {
               iterationsLeft--;
               Tuple.Pair<IEnergyProviderMK2, Long> selected = providers.get(rand.nextInt(providers.size()));
               IEnergyProviderMK2 scapegoat = selected.getKey();
               long toUse = Math.min(leftover, scapegoat.getPower());
               scapegoat.usePower(toUse);
               leftover -= toUse;
            }

            long powerAvailableAfter = 0L;

            for (IEnergyProviderMK2 entry : this.providerEntries) {
               long src = Math.max(entry.getPower(), 0L);
               if (src > 0L) {
                  providers.add(new Tuple.Pair<>(entry, src));
                  powerAvailableAfter += src;
               }
            }

            this.energyTracker += totalPowerInNetwork - powerAvailableAfter;
         }
      }
   }
}
