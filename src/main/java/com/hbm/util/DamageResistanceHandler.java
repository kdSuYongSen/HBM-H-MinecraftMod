package com.hbm.util;

import api.hbm.entity.IResistanceProvider;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.entity.mob.EntityCreeperNuclear;
import com.hbm.items.ModItems;
import com.hbm.items.armor.ArmorFSBPowered;
import com.hbm.lib.ModDamageSource;
import com.hbm.main.MainRegistry;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map.Entry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

public class DamageResistanceHandler {
   public static float currentPDT = 0.0F;
   public static float currentPDR = 0.0F;
   public static final String CATEGORY_EXPLOSION = "EXPL";
   public static final String CATEGORY_FIRE = "FIRE";
   public static final String CATEGORY_PHYSICAL = "PHYS";
   public static final String CATEGORY_ENERGY = "EN";
   public static final Gson gson = new Gson();
   public static HashMap<Item, DamageResistanceHandler.ResistanceStats> itemStats = new HashMap<>();
   public static HashMap<Tuple.Quartet<Item, Item, Item, Item>, DamageResistanceHandler.ResistanceStats> setStats = new HashMap<>();
   public static HashMap<Class<? extends Entity>, DamageResistanceHandler.ResistanceStats> entityStats = new HashMap<>();
   public static HashMap<Item, List<Tuple.Quartet<Item, Item, Item, Item>>> itemInfoSet = new HashMap<>();

   public static void init() {
      File folder = MainRegistry.configHbmDir;
      File config = new File(folder.getAbsolutePath() + File.separatorChar + "hbmArmor.json");
      File template = new File(folder.getAbsolutePath() + File.separatorChar + "_hbmArmor.json");
      clearSystem();
      if (!config.exists()) {
         initDefaults();
         writeDefault(template);
      } else {
         readConfig(config);
      }
   }

   private static void clearSystem() {
      itemStats.clear();
      setStats.clear();
      entityStats.clear();
      itemInfoSet.clear();
   }

   private static void writeDefault(File file) {
      MainRegistry.logger.info("No armor file found, registering defaults for " + file.getName());

      try {
         JsonWriter writer = new JsonWriter(new FileWriter(file));
         writer.setIndent("  ");
         writer.beginObject();
         writer.name("comment").value("Template file, remove the underscore ('_') from the name to enable the config.");
         serialize(writer);
         writer.endObject();
         writer.close();
      } catch (IOException var2) {
         var2.printStackTrace();
      }
   }

   private static void readConfig(File file) {
      MainRegistry.logger.info("Reading armor file " + file.getName());

      try {
         JsonObject json = (JsonObject)gson.fromJson(new FileReader(file), JsonObject.class);
         deserialize(json);
      } catch (FileNotFoundException var2) {
         clearSystem();
         initDefaults();
         var2.printStackTrace();
      }
   }

