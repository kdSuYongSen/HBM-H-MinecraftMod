package com.hbm.render.tileentity.door;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.DoorDecl;
import com.hbm.tileentity.TileEntityDoorGeneric;
import java.nio.DoubleBuffer;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;

public class RenderWaterDoor implements IRenderDoors {
   public static final RenderWaterDoor INSTANCE = new RenderWaterDoor();

   @Override
   public void render(TileEntityDoorGeneric door, DoubleBuffer buf) {
      Minecraft.getMinecraft().getTextureManager().bindTexture(DoorDecl.WATER_DOOR.getSkinFromIndex(door.getSkinIndex()));
      double maxRot = 120.0;
      double rot = 0.0;
      double bolt = 0.0;
      if (door.state == 1) {
         rot = maxRot;
         bolt = 1.0;
      }

      if (door.currentAnimation != null) {
         rot = IRenderDoors.getRelevantTransformation("DOOR", door.currentAnimation)[1] * maxRot;
         bolt = IRenderDoors.getRelevantTransformation("BOLT", door.currentAnimation)[2];
      }

      GL11.glTranslated(0.375, 0.0, 0.0);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      ResourceManager.pheo_water_door.renderPart("Frame");
      GL11.glTranslated(-1.1875, 0.0, 0.0);
      GL11.glRotated(-rot, 0.0, 1.0, 0.0);
      GL11.glTranslated(1.1875, 0.0, 0.0);
      ResourceManager.pheo_water_door.renderPart("Door_Cube.003");
      GL11.glPushMatrix();
      GL11.glTranslated(-0.4 * bolt, 0.0, 0.0);
      ResourceManager.pheo_water_door.renderPart("Bolts");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.40625, 2.28125, 0.0);
      GL11.glRotated(bolt * 360.0, 0.0, 0.0, 1.0);
      GL11.glTranslated(-0.40625, -2.28125, 0.0);
      ResourceManager.pheo_water_door.renderPart("Top");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.40625, 0.71875, 0.0);
      GL11.glRotated(bolt * 360.0, 0.0, 0.0, 1.0);
      GL11.glTranslated(-0.40625, -0.71875, 0.0);
      ResourceManager.pheo_water_door.renderPart("Bottom");
      GL11.glPopMatrix();
   }
}
