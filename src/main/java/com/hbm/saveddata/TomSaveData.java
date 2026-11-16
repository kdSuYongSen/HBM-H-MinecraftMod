package com.hbm.saveddata;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

public class TomSaveData extends WorldSavedData {
   public static final String key = "impactData";
   public float dust;
   public float fire;
   public boolean impact;
   private static TomSaveData lastCachedUnsafe = null;

   public static TomSaveData forWorld(World world) {
      TomSaveData result = (TomSaveData)world.perWorldStorage.loadData(TomSaveData.class, "impactData");
      if (result == null) {
         world.perWorldStorage.setData("impactData", new TomSaveData("impactData"));
         result = (TomSaveData)world.perWorldStorage.loadData(TomSaveData.class, "impactData");
      }

      lastCachedUnsafe = result;
      return result;
   }

   public static TomSaveData getLastCachedOrNull() {
      return lastCachedUnsafe;
   }

   public static void resetLastCached() {
      lastCachedUnsafe = null;
   }

   public TomSaveData(String tagName) {
      super(tagName);
   }

   public void readFromNBT(NBTTagCompound compound) {
      this.dust = compound.getFloat("dust");
      this.fire = compound.getFloat("fire");
      this.impact = compound.getBoolean("impact");
   }

   public void writeToNBT(NBTTagCompound nbt) {
      nbt.setFloat("dust", this.dust);
      nbt.setFloat("fire", this.fire);
      nbt.setBoolean("impact", this.impact);
   }
}
