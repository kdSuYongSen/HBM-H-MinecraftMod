package com.hbm.render.item;

import com.hbm.inventory.RecipesCommon;
import com.hbm.items.ModItems;
import com.hbm.main.ResourceManager;
import java.util.HashMap;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.IItemRenderer.ItemRendererHelper;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

public class ItemRenderMissileGeneric implements IItemRenderer {
   public static HashMap<RecipesCommon.ComparableStack, Consumer<TextureManager>> renderers = new HashMap<>();
   protected ItemRenderMissileGeneric.RenderMissileType type;

   public ItemRenderMissileGeneric(ItemRenderMissileGeneric.RenderMissileType type) {
      this.type = type;
   }

   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      switch (type) {
         case EQUIPPED:
         case EQUIPPED_FIRST_PERSON:
         case ENTITY:
         case INVENTORY:
            return true;
         default:
            return false;
      }
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return helper == ItemRendererHelper.ENTITY_BOBBING || helper == ItemRendererHelper.ENTITY_ROTATION;
   }

   public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
      Consumer<TextureManager> renderer = renderers.get(new RecipesCommon.ComparableStack(item).makeSingular());
      if (renderer != null) {
         GL11.glPushMatrix();
         double guiScale = 1.0;
         double guiOffset = 0.0;
         switch (this.type) {
            case TYPE_TIER0:
               guiScale = 3.75;
               guiOffset = 10.75;
               break;
            case TYPE_TIER1:
               guiScale = 2.5;
               guiOffset = 8.5;
               break;
            case TYPE_TIER2:
               guiScale = 2.0;
               guiOffset = 6.5;
               break;
            case TYPE_TIER3:
               guiScale = 1.25;
               guiOffset = 1.0;
               break;
            case TYPE_STEALTH:
               guiScale = 1.75;
               guiOffset = 4.75;
               break;
            case TYPE_ABM:
               guiScale = 2.25;
               guiOffset = 7.0;
               break;
            case TYPE_NUCLEAR:
               guiScale = 1.375;
               guiOffset = 1.5;
               break;
            case TYPE_ROBIN:
               guiScale = 1.25;
               guiOffset = 2.0;
         }

         GL11.glEnable(2896);
         GL11.glAlphaFunc(516, 0.0F);
         GL11.glEnable(3008);
         switch (type) {
            case EQUIPPED:
               double s = 0.15;
               GL11.glTranslated(0.5, -0.25, 0.0);
               GL11.glScaled(s, s, s);
               break;
            case EQUIPPED_FIRST_PERSON:
               double heldScale = 0.1;
               GL11.glTranslated(0.5, 0.25, 0.0);
               GL11.glScaled(heldScale, heldScale, heldScale);
               break;
            case ENTITY:
               double s2 = 0.15;
               GL11.glScaled(s2, s2, s2);
               break;
            case INVENTORY:
               RenderHelper.enableGUIStandardItemLighting();
               GL11.glScaled(guiScale, guiScale, guiScale);
               GL11.glRotated(135.0, 0.0, 0.0, 1.0);
               GL11.glRotatef((float)(System.currentTimeMillis() / 15L % 360L), 0.0F, 1.0F, 0.0F);
               GL11.glTranslated(0.0, -16.0 + guiOffset, 0.0);
         }

         GL11.glDisable(2884);
         renderer.accept(Minecraft.getMinecraft().renderEngine);
         GL11.glEnable(2884);
         GL11.glPopMatrix();
      }
   }

   public static Consumer<TextureManager> generateStandard(ResourceLocation texture, IModelCustom model) {
      return generateWithScale(texture, model, 1.0F);
   }

   public static Consumer<TextureManager> generateLarge(ResourceLocation texture, IModelCustom model) {
      return generateWithScale(texture, model, 1.5F);
   }

   public static Consumer<TextureManager> generateDouble(ResourceLocation texture, IModelCustom model) {
      return generateWithScale(texture, model, 2.0F);
   }

   public static Consumer<TextureManager> generateWithScale(ResourceLocation texture, IModelCustom model, float scale) {
      return x -> {
         GL11.glScalef(scale, scale, scale);
         GL11.glShadeModel(7425);
         x.bindTexture(texture);
         model.renderAll();
         GL11.glShadeModel(7424);
      };
   }

   public static void init() {
      renderers.put(
         new RecipesCommon.ComparableStack(ModItems.missile_test), generateStandard(ResourceManager.missileMicroTest_tex, ResourceManager.missileMicro)
      );
      renderers.put(
         new RecipesCommon.ComparableStack(ModItems.missile_taint), generateStandard(ResourceManager.missileMicroTaint_tex, ResourceManager.missileMicro)
      );
      renderers.put(new RecipesCommon.ComparableStack(ModItems.missile_micro), generateStandard(ResourceManager.missileMicro_tex, ResourceManager.missileMicro));
      renderers.put(
         new RecipesCommon.ComparableStack(ModItems.missile_bhole), generateStandard(ResourceManager.missileMicroBHole_tex, ResourceManager.missileMicro)
      );
      renderers.put(
         new RecipesCommon.ComparableStack(ModItems.missile_schrabidium),
         generateStandard(ResourceManager.missileMicroSchrab_tex, ResourceManager.missileMicro)
      );
      renderers.put(
         new RecipesCommon.ComparableStack(ModItems.missile_emp), generateStandard(ResourceManager.missileMicroEMP_tex, ResourceManager.missileMicro)
      );
      renderers.put(new RecipesCommon.ComparableStack(ModItems.missile_stealth), x -> {
         GL11.glShadeModel(7425);
         x.bindTexture(ResourceManager.missileStealth_tex);
         ResourceManager.missileStealth.renderAll();
         GL11.glShadeModel(7424);
      });
      renderers.put(new RecipesCommon.ComparableStack(ModItems.missile_generic), generateStandard(ResourceManager.missileV2_HE_tex, ResourceManager.missileV2));
      renderers.put(
         new RecipesCommon.ComparableStack(ModItems.missile_incendiary), generateStandard(ResourceManager.missileV2_IN_tex, ResourceManager.missileV2)
      );
      renderers.put(new RecipesCommon.ComparableStack(ModItems.missile_cluster), generateStandard(ResourceManager.missileV2_CL_tex, ResourceManager.missileV2));
      renderers.put(new RecipesCommon.ComparableStack(ModItems.missile_buster), generateStandard(ResourceManager.missileV2_BU_tex, ResourceManager.missileV2));
      renderers.put(new RecipesCommon.ComparableStack(ModItems.missile_decoy), generateStandard(ResourceManager.missileV2_decoy_tex, ResourceManager.missileV2));
      renderers.put(
         new RecipesCommon.ComparableStack(ModItems.missile_anti_ballistic), generateStandard(ResourceManager.missileAA_tex, ResourceManager.missileABM)
      );
      renderers.put(
         new RecipesCommon.ComparableStack(ModItems.missile_strong), generateLarge(ResourceManager.missileStrong_HE_tex, ResourceManager.missileStrong)
      );
      renderers.put(
         new RecipesCommon.ComparableStack(ModItems.missile_incendiary_strong),
         generateLarge(ResourceManager.missileStrong_IN_tex, ResourceManager.missileStrong)
      );
      renderers.put(
         new RecipesCommon.ComparableStack(ModItems.missile_cluster_strong), generateLarge(ResourceManager.missileStrong_CL_tex, ResourceManager.missileStrong)
      );
      renderers.put(
         new RecipesCommon.ComparableStack(ModItems.missile_buster_strong), generateLarge(ResourceManager.missileStrong_BU_tex, ResourceManager.missileStrong)
      );
      renderers.put(
         new RecipesCommon.ComparableStack(ModItems.missile_emp_strong), generateLarge(ResourceManager.missileStrong_EMP_tex, ResourceManager.missileStrong)
      );
      renderers.put(
         new RecipesCommon.ComparableStack(ModItems.missile_burst), generateStandard(ResourceManager.missileHuge_HE_tex, ResourceManager.missileHuge)
      );
      renderers.put(
         new RecipesCommon.ComparableStack(ModItems.missile_inferno), generateStandard(ResourceManager.missileHuge_IN_tex, ResourceManager.missileHuge)
      );
      renderers.put(new RecipesCommon.ComparableStack(ModItems.missile_rain), generateStandard(ResourceManager.missileHuge_CL_tex, ResourceManager.missileHuge));
      renderers.put(
         new RecipesCommon.ComparableStack(ModItems.missile_drill), generateStandard(ResourceManager.missileHuge_BU_tex, ResourceManager.missileHuge)
      );
      renderers.put(
         new RecipesCommon.ComparableStack(ModItems.missile_nuclear), generateStandard(ResourceManager.missileNuclear_tex, ResourceManager.missileNuclear)
      );
      renderers.put(
         new RecipesCommon.ComparableStack(ModItems.missile_nuclear_cluster),
         generateStandard(ResourceManager.missileThermo_tex, ResourceManager.missileNuclear)
      );
      renderers.put(
         new RecipesCommon.ComparableStack(ModItems.missile_volcano), generateStandard(ResourceManager.missileVolcano_tex, ResourceManager.missileNuclear)
      );
      renderers.put(
         new RecipesCommon.ComparableStack(ModItems.missile_doomsday), generateStandard(ResourceManager.missileDoomsday_tex, ResourceManager.missileNuclear)
      );
      renderers.put(
         new RecipesCommon.ComparableStack(ModItems.missile_doomsday_rusted),
         generateStandard(ResourceManager.missileDoomsdayRusted_tex, ResourceManager.missileNuclear)
      );
      renderers.put(
         new RecipesCommon.ComparableStack(ModItems.missile_shuttle), generateStandard(ResourceManager.missileShuttle_tex, ResourceManager.missileShuttle)
      );
   }

   public static enum RenderMissileType {
      TYPE_TIER0,
      TYPE_TIER1,
      TYPE_TIER2,
      TYPE_TIER3,
      TYPE_STEALTH,
      TYPE_ABM,
      TYPE_NUCLEAR,
      TYPE_ROBIN;
   }
}
