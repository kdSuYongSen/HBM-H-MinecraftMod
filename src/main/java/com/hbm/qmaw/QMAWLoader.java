package com.hbm.qmaw;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.hbm.interfaces.NotableComments;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.recipes.loader.SerializableRecipe;
import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map.Entry;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.FileResourcePack;
import net.minecraft.client.resources.FolderResourcePack;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.LanguageManager;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.item.ItemStack;

@NotableComments
public class QMAWLoader implements IResourceManagerReloadListener {
   public static final HashSet<File> registeredModFiles = new HashSet<>();
   public static final Gson gson = new Gson();
   public static final JsonParser parser = new JsonParser();
   public static HashMap<String, QuickManualAndWiki> qmaw = new HashMap<>();
   public static HashMap<RecipesCommon.ComparableStack, QuickManualAndWiki> triggers = new HashMap<>();
   public static List<QuickManualAndWiki> sortedPages = new ArrayList<>();
   public static final QMAWLoader.QMAWComparator COMPARATOR = new QMAWLoader.QMAWComparator();

   public void onResourceManagerReload(IResourceManager resMan) {
      long timestamp = System.currentTimeMillis();
      MainRegistry.logger.info("[QMAW] Reloading manual...");
      init();
      MainRegistry.logger.info("[QMAW] Loaded " + qmaw.size() + " manual entries! (" + (System.currentTimeMillis() - timestamp) + "ms)");
   }

   public static void registerModFileURL(File file) {
      registeredModFiles.add(file);
   }

   public static void init() {
      qmaw.clear();
      triggers.clear();
      agonyEngine();
      sortedPages.clear();

      for (QuickManualAndWiki page : qmaw.values()) {
         if (!page.noIndex) {
            sortedPages.add(page);
         }
      }

      sortedPages.sort(COMPARATOR);
   }

   public static void agonyEngine() {
      for (File modFile : registeredModFiles) {
         logJarAttempt(modFile.getName());
         dissectZip(modFile);
      }

      File devEnvManualFolder = new File(
         Minecraft.getMinecraft().mcDataDir.getAbsolutePath().replace("/eclipse/.".replace('/', File.separatorChar), "")
            + "/src/main/resources/assets/hbm/manual".replace('/', File.separatorChar)
      );
      if (devEnvManualFolder.exists() && devEnvManualFolder.isDirectory()) {
         MainRegistry.logger.info("[QMAW] Exploring " + devEnvManualFolder.getAbsolutePath());
         dissectManualFolder(devEnvManualFolder);
      }

      ResourcePackRepository repo = Minecraft.getMinecraft().getResourcePackRepository();

      for (Object o : repo.getRepositoryEntries()) {
         net.minecraft.client.resources.ResourcePackRepository.Entry entry = (net.minecraft.client.resources.ResourcePackRepository.Entry)o;
         IResourcePack pack = entry.getResourcePack();
         logPackAttempt(pack.getPackName());
         if (pack instanceof FileResourcePack) {
            dissectZip(((FileResourcePack)pack).resourcePackFile);
         }

         if (pack instanceof FolderResourcePack) {
            dissectFolder(((FolderResourcePack)pack).resourcePackFile);
         }
      }
   }

   public static void logJarAttempt(String name) {
      MainRegistry.logger.info("[QMAW] Dissecting jar " + name);
   }

   public static void logPackAttempt(String name) {
      MainRegistry.logger.info("[QMAW] Dissecting resource " + name);
   }

   public static void logFoundManual(String name) {
      MainRegistry.logger.info("[QMAW] Found manual " + name);
   }

