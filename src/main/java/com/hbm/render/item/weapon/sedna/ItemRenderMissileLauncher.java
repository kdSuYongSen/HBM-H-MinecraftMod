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

public class ItemRenderMissileLauncher extends ItemRenderWeaponBase {
   protected static String label = "AUTO";

   @Override
   protected float getTurnMagnitude(ItemStack stack) {
      return ItemGunBaseNT.getIsAiming(stack) ? 2.5F : -0.5F;
   }

   @Override
   public void setupFirstPerson(ItemStack stack) {
      GL11.glTranslated(0.0, 0.0, 0.875);
      float offset = 0.8F;
      standardAimingTransform(stack, -1.5F * offset, -1.25F * offset, 0.5F * offset, -1.0F * offset, -1.25F * offset, 0.0F * offset);
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
      EntityPlayer player = Minecraft.getMinecraft().thePlayer;
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.missile_launcher_tex);
      double scale = 0.5;
      GL11.glScaled(scale, scale, scale);
      double[] equip = HbmAnimations.getRelevantTransformation("EQUIP");
      double[] barrel = HbmAnimations.getRelevantTransformation("BARREL");
      double[] open = HbmAnimations.getRelevantTransformation("OPEN");
      double[] missile = HbmAnimations.getRelevantTransformation("MISSILE");
      GL11.glTranslated(0.0, -2.0, -2.0);
      GL11.glRotated(equip[0], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, 2.0, 2.0);
      GL11.glShadeModel(7425);
      ResourceManager.missile_launcher.renderPart("Launcher");
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.25, 1.6875);
      GL11.glRotated(open[0], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -0.25, -1.6875);
      ResourceManager.missile_launcher.renderPart("Front");
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, barrel[2]);
      ResourceManager.missile_launcher.renderPart("Barrel");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(missile[0], missile[1], missile[2]);
      ResourceManager.missile_launcher.renderPart("Missile");
      GL11.glPopMatrix();
      GL11.glPopMatrix();
      if (ItemGunBaseNT.prevAimingProgress >= 1.0F && ItemGunBaseNT.aimingProgress >= 1.0F) {
         GL11.glPushMatrix();
         GL11.glPushAttrib(64);
         GL11.glDisable(2896);
         GL11.glDisable(2884);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
         FontRenderer font = Minecraft.getMinecraft().fontRenderer;
         float f3 = 0.04F;
         GL11.glTranslatef(0.9375F, 2.25F, -0.5625F + font.getStringWidth(label) / 2 * f3);
         GL11.glScalef(f3, -f3, f3);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         GL11.glNormal3f(0.0F, 0.0F, -1.0F * f3);
         float variance = 0.7F + player.getRNG().nextFloat() * 0.3F;
         font.drawString(label, 0, 0, new Color(variance, 0.0F, 0.0F).getRGB());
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

      GL11.glShadeModel(7424);
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.0, 6.75);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glRotated(gun.shotRand * 90.0, 1.0, 0.0, 0.0);
      GL11.glScaled(0.75, 0.75, 0.75);
      renderMuzzleFlash(gun.lastShot[0], 75, 7.5);
      GL11.glPopMatrix();
   }

   @Override
   public void setupThirdPerson(ItemStack stack) {
      super.setupThirdPerson(stack);
      double scale = 2.5;
      GL11.glScaled(scale, scale, scale);
      GL11.glTranslated(0.0, -0.5, -2.0);
   }

   @Override
   public void setupInv(ItemStack stack) {
      super.setupInv(stack);
      double scale = 1.5;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(25.0, 1.0, 0.0, 0.0);
      GL11.glRotated(45.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, -0.5, 0.0);
   }

   @Override
   public void setupModTable(ItemStack stack) {
      double scale = -10.0;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, -1.0, 0.0);
   }

   @Override
   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
      GL11.glEnable(2896);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.missile_launcher_tex);
      ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
      GL11.glShadeModel(7425);
      ResourceManager.missile_launcher.renderPart("Launcher");
      ResourceManager.missile_launcher.renderPart("Barrel");
      ResourceManager.missile_launcher.renderPart("Front");
      if (gun.getConfig(stack, 0).getReceivers(stack)[0].getMagazine(stack).getAmount(stack, null) > 0) {
         ResourceManager.missile_launcher.renderPart("Missile");
      }

      GL11.glShadeModel(7424);
      if (type == ItemRenderType.EQUIPPED) {
         EntityLivingBase ent = (EntityLivingBase)data[1];
         double shotRand = 0.0;
         long shot;
         if (ent == Minecraft.getMinecraft().thePlayer) {
            shot = gun.lastShot[0];
            shotRand = gun.shotRand;
         } else {
            shot = ItemRenderWeaponBase.flashMap.getOrDefault(ent, -1L);
            if (shot < 0L) {
               return;
            }
         }

         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 1.0, 6.75);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         GL11.glRotated(shotRand * 90.0, 1.0, 0.0, 0.0);
         GL11.glScaled(0.75, 0.75, 0.75);
         renderMuzzleFlash(shot, 75, 7.5);
         GL11.glPopMatrix();
      }
   }
}
