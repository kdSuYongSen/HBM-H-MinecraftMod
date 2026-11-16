package com.hbm.render.tileentity.door;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.DoorDecl;
import com.hbm.tileentity.TileEntityDoorGeneric;
import java.nio.Buffer;
import java.nio.DoubleBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class RenderSlidingBlastDoor implements IRenderDoors {
   public static final RenderSlidingBlastDoor INSTANCE = new RenderSlidingBlastDoor();

   @Override
   public void render(TileEntityDoorGeneric door, DoubleBuffer buf) {
      Minecraft.getMinecraft().getTextureManager().bindTexture(DoorDecl.SLIDE_DOOR.getSkinFromIndex(door.getSkinIndex()));
      double maxOpen = 2.125;
      double open = 0.0;
      double lock = 0.0;
      if (door.state == 1) {
         open = maxOpen;
         lock = 90.0;
      }

      if (door.currentAnimation != null) {
         open = IRenderDoors.getRelevantTransformation("DOOR", door.currentAnimation)[1] * maxOpen;
         lock = IRenderDoors.getRelevantTransformation("LOCK", door.currentAnimation)[0] * 90.0;
      }

      GL11.glDisable(2884);
      ResourceManager.pheo_blast_door.renderPart("Frame");
      GL11.glEnable(12288);
      buf.put(new double[]{0.0, 0.0, 1.0, 2.5});
      ((Buffer)buf).rewind();
      GL11.glClipPlane(12288, buf);
      GL11.glEnable(12289);
      buf.put(new double[]{0.0, 0.0, -1.0, 2.5});
      ((Buffer)buf).rewind();
      GL11.glClipPlane(12289, buf);
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, MathHelper.clamp_double(open, 0.0, maxOpen));
      ResourceManager.pheo_blast_door.renderPart("LeftDoor");
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.8125, 0.0);
      GL11.glRotated(90.0 + lock, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -1.8125, 0.0);
      ResourceManager.pheo_blast_door.renderPart("RightLock");
      GL11.glPopMatrix();
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, -MathHelper.clamp_double(open, 0.0, maxOpen));
      ResourceManager.pheo_blast_door.renderPart("RightDoor");
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.8125, 0.0);
      GL11.glRotated(90.0 + lock, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -1.8125, 0.0);
      ResourceManager.pheo_blast_door.renderPart("LeftLock");
      GL11.glPopMatrix();
      GL11.glPopMatrix();
      GL11.glDisable(12288);
      GL11.glDisable(12289);
   }
}
