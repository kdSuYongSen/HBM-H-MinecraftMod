package com.hbm.render.tileentity.door;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.DoorDecl;
import com.hbm.tileentity.TileEntityDoorGeneric;
import java.nio.Buffer;
import java.nio.DoubleBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class RenderContainmentDoor implements IRenderDoors {
   public static final RenderContainmentDoor INSTANCE = new RenderContainmentDoor();

   @Override
   public void render(TileEntityDoorGeneric door, DoubleBuffer buf) {
      Minecraft.getMinecraft().getTextureManager().bindTexture(DoorDecl.QE_CONTAINMENT.getSkinFromIndex(door.getSkinIndex()));
      double maxRaise = 2.25;
      double raise = 0.0;
      if (door.state == 1) {
         raise = maxRaise;
      }

      if (door.currentAnimation != null) {
         raise = IRenderDoors.getRelevantTransformation("DOOR", door.currentAnimation)[1] * maxRaise;
      }

      GL11.glTranslated(0.25, 0.0, 0.0);
      ResourceManager.pheo_containment_door.renderPart("Frame");
      GL11.glEnable(12288);
      buf.put(new double[]{0.0, -1.0, 0.0, 3.0});
      ((Buffer)buf).rewind();
      GL11.glClipPlane(12288, buf);
      GL11.glTranslated(0.0, MathHelper.clamp_double(raise, 0.0, maxRaise), 0.0);
      ResourceManager.pheo_containment_door.renderPart("Door");
      GL11.glDisable(12288);
   }
}
