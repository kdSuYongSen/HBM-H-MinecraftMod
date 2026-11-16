package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntityLaunchpadLambda;
import java.nio.Buffer;
import java.nio.DoubleBuffer;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderLaunchpadLambda extends TileEntitySpecialRenderer implements IItemRendererProvider {
   private static DoubleBuffer buf = null;

   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      GL11.glShadeModel(7425);
      if (buf == null) {
         buf = GLAllocation.createDirectByteBuffer(32).asDoubleBuffer();
      }

      float rotation = 0.0F;
      switch (tile.getBlockMetadata() - 10) {
         case 2:
            rotation = 90.0F;
            break;
         case 3:
            rotation = 270.0F;
            break;
         case 4:
            rotation = 180.0F;
            break;
         case 5:
            rotation = 0.0F;
      }

      GL11.glRotatef(rotation, 0.0F, 1.0F, 0.0F);
      TileEntityLaunchpadLambda launchpad = (TileEntityLaunchpadLambda)tile;
      double doors = launchpad.getInterpPos(0, interp);
      double erector = launchpad.getInterpPos(1, interp) - 25.0;
      double rotor = launchpad.getInterpPos(2, interp);
      double clamps = launchpad.getInterpPos(3, interp);
      double pistons = launchpad.getInterpPos(4, interp);
      boolean renderRocket = launchpad.erecting || launchpad.erected;
      boolean rocketFixed = launchpad.erected;
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 2.0, 0.0);
      if (rocketFixed) {
         GL11.glRotatef(-rotation, 0.0F, 1.0F, 0.0F);
         this.bindTexture(ResourceManager.lambda_rocket_tex);
         ResourceManager.lambda_rocket.renderAll();
      }

      GL11.glPopMatrix();
      this.bindTexture(ResourceManager.launchpad_lambda_tex);
      ResourceManager.launchpad_lambda.renderPart("Silo");
      GL11.glPushMatrix();
      GL11.glEnable(12288);
      ((Buffer)buf.put(new double[]{0.0, 0.0, -1.0, 6.0})).rewind();
      GL11.glClipPlane(12288, buf);
      GL11.glTranslated(0.0, 0.0, doors);
      ResourceManager.launchpad_lambda.renderPart("DoorLeft");
      GL11.glDisable(12288);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glEnable(12288);
      ((Buffer)buf.put(new double[]{0.0, 0.0, 1.0, 6.0})).rewind();
      GL11.glClipPlane(12288, buf);
      GL11.glTranslated(0.0, 0.0, -doors);
      ResourceManager.launchpad_lambda.renderPart("DoorRight");
      GL11.glDisable(12288);
      GL11.glPopMatrix();
      GL11.glEnable(12288);
      ((Buffer)buf.put(new double[]{0.0, 1.0, 0.0, -0.25})).rewind();
      GL11.glClipPlane(12288, buf);
      GL11.glTranslated(0.0, erector, 0.0);
      ResourceManager.launchpad_lambda.renderPart("Erector");
      GL11.glTranslated(0.0, 13.25, 0.0);
      GL11.glRotated(rotor, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -13.25, 0.0);
      ResourceManager.launchpad_lambda.renderPart("Rotor");
      GL11.glPushMatrix();
      GL11.glTranslated(3.5, 19.75, 0.0);
      GL11.glRotated(-clamps, 0.0, 0.0, 1.0);
      GL11.glTranslated(-3.5, -19.75, 0.0);
      ResourceManager.launchpad_lambda.renderPart("PivotUpper1");
      GL11.glTranslated(pistons, 0.0, 0.0);
      ResourceManager.launchpad_lambda.renderPart("ClampUpper1");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(3.5, 6.75, 0.0);
      GL11.glRotated(clamps, 0.0, 0.0, 1.0);
      GL11.glTranslated(-3.5, -6.75, 0.0);
      ResourceManager.launchpad_lambda.renderPart("PivotLower1");
      GL11.glTranslated(pistons, 0.0, 0.0);
      ResourceManager.launchpad_lambda.renderPart("ClampLower1");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(-3.5, 19.75, 0.0);
      GL11.glRotated(clamps, 0.0, 0.0, 1.0);
      GL11.glTranslated(3.5, -19.75, 0.0);
      ResourceManager.launchpad_lambda.renderPart("PivotUpper2");
      GL11.glTranslated(-pistons, 0.0, 0.0);
      ResourceManager.launchpad_lambda.renderPart("ClampUpper2");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(-3.5, 6.75, 0.0);
      GL11.glRotated(-clamps, 0.0, 0.0, 1.0);
      GL11.glTranslated(3.5, -6.75, 0.0);
      ResourceManager.launchpad_lambda.renderPart("PivotLower2");
      GL11.glTranslated(-pistons, 0.0, 0.0);
      ResourceManager.launchpad_lambda.renderPart("ClampLower2");
      GL11.glPopMatrix();
      GL11.glTranslated(0.0, 2.0, 0.0);
      if (renderRocket && !rocketFixed) {
         GL11.glRotatef(-rotation, 0.0F, 1.0F, 0.0F);
         this.bindTexture(ResourceManager.lambda_rocket_tex);
         ResourceManager.lambda_rocket.renderAll();
      }

      GL11.glDisable(12288);
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.launchpad_lambda);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -3.5, 0.0);
            GL11.glScaled(1.75, 1.75, 1.75);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(0.25, 0.25, 0.25);
            GL11.glShadeModel(7425);
            RenderLaunchpadLambda.this.bindTexture(ResourceManager.launchpad_lambda_tex);
            ResourceManager.launchpad_lambda.renderPart("Silo");
            ResourceManager.launchpad_lambda.renderPart("DoorLeft");
            ResourceManager.launchpad_lambda.renderPart("DoorRight");
            GL11.glTranslated(0.0, 2.0, 0.0);
            ResourceManager.launchpad_lambda.renderPart("Erector");
            ResourceManager.launchpad_lambda.renderPart("Rotor");
            ResourceManager.launchpad_lambda.renderPart("PivotLower1");
            ResourceManager.launchpad_lambda.renderPart("ClampLower1");
            ResourceManager.launchpad_lambda.renderPart("PivotLower2");
            ResourceManager.launchpad_lambda.renderPart("ClampLower2");
            ResourceManager.launchpad_lambda.renderPart("PivotUpper1");
            ResourceManager.launchpad_lambda.renderPart("ClampUpper1");
            ResourceManager.launchpad_lambda.renderPart("PivotUpper2");
            ResourceManager.launchpad_lambda.renderPart("ClampUpper2");
            GL11.glShadeModel(7424);
         }
      };
   }
}
