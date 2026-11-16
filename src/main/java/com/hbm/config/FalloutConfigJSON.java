package com.hbm.config;

import com.google.common.collect.HashBiMap;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.RecipesCommon;
import com.hbm.main.MainRegistry;
import com.hbm.util.Compat;
import com.hbm.util.Tuple;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

public class FalloutConfigJSON {
   public static final List<FalloutConfigJSON.FalloutEntry> entries = new ArrayList<>();
   public static Random rand = new Random();
   public static final Gson gson = new Gson();
   public static HashBiMap<String, Material> matNames = HashBiMap.create();

   public static void initialize() {
      File folder = MainRegistry.configHbmDir;
      File config = new File(folder.getAbsolutePath() + File.separatorChar + "hbmFallout.json");
      File template = new File(folder.getAbsolutePath() + File.separatorChar + "_hbmFallout.json");
      initDefault();
      if (!config.exists()) {
         writeDefault(template);
      } else {
         List<FalloutConfigJSON.FalloutEntry> conf = readConfig(config);
         if (conf != null) {
            entries.clear();
            entries.addAll(conf);
         }
      }
   }

   private static void initDefault() {
      double woodEffectRange = 65.0;
      entries.add(new FalloutConfigJSON.FalloutEntry().mB(Blocks.log).prim(new Tuple.Triplet<>(ModBlocks.waste_log, 0, 1)).max(woodEffectRange));
      entries.add(new FalloutConfigJSON.FalloutEntry().mB(Blocks.log2).prim(new Tuple.Triplet<>(ModBlocks.waste_log, 0, 1)).max(woodEffectRange));
      entries.add(
         new FalloutConfigJSON.FalloutEntry().mB(Blocks.red_mushroom_block).mM(10).prim(new Tuple.Triplet<>(ModBlocks.waste_log, 0, 1)).max(woodEffectRange)
      );
      entries.add(
         new FalloutConfigJSON.FalloutEntry().mB(Blocks.brown_mushroom_block).mM(10).prim(new Tuple.Triplet<>(ModBlocks.waste_log, 0, 1)).max(woodEffectRange)
      );
      entries.add(new FalloutConfigJSON.FalloutEntry().mB(Blocks.red_mushroom_block).prim(new Tuple.Triplet<>(Blocks.air, 0, 1)).max(woodEffectRange));
      entries.add(new FalloutConfigJSON.FalloutEntry().mB(Blocks.brown_mushroom_block).prim(new Tuple.Triplet<>(Blocks.air, 0, 1)).max(woodEffectRange));
      entries.add(new FalloutConfigJSON.FalloutEntry().mB(Blocks.snow_layer).prim(new Tuple.Triplet<>(Blocks.air, 0, 1)).max(woodEffectRange));
      entries.add(new FalloutConfigJSON.FalloutEntry().mB(Blocks.planks).prim(new Tuple.Triplet<>(ModBlocks.waste_planks, 0, 1)).max(woodEffectRange));
      entries.add(new FalloutConfigJSON.FalloutEntry().mMa(Material.wood).prim(new Tuple.Triplet<>(Blocks.air, 0, 1)).max(woodEffectRange));
      entries.add(new FalloutConfigJSON.FalloutEntry().mMa(Material.leaves).prim(new Tuple.Triplet<>(Blocks.air, 0, 1)).max(woodEffectRange));
      entries.add(new FalloutConfigJSON.FalloutEntry().mMa(Material.plants).prim(new Tuple.Triplet<>(Blocks.air, 0, 1)).max(woodEffectRange));
      entries.add(new FalloutConfigJSON.FalloutEntry().mMa(Material.vine).prim(new Tuple.Triplet<>(Blocks.air, 0, 1)).max(woodEffectRange));
      entries.add(new FalloutConfigJSON.FalloutEntry().mB(ModBlocks.waste_leaves).prim(new Tuple.Triplet<>(Blocks.air, 0, 1)).max(woodEffectRange));
      entries.add(new FalloutConfigJSON.FalloutEntry().mB(Blocks.leaves).prim(new Tuple.Triplet<>(ModBlocks.waste_leaves, 0, 1)).min(woodEffectRange - 5.0));
      entries.add(new FalloutConfigJSON.FalloutEntry().mB(Blocks.leaves2).prim(new Tuple.Triplet<>(ModBlocks.waste_leaves, 0, 1)).min(woodEffectRange - 5.0));
      entries.add(new FalloutConfigJSON.FalloutEntry().mB(ModBlocks.glyphid_base).prim(new Tuple.Triplet<>(ModBlocks.glyphid_base, 2, 1)));
      entries.add(new FalloutConfigJSON.FalloutEntry().mB(ModBlocks.glyphid_spawner).prim(new Tuple.Triplet<>(ModBlocks.glyphid_spawner, 2, 1)));
      entries.add(new FalloutConfigJSON.FalloutEntry().mB(Blocks.mossy_cobblestone).prim(new Tuple.Triplet<>(Blocks.coal_ore, 0, 1)));
      entries.add(
         new FalloutConfigJSON.FalloutEntry()
            .mB(ModBlocks.ore_nether_uranium)
            .prim(new Tuple.Triplet<>(ModBlocks.ore_nether_schrabidium, 0, 1), new Tuple.Triplet<>(ModBlocks.ore_nether_uranium_scorched, 0, 99))
      );
      Block deepslate = Compat.tryLoadBlock("etfuturum", "deepslate");
      Block stone = Compat.tryLoadBlock("etfuturum", "stone");

      for (int i = 1; i <= 10; i++) {
         int m = 10 - i;
         entries.add(
            new FalloutConfigJSON.FalloutEntry()
               .prim(new Tuple.Triplet<>(ModBlocks.ore_sellafield_diamond, m, 3), new Tuple.Triplet<>(ModBlocks.ore_sellafield_emerald, m, 2))
               .c(0.5)
               .max(i * 5)
               .sol(true)
               .mB(Blocks.coal_ore)
         );
         entries.add(
            new FalloutConfigJSON.FalloutEntry()
               .prim(new Tuple.Triplet<>(ModBlocks.ore_sellafield_diamond, m, 1))
               .c(0.2)
               .max(i * 5)
               .sol(true)
               .mB(ModBlocks.ore_lignite)
         );
         entries.add(
            new FalloutConfigJSON.FalloutEntry()
               .prim(new Tuple.Triplet<>(ModBlocks.ore_sellafield_emerald, m, 1))
               .max(i * 5)
               .sol(true)
               .mB(ModBlocks.ore_beryllium)
         );
         if (m > 4) {
            entries.add(
               new FalloutConfigJSON.FalloutEntry()
                  .prim(new Tuple.Triplet<>(ModBlocks.ore_sellafield_schrabidium, m, 1), new Tuple.Triplet<>(ModBlocks.ore_sellafield_uranium_scorched, m, 9))
                  .max(i * 5)
                  .sol(true)
                  .mB(ModBlocks.ore_uranium)
            );
         }

         if (m > 4) {
            entries.add(
               new FalloutConfigJSON.FalloutEntry()
                  .prim(new Tuple.Triplet<>(ModBlocks.ore_sellafield_schrabidium, m, 1), new Tuple.Triplet<>(ModBlocks.ore_sellafield_uranium_scorched, m, 9))
                  .max(i * 5)
                  .sol(true)
                  .mB(ModBlocks.ore_gneiss_uranium)
            );
         }

         entries.add(
            new FalloutConfigJSON.FalloutEntry().prim(new Tuple.Triplet<>(ModBlocks.ore_sellafield_radgem, m, 1)).max(i * 5).sol(true).mB(Blocks.diamond_ore)
         );
         entries.add(new FalloutConfigJSON.FalloutEntry().prim(new Tuple.Triplet<>(ModBlocks.sellafield_bedrock, m, 1)).max(i * 5).sol(true).mB(Blocks.bedrock));
         entries.add(
            new FalloutConfigJSON.FalloutEntry().prim(new Tuple.Triplet<>(ModBlocks.sellafield_bedrock, m, 1)).max(i * 5).sol(true).mB(ModBlocks.ore_bedrock)
         );
         entries.add(
            new FalloutConfigJSON.FalloutEntry()
               .prim(new Tuple.Triplet<>(ModBlocks.sellafield_bedrock, m, 1))
               .max(i * 5)
               .sol(true)
               .mB(ModBlocks.ore_bedrock_oil)
         );
         entries.add(
            new FalloutConfigJSON.FalloutEntry()
               .prim(new Tuple.Triplet<>(ModBlocks.sellafield_bedrock, m, 1))
               .max(i * 5)
               .sol(true)
               .mB(ModBlocks.sellafield_bedrock)
         );
         entries.add(new FalloutConfigJSON.FalloutEntry().prim(new Tuple.Triplet<>(ModBlocks.sellafield_slaked, m, 1)).max(i * 5).sol(true).mMa(Material.iron));
         entries.add(new FalloutConfigJSON.FalloutEntry().prim(new Tuple.Triplet<>(ModBlocks.sellafield_slaked, m, 1)).max(i * 5).sol(true).mMa(Material.rock));
         entries.add(new FalloutConfigJSON.FalloutEntry().prim(new Tuple.Triplet<>(ModBlocks.sellafield_slaked, m, 1)).max(i * 5).sol(true).mMa(Material.sand));
         entries.add(
            new FalloutConfigJSON.FalloutEntry().prim(new Tuple.Triplet<>(ModBlocks.sellafield_slaked, m, 1)).max(i * 5).sol(true).mMa(Material.ground)
         );
         if (i <= 9) {
            entries.add(
               new FalloutConfigJSON.FalloutEntry().prim(new Tuple.Triplet<>(ModBlocks.sellafield_slaked, m, 1)).max(i * 5).sol(true).mMa(Material.grass)
            );
         }

         if (deepslate != null) {
            entries.add(new FalloutConfigJSON.FalloutEntry().prim(new Tuple.Triplet<>(ModBlocks.sellafield_slaked, m, 1)).max(i * 5).sol(true).mB(deepslate));
         }

         if (stone != null) {
            entries.add(new FalloutConfigJSON.FalloutEntry().prim(new Tuple.Triplet<>(ModBlocks.sellafield_slaked, m, 1)).max(i * 5).sol(true).mB(stone));
         }
      }

      entries.add(new FalloutConfigJSON.FalloutEntry().mB(Blocks.mycelium).prim(new Tuple.Triplet<>(ModBlocks.waste_mycelium, 0, 1)));
      entries.add(new FalloutConfigJSON.FalloutEntry().mB(Blocks.sand).mM(0).prim(new Tuple.Triplet<>(ModBlocks.waste_trinitite, 0, 1)).c(0.05));
      entries.add(new FalloutConfigJSON.FalloutEntry().mB(Blocks.sand).mM(1).prim(new Tuple.Triplet<>(ModBlocks.waste_trinitite_red, 0, 1)).c(0.05));
      entries.add(new FalloutConfigJSON.FalloutEntry().mB(Blocks.clay).prim(new Tuple.Triplet<>(Blocks.hardened_clay, 0, 1)));
   }

