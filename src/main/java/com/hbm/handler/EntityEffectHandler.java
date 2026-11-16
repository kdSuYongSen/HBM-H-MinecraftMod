package com.hbm.handler;

import com.hbm.config.GeneralConfig;
import com.hbm.config.RadiationConfig;
import com.hbm.config.ServerConfig;
import com.hbm.config.WorldConfig;
import com.hbm.entity.mob.EntityCreeperNuclear;
import com.hbm.entity.mob.EntityDuck;
import com.hbm.entity.mob.EntityQuackos;
import com.hbm.extprop.HbmLivingProps;
import com.hbm.extprop.HbmPlayerProps;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.interfaces.IArmorModDash;
import com.hbm.items.armor.ArmorFSB;
import com.hbm.items.weapon.sedna.factory.ConfettiUtil;
import com.hbm.lib.ModDamageSource;
import com.hbm.main.MainRegistry;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.packet.toclient.ExtPropPacket;
import com.hbm.particle.helper.FlameCreator;
import com.hbm.potion.HbmPotion;
import com.hbm.util.ArmorRegistry;
import com.hbm.util.ArmorUtil;
import com.hbm.util.ContaminationUtil;
import com.hbm.world.biome.BiomeGenCraterBase;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

public class EntityEffectHandler {
   public static void onUpdate(EntityLivingBase entity) {
      if (entity.ticksExisted % 20 == 0) {
         HbmLivingProps.setRadBuf(entity, HbmLivingProps.getRadEnv(entity));
         HbmLivingProps.setRadEnv(entity, 0.0F);
      }

      if (entity instanceof EntityPlayer && entity == MainRegistry.proxy.me()) {
         EntityPlayer player = MainRegistry.proxy.me();
         if (player != null) {
            BiomeGenBase biome = player.worldObj.getBiomeGenForCoords((int)Math.floor(player.posX), (int)Math.floor(player.posZ));
            if (biome == BiomeGenCraterBase.craterBiome || biome == BiomeGenCraterBase.craterInnerBiome) {
               Random rand = player.getRNG();

               for (int i = 0; i < 3; i++) {
                  player.worldObj
                     .spawnParticle(
                        "townaura",
                        player.posX + rand.nextGaussian() * 3.0,
                        player.posY + rand.nextGaussian() * 2.0,
                        player.posZ + rand.nextGaussian() * 3.0,
                        0.0,
                        0.0,
                        0.0
                     );
               }
            }
         }
      }

      if (entity instanceof EntityPlayerMP) {
         HbmLivingProps props = HbmLivingProps.getData(entity);
         HbmPlayerProps pprps = HbmPlayerProps.getData((EntityPlayerMP)entity);
         if (pprps.shield < pprps.getEffectiveMaxShield() && entity.ticksExisted > pprps.lastDamage + 60) {
            int tsd = entity.ticksExisted - (pprps.lastDamage + 60);
            pprps.shield = pprps.shield + Math.min(pprps.getEffectiveMaxShield() - pprps.shield, 0.005F * tsd);
         }

         if (pprps.shield > pprps.getEffectiveMaxShield()) {
            pprps.shield = pprps.getEffectiveMaxShield();
         }

         PacketThreading.createSendToThreadedPacket(new ExtPropPacket(props, pprps), (EntityPlayerMP)entity);
      }

      if (!entity.worldObj.isRemote) {
         if (GeneralConfig.enable528NetherBurn && entity instanceof EntityPlayer && !entity.isImmuneToFire() && entity.worldObj.provider.isHellWorld) {
            entity.setFire(5);
         }

         BiomeGenBase biome = entity.worldObj.getBiomeGenForCoords((int)Math.floor(entity.posX), (int)Math.floor(entity.posZ));
         float radiation = 0.0F;
         if (biome == BiomeGenCraterBase.craterOuterBiome) {
            radiation = WorldConfig.craterBiomeOuterRad;
         }

         if (biome == BiomeGenCraterBase.craterBiome) {
            radiation = WorldConfig.craterBiomeRad;
         }

         if (biome == BiomeGenCraterBase.craterInnerBiome) {
            radiation = WorldConfig.craterBiomeInnerRad;
         }

         if (entity.isWet()) {
            radiation *= WorldConfig.craterBiomeWaterMult;
         }

         if (radiation > 0.0F) {
            ContaminationUtil.contaminate(entity, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.CREATIVE, radiation / 20.0F);
         }
      }

      handleContamination(entity);
      handleContagion(entity);
      handleRadiationEffect(entity);
      handleRadiationFX(entity);
      handleDigamma(entity);
      handleLungDisease(entity);
      handleOil(entity);
      handlePollution(entity);
      handleTemperature(entity);
      handleDashing(entity);
      handlePlinking(entity);
      if (entity instanceof EntityPlayer) {
         handleFauxLadder((EntityPlayer)entity);
      }
   }

