package com.hbm.handler;

import com.hbm.main.MainRegistry;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class HTTPHandler {
   public static List<String> capsule = new ArrayList<>();
   public static List<String> tipOfTheDay = new ArrayList<>();
   public static boolean newVersion = false;
   public static String versionNumber = "";

   public static void loadStats() {
      Thread versionChecker = new Thread("NTM Version Checker") {
         @Override
         public void run() {
            try {
               HTTPHandler.loadVersion();
               HTTPHandler.loadSoyuz();
               HTTPHandler.loadTips();
            } catch (IOException var2) {
               MainRegistry.logger.warn("Version checker failed!");
            }
         }
      };
      versionChecker.start();
   }

   private static void loadVersion() throws IOException {
      URL github = new URL("https://raw.githubusercontent.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/master/src/main/java/com/hbm/lib/RefStrings.java");
      BufferedReader in = new BufferedReader(new InputStreamReader(github.openStream()));
      MainRegistry.logger.info("Searching for new versions...");

      String line;
      while ((line = in.readLine()) != null) {
         if (line.contains("String VERSION")) {
            int begin = line.indexOf(34);
            int end = line.lastIndexOf(34);
            String sub = line.substring(begin + 1, end);
            newVersion = !"1.0.27 BETA (5863)".equals(sub);
            versionNumber = sub;
            MainRegistry.logger.info("Found version " + sub);
            break;
         }
      }

      MainRegistry.logger.info("Version checker ended.");
      in.close();
   }

   private static void loadSoyuz() throws IOException {
      URL github = new URL("https://gist.githubusercontent.com/HbmMods/a1cad71d00b6915945a43961d0037a43/raw/soyuz_holo");
      BufferedReader in = new BufferedReader(new InputStreamReader(github.openStream()));

      String line;
      while ((line = in.readLine()) != null) {
         capsule.add(line);
      }

      in.close();
   }

   private static void loadTips() throws IOException {
      URL github = new URL("https://gist.githubusercontent.com/HbmMods/a03c66ba160184e12f43de826b30c096/raw/tip_of_the_day");
      BufferedReader in = new BufferedReader(new InputStreamReader(github.openStream()));

      String line;
      while ((line = in.readLine()) != null) {
         tipOfTheDay.add(line);
      }

      in.close();
   }
}