   private static void writeDefault(File file) {
      try {
         JsonWriter writer = new JsonWriter(new FileWriter(file));
         writer.setIndent("  ");
         writer.beginObject();
         writer.name("entries").beginArray();

         for (FalloutConfigJSON.FalloutEntry entry : entries) {
            writer.beginObject();
            entry.write(writer);
            writer.endObject();
         }

         writer.endArray();
         writer.endObject();
         writer.close();
      } catch (IOException var4) {
         var4.printStackTrace();
      }
   }

   private static List<FalloutConfigJSON.FalloutEntry> readConfig(File config) {
      try {
         JsonObject json = (JsonObject)gson.fromJson(new FileReader(config), JsonObject.class);
         JsonArray recipes = json.get("entries").getAsJsonArray();
         List<FalloutConfigJSON.FalloutEntry> conf = new ArrayList<>();

         for (JsonElement recipe : recipes) {
            conf.add(FalloutConfigJSON.FalloutEntry.readEntry(recipe));
         }

         return conf;
      } catch (Exception var6) {
         var6.printStackTrace();
         return null;
      }
   }

   static {
      matNames.put("grass", Material.grass);
      matNames.put("ground", Material.ground);
      matNames.put("wood", Material.wood);
      matNames.put("rock", Material.rock);
      matNames.put("iron", Material.iron);
      matNames.put("anvil", Material.anvil);
      matNames.put("water", Material.water);
      matNames.put("lava", Material.lava);
      matNames.put("leaves", Material.leaves);
      matNames.put("plants", Material.plants);
      matNames.put("vine", Material.vine);
      matNames.put("sponge", Material.sponge);
      matNames.put("cloth", Material.cloth);
      matNames.put("fire", Material.fire);
      matNames.put("sand", Material.sand);
      matNames.put("circuits", Material.circuits);
      matNames.put("carpet", Material.carpet);
      matNames.put("redstoneLight", Material.redstoneLight);
      matNames.put("tnt", Material.tnt);
      matNames.put("coral", Material.coral);
      matNames.put("ice", Material.ice);
      matNames.put("packedIce", Material.packedIce);
      matNames.put("snow", Material.snow);
      matNames.put("craftedSnow", Material.craftedSnow);
      matNames.put("cactus", Material.cactus);
      matNames.put("clay", Material.clay);
      matNames.put("gourd", Material.gourd);
      matNames.put("dragonEgg", Material.dragonEgg);
      matNames.put("portal", Material.portal);
      matNames.put("cake", Material.cake);
      matNames.put("web", Material.web);
   }

