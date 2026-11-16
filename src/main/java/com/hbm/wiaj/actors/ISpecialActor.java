package com.hbm.wiaj.actors;

import com.hbm.wiaj.JarScene;
import com.hbm.wiaj.WorldInAJar;
import net.minecraft.nbt.NBTTagCompound;

public interface ISpecialActor {
   void drawForegroundComponent(int var1, int var2, int var3, float var4);

   void drawBackgroundComponent(WorldInAJar var1, int var2, float var3);

   void updateActor(JarScene var1);

   void setActorData(NBTTagCompound var1);

   void setDataPoint(String var1, Object var2);
}
