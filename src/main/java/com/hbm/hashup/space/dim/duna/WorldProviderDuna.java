// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/duna/WorldProviderDuna.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.duna;

import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.dim.WorldChunkManagerCelestial;
import com.hbm.hashup.space.dim.WorldProviderCelestial;
import com.hbm.hashup.space.dim.WorldTypeTeleport;
import com.hbm.hashup.space.dim.duna.genlayer.GenLayerDiversifyDuna;
import com.hbm.hashup.space.dim.duna.genlayer.GenLayerDunaBiomes;
import com.hbm.hashup.space.dim.duna.genlayer.GenLayerDunaLowlands;
import com.hbm.hashup.space.util.SpaceMath;
import com.hbm.util.ParticleUtil;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.GenLayerFuzzyZoom;
import net.minecraft.world.gen.layer.GenLayerRiver;
import net.minecraft.world.gen.layer.GenLayerRiverMix;
import net.minecraft.world.gen.layer.GenLayerSmooth;
import net.minecraft.world.gen.layer.GenLayerVoronoiZoom;
import net.minecraft.world.gen.layer.GenLayerZoom;
import net.minecraftforge.client.event.EntityViewRenderEvent.FogDensity;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public class WorldProviderDuna extends WorldProviderCelestial {
   private int dustStormTimer = 0;
   private float dustStormIntensity = 1.0F;
   private float dustStormSmoothed = 0.0F;

   @Override
   public void registerWorldChunkManager() {
      this.worldChunkMgr = new WorldChunkManagerCelestial(createBiomeGenerators(this.worldObj.getSeed()));
   }

   public String getDimensionName() {
      return "Duna";
   }

   public IChunkProvider createChunkGenerator() {
      return new ChunkProviderDuna(this.worldObj, this.getSeed(), false);
   }

   @Override
   public void updateWeather() {
      super.updateWeather();
      this.dustStormSmoothed = (float)SpaceMath.lerp(0.008, this.dustStormSmoothed, this.dustStormIntensity);
      if (!this.worldObj.isRemote) {
         if (this.dustStormTimer <= 0) {
            if (this.dustStormIntensity >= 0.05F) {
               this.dustStormIntensity = 0.0F;
               this.dustStormTimer = this.worldObj.rand.nextInt(168000) + 12000;
            } else {
               this.dustStormIntensity = this.worldObj.rand.nextFloat() * 0.75F + 0.25F;
               this.dustStormTimer = this.worldObj.rand.nextInt(12000) + 12000;
            }
         }

         this.dustStormTimer--;
      } else if (this.dustStormSmoothed >= 0.05F && this.worldObj.rand.nextFloat() < this.dustStormSmoothed) {
         EntityLivingBase viewEntity = Minecraft.getMinecraft().renderViewEntity;
         Vec3 vec = Vec3.createVectorHelper(20.0, 0.0, 50.0);
         vec.rotateAroundZ((float)(this.worldObj.rand.nextDouble() * Math.PI * 10.0));
         vec.rotateAroundY((float)(this.worldObj.rand.nextDouble() * Math.PI * 2.0 * 5.0));
         com.hbm.hashup.space.util.SpaceParticleUtil.spawnDustFlame(this.worldObj, viewEntity.posX + vec.xCoord, viewEntity.posY, viewEntity.posZ + vec.zCoord, -4.0, 0.0, 0.0);
      }
   }

   @Override
   public float fogDensity(FogDensity event) {
      return this.dustStormSmoothed >= 0.25F ? this.dustStormSmoothed * this.dustStormSmoothed * 0.075F : super.fogDensity(event);
   }

   public boolean isDaytime() {
      return this.dustStormIntensity >= 0.2F ? false : super.isDaytime();
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("dustStormTimer", this.dustStormTimer);
      nbt.setFloat("dustStormIntensity", this.dustStormIntensity);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.dustStormTimer = nbt.getInteger("dustStormTimer");
      this.dustStormIntensity = nbt.getFloat("dustStormIntensity");
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeFloat(this.dustStormIntensity);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.dustStormIntensity = buf.readFloat();
   }

   @Override
   public void resetRainAndThunder() {
      super.resetRainAndThunder();
      this.dustStormIntensity = 0.0F;
      this.dustStormSmoothed = 0.0F;
      this.dustStormTimer = this.worldObj.rand.nextInt(168000) + 12000;
   }

   @Override
   public Block getStone() {
      return SpacePlanetBlocks.duna_rock;
   }

   @Override
   public double getHorizon() {
      return 52.0;
   }

   @Override
   public int getRespawnDimension(EntityPlayerMP player) {
      return this.worldObj.getWorldInfo().getTerrainType() == WorldTypeTeleport.martian ? this.dimensionId : super.getRespawnDimension(player);
   }

   private static WorldChunkManagerCelestial.BiomeGenLayers createBiomeGenerators(long seed) {
      GenLayer biomes = new GenLayerDunaBiomes(seed);
      biomes = new GenLayerFuzzyZoom(2000L, biomes);
      biomes = new GenLayerZoom(2001L, biomes);
      biomes = new GenLayerDiversifyDuna(1000L, biomes);
      biomes = new GenLayerZoom(1000L, biomes);
      biomes = new GenLayerDiversifyDuna(1001L, biomes);
      biomes = new GenLayerZoom(1001L, biomes);
      biomes = new GenLayerDunaLowlands(1300L, biomes);
      biomes = new GenLayerZoom(1003L, biomes);
      biomes = new GenLayerSmooth(700L, biomes);
      biomes = new GenLayerZoom(1005L, biomes);
      biomes = new GenLayerSmooth(703L, biomes);
      biomes = new GenLayerFuzzyZoom(1000L, biomes);
      biomes = new GenLayerSmooth(705L, biomes);
      biomes = new GenLayerFuzzyZoom(1001L, biomes);
      biomes = new GenLayerZoom(1006L, biomes);
      GenLayer genlayerVoronoiZoom = new GenLayerVoronoiZoom(10L, biomes);
      GenLayer genlayerRiverZoom = new GenLayerZoom(1000L, biomes);
      GenLayer genlayerRiver = new GenLayerRiver(1004L, genlayerRiverZoom);
      genlayerRiver = new GenLayerZoom(105L, genlayerRiver);
      GenLayer genlayerRiverMix = new GenLayerRiverMix(100L, biomes, genlayerRiver);
      return new WorldChunkManagerCelestial.BiomeGenLayers(genlayerRiverMix, genlayerVoronoiZoom, seed);
   }
}