   public static void initDefaults() {
      entityStats.put(EntityCreeper.class, new DamageResistanceHandler.ResistanceStats().addCategory("EXPL", 2.0F, 0.25F));
      entityStats.put(EntityCreeperNuclear.class, new DamageResistanceHandler.ResistanceStats().addCategory("EXPL", 5.0F, 0.35F));
      itemStats.put(ModItems.jackt, new DamageResistanceHandler.ResistanceStats().addCategory("PHYS", 1.0F, 0.2F));
      itemStats.put(ModItems.jackt2, new DamageResistanceHandler.ResistanceStats().addCategory("PHYS", 2.0F, 0.25F));
      registerSet(
         ModItems.steel_helmet,
         ModItems.steel_plate,
         ModItems.steel_legs,
         ModItems.steel_boots,
         new DamageResistanceHandler.ResistanceStats().addCategory("PHYS", 2.0F, 0.1F)
      );
      registerSet(
         ModItems.titanium_helmet,
         ModItems.titanium_plate,
         ModItems.titanium_legs,
         ModItems.titanium_boots,
         new DamageResistanceHandler.ResistanceStats().addCategory("PHYS", 3.0F, 0.1F)
      );
      registerSet(
         ModItems.alloy_helmet,
         ModItems.alloy_plate,
         ModItems.alloy_legs,
         ModItems.alloy_boots,
         new DamageResistanceHandler.ResistanceStats().addCategory("PHYS", 2.0F, 0.1F)
      );
      registerSet(
         ModItems.cobalt_helmet,
         ModItems.cobalt_plate,
         ModItems.cobalt_legs,
         ModItems.cobalt_boots,
         new DamageResistanceHandler.ResistanceStats().addCategory("PHYS", 2.0F, 0.1F)
      );
      registerSet(
         ModItems.starmetal_helmet,
         ModItems.starmetal_plate,
         ModItems.starmetal_legs,
         ModItems.starmetal_boots,
         new DamageResistanceHandler.ResistanceStats().addCategory("PHYS", 3.0F, 0.25F).setOther(1.0F, 0.1F)
      );
      registerSet(
         ModItems.zirconium_legs,
         ModItems.zirconium_legs,
         ModItems.zirconium_legs,
         ModItems.zirconium_legs,
         new DamageResistanceHandler.ResistanceStats().setOther(0.0F, 1.0F)
      );
      registerSet(ModItems.dnt_helmet, ModItems.dnt_plate, ModItems.dnt_legs, ModItems.dnt_boots, new DamageResistanceHandler.ResistanceStats());
      registerSet(
         ModItems.cmb_helmet,
         ModItems.cmb_plate,
         ModItems.cmb_legs,
         ModItems.cmb_boots,
         new DamageResistanceHandler.ResistanceStats().addCategory("PHYS", 5.0F, 0.5F).setOther(5.0F, 0.25F)
      );
      registerSet(
         ModItems.schrabidium_helmet,
         ModItems.schrabidium_plate,
         ModItems.schrabidium_legs,
         ModItems.schrabidium_boots,
         new DamageResistanceHandler.ResistanceStats().addCategory("PHYS", 10.0F, 0.65F).setOther(5.0F, 0.5F)
      );
      registerSet(ModItems.robes_helmet, ModItems.robes_plate, ModItems.robes_legs, ModItems.robes_boots, new DamageResistanceHandler.ResistanceStats());
      registerSet(
         ModItems.security_helmet,
         ModItems.security_plate,
         ModItems.security_legs,
         ModItems.security_boots,
         new DamageResistanceHandler.ResistanceStats().addCategory("PHYS", 5.0F, 0.5F).addCategory("EXPL", 2.0F, 0.25F)
      );
      registerSet(
         ModItems.steamsuit_helmet,
         ModItems.steamsuit_plate,
         ModItems.steamsuit_legs,
         ModItems.steamsuit_boots,
         new DamageResistanceHandler.ResistanceStats()
            .addCategory("PHYS", 2.0F, 0.15F)
            .addCategory("FIRE", 0.5F, 0.25F)
            .addExact(DamageSource.fall.damageType, 5.0F, 0.25F)
            .setOther(0.0F, 0.1F)
      );
      registerSet(
         ModItems.dieselsuit_helmet,
         ModItems.dieselsuit_plate,
         ModItems.dieselsuit_legs,
         ModItems.dieselsuit_boots,
         new DamageResistanceHandler.ResistanceStats()
            .addCategory("PHYS", 1.0F, 0.15F)
            .addCategory("FIRE", 0.5F, 0.5F)
            .addCategory("EXPL", 2.0F, 0.15F)
            .setOther(0.0F, 0.1F)
      );
      registerSet(
         ModItems.t51_helmet,
         ModItems.t51_plate,
         ModItems.t51_legs,
         ModItems.t51_boots,
         new DamageResistanceHandler.ResistanceStats()
            .addCategory("PHYS", 2.0F, 0.15F)
            .addCategory("FIRE", 0.5F, 0.35F)
            .addCategory("EXPL", 5.0F, 0.25F)
            .addExact(DamageSource.fall.damageType, 0.0F, 1.0F)
            .setOther(0.0F, 0.1F)
      );
      registerSet(
         ModItems.ajr_helmet,
         ModItems.ajr_plate,
         ModItems.ajr_legs,
         ModItems.ajr_boots,
         new DamageResistanceHandler.ResistanceStats()
            .addCategory("PHYS", 4.0F, 0.15F)
            .addCategory("FIRE", 0.5F, 0.35F)
            .addCategory("EXPL", 7.5F, 0.25F)
            .addExact(DamageSource.fall.damageType, 0.0F, 1.0F)
            .setOther(0.0F, 0.15F)
      );
      registerSet(
         ModItems.ajro_helmet,
         ModItems.ajro_plate,
         ModItems.ajro_legs,
         ModItems.ajro_boots,
         new DamageResistanceHandler.ResistanceStats()
            .addCategory("PHYS", 4.0F, 0.15F)
            .addCategory("FIRE", 0.5F, 0.35F)
            .addCategory("EXPL", 7.5F, 0.25F)
            .addExact(DamageSource.fall.damageType, 0.0F, 1.0F)
            .setOther(0.0F, 0.15F)
      );
      registerSet(
         ModItems.rpa_helmet,
         ModItems.rpa_plate,
         ModItems.rpa_legs,
         ModItems.rpa_boots,
         new DamageResistanceHandler.ResistanceStats()
            .addCategory("PHYS", 50.0F, 0.75F)
            .addCategory("FIRE", 25.0F, 0.9F)
            .addCategory("EXPL", 15.0F, 0.25F)
            .addCategory("EN", 30.0F, 0.8F)
            .addExact(DamageSource.fall.damageType, 0.0F, 1.0F)
            .setOther(15.0F, 0.45F)
      );
      registerSet(
         ModItems.ncrpa_helmet,
         ModItems.ncrpa_plate,
         ModItems.ncrpa_legs,
         ModItems.ncrpa_boots,
         new DamageResistanceHandler.ResistanceStats()
            .addCategory("PHYS", 25.0F, 0.65F)
            .addCategory("FIRE", 10.0F, 0.9F)
            .addCategory("EXPL", 15.0F, 0.25F)
            .addCategory("EN", 10.0F, 0.5F)
            .addExact(DamageSource.fall.damageType, 0.0F, 1.0F)
            .setOther(15.0F, 0.25F)
      );
      DamageResistanceHandler.ResistanceStats bj = new DamageResistanceHandler.ResistanceStats()
         .addCategory("PHYS", 5.0F, 0.5F)
         .addCategory("FIRE", 2.5F, 0.5F)
         .addCategory("EXPL", 10.0F, 0.25F)
         .addExact(DamageSource.fall.damageType, 0.0F, 1.0F)
         .setOther(2.0F, 0.15F);
      registerSet(ModItems.bj_helmet, ModItems.bj_plate, ModItems.bj_legs, ModItems.bj_boots, bj);
      registerSet(ModItems.bj_helmet, ModItems.bj_plate_jetpack, ModItems.bj_legs, ModItems.bj_boots, bj);
      registerSet(
         ModItems.envsuit_helmet,
         ModItems.envsuit_plate,
         ModItems.envsuit_legs,
         ModItems.envsuit_boots,
         new DamageResistanceHandler.ResistanceStats()
            .addCategory("FIRE", 2.0F, 0.75F)
            .addExact(DamageSource.drown.damageType, 0.0F, 1.0F)
            .addExact(DamageSource.fall.damageType, 5.0F, 0.75F)
            .setOther(0.0F, 0.1F)
      );
      registerSet(
         ModItems.hev_helmet,
         ModItems.hev_plate,
         ModItems.hev_legs,
         ModItems.hev_boots,
         new DamageResistanceHandler.ResistanceStats()
            .addCategory("PHYS", 2.0F, 0.25F)
            .addCategory("FIRE", 0.5F, 0.5F)
            .addCategory("EXPL", 5.0F, 0.25F)
            .addExact(DamageSource.onFire.damageType, 0.0F, 1.0F)
            .addExact(DamageSource.fall.damageType, 10.0F, 0.0F)
            .setOther(2.0F, 0.25F)
      );
      registerSet(
         ModItems.bismuth_helmet,
         ModItems.bismuth_plate,
         ModItems.bismuth_legs,
         ModItems.bismuth_boots,
         new DamageResistanceHandler.ResistanceStats()
            .addCategory("PHYS", 2.0F, 0.15F)
            .addCategory("FIRE", 5.0F, 0.5F)
            .addCategory("EXPL", 5.0F, 0.25F)
            .addExact(DamageSource.fall.damageType, 0.0F, 1.0F)
            .setOther(2.0F, 0.25F)
      );
      registerSet(
         ModItems.fau_helmet,
         ModItems.fau_plate,
         ModItems.fau_legs,
         ModItems.fau_boots,
         new DamageResistanceHandler.ResistanceStats()
            .addCategory("PHYS", 100.0F, 0.99F)
            .addCategory("EXPL", 50.0F, 0.95F)
            .addCategory("FIRE", 100.0F, 1.0F)
            .addExact(DamageResistanceHandler.DamageClass.LASER.name(), 25.0F, 0.95F)
            .addExact(DamageSource.fall.damageType, 0.0F, 1.0F)
            .setOther(100.0F, 0.99F)
      );
      registerSet(
         ModItems.dns_helmet,
         ModItems.dns_plate,
         ModItems.dns_legs,
         ModItems.dns_boots,
         new DamageResistanceHandler.ResistanceStats()
            .addCategory("PHYS", 1000.0F, 1.0F)
            .addCategory("EXPL", 100.0F, 0.99F)
            .addCategory("FIRE", 0.0F, 1.0F)
            .setOther(1000.0F, 1.0F)
      );
      registerSet(
         ModItems.taurun_helmet,
         ModItems.taurun_plate,
         ModItems.taurun_legs,
         ModItems.taurun_boots,
         new DamageResistanceHandler.ResistanceStats()
            .addCategory("PHYS", 2.0F, 0.15F)
            .addCategory("FIRE", 0.0F, 0.25F)
            .addCategory("EXPL", 0.0F, 0.25F)
            .addExact(DamageSource.fall.damageType, 4.0F, 0.5F)
            .setOther(2.0F, 0.1F)
      );
      registerSet(
         ModItems.trenchmaster_helmet,
         ModItems.trenchmaster_plate,
         ModItems.trenchmaster_legs,
         ModItems.trenchmaster_boots,
         new DamageResistanceHandler.ResistanceStats()
            .addCategory("PHYS", 5.0F, 0.5F)
            .addCategory("FIRE", 5.0F, 0.5F)
            .addCategory("EXPL", 5.0F, 0.25F)
            .addExact(DamageResistanceHandler.DamageClass.LASER.name(), 15.0F, 0.9F)
            .addExact(DamageSource.fall.damageType, 10.0F, 0.5F)
            .setOther(5.0F, 0.25F)
      );
      registerSet(
         ModItems.euphemium_helmet,
         ModItems.euphemium_plate,
         ModItems.euphemium_legs,
         ModItems.euphemium_boots,
         new DamageResistanceHandler.ResistanceStats().setOther(1000000.0F, 1.0F)
      );
      registerSet(ModItems.hazmat_helmet, ModItems.hazmat_plate, ModItems.hazmat_legs, ModItems.hazmat_boots, new DamageResistanceHandler.ResistanceStats());
      registerSet(
         ModItems.hazmat_helmet_red,
         ModItems.hazmat_plate_red,
         ModItems.hazmat_legs_red,
         ModItems.hazmat_boots_red,
         new DamageResistanceHandler.ResistanceStats()
      );
      registerSet(
         ModItems.hazmat_helmet_grey,
         ModItems.hazmat_plate_grey,
         ModItems.hazmat_legs_grey,
         ModItems.hazmat_boots_grey,
         new DamageResistanceHandler.ResistanceStats()
      );
      registerSet(
         ModItems.liquidator_helmet,
         ModItems.liquidator_plate,
         ModItems.liquidator_legs,
         ModItems.liquidator_boots,
         new DamageResistanceHandler.ResistanceStats()
      );
      registerSet(
         ModItems.hazmat_paa_helmet,
         ModItems.hazmat_paa_plate,
         ModItems.hazmat_paa_legs,
         ModItems.hazmat_paa_boots,
         new DamageResistanceHandler.ResistanceStats()
      );
      registerSet(
         ModItems.asbestos_helmet,
         ModItems.asbestos_plate,
         ModItems.asbestos_legs,
         ModItems.asbestos_boots,
         new DamageResistanceHandler.ResistanceStats().addCategory("FIRE", 10.0F, 0.9F)
      );
   }

