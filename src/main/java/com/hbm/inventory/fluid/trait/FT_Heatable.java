package com.hbm.inventory.fluid.trait;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.util.i18n.I18nUtil;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.util.EnumChatFormatting;

public class FT_Heatable extends FluidTrait {
   protected List<FT_Heatable.HeatingStep> steps = new ArrayList<>();
   protected HashMap<FT_Heatable.HeatingType, Double> efficiency = new HashMap<>();

   public FT_Heatable addStep(int heat, int req, FluidType type, int prod) {
      this.steps.add(new FT_Heatable.HeatingStep(req, heat, type, prod));
      return this;
   }

   public FT_Heatable setEff(FT_Heatable.HeatingType type, double eff) {
      this.efficiency.put(type, eff);
      return this;
   }

   public double getEfficiency(FT_Heatable.HeatingType type) {
      Double eff = this.efficiency.get(type);
      return eff != null ? eff : 0.0;
   }

   public FT_Heatable.HeatingStep getFirstStep() {
      return this.steps.get(0);
   }

   @Override
   public void addInfoHidden(List<String> info) {
      info.add(
         EnumChatFormatting.RED
            + I18nUtil.resolveKey("hbmfluid.trait.thermalCapacity")
            + ": "
            + this.getFirstStep().heatReq
            + " "
            + I18nUtil.resolveKey("hbmfluid.trait.perTU")
            + " "
            + this.getFirstStep().amountReq
            + "mB"
      );

      for (FT_Heatable.HeatingType type : FT_Heatable.HeatingType.values()) {
         double eff = this.getEfficiency(type);
         if (eff > 0.0) {
            info.add(
               EnumChatFormatting.YELLOW
                  + "["
                  + type.getLocalizedName()
                  + "] "
                  + EnumChatFormatting.AQUA
                  + I18nUtil.resolveKey("hbmfluid.trait.efficiency")
                  + ": "
                  + (int)(eff * 100.0)
                  + "%"
            );
         }
      }
   }

   @Override
   public void serializeJSON(JsonWriter writer) throws IOException {
      writer.name("steps").beginArray();

      for (FT_Heatable.HeatingStep step : this.steps) {
         writer.beginObject();
         writer.name("typeProduced").value(step.typeProduced.getName());
         writer.name("amountReq").value(step.amountReq);
         writer.name("amountProd").value(step.amountProduced);
         writer.name("heatReq").value(step.heatReq);
         writer.endObject();
      }

      writer.endArray();

      for (Entry<FT_Heatable.HeatingType, Double> entry : this.efficiency.entrySet()) {
         writer.name(entry.getKey().name()).value(entry.getValue());
      }
   }

   @Override
   public void deserializeJSON(JsonObject obj) {
      JsonArray steps = obj.get("steps").getAsJsonArray();

      for (int i = 0; i < steps.size(); i++) {
         JsonObject step = steps.get(i).getAsJsonObject();
         this.steps
            .add(
               new FT_Heatable.HeatingStep(
                  step.get("amountReq").getAsInt(),
                  step.get("heatReq").getAsInt(),
                  Fluids.fromName(step.get("typeProduced").getAsString()),
                  step.get("amountProd").getAsInt()
               )
            );
      }

      for (FT_Heatable.HeatingType type : FT_Heatable.HeatingType.values()) {
         if (obj.has(type.name())) {
            this.efficiency.put(type, obj.get(type.name()).getAsDouble());
         }
      }
   }

   public static class HeatingStep {
      public final int amountReq;
      public final int heatReq;
      public final FluidType typeProduced;
      public final int amountProduced;

      public HeatingStep(int req, int heat, FluidType type, int prod) {
         this.amountReq = req;
         this.heatReq = heat;
         this.typeProduced = type;
         this.amountProduced = prod;
      }
   }

   public static enum HeatingType {
      BOILER("boilable"),
      HEATEXCHANGER("heatable"),
      PWR("coolantPWR"),
      ICF("coolantICF"),
      PA("coolantPA");

      private String name;

      private HeatingType(String name) {
         this.name = name;
      }

      public String getLocalizedName() {
         return I18nUtil.resolveKey("hbmfluid.trait." + this.name);
      }
   }
}
