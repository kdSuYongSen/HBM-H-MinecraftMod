package com.hbm.wiaj.actions;

import com.hbm.wiaj.JarScene;
import com.hbm.wiaj.WorldInAJar;

public interface IJarAction {
   int getDuration();

   void act(WorldInAJar var1, JarScene var2);
}