   private static void handleFauxLadder(EntityPlayer player) {
      HbmPlayerProps props = HbmPlayerProps.getData(player);
      if (props.isOnLadder) {
         double climbSpeed = 0.15;
         if (player.motionX < -climbSpeed) {
            player.motionX = -climbSpeed;
         }

         if (player.motionX > climbSpeed) {
            player.motionX = climbSpeed;
         }

         if (player.motionZ < -climbSpeed) {
            player.motionZ = -climbSpeed;
         }

         if (player.motionZ > climbSpeed) {
            player.motionZ = climbSpeed;
         }

         player.fallDistance = 0.0F;
         if (player.motionY < -climbSpeed) {
            player.motionY = -climbSpeed;
         }

         if (player.isSneaking() && player.motionY < 0.0) {
            player.motionY = 0.0;
         }

         if (player.isCollidedHorizontally) {
            player.motionY = 0.2;
         }

         props.isOnLadder = false;
         if (!player.worldObj.isRemote) {
            ArmorUtil.resetFlightTime(player);
         }
      }
   }

   private static void handleContamination(EntityLivingBase entity) {
      if (!entity.worldObj.isRemote) {
         List<HbmLivingProps.ContaminationEffect> contamination = HbmLivingProps.getCont(entity);
         List<HbmLivingProps.ContaminationEffect> rem = new ArrayList<>();

         for (HbmLivingProps.ContaminationEffect con : contamination) {
            ContaminationUtil.contaminate(
               entity,
               ContaminationUtil.HazardType.RADIATION,
               con.ignoreArmor ? ContaminationUtil.ContaminationType.RAD_BYPASS : ContaminationUtil.ContaminationType.CREATIVE,
               con.getRad()
            );
            con.time--;
            if (con.time <= 0) {
               rem.add(con);
            }
         }

         contamination.removeAll(rem);
      }
   }

