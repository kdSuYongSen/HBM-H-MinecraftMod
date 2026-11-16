package com.hbm.module;

import com.hbm.config.ServerConfig;
import java.util.HashMap;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public interface IParse {
   IParse.EnumStatementReturn eval(IParse.ParseContext var1, String var2);

   void generateJumpPoints(IParse.ParseContext var1, String var2, int var3);

   public static enum EnumStatementReturn {
      OK(false),
      UNRECOGNIZED_COMMAND(true),
      END_TICK(false),
      SHUTDOWN(false),
      SKIP(false),
      UNDEFINED(true),
      STACK_EXCEEDED(true),
      PARAMETER_MISSING(true),
      PARAMETER_OOB(true),
      PARAMETER_PARSE_ERROR(true),
      NO_DESTINATION(true),
      ARITHMETIC_EXCEPTION(true),
      BUFFER_EMPTY(true);

      public final boolean error;

      private EnumStatementReturn(boolean error) {
         this.error = error;
      }
   }

   public static class ParseContext {
      public World world;
      public NBTTagCompound variables = new NBTTagCompound();
      public HashMap<String, Integer> jmp = new HashMap<>();
      private String buffer = "";
      private String[] stack = new String[ServerConfig.MAX_STACK_SIZE.get()];
      private int stackSize = 0;
      public String splitString = ";";
      public int clockSpeed = 1;
      public int current = 0;

      public ParseContext(World world) {
         this.world = world;

         for (int i = 0; i < this.stack.length; i++) {
            this.stack[i] = "";
         }
      }

      public String readBuffer() {
         return this.buffer;
      }

      public boolean writeBuffer(String buffer) {
         if (buffer.length() > ServerConfig.MAX_BUFFER_LENGTH.get()) {
            this.buffer = buffer.substring(0, ServerConfig.MAX_BUFFER_LENGTH.get());
            return false;
         } else {
            this.buffer = buffer;
            return true;
         }
      }

      public boolean push(String line) {
         if (this.stackSize >= this.stack.length) {
            return false;
         } else {
            if (line.length() > ServerConfig.MAX_BUFFER_LENGTH.get()) {
               line = line.substring(0, ServerConfig.MAX_BUFFER_LENGTH.get());
            }

            this.stack[this.stackSize] = line;
            this.stackSize++;
            return true;
         }
      }

      public String pop() {
         if (this.stackSize <= 0) {
            return null;
         } else {
            if (this.stackSize > this.stack.length) {
               this.stackSize = this.stack.length;
            }

            String ret = this.stack[this.stackSize - 1];
            this.stack[this.stackSize - 1] = "";
            this.stackSize--;
            return ret;
         }
      }

      public String peek() {
         if (this.stackSize <= 0) {
            return null;
         } else {
            if (this.stackSize > this.stack.length) {
               this.stackSize = this.stack.length;
            }

            return this.stack[this.stackSize - 1];
         }
      }

      public void turnOff() {
         this.clockSpeed = 1;
         this.current = 0;
         this.buffer = "";
         if (!this.variables.hasNoTags()) {
            this.variables = new NBTTagCompound();
         }
      }

      public void readFromNBT(NBTTagCompound nbt, String[] script, IParse parser) {
         this.current = nbt.getInteger("current");
         this.clockSpeed = nbt.getInteger("clockSpeed");
         this.buffer = nbt.getString("buffer");
         this.splitString = nbt.getString("splitString");
         this.variables = nbt.getCompoundTag("variables");
         this.stackSize = nbt.getInteger("stackSize");

         for (int i = 0; i < this.stack.length; i++) {
            this.stack[i] = nbt.getString("st" + i);
         }

         for (int i = 0; i < script.length; i++) {
            parser.generateJumpPoints(this, script[i], i);
         }
      }

      public void writeToNBT(NBTTagCompound nbt) {
         nbt.setInteger("current", this.current);
         nbt.setInteger("clockSpeed", this.clockSpeed);
         nbt.setString("buffer", this.buffer);
         nbt.setString("splitString", this.splitString);
         nbt.setTag("variables", this.variables);
         nbt.setInteger("stackSize", this.stackSize);

         for (int i = 0; i < this.stack.length; i++) {
            nbt.setString("st" + i, this.stack[i]);
         }
      }
   }
}
