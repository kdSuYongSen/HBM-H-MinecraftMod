package com.hbm.animloader;

public class AnimationController {
   protected AnimationWrapper activeAnim = AnimationWrapper.EMPTY;

   public void setAnim(AnimationWrapper w) {
      this.activeAnim = w;
   }

   public void stopAnim() {
      this.activeAnim = AnimationWrapper.EMPTY;
   }

   public AnimationWrapper getAnim() {
      return this.activeAnim;
   }
}
