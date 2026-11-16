package com.hbm.render.tileentity.door;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.DoorDecl;
import com.hbm.tileentity.TileEntityDoorGeneric;
import java.nio.DoubleBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class RenderFireDoor implements IRenderDoors {
   public static final RenderFireDoor INSTANCE = new RenderFireDoor();

   @Override
   public void render(TileEntityDoorGeneric door, DoubleBuffer buf) {
      Minecraft.getMinecraft().getTextureManager().bindTexture(DoorDecl.FIRE_DOOR.getSkinFromIndex(door.getSkinIndex()));
      double maxRaise = 2.75;
      double raise = 0.0;
      if (door.state == 1) {
         raise = maxRaise;
      }

      if (door.currentAnimation != null) {
         raise = IRenderDoors.getRelevantTransformation("DOOR", door.currentAnimation)[1] * maxRaise;
      }

      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(-0.5, 0.0, 0.0);
      ResourceManager.pheo_fire_door.renderPart("Frame");
      GL11.glTranslated(0.0, MathHelper.clamp_double(raise, 0.0, maxRaise), 0.0);
      ResourceManager.pheo_fire_door.renderPart("Door");
   }
}
