package com.hbm.inventory.fluid.trait;

import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.util.i18n.I18nUtil;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map.Entry;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class FT_Polluting extends FluidTrait {
   public HashMap<PollutionHandler.PollutionType, Float> releaseMap = new HashMap<>();
   public HashMap<PollutionHandler.PollutionType, Float> burnMap = new HashMap<>();

   public FT_Polluting release(PollutionHandler.PollutionType type, float amount) {
      this.releaseMap.put(type, amount);
      return this;
   }

   public FT_Polluting burn(PollutionHandler.PollutionType type, float amount) {
      this.burnMap.put(type, amount);
      return this;
   }

   @Override
   public void addInfo(List<String> info) {
      info.add(EnumChatFormatting.GOLD + "[" + I18nUtil.resolveKey("hbmfluid.trait.polluting") + "]");
   }

   @Override
   public void addInfoHidden(List<String> info) {
      if (!this.releaseMap.isEmpty()) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("hbmfluid.trait.spilled") + ":");

         for (Entry<PollutionHandler.PollutionType, Float> entry : this.releaseMap.entrySet()) {
            info.add(
               EnumChatFormatting.GREEN
                  + " - "
                  + entry.getValue()
                  + " "
                  + StatCollector.translateToLocal("pollution.trait." + entry.getKey().name().toLowerCase(Locale.US))
                  + " "
                  + I18nUtil.resolveKey("hbmfluid.trait.perMB")
            );
         }
      }

      if (!this.burnMap.isEmpty()) {
         info.add(EnumChatFormatting.RED + I18nUtil.resolveKey("hbmfluid.trait.burned") + ":");

         for (Entry<PollutionHandler.PollutionType, Float> entry : this.burnMap.entrySet()) {
            info.add(
               EnumChatFormatting.RED
                  + " - "
                  + entry.getValue()
                  + " "
                  + StatCollector.translateToLocal("pollution.trait." + entry.getKey().name().toLowerCase(Locale.US))
                  + " "
                  + I18nUtil.resolveKey("hbmfluid.trait.perMB")
            );
         }
      }
   }

   @Override
   public void onFluidRelease(World world, int x, int y, int z, FluidTank tank, int overflowAmount, FluidTrait.FluidReleaseType type) {
      if (type == FluidTrait.FluidReleaseType.SPILL) {
         for (Entry<PollutionHandler.PollutionType, Float> entry : this.releaseMap.entrySet()) {
            PollutionHandler.incrementPollution(world, x, y, z, entry.getKey(), entry.getValue() * overflowAmount);
         }
      }

      if (type == FluidTrait.FluidReleaseType.BURN) {
         for (Entry<PollutionHandler.PollutionType, Float> entry : this.burnMap.entrySet()) {
            PollutionHandler.incrementPollution(world, x, y, z, entry.getKey(), entry.getValue() * overflowAmount);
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
}
