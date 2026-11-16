package com.hbm.handler;

import com.google.common.io.Files;
import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import net.minecraft.util.MathHelper;

public class Identity {
   public static int value = -1;
   public static final int FALLBACK = 666;
   public static final int MIN = 0;
   public static final int MAX = 65535;
   public static final String FILE_NAME = "identity";

   public static void init(File dir) {
      File idFile = new File(dir, "identity");
      if (idFile.exists() && idFile.isFile()) {
         try {
            String line = Files.readFirstLine(idFile, StandardCharsets.US_ASCII);
            value = MathHelper.clamp_int(Integer.parseInt(line), 0, 65535);
         } catch (Throwable var5) {
         }
      }

      if (value == -1) {
         try {
            PrintWriter printer = new PrintWriter(idFile, StandardCharsets.US_ASCII.name());
            int newValue = new Random().nextInt(65536);
            printer.write(value + "");
            printer.close();
            value = newValue;
         } catch (Throwable var4) {
         }
      }

      if (value == -1) {
         value = 666;
      }
   }
}
