package com.hbm.inventory.material;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.items.machine.ItemMold;
import com.hbm.main.MainRegistry;
import com.hbm.util.Compat;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.item.Item;

public class MaterialShapes {
   public static final Gson gson = new Gson();
   public static final List<MaterialShapes> allShapes = new ArrayList<>();
   public static List<MaterialShapes> customShapes = new ArrayList<>();
   public static List<Item> customShapesItem = new ArrayList<>();
   public static final List<ItemMold.MoldShape> S_moldShapes = new ArrayList<>();
   public static final List<ItemMold.MoldShape> L_moldShapes = new ArrayList<>();
   public static final MaterialShapes ANY = new MaterialShapes(0, "any").noAutogen();
   public static final MaterialShapes ONLY_ORE = new MaterialShapes(0, "ore").noAutogen();
   public static final MaterialShapes ORE = new MaterialShapes(0, "ore", "oreNether").noAutogen();
   public static final MaterialShapes ORENETHER = new MaterialShapes(0, "oreNether").noAutogen();
   public static final MaterialShapes QUANTUM = new MaterialShapes(1);
   public static final MaterialShapes NUGGET = new MaterialShapes(8, "nugget", "tiny");
   public static final MaterialShapes TINY = new MaterialShapes(8, "tiny").noAutogen();
   public static final MaterialShapes FRAGMENT = new MaterialShapes(8, "bedrockorefragment");
   public static final MaterialShapes DUSTTINY;
   public static final MaterialShapes WIRE = new MaterialShapes(9, "wireFine");
   public static final MaterialShapes BOLT = new MaterialShapes(9, "bolt");
   public static final MaterialShapes BILLET;
   public static final MaterialShapes INGOT;
   public static final MaterialShapes GEM;
   public static final MaterialShapes CRYSTAL;
   public static final MaterialShapes DUST;
   public static final MaterialShapes DENSEWIRE;
   public static final MaterialShapes PLATE;
   public static final MaterialShapes CASTPLATE;
   public static final MaterialShapes WELDEDPLATE;
   public static final MaterialShapes SHELL;
   public static final MaterialShapes PIPE;
   public static final MaterialShapes QUART = new MaterialShapes(162);
   public static final MaterialShapes BLOCK;
   public static final MaterialShapes LIGHTBARREL;
   public static final MaterialShapes HEAVYBARREL;
   public static final MaterialShapes LIGHTRECEIVER;
   public static final MaterialShapes HEAVYRECEIVER;
   public static final MaterialShapes MECHANISM;
   public static final MaterialShapes STOCK;
   public static final MaterialShapes GRIP;
   public boolean noAutogen = false;
   private int quantity;
   public final String[] prefixes;

   public static void registerCompatShapes() {
      if (Compat.isModLoaded("gregtech")) {
         new MaterialShapes(BLOCK.q(1), "blockDust").noAutogen();
         new MaterialShapes(BLOCK.q(1), "blockGem").noAutogen();
         new MaterialShapes(BLOCK.q(1), "blockIngot").noAutogen();
         new MaterialShapes(BLOCK.q(1), "blockSolid").noAutogen();
         new MaterialShapes(INGOT.q(9, 8), "crushed").noAutogen();
         new MaterialShapes(INGOT.q(9, 72), "crushedTiny").noAutogen();
         new MaterialShapes(INGOT.q(10, 8), "crushedPurified").noAutogen();
         new MaterialShapes(INGOT.q(10, 72), "crushedPurifiedTiny").noAutogen();
         new MaterialShapes(INGOT.q(11, 8), "crushedCentrifuged").noAutogen();
         new MaterialShapes(INGOT.q(11, 72), "crushedCentrifugedTiny").noAutogen();
         new MaterialShapes(INGOT.q(1, 4), "dustSmall").noAutogen();
         new MaterialShapes(INGOT.q(1, 72), "dustDiv72").noAutogen();
         new MaterialShapes(INGOT.q(10, 9), "dustImpure").noAutogen();
         new MaterialShapes(INGOT.q(11, 9), "dustPure").noAutogen();
         new MaterialShapes(INGOT.q(12, 9), "dustRefined").noAutogen();
      }
   }

   public static void customShapesInit() {
      File folder = MainRegistry.configHbmDir;
      File customshapes = new File(folder.getAbsolutePath() + File.separatorChar + "hbmShapes.json");
      if (!customshapes.exists()) {
         initDefaultShapes(customshapes);
      }

      readCustomShapes(customshapes);
   }

