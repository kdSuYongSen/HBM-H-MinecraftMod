package com.hbm.handler;

import com.hbm.items.weapon.ItemCustomMissilePart;
import io.netty.buffer.ByteBuf;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class MissileStruct {
   public ItemCustomMissilePart warhead;
   public ItemCustomMissilePart fuselage;
   public ItemCustomMissilePart fins;
   public ItemCustomMissilePart thruster;

   public MissileStruct() {
   }

   public MissileStruct(ItemStack w, ItemStack f, ItemStack s, ItemStack t) {
      if (w != null && w.getItem() instanceof ItemCustomMissilePart) {
         this.warhead = (ItemCustomMissilePart)w.getItem();
      }

      if (f != null && f.getItem() instanceof ItemCustomMissilePart) {
         this.fuselage = (ItemCustomMissilePart)f.getItem();
      }

      if (s != null && s.getItem() instanceof ItemCustomMissilePart) {
         this.fins = (ItemCustomMissilePart)s.getItem();
      }

      if (t != null && t.getItem() instanceof ItemCustomMissilePart) {
         this.thruster = (ItemCustomMissilePart)t.getItem();
      }
   }

   public MissileStruct(Item w, Item f, Item s, Item t) {
      if (w instanceof ItemCustomMissilePart) {
         this.warhead = (ItemCustomMissilePart)w;
      }

      if (f instanceof ItemCustomMissilePart) {
         this.fuselage = (ItemCustomMissilePart)f;
      }

      if (s instanceof ItemCustomMissilePart) {
         this.fins = (ItemCustomMissilePart)s;
      }

      if (t instanceof ItemCustomMissilePart) {
         this.thruster = (ItemCustomMissilePart)t;
      }
   }

   public void writeToByteBuffer(ByteBuf buf) {
      if (this.warhead != null && this.warhead.type == ItemCustomMissilePart.PartType.WARHEAD) {
         buf.writeInt(Item.getIdFromItem(this.warhead));
      } else {
         buf.writeInt(0);
      }

      if (this.fuselage != null && this.fuselage.type == ItemCustomMissilePart.PartType.FUSELAGE) {
         buf.writeInt(Item.getIdFromItem(this.fuselage));
      } else {
         buf.writeInt(0);
      }

      if (this.fins != null && this.fins.type == ItemCustomMissilePart.PartType.FINS) {
         buf.writeInt(Item.getIdFromItem(this.fins));
      } else {
         buf.writeInt(0);
      }

      if (this.thruster != null && this.thruster.type == ItemCustomMissilePart.PartType.THRUSTER) {
         buf.writeInt(Item.getIdFromItem(this.thruster));
      } else {
         buf.writeInt(0);
      }
   }

   public static MissileStruct readFromByteBuffer(ByteBuf buf) {
      MissileStruct multipart = new MissileStruct();
      int w = buf.readInt();
      int f = buf.readInt();
      int s = buf.readInt();
      int t = buf.readInt();
      if (w != 0) {
         multipart.warhead = (ItemCustomMissilePart)Item.getItemById(w);
      }

      if (f != 0) {
         multipart.fuselage = (ItemCustomMissilePart)Item.getItemById(f);
      }

      if (s != 0) {
         multipart.fins = (ItemCustomMissilePart)Item.getItemById(s);
      }

      if (t != 0) {
         multipart.thruster = (ItemCustomMissilePart)Item.getItemById(t);
      }

      return multipart;
   }
}
