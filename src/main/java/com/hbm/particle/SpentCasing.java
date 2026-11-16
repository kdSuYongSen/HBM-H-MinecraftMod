package com.hbm.particle;

import java.util.HashMap;

public class SpentCasing implements Cloneable {
   public static final int COLOR_CASE_BRASS = 15450974;
   public static final int COLOR_CASE_EQUESTRIAN = 9796512;
   public static final int COLOR_CASE_12GA = 7697781;
   public static final int COLOR_CASE_4GA = 14211288;
   public static final int COLOR_CASE_44 = 4079166;
   public static final int COLOR_CASE_16INCH = 14192936;
   public static final int COLOR_CASE_16INCH_PHOS = 13158600;
   public static final int COLOR_CASE_16INCH_NUKE = 4805699;
   public static final int COLOR_CASE_40MM = 5329233;
   public static final HashMap<String, SpentCasing> casingMap = new HashMap<>();
   private String registryName = "CHANGEME";
   private float scaleX = 1.0F;
   private float scaleY = 1.0F;
   private float scaleZ = 1.0F;
   private int[] colors;
   private SpentCasing.CasingType type;
   private String bounceSound;
   private float bounceYaw = 1.0F;
   private float bouncePitch = 1.0F;
   private int maxAge = 240;
   public static final String PLINK_SHELL = "hbm:weapon.casing.shell";
   public static final String PLINK_SMALL = "hbm:weapon.casing.small";
   public static final String PLINK_MEDIUM = "hbm:weapon.casing.medium";
   public static final String PLINK_LARGE = "hbm:weapon.casing.large";

   public SpentCasing(SpentCasing.CasingType type) {
      this.type = type;
      if (type == SpentCasing.CasingType.SHOTGUN) {
         this.setSound("hbm:weapon.casing.shell");
      } else {
         this.setSound("hbm:weapon.casing.small");
      }
   }

   public SpentCasing register(String name) {
      this.registryName = name;
      casingMap.put(name, this);
      return this;
   }

   public SpentCasing setScale(float scale) {
      return this.setScale(scale, scale, scale);
   }

   public SpentCasing setScale(float x, float y, float z) {
      this.scaleX = x;
      this.scaleY = y;
      this.scaleZ = z;
      if (x * y * z >= 3.0F && this.type != SpentCasing.CasingType.SHOTGUN) {
         this.setSound("hbm:weapon.casing.medium");
      }

      if (x * y * z >= 100.0F && this.type != SpentCasing.CasingType.SHOTGUN) {
         this.setSound("hbm:weapon.casing.large");
      }

      return this;
   }

   public SpentCasing setColor(int... color) {
      this.colors = color;
      return this;
   }

   public SpentCasing setSound(String bounce) {
      this.bounceSound = bounce;
      return this;
   }

   @Deprecated
   public SpentCasing setupSmoke(float chance, double lift, int duration, int nodeLife) {
      return this;
   }

   public static SpentCasing fromName(String name) {
      return casingMap.get(name);
   }

   public SpentCasing setBounceMotion(float yaw, float pitch) {
      this.bounceYaw = yaw;
      this.bouncePitch = pitch;
      return this;
   }

   public SpentCasing setMaxAge(int age) {
      this.maxAge = age;
      return this;
   }

   public String getName() {
      return this.registryName;
   }

   public float getScaleX() {
      return this.scaleX;
   }

   public float getScaleY() {
      return this.scaleY;
   }

   public float getScaleZ() {
      return this.scaleZ;
   }

   public int[] getColors() {
      return this.colors;
   }

   public SpentCasing.CasingType getType() {
      return this.type;
   }

   public String getSound() {
      return this.bounceSound;
   }

   public float getBounceYaw() {
      return this.bounceYaw;
   }

   public float getBouncePitch() {
      return this.bouncePitch;
   }

   public int getMaxAge() {
      return this.maxAge;
   }

   public SpentCasing clone() {
      try {
         return (SpentCasing)super.clone();
      } catch (CloneNotSupportedException var2) {
         return new SpentCasing(this.type);
      }
   }

   public static enum CasingType {
      STRAIGHT("Straight"),
      BOTTLENECK("Bottleneck"),
      SHOTGUN("Shotgun", "ShotgunCase");

      public final String[] partNames;

      private CasingType(String... names) {
         this.partNames = names;
      }
   }
}