   public static void registerSet(Item helmet, Item plate, Item legs, Item boots, DamageResistanceHandler.ResistanceStats stats) {
      Tuple.Quartet set = new Tuple.Quartet<>(helmet, plate, legs, boots);
      setStats.put(set, stats);
      if (helmet != null) {
         addToListInHashMap(helmet, itemInfoSet, set);
      }

      if (plate != null) {
         addToListInHashMap(plate, itemInfoSet, set);
      }

      if (legs != null) {
         addToListInHashMap(legs, itemInfoSet, set);
      }

      if (boots != null) {
         addToListInHashMap(boots, itemInfoSet, set);
      }
   }

   public static void addToListInHashMap(Object key, HashMap map, Object listElement) {
      List list = (List)map.get(key);
      if (list == null) {
         list = new ArrayList();
         map.put(key, list);
      }

      list.add(listElement);
   }

   public static void addInfo(ItemStack stack, List desc) {
      if (stack != null && stack.getItem() != null) {
         if (itemInfoSet.containsKey(stack.getItem())) {
            for (Tuple.Quartet<Item, Item, Item, Item> set : itemInfoSet.get(stack.getItem())) {
               DamageResistanceHandler.ResistanceStats stats = setStats.get(set);
               if (stats != null) {
                  List toAdd = new ArrayList();

                  for (Entry<String, DamageResistanceHandler.Resistance> entry : stats.categoryResistances.entrySet()) {
                     toAdd.add(
                        I18nUtil.resolveKey("damage.category." + entry.getKey())
                           + ": "
                           + entry.getValue().threshold
                           + "/"
                           + (int)(entry.getValue().resistance * 100.0F)
                           + "%"
                     );
                  }

                  for (Entry<String, DamageResistanceHandler.Resistance> entry : stats.exactResistances.entrySet()) {
                     toAdd.add(
                        I18nUtil.resolveKey("damage.exact." + entry.getKey())
                           + ": "
                           + entry.getValue().threshold
                           + "/"
                           + (int)(entry.getValue().resistance * 100.0F)
                           + "%"
                     );
                  }

                  if (stats.otherResistance != null) {
                     toAdd.add(
                        I18nUtil.resolveKey("damage.other")
                           + ": "
                           + stats.otherResistance.threshold
                           + "/"
                           + (int)(stats.otherResistance.resistance * 100.0F)
                           + "%"
                     );
                  }

                  if (!toAdd.isEmpty()) {
                     desc.add(EnumChatFormatting.DARK_PURPLE + I18nUtil.resolveKey("damage.inset"));
                     if (set.getW() != null) {
                        desc.add(EnumChatFormatting.DARK_PURPLE + "  " + new ItemStack(set.getW()).getDisplayName());
                     }

                     if (set.getX() != null) {
                        desc.add(EnumChatFormatting.DARK_PURPLE + "  " + new ItemStack(set.getX()).getDisplayName());
                     }

                     if (set.getY() != null) {
                        desc.add(EnumChatFormatting.DARK_PURPLE + "  " + new ItemStack(set.getY()).getDisplayName());
                     }

                     if (set.getZ() != null) {
                        desc.add(EnumChatFormatting.DARK_PURPLE + "  " + new ItemStack(set.getZ()).getDisplayName());
                     }

                     desc.addAll(toAdd);
                  }
                  break;
               }
            }
         }

         if (itemStats.containsKey(stack.getItem())) {
            DamageResistanceHandler.ResistanceStats stats = itemStats.get(stack.getItem());
            List toAdd = new ArrayList();

            for (Entry<String, DamageResistanceHandler.Resistance> entry : stats.categoryResistances.entrySet()) {
               toAdd.add(
                  I18nUtil.resolveKey("damage.category." + entry.getKey())
                     + ": "
                     + entry.getValue().threshold
                     + "/"
                     + (int)(entry.getValue().resistance * 100.0F)
                     + "%"
               );
            }

            for (Entry<String, DamageResistanceHandler.Resistance> entry : stats.exactResistances.entrySet()) {
               toAdd.add(
                  I18nUtil.resolveKey("damage.exact." + entry.getKey())
                     + ": "
                     + entry.getValue().threshold
                     + "/"
                     + (int)(entry.getValue().resistance * 100.0F)
                     + "%"
               );
            }

            if (stats.otherResistance != null) {
               toAdd.add(
                  I18nUtil.resolveKey("damage.other") + ": " + stats.otherResistance.threshold + "/" + (int)(stats.otherResistance.resistance * 100.0F) + "%"
               );
            }

            if (!toAdd.isEmpty()) {
               desc.add(EnumChatFormatting.DARK_PURPLE + I18nUtil.resolveKey("damage.item"));
               desc.addAll(toAdd);
            }
         }
      }
   }

