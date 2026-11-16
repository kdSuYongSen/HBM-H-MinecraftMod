package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.render.util.MissileMultipart;
import com.hbm.render.util.MissilePart;
import com.hbm.render.util.MissilePronter;
import com.hbm.tileentity.machine.TileEntityMachineMissileAssembly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderMissileAssembly extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity tileentity, double x, double y, double z, float f) {
      if (tileentity instanceof TileEntityMachineMissileAssembly) {
         TileEntityMachineMissileAssembly te = (TileEntityMachineMissileAssembly)tileentity;
         GL11.glPushMatrix();
         GL11.glTranslatef((float)x + 0.5F, (float)y, (float)z + 0.5F);
         GL11.glDisable(2884);
         switch (te.getBlockMetadata()) {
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

         this.bindTexture(ResourceManager.missile_assembly_tex);
         ResourceManager.missile_assembly.renderAll();
         MissileMultipart missile = MissileMultipart.loadFromStruct(te.load);
         if (missile != null) {
            if (te.getStackInSlot(1) != null) {
               missile.warhead = MissilePart.getPart(te.getStackInSlot(1).getItem());
            }

            if (te.getStackInSlot(2) != null) {
               missile.fuselage = MissilePart.getPart(te.getStackInSlot(2).getItem());
            }

            if (te.getStackInSlot(3) != null) {
               missile.fins = MissilePart.getPart(te.getStackInSlot(3).getItem());
            }

            if (te.getStackInSlot(4) != null) {
               missile.thruster = MissilePart.getPart(te.getStackInSlot(4).getItem());
            }

            int range = (int)(missile.getHeight() / 2.0 - 1.0);
            int step = 1;
            if (range >= 2) {
               step = 2;
            }

            for (int i = -range; i <= range; i += step) {
               if (i != 0) {
                  GL11.glTranslatef(i, 0.0F, 0.0F);
                  this.bindTexture(ResourceManager.strut_tex);
                  ResourceManager.strut.renderAll();
                  GL11.glTranslatef(-i, 0.0F, 0.0F);
               }
            }

            GL11.glTranslatef(0.0F, 1.5F, 0.0F);
            GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
            GL11.glTranslated(-missile.getHeight() / 2.0, 0.0, 0.0);
            GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);
            GL11.glScalef(1.0F, 1.0F, 1.0F);
            GL11.glEnable(2884);
            MissilePronter.prontMissile(missile, Minecraft.getMinecraft().getTextureManager());
         }

         GL11.glPopMatrix();
      }
   }
}
