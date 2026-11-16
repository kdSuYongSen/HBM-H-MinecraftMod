package com.hbm.render.util;

import com.hbm.main.MainRegistry;
import com.hbm.render.model.ModelArmorTailPeep;
import com.hbm.render.model.ModelArmorWings;
import com.hbm.render.model.ModelArmorWingsPheo;
import com.hbm.util.ShadyUtil;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderPlayerEvent.SetArmorModel;

public class RenderAccessoryUtility {
   private static ResourceLocation hbm = new ResourceLocation("hbm:textures/models/capes/CapeHbm3.png");
   private static ResourceLocation hbm2 = new ResourceLocation("hbm:textures/models/capes/CapeHbm2.png");
   private static ResourceLocation drillgon = new ResourceLocation("hbm:textures/models/capes/CapeDrillgon.png");
   private static ResourceLocation dafnik = new ResourceLocation("hbm:textures/models/capes/CapeDafnik.png");
   private static ResourceLocation lpkukin = new ResourceLocation("hbm:textures/models/capes/CapeShield.png");
   private static ResourceLocation vertice = new ResourceLocation("hbm:textures/models/capes/CapeVertice_2.png");
   private static ResourceLocation nostalgia2 = new ResourceLocation("hbm:textures/models/capes/CapeNostalgia2.png");
   private static ResourceLocation sam = new ResourceLocation("hbm:textures/models/capes/CapeSam.png");
   private static ResourceLocation hoboy = new ResourceLocation("hbm:textures/models/capes/CapeHoboy_mk3.png");
   private static ResourceLocation master = new ResourceLocation("hbm:textures/models/capes/CapeMaster.png");
   private static ResourceLocation mek = new ResourceLocation("hbm:textures/models/capes/CapeMek.png");
   private static ResourceLocation zippy = new ResourceLocation("hbm:textures/models/capes/CapeZippySqrl.png");
   private static ResourceLocation test = new ResourceLocation("hbm:textures/models/capes/CapeTest.png");
   private static ResourceLocation schrabby = new ResourceLocation("hbm:textures/models/capes/CapeSchrabbyAlt.png");
   private static ResourceLocation swiggs = new ResourceLocation("hbm:textures/models/capes/CapeSweatySwiggs.png");
   private static ResourceLocation doctor17 = new ResourceLocation("hbm:textures/models/capes/CapeDoctor17.png");
   private static ResourceLocation shimmeringblaze = new ResourceLocation("hbm:textures/models/capes/CapeBlaze.png");
   private static ResourceLocation blaze2 = new ResourceLocation("hbm:textures/models/capes/CapeBlaze2.png");
   private static ResourceLocation wiki = new ResourceLocation("hbm:textures/models/capes/CapeWiki.png");
   private static ResourceLocation leftnugget = new ResourceLocation("hbm:textures/models/capes/CapeLeftNugget.png");
   private static ResourceLocation rightnugget = new ResourceLocation("hbm:textures/models/capes/CapeRightNugget.png");
   private static ResourceLocation tankish = new ResourceLocation("hbm:textures/models/capes/CapeTankish.png");
   private static ResourceLocation frizzlefrazzle = new ResourceLocation("hbm:textures/models/capes/CapeFrizzleFrazzle.png");
   private static ResourceLocation vaer = new ResourceLocation("hbm:textures/models/capes/CapeVaer.png");
   private static ResourceLocation adam = new ResourceLocation("hbm:textures/models/capes/CapeAdam.png");
   private static ResourceLocation alcater = new ResourceLocation("hbm:textures/models/capes/CapeAlcater.png");
   private static ResourceLocation jame = new ResourceLocation("hbm:textures/models/capes/CapeJame.png");
   private static ModelBiped[] wingModels = new ModelBiped[10];
   private static ModelBiped axePackModel;
   private static ModelBiped tailModel;

