package com.hbm.handler;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.items.ModItems;
import com.hbm.items.armor.ItemModCladding;
import com.hbm.main.MainRegistry;
import com.hbm.potion.HbmPotion;
import com.hbm.util.Compat;
import com.hbm.util.ShadyUtil;
import com.hbm.util.Tuple;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class HazmatRegistry {
   public static List<Tuple.Pair<Item, Double>> external = new ArrayList<>();
   public static double helmet = 0.2;
   public static double chest = 0.4;
   public static double legs = 0.3;
   public static double boots = 0.1;
   private static HashMap<Item, Double> entries = new HashMap<>();
   public static final Gson gson = new Gson();

   public static void initDefault() {
      for (Tuple.Pair<Item, Double> pair : external) {
         registerHazmat(pair.getKey(), pair.getValue());
      }

      double iron = 0.0225;
      double gold = 0.0225;
      double steel = 0.045;
      double titanium = 0.045;
      double alloy = 0.07;
      double cobalt = 0.125;
      double hazYellow = 0.6;
      double hazRed = 1.0;
      double hazGray = 2.0;
      double paa = 1.7;
      double liquidator = 2.4;
      double security = 0.825;
      double star = 1.0;
      double cmb = 1.3;
      double schrab = 3.0;
      double euph = 10.0;
      registerHazmat(ModItems.hazmat_helmet, hazYellow * helmet);
      registerHazmat(ModItems.hazmat_plate, hazYellow * chest);
      registerHazmat(ModItems.hazmat_legs, hazYellow * legs);
      registerHazmat(ModItems.hazmat_boots, hazYellow * boots);
      registerHazmat(ModItems.hazmat_helmet_red, hazRed * helmet);
      registerHazmat(ModItems.hazmat_plate_red, hazRed * chest);
      registerHazmat(ModItems.hazmat_legs_red, hazRed * legs);
      registerHazmat(ModItems.hazmat_boots_red, hazRed * boots);
      registerHazmat(ModItems.hazmat_helmet_grey, hazGray * helmet);
      registerHazmat(ModItems.hazmat_plate_grey, hazGray * chest);
      registerHazmat(ModItems.hazmat_legs_grey, hazGray * legs);
      registerHazmat(ModItems.hazmat_boots_grey, hazGray * boots);
      registerHazmat(ModItems.liquidator_helmet, liquidator * helmet);
      registerHazmat(ModItems.liquidator_plate, liquidator * chest);
      registerHazmat(ModItems.liquidator_legs, liquidator * legs);
      registerHazmat(ModItems.liquidator_boots, liquidator * boots);
      registerHazmat(ModItems.paa_plate, paa * chest);
      registerHazmat(ModItems.paa_legs, paa * legs);
      registerHazmat(ModItems.paa_boots, paa * boots);
      registerHazmat(ModItems.hazmat_paa_helmet, paa * helmet);
      registerHazmat(ModItems.hazmat_paa_plate, paa * chest);
      registerHazmat(ModItems.hazmat_paa_legs, paa * legs);
      registerHazmat(ModItems.hazmat_paa_boots, paa * boots);
      registerHazmat(ModItems.security_helmet, security * helmet);
      registerHazmat(ModItems.security_plate, security * chest);
      registerHazmat(ModItems.security_legs, security * legs);
      registerHazmat(ModItems.security_boots, security * boots);
      registerHazmat(ModItems.starmetal_helmet, star * helmet);
      registerHazmat(ModItems.starmetal_plate, star * chest);
      registerHazmat(ModItems.starmetal_legs, star * legs);
      registerHazmat(ModItems.starmetal_boots, star * boots);
      registerHazmat(ModItems.jackt, 0.1);
      registerHazmat(ModItems.jackt2, 0.1);
      registerHazmat(ModItems.gas_mask, 0.07);
      registerHazmat(ModItems.gas_mask_m65, 0.095);
      registerHazmat(ModItems.steel_helmet, steel * helmet);
      registerHazmat(ModItems.steel_plate, steel * chest);
      registerHazmat(ModItems.steel_legs, steel * legs);
      registerHazmat(ModItems.steel_boots, steel * boots);
      registerHazmat(ModItems.titanium_helmet, titanium * helmet);
      registerHazmat(ModItems.titanium_plate, titanium * chest);
      registerHazmat(ModItems.titanium_legs, titanium * legs);
      registerHazmat(ModItems.titanium_boots, titanium * boots);
      registerHazmat(ModItems.cobalt_helmet, cobalt * helmet);
      registerHazmat(ModItems.cobalt_plate, cobalt * chest);
      registerHazmat(ModItems.cobalt_legs, cobalt * legs);
      registerHazmat(ModItems.cobalt_boots, cobalt * boots);
      registerHazmat(Items.iron_helmet, iron * helmet);
      registerHazmat(Items.iron_chestplate, iron * chest);
      registerHazmat(Items.iron_leggings, iron * legs);
      registerHazmat(Items.iron_boots, iron * boots);
      registerHazmat(Items.golden_helmet, gold * helmet);
      registerHazmat(Items.golden_chestplate, gold * chest);
      registerHazmat(Items.golden_leggings, gold * legs);
      registerHazmat(Items.golden_boots, gold * boots);
      registerHazmat(ModItems.alloy_helmet, alloy * helmet);
      registerHazmat(ModItems.alloy_plate, alloy * chest);
      registerHazmat(ModItems.alloy_legs, alloy * legs);
      registerHazmat(ModItems.alloy_boots, alloy * boots);
      registerHazmat(ModItems.cmb_helmet, cmb * helmet);
      registerHazmat(ModItems.cmb_plate, cmb * chest);
      registerHazmat(ModItems.cmb_legs, cmb * legs);
      registerHazmat(ModItems.cmb_boots, cmb * boots);
      registerHazmat(ModItems.schrabidium_helmet, schrab * helmet);
      registerHazmat(ModItems.schrabidium_plate, schrab * chest);
      registerHazmat(ModItems.schrabidium_legs, schrab * legs);
      registerHazmat(ModItems.schrabidium_boots, schrab * boots);
      registerHazmat(ModItems.euphemium_helmet, euph * helmet);
      registerHazmat(ModItems.euphemium_plate, euph * chest);
      registerHazmat(ModItems.euphemium_legs, euph * legs);
      registerHazmat(ModItems.euphemium_boots, euph * boots);
      Compat.registerCompatHazmat();
   }

   public static void registerHazmat(Item item, double resistance) {
      entries.put(item, resistance);
   }

   public static double getResistance(ItemStack stack) {
      if (stack == null) {
         return 0.0;
      } else {
         double cladding = getCladding(stack);
         Double f = entries.get(stack.getItem());
         return f != null ? f + cladding : cladding;
      }
   }

   public static double getCladding(ItemStack stack) {
      if (stack.hasTagCompound() && stack.stackTagCompound.getFloat("hfr_cladding") > 0.0F) {
         return stack.stackTagCompound.getFloat("hfr_cladding");
      } else {
         if (ArmorModHandler.hasMods(stack)) {
            ItemStack[] mods = ArmorModHandler.pryMods(stack);
            ItemStack cladding = mods[5];
            if (cladding != null && cladding.getItem() instanceof ItemModCladding) {
               return ((ItemModCladding)cladding.getItem()).rad;
            }
         }

         return 0.0;
      }
   }

   public static float getResistance(EntityPlayer player) {
      float res = 0.0F;
      if (player.getUniqueID().toString().equals(ShadyUtil.Pu_238)) {
         res += 0.4F;
      }

      for (int i = 0; i < 4; i++) {
         res = (float)(res + getResistance(player.inventory.armorInventory[i]));
      }

      if (player.isPotionActive(HbmPotion.radx)) {
         res += 0.2F;
      }

      return res;
   }

   public static void registerHazmats() {
      File folder = MainRegistry.configHbmDir;
      File config = new File(folder.getAbsolutePath() + File.separatorChar + "hbmRadResist.json");
      File template = new File(folder.getAbsolutePath() + File.separatorChar + "_hbmRadResist.json");
      initDefault();
      if (!config.exists()) {
         writeDefault(template);
      } else {
         HashMap<Item, Double> conf = readConfig(config);
         if (conf != null) {
            entries.clear();
            entries.putAll(conf);
         }
      }
   }

   private static void writeDefault(File file) {
      try {
         JsonWriter writer = new JsonWriter(new FileWriter(file));
         writer.setIndent("  ");
         writer.beginObject();
         writer.name("comment").value("Template file, remove the underscore ('_') from the name to enable the config.");
         writer.name("entries").beginArray();

         for (Entry<Item, Double> entry : entries.entrySet()) {
            writer.beginObject();
            writer.name("item").value(Item.itemRegistry.getNameForObject(entry.getKey()));
            writer.name("resistance").value(entry.getValue());
            writer.endObject();
         }

         writer.endArray();
         writer.endObject();
         writer.close();
      } catch (IOException var4) {
         var4.printStackTrace();
      }
   }

   private static HashMap<Item, Double> readConfig(File config) {
      try {
         JsonObject json = (JsonObject)gson.fromJson(new FileReader(config), JsonObject.class);
         JsonArray array = json.get("entries").getAsJsonArray();
         HashMap<Item, Double> conf = new HashMap<>();

         for (JsonElement element : array) {
            JsonObject object = (JsonObject)element;

            try {
               String name = object.get("item").getAsString();
               Item item = (Item)Item.itemRegistry.getObject(name);
               double resistance = object.get("resistance").getAsDouble();
               if (item != null) {
                  conf.put(item, resistance);
               } else {
                  MainRegistry.logger.error("Tried loading unknown item " + name + " for hazmat entry.");
               }
            } catch (Exception var11) {
               MainRegistry.logger.error("Encountered " + var11 + " trying to read hazmat entry " + element.toString());
            }
         }

         return conf;
      } catch (Exception var12) {
         var12.printStackTrace();
         return null;
      }
   }
}
