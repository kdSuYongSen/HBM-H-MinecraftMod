package api.hbm.redstoneoverradio;

import java.util.Locale;

public interface IRORInteractive extends IRORInfo {
   String NAME_SEPARATOR = "!";
   String PARAM_SEPARATOR = ":";
   String EX_NULL = "Exception: Null Command";
   String EX_NAME = "Exception: Multiple Name Separators";
   String EX_FORMAT = "Exception: Parameter in Invalid Format";

   String runRORFunction(String var1, String[] var2);

   static String getCommand(String input) {
      if (input != null && !input.isEmpty()) {
         String[] parts = input.split("!");
         if (parts.length <= 0 || parts.length > 2) {
            throw new RORFunctionException("Exception: Multiple Name Separators");
         } else if (parts[0].isEmpty()) {
            throw new RORFunctionException("Exception: Null Command");
         } else {
            return parts[0].toLowerCase(Locale.US);
         }
      } else {
         throw new RORFunctionException("Exception: Null Command");
      }
   }

   static String[] getParams(String input) {
      if (input != null && !input.isEmpty()) {
         String[] parts = input.split("!");
         if (parts.length <= 0 || parts.length > 2) {
            throw new RORFunctionException("Exception: Multiple Name Separators");
         } else if (parts.length == 1) {
            return new String[0];
         } else {
            String paramList = parts[1];
            return paramList.split(":");
         }
      } else {
         throw new RORFunctionException("Exception: Null Command");
      }
   }

   static int parseInt(String val) {
      return parseInt(val, Integer.MIN_VALUE, Integer.MAX_VALUE);
   }

   static int parseInt(String val, int min, int max) {
      int result = 0;

      try {
         result = Integer.parseInt(val);
      } catch (Exception var7) {
         try {
            result = (int)Math.round(Double.parseDouble(val));
         } catch (Exception var6) {
            throw new RORFunctionException("Exception: Parameter in Invalid Format");
         }
      }

      if (result >= min && result <= max) {
         return result;
      } else {
         throw new RORFunctionException("Exception: Parameter in Invalid Format");
      }
   }

   static long parseLong(String val, long min, long max) {
      long result = 0L;

      try {
         result = Long.parseLong(val);
      } catch (Exception var10) {
         try {
            result = Math.round(Double.parseDouble(val));
         } catch (Exception var9) {
            throw new RORFunctionException("Exception: Parameter in Invalid Format");
         }
      }

      if (result >= min && result <= max) {
         return result;
      } else {
         throw new RORFunctionException("Exception: Parameter in Invalid Format");
      }
   }

   static boolean parseBool(String val) {
      String var1 = val.toLowerCase();
      switch (var1) {
         case "1":
         case "true":
         case "on":
            return true;
         case "0":
         case "false":
         case "off":
            return false;
         default:
            throw new RORFunctionException("Exception: Parameter in Invalid Format");
      }
   }
}
