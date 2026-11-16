package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntityMachineStrandCaster;
import java.nio.Buffer;
import java.nio.DoubleBuffer;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderStrandCaster extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public static final ResourceLocation lava = new ResourceLocation("hbm", "textures/models/machines/lava_gray.png");
   private static DoubleBuffer buf = null;

   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float interp) {
      TileEntityMachineStrandCaster caster = (TileEntityMachineStrandCaster)te;
      if (buf == null) {
         buf = GLAllocation.createDirectByteBuffer(32).asDoubleBuffer();
      }

      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      switch (te.getBlockMetadata() - 10) {
         case 2:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
      }

      GL11.glTranslated(0.5, 0.0, 0.5);
      GL11.glRotated(180.0, 0.0, 1.0, 0.0);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.strand_caster_tex);
      ResourceManager.strand_caster.renderPart("caster");
      if (caster.amount != 0 && caster.getInstalledMold() != null) {
         double level = (double)caster.amount / caster.getCapacity() * 0.675;
         double offset = (double)caster.amount / caster.getInstalledMold().getCost() * 0.375;
         int color = caster.type.moltenColor;
         int r = color >> 16 & 0xFF;
         int g = color >> 8 & 0xFF;
         int b = color & 0xFF;
         GL11.glPushAttrib(64);
         GL11.glDisable(2896);
         GL11.glPushMatrix();
         GL11.glColor3f(r / 255.0F, g / 255.0F, b / 255.0F);
         GL11.glEnable(12288);
         buf.put(new double[]{0.0, 0.0, -1.0, 0.5});
         ((Buffer)buf).rewind();
         GL11.glClipPlane(12288, buf);
         GL11.glTranslated(0.0, 0.0, Math.max(-offset + 3.4, 0.0));
         ResourceManager.strand_caster.renderPart("plate");
         GL11.glDisable(12288);
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glDisable(2884);
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
         Tessellator tess = Tessellator.instance;
         tess.setNormal(0.0F, 1.0F, 0.0F);
         tess.setColorOpaque_F(r / 255.0F, g / 255.0F, b / 255.0F);
         this.bindTexture(lava);
         tess.startDrawingQuads();
         tess.addVertexWithUV(-0.9, 2.3 + level, -0.999, 0.0, 0.0);
         tess.addVertexWithUV(-0.9, 2.3 + level, 0.999, 0.0, 1.0);
         tess.addVertexWithUV(0.9, 2.3 + level, 0.999, 1.0, 1.0);
         tess.addVertexWithUV(0.9, 2.3 + level, -0.999, 1.0, 0.0);
         tess.draw();
         GL11.glPopMatrix();
         GL11.glEnable(2896);
         GL11.glPopAttrib();
      }

      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_strand_caster);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(2.0, 0.0, 2.0);
            GL11.glScaled(2.0, 2.0, 2.0);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(1.0, 1.0, 1.0);
            GL11.glShadeModel(7425);
            RenderStrandCaster.this.bindTexture(ResourceManager.strand_caster_tex);
            ResourceManager.strand_caster.renderAll();
            GL11.glShadeModel(7424);
         }
      };
   }
}
