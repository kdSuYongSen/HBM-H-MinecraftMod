package com.hbm.render.loader;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import net.minecraft.client.renderer.Tessellator;

@Deprecated
public class HbmGroupObject {
   public String name;
   public ArrayList<HbmFace> faces = new ArrayList<>();
   public int glDrawingMode;

   public HbmGroupObject() {
      this("");
   }

   public HbmGroupObject(String name) {
      this(name, -1);
   }

   public HbmGroupObject(String name, int glDrawingMode) {
      this.name = name;
      this.glDrawingMode = glDrawingMode;
   }

   @SideOnly(Side.CLIENT)
   public void render(float currentTime) {
      if (this.faces.size() > 0) {
         Tessellator tessellator = Tessellator.instance;
         tessellator.startDrawing(this.glDrawingMode);
         this.render(currentTime, tessellator);
         tessellator.draw();
      }
   }

   @SideOnly(Side.CLIENT)
   public void render(float currentTime, Tessellator tessellator) {
      if (this.faces.size() > 0) {
         for (HbmFace face : this.faces) {
            face.addFaceForRender(currentTime, tessellator);
         }
      }
   }
}
