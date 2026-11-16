package com.hbm.render.item.weapon.sedna;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.mods.XWeaponModManager;
import com.hbm.main.ResourceManager;
import com.hbm.render.anim.HbmAnimations;
import java.nio.Buffer;
import java.nio.DoubleBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.lwjgl.opengl.GL11;

public class ItemRenderMAS36 extends ItemRenderWeaponBase {
   private static DoubleBuffer buf = null;

   @Override
   protected float getTurnMagnitude(ItemStack stack) {
      return ItemGunBaseNT.getIsAiming(stack) ? 2.5F : -0.5F;
   }

   @Override
   public float getViewFOV(ItemStack stack, float fov) {
      float aimingProgress = ItemGunBaseNT.prevAimingProgress + (ItemGunBaseNT.aimingProgress - ItemGunBaseNT.prevAimingProgress) * interp;
      return fov * (1.0F - aimingProgress * (this.isScoped(stack) ? 0.66F : 0.33F));
   }

   @Override
   public void setupFirstPerson(ItemStack stack) {
      GL11.glTranslated(0.0, 0.0, 0.875);
      float offset = 0.8F;
      if (this.isScoped(stack)) {
         standardAimingTransform(stack, -1.5F * offset, -1.25F * offset, 1.75F * offset, -0.2, -0.734375, 1.125);
      } else {
         standardAimingTransform(stack, -1.5F * offset, -1.25F * offset, 1.75F * offset, 0.0, -0.5853125, 0.75);
      }
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      boolean isScoped = this.isScoped(stack);
      if (!isScoped || ItemGunBaseNT.prevAimingProgress != 1.0F || ItemGunBaseNT.aimingProgress != 1.0F) {
         if (buf == null) {
            buf = GLAllocation.createDirectByteBuffer(32).asDoubleBuffer();
         }

         ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
         Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.mas36_tex);
         double scale = 0.375;
         GL11.glScaled(scale, scale, scale);
         double[] equip = HbmAnimations.getRelevantTransformation("EQUIP");
         double[] lift = HbmAnimations.getRelevantTransformation("LIFT");
         double[] stock = HbmAnimations.getRelevantTransformation("STOCK");
         double[] recoil = HbmAnimations.getRelevantTransformation("RECOIL");
         double[] boltTurn = HbmAnimations.getRelevantTransformation("BOLT_TURN");
         double[] boltPull = HbmAnimations.getRelevantTransformation("BOLT_PULL");
         double[] bullet = HbmAnimations.getRelevantTransformation("BULLET");
         double[] showClip = HbmAnimations.getRelevantTransformation("SHOW_CLIP");
         double[] clip = HbmAnimations.getRelevantTransformation("CLIP");
         double[] bullets = HbmAnimations.getRelevantTransformation("BULLETS");
         double[] stab = HbmAnimations.getRelevantTransformation("STAB");
         GL11.glTranslated(0.0, -3.0, -3.0);
         GL11.glRotated(equip[0], 1.0, 0.0, 0.0);
         GL11.glRotated(lift[0], 1.0, 0.0, 0.0);
         GL11.glTranslated(0.0, 3.0, 3.0);
         GL11.glTranslated(stab[0], stab[1], stab[2]);
         GL11.glTranslated(0.0, 0.0, recoil[2]);
         GL11.glShadeModel(7425);
         ResourceManager.mas36.renderPart("Gun");
         if (this.hasBayonet(stack)) {
            ResourceManager.mas36.renderPart("Bayonet");
         }

         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 0.3125, -2.125);
         GL11.glRotated(stock[0], 1.0, 0.0, 0.0);
         GL11.glTranslated(0.0, -0.3125, 2.125);
         ResourceManager.mas36.renderPart("Stock");
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 1.15625, 0.0);
         GL11.glRotated(boltTurn[2], 0.0, 0.0, 1.0);
         GL11.glTranslated(0.0, -1.15625, 0.0);
         GL11.glTranslated(0.0, 0.0, boltPull[2]);
         ResourceManager.mas36.renderPart("Bolt");
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslated(bullet[0], bullet[1], bullet[2]);
         ResourceManager.mas36.renderPart("Bullet");
         GL11.glPopMatrix();
         if (isScoped) {
            ResourceManager.mas36.renderPart("Scope");
         }

         if (showClip[0] != 0.0) {
            GL11.glPushMatrix();
            GL11.glTranslated(clip[0], clip[1], clip[2]);
            ResourceManager.mas36.renderPart("Clip");
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            if (bullets[0] == 0.0) {
               GL11.glEnable(12288);
            }

            buf.put(new double[]{0.0, 1.0, 0.0, -0.5});
            ((Buffer)buf).rewind();
            GL11.glClipPlane(12288, buf);
            GL11.glTranslated(bullets[0], bullets[1], bullets[2]);
            ResourceManager.mas36.renderPart("Bullets");
            GL11.glDisable(12288);
            GL11.glPopMatrix();
         }

         double smokeScale = 0.25;
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 1.125, 8.0);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         GL11.glScaled(smokeScale, smokeScale, smokeScale);
         renderSmokeNodes(gun.getConfig(stack, 0).smokeNodes, 1.0);
         GL11.glPopMatrix();
         GL11.glShadeModel(7424);
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 1.0, 8.0);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         GL11.glRotated(90.0 * gun.shotRand, 1.0, 0.0, 0.0);
         GL11.glScaled(0.5, 0.5, 0.5);
         renderMuzzleFlash(gun.lastShot[0], 75, 7.5);
         GL11.glPopMatrix();
      }
   }

   @Override
   public void setupThirdPerson(ItemStack stack) {
      super.setupThirdPerson(stack);
      double scale = 1.5;
      GL11.glScaled(scale, scale, scale);
      GL11.glTranslated(0.0, 0.5, 3.0);
   }

   @Override
   public void setupInv(ItemStack stack) {
      super.setupInv(stack);
      double scale = 1.5;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(25.0, 1.0, 0.0, 0.0);
      GL11.glRotated(45.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(-0.5, 0.5, 0.0);
   }

   @Override
   public void setupModTable(ItemStack stack) {
      double scale = -7.5;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, -0.25, -2.5);
   }

   @Override
   public void renderModTable(ItemStack stack, int index) {
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.mas36_tex);
      ResourceManager.mas36.renderPart("Gun");
      ResourceManager.mas36.renderPart("Stock");
      ResourceManager.mas36.renderPart("Bolt");
      if (this.isScoped(stack)) {
         ResourceManager.mas36.renderPart("Scope");
      }

      if (this.hasBayonet(stack)) {
         ResourceManager.mas36.renderPart("Bayonet");
      }

      GL11.glShadeModel(7424);
   }

   @Override
   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.mas36_tex);
      ResourceManager.mas36.renderPart("Gun");
      ResourceManager.mas36.renderPart("Stock");
      ResourceManager.mas36.renderPart("Bolt");
      if (this.isScoped(stack)) {
         ResourceManager.mas36.renderPart("Scope");
      }

      if (type != ItemRenderType.EQUIPPED) {
         GL11.glTranslated(0.0, -1.0, -6.0);
      }

      if (this.hasBayonet(stack)) {
         ResourceManager.mas36.renderPart("Bayonet");
      }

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
         GL11.glTranslated(0.0, 1.0, 8.0);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         GL11.glRotated(90.0 * shotRand, 1.0, 0.0, 0.0);
         GL11.glScaled(0.5, 0.5, 0.5);
         renderMuzzleFlash(shot, 75, 10.0);
         GL11.glPopMatrix();
      }
   }

   public boolean isScoped(ItemStack stack) {
      return XWeaponModManager.hasUpgrade(stack, 0, 202);
   }

   public boolean hasBayonet(ItemStack stack) {
      return XWeaponModManager.hasUpgrade(stack, 0, 213);
   }
}
