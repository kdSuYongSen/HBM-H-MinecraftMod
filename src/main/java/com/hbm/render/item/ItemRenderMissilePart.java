package com.hbm.render.item;

import com.hbm.items.weapon.ItemCustomMissilePart;
import com.hbm.render.util.MissilePart;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.IItemRenderer.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public class ItemRenderMissilePart implements IItemRenderer {
   MissilePart part;

   public ItemRenderMissilePart() {
   }

   public ItemRenderMissilePart(MissilePart part) {
      this.part = part;
   }

   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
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

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return false;
   }

   public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
      if (this.part != null) {
         GL11.glPushMatrix();
         switch (type) {
            case EQUIPPED:
            case EQUIPPED_FIRST_PERSON:
               GL11.glTranslated(0.5, 0.0, 0.0);
            case ENTITY:
               double s = 0.4;
               GL11.glScaled(s, s, s);
               Minecraft.getMinecraft().renderEngine.bindTexture(this.part.texture);
               this.part.model.renderAll();
               break;
            case INVENTORY:
               double height = this.part.guiheight;
               if (height == 0.0) {
                  height = 4.0;
               }

               double size = 10.0;
               double scale = size / height;
               GL11.glTranslated(height / 2.0 * scale, 0.0, 0.0);
               GL11.glRotated(135.0, 0.0, 0.0, 1.0);
               GL11.glRotated(145.0, 1.0, 0.0, 0.0);
               if (this.part.type == ItemCustomMissilePart.PartType.WARHEAD) {
                  GL11.glTranslated(0.0, height / 8.0 * scale, 0.0);
               }

               if (this.part.type == ItemCustomMissilePart.PartType.FUSELAGE) {
                  GL11.glTranslated(0.0, height / 4.0 * scale, 0.0);
               }

               GL11.glTranslated(3.5, 14.0, 0.0);
               GL11.glScaled(-scale, -scale, -scale);
               GL11.glRotatef((float)(System.currentTimeMillis() / 25L % 360L), 0.0F, -1.0F, 0.0F);
               Minecraft.getMinecraft().renderEngine.bindTexture(this.part.texture);
               this.part.model.renderAll();
         }

         GL11.glPopMatrix();
      }
   }
}