   public static class FalloutEntry {
      private Block matchesBlock = null;
      private int matchesMeta = -1;
      private Material matchesMaterial = null;
      private boolean matchesOpaque = false;
      private Tuple.Triplet<Block, Integer, Integer>[] primaryBlocks = null;
      private Tuple.Triplet<Block, Integer, Integer>[] secondaryBlocks = null;
      private double primaryChance = 1.0;
      private double minDist = 0.0;
      private double maxDist = 100.0;
      private double falloffStart = 0.9;
      private boolean isSolid = false;

      public FalloutConfigJSON.FalloutEntry clone() {
         FalloutConfigJSON.FalloutEntry entry = new FalloutConfigJSON.FalloutEntry();
         entry.mB(this.matchesBlock);
         entry.mM(this.matchesMeta);
         entry.mMa(this.matchesMaterial);
         entry.mO(this.matchesOpaque);
         entry.prim(this.primaryBlocks);
         entry.sec(this.secondaryBlocks);
         entry.min(this.minDist);
         entry.max(this.maxDist);
         entry.fo(this.falloffStart);
         entry.sol(this.isSolid);
         return entry;
      }

      public FalloutConfigJSON.FalloutEntry mB(Block block) {
         this.matchesBlock = block;
         return this;
      }

      public FalloutConfigJSON.FalloutEntry mM(int meta) {
         this.matchesMeta = meta;
         return this;
      }