   private static void handleRadiationEffect(EntityLivingBase entity) {
      if (!entity.isDead) {
         if (!entity.worldObj.isRemote) {
            if (!(entity instanceof EntityPlayer) || !((EntityPlayer)entity).capabilities.isCreativeMode) {
               World world = entity.worldObj;
               float eRad = HbmLivingProps.getRadiation(entity);
               if (entity.getClass().equals(EntityCreeper.class) && eRad >= 200.0F && entity.getHealth() > 0.0F) {
                  if (world.rand.nextInt(3) == 0) {
                     EntityCreeperNuclear creep = new EntityCreeperNuclear(world);
                     creep.setLocationAndAngles(entity.posX, entity.posY, entity.posZ, entity.rotationYaw, entity.rotationPitch);
                     world.spawnEntityInWorld(creep);
                     entity.setDead();
                  } else {
                     entity.attackEntityFrom(ModDamageSource.radiation, 100.0F);
                  }
               } else if (entity instanceof EntityCow && !(entity instanceof EntityMooshroom) && eRad >= 50.0F) {
                  EntityMooshroom cow = new EntityMooshroom(world);
                  cow.setLocationAndAngles(entity.posX, entity.posY, entity.posZ, entity.rotationYaw, entity.rotationPitch);
                  world.spawnEntityInWorld(cow);
                  entity.setDead();
               } else if (entity instanceof EntityVillager && eRad >= 500.0F) {
                  EntityZombie zomb = new EntityZombie(world);
                  zomb.setLocationAndAngles(entity.posX, entity.posY, entity.posZ, entity.rotationYaw, entity.rotationPitch);
                  world.spawnEntityInWorld(zomb);
                  entity.setDead();
               } else if (entity.getClass().equals(EntityDuck.class) && eRad >= 200.0F) {
                  EntityQuackos quacc = new EntityQuackos(world);
                  quacc.setLocationAndAngles(entity.posX, entity.posY, entity.posZ, entity.rotationYaw, entity.rotationPitch);
                  world.spawnEntityInWorld(quacc);
                  entity.setDead();
               } else if (!(eRad < 200.0F) && !ContaminationUtil.isRadImmune(entity)) {
                  if (eRad > 2500.0F) {
                     HbmLivingProps.setRadiation(entity, 2500.0F);
                  }

                  if (eRad >= 1000.0F) {
                     entity.attackEntityFrom(ModDamageSource.radiation, 1000.0F);
                     HbmLivingProps.setRadiation(entity, 0.0F);
                     if (entity.getHealth() > 0.0F && !(entity instanceof EntityPlayer)) {
                        entity.setHealth(0.0F);
                        entity.onDeath(ModDamageSource.radiation);
                     }

                     if (entity instanceof EntityPlayer && entity.getHealth() <= 0.0F) {
                        ((EntityPlayer)entity).triggerAchievement(MainRegistry.achRadDeath);
                     }
                  } else if (eRad >= 800.0F) {
                     if (world.rand.nextInt(300) == 0) {
                        entity.addPotionEffect(new PotionEffect(Potion.confusion.id, 150, 0));
                     }

                     if (world.rand.nextInt(300) == 0) {
                        entity.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 200, 2));
                     }

                     if (world.rand.nextInt(300) == 0) {
                        entity.addPotionEffect(new PotionEffect(Potion.weakness.id, 200, 2));
                     }

                     if (world.rand.nextInt(500) == 0) {
                        entity.addPotionEffect(new PotionEffect(Potion.poison.id, 60, 2));
                     }

                     if (world.rand.nextInt(700) == 0) {
                        entity.addPotionEffect(new PotionEffect(Potion.wither.id, 60, 1));
                     }
                  } else if (eRad >= 600.0F) {
                     if (world.rand.nextInt(300) == 0) {
                        entity.addPotionEffect(new PotionEffect(Potion.confusion.id, 150, 0));
                     }

                     if (world.rand.nextInt(300) == 0) {
                        entity.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 200, 2));
                     }

                     if (world.rand.nextInt(300) == 0) {
                        entity.addPotionEffect(new PotionEffect(Potion.weakness.id, 200, 2));
                     }

                     if (world.rand.nextInt(500) == 0) {
                        entity.addPotionEffect(new PotionEffect(Potion.poison.id, 60, 1));
                     }
                  } else if (eRad >= 400.0F) {
                     if (world.rand.nextInt(300) == 0) {
                        entity.addPotionEffect(new PotionEffect(Potion.confusion.id, 150, 0));
                     }

                     if (world.rand.nextInt(500) == 0) {
                        entity.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 100, 0));
                     }