   public static void serialize(JsonWriter writer) throws IOException {
      writer.name("itemStats").beginArray();

      for (Entry<Item, DamageResistanceHandler.ResistanceStats> entry : itemStats.entrySet()) {
         writer.beginArray().setIndent("");
         writer.value(Item.itemRegistry.getNameForObject(entry.getKey())).setIndent("  ");
         writer.beginObject();
         entry.getValue().serialize(writer);
         writer.setIndent("");
         writer.endObject().endArray().setIndent("  ");
      }

      writer.endArray();
      writer.name("setStats").beginArray();

      for (Entry<Tuple.Quartet<Item, Item, Item, Item>, DamageResistanceHandler.ResistanceStats> entry : setStats.entrySet()) {
         writer.beginArray().setIndent("");
         writer.value(Item.itemRegistry.getNameForObject(entry.getKey().getW()))
            .value(Item.itemRegistry.getNameForObject(entry.getKey().getX()))
            .value(Item.itemRegistry.getNameForObject(entry.getKey().getY()))
            .value(Item.itemRegistry.getNameForObject(entry.getKey().getZ()))
            .setIndent("  ");
         writer.beginObject();
         entry.getValue().serialize(writer);
         writer.setIndent("");
         writer.endObject().endArray().setIndent("  ");
      }

      writer.endArray();
      writer.name("entityStats").beginArray();

      for (Entry<Class<? extends Entity>, DamageResistanceHandler.ResistanceStats> entry : entityStats.entrySet()) {
         writer.beginArray().setIndent("");
         writer.value(entry.getKey().getName()).setIndent("  ");
         writer.beginObject();
         entry.getValue().serialize(writer);
         writer.setIndent("");
         writer.endObject().endArray().setIndent("  ");
      }

      writer.endArray();
   }

