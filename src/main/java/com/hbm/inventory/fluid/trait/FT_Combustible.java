package com.hbm.inventory.fluid.trait;

import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.util.BobMathUtil;
import com.hbm.util.i18n.I18nUtil;
import java.io.IOException;
import java.util.List;
import net.minecraft.util.EnumChatFormatting;

public class FT_Combustible extends FluidTrait {
   protected FT_Combustible.FuelGrade fuelGrade;
   protected long combustionEnergy;

   public FT_Combustible() {
   }

   public FT_Combustible(FT_Combustible.FuelGrade grade, long energy) {
      this.fuelGrade = grade;
      this.combustionEnergy = energy;
   }

   @Override
   public void addInfo(List<String> info) {
      super.addInfo(info);
      info.add(EnumChatFormatting.GOLD + "[" + I18nUtil.resolveKey("hbmfluid.trait.combustible") + "]");
      if (this.combustionEnergy > 0L) {
         info.add(
            EnumChatFormatting.GOLD
               + I18nUtil.resolveKey("hbmfluid.trait.provides")
               + " "
               + EnumChatFormatting.RED
               + ""
               + BobMathUtil.getShortNumber(this.combustionEnergy)
               + "HE "
               + EnumChatFormatting.GOLD
               + I18nUtil.resolveKey("hbmfluid.trait.perBucket")
         );
         info.add(EnumChatFormatting.GOLD + I18nUtil.resolveKey("hbmfluid.trait.fuelGrade") + ": " + EnumChatFormatting.RED + this.fuelGrade.getLocalizedName());
      }
   }

   public long getCombustionEnergy() {
      return this.combustionEnergy;
   }

   public FT_Combustible.FuelGrade getGrade() {
      return this.fuelGrade;
   }

   @Override
   public void serializeJSON(JsonWriter writer) throws IOException {
      writer.name("energy").value(this.combustionEnergy);
      writer.name("grade").value(this.fuelGrade.name());
   }

   @Override
   public void deserializeJSON(JsonObject obj) {
      this.combustionEnergy = obj.get("energy").getAsLong();
      this.fuelGrade = FT_Combustible.FuelGrade.valueOf(obj.get("grade").getAsString());
   }

   public static enum FuelGrade {
      LOW("low"),
      MEDIUM("medium"),
      HIGH("high"),
      AERO("aviation"),
      GAS("gaseous");

      private String grade;

      private FuelGrade(String grade) {
         this.grade = grade;
      }

      public String getLocalizedName() {
         return I18nUtil.resolveKey("hbmfluid.trait.fuel." + this.grade);
      }
   }
}
