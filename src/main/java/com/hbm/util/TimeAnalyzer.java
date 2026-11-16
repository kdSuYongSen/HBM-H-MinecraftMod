package com.hbm.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map.Entry;

public class TimeAnalyzer {
   private static List<Tuple.Pair<String, Long>> deltas = new ArrayList<>();
   private static String currentSection = "";
   private static long sectionStartTime = 0L;

   public static void startCount(String section) {
      currentSection = section;
      sectionStartTime = System.nanoTime();
   }

   public static void endCount() {
      long delta = System.nanoTime() - sectionStartTime;
      deltas.add(new Tuple.Pair<>(currentSection, delta));
   }

   public static void startEndCount(String section) {
      endCount();
      startCount(section);
   }

   public static void dump() {
      HashMap<String, Long> milliTime = new HashMap<>();

      for (Tuple.Pair<String, Long> delta : deltas) {
         Long total = milliTime.get(delta.getKey());
         if (total == null) {
            total = new Long(0L);
         }

         total = total + delta.getValue();
         milliTime.put(delta.getKey(), total);
      }

      long total = 0L;

      for (Entry<String, Long> entry : milliTime.entrySet()) {
         total += entry.getValue();
         String time = String.format(Locale.US, "%,d", entry.getValue());
         System.out.println(entry.getKey() + ": " + time + "ns");
      }

      System.out.println("Total time passed: " + String.format(Locale.US, "%,d", total) + "ns (" + total / 1000000000L + "s)");
      currentSection = "";
      sectionStartTime = 0L;
      deltas.clear();
   }
}
