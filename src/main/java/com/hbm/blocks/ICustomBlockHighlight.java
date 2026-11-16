package com.hbm.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.world.World;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import org.lwjgl.opengl.GL11;

public interface ICustomBlockHighlight {
   @SideOnly(Side.CLIENT)
   boolean shouldDrawHighlight(World var1, int var2, int var3, int var4);

   @SideOnly(Side.CLIENT)
   void drawHighlight(DrawBlockHighlightEvent var1, World var2, int var3, int var4, int var5);

   @SideOnly(Side.CLIENT)
   static void setup() {
      GL11.glEnable(3042);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.4F);
      GL11.glLineWidth(2.0F);
      GL11.glDisable(3553);
      GL11.glDepthMask(false);
   }

   @SideOnly(Side.CLIENT)
   static void cleanup() {
      GL11.glDepthMask(true);
      GL11.glEnable(3553);
      GL11.glDisable(3042);
   }
}