   public static void deserialize(JsonObject json) {
      for (JsonElement element : json.get("itemStats").getAsJsonArray()) {
         JsonArray statArray = element.getAsJsonArray();
         Item item = (Item)Item.itemRegistry.getObject(statArray.get(0).getAsString());
         JsonObject stats = statArray.get(1).getAsJsonObject();
         itemStats.put(item, DamageResistanceHandler.ResistanceStats.deserialize(stats));
      }

      for (JsonElement element : json.get("setStats").getAsJsonArray()) {
         JsonArray statArray = element.getAsJsonArray();
         Item helmet = statArray.get(0).isJsonNull() ? null : (Item)Item.itemRegistry.getObject(statArray.get(0).getAsString());
         Item plate = statArray.get(1).isJsonNull() ? null : (Item)Item.itemRegistry.getObject(statArray.get(1).getAsString());
         Item legs = statArray.get(2).isJsonNull() ? null : (Item)Item.itemRegistry.getObject(statArray.get(2).getAsString());
         Item boots = statArray.get(3).isJsonNull() ? null : (Item)Item.itemRegistry.getObject(statArray.get(3).getAsString());
         JsonObject stats = statArray.get(4).getAsJsonObject();
         registerSet(helmet, plate, legs, boots, DamageResistanceHandler.ResistanceStats.deserialize(stats));
      }

      for (JsonElement element : json.get("entityStats").getAsJsonArray()) {
         JsonArray statArray = element.getAsJsonArray();

         try {
            Class clazz = Class.forName(statArray.get(0).getAsString());
            JsonObject stats = statArray.get(1).getAsJsonObject();
            entityStats.put(clazz, DamageResistanceHandler.ResistanceStats.deserialize(stats));
         } catch (ClassNotFoundException var11) {
         }
      }
   }

