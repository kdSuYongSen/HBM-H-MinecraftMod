package com.hbm.render.item;

import com.hbm.items.weapon.ItemCustomMissile;
import com.hbm.render.util.MissileMultipart;
import com.hbm.render.util.MissilePronter;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.IItemRenderer.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public class ItemRenderMissile implements IItemRenderer {
   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      if (MissileMultipart.loadFromStruct(ItemCustomMissile.getStruct(item)) == null) {
         return false;
      } else {
         switch (type) {
            case EQUIPPED:
            case EQUIPPED_FIRST_PERSON:
            case ENTITY:
            case INVENTORY:
               return true;
            default:
               return false;
         }
      }
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return false;
   }

   public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
      MissileMultipart missile = MissileMultipart.loadFromStruct(ItemCustomMissile.getStruct(item));
      GL11.glPushMatrix();
      switch (type) {
         case EQUIPPED:
         case EQUIPPED_FIRST_PERSON:
         case ENTITY:
            double s = 0.2;
            GL11.glScaled(s, s, s);
            GL11.glTranslated(2.0, 0.0, 0.0);
            MissilePronter.prontMissile(missile, Minecraft.getMinecraft().renderEngine);
            break;
         case INVENTORY:
            double height = missile.getHeight();
            if (height == 0.0) {
               height = 4.0;
            }

            double size = 20.0;
            double scale = size / height;
            GL11.glTranslated(height / 2.0 * scale, 0.0, 0.0);
            GL11.glRotated(135.0, 0.0, 0.0, 1.0);
            GL11.glRotated(215.0, 1.0, 0.0, 0.0);
            GL11.glTranslated(7.0, 14.0, 0.0);
            GL11.glScaled(-scale, -scale, -scale);
            GL11.glRotatef((float)(System.currentTimeMillis() / 25L % 360L), 0.0F, -1.0F, 0.0F);
            MissilePronter.prontMissile(missile, Minecraft.getMinecraft().renderEngine);
      }

      GL11.glPopMatrix();
   }
}
