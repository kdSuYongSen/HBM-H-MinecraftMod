// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/thatmo/WorldProviderThatmo.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.thatmo;

import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.config.SpaceConfig;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.WorldProviderCelestial;
import com.hbm.hashup.space.dim.trait.CelestialBodyTrait;
import com.hbm.entity.logic.EntityBomber;
import com.hbm.main.MainRegistry;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.world.WorldUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;
import net.minecraft.world.biome.WorldChunkManagerHell;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.client.IRenderHandler;

public class WorldProviderThatmo extends WorldProviderCelestial {
   public static int chargetime;
   public static float flashd;
   public static float altitude;
   public static float randPos;
   public static float scale;
   public static float shield;
   public static float cooldown;
   public static float nmass;
   public static float shielde;
   public static float csyw;
   public static ArrayList<WorldProviderThatmo.Meteor> meteors = new ArrayList<>();
   public static ArrayList<WorldProviderThatmo.Meteor> fragments = new ArrayList<>();
   public static ArrayList<WorldProviderThatmo.Meteor> smoke = new ArrayList<>();

   @Override
   public void registerWorldChunkManager() {
      this.worldChunkMgr = new WorldChunkManagerHell(new BiomeGenThatmo(SpaceConfig.thatmoBiome), this.dimensionId);
   }

   public String getDimensionName() {
      return "Thatmo";
   }

   @Override
   public void updateWeather() {
      super.updateWeather();
      CelestialBodyTrait.CBT_BATTLEFIELD war = CelestialBody.getTrait(this.worldObj, CelestialBodyTrait.CBT_BATTLEFIELD.class);
      if (war != null) {
         if (!this.worldObj.isRemote) {
            for (Object p : this.worldObj.playerEntities) {
               long currentTime = System.currentTimeMillis();
               if (currentTime % 8000L < 50L) {
                  BlockPos playerPos = new BlockPos(((EntityPlayer)p).posX, ((EntityPlayer)p).posY, ((EntityPlayer)p).posZ);
                  int radius = 40;
                  Random rand = this.worldObj.rand;
                  int offsetX = rand.nextInt(radius * 2 + 1) - radius;
                  int offsetZ = rand.nextInt(radius * 2 + 1) - radius;
                  BlockPos targetPos = playerPos.add(offsetX, 0, offsetZ);
                  // EntityBomber.statFacCarpetJet 随 P5 移植（Thatmo 的轰炸事件）
               }
            }
         }

         Random rand = new Random();
         if (this.worldObj.isRemote) {
            EntityPlayer player = MainRegistry.proxy.me();
            if (chargetime <= 0 || chargetime <= 1000) {
               chargetime++;
               flashd = 0.0F;
            } else if (chargetime >= 100) {
               flashd += 0.3F;
               flashd = Math.min(100.0F, flashd + 0.3F * (100.0F - flashd) * 0.15F);
               if (flashd <= 5.0F) {
                  player.playSound("hbmhashup:misc.fireflash", 10.0F, 1.0F);
               }

               if (flashd >= 100.0F) {
                  chargetime = 0;
               }
            }

            if (chargetime == 285) {
               player.playSound("hbmhashup:misc.impact", 10.0F, 1.0F);
            }

            if (chargetime >= 300 && chargetime <= 430) {
               if (scale <= 0.0F || scale <= 20.0F) {
                  scale = (float)(scale + 1.5);
               }

               if (scale >= 20.0F) {
                  scale = 20.0F;
                  shield += 0.4F;
                  shield = Math.min(25.0F, shield + 0.5F * (25.0F - shield) * 0.15F);
                  nmass = Math.min(180.0F, nmass + 0.2F * (180.0F - nmass) * 0.15F);
                  shielde = Math.min(15.0F, shielde + 0.6F * (15.0F - shielde) * 0.1F);
                  csyw += 0.2F;
                  csyw = Math.min(100.0F, csyw + 0.2F * (100.0F - csyw) * 0.15F);
               }

               if (shield > 0.0F) {
                  if (cooldown <= 0.0F || cooldown <= 60.0F) {
                     cooldown = (float)(cooldown + 0.5);
                  }

                  if (cooldown >= 60.0F) {
                     this.reset();
                  }
               }
            } else {
               this.reset();
            }

            if (altitude <= 400.0F) {
               altitude += 5.0F;
            }

            if (altitude >= 400.0F) {
               altitude = 0.0F;
               randPos = this.worldObj.rand.nextFloat();
            }

            for (WorldProviderThatmo.Meteor meteor : meteors) {
               meteor.update();
            }

            for (WorldProviderThatmo.Meteor fragment : fragments) {
               fragment.update();
            }

            for (WorldProviderThatmo.Meteor smoke : WorldProviderThatmo.smoke) {
               smoke.update();
            }

            if (rand.nextInt(1) == 0) {
               WorldProviderThatmo.Meteor meteor = new WorldProviderThatmo.Meteor(
                  player.posX + rand.nextInt(16000) - 8000.0, 2017.0, player.posZ + rand.nextInt(16000) - 8000.0
               );
               meteors.add(meteor);
            }

            meteors.removeIf(x -> x.isDead);
            fragments.removeIf(xx -> xx.isDead);
            WorldProviderThatmo.smoke.removeIf(xxx -> xxx.isDead);
         }
      }
   }

