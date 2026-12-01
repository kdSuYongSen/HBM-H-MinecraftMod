// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/tileentity/RenderCombatPod.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.hashup.space.tileentity.machine.storage.TileEntityCombatDropPod;
import com.hbm.util.fauxpointtwelve.BlockPos;
import java.util.Random;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;
import com.hbm.hashup.space.content.SpaceResources;

public class RenderCombatPod extends TileEntitySpecialRenderer {
   public static Random rand = new Random();

   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float i) {
      TileEntityCombatDropPod pod = (TileEntityCombatDropPod)te;
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y + 1.5, z + 0.5);
      GL11.glEnable(2896);
      GL11.glTranslatef(0.0F, -0.25F, 0.0F);
      rand.setSeed(BlockPos.getIdentity(te.xCoord, te.yCoord, te.zCoord));
      double yaw = rand.nextDouble() * 360.0;
      double pitch = rand.nextDouble() * 8.0;
      double roll = rand.nextDouble() * 6.0;
      GL11.glRotated(yaw, 0.0, 1.0, 0.0);
      GL11.glRotated(pitch, 1.0, 0.0, 0.0);
      GL11.glRotated(roll, 0.0, 0.0, 1.0);
      int color = pod.color;
      double open = pod.prevHatchopen + (pod.hatchopen - pod.prevHatchopen) * i;
      double open2 = pod.prevHatchopen2 + (pod.hatchopen2 - pod.prevHatchopen2) * i;
      switch (color) {
         case 0:
            this.bindTexture(SpaceResources.combat_pod_skin_white);
            break;
         case 1:
            this.bindTexture(SpaceResources.combat_pod_skin_red);
            break;
         case 2:
            this.bindTexture(SpaceResources.combat_pod_skin_yellow);
            break;
         default:
            this.bindTexture(SpaceResources.combat_pod_skin_white);
      }

      GL11.glEnable(2884);
      GL11.glShadeModel(7425);
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, open * 0.013, open * 0.01);
      GL11.glRotated(open, 1.0, 0.0, 0.0);
      SpaceResources.combat_pod.renderPart("hatch1");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, -open2 * 0.013, -open * 0.01);
      GL11.glRotated(open2, 1.0, 0.0, 0.0);
      SpaceResources.combat_pod.renderPart("hatch2");
      GL11.glPopMatrix();
      SpaceResources.combat_pod.renderPart("bomb");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }
}
