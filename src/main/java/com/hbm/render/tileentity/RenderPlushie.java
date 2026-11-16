package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockPlushie;
import com.hbm.items.ModItems;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.render.util.HorsePronter;
import com.hbm.util.EnumUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

public class RenderPlushie extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public static final IModelCustom yomiModel = new HFRWavefrontObject(new ResourceLocation("hbm", "models/trinkets/yomi.obj"), false).asVBO();
   public static final IModelCustom hundunModel = new HFRWavefrontObject(new ResourceLocation("hbm", "models/trinkets/hundun.obj"), false).asVBO();
   public static final IModelCustom dergModel = new HFRWavefrontObject(new ResourceLocation("hbm", "models/trinkets/derg.obj"), false).asVBO();
   public static final ResourceLocation yomiTex = new ResourceLocation("hbm", "textures/models/trinkets/yomi.png");
   public static final ResourceLocation numbernineTex = new ResourceLocation("hbm", "textures/models/horse/numbernine.png");
   public static final ResourceLocation hundunTex = new ResourceLocation("hbm", "textures/models/trinkets/hundun.png");
   public static final ResourceLocation dergTex = new ResourceLocation("hbm", "textures/models/trinkets/derg.png");

   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2884);
      GL11.glRotated(22.5 * tile.getBlockMetadata() + 90.0, 0.0, -1.0, 0.0);
      BlockPlushie.TileEntityPlushie te = (BlockPlushie.TileEntityPlushie)tile;
      if (te.squishTimer > 0) {
         double squish = te.squishTimer - interp;
         GL11.glScaled(1.0, 1.0 + -Math.sin(squish) * squish * 0.025, 1.0);
      }

      switch (te.type) {
         case NONE:
         case DERG:
         default:
            break;
         case YOMI:
            GL11.glScaled(0.5, 0.5, 0.5);
            break;
         case NUMBERNINE:
            GL11.glScaled(0.75, 0.75, 0.75);
            break;
         case HUNDUN:
            GL11.glScaled(1.0, 1.0, 1.0);
      }

      renderPlushie(te.type, te.squishTimer > 0);
      GL11.glPopMatrix();
   }

   public static void renderPlushie(BlockPlushie.PlushieType type, boolean squish) {
      GL11.glEnable(32826);
      switch (type) {
         case NONE:
         default:
            break;
         case YOMI:
            Minecraft.getMinecraft().getTextureManager().bindTexture(yomiTex);
            yomiModel.renderAll();
            break;
         case NUMBERNINE:
            GL11.glRotated(90.0, 0.0, 1.0, 0.0);
            GL11.glRotated(15.0, -1.0, 0.0, 0.0);
            GL11.glTranslated(0.0, -0.25, 0.75);
            Minecraft.getMinecraft().getTextureManager().bindTexture(numbernineTex);
            HorsePronter.reset();
            double r = 45.0;
            HorsePronter.pose(6, 0.0, -r, 0.0);
            HorsePronter.pose(5, 0.0, 60.0, 90.0);
            HorsePronter.pose(3, 0.0, -75.0 + r, 35.0);
            HorsePronter.pose(4, 0.0, -75.0 + r, -35.0);
            HorsePronter.pose(1, 0.0, r - 25.0, 5.0);
            HorsePronter.pose(2, 0.0, r - 25.0, -5.0);
            HorsePronter.pose(0, 0.0, r + 15.0, 0.0);
            HorsePronter.pront();
            GL11.glRotated(15.0, 1.0, 0.0, 0.0);
            GL11.glPushMatrix();
            GL11.glDisable(2884);
            GL11.glShadeModel(7425);
            GL11.glTranslated(0.0, 1.0, -0.6875);
            double s = 1.125;
            GL11.glScaled(0.0625 * s, 0.0625 * s, 0.0625 * s);
            GL11.glRotated(180.0, 1.0, 0.0, 0.0);
            Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.no9);
            ResourceManager.armor_no9.renderPart("Helmet");
            Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.no9_insignia);
            ResourceManager.armor_no9.renderPart("Insignia");
            GL11.glShadeModel(7424);
            GL11.glEnable(2884);
            GL11.glPopMatrix();
            ItemStack stack = new ItemStack(ModItems.cigarette);
            double scale = 0.25;
            GL11.glTranslated(-0.06, 1.13, -0.42);
            GL11.glScaled(scale, scale, scale);
            GL11.glRotated(90.0, 0.0, -1.0, 0.0);
            GL11.glRotated(60.0, 0.0, 0.0, -1.0);
            Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationItemsTexture);
            IIcon icon = stack.getIconIndex();
            ItemRenderer.renderItemIn2D(
               Tessellator.instance, icon.getMaxU(), icon.getMinV(), icon.getMinU(), icon.getMaxV(), icon.getIconWidth(), icon.getIconHeight(), 0.0625F
            );
            break;
         case HUNDUN:
            Minecraft.getMinecraft().getTextureManager().bindTexture(hundunTex);
            hundunModel.renderPart("goober_posed");
            break;
         case DERG:
            Minecraft.getMinecraft().getTextureManager().bindTexture(dergTex);
            dergModel.renderPart("Derg");
            dergModel.renderPart(squish ? "Blep" : "ColonThree");
      }
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.plushie);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -6.0, 0.0);
            GL11.glScaled(6.0, 6.0, 6.0);
         }

         @Override
         public void renderCommonWithStack(ItemStack item) {
            GL11.glTranslated(0.0, 0.25, 0.0);
            GL11.glEnable(2884);
            BlockPlushie.PlushieType type = EnumUtil.grabEnumSafely(BlockPlushie.PlushieType.class, item.getItemDamage());
            switch (type) {
               case NONE:
               default:
                  break;
               case YOMI:
                  GL11.glScaled(1.25, 1.25, 1.25);
                  break;
               case NUMBERNINE:
                  GL11.glTranslated(0.0, 0.25, 0.25);
                  GL11.glScaled(1.25, 1.25, 1.25);
                  break;
               case HUNDUN:
                  GL11.glTranslated(0.5, 0.5, 0.0);
                  GL11.glScaled(1.25, 1.25, 1.25);
                  break;
               case DERG:
                  GL11.glScaled(1.5, 1.5, 1.5);
            }

            RenderPlushie.renderPlushie(type, false);
         }
      };
   }
}
