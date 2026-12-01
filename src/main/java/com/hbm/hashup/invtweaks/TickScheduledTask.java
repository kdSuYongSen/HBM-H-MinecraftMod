package com.hbm.hashup.invtweaks;

import java.util.Comparator;

public abstract class TickScheduledTask {
   private final long scheduledTickTime;

   public TickScheduledTask(long time) {
      super();
      this.scheduledTickTime = time;
   }

   public final long getScheduledTickTime() {
      return this.scheduledTickTime;
   }

   abstract void run();

   public static final class TaskComparator implements Comparator<TickScheduledTask> {
      public TaskComparator() {
         super();
      }

      public int compare(TickScheduledTask o1, TickScheduledTask o2) {
         return Long.valueOf(o1.scheduledTickTime).compareTo(o2.scheduledTickTime);
      }
   }
}
