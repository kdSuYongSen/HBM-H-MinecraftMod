package com.hbm.inventory.fluid.trait;

import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.util.i18n.I18nUtil;
import java.io.IOException;
import java.util.List;
import net.minecraft.util.EnumChatFormatting;

public class FT_PWRModerator extends FluidTrait {
   private double multiplier;

   public FT_PWRModerator() {
   }

   public FT_PWRModerator(double mulitplier) {
      this.multiplier = mulitplier;
   }

   public double getMultiplier() {
      return this.multiplier;
   }

   @Override
   public void addInfo(List<String> info) {
      info.add(EnumChatFormatting.BLUE + "[" + I18nUtil.resolveKey("hbmfluid.trait.pwrFluxMultiplier") + "]");
   }

   @Override
   public void addInfoHidden(List<String> info) {
      int mult = (int)(this.multiplier * 100.0 - 100.0);
      info.add(EnumChatFormatting.BLUE + I18nUtil.resolveKey("hbmfluid.trait.pwrFluxCore") + " " + (mult >= 0 ? "+" : "") + mult + "%");
   }

   @Override
   public void serializeJSON(JsonWriter writer) throws IOException {
      writer.name("multiplier").value(this.multiplier);
   }

   @Override
   public void deserializeJSON(JsonObject obj) {
      this.multiplier = obj.get("multiplier").getAsDouble();
   }
}