                     if (world.rand.nextInt(300) == 0) {
                        entity.addPotionEffect(new PotionEffect(Potion.weakness.id, 100, 1));
                     }
                  } else if (eRad >= 200.0F) {
                     if (world.rand.nextInt(300) == 0) {
                        entity.addPotionEffect(new PotionEffect(Potion.confusion.id, 100, 0));
                     }

                     if (world.rand.nextInt(500) == 0) {
                        entity.addPotionEffect(new PotionEffect(Potion.weakness.id, 100, 0));
                     }

                     if (entity instanceof EntityPlayer) {
                        ((EntityPlayer)entity).triggerAchievement(MainRegistry.achRadPoison);
                     }
                  }
               }
            }
         }
      }
   }

   private static void handleRadiationFX(EntityLivingBase entity) {
      World world = entity.worldObj;
      if (!world.isRemote) {
         if (ContaminationUtil.isRadImmune(entity)) {
            return;
         }

         int ix = MathHelper.floor_double(entity.posX);
         int iy = MathHelper.floor_double(entity.posY);
         int iz = MathHelper.floor_double(entity.posZ);
         float rad = ChunkRadiationManager.proxy.getRadiation(world, ix, iy, iz);
         if (world.provider.isHellWorld && RadiationConfig.hellRad > 0.0 && rad < RadiationConfig.hellRad) {
            rad = (float)RadiationConfig.hellRad;
         }

         if (rad > 0.0F) {
            ContaminationUtil.contaminate(entity, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.CREATIVE, rad / 20.0F);
         }

         if (entity instanceof EntityPlayer && ((EntityPlayer)entity).capabilities.isCreativeMode) {
            return;
         }

         Random rand = new Random(entity.getEntityId());
         int r600 = rand.nextInt(600);
         int r1200 = rand.nextInt(1200);
         if (HbmLivingProps.getRadiation(entity) > 600.0F) {
            if ((world.getTotalWorldTime() + r600) % 600L < 20L && canVomit(entity)) {
               NBTTagCompound nbt = new NBTTagCompound();
               nbt.setString("type", "vomit");
               nbt.setString("mode", "blood");
               nbt.setInteger("count", 25);
               nbt.setInteger("entity", entity.getEntityId());
               PacketThreading.createAllAroundThreadedPacket(
                  new AuxParticlePacketNT(nbt, 0.0, 0.0, 0.0), new TargetPoint(entity.dimension, entity.posX, entity.posY, entity.posZ, 25.0)
               );
               if ((world.getTotalWorldTime() + r600) % 600L == 1L) {
                  world.playSoundEffect(ix, iy, iz, "hbm:player.vomit", 1.0F, 1.0F);
                  entity.addPotionEffect(new PotionEffect(Potion.hunger.id, 60, 19));
               }
            }
         } else if (HbmLivingProps.getRadiation(entity) > 200.0F && (world.getTotalWorldTime() + r1200) % 1200L < 20L && canVomit(entity)) {
            NBTTagCompound nbt = new NBTTagCompound();
            nbt.setString("type", "vomit");
            nbt.setString("mode", "normal");
            nbt.setInteger("count", 15);
            nbt.setInteger("entity", entity.getEntityId());
            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(nbt, 0.0, 0.0, 0.0), new TargetPoint(entity.dimension, entity.posX, entity.posY, entity.posZ, 25.0)
            );
            if ((world.getTotalWorldTime() + r1200) % 1200L == 1L) {
               world.playSoundEffect(ix, iy, iz, "hbm:player.vomit", 1.0F, 1.0F);
               entity.addPotionEffect(new PotionEffect(Potion.hunger.id, 60, 19));
            }
         }

         if (HbmLivingProps.getRadiation(entity) > 900.0F && (world.getTotalWorldTime() + rand.nextInt(10)) % 10L == 0L) {
            NBTTagCompound nbt = new NBTTagCompound();
            nbt.setString("type", "sweat");
            nbt.setInteger("count", 1);
            nbt.setInteger("block", Block.getIdFromBlock(Blocks.redstone_block));
            nbt.setInteger("entity", entity.getEntityId());
            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(nbt, 0.0, 0.0, 0.0), new TargetPoint(entity.dimension, entity.posX, entity.posY, entity.posZ, 25.0)
            );
         }
      } else {
         float radiation = HbmLivingProps.getRadiation(entity);
         if (entity instanceof EntityPlayer && radiation > 600.0F) {
            NBTTagCompound nbt = new NBTTagCompound();
            nbt.setString("type", "radiation");
            nbt.setInteger("count", radiation > 900.0F ? 4 : (radiation > 800.0F ? 2 : 1));
            MainRegistry.proxy.effectNT(nbt);
         }
      }
   }

   private static void handleDigamma(EntityLivingBase entity) {
      if (!entity.worldObj.isRemote) {
         float digamma = HbmLivingProps.getDigamma(entity);
         if (digamma < 0.01F) {
            return;
         }

         int chance = Math.max(10 - (int)digamma, 1);
         if (chance == 1 || entity.getRNG().nextInt(chance) == 0) {
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "sweat");
            data.setInteger("count", 1);
            data.setInteger("block", Block.getIdFromBlock(Blocks.soul_sand));
            data.setInteger("entity", entity.getEntityId());
            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(data, 0.0, 0.0, 0.0), new TargetPoint(entity.dimension, entity.posX, entity.posY, entity.posZ, 25.0)
            );
         }
      }
   }

   private static void handleContagion(EntityLivingBase entity) {
      if (ServerConfig.ENABLE_MKU.get()) {
         World world = entity.worldObj;
         if (!entity.worldObj.isRemote) {
            Random rand = entity.getRNG();
            int minute = 1200;
            int hour = 60 * minute;
            int contagion = HbmLivingProps.getContagion(entity);
            if (entity instanceof EntityPlayer) {
               EntityPlayer player = (EntityPlayer)entity;
               int randSlot = rand.nextInt(player.inventory.mainInventory.length);
               ItemStack stack = player.inventory.getStackInSlot(randSlot);
               if (rand.nextInt(100) == 0) {
                  stack = player.inventory.armorItemInSlot(rand.nextInt(4));
               }

               if (stack != null && stack.getMaxStackSize() == 1) {
                  if (contagion > 0) {
                     if (!stack.hasTagCompound()) {
                        stack.stackTagCompound = new NBTTagCompound();
                     }

                     stack.stackTagCompound.setBoolean("ntmContagion", true);
                  } else if (stack.hasTagCompound()
                     && stack.stackTagCompound.getBoolean("ntmContagion")
                     && (!ArmorUtil.checkForHaz2(player) || !ArmorRegistry.hasProtection(player, 3, ArmorRegistry.HazardClass.BACTERIA))) {
                     HbmLivingProps.setContagion(player, 3 * hour);
                  }
               }
            }

            if (contagion > 0) {
               HbmLivingProps.setContagion(entity, contagion - 1);
               if (contagion < 2 * hour + 55 * minute && contagion % 20 == 0) {
                  double range = entity.isWet() ? 16.0 : 2.0;

                  for (Entity ent : world.getEntitiesWithinAABBExcludingEntity(entity, entity.boundingBox.expand(range, range, range))) {
                     if (ent instanceof EntityLivingBase) {
                        EntityLivingBase living = (EntityLivingBase)ent;
                        if (HbmLivingProps.getContagion(living) <= 0
                           && (!ArmorUtil.checkForHaz2(living) || !ArmorRegistry.hasProtection(living, 3, ArmorRegistry.HazardClass.BACTERIA))) {
                           HbmLivingProps.setContagion(living, 3 * hour);
                        }
                     }

                     if (ent instanceof EntityItem) {
                        ItemStack stackx = ((EntityItem)ent).getEntityItem();
                        if (!stackx.hasTagCompound()) {
                           stackx.stackTagCompound = new NBTTagCompound();
                        }

                        stackx.stackTagCompound.setBoolean("ntmContagion", true);
                     }
                  }
               }

               if (contagion < 2 * hour && rand.nextInt(1000) == 0) {
                  entity.addPotionEffect(new PotionEffect(Potion.confusion.id, 20, 0));
               }

               if (contagion < 1 * hour && rand.nextInt(100) == 0) {
                  entity.addPotionEffect(new PotionEffect(Potion.confusion.id, 60, 0));
                  entity.addPotionEffect(new PotionEffect(Potion.weakness.id, 300, 4));
               }

               if (contagion < 30 * minute && rand.nextInt(400) == 0) {
                  entity.attackEntityFrom(ModDamageSource.mku, 1.0F);
               }

               if (contagion < 5 * minute && rand.nextInt(100) == 0) {
                  entity.attackEntityFrom(ModDamageSource.mku, 2.0F);
               }

               if (contagion < 30 * minute && (contagion + entity.getEntityId()) % 200 < 20 && canVomit(entity)) {
                  NBTTagCompound nbt = new NBTTagCompound();
                  nbt.setString("type", "vomit");
                  nbt.setString("mode", "blood");
                  nbt.setInteger("count", 25);
                  nbt.setInteger("entity", entity.getEntityId());
                  PacketThreading.createAllAroundThreadedPacket(
                     new AuxParticlePacketNT(nbt, 0.0, 0.0, 0.0), new TargetPoint(entity.dimension, entity.posX, entity.posY, entity.posZ, 25.0)
                  );
                  if ((contagion + entity.getEntityId()) % 200 == 19) {
                     world.playSoundEffect(entity.posX, entity.posY, entity.posZ, "hbm:player.vomit", 1.0F, 1.0F);
                  }
               }

               if (contagion == 0) {
                  entity.attackEntityFrom(ModDamageSource.mku, 1000.0F);
               }
            }
         }
      }
   }

   private static void handleLungDisease(EntityLivingBase entity) {
      if (!entity.worldObj.isRemote) {
         if (entity instanceof EntityPlayer && ((EntityPlayer)entity).capabilities.isCreativeMode) {
            HbmLivingProps.setBlackLung(entity, 0);
            HbmLivingProps.setAsbestos(entity, 0);
         } else {
            int bl = HbmLivingProps.getBlackLung(entity);
            if (bl > 0 && bl < 72000.0) {
               HbmLivingProps.setBlackLung(entity, HbmLivingProps.getBlackLung(entity) - 1);
            }

            double blacklung = Math.min(HbmLivingProps.getBlackLung(entity), 144000);
            double asbestos = Math.min(HbmLivingProps.getAsbestos(entity), 72000);
            double soot = PollutionHandler.getPollution(
               entity.worldObj,
               (int)Math.floor(entity.posX),
               (int)Math.floor(entity.posY + entity.getEyeHeight()),
               (int)Math.floor(entity.posZ),
               PollutionHandler.PollutionType.SOOT
            );
            if (!(entity instanceof EntityPlayer)) {
               soot = 0.0;
            }

            if (ArmorRegistry.hasProtection(entity, 3, ArmorRegistry.HazardClass.PARTICLE_COARSE)) {
               soot = 0.0;
            }

            boolean coughs = blacklung / 144000.0 > 0.25 || asbestos / 72000.0 > 0.25 || soot > 30.0;
            if (coughs) {
               boolean coughsCoal = blacklung / 144000.0 > 0.5;
               boolean coughsALotOfCoal = blacklung / 144000.0 > 0.8;
               boolean coughsBlood = asbestos / 72000.0 > 0.75 || blacklung / 144000.0 > 0.75;
               double blacklungDelta = 1.0 - blacklung / 144000.0;
               double asbestosDelta = 1.0 - asbestos / 72000.0;
               double sootDelta = 1.0 - Math.min(soot / 100.0, 1.0);
               double total = 1.0 - blacklungDelta * asbestosDelta;
               World world = entity.worldObj;
               if (total > 0.75) {
                  entity.addPotionEffect(new PotionEffect(Potion.weakness.id, 100, 2));
               }

               if (total > 0.95) {
                  entity.addPotionEffect(new PotionEffect(Potion.confusion.id, 100, 0));
               }

               total = 1.0 - blacklungDelta * asbestosDelta * sootDelta;
               int freq = Math.max((int)(1000.0 - 950.0 * total), 20);
               if (world.getTotalWorldTime() % freq == entity.getEntityId() % freq) {
                  world.playSoundEffect(entity.posX, entity.posY, entity.posZ, "hbm:player.cough", 1.0F, 1.0F);
                  if (coughsBlood) {
                     NBTTagCompound nbt = new NBTTagCompound();
                     nbt.setString("type", "vomit");
                     nbt.setString("mode", "blood");
                     nbt.setInteger("count", 5);
                     nbt.setInteger("entity", entity.getEntityId());
                     PacketThreading.createAllAroundThreadedPacket(
                        new AuxParticlePacketNT(nbt, 0.0, 0.0, 0.0), new TargetPoint(entity.dimension, entity.posX, entity.posY, entity.posZ, 25.0)
                     );
                  }

                  if (coughsCoal) {
                     NBTTagCompound nbt = new NBTTagCompound();
                     nbt.setString("type", "vomit");
                     nbt.setString("mode", "smoke");
                     nbt.setInteger("count", coughsALotOfCoal ? 50 : 10);
                     nbt.setInteger("entity", entity.getEntityId());
                     PacketThreading.createAllAroundThreadedPacket(
                        new AuxParticlePacketNT(nbt, 0.0, 0.0, 0.0), new TargetPoint(entity.dimension, entity.posX, entity.posY, entity.posZ, 25.0)
                     );
                  }
               }
            }
         }
      }
   }

   private static void handleOil(EntityLivingBase entity) {
      if (!entity.worldObj.isRemote) {
         int oil = HbmLivingProps.getOil(entity);
         if (oil > 0) {
            if (entity.isBurning()) {
               HbmLivingProps.setOil(entity, 0);
               entity.worldObj.newExplosion(null, entity.posX, entity.posY + entity.height / 2.0F, entity.posZ, 3.0F, false, true);
            } else {
               HbmLivingProps.setOil(entity, oil - 1);
            }

            if (entity.ticksExisted % 5 == 0) {
               NBTTagCompound nbt = new NBTTagCompound();
               nbt.setString("type", "sweat");
               nbt.setInteger("count", 1);
               nbt.setInteger("block", Block.getIdFromBlock(Blocks.coal_block));
               nbt.setInteger("entity", entity.getEntityId());
               PacketThreading.createAllAroundThreadedPacket(
                  new AuxParticlePacketNT(nbt, 0.0, 0.0, 0.0), new TargetPoint(entity.dimension, entity.posX, entity.posY, entity.posZ, 25.0)
               );
            }
         }
      }
   }

   private static void handlePollution(EntityLivingBase entity) {
      if (RadiationConfig.enablePollution) {
         if (RadiationConfig.enablePoison && !ArmorRegistry.hasProtection(entity, 3, ArmorRegistry.HazardClass.GAS_BLISTERING) && entity.ticksExisted % 60 == 0
            )
          {
            float poison = PollutionHandler.getPollution(
               entity.worldObj,
               (int)Math.floor(entity.posX),
               (int)Math.floor(entity.posY + entity.getEyeHeight()),
               (int)Math.floor(entity.posZ),
               PollutionHandler.PollutionType.POISON
            );
            if (poison > 10.0F) {
               if (poison < 25.0F) {
                  entity.addPotionEffect(new PotionEffect(Potion.poison.id, 100, 0));
               } else if (poison < 50.0F) {
                  entity.addPotionEffect(new PotionEffect(Potion.poison.id, 100, 1));
               } else {
                  entity.addPotionEffect(new PotionEffect(Potion.wither.id, 100, 2));
               }
            }
         }

         if (RadiationConfig.enableLeadPoisoning
            && !ArmorRegistry.hasProtection(entity, 3, ArmorRegistry.HazardClass.PARTICLE_FINE)
            && entity.ticksExisted % 60 == 0) {
            float poison = PollutionHandler.getPollution(
               entity.worldObj,
               (int)Math.floor(entity.posX),
               (int)Math.floor(entity.posY + entity.getEyeHeight()),
               (int)Math.floor(entity.posZ),
               PollutionHandler.PollutionType.HEAVYMETAL
            );
            if (poison > 25.0F) {
               if (poison < 50.0F) {
                  entity.addPotionEffect(new PotionEffect(HbmPotion.lead.id, 100, 0));
               } else if (poison < 75.0F) {
                  entity.addPotionEffect(new PotionEffect(HbmPotion.lead.id, 100, 2));
               } else {
                  entity.addPotionEffect(new PotionEffect(HbmPotion.lead.id, 100, 2));
               }
            }
         }
      }
   }

   private static void handleTemperature(Entity entity) {
      if (entity instanceof EntityLivingBase) {
         if (!entity.worldObj.isRemote) {
            EntityLivingBase living = (EntityLivingBase)entity;
            HbmLivingProps props = HbmLivingProps.getData(living);
            Random rand = living.getRNG();
            if (entity.isEntityAlive()) {
               if (living.isImmuneToFire()) {
                  props.fire = 0;
                  props.phosphorus = 0;
               }

               double x = living.posX;
               double y = living.posY;
               double z = living.posZ;
               if (living.isInWater() || living.isWet()) {
                  props.fire = 0;
               }

               if (props.fire > 0) {
                  props.fire--;
                  if ((living.ticksExisted + living.getEntityId()) % 15 == 0) {
                     living.worldObj
                        .playSoundEffect(living.posX, living.posY + living.height / 2.0F, living.posZ, "random.fizz", 1.0F, 1.5F + rand.nextFloat() * 0.5F);
                  }

                  if ((living.ticksExisted + living.getEntityId()) % 40 == 0) {
                     living.attackEntityFrom(DamageSource.onFire, 2.0F);
                  }

                  FlameCreator.composeEffect(
                     entity.worldObj,
                     x - living.width / 2.0F + living.width * rand.nextDouble(),
                     y + rand.nextDouble() * living.height,
                     z - living.width / 2.0F + living.width * rand.nextDouble(),
                     FlameCreator.META_FIRE
                  );
               }

               if (props.phosphorus > 0) {
                  props.phosphorus--;
                  if ((living.ticksExisted + living.getEntityId()) % 15 == 0) {
                     living.worldObj
                        .playSoundEffect(living.posX, living.posY + living.height / 2.0F, living.posZ, "random.fizz", 1.0F, 1.5F + rand.nextFloat() * 0.5F);
                  }

                  if ((living.ticksExisted + living.getEntityId()) % 40 == 0) {
                     living.attackEntityFrom(DamageSource.onFire, 5.0F);
                  }

                  FlameCreator.composeEffect(
                     entity.worldObj,
                     x - living.width / 2.0F + living.width * rand.nextDouble(),
                     y + rand.nextDouble() * living.height,
                     z - living.width / 2.0F + living.width * rand.nextDouble(),
                     FlameCreator.META_FIRE
                  );
               }

               if (props.balefire > 0) {
                  props.balefire--;
                  if ((living.ticksExisted + living.getEntityId()) % 15 == 0) {
                     living.worldObj
                        .playSoundEffect(living.posX, living.posY + living.height / 2.0F, living.posZ, "random.fizz", 1.0F, 1.5F + rand.nextFloat() * 0.5F);
                  }

                  ContaminationUtil.contaminate(living, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.CREATIVE, 5.0F);
                  if ((living.ticksExisted + living.getEntityId()) % 20 == 0) {
                     living.attackEntityFrom(DamageSource.onFire, 5.0F);
                  }

                  FlameCreator.composeEffect(
                     entity.worldObj,
                     x - living.width / 2.0F + living.width * rand.nextDouble(),
                     y + rand.nextDouble() * living.height,
                     z - living.width / 2.0F + living.width * rand.nextDouble(),
                     FlameCreator.META_BALEFIRE
                  );
               }

               if (props.blackFire > 0) {
                  props.blackFire--;
                  if ((living.ticksExisted + living.getEntityId()) % 10 == 0) {
                     living.worldObj
                        .playSoundEffect(living.posX, living.posY + living.height / 2.0F, living.posZ, "random.fizz", 1.0F, 1.5F + rand.nextFloat() * 0.5F);
                  }

                  ContaminationUtil.contaminate(living, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.CREATIVE, 5.0F);
                  if ((living.ticksExisted + living.getEntityId()) % 10 == 0) {
                     living.attackEntityFrom(DamageSource.onFire, 10.0F);
                  }

                  FlameCreator.composeEffect(
                     entity.worldObj,
                     x - living.width / 2.0F + living.width * rand.nextDouble(),
                     y + rand.nextDouble() * living.height,
                     z - living.width / 2.0F + living.width * rand.nextDouble(),
                     FlameCreator.META_BLACK
                  );
               }

               if ((props.fire > 0 || props.phosphorus > 0 || props.balefire > 0 || props.blackFire > 0) && !entity.isEntityAlive()) {
                  ConfettiUtil.decideConfetti(living, DamageSource.onFire);
               }
            }
         }
      }
   }

   private static void handleDashing(Entity entity) {
      if (entity instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)entity;
         HbmPlayerProps props = HbmPlayerProps.getData(player);
         props.setDashCount(0);
         ArmorFSB chestplate = null;
         int armorDashCount = 0;
         int armorModDashCount = 0;
         if (ArmorFSB.hasFSBArmor(player)) {
            ItemStack plate = player.inventory.armorInventory[2];
            chestplate = (ArmorFSB)plate.getItem();
         }

         if (chestplate != null) {
            armorDashCount = chestplate.dashCount;
         }

         for (int armorSlot = 0; armorSlot < 4; armorSlot++) {
            ItemStack armorStack = player.inventory.armorInventory[armorSlot];
            if (armorStack != null && armorStack.getItem() instanceof ItemArmor) {
               for (int modSlot = 0; modSlot < 8; modSlot++) {
                  ItemStack mod = ArmorModHandler.pryMods(armorStack)[modSlot];
                  if (mod != null && mod.getItem() instanceof IArmorModDash) {
                     int count = ((IArmorModDash)mod.getItem()).getDashes();
                     armorModDashCount += count;
                  }
               }
            }
         }

         int dashCount = armorDashCount + armorModDashCount;
         boolean dashActivated = props.getKeyPressed(HbmKeybinds.EnumKeybind.DASH);
         if (dashCount * 30 < props.getStamina()) {
            props.setStamina(dashCount * 30);
         }

         if (dashCount > 0) {
            int perDash = 30;
            int stamina = props.getStamina();
            props.setDashCount(dashCount);
            if (props.getDashCooldown() <= 0) {
               if (dashActivated && stamina >= perDash) {
                  Vec3 lookingIn = player.getLookVec();
                  Vec3 strafeVec = player.getLookVec();
                  strafeVec.rotateAroundY((float) (Math.PI / 2));
                  int forward = (int)Math.signum(player.moveForward);
                  int strafe = (int)Math.signum(player.moveStrafing);
                  if (forward == 0 && strafe == 0) {
                     forward = 1;
                  }

                  player.addVelocity(lookingIn.xCoord * forward + strafeVec.xCoord * strafe, 0.0, lookingIn.zCoord * forward + strafeVec.zCoord * strafe);
                  player.motionY = 0.0;
                  player.fallDistance = 0.0F;
                  player.playSound("hbm:weapon.rocketFlame", 1.0F, 1.0F);
                  props.setDashCooldown(5);
                  stamina -= perDash;
               }
            } else {
               props.setDashCooldown(props.getDashCooldown() - 1);
               props.setKeyPressed(HbmKeybinds.EnumKeybind.DASH, false);
            }

            if (stamina < props.getDashCount() * perDash) {
               if (++stamina % perDash == perDash - 1) {
                  player.playSound("hbm:item.techBoop", 1.0F, 1.0F + 0.083333336F * (stamina / perDash));
                  stamina++;
               }
            }

            props.setStamina(stamina);
         }
      }
   }

   private static void handlePlinking(Entity entity) {
      if (entity instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)entity;
         HbmPlayerProps props = HbmPlayerProps.getData(player);
         if (props.plinkCooldown > 0) {
            props.plinkCooldown--;
         }
      }
   }

   private static boolean canVomit(Entity e) {
      return !e.isCreatureType(EnumCreatureType.waterCreature, false);
   }
}
