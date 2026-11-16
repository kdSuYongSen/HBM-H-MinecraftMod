package com.hbm.particle;

public class ParticleDefinition {
   public int sheetWidth = 1;
   public int sheetHeight = 1;
   public int startTint = 16777215;
   public int endTint = 16777215;
   public double startScale = 1.0;
   public double endScale = 1.0;
   public int minAge = 100;
   public int maxAge = 120;
   public boolean doesBlend = false;

   public ParticleDefinition setSize(int width, int height) {
      this.sheetWidth = width;
      this.sheetHeight = height;
      return this;
   }

   public ParticleDefinition setTint(int tint) {
      return this.setTint(tint, tint);
   }

   public ParticleDefinition setTint(int start, int end) {
      this.startTint = start;
      this.endTint = end;
      return this;
   }

   public ParticleDefinition setScale(double tint) {
      return this.setScale(tint, tint);
   }

   public ParticleDefinition setScale(double start, double end) {
      this.startScale = start;
      this.endScale = end;
      return this;
   }
}
