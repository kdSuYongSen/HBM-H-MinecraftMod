package com.hbm.render.tileentity.door;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.DoorDecl;
import com.hbm.tileentity.TileEntityDoorGeneric;
import java.nio.Buffer;
import java.nio.DoubleBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class RenderAirlockDoor implements IRenderDoors {
   public static final RenderAirlockDoor INSTANCE = new RenderAirlockDoor();

   @Override
   public void render(TileEntityDoorGeneric door, DoubleBuffer buf) {
      Minecraft.getMinecraft().getTextureManager().bindTexture(DoorDecl.ROUND_AIRLOCK_DOOR.getSkinFromIndex(door.getSkinIndex()));
      double maxOpen = 1.5;
      double open = 0.0;
      if (door.state == 1) {
         open = maxOpen;
      }

      if (door.currentAnimation != null) {
         open = IRenderDoors.getRelevantTransformation("DOOR", door.currentAnimation)[1] * maxOpen;
      }

      GL11.glDisable(2884);
      GL11.glTranslated(0.0, 0.0, 0.5);
      ResourceManager.pheo_airlock_door.renderPart("Frame");
      GL11.glEnable(12288);
      buf.put(new double[]{0.0, 0.0, 1.0, 1.999});
      ((Buffer)buf).rewind();
      GL11.glClipPlane(12288, buf);
      GL11.glEnable(12289);
      buf.put(new double[]{0.0, 0.0, -1.0, 1.999});
      ((Buffer)buf).rewind();
      GL11.glClipPlane(12289, buf);
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, MathHelper.clamp_double(open, 0.0, maxOpen));
      ResourceManager.pheo_airlock_door.renderPart("Left");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, -MathHelper.clamp_double(open, 0.0, maxOpen));
      ResourceManager.pheo_airlock_door.renderPart("Right");
      GL11.glPopMatrix();
      GL11.glDisable(12288);
      GL11.glDisable(12289);
   }
}
