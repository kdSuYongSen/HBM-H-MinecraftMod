// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/eve/WorldProviderEve.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.eve;

import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.dim.WorldChunkManagerCelestial;
import com.hbm.hashup.space.dim.WorldProviderCelestial;
import com.hbm.hashup.space.dim.eve.genlayer.GenLayerEveBiomes;
import com.hbm.hashup.space.dim.eve.genlayer.GenLayerEveRiverMix;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.main.MainRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.GenLayerRiver;
import net.minecraft.world.gen.layer.GenLayerSmooth;
import net.minecraft.world.gen.layer.GenLayerVoronoiZoom;
import net.minecraft.world.gen.layer.GenLayerZoom;
import com.hbm.hashup.space.content.SpaceFluids;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public class WorldProviderEve extends WorldProviderCelestial {
   private int chargetime;
   private float flashd;

   @Override
   public void registerWorldChunkManager() {
      this.worldChunkMgr = new WorldChunkManagerCelestial(createBiomeGenerators(this.worldObj.getSeed()));
   }

   public String getDimensionName() {
      return "Eve";
   }

   public IChunkProvider createChunkGenerator() {
      return new ChunkProviderEve(this.worldObj, this.getSeed(), false);
   }

   @Override
   public void updateWeather() {
      super.updateWeather();
      if (!this.worldObj.isRemote) {
         if (this.chargetime <= 0 || this.chargetime <= 800) {
            this.chargetime++;
         } else if (this.chargetime >= 800) {
            this.chargetime = 0;
         }
      } else if (this.chargetime >= 800) {
         this.flashd = 0.0F;
      } else if (this.chargetime >= 100) {
         if (this.flashd <= 1.0F) {
            MainRegistry.proxy.me().playSound("hbmhashup:misc.rumble", 10.0F, 1.0F);
         }

         this.flashd += 0.1F;
         this.flashd = Math.min(100.0F, this.flashd + 0.1F * (100.0F - this.flashd) * 0.15F);
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("chargetime", this.chargetime);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.chargetime = nbt.getInteger("chargetime");
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeInt(this.chargetime);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.chargetime = buf.readInt();
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Vec3 getSkyColor(Entity camera, float partialTicks) {
      Vec3 ohshit = super.getSkyColor(camera, partialTicks);
      float alpha = this.flashd <= 0.0F ? 0.0F : 1.0F - Math.min(1.0F, this.flashd / 100.0F);
      return Vec3.createVectorHelper(ohshit.xCoord + alpha, ohshit.yCoord + alpha, ohshit.zCoord + alpha);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public float getSunBrightness(float par1) {
      float imsuper = super.getSunBrightness(par1);
      float alpha = this.flashd <= 0.0F ? 0.0F : 1.0F - Math.min(1.0F, this.flashd / 100.0F);
      return imsuper + alpha * 0.7F;
   }

   @Override
   public Block getStone() {
      return SpacePlanetBlocks.eve_rock;
   }

   @Override
   public FluidStack getBedrockAcid() {
      return new FluidStack(SpaceFluids.KMnO4, 500);
   }

   private static WorldChunkManagerCelestial.BiomeGenLayers createBiomeGenerators(long seed) {
      GenLayer genlayerBiomes = new GenLayerEveBiomes(seed);
      genlayerBiomes = new GenLayerZoom(1000L, genlayerBiomes);
      genlayerBiomes = new GenLayerZoom(1001L, genlayerBiomes);
      genlayerBiomes = new GenLayerZoom(1002L, genlayerBiomes);
      genlayerBiomes = new GenLayerZoom(1003L, genlayerBiomes);
      genlayerBiomes = new GenLayerZoom(1004L, genlayerBiomes);
      genlayerBiomes = new GenLayerZoom(1005L, genlayerBiomes);
      GenLayer genlayerRiverZoom = new GenLayerZoom(1000L, genlayerBiomes);
      GenLayer genlayerRiver = new GenLayerRiver(1001L, genlayerRiverZoom);
      GenLayerSmooth genlayersmooth = new GenLayerSmooth(1000L, genlayerRiver);
      GenLayerSmooth genlayersmooth1 = new GenLayerSmooth(1000L, genlayerBiomes);
      GenLayerEveRiverMix genlayerrivermix = new GenLayerEveRiverMix(100L, genlayersmooth1, genlayersmooth);
      GenLayerVoronoiZoom genlayervoronoizoom = new GenLayerVoronoiZoom(10L, genlayerrivermix);
      return new WorldChunkManagerCelestial.BiomeGenLayers(genlayerrivermix, genlayervoronoizoom, seed);
   }
}
