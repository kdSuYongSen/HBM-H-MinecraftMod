package com.hbm.render.entity.rocket;

import com.hbm.items.weapon.sedna.factory.LegoClient;
import com.hbm.main.ResourceManager;
import com.hbm.util.Vec3NT;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderLambdaRocket extends Render {
   protected static Vec3NT vec = new Vec3NT(0.0, 0.0, 0.0);

   public void doRender(Entity entity, double x, double y, double z, float i, float j) {
      GL11.glPushMatrix();
      GL11.glTranslated(x, y, z);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.lambda_rocket_tex);
      ResourceManager.lambda_rocket.renderAll();
      vec.setComponents(x, y, z).normalizeSelf().multiply(-1.0);
      GL11.glTranslated(vec.xCoord, vec.yCoord, vec.zCoord);
      GL11.glScaled(2.0, 2.0, 2.0);
      LegoClient.renderFlare(entity, j, 1.0F, 0.75F, 0.5F);
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return ResourceManager.lambda_rocket_tex;
   }
}
