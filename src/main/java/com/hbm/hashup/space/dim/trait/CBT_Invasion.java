// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/trait/CBT_Invasion.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.trait;

import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.entity.missile.EntityCombatDropPod;
import com.hbm.entity.mob.EntityUFO;
import com.hbm.entity.mob.glyphid.EntityGlyphid;
import com.hbm.entity.mob.glyphid.EntityGlyphidBehemoth;
import com.hbm.entity.mob.glyphid.EntityGlyphidBlaster;
import com.hbm.entity.mob.glyphid.EntityGlyphidBrawler;
import com.hbm.entity.mob.glyphid.EntityGlyphidDigger;
import com.hbm.entity.mob.siege.EntitySiegeCraft;
import com.hbm.hashup.space.entity.mob.siege.EntitySiegeUFO;
import com.hbm.entity.mob.siege.SiegeTier;
import com.hbm.main.MainRegistry;
import io.netty.buffer.ByteBuf;
import java.util.Random;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraftforge.common.DimensionManager;

public class CBT_Invasion extends CelestialBodyTrait {
   public int wave;
   public int kills;
   public int killreq;
   public double waveTime;
   public boolean isInvading;
   public int lastSpawns;
   public int spawndelay;
   public int podBurstCounter = 0;
   public int podCooldown = 0;
   public boolean bossSpawned = false;
   public boolean warningPlayed;

   public CBT_Invasion() {
   }

   public CBT_Invasion(int wave, double waveTime, boolean isInvading) {
      this.wave = wave;
      this.waveTime = waveTime;
      this.isInvading = isInvading;
   }

   public void Prepare() {
      if (!this.isInvading && this.waveTime >= 0.0) {
         this.waveTime--;
         this.warningPlayed = true;
         if (this.waveTime <= 5.0) {
            this.warningPlayed = false;
         }

         if (this.waveTime <= 0.0) {
            this.isInvading = true;
         }
      }

      if (!this.isInvading) {
         ;
      }
   }

