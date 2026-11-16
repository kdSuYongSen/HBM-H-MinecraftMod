package com.hbm.render.anim;

import java.util.HashMap;
import java.util.Map.Entry;

public class BusAnimation {
   private final HashMap<String, BusAnimationSequence> animationBuses = new HashMap<>();
   private int totalTime = 0;

   public BusAnimation addBus(String name, BusAnimationSequence bus) {
      this.animationBuses.put(name, bus);
      int duration = bus.getTotalTime();
      if (duration > this.totalTime) {
         this.totalTime = duration;
      }

      return this;
   }

   public void updateTime() {
      for (Entry<String, BusAnimationSequence> sequence : this.animationBuses.entrySet()) {
         int time = sequence.getValue().getTotalTime();
         if (time > this.totalTime) {
            this.totalTime = time;
         }
      }
   }

   public BusAnimationSequence getBus(String name) {
      return this.animationBuses.get(name);
   }

   public void setTimeMult(double mult) {
      for (Entry<String, BusAnimationSequence> sequence : this.animationBuses.entrySet()) {
         sequence.getValue().multiplyTime(mult);
      }
   }

   public double[] getTimedTransformation(String name, int millis) {
      return this.animationBuses.containsKey(name) ? this.animationBuses.get(name).getTransformation(millis) : null;
   }

   public int getDuration() {
      return this.totalTime;
   }
}
