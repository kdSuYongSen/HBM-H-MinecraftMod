package com.hbm.inventory.fluid.trait;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.util.ArmorRegistry;
import com.hbm.util.ArmorUtil;
import com.hbm.util.i18n.I18nUtil;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.util.StringUtils;

public class FT_Toxin extends FluidTrait {
   public List<FT_Toxin.ToxinEntry> entries = new ArrayList<>();

   public FT_Toxin addEntry(FT_Toxin.ToxinEntry entry) {
      this.entries.add(entry);
      return this;
   }

   @Override
   public void addInfoHidden(List<String> info) {
      info.add(EnumChatFormatting.LIGHT_PURPLE + "[" + I18nUtil.resolveKey("hbmfluid.trait.toxin") + "]");

      for (FT_Toxin.ToxinEntry entry : this.entries) {
         entry.addInfo(info);
      }
   }

   public void affect(EntityLivingBase entity, double intensity) {
      for (FT_Toxin.ToxinEntry entry : this.entries) {
         entry.poison(entity, intensity);
      }
   }

   @Override
   public void serializeJSON(JsonWriter writer) throws IOException {
      writer.name("entries").beginArray();

      for (FT_Toxin.ToxinEntry entry : this.entries) {
         writer.beginObject();
         if (entry instanceof FT_Toxin.ToxinDirectDamage) {
            FT_Toxin.ToxinDirectDamage e = (FT_Toxin.ToxinDirectDamage)entry;
            writer.name("type").value("directdamage");
            writer.name("amount").value(e.amount);
            writer.name("source").value(e.damage.damageType);
            writer.name("delay").value(e.delay);
            writer.name("hazmat").value(e.fullBody);
            writer.name("masktype").value(e.clazz.name());
         }

         if (entry instanceof FT_Toxin.ToxinEffects) {
            FT_Toxin.ToxinEffects e = (FT_Toxin.ToxinEffects)entry;
            writer.name("type").value("effects");
            writer.name("effects").beginArray();
            writer.setIndent("");

            for (PotionEffect effect : e.effects) {
               writer.beginArray();
               writer.value(effect.getPotionID()).value(effect.getDuration()).value(effect.getAmplifier()).value(effect.getIsAmbient());
               writer.endArray();
            }

            writer.endArray();
            writer.setIndent("  ");
            writer.name("hazmat").value(e.fullBody);
            writer.name("masktype").value(e.clazz.name());
         }

         writer.endObject();
      }

      writer.endArray();
   }

   @Override
   public void deserializeJSON(JsonObject obj) {
      JsonArray array = obj.get("entries").getAsJsonArray();

      for (int i = 0; i < array.size(); i++) {
         JsonObject entry = array.get(i).getAsJsonObject();
         String name = entry.get("type").getAsString();
         if (name.equals("directdamage")) {
            FT_Toxin.ToxinDirectDamage e = new FT_Toxin.ToxinDirectDamage(
               new DamageSource(entry.get("source").getAsString()),
               entry.get("amount").getAsFloat(),
               entry.get("delay").getAsInt(),
               ArmorRegistry.HazardClass.valueOf(entry.get("masktype").getAsString()),
               entry.get("hazmat").getAsBoolean()
            );
            this.entries.add(e);
         }

         if (name.equals("effects")) {
            FT_Toxin.ToxinEffects e = new FT_Toxin.ToxinEffects(
               ArmorRegistry.HazardClass.valueOf(entry.get("masktype").getAsString()), entry.get("hazmat").getAsBoolean()
            );
            JsonArray effects = entry.get("effects").getAsJsonArray();

            for (int j = 0; j < effects.size(); j++) {
               JsonArray effect = effects.get(j).getAsJsonArray();
               PotionEffect potion = new PotionEffect(
                  effect.get(0).getAsInt(), effect.get(1).getAsInt(), effect.get(2).getAsInt(), effect.get(3).getAsBoolean()
               );
               e.effects.add(potion);
            }

            this.entries.add(e);
         }
      }
   }

