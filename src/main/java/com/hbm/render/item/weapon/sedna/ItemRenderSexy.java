package com.hbm.render.item.weapon.sedna;

import com.hbm.interfaces.NotableComments;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.main.ResourceManager;
import com.hbm.render.anim.HbmAnimations;
import com.hbm.util.BobMathUtil;
import com.hbm.util.Vec3NT;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.lwjgl.opengl.GL11;

@NotableComments
public class ItemRenderSexy extends ItemRenderWeaponBase {
   protected ResourceLocation texture;

   public ItemRenderSexy(ResourceLocation texture) {
      this.texture = texture;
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
      float offset = 0.8F;
      standardAimingTransform(stack, -1.0F * offset, -0.75F * offset, 3.0F * offset, -0.5, -0.5, 2.0);
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
      double scale = 0.375;
      GL11.glScaled(scale, scale, scale);
      boolean doesCycle = HbmAnimations.getRelevantAnim(0) != null && HbmAnimations.getRelevantAnim(0).animation.getBus("CYCLE") != null;
      boolean reloading = HbmAnimations.getRelevantAnim(0) != null && HbmAnimations.getRelevantAnim(0).animation.getBus("BELT") != null;
      boolean useShellCount = HbmAnimations.getRelevantAnim(0) != null && HbmAnimations.getRelevantAnim(0).animation.getBus("SHELLS") != null;
      boolean girldinner = HbmAnimations.getRelevantAnim(0) != null && HbmAnimations.getRelevantAnim(0).animation.getBus("BOTTLE") != null;
      double[] equip = HbmAnimations.getRelevantTransformation("EQUIP");
      double[] lower = HbmAnimations.getRelevantTransformation("LOWER");
      double[] recoil = HbmAnimations.getRelevantTransformation("RECOIL");
      double[] cycle = HbmAnimations.getRelevantTransformation("CYCLE");
      double[] barrel = HbmAnimations.getRelevantTransformation("BARREL");
      double[] hood = HbmAnimations.getRelevantTransformation("HOOD");
      double[] lever = HbmAnimations.getRelevantTransformation("LEVER");
      double[] belt = HbmAnimations.getRelevantTransformation("BELT");
      double[] mag = HbmAnimations.getRelevantTransformation("MAG");
      double[] magRot = HbmAnimations.getRelevantTransformation("MAGROT");
      double[] shellCount = HbmAnimations.getRelevantTransformation("SHELLS");
      double[] bottle = HbmAnimations.getRelevantTransformation("BOTTLE");
      double[] sippy = HbmAnimations.getRelevantTransformation("SIP");
      GL11.glShadeModel(7425);
      if (girldinner) {
         GL11.glPushMatrix();
         GL11.glTranslated(bottle[0], bottle[1], bottle[2]);
         GL11.glTranslated(0.0, 2.0, 0.0);
         GL11.glRotated(sippy[0], 1.0, 0.0, 0.0);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         GL11.glRotated(-15.0, 1.0, 0.0, 0.0);
         GL11.glTranslated(0.0, -2.0, 0.0);
         GL11.glScaled(1.5, 1.5, 1.5);
         Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.whiskey_tex);
         ResourceManager.whiskey.renderAll();
         GL11.glPopMatrix();
      }

