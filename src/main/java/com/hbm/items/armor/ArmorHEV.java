package com.hbm.items.armor;

import com.hbm.extprop.HbmLivingProps;
import com.hbm.items.ModItems;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.model.ModelArmorHEV;
import com.hbm.render.tileentity.IItemRendererProvider;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import org.lwjgl.opengl.GL11;

public class ArmorHEV extends ArmorFSBPowered implements IItemRendererProvider {
   @SideOnly(Side.CLIENT)
   ModelArmorHEV[] models;
   private static long lastSurvey;
   private static float prevResult;
   private static float lastResult;

   public ArmorHEV(ArmorMaterial material, int slot, String texture, long maxPower, long chargeRate, long consumption, long drain) {
      super(material, slot, texture, maxPower, chargeRate, consumption, drain);
   }

   @SideOnly(Side.CLIENT)
   public ModelBiped getArmorModel(EntityLivingBase entityLiving, ItemStack itemStack, int armorSlot) {
      if (this.models == null) {
         this.models = new ModelArmorHEV[4];

         for (int i = 0; i < 4; i++) {
            this.models[i] = new ModelArmorHEV(i);
         }
      }

      return this.models[armorSlot];
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void handleOverlay(Pre event, EntityPlayer player) {
      if (hasFSBArmorIgnoreCharge(player) && player.inventory.armorInventory[2].getItem() == ModItems.hev_plate) {
         if (event.type == ElementType.ARMOR) {
            event.setCanceled(true);
            return;
         }

         if (event.type == ElementType.HEALTH) {
            event.setCanceled(true);
            this.renderOverlay(event, player);
            return;
         }
      }
   }

   private void renderOverlay(Pre event, EntityPlayer player) {
      float in = HbmLivingProps.getRadiation(player);
      float radiation = 0.0F;
      radiation = lastResult - prevResult;
      if (System.currentTimeMillis() >= lastSurvey + 1000L) {
         lastSurvey = System.currentTimeMillis();
         prevResult = lastResult;
         lastResult = in;
      }

      GL11.glPushMatrix();
      GL11.glEnable(3042);
      GL11.glDisable(2929);
      GL11.glDepthMask(false);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDisable(3008);
      ScaledResolution res = event.resolution;
      double scale = 2.0;
      GL11.glScaled(scale, scale, scale);
      int hX = (int)(8.0 / scale);
      int hY = (int)((res.getScaledHeight() - 18 - 2) / scale);
      int healthColor = player.getHealth() * 5.0F > 15.0F ? 16744448 : 16711680;
      Minecraft.getMinecraft().fontRenderer.drawString("+" + (int)(player.getHealth() * 5.0F), hX, hY, healthColor);
      double c = 0.0;

      for (int i = 0; i < 4; i++) {
         ItemStack armor = player.inventory.armorInventory[i];
         ArmorFSBPowered item = (ArmorFSBPowered)player.inventory.armorInventory[i].getItem();
         c += (double)item.getCharge(armor) / item.getMaxCharge(armor);
      }

      int aX = (int)(70.0 / scale);
      int aY = (int)((res.getScaledHeight() - 18 - 2) / scale);
      int armorColor = c * 25.0 > 15.0 ? 16744448 : 16711680;
      Minecraft.getMinecraft().fontRenderer.drawString("||" + (int)(c * 25.0), aX, aY, armorColor);
      String rad = "\u2622 [";

      for (int i = 0; i < 10; i++) {
         if (in / 100.0F > i) {
            int mid = (int)(in - i * 100);
            if (mid < 33) {
               rad = rad + "..";
            } else if (mid < 67) {
               rad = rad + "|.";
            } else {
               rad = rad + "||";
            }
         } else {
            rad = rad + " ";
         }
      }

      rad = rad + "]";
      int rX = (int)(8.0 / scale);
      int rY = (int)((res.getScaledHeight() - 40) / scale);
      int radColor = in < 800.0F ? 16744448 : 16711680;
      Minecraft.getMinecraft().fontRenderer.drawString(rad, rX, rY, radColor);
      GL11.glScaled(1.0 / scale, 1.0 / scale, 1.0 / scale);
      scale = 1.0;
      GL11.glScaled(scale, scale, scale);
      if (radiation > 0.0F) {
         int dX = (int)(32.0 / scale);
         int dY = (int)((res.getScaledHeight() - 55) / scale);
         String delta = "" + Math.round(radiation);
         if (radiation > 1000.0F) {
            delta = ">1000";
         } else if (radiation < 1.0F) {
            delta = "<1";
         }

         Minecraft.getMinecraft().fontRenderer.drawString(delta + " RAD/s", dX, dY, 16711680);
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glEnable(2929);
      GL11.glDepthMask(true);
      GL11.glPopMatrix();
      Minecraft.getMinecraft().renderEngine.bindTexture(Gui.icons);
   }

   @Override
   public Item getItemForRenderer() {
      return this;
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            ArmorFSB.setupRenderInv();
         }

         @Override
         public void renderNonInv() {
            ArmorFSB.setupRenderNonInv();
         }

         @Override
         public void renderCommon() {
            ArmorFSB.renderStandard(
               ResourceManager.armor_hev,
               ArmorHEV.this.armorType,
               ResourceManager.hev_helmet,
               ResourceManager.hev_chest,
               ResourceManager.hev_arm,
               ResourceManager.hev_leg,
               "Head",
               "Body",
               "LeftArm",
               "RightArm",
               "LeftLeg",
               "RightLeg",
               "LeftFoot",
               "RightFoot"
            );
         }
      };
   }
}
