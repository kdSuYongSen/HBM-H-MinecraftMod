package com.hbm.world.generator;

import com.hbm.interfaces.NotableComments;
import com.hbm.interfaces.Spaghetti;
import java.util.ArrayList;
import java.util.HashMap;
import net.minecraft.world.World;

@Deprecated
@NotableComments
@Spaghetti("this class should be destroyed")
public class TimedGenerator {
   private static final HashMap<Integer, ArrayList<TimedGenerator.ITimedJob>> operations = new HashMap<>();

   public static void automaton(World world, int amount) {
      ArrayList<TimedGenerator.ITimedJob> list = operations.get(world.provider.dimensionId);
      if (list != null) {
         long start = System.currentTimeMillis();

         while (start + 10L > System.currentTimeMillis()) {
            if (list.isEmpty()) {
               return;
            }

            TimedGenerator.ITimedJob entry = list.get(0);
            list.remove(0);
            entry.work();
         }
      }
   }

   public static void addOp(World world, TimedGenerator.ITimedJob job) {
      ArrayList<TimedGenerator.ITimedJob> list = operations.get(world.provider.dimensionId);
      if (list == null) {
         list = new ArrayList<>();
         operations.put(world.provider.dimensionId, list);
      }

      list.add(job);
   }

   public interface ITimedJob {
      void work();
   }
}
