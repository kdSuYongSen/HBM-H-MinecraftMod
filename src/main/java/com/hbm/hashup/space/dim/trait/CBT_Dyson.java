// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/trait/CBT_Dyson.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.trait;

import com.hbm.hashup.space.dim.CelestialBody;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.Map.Entry;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class CBT_Dyson extends CelestialBodyTrait {
   private HashMap<Integer, CBT_Dyson.Swarm> swarms = new HashMap<>();

   public static void launch(World world, int id) {
      launch(world, id, 1);
   }

   public static void launch(World world, int id, int amount) {
      CelestialBody star = CelestialBody.getStar(world);
      CBT_Dyson dyson = star.getTrait(CBT_Dyson.class);
      if (dyson == null) {
         dyson = new CBT_Dyson();
      }

      CBT_Dyson.Swarm swarm = dyson.swarms.get(id);
      if (swarm == null) {
         swarm = new CBT_Dyson.Swarm(0);
         dyson.swarms.put(id, swarm);
      }

      swarm.members += amount;
      star.modifyTraits(dyson);
   }

   public static int count(World world, int id) {
      CelestialBody star = CelestialBody.getStar(world);
      CBT_Dyson dyson = star.getTrait(CBT_Dyson.class);
      if (dyson == null) {
         return 0;
      } else {
         CBT_Dyson.Swarm swarm = dyson.swarms.get(id);
         return swarm == null ? 0 : swarm.members;
      }
   }

   public static int consumers(World world, int id) {
      CelestialBody star = CelestialBody.getStar(world);
      CBT_Dyson dyson = star.getTrait(CBT_Dyson.class);
      if (dyson == null) {
         return 0;
      } else {
         CBT_Dyson.Swarm swarm = dyson.swarms.get(id);
         if (swarm == null) {
            return 0;
         } else {
            swarm.addedConsumers++;
            return swarm.consumers;
         }
      }
   }

   public int size() {
      int size = 0;

      for (CBT_Dyson.Swarm swarm : this.swarms.values()) {
         size += swarm.members;
      }

      return size;
   }

   public void attenuate() {
      for (CBT_Dyson.Swarm swarm : this.swarms.values()) {
         swarm.consumers = swarm.addedConsumers;
         swarm.addedConsumers = 0;
         if (swarm.members > 0) {
            double decayChance = this.size() / 102400.0;
            if (Math.random() < decayChance) {
               swarm.members--;
            }
         }
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      int[] swarmData = new int[this.swarms.size() * 2];
      int i = 0;

      for (Entry<Integer, CBT_Dyson.Swarm> entry : this.swarms.entrySet()) {
         swarmData[i] = entry.getKey();
         swarmData[i + 1] = entry.getValue().members;
         i += 2;
      }

      nbt.setIntArray("swarm", swarmData);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      int[] swarmData = nbt.getIntArray("swarm");
      this.swarms = new HashMap<>();

      for (int i = 0; i < swarmData.length; i += 2) {
         this.swarms.put(swarmData[i], new CBT_Dyson.Swarm(swarmData[i + 1]));
      }
   }

   @Override
   public void writeToBytes(ByteBuf buf) {
      buf.writeInt(this.swarms.size() * 2);

      for (Entry<Integer, CBT_Dyson.Swarm> entry : this.swarms.entrySet()) {
         buf.writeShort(entry.getKey());
         buf.writeInt(entry.getValue().members);
      }
   }

   @Override
   public void readFromBytes(ByteBuf buf) {
      int count = buf.readInt();
      this.swarms = new HashMap<>();

      for (int i = 0; i < count; i += 2) {
         int id = buf.readShort();
         int members = buf.readInt();
         this.swarms.put(id, new CBT_Dyson.Swarm(members));
      }
   }

   private static class Swarm {
      int members;
      int consumers;
      private int addedConsumers;

      public Swarm(int members) {
         this.members = members;
      }
   }
}