      public FalloutConfigJSON.FalloutEntry mMa(Material mat) {
         this.matchesMaterial = mat;
         return this;
      }

      public FalloutConfigJSON.FalloutEntry mO(boolean opaque) {
         this.matchesOpaque = opaque;
         return this;
      }

      public FalloutConfigJSON.FalloutEntry prim(Tuple.Triplet<Block, Integer, Integer>... blocks) {
         this.primaryBlocks = blocks;
         return this;
      }

      public FalloutConfigJSON.FalloutEntry sec(Tuple.Triplet<Block, Integer, Integer>... blocks) {
         this.secondaryBlocks = blocks;
         return this;
      }

      public FalloutConfigJSON.FalloutEntry c(double chance) {
         this.primaryChance = chance;
         return this;
      }

      public FalloutConfigJSON.FalloutEntry min(double min) {
         this.minDist = min;
         return this;
      }

      public FalloutConfigJSON.FalloutEntry max(double max) {
         this.maxDist = max;
         return this;
      }

      public FalloutConfigJSON.FalloutEntry fo(double falloffStart) {
         this.falloffStart = falloffStart;
         return this;
      }

      public FalloutConfigJSON.FalloutEntry sol(boolean solid) {
         this.isSolid = solid;
         return this;
      }

      public boolean eval(World world, int x, int y, int z, Block b, int meta, double dist) {
         if (dist > this.maxDist || dist < this.minDist) {
            return false;
         } else if (this.matchesBlock != null && b != this.matchesBlock) {
            return false;
         } else if (this.matchesMaterial != null && b.getMaterial() != this.matchesMaterial) {
            return false;
         } else if (this.matchesMeta != -1 && meta != this.matchesMeta) {
            return false;
         } else if (this.matchesOpaque && !b.isOpaqueCube()) {
            return false;
         } else if (dist > this.maxDist * this.falloffStart
            && Math.abs(world.rand.nextGaussian())
               < Math.pow((dist - this.maxDist * this.falloffStart) / (this.maxDist - this.maxDist * this.falloffStart), 2.0) * 3.0) {
            return false;
         } else {
            RecipesCommon.MetaBlock conversion = this.chooseRandomOutcome(
               this.primaryChance != 1.0 && !(FalloutConfigJSON.rand.nextDouble() < this.primaryChance) ? this.secondaryBlocks : this.primaryBlocks
            );
            if (conversion == null) {
               return false;
            } else if (conversion.block == ModBlocks.sellafield_slaked && b == ModBlocks.sellafield_slaked && conversion.meta <= meta) {
               return false;
            } else if (conversion.block == ModBlocks.sellafield_bedrock && b == ModBlocks.sellafield_bedrock && conversion.meta <= meta) {
               return false;
            } else if (b == ModBlocks.sellafield_bedrock && conversion.block != ModBlocks.sellafield_bedrock) {
               return false;
            } else if (y == 0 && conversion.block != ModBlocks.sellafield_bedrock) {
               return false;
            } else {
               world.setBlock(x, y, z, conversion.block, conversion.meta, 3);
               return true;
            }
         }
      }