   public static void setup(float dt, float dr) {
      currentPDT = dt;
      currentPDR = dr;
   }

   public static void reset() {
      currentPDT = 0.0F;
      currentPDR = 0.0F;
   }

   @SubscribeEvent
   public void onEntityAttacked(LivingAttackEvent event) {
      if (!event.source.isDamageAbsolute()) {
         EntityLivingBase e = event.entityLiving;
         float amount = event.ammount;
         float[] vals = getDTDR(e, event.source, amount, currentPDT, currentPDR);
         float dt = vals[0] - currentPDT;
         float dr = vals[1] - currentPDR;
         if (dt > 0.0F && dt >= event.ammount || dr >= 1.0F) {
            event.setCanceled(true);
            EntityDamageUtil.damageArmorNT(e, amount);
         }
      }
   }

   @SubscribeEvent
   public void onEntityDamaged(LivingHurtEvent event) {
      DamageSource source = event.source;
      if (source.damageType.toLowerCase(Locale.US).equals(DamageResistanceHandler.DamageClass.ELECTRIC.name().toLowerCase(Locale.US))) {
         ItemStack chest = event.entityLiving.getEquipmentInSlot(3);
         if (chest != null && chest.getItem() instanceof ArmorFSBPowered) {
            event.ammount *= 5.0F;
         }
      }

      event.ammount = calculateDamage(event.entityLiving, source, event.ammount, currentPDT, currentPDR);
      if (event.entityLiving instanceof IResistanceProvider) {
         IResistanceProvider irp = (IResistanceProvider)event.entityLiving;
         irp.onDamageDealt(source, event.ammount);
      }
   }

