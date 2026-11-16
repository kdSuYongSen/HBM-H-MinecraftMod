package com.hbm.render.item.weapon.sedna;

import com.hbm.items.armor.IPAMelee;
import com.hbm.items.armor.IPAWeaponsProvider;
import com.hbm.main.ResourceManager;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.lwjgl.opengl.GL11;

public class ItemRenderPAMelee extends ItemRenderWeaponBase {
   @Override
   public boolean isAkimbo(EntityLivingBase entity) {
      return true;
   }

   @Override
   protected float getSwayMagnitude(ItemStack stack) {
      return 2.0F;
   }

   @Override
   protected float getSwayPeriod(ItemStack stack) {
      return 0.5F;
   }

   @Override
   public void setupFirstPerson(ItemStack stack) {
      IPAMelee component = IPAWeaponsProvider.getMeleeComponentClient();
      if (component != null) {
         component.setupFirstPerson(stack);
      }
   }

   @Override
   public void renderFirstPerson(ItemStack stack) {
      IPAMelee component = IPAWeaponsProvider.getMeleeComponentClient();
      if (component != null) {
         component.renderFirstPerson(stack);
      }
   }

   @Override
   public void setupThirdPerson(ItemStack stack) {
   }

   @Override
   public void setupThirdPersonAkimbo(ItemStack stack) {
   }

   @Override
   public void setupInv(ItemStack stack) {
      GL11.glAlphaFunc(516, 0.0F);
      GL11.glEnable(3008);
      GL11.glScaled(1.0, 1.0, -1.0);
      GL11.glTranslated(8.0, 8.0, 0.0);
      double scale = 2.5;
      GL11.glScaled(scale, scale, scale);
   }

   @Override
   public void setupModTable(ItemStack stack) {
      double scale = -12.5;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, -0.5, 1.0);
   }

   @Override
   public void renderInv(ItemStack stack) {
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.ncrpa_arm);
      GL11.glPushMatrix();
      double scale = 0.3125;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(135.0, 0.0, 0.0, 1.0);
      GL11.glRotated(135.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(0.0, -5.5, 0.0);
      GL11.glTranslated(-3.5, 0.0, 0.0);
      ResourceManager.armor_ncr.renderPart("Leftarm");
      GL11.glTranslated(7.0, 1.0, -1.0);
      ResourceManager.armor_ncr.renderPart("RightArm");
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
   }

   @Override
   public void renderOther(ItemStack stack, ItemRenderType type, Object... data) {
      if (type != ItemRenderType.EQUIPPED) {
         GL11.glEnable(2896);
         GL11.glShadeModel(7425);
         Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.ncrpa_arm);
         GL11.glPushMatrix();
         double scale = 0.3125;
         GL11.glScaled(scale, scale, scale);
         GL11.glRotated(90.0, 1.0, 0.0, 0.0);
         GL11.glTranslated(0.0, -5.5, 0.0);
         GL11.glTranslated(-2.0, 0.0, 0.0);
         ResourceManager.armor_ncr.renderPart("Leftarm");
         GL11.glTranslated(4.0, 0.0, 0.0);
         ResourceManager.armor_ncr.renderPart("RightArm");
         GL11.glPopMatrix();
         GL11.glShadeModel(7424);
      }
   }
}