   private MaterialShapes(int quantity, String... prefixes) {
      this.quantity = quantity;
      this.prefixes = prefixes;

      for (String prefix : prefixes) {
         Mats.prefixByName.put(prefix, this);
      }

      allShapes.add(this);
   }

   public MaterialShapes noAutogen() {
      this.noAutogen = true;
      return this;
   }

   public int q(int amount) {
      return this.quantity * amount;
   }

   public int q(int unitsUsed, int itemsProduced) {
      return this.quantity * unitsUsed / itemsProduced;
   }

   public String name() {
      return this.prefixes != null && this.prefixes.length > 0 ? this.prefixes[0] : "unknown";
   }

   public String make(NTMMaterial mat) {
      return this.name() + mat.names[0];
   }

   private static void initDefaultShapes(File file) {
      try {
         JsonWriter writer = new JsonWriter(new FileWriter(file));
         writer.setIndent("  ");
         writer.beginObject();
         writer.name("demoshape").beginObject();
         writer.name("quantity").value(INGOT.q(4));
         writer.name("materials").beginArray();
         writer.value("Iron");
         writer.value("Steel");
         writer.value("DemoMat");
         writer.endArray();
         writer.name("molds").beginArray();
         writer.beginObject();
         writer.name("size").value("S");
         writer.name("castAmount").value(3L);
         writer.endObject();
         writer.endArray();
         writer.endObject();
         writer.endObject();
         writer.close();
      } catch (IOException var2) {
         var2.printStackTrace();
      }
   }

   private static void readCustomShapes(File file) {
      try {
         JsonObject json = (JsonObject)gson.fromJson(new InputStreamReader(Files.newInputStream(file.toPath()), StandardCharsets.UTF_8), JsonObject.class);

         for (Entry<String, JsonElement> entry : json.entrySet()) {
            JsonObject obj = (JsonObject)entry.getValue();
            String name = entry.getKey();
            MaterialShapes shape = new MaterialShapes(obj.get("quantity").getAsInt(), name);

            for (JsonElement material : obj.get("materials").getAsJsonArray()) {
               NTMMaterial mt = Mats.matByName.get(material.getAsString());
               if (mt != null) {
                  mt.setAutogen(shape);
               }
            }

            for (JsonElement moldElement : obj.get("molds").getAsJsonArray()) {
               JsonObject moldObject = moldElement.getAsJsonObject();
               boolean large = moldObject.get("size").getAsString().equals("L");
               int castAmount = moldObject.get("castAmount").getAsInt();
               List<ItemMold.MoldShape> addTo = large ? L_moldShapes : S_moldShapes;
               addTo.add(new ItemMold.MoldShape(-1, large ? 1 : 0, name + "." + castAmount, shape, castAmount));
            }

            customShapes.add(shape);
         }
      } catch (Exception var15) {
         var15.printStackTrace();
      }
   }

   static {
      DUSTTINY = new MaterialShapes(NUGGET.quantity, "dustTiny");
      BILLET = new MaterialShapes(NUGGET.quantity * 6, "billet");
      INGOT = new MaterialShapes(NUGGET.quantity * 9, "ingot");
      GEM = new MaterialShapes(INGOT.quantity, "gem");
      CRYSTAL = new MaterialShapes(INGOT.quantity, "crystal");
      DUST = new MaterialShapes(INGOT.quantity, "dust");
      DENSEWIRE = new MaterialShapes(INGOT.quantity, "wireDense");
      PLATE = new MaterialShapes(INGOT.quantity, "plate");
      CASTPLATE = new MaterialShapes(INGOT.quantity * 3, "plateTriple");
      WELDEDPLATE = new MaterialShapes(INGOT.quantity * 6, "plateSextuple");
      SHELL = new MaterialShapes(INGOT.quantity * 4, "shell");
      PIPE = new MaterialShapes(INGOT.quantity * 3, "ntmpipe");
      BLOCK = new MaterialShapes(INGOT.quantity * 9, "block");
      LIGHTBARREL = new MaterialShapes(INGOT.quantity * 3, "barrelLight");
      HEAVYBARREL = new MaterialShapes(INGOT.quantity * 6, "barrelHeavy");
      LIGHTRECEIVER = new MaterialShapes(INGOT.quantity * 4, "receiverLight");
      HEAVYRECEIVER = new MaterialShapes(INGOT.quantity * 9, "receiverHeavy");
      MECHANISM = new MaterialShapes(INGOT.quantity * 4, "gunMechanism");
      STOCK = new MaterialShapes(INGOT.quantity * 4, "stock");
      GRIP = new MaterialShapes(INGOT.quantity * 2, "grip");
   }
}
