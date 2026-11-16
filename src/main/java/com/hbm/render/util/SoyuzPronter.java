package com.hbm.render.util;

import com.hbm.main.ResourceManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class SoyuzPronter {
   public static void prontSoyuz(int type) {
      if (type < SoyuzPronter.SoyuzSkin.values().length && type >= 0) {
         prontMain(type);
         prontBoosters(type);
      }
   }

   public static void prontMain(int type) {
      SoyuzPronter.SoyuzSkin skin = SoyuzPronter.SoyuzSkin.values()[type];
      GL11.glPushMatrix();
      GL11.glEnable(2884);
      GL11.glShadeModel(7425);
      TextureManager tex = Minecraft.getMinecraft().getTextureManager();
      tex.bindTexture(skin.engineblock);
      ResourceManager.soyuz.renderOnly(new String[]{"EngineBlock"});
      tex.bindTexture(skin.bottomstage);
      ResourceManager.soyuz.renderOnly(new String[]{"BottomStage"});
      tex.bindTexture(skin.topstage);
      ResourceManager.soyuz.renderOnly(new String[]{"TopStage"});
      tex.bindTexture(skin.payload);
      ResourceManager.soyuz.renderOnly(new String[]{"Payload"});
      tex.bindTexture(ResourceManager.soyuz_memento);
      ResourceManager.soyuz.renderOnly(new String[]{"Memento"});
      tex.bindTexture(skin.payloadblocks);
      ResourceManager.soyuz.renderOnly(new String[]{"PayloadBlocks"});
      tex.bindTexture(skin.les);
      ResourceManager.soyuz.renderOnly(new String[]{"LES"});
      tex.bindTexture(skin.lesthrusters);
      ResourceManager.soyuz.renderOnly(new String[]{"LESThrusters"});
      tex.bindTexture(skin.mainengines);
      ResourceManager.soyuz.renderOnly(new String[]{"MainEngines"});
      tex.bindTexture(skin.sideengines);
      ResourceManager.soyuz.renderOnly(new String[]{"SideEngines"});
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   public static void prontBoosters(int type) {
      SoyuzPronter.SoyuzSkin skin = SoyuzPronter.SoyuzSkin.values()[type];
      GL11.glPushMatrix();
      GL11.glEnable(2884);
      GL11.glShadeModel(7425);
      TextureManager tex = Minecraft.getMinecraft().getTextureManager();
      tex.bindTexture(skin.booster);
      ResourceManager.soyuz.renderOnly(new String[]{"Booster.000"});
      ResourceManager.soyuz.renderOnly(new String[]{"Booster.001"});
      ResourceManager.soyuz.renderOnly(new String[]{"Booster.002"});
      ResourceManager.soyuz.renderOnly(new String[]{"Booster.003"});
      tex.bindTexture(skin.mainengines);
      ResourceManager.soyuz.renderOnly(new String[]{"BoosterEngines.000"});
      ResourceManager.soyuz.renderOnly(new String[]{"BoosterEngines.001"});
      ResourceManager.soyuz.renderOnly(new String[]{"BoosterEngines.002"});
      ResourceManager.soyuz.renderOnly(new String[]{"BoosterEngines.003"});
      tex.bindTexture(skin.boosterside);
      ResourceManager.soyuz.renderOnly(new String[]{"BoosterSide.000"});
      ResourceManager.soyuz.renderOnly(new String[]{"BoosterSide.001"});
      ResourceManager.soyuz.renderOnly(new String[]{"BoosterSide.002"});
      ResourceManager.soyuz.renderOnly(new String[]{"BoosterSide.003"});
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   public static void prontCapsule() {
      GL11.glPushMatrix();
      GL11.glShadeModel(7425);
      GL11.glEnable(2884);
      GL11.glEnable(2896);
      TextureManager tex = Minecraft.getMinecraft().getTextureManager();
      tex.bindTexture(ResourceManager.soyuz_module_dome_tex);
      ResourceManager.soyuz_module.renderPart("Dome");
      tex.bindTexture(ResourceManager.soyuz_module_lander_tex);
      ResourceManager.soyuz_module.renderPart("Capsule");
      tex.bindTexture(ResourceManager.soyuz_module_propulsion_tex);
      ResourceManager.soyuz_module.renderPart("Propulsion");
      tex.bindTexture(ResourceManager.soyuz_module_solar_tex);
      ResourceManager.soyuz_module.renderPart("Solar");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   public static enum SoyuzSkin {
      SOYUZ(
         ResourceManager.soyuz_engineblock,
         ResourceManager.soyuz_bottomstage,
         ResourceManager.soyuz_topstage,
         ResourceManager.soyuz_payload,
         ResourceManager.soyuz_payloadblocks,
         ResourceManager.soyuz_les,
         ResourceManager.soyuz_lesthrusters,
         ResourceManager.soyuz_mainengines,
         ResourceManager.soyuz_sideengines,
         ResourceManager.soyuz_booster,
         ResourceManager.soyuz_boosterside
      ),
      LUNA(
         ResourceManager.soyuz_luna_engineblock,
         ResourceManager.soyuz_luna_bottomstage,
         ResourceManager.soyuz_luna_topstage,
         ResourceManager.soyuz_luna_payload,
         ResourceManager.soyuz_luna_payloadblocks,
         ResourceManager.soyuz_luna_les,
         ResourceManager.soyuz_luna_lesthrusters,
         ResourceManager.soyuz_luna_mainengines,
         ResourceManager.soyuz_luna_sideengines,
         ResourceManager.soyuz_luna_booster,
         ResourceManager.soyuz_luna_boosterside
      ),
      AUTHENTIC(
         ResourceManager.soyuz_authentic_engineblock,
         ResourceManager.soyuz_authentic_bottomstage,
         ResourceManager.soyuz_authentic_topstage,
         ResourceManager.soyuz_authentic_payload,
         ResourceManager.soyuz_authentic_payloadblocks,
         ResourceManager.soyuz_authentic_les,
         ResourceManager.soyuz_authentic_lesthrusters,
         ResourceManager.soyuz_authentic_mainengines,
         ResourceManager.soyuz_authentic_sideengines,
         ResourceManager.soyuz_authentic_booster,
         ResourceManager.soyuz_authentic_boosterside
      );

      public ResourceLocation engineblock;
      public ResourceLocation bottomstage;
      public ResourceLocation topstage;
      public ResourceLocation payload;
      public ResourceLocation payloadblocks;
      public ResourceLocation les;
      public ResourceLocation lesthrusters;
      public ResourceLocation mainengines;
      public ResourceLocation sideengines;
      public ResourceLocation booster;
      public ResourceLocation boosterside;

      private SoyuzSkin(
         ResourceLocation engineblock,
         ResourceLocation bottomstage,
         ResourceLocation topstage,
         ResourceLocation payload,
         ResourceLocation payloadblocks,
         ResourceLocation les,
         ResourceLocation lesthrusters,
         ResourceLocation mainengines,
         ResourceLocation sideengines,
         ResourceLocation booster,
         ResourceLocation boosterside
      ) {
         this.engineblock = engineblock;
         this.bottomstage = bottomstage;
         this.topstage = topstage;
         this.payload = payload;
         this.payloadblocks = payloadblocks;
         this.les = les;
         this.lesthrusters = lesthrusters;
         this.mainengines = mainengines;
         this.sideengines = sideengines;
         this.booster = booster;
         this.boosterside = boosterside;
      }
   }
}
