package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockSnowglobe;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.util.EnumUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

public class RenderSnowglobe extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public static final IModelCustom snowglobe = new HFRWavefrontObject(new ResourceLocation("hbm", "models/trinkets/snowglobe.obj"), false).asVBO();
   public static final ResourceLocation socket = new ResourceLocation("hbm", "textures/models/trinkets/snowglobe.png");
   public static final ResourceLocation glass = new ResourceLocation("hbm", "textures/models/trinkets/snowglobe_glass.png");
   public static final ResourceLocation features = new ResourceLocation("hbm", "textures/models/trinkets/snowglobe_features.png");

   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glRotated(22.5 * tile.getBlockMetadata() + 90.0, 0.0, -1.0, 0.0);
      BlockSnowglobe.TileEntitySnowglobe te = (BlockSnowglobe.TileEntitySnowglobe)tile;
      renderSnowglobe(te.type);
      GL11.glPopMatrix();
   }

   public static void renderSnowglobe(BlockSnowglobe.SnowglobeType type) {
      GL11.glEnable(2896);
      GL11.glEnable(32826);
      GL11.glShadeModel(7425);
      GL11.glDisable(2884);
      double scale = 0.0625;
      GL11.glScaled(scale, scale, scale);
      Minecraft.getMinecraft().getTextureManager().bindTexture(socket);
      snowglobe.renderPart("Socket");
      Minecraft.getMinecraft().getTextureManager().bindTexture(glass);
      snowglobe.renderPart("Glass");
      Minecraft.getMinecraft().getTextureManager().bindTexture(features);
      switch (type) {
         case NONE:
         default:
            break;
         case RIVETCITY:
            snowglobe.renderPart("RivetCity");
            break;
         case TENPENNYTOWER:
            snowglobe.renderPart("TenpennyTower");
            break;
         case LUCKY38:
            snowglobe.renderPart("Lucky38");
            break;
         case SIERRAMADRE:
            snowglobe.renderPart("SierraMadre");
            break;
         case PRYDWEN:
            snowglobe.renderPart("Prydwen");
      }

      GL11.glEnable(2884);
      GL11.glDisable(32826);
      GL11.glShadeModel(7424);
      GL11.glDisable(2896);
      FontRenderer font = Minecraft.getMinecraft().fontRenderer;
      float f3 = 0.05F;
      GL11.glTranslated(4.025, 0.5, 0.0);
      GL11.glScalef(f3, -f3, f3);
      GL11.glTranslated(0.0, -font.FONT_HEIGHT / 2.0F, font.getStringWidth(type.label) * 0.5);
      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glDepthMask(false);
      GL11.glTranslatef(0.0F, 1.0F, 0.0F);
      font.drawString(type.label, 0, 0, 16777215);
      GL11.glDepthMask(true);
      GL11.glEnable(2896);
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.snowglobe);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -2.0, 0.0);
            GL11.glScaled(6.0, 6.0, 6.0);
         }

         @Override
         public void renderCommonWithStack(ItemStack item) {
            GL11.glTranslated(0.0, 0.25, 0.0);
            GL11.glScaled(3.0, 3.0, 3.0);
            BlockSnowglobe.SnowglobeType type = EnumUtil.grabEnumSafely(BlockSnowglobe.SnowglobeType.class, item.getItemDamage());
            RenderSnowglobe.renderSnowglobe(type);
            GL11.glEnable(32826);
         }
      };
   }
}