   private void reset() {
      csyw = 0.0F;
      shielde = 0.0F;
      nmass = 0.0F;
      scale = 0.0F;
      shield = 0.0F;
      cooldown = 0.0F;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Vec3 getSkyColor(Entity camera, float partialTicks) {
      Vec3 ohshit = super.getSkyColor(camera, partialTicks);
      float xalpha = csyw <= 0.0F ? 0.0F : 0.5F - Math.min(0.5F, csyw / 100.0F);
      float alpha = flashd <= 0.0F ? 0.0F : 1.0F - Math.min(1.0F, flashd / 100.0F);
      return Vec3.createVectorHelper(ohshit.xCoord + alpha + xalpha, ohshit.yCoord + alpha + xalpha, ohshit.zCoord + alpha + xalpha);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Vec3 getFogColor(float x, float y) {
      Vec3 ohshit = super.getFogColor(x, y);
      float xalpha = csyw <= 0.0F ? 0.0F : 0.5F - Math.min(0.5F, csyw / 100.0F);
      float alpha = flashd <= 0.0F ? 0.0F : 1.0F - Math.min(1.0F, flashd / 100.0F);
      return Vec3.createVectorHelper(ohshit.xCoord + alpha + xalpha, ohshit.yCoord + alpha + xalpha, ohshit.zCoord + alpha + xalpha);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public IRenderHandler getSkyRenderer() {
      return new SkyProviderThatmo();
   }

   public IChunkProvider createChunkGenerator() {
      return new ChunkProviderThatmo(this.worldObj, this.getSeed(), false);
   }

   @Override
   public Block getStone() {
      return ModBlocks.sellafield_slaked;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public float getSunBrightness(float par1) {
      float imsuper = super.getSunBrightness(par1);
      float xalpha = csyw <= 0.0F ? 0.0F : 0.5F - Math.min(0.5F, csyw / 100.0F);
      float alpha = flashd <= 0.0F ? 0.0F : 1.0F - Math.min(1.0F, flashd / 100.0F);
      return imsuper * 0.1F + alpha + xalpha;
   }

   public class Meteor {
      public double posX;
      public double posY;
      public double posZ;
      public double prevPosX;
      public double prevPosY;
      public double prevPosZ;
      public double motionX;
      public double motionY;
      public double motionZ;
      public boolean isDead = false;
      public long age;
      public WorldProviderThatmo.MeteorType type;

      public Meteor(double posX, double posY, double posZ) {
         this(posX, posY, posZ, WorldProviderThatmo.MeteorType.STANDARD, -31.2, -20.8, 20.0);
      }

      public Meteor(double posX, double posY, double posZ, WorldProviderThatmo.MeteorType type, double motionX, double motionY, double motionZ) {
         this.posX = posX;
         this.posY = posY;
         this.posZ = posZ;
         this.type = type;
         this.motionX = motionX;
         this.motionY = motionY;
         this.motionZ = motionZ;
      }

      private void update() {
         Random rand = new Random();
         if (this.type != WorldProviderThatmo.MeteorType.SMOKE && this.type != WorldProviderThatmo.MeteorType.FRAGMENT) {
            WorldProviderThatmo.Meteor meteor = WorldProviderThatmo.this.new Meteor(
               this.posX + rand.nextInt(16) - 8.0,
               this.posY + rand.nextInt(16),
               this.posZ + rand.nextInt(16) - 8.0,
               WorldProviderThatmo.MeteorType.SMOKE,
               0.0,
               0.0,
               0.0
            );
            WorldProviderThatmo.smoke.add(meteor);
         }

         if (this.posY <= 500.0 && this.type != WorldProviderThatmo.MeteorType.SMOKE) {
            this.isDead = true;
         }

         if (this.type == WorldProviderThatmo.MeteorType.SMOKE) {
            this.age++;
            if (this.age >= 60L) {
               this.isDead = true;
            }
         }

         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
         this.prevPosZ = this.posZ;
         this.posX = this.posX + this.motionX;
         this.posY = this.posY + this.motionY;
         this.posZ = this.posZ + this.motionZ;
      }
   }

   public static enum MeteorType {
      STANDARD,
      FRAGMENT,
      SMOKE;
   }
}
