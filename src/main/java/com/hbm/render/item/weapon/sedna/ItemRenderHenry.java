package com.hbm.render.item.weapon.sedna;

import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.main.ResourceManager;
import com.hbm.render.anim.HbmAnimations;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.lwjgl.opengl.GL11;

public class ItemRenderHenry extends ItemRenderWeaponBase {
   public ResourceLocation texture;

   public ItemRenderHenry(ResourceLocation texture) {
      this.texture = texture;
   }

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
      standardAimingTransform(stack, -1.25F * offset, -1.0F * offset, 1.75F * offset, 0.0, -0.625, 1.0);
      float aimingProgress = ItemGunBaseNT.prevAimingProgress + (ItemGunBaseNT.aimingProgress - ItemGunBaseNT.prevAimingProgress) * interp;
      double r = -2.5 * aimingProgress;
      GL11.glRotated(r, 1.0, 0.0, 0.0);
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
      Minecraft.getMinecraft().renderEngine.bindTexture(this.texture);
      double scale = 0.375;
      GL11.glScaled(scale, scale, scale);
      double[] equip = HbmAnimations.getRelevantTransformation("EQUIP");
      double[] sight = HbmAnimations.getRelevantTransformation("SIGHT");
      double[] recoil = HbmAnimations.getRelevantTransformation("RECOIL");
      double[] hammer = HbmAnimations.getRelevantTransformation("HAMMER");
      double[] lever = HbmAnimations.getRelevantTransformation("LEVER");
      double[] turn = HbmAnimations.getRelevantTransformation("TURN");
      double[] lift = HbmAnimations.getRelevantTransformation("LIFT");
      double[] twist = HbmAnimations.getRelevantTransformation("TWIST");
      double[] bullet = HbmAnimations.getRelevantTransformation("BULLET");
      double[] yeet = HbmAnimations.getRelevantTransformation("YEET");
      double[] roll = HbmAnimations.getRelevantTransformation("ROLL");
      GL11.glShadeModel(7425);
      GL11.glTranslated(recoil[0] * 2.0, recoil[1], recoil[2]);
      GL11.glRotated(recoil[2] * 5.0, 1.0, 0.0, 0.0);
      GL11.glRotated(turn[2], 0.0, 0.0, 1.0);
      GL11.glTranslated(yeet[0], yeet[1], yeet[2]);
      GL11.glTranslated(0.0, 1.0, 0.0);
      GL11.glRotated(roll[2], 0.0, 0.0, 1.0);
      GL11.glTranslated(0.0, -1.0, 0.0);
      GL11.glTranslated(0.0, -4.0, 4.0);
      GL11.glRotated(lift[0], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, 4.0, -4.0);
      GL11.glTranslated(0.0, 2.0, -4.0);
      GL11.glRotated(equip[0], -1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -2.0, 4.0);
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.0, 8.0);
      GL11.glRotated(turn[2], 0.0, 0.0, -1.0);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      renderSmokeNodes(gun.getConfig(stack, 0).smokeNodes, 0.25);
      GL11.glPopMatrix();
      ResourceManager.henry.renderPart("Gun");
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.25, -0.1875);
      GL11.glRotated(sight[0], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -1.25, 0.1875);
      ResourceManager.henry.renderPart("Sight");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.625, -3.0);
      GL11.glRotated(-30.0 + hammer[0], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -0.625, 3.0);
      ResourceManager.henry.renderPart("Hammer");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.25, -2.3125);
      GL11.glRotated(lever[0], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -0.25, 2.3125);
      ResourceManager.henry.renderPart("Lever");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.0, 0.0);
      GL11.glRotated(twist[2], 0.0, 0.0, 1.0);
      GL11.glTranslated(0.0, -1.0, 0.0);
      ResourceManager.henry.renderPart("Front");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(bullet[0], bullet[1], bullet[2] - 1.0);
      ResourceManager.henry.renderPart("Bullet");
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.0, 8.0);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glRotated(90.0 * gun.shotRand, 1.0, 0.0, 0.0);
      renderMuzzleFlash(gun.lastShot[0], 75, 5.0);
      GL11.glPopMatrix();
   }

   @Override
   public void setupThirdPerson(ItemStack stack) {
      super.setupThirdPerson(stack);
      double scale = 1.75;
      GL11.glScaled(scale, scale, scale);
      GL11.glTranslated(0.0, 0.25, 3.0);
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
   }

   @Override
   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(this.texture);
      ResourceManager.henry.renderAll();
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
         renderMuzzleFlash(shot, 75, 5.0);
         GL11.glPopMatrix();
      }
   }
}