   public static String typeToCategory(DamageSource source) {
      if (source.isExplosion()) {
         return "EXPL";
      } else if (source.isFireDamage()) {
         return "FIRE";
      } else if (source.isProjectile()) {
         return "PHYS";
      } else if (DamageResistanceHandler.DamageClass.LASER.isApplicable(source.damageType)) {
         return "EN";
      } else if (DamageResistanceHandler.DamageClass.PLASMA.isApplicable(source.damageType)) {
         return "EN";
      } else if (DamageResistanceHandler.DamageClass.MICROWAVE.isApplicable(source.damageType)) {
         return "EN";
      } else if (DamageResistanceHandler.DamageClass.SUBATOMIC.isApplicable(source.damageType)) {
         return "EN";
      } else if (DamageResistanceHandler.DamageClass.ELECTRIC.isApplicable(source.damageType)) {
         return "EN";
      } else if (source == DamageSource.cactus) {
         return "PHYS";
      } else if (source == ModDamageSource.spikes) {
         return "PHYS";
      } else if (source == ModDamageSource.electricity) {
         return "EN";
      } else if (source == ModDamageSource.microwave) {
         return "EN";
      } else {
         return source instanceof EntityDamageSource ? "PHYS" : source.damageType;
      }
   }

   public static float calculateDamage(EntityLivingBase entity, DamageSource damage, float amount, float pierceDT, float pierce) {
      if (damage.isDamageAbsolute()) {
         return amount;
      } else {
         float[] vals = getDTDR(entity, damage, amount, pierceDT, pierce);
         float dt = vals[0];
         float dr = vals[1];
         dt = Math.max(0.0F, dt - pierceDT);
         if (dt >= amount) {
            return 0.0F;
         } else {
            amount -= dt;
            dr *= MathHelper.clamp_float(1.0F - pierce, 0.0F, 2.0F);
            float var9;
            return var9 = amount * (1.0F - dr);
         }
      }
   }

   public static float[] getDTDR(EntityLivingBase entity, DamageSource damage, float amount, float pierceDT, float pierce) {
      float dt = 0.0F;
      float dr = 0.0F;
      if (entity instanceof IResistanceProvider) {
         IResistanceProvider irp = (IResistanceProvider)entity;
         float[] res = irp.getCurrentDTDR(damage, amount, pierceDT, pierce);
         dt += res[0];
         dr += res[1];
      }

      Tuple.Quartet wornSet = new Tuple.Quartet<>(
         entity.getEquipmentInSlot(4) != null ? entity.getEquipmentInSlot(4).getItem() : null,
         entity.getEquipmentInSlot(3) != null ? entity.getEquipmentInSlot(3).getItem() : null,
         entity.getEquipmentInSlot(2) != null ? entity.getEquipmentInSlot(2).getItem() : null,
         entity.getEquipmentInSlot(1) != null ? entity.getEquipmentInSlot(1).getItem() : null
      );
      DamageResistanceHandler.ResistanceStats setResistance = setStats.get(wornSet);
      if (setResistance != null) {
         DamageResistanceHandler.Resistance res = setResistance.getResistance(damage);
         if (res != null) {
            dt += res.threshold;
            dr += res.resistance;
         }
      }

      for (int i = 1; i <= 4; i++) {
         ItemStack armor = entity.getEquipmentInSlot(i);
         if (armor != null) {
            DamageResistanceHandler.ResistanceStats stats = itemStats.get(armor.getItem());
            if (stats != null) {
               DamageResistanceHandler.Resistance res = stats.getResistance(damage);
               if (res != null) {
                  dt += res.threshold;
                  dr += res.resistance;
               }
            }
         }
      }

      DamageResistanceHandler.ResistanceStats innateResistance = entityStats.get(entity.getClass());
      if (innateResistance != null) {
         DamageResistanceHandler.Resistance res = innateResistance.getResistance(damage);
         if (res != null) {
            dt += res.threshold;
            dr += res.resistance;
         }
      }

      return new float[]{dt, dr};
   }

