// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/trait/CelestialBodyTrait.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.trait;

import com.google.common.collect.HashBiMap;
import com.hbm.hashup.space.dim.CelestialBody;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.NBTTagCompound;

public abstract class CelestialBodyTrait {
   public static CelestialBodyTrait.CBT_BATTLEFIELD BATTLE = new CelestialBodyTrait.CBT_BATTLEFIELD();
   public static CelestialBodyTrait.CBT_COMPROMISED COMP = new CelestialBodyTrait.CBT_COMPROMISED();
   public static List<Class<? extends CelestialBodyTrait>> traitList = new ArrayList<>();
   public static HashBiMap<String, Class<? extends CelestialBodyTrait>> traitMap = HashBiMap.create();

   private static void registerTrait(String name, Class<? extends CelestialBodyTrait> clazz) {
      traitList.add(clazz);
      traitMap.put(name, clazz);
   }

   public void readFromNBT(NBTTagCompound nbt) {
   }

   public void writeToNBT(NBTTagCompound nbt) {
   }

   public void readFromBytes(ByteBuf buf) {
   }

   public void writeToBytes(ByteBuf buf) {
   }

   public void update(boolean isremote, CelestialBody body) {
   }

   static {
      registerTrait("atmosphere", CBT_Atmosphere.class);
      registerTrait("temperature", CBT_Temperature.class);
      registerTrait("bees", CBT_Bees.class);
      registerTrait("war", CBT_War.class);
      registerTrait("destroyed", CBT_Destroyed.class);
      registerTrait("water", CBT_Water.class);
      registerTrait("battle", CelestialBodyTrait.CBT_BATTLEFIELD.class);
      registerTrait("infected", CelestialBodyTrait.CBT_COMPROMISED.class);
      registerTrait("dyson", CBT_Dyson.class);
      registerTrait("impact", CBT_Impact.class);
      registerTrait("lights", CBT_Lights.class);
      registerTrait("invasion", CBT_Invasion.class);
   }

   public static class CBT_BATTLEFIELD extends CelestialBodyTrait {
   }

   public static class CBT_COMPROMISED extends CelestialBodyTrait {
   }
}
