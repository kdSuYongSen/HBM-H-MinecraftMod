package com.hbm.hazard;

import com.hbm.hazard.type.HazardTypeBase;
import java.util.ArrayList;
import java.util.List;

public class HazardData {
   boolean doesOverride = false;
   int mutexBits = 0;
   List<HazardEntry> entries = new ArrayList<>();

   public HazardData addEntry(HazardTypeBase hazard) {
      return this.addEntry(hazard, 1.0F, false);
   }

   public HazardData addEntry(HazardTypeBase hazard, float level) {
      return this.addEntry(hazard, level, false);
   }

   public HazardData addEntry(HazardTypeBase hazard, float level, boolean override) {
      this.entries.add(new HazardEntry(hazard, level));
      this.doesOverride = override;
      return this;
   }

   public HazardData addEntry(HazardEntry entry) {
      this.entries.add(entry);
      return this;
   }

   public HazardData setMutex(int mutex) {
      this.mutexBits = mutex;
      return this;
   }

   public int getMutex() {
      return this.mutexBits;
   }
}
