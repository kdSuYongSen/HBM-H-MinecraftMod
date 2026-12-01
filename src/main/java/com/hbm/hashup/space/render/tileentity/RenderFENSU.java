// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/tileentity/RenderFENSU.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.hashup.space.tileentity.machine.storage.TileEntityMachineFENSU;
import com.hbm.wiaj.WorldInAJar;
import com.hbm.wiaj.actors.ITileActorRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;
import com.hbm.hashup.space.content.SpaceResources;

public class RenderFENSU extends TileEntitySpecialRenderer implements ITileActorRenderer {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x + 0.5F, (float)y, (float)z + 0.5F);
      GL11.glEnable(2884);
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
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

      this.bindTexture(SpaceResources.fensu_tex);
      SpaceResources.fensu.renderPart("Base");
      TileEntityMachineFENSU fensu = (TileEntityMachineFENSU)te;
      float rot = fensu.prevRotation + (fensu.rotation - fensu.prevRotation) * f;
      GL11.glTranslated(0.0, 2.5, 0.0);
      GL11.glRotated(rot, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -2.5, 0.0);
      SpaceResources.fensu.renderPart("Disc");
      GL11.glPushMatrix();
      GL11.glPushAttrib(64);
      GL11.glDisable(2896);
      GL11.glDisable(2884);
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
      SpaceResources.fensu.renderPart("Lights");
      GL11.glEnable(2896);
      GL11.glPopAttrib();
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public void renderActor(WorldInAJar world, int ticks, float interp, NBTTagCompound data) {
      double x = data.getDouble("x");
      double y = data.getDouble("y");
      double z = data.getDouble("z");
      int rotation = data.getInteger("rotation");
      float lastSpin = data.getFloat("lastSpin");
      float spin = data.getFloat("spin");
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      switch (rotation) {
         case 2:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      }

      ITileActorRenderer.bindTexture(SpaceResources.fensu_tex);
      SpaceResources.fensu.renderPart("Base");
      float rot = lastSpin + (spin - lastSpin) * interp;
      GL11.glTranslated(0.0, 2.5, 0.0);
      GL11.glRotated(rot, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -2.5, 0.0);
      SpaceResources.fensu.renderPart("Disc");
      SpaceResources.fensu.renderPart("Lights");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public void updateActor(int ticks, NBTTagCompound data) {
      float lastSpin = 0.0F;
      float spin = data.getFloat("spin");
      float speed = data.getFloat("speed");
      lastSpin = spin;
      spin += speed;
      if (spin >= 360.0F) {
         lastSpin = spin - 360.0F;
         spin -= 360.0F;
      }

      data.setFloat("lastSpin", lastSpin);
      data.setFloat("spin", spin);
   }
}
