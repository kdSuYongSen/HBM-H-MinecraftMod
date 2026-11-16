package com.hbm.render.tileentity;

import com.hbm.render.util.RenderDecoItem;
import com.hbm.tileentity.machine.storage.TileEntityMassStorage;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderMassStorage extends TileEntitySpecialRenderer {
   private RenderItem itemRenderer = new RenderDecoItem(this);

   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      if (tile instanceof TileEntityMassStorage) {
         TileEntityMassStorage storage = (TileEntityMassStorage)tile;
         if (storage.type != null) {
            Minecraft mc = Minecraft.getMinecraft();
            int dir = storage.getBlockMetadata() / 4;
            GL11.glPushAttrib(28736);
            GL11.glDisable(32826);
            GL11.glDisable(2977);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
            GL11.glPushMatrix();
            GL11.glTranslated(x, y, z);
            GL11.glTranslatef(0.5F, 0.5F, 0.5F);
            GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
            switch (dir) {
               case 1:
                  GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
                  break;
               case 2:
                  GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
                  break;
               case 3:
                  GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            }

            GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
            GL11.glTranslatef(0.0F, 0.0F, -0.005F);
            GL11.glScalef(0.0625F, 0.0625F, -1.0E-4F);
            GL11.glPushMatrix();
            GL11.glTranslatef(4.0F, 2.5F, 0.0F);
            GL11.glScalef(0.5F, 0.5F, 1.0F);
            if (mc.gameSettings.fancyGraphics) {
               this.itemRenderer.renderItemAndEffectIntoGUI(mc.fontRenderer, mc.renderEngine, storage.type, 0, 0);
            } else {
               this.itemRenderer.renderItemIntoGUI(mc.fontRenderer, mc.renderEngine, storage.type, 0, 0, true);
            }

            GL11.glPopMatrix();
            GL11.glColor3f(1.0F, 1.0F, 1.0F);
            String text = this.getTextForCount(storage.getStockpile(), mc.fontRenderer.getUnicodeFlag());
            int textX = 32 - mc.fontRenderer.getStringWidth(text) / 2;
            int textY = 44;
            GL11.glDisable(2896);
            GL11.glPushMatrix();
            GL11.glScalef(0.25F, 0.25F, 0.25F);
            int fontColor = 65280;
            mc.fontRenderer.drawString(text, textX + 1, textY + 1, (fontColor & 16579836) >> 2 | fontColor & 0xFF000000);
            GL11.glTranslatef(0.0F, 0.0F, 1.0F);
            mc.fontRenderer.drawString(text, textX, textY, 65280);
            GL11.glPopMatrix();
            GL11.glDisable(3553);
            double fraction = (double)storage.getStockpile() / storage.getCapacity();
            GL11.glColor3d(1.0 - fraction, fraction, 0.0);
            double bMinX = 2.0;
            double bMaxX = 2.0 + fraction * 12.0;
            double bMinY = 13.5;
            double bMaxY = 14.0;
            Tessellator tessellator = Tessellator.instance;
            tessellator.startDrawingQuads();
            tessellator.addVertex(bMinX, bMaxY, 0.0);
            tessellator.addVertex(bMaxX, bMaxY, 0.0);
            tessellator.addVertex(bMaxX, bMinY, 0.0);
            tessellator.addVertex(bMinX, bMinY, 0.0);
            tessellator.draw();
            GL11.glEnable(3553);
            GL11.glEnable(2896);
            GL11.glPopMatrix();
            GL11.glPopAttrib();
         }
      }
   }

   private String getTextForCount(int stackSize, boolean isUnicode) {
      if (stackSize < 100000000 && (stackSize < 1000000 || !isUnicode)) {
         if (stackSize >= 1000000) {
            return String.format("%.1fM", stackSize / 1000000.0F);
         } else if (stackSize < 100000 && (stackSize < 10000 || !isUnicode)) {
            return stackSize >= 10000 ? String.format("%.1fK", stackSize / 1000.0F) : String.valueOf(stackSize);
         } else {
            return String.format("%.0fK", stackSize / 1000.0F);
         }
      } else {
         return String.format("%.0fM", stackSize / 1000000.0F);
      }
   }
}
