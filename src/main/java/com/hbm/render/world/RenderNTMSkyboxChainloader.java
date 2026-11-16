package com.hbm.render.world;

import com.hbm.extprop.HbmLivingProps;
import com.hbm.main.ModEventHandlerClient;
import cpw.mods.fml.client.FMLClientHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IRenderHandler;
import org.lwjgl.opengl.GL11;

public class RenderNTMSkyboxChainloader extends IRenderHandler {
   private IRenderHandler parent;
   private static final ResourceLocation digammaStar = new ResourceLocation("hbm:textures/misc/star_digamma.png");
   private static final ResourceLocation lodeStar = new ResourceLocation("hbm:textures/misc/star_lode.png");
   private static final ResourceLocation bobmazonSat = new ResourceLocation("hbm:textures/misc/sat_bobmazon.png");
   public static boolean didLastRender = false;

   public RenderNTMSkyboxChainloader(IRenderHandler parent) {
      this.parent = parent;
   }

   public void render(float partialTicks, WorldClient world, Minecraft mc) {
      if (this.parent != null) {
         if (!didLastRender) {
            didLastRender = true;
            this.parent.render(partialTicks, world, mc);
            didLastRender = false;
         }
      } else {
         RenderGlobal rg = Minecraft.getMinecraft().renderGlobal;
         world.provider.setSkyRenderer(null);
         rg.renderSky(partialTicks);
         world.provider.setSkyRenderer(this);
      }

      Tessellator tessellator = Tessellator.instance;
      GL11.glPushMatrix();
      GL11.glDepthMask(false);
      GL11.glEnable(3553);
      GL11.glEnable(3042);
      GL11.glDisable(3008);
      GL11.glDisable(2912);
      OpenGlHelper.glBlendFunc(770, 1, 1, 0);
      float var12 = 0.5F + world.rand.nextFloat() * 0.25F;
      double dist = 100.0;
      if (ModEventHandlerClient.renderLodeStar) {
         GL11.glPushMatrix();
         GL11.glRotatef(-75.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(10.0F, 0.0F, 1.0F, 0.0F);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         FMLClientHandler.instance().getClient().renderEngine.bindTexture(lodeStar);
         tessellator.startDrawingQuads();
         tessellator.addVertexWithUV(-var12, dist, -var12, 0.0, 0.0);
         tessellator.addVertexWithUV(var12, dist, -var12, 0.0, 1.0);
         tessellator.addVertexWithUV(var12, dist, var12, 1.0, 1.0);
         tessellator.addVertexWithUV(-var12, dist, var12, 1.0, 0.0);
         tessellator.draw();
         GL11.glPopMatrix();
      }

      float brightness = (float)Math.sin(world.getCelestialAngle(partialTicks) * Math.PI);
      brightness *= brightness;
      GL11.glColor4f(brightness, brightness, brightness, 1.0F);
      GL11.glPushMatrix();
      GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(world.getCelestialAngle(partialTicks) * 360.0F, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(140.0F, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(-40.0F, 0.0F, 0.0F, 1.0F);
      FMLClientHandler.instance().getClient().renderEngine.bindTexture(digammaStar);
      float digamma = HbmLivingProps.getDigamma(Minecraft.getMinecraft().thePlayer);
      var12 = 1.0F * (1.0F + digamma * 0.25F);
      dist = 100.0 - digamma * 2.5;
      tessellator.startDrawingQuads();
      tessellator.addVertexWithUV(-var12, dist, -var12, 0.0, 0.0);
      tessellator.addVertexWithUV(var12, dist, -var12, 0.0, 1.0);
      tessellator.addVertexWithUV(var12, dist, var12, 1.0, 1.0);
      tessellator.addVertexWithUV(-var12, dist, var12, 1.0, 0.0);
      tessellator.draw();
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotatef(-40.0F, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef((float)(System.currentTimeMillis() % 360000L) / 1000.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef((float)(System.currentTimeMillis() % 36000L) / 100.0F, 1.0F, 0.0F, 0.0F);
      FMLClientHandler.instance().getClient().renderEngine.bindTexture(bobmazonSat);
      var12 = 0.5F;
      dist = 100.0;
      tessellator.startDrawingQuads();
      tessellator.addVertexWithUV(-var12, dist, -var12, 0.0, 0.0);
      tessellator.addVertexWithUV(var12, dist, -var12, 0.0, 1.0);
      tessellator.addVertexWithUV(var12, dist, var12, 1.0, 1.0);
      tessellator.addVertexWithUV(-var12, dist, var12, 1.0, 0.0);
      tessellator.draw();
      GL11.glPopMatrix();
      GL11.glDepthMask(true);
      GL11.glEnable(2912);
      GL11.glDisable(3042);
      GL11.glEnable(3008);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glPopMatrix();
   }
}
