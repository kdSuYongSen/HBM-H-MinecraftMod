package com.hbm.blocks;

import java.util.Random;
import net.minecraft.block.Block.SoundType;

public class ModSoundType extends SoundType {
   protected final String placeSound;
   protected final String breakSound;
   protected final String stepSound;

   protected ModSoundType(String placeSound, String breakSound, String stepSound, float volume, float pitch) {
      super("", volume, pitch);
      this.placeSound = placeSound;
      this.breakSound = breakSound;
      this.stepSound = stepSound;
   }

   public ModSoundType.ModEnvelopedSoundType enveloped() {
      return new ModSoundType.ModEnvelopedSoundType(this.placeSound, this.breakSound, this.stepSound, this.volume, this.frequency);
   }

   public ModSoundType.ModEnvelopedSoundType enveloped(Random random) {
      return new ModSoundType.ModEnvelopedSoundType(this.placeSound, this.breakSound, this.stepSound, this.volume, this.frequency, random);
   }

   public String func_150496_b() {
      return this.placeSound;
   }

   public String getBreakSound() {
      return this.breakSound;
   }

   public String getStepResourcePath() {
      return this.stepSound;
   }

   public static ModSoundType mod(String soundName, float volume, float pitch) {
      return new ModSoundType(modDig(soundName), modDig(soundName), modStep(soundName), volume, pitch);
   }

   public static ModSoundType customPlace(String soundName, String placeSound, float volume, float pitch) {
      return new ModSoundType(placeSound, modDig(soundName), modStep(soundName), volume, pitch);
   }

   public static ModSoundType customBreak(String soundName, String breakSound, float volume, float pitch) {
      return new ModSoundType(modDig(soundName), breakSound, modStep(soundName), volume, pitch);
   }

   public static ModSoundType customStep(String soundName, String stepSound, float volume, float pitch) {
      return new ModSoundType(modDig(soundName), modDig(soundName), stepSound, volume, pitch);
   }

   public static ModSoundType customDig(String soundName, String digSound, float volume, float pitch) {
      return new ModSoundType(digSound, digSound, modStep(soundName), volume, pitch);
   }

   public static ModSoundType customPlace(SoundType from, String placeSound, float volume, float pitch) {
      return new ModSoundType(placeSound, from.getBreakSound(), from.getStepResourcePath(), volume, pitch);
   }

   public static ModSoundType customBreak(SoundType from, String breakSound, float volume, float pitch) {
      return new ModSoundType(from.func_150496_b(), breakSound, from.getStepResourcePath(), volume, pitch);
   }

   public static ModSoundType customStep(SoundType from, String stepSound, float volume, float pitch) {
      return new ModSoundType(from.func_150496_b(), from.getBreakSound(), stepSound, volume, pitch);
   }

   public static ModSoundType customDig(SoundType from, String dig, float volume, float pitch) {
      return new ModSoundType(dig, dig, from.getStepResourcePath(), volume, pitch);
   }

   public static ModSoundType placeBreakStep(String placeSound, String breakSound, String stepSound, float volume, float pitch) {
      return new ModSoundType(placeSound, breakSound, stepSound, volume, pitch);
   }

   private static String modDig(String soundName) {
      return "hbm:dig." + soundName;
   }

   private static String modStep(String soundName) {
      return "hbm:step." + soundName;
   }

   public static class ModEnvelopedSoundType extends ModSoundType {
      private final Random random;
      private ModSoundType.SubType probableSubType = ModSoundType.SubType.PLACE;
      private ModSoundType.ModEnvelopedSoundType.Envelope volumeEnvelope = null;
      private ModSoundType.ModEnvelopedSoundType.Envelope pitchEnvelope = null;

      ModEnvelopedSoundType(String placeSound, String breakSound, String stepSound, float volume, float pitch, Random random) {
         super(placeSound, breakSound, stepSound, volume, pitch);
         this.random = random;
      }

      ModEnvelopedSoundType(String placeSound, String breakSound, String stepSound, float volume, float pitch) {
         this(placeSound, breakSound, stepSound, volume, pitch, new Random());
      }

      @Override
      public String func_150496_b() {
         this.probableSubType = ModSoundType.SubType.PLACE;
         return super.func_150496_b();
      }

      @Override
      public String getBreakSound() {
         this.probableSubType = ModSoundType.SubType.BREAK;
         return super.getBreakSound();
      }

      @Override
      public String getStepResourcePath() {
         this.probableSubType = ModSoundType.SubType.STEP;
         return super.getStepResourcePath();
      }

      public ModSoundType.ModEnvelopedSoundType volumeFunction(ModSoundType.ModEnvelopedSoundType.Envelope volumeEnvelope) {
         this.volumeEnvelope = volumeEnvelope;
         return this;
      }

      public ModSoundType.ModEnvelopedSoundType pitchFunction(ModSoundType.ModEnvelopedSoundType.Envelope pitchEnvelope) {
         this.pitchEnvelope = pitchEnvelope;
         return this;
      }

      public float getVolume() {
         return this.volumeEnvelope == null ? super.getVolume() : this.volumeEnvelope.compute(super.getVolume(), this.random, this.probableSubType);
      }

      public float getPitch() {
         return this.pitchEnvelope == null ? super.getPitch() : this.pitchEnvelope.compute(super.getPitch(), this.random, this.probableSubType);
      }

      @FunctionalInterface
      public interface Envelope {
         float compute(float var1, Random var2, ModSoundType.SubType var3);
      }
   }

   public static enum SubType {
      PLACE,
      BREAK,
      STEP;
   }
}
