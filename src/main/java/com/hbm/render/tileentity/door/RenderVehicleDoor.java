package com.hbm.render.tileentity.door;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.DoorDecl;
import com.hbm.tileentity.TileEntityDoorGeneric;
import java.nio.Buffer;
import java.nio.DoubleBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class RenderVehicleDoor implements IRenderDoors {
   public static final RenderVehicleDoor INSTANCE = new RenderVehicleDoor();

   @Override
   public void render(TileEntityDoorGeneric door, DoubleBuffer buf) {
      Minecraft.getMinecraft().getTextureManager().bindTexture(DoorDecl.LARGE_VEHICLE_DOOR.getSkinFromIndex(door.getSkinIndex()));
      double maxOpen = 3.0;
      double open = 0.0;
      if (door.state == 1) {
         open = maxOpen;
      }

      if (door.currentAnimation != null) {
         open = IRenderDoors.getRelevantTransformation("DOOR", door.currentAnimation)[1] * maxOpen;
      }

      GL11.glDisable(2884);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      ResourceManager.pheo_vehicle_door.renderPart("Frame");
      GL11.glEnable(12288);
      buf.put(new double[]{1.0, 0.0, 0.0, 3.4375});
      ((Buffer)buf).rewind();
      GL11.glClipPlane(12288, buf);
      GL11.glEnable(12289);
      buf.put(new double[]{-1.0, 0.0, 0.0, 3.4375});
      ((Buffer)buf).rewind();
      GL11.glClipPlane(12289, buf);
      GL11.glPushMatrix();
      GL11.glTranslated(-MathHelper.clamp_double(open, 0.0, maxOpen), 0.0, 0.0);
      ResourceManager.pheo_vehicle_door.renderPart("Left");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(MathHelper.clamp_double(open, 0.0, maxOpen), 0.0, 0.0);
      ResourceManager.pheo_vehicle_door.renderPart("Right");
      GL11.glPopMatrix();
      GL11.glDisable(12288);
      GL11.glDisable(12289);
   }
}
