package com.hbm.entity.projectile;

import api.hbm.entity.IRadarDetectableNT;
import com.hbm.blocks.ModBlocks;
import com.hbm.config.WorldConfig;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.util.DamageResistanceHandler;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.world.feature.Meteorite;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public class EntityMeteor extends Entity implements IRadarDetectableNT {
   public boolean safe = false;
   private AudioWrapper audioFly;

   public EntityMeteor(World world) {
      super(world);
      this.ignoreFrustumCheck = true;
      this.isImmuneToFire = true;
      this.setSize(4.0F, 4.0F);
   }

   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (!this.worldObj.isRemote && amount >= 250.0F && "EN".equals(DamageResistanceHandler.typeToCategory(source))) {
         this.setDead();
      }

      return false;
   }

   public List<BlockPos> getBlocksInRadius(World world, int x, int y, int z, int radius) {
      List<BlockPos> foundBlocks = new ArrayList<>();
      int rSq = radius * radius;

      for (int dx = -radius; dx <= radius; dx++) {
         for (int dy = -radius; dy <= radius; dy++) {
            for (int dz = -radius; dz <= radius; dz++) {
               if (dx * dx + dy * dy + dz * dz <= rSq) {
                  foundBlocks.add(new BlockPos(x + dx, y + dy, z + dz));
               }
            }
         }
      }

      return foundBlocks;
   }

   public void damageOrDestroyBlock(World world, int blockX, int blockY, int blockZ) {
      if (!this.safe) {
         Block block = world.getBlock(blockX, blockY, blockZ);
         if (block != null) {
            float hardness = block.getBlockHardness(world, blockX, blockY, blockZ);
            if (block != Blocks.leaves && block != Blocks.log && (!(hardness >= 0.0F) || !(hardness <= 0.3F))) {
               if (hardness < 0.0F || hardness > 5.0F) {
                  return;
               }

               if (this.rand.nextInt(6) == 1) {
                  if (block == Blocks.dirt) {
                     world.setBlock(blockX, blockY, blockZ, ModBlocks.dirt_dead);
                  } else if (block == Blocks.sand) {
                     if (this.rand.nextInt(2) == 1) {
                        world.setBlock(blockX, blockY, blockZ, Blocks.sandstone);
                     } else {
                        world.setBlock(blockX, blockY, blockZ, Blocks.glass);
                     }
                  } else if (block == Blocks.stone) {
                     world.setBlock(blockX, blockY, blockZ, Blocks.cobblestone);
                  } else if (block == Blocks.grass) {
                     world.setBlock(blockX, blockY, blockZ, ModBlocks.waste_earth);
                  }
               }
            } else {
               world.setBlockToAir(blockX, blockY, blockZ);
            }
         }
      }
   }

   public void clearMeteorPath(World world, int x, int y, int z) {
      for (BlockPos blockPos : this.getBlocksInRadius(world, x, y, z, 5)) {
         this.damageOrDestroyBlock(this.worldObj, blockPos.getX(), blockPos.getY(), blockPos.getZ());
      }
   }

   public void onUpdate() {
      if (!this.worldObj.isRemote && !WorldConfig.enableMeteorStrikes) {
         this.setDead();
      } else {
         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
         this.prevPosZ = this.posZ;
         this.motionY -= 0.03;
         if (this.motionY < -2.5) {
            this.motionY = -2.5;
         }

         this.moveEntity(this.motionX, this.motionY, this.motionZ);
         if (!this.worldObj.isRemote && this.posY < 260.0) {
            this.clearMeteorPath(this.worldObj, (int)this.posX, (int)this.posY, (int)this.posZ);
            if (this.onGround) {
               this.worldObj.createExplosion(this, this.posX, this.posY, this.posZ, 5.0F + this.rand.nextFloat(), !this.safe);
               if (WorldConfig.enableMeteorTails) {
                  ExplosionLarge.spawnRubble(this.worldObj, this.posX, this.posY, this.posZ, 15);
                  ExplosionLarge.spawnParticles(this.worldObj, this.posX, this.posY + 5.0, this.posZ, 75);
                  ExplosionLarge.spawnParticles(this.worldObj, this.posX + 5.0, this.posY, this.posZ, 75);
                  ExplosionLarge.spawnParticles(this.worldObj, this.posX - 5.0, this.posY, this.posZ, 75);
                  ExplosionLarge.spawnParticles(this.worldObj, this.posX, this.posY, this.posZ + 5.0, 75);
                  ExplosionLarge.spawnParticles(this.worldObj, this.posX, this.posY, this.posZ - 5.0, 75);
               }

               int spawnPosX = (int)(Math.round(this.posX - 0.5) + (this.safe ? 0.0 : this.motionZ * 4.0));
               int spawnPosY = (int)Math.round(this.posY - (this.safe ? 0 : 4));
               int spawnPosZ = (int)(Math.round(this.posZ - 0.5) + (this.safe ? 0.0 : this.motionZ * 4.0));
               new Meteorite().generate(this.worldObj, this.rand, spawnPosX, spawnPosY, spawnPosZ, this.safe, true, true);
               this.clearMeteorPath(this.worldObj, spawnPosX, spawnPosY, spawnPosZ);
               this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "hbm:entity.oldExplosion", 10000.0F, 0.5F + this.rand.nextFloat() * 0.1F);
               this.setDead();
            }
         }

         if (this.worldObj.isRemote) {
            if (this.isDead) {
               if (this.audioFly != null) {
                  this.audioFly.stopSound();
               }
            } else {
               if (this.audioFly == null) {
                  this.audioFly = MainRegistry.proxy
                     .getLoopedSound("hbm:entity.meteoriteFallingLoop", 0.0F, 0.0F, 0.0F, 1.0F, 200.0F, 0.9F + this.rand.nextFloat() * 0.2F, 10);
               }

               if (this.audioFly.isPlaying()) {
                  this.audioFly.keepAlive();
                  this.audioFly.updateVolume(1.0F);
                  this.audioFly.updatePosition((float)this.posX, (float)(this.posY + this.height / 2.0F), (float)this.posZ);
               } else {
                  EntityPlayer player = MainRegistry.proxy.me();
                  double distance = player.getDistanceSq(this.posX, this.posY, this.posZ);
                  if (distance < 44100.0) {
                     this.audioFly.startSound();
                  }
               }
            }

            if (WorldConfig.enableMeteorTails) {
               NBTTagCompound data = new NBTTagCompound();
               data.setString("type", "exhaust");
               data.setString("mode", "meteor");
               data.setInteger("count", 10);
               data.setDouble("width", 1.0);
               data.setDouble("posX", this.posX - this.motionX);
               data.setDouble("posY", this.posY - this.motionY);
               data.setDouble("posZ", this.posZ - this.motionZ);
               MainRegistry.proxy.effectNT(data);
            }
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public boolean isInRangeToRenderDist(double distance) {
      return true;
   }

   @SideOnly(Side.CLIENT)
   public int getBrightnessForRender(float f) {
      return 15728880;
   }

   public float getBrightness(float f) {
      return 1.0F;
   }

   protected void entityInit() {
   }

   protected void readEntityFromNBT(NBTTagCompound nbt) {
      this.safe = nbt.getBoolean("safe");
   }

   protected void writeEntityToNBT(NBTTagCompound nbt) {
      nbt.setBoolean("safe", this.safe);
   }

   @Override
   public String getUnlocalizedName() {
      return "radar.target.meteor";
   }

   @Override
   public int getBlipLevel() {
      return 13;
   }

   @Override
   public boolean canBeSeenBy(Object radar) {
      return true;
   }

   @Override
   public boolean paramsApplicable(IRadarDetectableNT.RadarScanParams params) {
      return params.scanMissiles;
   }

   @Override
   public boolean suppliesRedstone(IRadarDetectableNT.RadarScanParams params) {
      return params.scanMissiles;
   }
}