      Minecraft.getMinecraft().renderEngine.bindTexture(this.texture);
      GL11.glTranslated(0.0, -1.0, -8.0);
      GL11.glRotated(equip[0], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, 1.0, 8.0);
      GL11.glTranslated(0.0, 0.0, -6.0);
      GL11.glRotated(lower[0], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, 0.0, 6.0);
      GL11.glTranslated(0.0, 0.0, recoil[2]);
      ResourceManager.sexy.renderPart("Gun");
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, barrel[2]);
      ResourceManager.sexy.renderPart("Barrel");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, -0.375);
      GL11.glScaled(1.0, 1.0, 1.0 + 0.457247371 * barrel[2]);
      GL11.glTranslated(0.0, 0.0, 0.375);
      ResourceManager.sexy.renderPart("RecoilSpring");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.4375, -2.875);
      GL11.glRotated(hood[0], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -0.4375, 2.875);
      ResourceManager.sexy.renderPart("Hood");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.46875, -6.875);
      GL11.glRotated(lever[2] * 60.0, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -0.46875, 6.875);
      ResourceManager.sexy.renderPart("Lever");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, -6.75);
      GL11.glScaled(1.0, 1.0, 1.0 - lever[2] * 0.25);
      GL11.glTranslated(0.0, 0.0, 6.75);
      ResourceManager.sexy.renderPart("LockSpring");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(mag[0], mag[1], mag[2]);
      GL11.glTranslated(0.0, -1.0, 0.0);
      GL11.glRotated(magRot[2], 0.0, 0.0, 1.0);
      GL11.glTranslated(0.0, 1.0, 0.0);
      ResourceManager.sexy.renderPart("Magazine");
      double p = 0.0625;
      double x = p * 17.0;
      double y = p * -26.0;
      double angle = 0.0;
      Vec3NT vec = new Vec3NT(0.0, 0.4375, 0.0);
      double[] anglesLoaded = new double[]{0.0, 0.0, 20.0, 20.0, 50.0, 60.0, 70.0};
      double[] anglesUnloaded = new double[]{0.0, -10.0, -50.0, -60.0, -60.0, 0.0, 0.0};
      double reloadProgress = !reloading ? 1.0 : belt[0];
      double cycleProgress = !doesCycle ? 1.0 : cycle[0];
      double[][] shells = new double[anglesLoaded.length][3];

      for (int i = 0; i < anglesLoaded.length; i++) {
         shells[i][0] = x;
         shells[i][1] = y;
         shells[i][2] = angle - 90.0;
         double delta = BobMathUtil.interp(anglesUnloaded[i], anglesLoaded[i], reloadProgress);
         angle += delta;
         vec.rotateAroundZDeg(-delta);
         x += vec.xCoord;
         y += vec.yCoord;
      }

      int shellAmount = useShellCount ? (int)shellCount[0] : gun.getConfig(stack, 0).getReceivers(stack)[0].getMagazine(stack).getAmount(stack, null);

      for (int i = 0; i < shells.length - 1; i++) {
         double[] prevShell = shells[i];
         double[] nextShell = shells[i + 1];
         renderShell(prevShell[0], nextShell[0], prevShell[1], nextShell[1], prevShell[2], nextShell[2], shells.length - i < shellAmount + 2, cycleProgress);
      }

      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, 8.0);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glRotated(90.0 * gun.shotRand, 1.0, 0.0, 0.0);
      renderMuzzleFlash(gun.lastShot[0], 150, 7.5);
      GL11.glPopMatrix();
   }

   @Override
   public void setupThirdPerson(ItemStack stack) {
      super.setupThirdPerson(stack);
      double scale = 1.75;
      GL11.glScaled(scale, scale, scale);
      GL11.glTranslated(1.0, 1.0, 6.0);
   }

   @Override
   public void setupInv(ItemStack stack) {
      super.setupInv(stack);
      double scale = 1.375;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(25.0, 1.0, 0.0, 0.0);
      GL11.glRotated(45.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, 0.5, 0.25);
   }

   @Override
   public void setupModTable(ItemStack stack) {
      double scale = -9.5;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, 0.0, 0.0);
   }

   @Override
   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(this.texture);
      ResourceManager.sexy.renderPart("Gun");
      ResourceManager.sexy.renderPart("Barrel");
      ResourceManager.sexy.renderPart("RecoilSpring");
      ResourceManager.sexy.renderPart("Hood");
      ResourceManager.sexy.renderPart("Lever");
      ResourceManager.sexy.renderPart("LockSpring");
      ResourceManager.sexy.renderPart("Magazine");
      double p = 0.0625;
      renderShell(p * 0.0, p * -6.0, 90.0, true);
      renderShell(p * 5.0, p * 1.0, 30.0, true);
      renderShell(p * 12.0, p * -1.0, -30.0, true);
      renderShell(p * 17.0, p * -6.0, -60.0, true);
      renderShell(p * 17.0, p * -13.0, -90.0, true);
      renderShell(p * 17.0, p * -20.0, -90.0, true);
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
         GL11.glTranslated(0.0, 0.0, 8.0);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         GL11.glRotated(90.0 * shotRand, 1.0, 0.0, 0.0);
         renderMuzzleFlash(shot, 150, 7.5);
         GL11.glPopMatrix();
      }
   }

   public static void renderShell(double x0, double x1, double y0, double y1, double rot0, double rot1, boolean shell, double interp) {
      renderShell(BobMathUtil.interp(x0, x1, interp), BobMathUtil.interp(y0, y1, interp), BobMathUtil.interp(rot0, rot1, interp), shell);
   }

   public static void renderShell(double x, double y, double rot, boolean shell) {
      GL11.glPushMatrix();
      GL11.glTranslated(x, 0.375 + y, 0.0);
      GL11.glRotated(rot, 0.0, 0.0, 1.0);
      GL11.glTranslated(0.0, -0.375, 0.0);
      ResourceManager.sexy.renderPart("Belt");
      if (shell) {
         ResourceManager.sexy.renderPart("Shell");
      }

      GL11.glPopMatrix();
   }
}
