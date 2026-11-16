package com.hbm.render.tileentity.door;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.DoorDecl;
import com.hbm.tileentity.TileEntityDoorGeneric;
import java.nio.DoubleBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class RenderSlidingDoor implements IRenderDoors {
   public static final RenderSlidingDoor INSTANCE = new RenderSlidingDoor();

   @Override
   public void render(TileEntityDoorGeneric door, DoubleBuffer buf) {
      Minecraft.getMinecraft().getTextureManager().bindTexture(DoorDecl.QE_SLIDING.getSkinFromIndex(door.getSkinIndex()));
      double maxOpen = 0.95;
      double open = 0.0;
      if (door.state == 1) {
         open = maxOpen;
      }

      if (door.currentAnimation != null) {
         open = IRenderDoors.getRelevantTransformation("DOOR", door.currentAnimation)[1] * maxOpen;
      }

      GL11.glDisable(2884);
      GL11.glTranslated(0.53125, 0.001, 0.5);
      ResourceManager.pheo_sliding_door.renderPart("Frame");
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, MathHelper.clamp_double(open, 0.0, maxOpen));
      ResourceManager.pheo_sliding_door.renderPart("Left");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, -MathHelper.clamp_double(open, 0.0, maxOpen));
      ResourceManager.pheo_sliding_door.renderPart("Right");
      GL11.glPopMatrix();
   }
}
