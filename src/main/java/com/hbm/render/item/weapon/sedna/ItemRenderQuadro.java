package com.hbm.render.item.weapon.sedna;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.main.ResourceManager;
import com.hbm.render.anim.HbmAnimations;
import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.lwjgl.opengl.GL11;

public class ItemRenderQuadro extends ItemRenderWeaponBase {
   protected static String label = ">> <<";

   @Override
   protected float getTurnMagnitude(ItemStack stack) {
      return ItemGunBaseNT.getIsAiming(stack) ? 2.5F : -0.25F;
   }

   @Override
   public void setupFirstPerson(ItemStack stack) {
      GL11.glTranslated(0.0, 0.0, 0.875);
      float offset = 0.8F;
      standardAimingTransform(stack, -2.5F * offset, -3.5F * offset, 2.5F * offset, -1.5F * offset, -3.0F * offset, 2.5F * offset);
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
      EntityPlayer player = Minecraft.getMinecraft().thePlayer;
      double scale = 1.75;
      GL11.glScaled(scale, scale, scale);
      double[] equip = HbmAnimations.getRelevantTransformation("EQUIP");
      double[] recoil = HbmAnimations.getRelevantTransformation("RECOIL");
      double[] reloadPush = HbmAnimations.getRelevantTransformation("RELOAD_PUSH");
      double[] reloadRotate = HbmAnimations.getRelevantTransformation("RELOAD_ROTATE");
      GL11.glTranslated(0.0, -1.0, -1.0);
      GL11.glRotated(equip[0], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, 1.0, 1.0);
      GL11.glTranslated(0.0, 0.0, recoil[2]);
      GL11.glTranslated(0.0, -1.0, -1.0);
      GL11.glRotated(reloadRotate[2], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, 1.0, 1.0);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.quadro_tex);
      ResourceManager.quadro.renderPart("Launcher");
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, -1.0, 0.0);
      GL11.glTranslated(0.0, 3.0, 0.0);
      GL11.glRotated(reloadPush[1] * 30.0, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -3.0, 0.0);
      GL11.glTranslated(0.0, 0.0, reloadPush[0] * 3.0);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.quadro_rocket_tex);
      ResourceManager.quadro.renderPart("Rockets");
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
      if (ItemGunBaseNT.prevAimingProgress >= 1.0F && ItemGunBaseNT.aimingProgress >= 1.0F) {
         GL11.glPushMatrix();
         GL11.glPushAttrib(64);
         GL11.glDisable(2896);
         GL11.glDisable(2884);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
         FontRenderer font = Minecraft.getMinecraft().fontRenderer;
         float f3 = 0.04F;
         GL11.glTranslatef(-0.375F, 2.25F, 0.875F);
         GL11.glRotated(180.0 + System.currentTimeMillis() / 2L % 360.0, 0.0, -1.0, 0.0);
         GL11.glTranslated(-(font.getStringWidth(label) / 2) * f3, 0.0, 0.0);
         GL11.glScalef(f3, -f3, f3);
         GL11.glNormal3f(0.0F, 0.0F, -1.0F * f3);
         font.drawString(label, 0, 0, new Color(0.0F, 1.0F, 1.0F).getRGB());
         GL11.glColor3f(1.0F, 1.0F, 1.0F);
         GL11.glEnable(2896);
         GL11.glPopAttrib();
         GL11.glPopMatrix();
         int brightness = player.worldObj
            .getLightBrightnessForSkyBlocks(MathHelper.floor_double(player.posX), MathHelper.floor_double(player.posY), MathHelper.floor_double(player.posZ), 0);
         int j = brightness % 65536;
         int k = brightness / 65536;
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, j / 1.0F, k / 1.0F);
      }

      GL11.glPushMatrix();
      GL11.glTranslated(-1.0, 0.75, 6.5);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glRotated(90.0 * gun.shotRand, 1.0, 0.0, 0.0);
      GL11.glScaled(0.75, 0.75, 0.75);
      renderMuzzleFlash(gun.lastShot[0], 150, 7.5);
      GL11.glPopMatrix();
   }

   @Override
   public void setupThirdPerson(ItemStack stack) {
      super.setupThirdPerson(stack);
      double scale = 7.5;
      GL11.glScaled(scale, scale, scale);
      GL11.glTranslated(0.0, -0.5, -0.25);
   }

   @Override
   public void setupInv(ItemStack stack) {
      super.setupInv(stack);
      double scale = 4.75;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(25.0, 1.0, 0.0, 0.0);
      GL11.glRotated(45.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, -1.0, 0.0);
   }

   @Override
   public void setupModTable(ItemStack stack) {
      double scale = -30.0;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, -1.125, 0.0);
   }

   @Override
   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.quadro_tex);
      ResourceManager.quadro.renderPart("Launcher");
      GL11.glShadeModel(7424);
      if (type == ItemRenderType.EQUIPPED) {
         EntityLivingBase ent = (EntityLivingBase)data[1];
         double shotRand = 0.0;
         long shot;
         if (ent == Minecraft.getMinecraft().thePlayer) {
            ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
            shot = gun.lastShot[0];
            shotRand = gun.shotRand;
         } else {
            shot = ItemRenderWeaponBase.flashMap.getOrDefault(ent, -1L);
            if (shot < 0L) {
               return;
            }
         }

         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 0.75, 2.0);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         GL11.glRotated(90.0 * shotRand, 1.0, 0.0, 0.0);
         GL11.glScaled(0.75, 0.75, 0.75);
         renderMuzzleFlash(shot, 150, 7.5);
         GL11.glPopMatrix();
      }
   }
}
