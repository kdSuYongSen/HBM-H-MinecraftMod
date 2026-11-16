package api.hbm.fluidmk2;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.uninos.NodeNet;
import com.hbm.util.Tuple;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class FluidNetMK2 extends NodeNet<IFluidReceiverMK2, IFluidProviderMK2, FluidNode> {
   public long fluidTracker = 0L;
   protected static int timeout = 3000;
   protected FluidType type;
   public long totalFluidInNetwork;
   public long[] fluidAvailable = new long[6];
   public List<Tuple.Pair<IFluidProviderMK2, Long>>[] providers = new ArrayList[6];
   public long[][] fluidDemand = new long[6][IEnergyReceiverMK2.ConnectionPriority.values().length];
   public List<Tuple.Pair<IFluidReceiverMK2, Long>>[][] receivers = new ArrayList[6][IEnergyReceiverMK2.ConnectionPriority.values().length];
   public long[] transfered = new long[6];

   public FluidNetMK2(FluidType type) {
      this.type = type;

      for (int i = 0; i < 6; i++) {
         this.providers[i] = new ArrayList<>();
      }

      for (int i = 0; i < 6; i++) {
         for (int j = 0; j < IEnergyReceiverMK2.ConnectionPriority.values().length; j++) {
            this.receivers[i][j] = new ArrayList<>();
         }
      }
   }

   @Override
   public void resetTrackers() {
      this.fluidTracker = 0L;
   }

   @Override
   public void update() {
      if (!this.providerEntries.isEmpty()) {
         if (!this.receiverEntries.isEmpty()) {
            this.setupFluidProviders();
            this.setupFluidReceivers();
            this.transferFluid();
            this.cleanUp();
         }
      }
   }

   public void setupFluidProviders() {
      this.totalFluidInNetwork = 0L;
      Iterator<IFluidProviderMK2> iterator = this.providerEntries.iterator();

      while (iterator.hasNext()) {
         IFluidProviderMK2 provider = iterator.next();
         if (isBadLink(provider)) {
            iterator.remove();
         } else {
            int[] pressureRange = provider.getProvidingPressureRange(this.type);

            for (int p = pressureRange[0]; p <= pressureRange[1]; p++) {
               long available = Math.min(provider.getFluidAvailable(this.type, p), provider.getProviderSpeed(this.type, p));
               this.providers[p].add(new Tuple.Pair<>(provider, available));
               this.fluidAvailable[p] = this.fluidAvailable[p] + available;
               this.totalFluidInNetwork = this.totalFluidInNetwork + provider.getFluidAvailable(this.type, p);
            }
         }
      }
   }

   public void setupFluidReceivers() {
      Iterator<IFluidReceiverMK2> iterator = this.receiverEntries.iterator();

      while (iterator.hasNext()) {
         IFluidReceiverMK2 receiver = iterator.next();
         if (isBadLink(receiver)) {
            iterator.remove();
         } else {
            int[] pressureRange = receiver.getReceivingPressureRange(this.type);

            for (int p = pressureRange[0]; p <= pressureRange[1]; p++) {
               long required = Math.min(receiver.getDemand(this.type, p), receiver.getReceiverSpeed(this.type, p));
               int priority = receiver.getFluidPriority().ordinal();
               this.receivers[p][priority].add(new Tuple.Pair<>(receiver, required));
               this.fluidDemand[p][priority] = this.fluidDemand[p][priority] + required;
            }
         }
      }
   }

   public void transferFluid() {
      long[] received = new long[6];
      long[] notAccountedFor = new long[6];

      for (int p = 0; p <= 5; p++) {
         long totalAvailable = this.fluidAvailable[p];

         for (int i = IEnergyReceiverMK2.ConnectionPriority.values().length - 1; i >= 0; i--) {
            long toTransfer = Math.min(this.fluidDemand[p][i], totalAvailable);
            if (toTransfer > 0L) {
               long priorityDemand = this.fluidDemand[p][i];

               for (Tuple.Pair<IFluidReceiverMK2, Long> entry : this.receivers[p][i]) {
                  double weight = (double)entry.getValue().longValue() / priorityDemand;
                  long toSend = (long)Math.max(toTransfer * weight, 0.0);
                  toSend -= entry.getKey().transferFluid(this.type, p, toSend);
                  received[p] += toSend;
               }

               totalAvailable -= received[p];
            }
         }

         notAccountedFor[p] = received[p];
      }

      for (int p = 0; p <= 5; p++) {
         for (Tuple.Pair<IFluidProviderMK2, Long> entry : this.providers[p]) {
            double weight = (double)entry.getValue().longValue() / this.fluidAvailable[p];
            long toUse = (long)Math.max(received[p] * weight, 0.0);
            entry.getKey().useUpFluid(this.type, p, toUse);
            notAccountedFor[p] -= toUse;
         }
      }

      for (int p = 0; p <= 5; p++) {
         int iterationsLeft = 100;

         while (iterationsLeft > 0 && notAccountedFor[p] > 0L && this.providers[p].size() > 0) {
            iterationsLeft--;
            Tuple.Pair<IFluidProviderMK2, Long> selected = this.providers[p].get(rand.nextInt(this.providers[p].size()));
            IFluidProviderMK2 scapegoat = selected.getKey();
            long toUse = Math.min(notAccountedFor[p], scapegoat.getFluidAvailable(this.type, p));
            scapegoat.useUpFluid(this.type, p, toUse);
            notAccountedFor[p] -= toUse;
         }
      }

      Iterator<IFluidProviderMK2> iterator = this.providerEntries.iterator();
      long totalAfterTransfer = 0L;

      while (iterator.hasNext()) {
         IFluidProviderMK2 provider = iterator.next();

         for (int p = 0; p <= 5; p++) {
            totalAfterTransfer += provider.getFluidAvailable(this.type, p);
         }
      }

      this.fluidTracker = this.fluidTracker + (this.totalFluidInNetwork - totalAfterTransfer);
   }

   public void cleanUp() {
      for (int i = 0; i < 6; i++) {
         this.fluidAvailable[i] = 0L;
         this.providers[i].clear();
         this.transfered[i] = 0L;

         for (int j = 0; j < IEnergyReceiverMK2.ConnectionPriority.values().length; j++) {
            this.fluidDemand[i][j] = 0L;
            this.receivers[i][j].clear();
         }
      }
   }
}