   public static ResourceLocation getCloakFromPlayer(EntityPlayer player) {
      String uuid = player.getUniqueID().toString();
      String name = player.getDisplayName();
      if (uuid.equals(ShadyUtil.HbMinecraft)) {
         return MainRegistry.polaroidID == 11 ? hbm2 : hbm;
      } else if (uuid.equals(ShadyUtil.Drillgon)) {
         return drillgon;
      } else if (uuid.equals(ShadyUtil.Dafnik)) {
         return dafnik;
      } else if (uuid.equals(ShadyUtil.LPkukin)) {
         return lpkukin;
      } else if (uuid.equals(ShadyUtil.LordVertice)) {
         return vertice;
      } else if (uuid.equals(ShadyUtil.Dr_Nostalgia)) {
         return nostalgia2;
      } else if (uuid.equals(ShadyUtil.Samino2)) {
         return sam;
      } else if (uuid.equals(ShadyUtil.Hoboy03new)) {
         return hoboy;
      } else if (uuid.equals(ShadyUtil.Dragon59MC)) {
         return master;
      } else if (uuid.equals(ShadyUtil.Steelcourage)) {
         return mek;
      } else if (uuid.equals(ShadyUtil.ZippySqrl)) {
         return zippy;
      } else if (uuid.equals(ShadyUtil.Schrabby)) {
         return schrabby;
      } else if (uuid.equals(ShadyUtil.SweatySwiggs)) {
         return swiggs;
      } else if (uuid.equals(ShadyUtil.Doctor17) || uuid.equals(ShadyUtil.Doctor17PH)) {
         return doctor17;
      } else if (uuid.equals(ShadyUtil.ShimmeringBlaze)) {
         return MainRegistry.polaroidID == 11 ? blaze2 : shimmeringblaze;
      } else if (uuid.equals(ShadyUtil.FifeMiner)) {
         return leftnugget;
      } else if (uuid.equals(ShadyUtil.lag_add)) {
         return rightnugget;
      } else if (uuid.equals(ShadyUtil.Tankish)) {
         return tankish;
      } else if (uuid.equals(ShadyUtil.FrizzleFrazzle)) {
         return frizzlefrazzle;
      } else if (uuid.equals(ShadyUtil.Ma118)) {
         return vaer;
      } else if (uuid.equals(ShadyUtil.Adam29Adam29)) {
         return adam;
      } else if (uuid.equals(ShadyUtil.Alcater)) {
         return alcater;
      } else if (uuid.equals(ShadyUtil.ege444)) {
         return jame;
      } else if (ShadyUtil.contributors.contains(uuid)) {
         return wiki;
      } else {
         return name.startsWith("Player") ? test : null;
      }
   }

   public static void renderWings(SetArmorModel event, int mode) {
      if (wingModels[mode] == null) {
         wingModels[mode] = new ModelArmorWings(mode);
      }

      RenderPlayer renderer = event.renderer;
      ModelBiped model = renderer.modelArmor;
      EntityPlayer player = event.entityPlayer;
      wingModels[mode].isSneak = model.isSneak;
      float interp = event.partialRenderTick;
      float yawHead = player.prevRotationYawHead + (player.rotationYawHead - player.prevRotationYawHead) * interp;
      float yawOffset = player.prevRenderYawOffset + (player.renderYawOffset - player.prevRenderYawOffset) * interp;
      float yaw = yawHead - yawOffset;
      float yawWrapped = MathHelper.wrapAngleTo180_float(yawHead - yawOffset);
      float pitch = player.rotationPitch;
      wingModels[mode].render(event.entityPlayer, 0.0F, 0.0F, yawWrapped, yaw, pitch, 0.0625F);
   }

   public static void renderAxePack(SetArmorModel event) {
      if (axePackModel == null) {
         axePackModel = new ModelArmorWingsPheo();
      }

      RenderPlayer renderer = event.renderer;
      ModelBiped model = renderer.modelArmor;
      EntityPlayer player = event.entityPlayer;
      axePackModel.isSneak = model.isSneak;
      float interp = event.partialRenderTick;
      float yawHead = player.prevRotationYawHead + (player.rotationYawHead - player.prevRotationYawHead) * interp;
      float yawOffset = player.prevRenderYawOffset + (player.renderYawOffset - player.prevRenderYawOffset) * interp;
      float yaw = yawHead - yawOffset;
      float yawWrapped = MathHelper.wrapAngleTo180_float(yawHead - yawOffset);
      float pitch = player.rotationPitch;
      axePackModel.render(event.entityPlayer, 0.0F, 0.0F, yawWrapped, yaw, pitch, 0.0625F);
   }

   public static void renderFaggot(SetArmorModel event) {
      if (tailModel == null) {
         tailModel = new ModelArmorTailPeep();
      }

      RenderPlayer renderer = event.renderer;
      ModelBiped model = renderer.modelArmor;
      EntityPlayer player = event.entityPlayer;
      tailModel.isSneak = model.isSneak;
      float interp = event.partialRenderTick;
      float yawHead = player.prevRotationYawHead + (player.rotationYawHead - player.prevRotationYawHead) * interp;
      float yawOffset = player.prevRenderYawOffset + (player.renderYawOffset - player.prevRenderYawOffset) * interp;
      float yaw = yawHead - yawOffset;
      float yawWrapped = MathHelper.wrapAngleTo180_float(yawHead - yawOffset);
      float pitch = player.rotationPitch;
      tailModel.render(event.entityPlayer, 0.0F, 0.0F, yawWrapped, yaw, pitch, 0.0625F);
   }
}
