package com.hbm.render.tileentity;

import com.hbm.animloader.AnimatedModel;
import com.hbm.animloader.Animation;
import com.hbm.animloader.AnimationWrapper;
import com.hbm.render.loader.IModelCustomNamed;
import com.hbm.render.tileentity.door.IRenderDoors;
import com.hbm.tileentity.DoorDecl;
import com.hbm.tileentity.TileEntityDoorGeneric;
import java.nio.Buffer;
import java.nio.DoubleBuffer;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class RenderDoorGeneric extends TileEntitySpecialRenderer {
   private static DoubleBuffer buf = null;
   private static final float[] tran = new float[3];
   private static final float[] orig = new float[3];
   private static final float[] rot = new float[3];

   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
      TileEntityDoorGeneric te = (TileEntityDoorGeneric)tile;
      if (buf == null) {
         buf = GLAllocation.createDirectByteBuffer(32).asDoubleBuffer();
      }

      DoorDecl door = te.getDoorType();
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      switch (te.getBlockMetadata() - 10) {
         case 2:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
      }

      IRenderDoors sednaRenderer = door.getSEDNARenderer();
      if (sednaRenderer != null) {
         GL11.glEnable(2884);
         GL11.glShadeModel(7425);
         sednaRenderer.render(te, buf);
         GL11.glShadeModel(7424);
      } else {
         door.doOffsetTransform();
         double[][] clip = door.getClippingPlanes();

         for (int i = 0; i < clip.length; i++) {
            GL11.glEnable(12288 + i);
            buf.put(clip[i]);
            ((Buffer)buf).rewind();
            GL11.glClipPlane(12288 + i, buf);
         }

         GL11.glShadeModel(7425);
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 771);
         GL11.glEnable(2896);
         AnimatedModel animModel = door.getAnimatedModel();
         if (animModel != null) {
            Animation anim = door.getAnim();
            this.bindTexture(door.getTextureForPart(te.getSkinIndex(), ""));
            long time = System.currentTimeMillis();
            long startTime = te.state > 1 ? te.animStartTime : time;
            boolean reverse = te.state == 1 || te.state == 2;
            AnimationWrapper w = new AnimationWrapper(startTime, anim).onEnd(new AnimationWrapper.EndResult(AnimationWrapper.EndType.STAY));
            if (reverse) {
               w.reverse();
            }

            animModel.controller.setAnim(w);
            animModel.renderAnimated(System.currentTimeMillis());
         } else {
            IModelCustomNamed model = door.getModel();
            long ms = System.currentTimeMillis() - te.animStartTime;
            float openTicks = MathHelper.clamp_float(
                  te.state != 2 && te.state != 0 ? (float)ms : (float)(door.timeToOpen() * 50 - ms), 0.0F, door.timeToOpen() * 50
               )
               * 0.02F;

            for (String partName : model.getPartNames()) {
               if (door.doesRender(partName, false)) {
                  GL11.glPushMatrix();
                  this.bindTexture(door.getTextureForPart(te.getSkinIndex(), partName));
                  this.doPartTransform(door, partName, openTicks, false);
                  model.renderPart(partName);

                  for (String innerPartName : door.getChildren(partName)) {
                     if (door.doesRender(innerPartName, true)) {
                        GL11.glPushMatrix();
                        this.bindTexture(door.getTextureForPart(te.getSkinIndex(), innerPartName));
                        this.doPartTransform(door, innerPartName, openTicks, true);
                        model.renderPart(innerPartName);
                        GL11.glPopMatrix();
                     }
                  }

                  GL11.glPopMatrix();
               }
            }
         }

         for (int i = 0; i < clip.length; i++) {
            GL11.glDisable(12288 + i);
         }

         GL11.glDisable(3042);
         GL11.glShadeModel(7424);
      }

      GL11.glPopMatrix();
   }

   public void doPartTransform(DoorDecl door, String name, float openTicks, boolean child) {
      door.getTranslation(name, openTicks, child, tran);
      door.getOrigin(name, orig);
      door.getRotation(name, openTicks, rot);
      GL11.glTranslated(orig[0], orig[1], orig[2]);
      if (rot[0] != 0.0F) {
         GL11.glRotated(rot[0], 1.0, 0.0, 0.0);
      }

      if (rot[1] != 0.0F) {
         GL11.glRotated(rot[1], 0.0, 1.0, 0.0);
      }

      if (rot[2] != 0.0F) {
         GL11.glRotated(rot[2], 0.0, 0.0, 1.0);
      }

      GL11.glTranslated(-orig[0] + tran[0], -orig[1] + tran[1], -orig[2] + tran[2]);
   }
}