   public static void dissectZip(File zipFile) {
      if (zipFile == null) {
         MainRegistry.logger.info("[QMAW] Pack file does not exist!");
      } else {
         ZipFile zip = null;

         try {
            zip = new ZipFile(zipFile);
            Enumeration<? extends ZipEntry> enumerator = zip.entries();

            while (enumerator.hasMoreElements()) {
               ZipEntry entry = enumerator.nextElement();
               String name = entry.getName();
               if (name.startsWith("assets/hbm/manual/") && name.endsWith(".json")) {
                  InputStream fileStream = zip.getInputStream(entry);
                  InputStreamReader reader = new InputStreamReader(fileStream, StandardCharsets.UTF_8);

                  try {
                     JsonObject obj = (JsonObject)parser.parse(reader);
                     String manName = name.replace("assets/hbm/manual/", "");
                     registerJson(manName, obj);
                     reader.close();
                     logFoundManual(manName);
                  } catch (Exception var18) {
                     MainRegistry.logger.info("[QMAW] Error reading manual " + name + ": " + var18);
                  }
               }
            }
         } catch (Exception var19) {
            MainRegistry.logger.info("[QMAW] Error dissecting zip " + zipFile.getName() + ": " + var19);
         } finally {
            try {
               if (zip != null) {
                  zip.close();
               }
            } catch (Exception var17) {
            }
         }
      }
   }

   public static void dissectFolder(File folder) {
      File manualFolder = new File(folder, "/assets/hbm/manual");
      if (manualFolder.exists() && manualFolder.isDirectory()) {
         dissectManualFolder(manualFolder);
      }
   }

   public static void dissectManualFolder(File folder) {
      File[] files = folder.listFiles();

      for (File file : files) {
         String name = file.getName();
         if (file.isFile() && name.endsWith(".json")) {
            try {
               InputStreamReader reader = new InputStreamReader(Files.newInputStream(file.toPath()), StandardCharsets.UTF_8);
               JsonObject obj = (JsonObject)parser.parse(reader);
               logFoundManual(name);
               registerJson(name, obj);
            } catch (Exception var9) {
               MainRegistry.logger.info("[QMAW] Error reading manual " + name + ": " + var9);
            }
         } else if (file.isDirectory()) {
            dissectManualFolder(file);
         }
      }
   }

   public static void registerJson(String file, JsonObject json) {
      String name = json.get("name").getAsString();
      if (QMAWLoader.qmaw.containsKey(name)) {
         MainRegistry.logger.info("[QMAW] Overriding existing entry " + file);
      }

      QuickManualAndWiki qmaw = new QuickManualAndWiki(name);
      if (json.has("icon")) {
         qmaw.setIcon(SerializableRecipe.readItemStack(json.get("icon").getAsJsonArray()));
      }

      JsonObject title = json.get("title").getAsJsonObject();

      for (Entry<String, JsonElement> part : title.entrySet()) {
         qmaw.addTitle(part.getKey(), part.getValue().getAsString());
      }

      JsonObject content = json.get("content").getAsJsonObject();

      for (Entry<String, JsonElement> part : content.entrySet()) {
         qmaw.addLang(part.getKey(), part.getValue().getAsString());
      }

      for (JsonElement element : json.get("trigger").getAsJsonArray()) {
         ItemStack trigger = SerializableRecipe.readItemStack(element.getAsJsonArray());
         if (trigger != null && trigger.getItem() != ModItems.nothing) {
            QMAWLoader.triggers.put(new RecipesCommon.ComparableStack(trigger).makeSingular(), qmaw);
         } else {
            MainRegistry.logger.info("[QMAW] Manual " + file + " references nonexistant trigger " + element.toString());
         }
      }

      if (json.has("noindex") && json.get("noindex").getAsBoolean()) {
         qmaw.noIndex();
      }

      if (!qmaw.contents.isEmpty()) {
         QMAWLoader.qmaw.put(name, qmaw);
      }
   }

   public static class QMAWComparator implements Comparator<QuickManualAndWiki> {
      public int compare(QuickManualAndWiki o1, QuickManualAndWiki o2) {
         LanguageManager lang = Minecraft.getMinecraft().getLanguageManager();
         return o1.getTitle(lang).compareTo(o2.getTitle(lang));
      }
   }
}