   public static enum DamageClass {
      PHYSICAL,
      FIRE,
      EXPLOSIVE,
      ELECTRIC,
      PLASMA,
      LASER,
      MICROWAVE,
      SUBATOMIC,
      OTHER;

      public boolean isApplicable(String name) {
         return name.toLowerCase(Locale.US).equals(this.name().toLowerCase(Locale.US));
      }
   }

   public static class Resistance {
      public float threshold;
      public float resistance;

      public Resistance(float threshold, float resistance) {
         this.threshold = threshold;
         this.resistance = resistance;
      }
   }

   public static class ResistanceStats {
      public HashMap<String, DamageResistanceHandler.Resistance> exactResistances = new HashMap<>();
      public HashMap<String, DamageResistanceHandler.Resistance> categoryResistances = new HashMap<>();
      public DamageResistanceHandler.Resistance otherResistance;

      public DamageResistanceHandler.Resistance getResistance(DamageSource source) {
         DamageResistanceHandler.Resistance exact = this.exactResistances.get(source.damageType.toLowerCase());
         if (exact != null) {
            return exact;
         } else {
            DamageResistanceHandler.Resistance category = this.categoryResistances.get(DamageResistanceHandler.typeToCategory(source));
            if (category != null) {
               return category;
            } else {
               return source.isUnblockable() ? null : this.otherResistance;
            }
         }
      }

      public DamageResistanceHandler.ResistanceStats addExact(String type, float threshold, float resistance) {
         this.exactResistances.put(type.toLowerCase(Locale.US), new DamageResistanceHandler.Resistance(threshold, resistance));
         return this;
      }

      public DamageResistanceHandler.ResistanceStats addCategory(String type, float threshold, float resistance) {
         this.categoryResistances.put(type, new DamageResistanceHandler.Resistance(threshold, resistance));
         return this;
      }

      public DamageResistanceHandler.ResistanceStats setOther(float threshold, float resistance) {
         this.otherResistance = new DamageResistanceHandler.Resistance(threshold, resistance);
         return this;
      }

      public void serialize(JsonWriter writer) throws IOException {
         if (!this.exactResistances.isEmpty()) {
            writer.name("exact").beginArray();

            for (Entry<String, DamageResistanceHandler.Resistance> entry : this.exactResistances.entrySet()) {
               writer.beginArray().setIndent("");
               writer.value(entry.getKey()).value(entry.getValue().threshold).value(entry.getValue().resistance).endArray().setIndent("  ");
            }

            writer.endArray();
         }

         if (!this.categoryResistances.isEmpty()) {
            writer.name("category").beginArray();

            for (Entry<String, DamageResistanceHandler.Resistance> entry : this.categoryResistances.entrySet()) {
               writer.beginArray().setIndent("");
               writer.value(entry.getKey()).value(entry.getValue().threshold).value(entry.getValue().resistance).endArray().setIndent("  ");
            }

            writer.endArray();
         }

         if (this.otherResistance != null) {
            writer.name("other").beginArray().setIndent("");
            writer.value(this.otherResistance.threshold).value(this.otherResistance.resistance).endArray().setIndent("  ");
         }
      }

      public static DamageResistanceHandler.ResistanceStats deserialize(JsonObject json) {
         DamageResistanceHandler.ResistanceStats stats = new DamageResistanceHandler.ResistanceStats();
         if (json.has("exact")) {
            for (JsonElement element : json.get("exact").getAsJsonArray()) {
               JsonArray array = element.getAsJsonArray();
               stats.exactResistances
                  .put(array.get(0).getAsString(), new DamageResistanceHandler.Resistance(array.get(1).getAsFloat(), array.get(2).getAsFloat()));
            }
         }

         if (json.has("category")) {
            for (JsonElement element : json.get("category").getAsJsonArray()) {
               JsonArray array = element.getAsJsonArray();
               stats.categoryResistances
                  .put(array.get(0).getAsString(), new DamageResistanceHandler.Resistance(array.get(1).getAsFloat(), array.get(2).getAsFloat()));
            }
         }

         if (json.has("other")) {
            JsonArray other = json.get("other").getAsJsonArray();
            stats.otherResistance = new DamageResistanceHandler.Resistance(other.get(0).getAsFloat(), other.get(1).getAsFloat());
         }

         return stats;
      }
   }
}
