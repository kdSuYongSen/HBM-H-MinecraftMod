package com.hbm.render.item.weapon.sedna;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.mods.XWeaponModManager;
import com.hbm.main.ResourceManager;
import com.hbm.render.anim.HbmAnimations;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.lwjgl.opengl.GL11;

public class ItemRenderUziAkimbo extends ItemRenderWeaponBase {
   @Override
   public boolean isAkimbo(EntityLivingBase entity) {
      return true;
   }

   @Override
   protected float getTurnMagnitude(ItemStack stack) {
      return ItemGunBaseNT.getIsAiming(stack) ? 2.5F : -0.25F;
   }

   @Override
   public float getViewFOV(ItemStack stack, float fov) {
      float aimingProgress = ItemGunBaseNT.prevAimingProgress + (ItemGunBaseNT.aimingProgress - ItemGunBaseNT.prevAimingProgress) * interp;
      return fov * (1.0F - aimingProgress * 0.33F);
   }

   @Override
   public void setupFirstPerson(ItemStack stack) {
      GL11.glTranslated(0.0, 0.0, 0.875);
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
      float offset = 0.8F;

      for (int i = -1; i <= 1; i += 2) {
         int index = i == -1 ? 0 : 1;
         Minecraft.getMinecraft().renderEngine.bindTexture(this.isSaturnite(stack, index) ? ResourceManager.uzi_saturnite_tex : ResourceManager.uzi_tex);
         GL11.glPushMatrix();
         standardAimingTransform(stack, -2.25F * offset * i, -1.5F * offset, 2.5F * offset, 0.0, -0.546875, 1.0);
         double scale = 0.25;
         GL11.glScaled(scale, scale, scale);
         double[] equip = HbmAnimations.getRelevantTransformation("EQUIP", index);
         double[] stockFront = HbmAnimations.getRelevantTransformation("STOCKFRONT", index);
         double[] stockBack = HbmAnimations.getRelevantTransformation("STOCKBACK", index);
         double[] recoil = HbmAnimations.getRelevantTransformation("RECOIL", index);
         double[] lift = HbmAnimations.getRelevantTransformation("LIFT", index);
         double[] mag = HbmAnimations.getRelevantTransformation("MAG", index);
         double[] bullet = HbmAnimations.getRelevantTransformation("BULLET", index);
         double[] slide = HbmAnimations.getRelevantTransformation("SLIDE", index);
         double[] yeet = HbmAnimations.getRelevantTransformation("YEET", index);
         double[] speen = HbmAnimations.getRelevantTransformation("SPEEN", index);
         GL11.glTranslated(yeet[0], yeet[1], yeet[2]);
         GL11.glRotated(speen[0], 0.0, 0.0, i);
         GL11.glTranslated(0.0, -2.0, -4.0);
         GL11.glRotated(equip[0], 1.0, 0.0, 0.0);
         GL11.glTranslated(0.0, 2.0, 4.0);
         GL11.glTranslated(0.0, 0.0, -6.0);
         GL11.glRotated(lift[0], 1.0, 0.0, 0.0);
         GL11.glTranslated(0.0, 0.0, 6.0);
         GL11.glTranslated(0.0, 0.0, recoil[2]);
         GL11.glShadeModel(7425);
         ResourceManager.uzi.renderPart(index == 0 ? "GunMirror" : "Gun");
         boolean silenced = this.hasSilencer(stack, index);
         if (silenced) {
            ResourceManager.uzi.renderPart("Silencer");
         }

         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 0.3125, -5.75);
         GL11.glRotated(180.0 - stockFront[0], 1.0, 0.0, 0.0);
         GL11.glTranslated(0.0, -0.3125, 5.75);
         ResourceManager.uzi.renderPart("StockFront");
         GL11.glTranslated(0.0, -0.3125, -3.0);
         GL11.glRotated(-200.0 - stockBack[0], 1.0, 0.0, 0.0);
         GL11.glTranslated(0.0, 0.3125, 3.0);
         ResourceManager.uzi.renderPart("StockBack");
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 0.0, slide[2]);
         ResourceManager.uzi.renderPart("Slide");
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslated(mag[0], mag[1], mag[2]);
         ResourceManager.uzi.renderPart("Magazine");
         if (bullet[0] == 1.0) {
            ResourceManager.uzi.renderPart("Bullet");
         }