      private RecipesCommon.MetaBlock chooseRandomOutcome(Tuple.Triplet<Block, Integer, Integer>[] blocks) {
         if (blocks == null) {
            return null;
         } else {
            int weight = 0;

            for (Tuple.Triplet<Block, Integer, Integer> choice : blocks) {
               weight += choice.getZ();
            }

            int r = FalloutConfigJSON.rand.nextInt(weight);

            for (Tuple.Triplet<Block, Integer, Integer> choice : blocks) {
               r -= choice.getZ();
               if (r <= 0) {
                  return new RecipesCommon.MetaBlock(choice.getX(), choice.getY());
               }
            }

            return new RecipesCommon.MetaBlock(blocks[0].getX(), blocks[0].getY());
         }
      }

      public boolean isSolid() {
         return this.isSolid;
      }

      public void write(JsonWriter writer) throws IOException {
         if (this.matchesBlock != null) {
            writer.name("matchesBlock").value(Block.blockRegistry.getNameForObject(this.matchesBlock));
         }

         if (this.matchesMeta != -1) {
            writer.name("matchesMeta").value(this.matchesMeta);
         }

         if (this.matchesOpaque) {
            writer.name("mustBeOpaque").value(true);
         }

         if (this.matchesMaterial != null) {
            String matName = (String)FalloutConfigJSON.matNames.inverse().get(this.matchesMaterial);
            if (matName != null) {
               writer.name("matchesMaterial").value(matName);
            }
         }

         if (this.isSolid) {
            writer.name("restrictDepth").value(true);
         }

         if (this.primaryBlocks != null) {
            writer.name("primarySubstitution");
            writeMetaArray(writer, this.primaryBlocks);
         }

         if (this.secondaryBlocks != null) {
            writer.name("secondarySubstitutions");
            writeMetaArray(writer, this.secondaryBlocks);
         }

         if (this.primaryChance != 1.0) {
            writer.name("chance").value(this.primaryChance);
         }

         if (this.minDist != 0.0) {
            writer.name("minimumDistancePercent").value(this.minDist);
         }

         if (this.maxDist != 100.0) {
            writer.name("maximumDistancePercent").value(this.maxDist);
         }

         if (this.falloffStart != 0.9) {
            writer.name("falloffStartFactor").value(this.falloffStart);
         }
      }

