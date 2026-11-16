package com.hbm.render.util;

import com.hbm.render.loader.HFRWavefrontObject;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

public class HorsePronter {
   public static final IModelCustom horse = new HFRWavefrontObject(new ResourceLocation("hbm", "models/mobs/horse.obj"), false).asVBO();
   public static final ResourceLocation tex_demohorse = new ResourceLocation("hbm", "textures/models/horse/horse_demo.png");
   private static Vec3[] pose = new Vec3[]{
      Vec3.createVectorHelper(0.0, 0.0, 0.0),
      Vec3.createVectorHelper(0.0, 0.0, 0.0),
      Vec3.createVectorHelper(0.0, 0.0, 0.0),
      Vec3.createVectorHelper(0.0, 0.0, 0.0),
      Vec3.createVectorHelper(0.0, 0.0, 0.0),
      Vec3.createVectorHelper(0.0, 0.0, 0.0),
      Vec3.createVectorHelper(0.0, 0.0, 0.0),
      Vec3.createVectorHelper(0.0, 0.0, 0.0)
   };
   private static Vec3[] offsets = new Vec3[]{
      Vec3.createVectorHelper(0.0, 1.125, 0.375),
      Vec3.createVectorHelper(0.125, 0.75, 0.3125),
      Vec3.createVectorHelper(-0.125, 0.75, 0.3125),
      Vec3.createVectorHelper(0.125, 0.75, -0.25),
      Vec3.createVectorHelper(-0.125, 0.75, -0.25),
      Vec3.createVectorHelper(0.0, 1.125, -0.4375),
      Vec3.createVectorHelper(0.0, 0.0, 0.0),
      Vec3.createVectorHelper(0.0, 0.0, 0.0)
   };
   public static final int id_head = 0;
   public static final int id_lfl = 1;
   public static final int id_rfl = 2;
   public static final int id_lbl = 3;
   public static final int id_rbl = 4;
   public static final int id_tail = 5;
   public static final int id_body = 6;
   public static final int id_position = 7;
   private static boolean wings = false;
   private static boolean horn = false;
   private static boolean maleSnoot = false;

   public static void reset() {
      wings = false;
      horn = false;

      for (Vec3 angles : pose) {
         angles.xCoord = 0.0;
         angles.yCoord = 0.0;
         angles.zCoord = 0.0;
      }
   }

   public static void enableHorn() {
      horn = true;
   }

   public static void enableWings() {
      wings = true;
   }

   public static void setMaleSnoot() {
      maleSnoot = true;
   }

   public static void setAlicorn() {
      enableHorn();
      enableWings();
   }

   public static void poseStandardSit() {
      double r = 60.0;
      pose(6, 0.0, -r, 0.0);
      pose(5, 0.0, 45.0, 90.0);
      pose(3, 0.0, -90.0 + r, 35.0);
      pose(4, 0.0, -90.0 + r, -35.0);
      pose(1, 0.0, r - 10.0, 5.0);
      pose(2, 0.0, r - 10.0, -5.0);
      pose(0, 0.0, r, 0.0);
   }

   public static void pose(int id, double yaw, double pitch, double roll) {
      pose[id].xCoord = yaw;
      pose[id].yCoord = pitch;
      pose[id].zCoord = roll;
   }

   public static void pront() {
      GL11.glPushMatrix();
      GL11.glDisable(2884);
      doTransforms(6);
      horse.renderPart("Body");
      if (horn) {
         renderWithTransform(0, "Head", "Mane", maleSnoot ? "NoseMale" : "NoseFemale", "HornPointy");
      } else {
         renderWithTransform(0, "Head", "Mane", maleSnoot ? "NoseMale" : "NoseFemale");
      }

      renderWithTransform(1, "LeftFrontLeg");
      renderWithTransform(2, "RightFrontLeg");
      renderWithTransform(3, "LeftBackLeg");
      renderWithTransform(4, "RightBackLeg");
      renderWithTransform(5, "Tail");
      if (wings) {
         horse.renderPart("LeftWing");
         horse.renderPart("RightWing");
      }

      GL11.glEnable(2884);
      GL11.glPopMatrix();
   }

   private static void doTransforms(int id) {
      Vec3 rotation = pose[id];
      Vec3 offset = offsets[id];
      GL11.glTranslated(offset.xCoord, offset.yCoord, offset.zCoord);
      GL11.glRotated(rotation.xCoord, 0.0, 1.0, 0.0);
      GL11.glRotated(rotation.yCoord, 1.0, 0.0, 0.0);
      GL11.glRotated(rotation.zCoord, 0.0, 0.0, 1.0);
      GL11.glTranslated(-offset.xCoord, -offset.yCoord, -offset.zCoord);
   }

   private static void renderWithTransform(int id, String... parts) {
      GL11.glPushMatrix();
      doTransforms(id);

      for (String part : parts) {
         horse.renderPart(part);
      }

      GL11.glPopMatrix();
   }
}