   public static class ToxinDirectDamage extends FT_Toxin.ToxinEntry {
      public DamageSource damage;
      public float amount;
      public int delay;

      public ToxinDirectDamage(DamageSource damage, float amount, int delay, ArmorRegistry.HazardClass clazz, boolean fullBody) {
         super(clazz, fullBody);
         this.damage = damage;
         this.amount = amount;
         this.delay = delay;
      }

      @Override
      public void poison(EntityLivingBase entity, double intensity) {
         if (!this.isProtected(entity)) {
            if (this.delay == 0 || entity.worldObj.getTotalWorldTime() % this.delay == 0L) {
               entity.attackEntityFrom(this.damage, (float)(this.amount * intensity));
            }
         }
      }

      @Override
      public void addInfo(List<String> info) {
         info.add(
            EnumChatFormatting.YELLOW
               + "- "
               + I18nUtil.resolveKey(this.clazz.lang)
               + (this.fullBody ? EnumChatFormatting.RED + " (" + I18nUtil.resolveKey("hbmfluid.trait.hazmat") + ")" : "")
               + ": "
               + EnumChatFormatting.YELLOW
               + String.format(Locale.US, "%,.1f", this.amount * 20.0F / this.delay)
               + " "
               + I18nUtil.resolveKey("hbmfluid.trait.perDamage")
         );
      }
   }

   public static class ToxinEffects extends FT_Toxin.ToxinEntry {
      public List<PotionEffect> effects = new ArrayList<>();

      public ToxinEffects(ArmorRegistry.HazardClass clazz, boolean fullBody) {
         super(clazz, fullBody);
      }

      public FT_Toxin.ToxinEffects add(PotionEffect... effs) {
         for (PotionEffect eff : effs) {
            this.effects.add(eff);
         }

         return this;
      }

      @Override
      public void poison(EntityLivingBase entity, double intensity) {
         if (!this.isProtected(entity)) {
            for (PotionEffect eff : this.effects) {
               entity.addPotionEffect(new PotionEffect(eff.getPotionID(), (int)(eff.getDuration() * intensity), eff.getAmplifier()));
            }
         }
      }

      @Override
      public void addInfo(List<String> info) {
         info.add(
            EnumChatFormatting.YELLOW
               + "- "
               + I18nUtil.resolveKey(this.clazz.lang)
               + (this.fullBody ? EnumChatFormatting.RED + " (" + I18nUtil.resolveKey("hbmfluid.trait.hazmat") + ")" + EnumChatFormatting.YELLOW : "")
               + ":"
         );

         for (PotionEffect eff : this.effects) {
            info.add(
               EnumChatFormatting.YELLOW
                  + "   - "
                  + I18nUtil.resolveKey(eff.getEffectName())
                  + (eff.getAmplifier() > 0 ? " " + StatCollector.translateToLocal("potion.potency." + eff.getAmplifier()).trim() : "")
                  + " "
                  + StringUtils.ticksToElapsedTime(eff.getDuration())
            );
         }
      }
   }

   public abstract static class ToxinEntry {
      public ArmorRegistry.HazardClass clazz;
      public boolean fullBody = false;

      public ToxinEntry(ArmorRegistry.HazardClass clazz, boolean fullBody) {
         this.clazz = clazz;
         this.fullBody = fullBody;
      }

      public boolean isProtected(EntityLivingBase entity) {
         boolean hasMask = this.clazz == null;
         boolean hasSuit = !this.fullBody;
         if (this.clazz != null && ArmorRegistry.hasAllProtection(entity, 3, this.clazz)) {
            ArmorUtil.damageGasMaskFilter(entity, 1);
            hasMask = true;
         }

         if (this.fullBody && ArmorUtil.checkForHazmat(entity)) {
            hasSuit = true;
         }

         return hasMask && hasSuit;
      }

      public abstract void poison(EntityLivingBase var1, double var2);

      public abstract void addInfo(List<String> var1);
   }
}