         GL11.glPopMatrix();
         if (!silenced) {
            double smokeScale = 0.5;
            GL11.glPushMatrix();
            GL11.glTranslated(0.0, 0.75, 8.5);
            GL11.glRotated(90.0, 0.0, 1.0, 0.0);
            GL11.glScaled(smokeScale, smokeScale, smokeScale);
            renderSmokeNodes(gun.getConfig(stack, index).smokeNodes, 0.75);
            GL11.glPopMatrix();
            GL11.glShadeModel(7424);
            GL11.glPushMatrix();
            GL11.glTranslated(0.0, 0.75, 8.5);
            GL11.glRotated(90.0, 0.0, 1.0, 0.0);
            GL11.glRotated(90.0 * gun.shotRand, 1.0, 0.0, 0.0);
            renderMuzzleFlash(gun.lastShot[index], 75, 7.5);
            GL11.glPopMatrix();
         }

         GL11.glPopMatrix();
      }
   }

   @Override
   public void setupThirdPerson(ItemStack stack) {
      super.setupThirdPerson(stack);
      GL11.glTranslated(0.0, 1.0, 1.0);
   }

   @Override
   public void setupThirdPersonAkimbo(ItemStack stack) {
      super.setupThirdPersonAkimbo(stack);
      GL11.glTranslated(0.0, 1.0, 1.0);
   }

   @Override
   public void setupInv(ItemStack stack) {
      GL11.glAlphaFunc(516, 0.0F);
      GL11.glEnable(3008);
      GL11.glScaled(1.0, 1.0, -1.0);
      GL11.glTranslated(8.0, 8.0, 0.0);
      double scale = 1.5;
      GL11.glScaled(scale, scale, scale);
   }

   @Override
   public void setupModTable(ItemStack stack) {
      double scale = -6.25;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, 1.0, -4.0);
   }

   @Override
   public void renderEquipped(ItemStack stack, Object... data) {
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(this.isSaturnite(stack, 1) ? ResourceManager.uzi_saturnite_tex : ResourceManager.uzi_tex);
      ResourceManager.uzi.renderPart("Gun");
      ResourceManager.uzi.renderPart("StockBack");
      ResourceManager.uzi.renderPart("StockFront");
      ResourceManager.uzi.renderPart("Slide");
      ResourceManager.uzi.renderPart("Magazine");
      boolean silenced = this.hasSilencer(stack, 1);
      if (silenced) {
         ResourceManager.uzi.renderPart("Silencer");
      }

      GL11.glShadeModel(7424);
      if (!silenced) {
         EntityLivingBase ent = (EntityLivingBase)data[1];
         double shotRand = 0.0;
         long shot;
         if (ent == Minecraft.getMinecraft().thePlayer) {
            ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
            shot = gun.lastShot[1];
            shotRand = gun.shotRand;
         } else {
            shot = ItemRenderWeaponBase.flashMap.getOrDefault(ent, -1L);
            if (shot < 0L) {
               return;
            }
         }

         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 0.75, 8.5);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         GL11.glRotated(90.0 * shotRand, 1.0, 0.0, 0.0);
         renderMuzzleFlash(shot, 75, 7.5);
         GL11.glPopMatrix();
      }
   }

   @Override
   public void renderEquippedAkimbo(ItemStack stack, EntityLivingBase ent) {
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(this.isSaturnite(stack, 0) ? ResourceManager.uzi_saturnite_tex : ResourceManager.uzi_tex);
      ResourceManager.uzi.renderPart("GunMirror");
      ResourceManager.uzi.renderPart("StockBack");
      ResourceManager.uzi.renderPart("StockFront");
      ResourceManager.uzi.renderPart("Slide");
      ResourceManager.uzi.renderPart("Magazine");
      boolean silenced = this.hasSilencer(stack, 0);
      if (silenced) {
         ResourceManager.uzi.renderPart("Silencer");
      }

      GL11.glShadeModel(7424);
      if (!silenced) {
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
         GL11.glTranslated(0.0, 0.75, 8.5);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         GL11.glRotated(90.0 * shotRand, 1.0, 0.0, 0.0);
         renderMuzzleFlash(shot, 75, 7.5);
         GL11.glPopMatrix();
      }
   }

   @Override
   public void renderModTable(ItemStack stack, int index) {
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(this.isSaturnite(stack, index) ? ResourceManager.uzi_saturnite_tex : ResourceManager.uzi_tex);
      ResourceManager.uzi.renderPart(index == 0 ? "GunMirror" : "Gun");
      ResourceManager.uzi.renderPart("StockBack");
      ResourceManager.uzi.renderPart("StockFront");
      ResourceManager.uzi.renderPart("Slide");
      ResourceManager.uzi.renderPart("Magazine");
      if (this.hasSilencer(stack, index)) {
         ResourceManager.uzi.renderPart("Silencer");
      }

      GL11.glShadeModel(7424);
   }

   @Override
   public void renderEntity(ItemStack stack) {
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      boolean silencer0 = this.hasSilencer(stack, 1);
      boolean silencer1 = this.hasSilencer(stack, 0);
      boolean anySilenced = silencer0 || silencer1;
      if (anySilenced) {
         GL11.glScaled(0.75, 0.75, 0.75);
      }

      GL11.glPushMatrix();
      GL11.glTranslated(-1.0, 1.0, 0.0);
      Minecraft.getMinecraft().renderEngine.bindTexture(this.isSaturnite(stack, 1) ? ResourceManager.uzi_saturnite_tex : ResourceManager.uzi_tex);
      ResourceManager.uzi.renderPart("Gun");
      ResourceManager.uzi.renderPart("StockBack");
      ResourceManager.uzi.renderPart("StockFront");
      ResourceManager.uzi.renderPart("Slide");
      ResourceManager.uzi.renderPart("Magazine");
      if (silencer0) {
         ResourceManager.uzi.renderPart("Silencer");
      }

      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(1.0, 1.0, 0.0);
      Minecraft.getMinecraft().renderEngine.bindTexture(this.isSaturnite(stack, 0) ? ResourceManager.uzi_saturnite_tex : ResourceManager.uzi_tex);
      ResourceManager.uzi.renderPart("GunMirror");
      ResourceManager.uzi.renderPart("StockBack");
      ResourceManager.uzi.renderPart("StockFront");
      ResourceManager.uzi.renderPart("Slide");
      ResourceManager.uzi.renderPart("Magazine");
      if (silencer1) {
         ResourceManager.uzi.renderPart("Silencer");
      }

      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
   }

   @Override
   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      boolean silencer0 = this.hasSilencer(stack, 1);
      boolean silencer1 = this.hasSilencer(stack, 0);
      boolean anySilenced = silencer0 || silencer1;
      GL11.glPushMatrix();
      GL11.glRotated(225.0, 0.0, 0.0, 1.0);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glRotated(25.0, 1.0, 0.0, 0.0);
      GL11.glRotated(45.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, 1.0, 0.0);
      if (anySilenced) {
         double scale = 0.625;
         GL11.glScaled(scale, scale, scale);
         GL11.glTranslated(0.0, 0.0, -4.0);
      }

      Minecraft.getMinecraft().renderEngine.bindTexture(this.isSaturnite(stack, 1) ? ResourceManager.uzi_saturnite_tex : ResourceManager.uzi_tex);
      ResourceManager.uzi.renderPart("Gun");
      ResourceManager.uzi.renderPart("StockBack");
      ResourceManager.uzi.renderPart("StockFront");
      ResourceManager.uzi.renderPart("Slide");
      ResourceManager.uzi.renderPart("Magazine");
      if (silencer0) {
         ResourceManager.uzi.renderPart("Silencer");
      }

      GL11.glPopMatrix();
      GL11.glTranslated(0.0, 0.0, 5.0);
      GL11.glPushMatrix();
      GL11.glRotated(225.0, 0.0, 0.0, 1.0);
      GL11.glRotated(-90.0, 0.0, 1.0, 0.0);
      GL11.glRotated(-90.0, 1.0, 0.0, 0.0);
      GL11.glRotated(25.0, 1.0, 0.0, 0.0);
      GL11.glRotated(-45.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, 1.0, 0.0);
      if (anySilenced) {
         double scale = 0.625;
         GL11.glScaled(scale, scale, scale);
         GL11.glTranslated(0.0, 0.0, -4.0);
      }

      Minecraft.getMinecraft().renderEngine.bindTexture(this.isSaturnite(stack, 0) ? ResourceManager.uzi_saturnite_tex : ResourceManager.uzi_tex);
      ResourceManager.uzi.renderPart("GunMirror");
      ResourceManager.uzi.renderPart("StockBack");
      ResourceManager.uzi.renderPart("StockFront");
      ResourceManager.uzi.renderPart("Slide");
      ResourceManager.uzi.renderPart("Magazine");
      if (silencer1) {
         ResourceManager.uzi.renderPart("Silencer");
      }

      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
   }

   public boolean hasSilencer(ItemStack stack, int cfg) {
      return XWeaponModManager.hasUpgrade(stack, cfg, 201);
   }

   public boolean isSaturnite(ItemStack stack, int cfg) {
      return XWeaponModManager.hasUpgrade(stack, cfg, 215);
   }
}
