package com.hbm.render.item.weapon.sedna;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.factory.XFactoryCatapult;
import com.hbm.main.ResourceManager;
import com.hbm.render.anim.HbmAnimations;
import com.hbm.render.util.RenderMiscEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.lwjgl.opengl.GL11;

public class ItemRenderFatMan extends ItemRenderWeaponBase {
   protected static String label = "AUTO";

   @Override
   protected float getTurnMagnitude(ItemStack stack) {
      return ItemGunBaseNT.getIsAiming(stack) ? 2.5F : -0.5F;
   }

   @Override
   public float getViewFOV(ItemStack stack, float fov) {
      float aimingProgress = ItemGunBaseNT.prevAimingProgress + (ItemGunBaseNT.aimingProgress - ItemGunBaseNT.prevAimingProgress) * interp;
      return fov * (1.0F - aimingProgress * 0.33F);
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
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.fatman_tex);
      double scale = 0.5;
      GL11.glScaled(scale, scale, scale);
      boolean isLoaded = gun.getConfig(stack, 0).getReceivers(stack)[0].getMagazine(stack).getAmount(stack, null) > 0;
      double[] equip = HbmAnimations.getRelevantTransformation("EQUIP");
      double[] lid = HbmAnimations.getRelevantTransformation("LID");
      double[] nuke = HbmAnimations.getRelevantTransformation("NUKE");
      double[] piston = HbmAnimations.getRelevantTransformation("PISTON");
      double[] handle = HbmAnimations.getRelevantTransformation("HANDLE");
      double[] gauge = HbmAnimations.getRelevantTransformation("GAUGE");
      GL11.glTranslated(0.0, 1.0, -2.0);
      GL11.glRotated(equip[0], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -1.0, 2.0);
      GL11.glShadeModel(7425);
      ResourceManager.fatman.renderPart("Launcher");
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, handle[2]);
      ResourceManager.fatman.renderPart("Handle");
      GL11.glTranslated(0.4375, -0.875, 0.0);
      GL11.glRotated(gauge[2], 0.0, 0.0, 1.0);
      GL11.glTranslated(-0.4375, 0.875, 0.0);
      ResourceManager.fatman.renderPart("Gauge");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.25, 0.125, 0.0);
      GL11.glRotated(lid[2], 0.0, 0.0, 1.0);
      GL11.glTranslated(-0.25, -0.125, 0.0);
      ResourceManager.fatman.renderPart("Lid");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, piston[2]);
      if (!isLoaded && piston[2] == 0.0) {
         GL11.glTranslated(0.0, 0.0, 3.0);
      }

      ResourceManager.fatman.renderPart("Piston");
      GL11.glPopMatrix();
      if (isLoaded || nuke[0] != 0.0 || nuke[1] != 0.0 || nuke[2] != 0.0) {
         GL11.glPushMatrix();
         GL11.glTranslated(nuke[0], nuke[1], nuke[2]);
         this.renderNuke(gun.getConfig(stack, 0).getReceivers(stack)[0].getMagazine(stack).getType(stack, null));
         GL11.glPopMatrix();
      }

      GL11.glShadeModel(7424);
   }

   @Override
   public void setupThirdPerson(ItemStack stack) {
      super.setupThirdPerson(stack);
      double scale = 2.5;
      GL11.glScaled(scale, scale, scale);
      GL11.glTranslated(-0.5, 0.5, -3.0);
   }

   @Override
   public void setupInv(ItemStack stack) {
      super.setupInv(stack);
      double scale = 1.375;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(25.0, 1.0, 0.0, 0.0);
      GL11.glRotated(45.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, -0.5, 0.0);
   }

   @Override
   public void setupModTable(ItemStack stack) {
      double scale = -8.75;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
   }

   @Override
   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
      GL11.glEnable(2896);
      ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
      boolean isLoaded = gun.getConfig(stack, 0).getReceivers(stack)[0].getMagazine(stack).getAmount(stack, null) > 0;
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.fatman_tex);
      GL11.glShadeModel(7425);
      ResourceManager.fatman.renderPart("Launcher");
      ResourceManager.fatman.renderPart("Handle");
      ResourceManager.fatman.renderPart("Gauge");
      ResourceManager.fatman.renderPart("Lid");
      if (!isLoaded) {
         GL11.glTranslated(0.0, 0.0, 3.0);
      }

      ResourceManager.fatman.renderPart("Piston");
      if (isLoaded) {
         this.renderNuke(gun.getConfig(stack, 0).getReceivers(stack)[0].getMagazine(stack).getType(stack, null));
      }

      GL11.glShadeModel(7424);
   }

   public void renderNuke(Object type) {
      if (type == XFactoryCatapult.nuke_balefire) {
         renderBalefire(interp);
      } else {
         Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.fatman_mininuke_tex);
         ResourceManager.fatman.renderPart("MiniNuke");
      }
   }

   public static void renderBalefire(float interp) {
      Minecraft mc = Minecraft.getMinecraft();
      mc.renderEngine.bindTexture(ResourceManager.fatman_balefire_tex);
      ResourceManager.fatman.renderPart("MiniNuke");
      mc.renderEngine.bindTexture(RenderMiscEffects.glintBF);
      mc.entityRenderer.disableLightmap(interp);
      float scale = 2.0F;
      float r = 0.0F;
      float g = 0.8F;
      float b = 0.15F;
      float speed = -6.0F;
      float glintColor = 0.76F;
      int layers = 3;
      GL11.glPushMatrix();
      float offset = mc.thePlayer.ticksExisted + interp;
      GL11.glDisable(2896);
      GL11.glEnable(3042);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDepthFunc(514);
      GL11.glBlendFunc(768, 1);
      GL11.glDepthMask(false);

      for (int k = 0; k < layers; k++) {
         GL11.glColor4f(r * glintColor, g * glintColor, b * glintColor, 1.0F);
         GL11.glMatrixMode(5890);
         GL11.glLoadIdentity();
         float movement = offset * (0.001F + k * 0.003F) * speed;
         GL11.glScalef(scale, scale, scale);
         GL11.glRotatef(30.0F - k * 60.0F, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(0.0F, movement, 0.0F);
         GL11.glMatrixMode(5888);
         ResourceManager.fatman.renderPart("MiniNuke");
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glMatrixMode(5890);
      GL11.glDepthMask(true);
      GL11.glLoadIdentity();
      GL11.glMatrixMode(5888);
      GL11.glEnable(2896);
      GL11.glDisable(3042);
      GL11.glDepthFunc(515);
      GL11.glPopMatrix();
      mc.entityRenderer.enableLightmap(interp);
   }
}
