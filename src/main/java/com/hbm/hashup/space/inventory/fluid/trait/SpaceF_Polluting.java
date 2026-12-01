// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/fluid/trait/FT_Polluting.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.fluid.trait;

import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.tank.FluidTank;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import com.hbm.inventory.fluid.trait.FluidTrait;

public class SpaceF_Polluting extends FluidTrait {
   public HashMap<PollutionHandler.PollutionType, Float> releaseMap = new HashMap<>();
   public HashMap<PollutionHandler.PollutionType, Float> burnMap = new HashMap<>();

   public SpaceF_Polluting release(PollutionHandler.PollutionType type, float amount) {
      this.releaseMap.put(type, amount);
      return this;
   }

   public SpaceF_Polluting burn(PollutionHandler.PollutionType type, float amount) {
      this.burnMap.put(type, amount);
      return this;
   }

   @Override
   public void addInfo(List<String> info) {
      info.add(EnumChatFormatting.GOLD + "[Polluting]");
   }

   @Override
   public void addInfoHidden(List<String> info) {
      if (!this.releaseMap.isEmpty()) {
         info.add(EnumChatFormatting.GREEN + "When spilled:");

         for (Entry<PollutionHandler.PollutionType, Float> entry : this.releaseMap.entrySet()) {
            info.add(EnumChatFormatting.GREEN + " - " + entry.getValue() + " " + entry.getKey() + " per mB");
         }
      }

      if (!this.burnMap.isEmpty()) {
         info.add(EnumChatFormatting.RED + "When burned:");

         for (Entry<PollutionHandler.PollutionType, Float> entry : this.burnMap.entrySet()) {
            info.add(EnumChatFormatting.RED + " - " + entry.getValue() + " " + entry.getKey() + " per mB");
         }
      }
   }

   @Override
   public void onFluidRelease(World world, int x, int y, int z, FluidTank tank, int overflowAmount, FluidTrait.FluidReleaseType type) {
      if (type == FluidTrait.FluidReleaseType.SPILL) {
         for (Entry<PollutionHandler.PollutionType, Float> entry : this.releaseMap.entrySet()) {
            PollutionHandler.incrementPollution(world, x, y, z, entry.getKey(), entry.getValue());
         }
      }

      if (type == FluidTrait.FluidReleaseType.BURN) {
         for (Entry<PollutionHandler.PollutionType, Float> entry : this.burnMap.entrySet()) {
            PollutionHandler.incrementPollution(world, x, y, z, entry.getKey(), entry.getValue());
         }
      }
   }

   @Override
   public void serializeJSON(JsonWriter writer) throws IOException {
      writer.name("release").beginObject();

      for (Entry<PollutionHandler.PollutionType, Float> entry : this.releaseMap.entrySet()) {
         writer.name(entry.getKey().name()).value(entry.getValue());
      }

      writer.endObject();
      writer.name("burn").beginObject();

      for (Entry<PollutionHandler.PollutionType, Float> entry : this.burnMap.entrySet()) {
         writer.name(entry.getKey().name()).value(entry.getValue());
      }

      writer.endObject();
   }

   @Override
   public void deserializeJSON(JsonObject obj) {
      if (obj.has("release")) {
         JsonObject release = obj.get("release").getAsJsonObject();

         for (PollutionHandler.PollutionType type : PollutionHandler.PollutionType.values()) {
            if (release.has(type.name())) {
               this.releaseMap.put(type, release.get(type.name()).getAsFloat());
            }
         }
      }

      if (obj.has("burn")) {
         JsonObject release = obj.get("burn").getAsJsonObject();

         for (PollutionHandler.PollutionType typex : PollutionHandler.PollutionType.values()) {
            if (release.has(typex.name())) {
               this.burnMap.put(typex, release.get(typex.name()).getAsFloat());
            }
         }
      }
   }

   public static void pollute(World world, int x, int y, int z, FluidType type, FluidTrait.FluidReleaseType release, float mB) {
      SpaceF_Polluting trait = type.getTrait(SpaceF_Polluting.class);
      if (trait != null) {
         if (release != FluidTrait.FluidReleaseType.VOID) {
            HashMap<PollutionHandler.PollutionType, Float> map = release == FluidTrait.FluidReleaseType.BURN ? trait.burnMap : trait.releaseMap;

            for (Entry<PollutionHandler.PollutionType, Float> entry : map.entrySet()) {
               PollutionHandler.incrementPollution(world, x, y, z, entry.getKey(), entry.getValue() * mB);
            }
         }
      }
   }
}