   @Override
   public void update(boolean isRemote, CelestialBody body) {
      if (!isRemote) {
         this.Prepare();
         World world = DimensionManager.getWorld(body.dimensionId);
         if (this.isInvading) {
            if (world == null || world.playerEntities.isEmpty()) {
               return;
            }

            this.LogicTick(world);
            this.HandleBurstSpawning(world);
            this.SpawnAttempt(world);
         }
      } else if (!this.isInvading && !this.warningPlayed) {
         this.warningPlayed = true;
         MainRegistry.proxy.me().playSound("hbmhashup:alarm.ping", 10.0F, 1.0F);
         MainRegistry.proxy
            .me()
            .addChatComponentMessage(new ChatComponentText("Incoming Invasion!").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED)));
      }
   }

   public void SpawnCattle(World world) {
      EntityPlayer player = (EntityPlayer)world.playerEntities.get(world.rand.nextInt(world.playerEntities.size()));
      if (player instanceof EntityPlayerMP) {
         if (!(player.posY < 50.0) || player.worldObj.getWorldInfo().getTerrainType() == WorldType.FLAT) {
            EntityPlayerMP playerMP = (EntityPlayerMP)player;
            Random rand = world.rand;
            EntityCombatDropPod pod = new EntityCombatDropPod(world);
            pod.posX = playerMP.posX + rand.nextGaussian() * 15.0;
            pod.posY = 250.0;
            pod.posZ = playerMP.posZ + rand.nextGaussian() * 15.0;
            pod.motionY = -1.5;
            int amount = 1;
            EntityGlyphid glyph;
            if (this.wave == 1) {
               amount = 2;
               glyph = new EntityGlyphid(world);
            } else if (this.wave == 2) {
               int roll = rand.nextInt(3);
               amount = Math.max(1, rand.nextInt(4));
               switch (roll) {
                  case 0:
                     glyph = new EntityGlyphid(world);
                     break;
                  case 1:
                     glyph = new EntityGlyphidBrawler(world);
                     break;
                  default:
                     glyph = new EntityGlyphidDigger(world);
               }
            } else if (this.wave >= 3) {
               int roll = rand.nextInt(5);
               amount = Math.max(1, rand.nextInt(6));
               switch (roll) {
                  case 0:
                     glyph = new EntityGlyphid(world);
                     break;
                  case 1:
                     glyph = new EntityGlyphidBrawler(world);
                     break;
                  case 2:
                     glyph = new EntityGlyphidDigger(world);
                     break;
                  case 3:
                     glyph = new EntityGlyphidBlaster(world);
                     break;
                  default:
                     glyph = new EntityGlyphidBehemoth(world);
                     amount = 1;
               }
            } else {
               glyph = new EntityGlyphid(world);
            }

            NBTTagCompound nbt = new NBTTagCompound();
            nbt.setString("id", EntityList.getEntityString(glyph));
            glyph.writeToNBT(nbt);
            pod.setPayload(nbt, amount, 2);
            world.spawnEntityInWorld(pod);
         }
      }
   }

   private void HandleBurstSpawning(World world) {
      if (this.wave <= 3) {
         if (this.podCooldown > 0) {
            this.podCooldown--;
         } else {
            Random rand = world.rand;
            if (world.getTotalWorldTime() % 10L + world.rand.nextInt(3) == 0L) {
               this.SpawnCattle(world);
               this.podBurstCounter++;
               if (this.podBurstCounter >= 3 + (this.wave - 1)) {
                  this.podBurstCounter = 0;
                  this.podCooldown = 500;
               }
            }
         }
      }
   }

   private void LogicTick(World world) {
      if (this.isInvading) {
         switch (this.wave) {
            case 0:
               this.advanceWave(world);
               break;
            case 1:
               this.killreq = 80;
               if (this.kills >= this.killreq) {
                  this.advanceWave(world);
               }
               break;
            case 2:
               this.killreq = 100;
               if (this.kills >= this.killreq) {
                  this.advanceWave(world);
               }
               break;
            case 3:
               this.killreq = 150;
               if (this.kills >= this.killreq) {
                  this.advanceWave(world);
               }
               break;
            case 4:
               this.killreq = 1;
               if (!this.bossSpawned) {
                  this.spawnBoss(world);
                  this.bossSpawned = true;
               }
         }
      }
   }

   private void advanceWave(World world) {
      this.wave++;
      this.kills = 0;
      this.broadcast(world, "Wave " + (this.wave == 4 ? "FINAL" : this.wave) + " is starting!", EnumChatFormatting.GOLD);
   }

   public void SpawnAttempt(World world) {
      if (this.wave <= 3) {
         int timer = 200;
         if (this.wave == 2) {
            timer = 100;
         }

         if (this.wave == 3) {
            timer = 80;
         }

         if (world.getTotalWorldTime() % timer == 0L) {
            EntityPlayer player = (EntityPlayer)world.playerEntities.get(world.rand.nextInt(world.playerEntities.size()));
            if (player.posY < 50.0 && player.worldObj.getWorldInfo().getTerrainType() != WorldType.FLAT) {
               return;
            }

            double spawnX = player.posX + world.rand.nextGaussian() * 30.0;
            double spawnZ = player.posZ + world.rand.nextGaussian() * 30.0;
            double spawnY = player.posY + 30.0 + world.rand.nextInt(20);
            float bigUfoChance = 0.0F;
            if (this.wave == 2) {
               bigUfoChance = 0.1F;
            } else if (this.wave == 3) {
               bigUfoChance = 0.2F;
            }

            float waveFactor = this.wave * 0.05F;
            if (waveFactor > 0.2F) {
               waveFactor = 0.2F;
            }

            float roll = world.rand.nextFloat();
            if (world.rand.nextFloat() < bigUfoChance) {
               EntitySiegeCraft bigUfo = new EntitySiegeCraft(world);
               bigUfo.setLocationAndAngles(spawnX, spawnY, spawnZ, world.rand.nextFloat() * 360.0F, 0.0F);
               float bigRoll = world.rand.nextFloat();
               SiegeTier chosen = bigRoll < 0.5F - waveFactor ? SiegeTier.STONE : SiegeTier.IRON;
               bigUfo.setTier(chosen);
               world.spawnEntityInWorld(bigUfo);
            } else {
               EntitySiegeUFO smallUfo = new EntitySiegeUFO(world);
               smallUfo.setLocationAndAngles(spawnX, spawnY, spawnZ, world.rand.nextFloat() * 360.0F, 0.0F);
               float smallRoll = world.rand.nextFloat();
               SiegeTier chosen;
               if (smallRoll < 0.15F - waveFactor * 1.5F) {
                  chosen = SiegeTier.CLAY;
               } else if (smallRoll < 0.35F - waveFactor * 1.2F) {
                  chosen = SiegeTier.STONE;
               } else if (smallRoll < 0.5F - waveFactor) {
                  chosen = SiegeTier.IRON;
               } else if (smallRoll < 0.65F - waveFactor * 0.8F) {
                  chosen = SiegeTier.SILVER;
               } else if (smallRoll < 0.8F - waveFactor * 0.5F) {
                  chosen = SiegeTier.GOLD;
               } else if (smallRoll < 0.9F - waveFactor * 0.2F) {
                  chosen = SiegeTier.DESH;
               } else if (smallRoll < 0.97F) {
                  chosen = SiegeTier.SCHRAB;
               } else {
                  chosen = SiegeTier.DNT;
               }

               smallUfo.setTier(chosen);
               world.spawnEntityInWorld(smallUfo);
            }

            this.lastSpawns++;
         }
      }
   }

   private void spawnBoss(World world) {
      EntityPlayer player = (EntityPlayer)world.playerEntities.get(world.rand.nextInt(world.playerEntities.size()));
      EntityUFO entity = new EntityUFO(world);
      entity.scanCooldown = 100;
      entity.setLocationAndAngles(player.posX, player.posY + 50.0, player.posZ, MathHelper.wrapAngleTo180_float(world.rand.nextFloat() * 360.0F), 0.0F);
      entity.rotationYawHead = entity.rotationYaw;
      entity.renderYawOffset = entity.rotationYaw;
      entity.onSpawnWithEgg((IEntityLivingData)null);
      world.spawnEntityInWorld(entity);
   }

   private void broadcast(World world, String text, EnumChatFormatting color) {
      for (Object p : world.playerEntities) {
         if (p instanceof EntityPlayer) {
            ((EntityPlayer)p).addChatComponentMessage(new ChatComponentText(text).setChatStyle(new ChatStyle().setColor(color).setBold(true)));
         }
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      nbt.setInteger("wave", this.wave);
      nbt.setInteger("kills", this.kills);
      nbt.setInteger("killreq", this.killreq);
      nbt.setDouble("waveTime", this.waveTime);
      nbt.setBoolean("isInvading", this.isInvading);
      nbt.setBoolean("warningPlayed", this.warningPlayed);
      nbt.setInteger("podBurst", this.podBurstCounter);
      nbt.setInteger("podCooldown", this.podCooldown);
      nbt.setBoolean("bossSpawned", this.bossSpawned);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      this.wave = nbt.getInteger("wave");
      this.kills = nbt.getInteger("kills");
      this.killreq = nbt.getInteger("killreq");
      this.waveTime = nbt.getDouble("waveTime");
      this.isInvading = nbt.getBoolean("isInvading");
      this.warningPlayed = nbt.getBoolean("warningPlayed");
      this.podBurstCounter = nbt.getInteger("podBurst");
      this.podCooldown = nbt.getInteger("podCooldown");
      this.bossSpawned = nbt.getBoolean("bossSpawned");
   }

   @Override
   public void writeToBytes(ByteBuf buf) {
      buf.writeInt(this.wave);
      buf.writeInt(this.kills);
      buf.writeInt(this.killreq);
      buf.writeDouble(this.waveTime);
      buf.writeBoolean(this.isInvading);
      buf.writeBoolean(this.warningPlayed);
      buf.writeInt(this.podBurstCounter);
      buf.writeInt(this.podCooldown);
      buf.writeBoolean(this.bossSpawned);
   }

   @Override
   public void readFromBytes(ByteBuf buf) {
      this.wave = buf.readInt();
      this.kills = buf.readInt();
      this.killreq = buf.readInt();
      this.waveTime = buf.readDouble();
      this.isInvading = buf.readBoolean();
      this.warningPlayed = buf.readBoolean();
      this.podBurstCounter = buf.readInt();
      this.podCooldown = buf.readInt();
      this.bossSpawned = buf.readBoolean();
   }
}
