package com.hbm.util;

import io.netty.buffer.ByteBuf;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTSizeTracker;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;

public class BufferUtil {
   private static final Charset CHARSET = StandardCharsets.UTF_8;

   public static void writeString(ByteBuf buf, String value) {
      if (value == null) {
         buf.writeInt(-1);
      } else {
         buf.writeInt(value.getBytes(CHARSET).length);
         buf.writeBytes(value.getBytes(CHARSET));
      }
   }

   public static String readString(ByteBuf buf) {
      int count = buf.readInt();
      if (count < 0) {
         return null;
      } else {
         byte[] bytes = new byte[count];
         buf.readBytes(bytes);
         return new String(bytes, CHARSET);
      }
   }

   public static void writeIntArray(ByteBuf buf, int[] array) {
      buf.writeInt(array.length);

      for (int value : array) {
         buf.writeInt(value);
      }
   }

   public static int[] readIntArray(ByteBuf buf) {
      int length = buf.readInt();
      int[] array = new int[length];

      for (int i = 0; i < length; i++) {
         array[i] = buf.readInt();
      }

      return array;
   }

   public static void writeVec3(ByteBuf buf, Vec3 vector) {
      buf.writeBoolean(vector != null);
      if (vector != null) {
         buf.writeDouble(vector.xCoord);
         buf.writeDouble(vector.yCoord);
         buf.writeDouble(vector.zCoord);
      }
   }

   public static Vec3 readVec3(ByteBuf buf) {
      boolean vectorExists = buf.readBoolean();
      if (!vectorExists) {
         return null;
      } else {
         double x = buf.readDouble();
         double y = buf.readDouble();
         double z = buf.readDouble();
         return Vec3.createVectorHelper(x, y, z);
      }
   }

   public static void writeNBT(ByteBuf buf, NBTTagCompound compound) {
      if (compound != null) {
         byte[] nbtData = new byte[0];

         try {
            nbtData = CompressedStreamTools.compress(compound);
         } catch (IOException var4) {
            var4.printStackTrace();
         }

         buf.writeShort((short)nbtData.length);
         buf.writeBytes(nbtData);
      } else {
         buf.writeShort(-1);
      }
   }

   public static NBTTagCompound readNBT(ByteBuf buf) {
      short nbtLength = buf.readShort();
      if (nbtLength == -1) {
         return new NBTTagCompound();
      } else {
         byte[] tags = new byte[nbtLength];
         buf.readBytes(tags);

         try {
            return CompressedStreamTools.func_152457_a(tags, new NBTSizeTracker(2097152L));
         } catch (IOException var4) {
            var4.printStackTrace();
            return new NBTTagCompound();
         }
      }
   }

   public static void writeItemStack(ByteBuf buf, ItemStack item) {
      if (item == null) {
         buf.writeShort(-1);
      } else {
         buf.writeShort(Item.getIdFromItem(item.getItem()));
         buf.writeByte(item.stackSize);
         buf.writeShort(item.getItemDamage());
         NBTTagCompound nbtTagCompound = null;
         if (item.getItem().isDamageable() || item.getItem().getShareTag()) {
            nbtTagCompound = item.stackTagCompound;
         }

         writeNBT(buf, nbtTagCompound);
      }
   }

   public static ItemStack readItemStack(ByteBuf buf) {
      ItemStack item = null;
      short id = buf.readShort();
      if (id >= 0) {
         byte quantity = buf.readByte();
         short meta = buf.readShort();
         item = new ItemStack(Item.getItemById(id), quantity, meta);
         item.stackTagCompound = readNBT(buf);
      }

      return item;
   }
}
