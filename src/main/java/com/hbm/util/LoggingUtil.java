package com.hbm.util;

import com.hbm.main.MainRegistry;

public class LoggingUtil {
   public static final String ANSI_RESET = "\u001b[0m";
   public static final String ANSI_BLACK = "\u001b[30m";
   public static final String ANSI_RED = "\u001b[31m";
   public static final String ANSI_GREEN = "\u001b[32m";
   public static final String ANSI_YELLOW = "\u001b[33m";
   public static final String ANSI_BLUE = "\u001b[34m";
   public static final String ANSI_PURPLE = "\u001b[35m";
   public static final String ANSI_CYAN = "\u001b[36m";
   public static final String ANSI_WHITE = "\u001b[37m";

   public static void errorWithHighlight(String error) {
      MainRegistry.logger.error("\u001b[31m" + error + "\u001b[0m");
   }
}
