package com.hbm.wiaj.actors;

import com.hbm.wiaj.WorldInAJar;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

public interface ITileActorRenderer {
   void renderActor(WorldInAJar var1, int var2, float var3, NBTTagCompound var4);

   void updateActor(int var1, NBTTagCompound var2);

   static void bindTexture(ResourceLocation tex) {
      Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
   }
}
