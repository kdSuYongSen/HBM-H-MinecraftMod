package com.hbm.render.item;

import com.hbm.main.ResourceManager;
import com.hbm.render.anim.HbmAnimations;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.IItemRenderer.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public class ItemRenderBoltgun implements IItemRenderer {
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
      return type == ItemRenderType.ENTITY && (helper == ItemRendererHelper.ENTITY_ROTATION || helper == ItemRendererHelper.ENTITY_BOBBING);
   }

   public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
      GL11.glPushMatrix();
      EntityPlayer player = Minecraft.getMinecraft().thePlayer;
      GL11.glEnable(2884);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.boltgun_tex);
      switch (type) {
         case EQUIPPED:
            double scale = 0.25;
            GL11.glScaled(scale, scale, scale);
            GL11.glRotated(10.0, 0.0, 1.0, 0.0);
            GL11.glRotated(10.0, 0.0, 0.0, 1.0);
            GL11.glRotated(10.0, 1.0, 0.0, 0.0);
            GL11.glTranslated(1.5, -0.25, 1.0);
            break;
         case EQUIPPED_FIRST_PERSON:
            double s0 = 0.15;
            GL11.glTranslated(0.5, 0.35, -0.25);
            GL11.glRotated(15.0, 0.0, 0.0, 1.0);
            GL11.glRotated(80.0, 0.0, 1.0, 0.0);
            GL11.glScaled(s0, s0, s0);
            GL11.glPushMatrix();
            double[] anim = HbmAnimations.getRelevantTransformation("RECOIL");
            GL11.glTranslated(0.0, 0.0, -anim[0]);
            if (anim[0] != 0.0) {
               player.isSwingInProgress = false;
            }

            ResourceManager.boltgun.renderPart("Barrel");
            GL11.glPopMatrix();
            break;
         case ENTITY:
            double s1 = 0.1;
            GL11.glScaled(s1, s1, s1);
            break;
         case INVENTORY:
            GL11.glEnable(3008);
            GL11.glEnable(2896);
            double s = 1.75;
            GL11.glTranslated(7.0, 10.0, 0.0);
            GL11.glRotated(-90.0, 0.0, 1.0, 0.0);
            GL11.glRotated(-135.0, 1.0, 0.0, 0.0);
            GL11.glScaled(s, s, -s);
      }

      ResourceManager.boltgun.renderPart("Gun");
      if (type != ItemRenderType.EQUIPPED_FIRST_PERSON) {
         ResourceManager.boltgun.renderPart("Barrel");
      }

      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }
}
