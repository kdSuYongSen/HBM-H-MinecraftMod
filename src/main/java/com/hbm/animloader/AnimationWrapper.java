package com.hbm.animloader;

import javax.annotation.Nullable;

public class AnimationWrapper {
   public static final AnimationWrapper EMPTY = new AnimationWrapper(Animation.EMPTY) {
      @Override
      public AnimationWrapper onEnd(AnimationWrapper.EndResult res) {
         return this;
      }
   };
   public Animation anim;
   public long startTime;
   public float speedScale = 1.0F;
   public boolean reverse;
   public AnimationWrapper.EndResult endResult = AnimationWrapper.EndResult.END;
   public int prevFrame = 0;

   public AnimationWrapper(Animation a) {
      this.anim = a;
      this.startTime = System.currentTimeMillis();
   }

   public AnimationWrapper(long startTime, Animation a) {
      this.anim = a;
      this.startTime = startTime;
   }

   public AnimationWrapper(long startTime, float scale, Animation a) {
      this.anim = a;
      this.speedScale = scale;
      this.startTime = startTime;
   }

   public AnimationWrapper onEnd(AnimationWrapper.EndResult res) {
      this.endResult = res;
      return this;
   }

   public AnimationWrapper reverse() {
      this.reverse = !this.reverse;
      return this;
   }

   public AnimationWrapper cloneStats(AnimationWrapper other) {
      this.anim = other.anim;
      this.startTime = other.startTime;
      this.reverse = other.reverse;
      this.endResult = other.endResult;
      return this;
   }

   public AnimationWrapper cloneStatsWithoutTime(AnimationWrapper other) {
      this.anim = other.anim;
      this.reverse = other.reverse;
      this.endResult = other.endResult;
      return this;
   }

   public static class EndResult {
      public static final AnimationWrapper.EndResult END = new AnimationWrapper.EndResult(AnimationWrapper.EndType.END, null);
      AnimationWrapper.EndType type;
      AnimationWrapper next;

      public EndResult(AnimationWrapper.EndType type) {
         this(type, null);
      }

      public EndResult(AnimationWrapper.EndType type, @Nullable AnimationWrapper next) {
         this.type = type;
         this.next = next;
      }
   }

   public static enum EndType {
      END,
      REPEAT,
      REPEAT_REVERSE,
      START_NEW,
      STAY;
   }
}
