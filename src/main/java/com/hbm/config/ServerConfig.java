package com.hbm.config;

import com.google.gson.Gson;
import com.hbm.items.weapon.sedna.factory.GunValues;
import java.io.File;
import java.util.HashMap;

public class ServerConfig extends RunningConfig {
   public static final Gson gson = new Gson();
   public static HashMap<String, RunningConfig.ConfigWrapper> configMap = new HashMap<>();
   public static RunningConfig.ConfigWrapper<Boolean> DAMAGE_COMPATIBILITY_MODE = new RunningConfig.ConfigWrapper<>(false);
   public static RunningConfig.ConfigWrapper<Float> MINE_AP_DAMAGE = new RunningConfig.ConfigWrapper<>(10.0F);
   public static RunningConfig.ConfigWrapper<Float> MINE_HE_DAMAGE = new RunningConfig.ConfigWrapper<>(35.0F);
   public static RunningConfig.ConfigWrapper<Float> MINE_SHRAP_DAMAGE = new RunningConfig.ConfigWrapper<>(7.5F);
   public static RunningConfig.ConfigWrapper<Float> MINE_NUKE_DAMAGE = new RunningConfig.ConfigWrapper<>(100.0F);
   public static RunningConfig.ConfigWrapper<Float> MINE_NAVAL_DAMAGE = new RunningConfig.ConfigWrapper<>(60.0F);
   public static RunningConfig.ConfigWrapper<Boolean> ENTITY_TAINT_TRAILS = new RunningConfig.ConfigWrapper<>(false);
   public static RunningConfig.ConfigWrapper<Boolean> CRATE_OPEN_HELD = new RunningConfig.ConfigWrapper<>(true);
   public static RunningConfig.ConfigWrapper<Boolean> CRATE_KEEP_CONTENTS = new RunningConfig.ConfigWrapper<>(true);
   public static RunningConfig.ConfigWrapper<Integer> ITEM_HAZARD_DROP_TICKRATE = new RunningConfig.ConfigWrapper<>(2);
   public static RunningConfig.ConfigWrapper<Boolean> ENABLE_MKU = new RunningConfig.ConfigWrapper<>(true);
   public static RunningConfig.ConfigWrapper<Boolean> STRUCTURE_DEBUG = new RunningConfig.ConfigWrapper<>(false);
   public static RunningConfig.ConfigWrapper<Integer> AUTOCAL_MAX_CLOCK = new RunningConfig.ConfigWrapper<>(20);
   public static RunningConfig.ConfigWrapper<Integer> MAX_BUFFER_LENGTH = new RunningConfig.ConfigWrapper<>(256);
   public static RunningConfig.ConfigWrapper<Integer> MAX_STACK_SIZE = new RunningConfig.ConfigWrapper<>(256);
   public static RunningConfig.ConfigWrapper<Integer> CONVEYOR_CRAM_MAX = new RunningConfig.ConfigWrapper<>(25);
   public static RunningConfig.ConfigWrapper<Boolean> CONVEYOR_CRAM_EXPLODE = new RunningConfig.ConfigWrapper<>(true);
   public static RunningConfig.ConfigWrapper<Boolean> ULTRA_LARP_MODE = new RunningConfig.ConfigWrapper<>(false);
   public static RunningConfig.ConfigWrapper<Boolean> DEBUG_PORT_VIEW = new RunningConfig.ConfigWrapper<>(false);

   private static void initDefaults() {
      configMap.put("DAMAGE_COMPATIBILITY_MODE", DAMAGE_COMPATIBILITY_MODE);
      configMap.put("MINE_AP_DAMAGE", MINE_AP_DAMAGE);
      configMap.put("MINE_HE_DAMAGE", MINE_HE_DAMAGE);
      configMap.put("MINE_SHRAP_DAMAGE", MINE_SHRAP_DAMAGE);
      configMap.put("MINE_NUKE_DAMAGE", MINE_NUKE_DAMAGE);
      configMap.put("MINE_NAVAL_DAMAGE", MINE_NAVAL_DAMAGE);
      configMap.put("ENTITY_TAINT_TRAILS", ENTITY_TAINT_TRAILS);
      configMap.put("CRATE_OPEN_HELD", CRATE_OPEN_HELD);
      configMap.put("CRATE_KEEP_CONTENTS", CRATE_KEEP_CONTENTS);
      configMap.put("ITEM_HAZARD_DROP_TICKRATE", ITEM_HAZARD_DROP_TICKRATE);
      configMap.put("ENABLE_MKU", ENABLE_MKU);
      configMap.put("STRUCTURE_DEBUG", STRUCTURE_DEBUG);
      configMap.put("AUTOCAL_MAX_CLOCK", AUTOCAL_MAX_CLOCK);
      configMap.put("MAX_BUFFER_LENGTH", MAX_BUFFER_LENGTH);
      configMap.put("MAX_STACK_SIZE", MAX_STACK_SIZE);
      configMap.put("CONVEYOR_CRAM_MAX", CONVEYOR_CRAM_MAX);
      configMap.put("CONVEYOR_CRAM_EXPLODE", CONVEYOR_CRAM_EXPLODE);
      configMap.put("ULTRA_LARP_MODE", ULTRA_LARP_MODE);
      configMap.put("DEBUG_PORT_VIEW", DEBUG_PORT_VIEW);
      GunValues.initDefaults();
   }

   public static void initConfig() {
      initDefaults();
      File config = getConfig("hbmServer.json");
      if (config.exists()) {
         readConfig(config);
      }

      refresh();
   }

   public static void refresh() {
      File config = getConfig("hbmServer.json");
      writeConfig(config);
   }

   public static void reload() {
      File config = getConfig("hbmServer.json");
      if (config.exists()) {
         readConfig(config);
      }
   }

   private static void readConfig(File config) {
      RunningConfig.readConfig(config, configMap);
   }

   private static void writeConfig(File config) {
      RunningConfig.writeConfig(config, configMap, "This file can be edited ingame using the /ntmserver command.");
   }
}
