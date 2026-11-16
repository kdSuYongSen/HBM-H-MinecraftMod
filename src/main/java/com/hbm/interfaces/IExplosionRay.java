package com.hbm.interfaces;

public interface IExplosionRay {
   void cacheChunksTick(int var1);

   void destructionTick(int var1);

   void cancel();

   boolean isComplete();
}
