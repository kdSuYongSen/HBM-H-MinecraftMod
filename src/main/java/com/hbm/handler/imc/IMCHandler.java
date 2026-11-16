package com.hbm.handler.imc;

import com.hbm.main.MainRegistry;
import cpw.mods.fml.common.event.FMLInterModComms.IMCMessage;
import java.util.HashMap;

@Deprecated
public abstract class IMCHandler {
   private static final HashMap<String, IMCHandler> handlers = new HashMap<>();

   public static void registerHandler(String name, IMCHandler handler) {
      handlers.put(name, handler);
   }

   public static IMCHandler getHandler(String name) {
      return handlers.get(name);
   }

   public abstract void process(IMCMessage var1);

   public void printError(IMCMessage message, String error) {
      MainRegistry.logger.error("[" + this.getClass().getSimpleName() + "] Error reading IMC message from " + message.getSender() + ": " + error);
   }
}