      private static FalloutConfigJSON.FalloutEntry readEntry(JsonElement recipe) {
         FalloutConfigJSON.FalloutEntry entry = new FalloutConfigJSON.FalloutEntry();
         if (!recipe.isJsonObject()) {
            return null;
         } else {
            JsonObject obj = recipe.getAsJsonObject();
            if (obj.has("matchesBlock")) {
               entry.mB((Block)Block.blockRegistry.getObject(obj.get("matchesBlock").getAsString()));
            }

            if (obj.has("matchesMeta")) {
               entry.mM(obj.get("matchesMeta").getAsInt());
            }

            if (obj.has("mustBeOpaque")) {
               entry.mO(obj.get("mustBeOpaque").getAsBoolean());
            }

            if (obj.has("matchesMaterial")) {
               entry.mMa((Material)FalloutConfigJSON.matNames.get(obj.get("mustBeOpaque").getAsString()));
            }

            if (obj.has("restrictDepth")) {
               entry.sol(obj.get("restrictDepth").getAsBoolean());
            }

            if (obj.has("primarySubstitution")) {
               entry.prim(readMetaArray(obj.get("primarySubstitution")));
            }

            if (obj.has("secondarySubstitutions")) {
               entry.sec(readMetaArray(obj.get("secondarySubstitutions")));
            }

            if (obj.has("chance")) {
               entry.c(obj.get("chance").getAsDouble());
            }

            if (obj.has("minimumDistancePercent")) {
               entry.min(obj.get("minimumDistancePercent").getAsDouble());
            }

            if (obj.has("maximumDistancePercent")) {
               entry.max(obj.get("maximumDistancePercent").getAsDouble());
            }

            if (obj.has("falloffStartFactor")) {
               entry.fo(obj.get("falloffStartFactor").getAsDouble());
            }

            return entry;
         }
      }

      private static void writeMetaArray(JsonWriter writer, Tuple.Triplet<Block, Integer, Integer>[] array) throws IOException {
         writer.beginArray();
         writer.setIndent("");

         for (Tuple.Triplet<Block, Integer, Integer> meta : array) {
            writer.beginArray();
            writer.value(Block.blockRegistry.getNameForObject(meta.getX()));
            writer.value(meta.getY());
            writer.value(meta.getZ());
            writer.endArray();
         }

         writer.endArray();
         writer.setIndent("  ");
      }

      private static Tuple.Triplet<Block, Integer, Integer>[] readMetaArray(JsonElement jsonElement) {
         if (!jsonElement.isJsonArray()) {
            return null;
         } else {
            JsonArray array = jsonElement.getAsJsonArray();
            Tuple.Triplet<Block, Integer, Integer>[] metaArray = new Tuple.Triplet[array.size()];

            for (int i = 0; i < metaArray.length; i++) {
               JsonElement metaBlock = array.get(i);
               if (!metaBlock.isJsonArray()) {
                  throw new IllegalStateException("Could not read meta block " + metaBlock.toString());
               }

               JsonArray mBArray = metaBlock.getAsJsonArray();
               metaArray[i] = new Tuple.Triplet<>(
                  (Block)Block.blockRegistry.getObject(mBArray.get(0).getAsString()), mBArray.get(1).getAsInt(), mBArray.get(2).getAsInt()
               );
            }

            return metaArray;
         }
      }
   }
}
