package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.network.TileEntityFluidPipeAnchor;
import com.hbm.tileentity.network.TileEntityPipelineBase;
import com.hbm.util.ColorUtil;
import com.hbm.util.Compat;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderPipeAnchor extends TileEntitySpecialRenderer implements IItemRendererProvider {
   private Item item;
   private ResourceLocation texture;

   public RenderPipeAnchor(Item item, ResourceLocation texture) {
      this.item = item;
      this.texture = texture;
   }

   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y + 0.5, z + 0.5);
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      GL11.glPushMatrix();
      switch (te.getBlockMetadata()) {
         case 0:
            GL11.glRotated(180.0, 1.0, 0.0, 0.0);
         case 1:
         default:
            break;
         case 2:
            GL11.glRotated(90.0, 1.0, 0.0, 0.0);
            GL11.glRotated(180.0, 0.0, 0.0, 1.0);
            break;
         case 3:
            GL11.glRotated(90.0, 1.0, 0.0, 0.0);
            break;
         case 4:
            GL11.glRotated(90.0, 1.0, 0.0, 0.0);
            GL11.glRotated(90.0, 0.0, 0.0, 1.0);
            break;
         case 5:
            GL11.glRotated(90.0, 1.0, 0.0, 0.0);
            GL11.glRotated(270.0, 0.0, 0.0, 1.0);
      }

      GL11.glTranslated(0.0, -0.5, 0.0);
      this.bindTexture(this.texture);
      ResourceManager.pipe_anchor.renderPart("Anchor");
      GL11.glPopMatrix();
      TileEntityPipelineBase anchor = (TileEntityPipelineBase)te;

      for (int[] pos : anchor.getConnected()) {
         TileEntity tile = Compat.getTileStandard(te.getWorldObj(), pos[0], pos[1], pos[2]);
         if (tile instanceof TileEntityPipelineBase) {
            TileEntityPipelineBase other = (TileEntityPipelineBase)tile;
            Vec3 anchorPoint = anchor.getConnectionPoint();
            Vec3 connectionPoint = other.getConnectionPoint();
            if (isDominant(anchorPoint, connectionPoint)) {
               double dX = connectionPoint.xCoord - anchorPoint.xCoord;
               double dY = connectionPoint.yCoord - anchorPoint.yCoord;
               double dZ = connectionPoint.zCoord - anchorPoint.zCoord;
               double hyp = Math.sqrt(dX * dX + dZ * dZ);
               double yaw = Math.toDegrees(Math.atan2(dX, dZ));
               double pitch = Math.toDegrees(Math.atan2(dY, hyp));
               double length = Math.sqrt(dX * dX + dY * dY + dZ * dZ);
               GL11.glPushMatrix();
               GL11.glRotated(yaw, 0.0, 1.0, 0.0);
               GL11.glRotated(90.0 - pitch, 1.0, 0.0, 0.0);
               GL11.glPushMatrix();
               GL11.glScaled(1.0, length, 1.0);
               GL11.glTranslated(0.0, -0.5, 0.0);
               if (anchor instanceof TileEntityFluidPipeAnchor) {
                  int color = ((TileEntityFluidPipeAnchor)anchor).getType().getColor();
                  color = ColorUtil.lightenColor(color, 0.25);
                  GL11.glColor3f(ColorUtil.fr(color), ColorUtil.fg(color), ColorUtil.fb(color));
               } else {
                  GL11.glColor3f(1.0F, 1.0F, 1.0F);
               }

               ResourceManager.pipe_anchor.renderPart("Pipe");
               GL11.glColor3f(1.0F, 1.0F, 1.0F);
               GL11.glPopMatrix();
               GL11.glPushMatrix();
               GL11.glTranslated(0.0, length / 2.0 - 1.5, 0.0);
               ResourceManager.pipe_anchor.renderPart("Ring");
               GL11.glPopMatrix();
               GL11.glPopMatrix();
            }
         }
      }

      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   public static boolean isDominant(Vec3 first, Vec3 second) {
      if (first.xCoord < second.xCoord) {
         return true;
      } else if (first.xCoord > second.xCoord) {
         return false;
      } else if (first.yCoord < second.yCoord) {
         return true;
      } else if (first.yCoord > second.yCoord) {
         return false;
      } else if (first.zCoord < second.zCoord) {
         return true;
      } else {
         return first.zCoord > second.zCoord ? false : false;
      }
   }

   @Override
   public Item getItemForRenderer() {
      return this.item;
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -3.5, 0.0);
            double scale = 10.0;
            GL11.glScaled(scale, scale, scale);
         }

         @Override
         public void renderCommon() {
            GL11.glShadeModel(7425);
            RenderPipeAnchor.this.bindTexture(RenderPipeAnchor.this.texture);
            ResourceManager.pipe_anchor.renderPart("Anchor");
            GL11.glShadeModel(7424);
         }
      };
   }
}
