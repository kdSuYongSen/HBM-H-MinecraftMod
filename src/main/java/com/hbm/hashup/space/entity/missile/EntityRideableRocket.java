// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/entity/missile/EntityRideableRocket.java（1:1，仅重写包名）
package com.hbm.hashup.space.entity.missile;

import com.hbm.blocks.ILookOverlay;
import com.hbm.hashup.space.config.SpaceConfig;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.CelestialTeleporter;
import com.hbm.hashup.space.dim.SolarSystem;
import com.hbm.hashup.space.dim.SolarSystemWorldSavedData;
import com.hbm.hashup.space.dim.orbit.OrbitalStation;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.hashup.space.handler.RocketStruct;
import com.hbm.items.ISatChip;
import com.hbm.hashup.space.items.ItemVOTVdrive;
import com.hbm.items.ModItems;
import com.hbm.hashup.space.items.weapon.SpaceItemCustomMissilePart;
import com.hbm.hashup.space.items.weapon.ItemCustomRocket;
import com.hbm.main.MainRegistry;
import com.hbm.packet.PacketDispatcher;
import com.hbm.hashup.space.packet.toclient.EntityBufPacket;
import com.hbm.hashup.space.saveddata.satellites.Satellite;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.hashup.space.tileentity.machine.TileEntityOrbitalStation;
import com.hbm.hashup.space.tileentity.machine.TileEntityOrbitalStationLauncher;
import com.hbm.hashup.space.util.SpaceMath;
import com.hbm.util.CompatExternal;
import com.hbm.util.ParticleUtil;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.DimensionManager;
import com.hbm.entity.missile.EntityMissileBaseNT;
import com.hbm.hashup.space.content.SpaceItems;
import com.hbm.hashup.space.content.SpaceMissileParts;
import com.hbm.hashup.space.content.SpaceAchievements;

public class EntityRideableRocket extends EntityMissileBaseNT implements ILookOverlay, IBufPacketReceiver {
   public ItemStack navDrive;
   public EntityRideableRocket.EntityRideableRocketDummy capDummy;
   private int stateTimer = 0;
   public int decoupleTimer = 0;
   public int shroudTimer = 0;
   public int forceExitTimer = 0;
   private static final int WATCHABLE_STATE = 8;
   private static final int WATCHABLE_DRIVE = 9;
   private static final int WATCHABLE_TIMER = 10;
   private static final int WATCHABLE_ROCKET = 11;
   private double rocketVelocity = 0.0;
   private boolean sizeSet = false;
   private AudioWrapper audio;
   private EntityRideableRocket.RocketState lastState = EntityRideableRocket.RocketState.AWAITING;
   private boolean willExplode = false;
   private int satFreq = 0;
   private TileEntityOrbitalStation targetPort;
   private ItemVOTVdrive.Destination destinationOverride;

   public EntityRideableRocket(World world) {
      super(world);
      this.setSize(2.0F, 8.0F);
      this.sizeSet = false;
      this.targetX = (int)this.posX - 10000;
      this.targetZ = (int)this.posZ;
   }

   public EntityRideableRocket(World world, float x, float y, float z, ItemStack stack) {
      super(world, x, y, z, (int)x + 10000, (int)z);
      RocketStruct rocket = ItemCustomRocket.get(stack);
      this.satFreq = ISatChip.getFreqS(stack);
      this.setRocket(rocket);
      this.setSize(2.0F, (float)rocket.getHeight() + 1.0F);
   }

   public EntityRideableRocket withProgram(ItemStack stack) {
      this.navDrive = stack.copy();
      return this;
   }

   public EntityRideableRocket launchedBy(EntityLivingBase entity) {
      this.thrower = entity;
      return this;
   }

   public void beginLandingSequence(ItemVOTVdrive.Target from, ItemVOTVdrive.Target to) {
      this.motionX = 0.0;
      this.motionY = 0.0;
      this.motionZ = 0.0;
      RocketStruct rocket = this.getRocket();
      boolean expendStage = rocket.stages.size() > 0;
      if (this.getState() == EntityRideableRocket.RocketState.UNDOCKING && from.body == to.body) {
         expendStage = false;
      }

      if (expendStage) {
         rocket.stages.remove(0);
         this.setRocket(rocket);
         this.setSize(2.0F, (float)rocket.getHeight() + 1.0F);
      }

      this.setState(EntityRideableRocket.RocketState.LANDING);
      ItemVOTVdrive.Destination destination = this.getDestination();
      if (destination != null) {
         int x = destination.x;
         int y = 800;
         int z = destination.z;
         int targetDimensionId = destination.body.getDimensionId();
         EntityPlayer rider = (EntityPlayer)this.riddenByEntity;
         if (this.canRide()) {
            if (destination.body == SolarSystem.Body.ORBIT) {
               this.setState(EntityRideableRocket.RocketState.DOCKING);
               x = x * 1024 + 512;
               y = 0;
               z = z * 1024 + 512;
            }

            if (this.worldObj.provider.dimensionId != targetDimensionId) {
               if (rider != null) {
                  CelestialTeleporter.teleport(rider, targetDimensionId, x + 0.5, y, z + 0.5, false);
               } else {
                  CelestialTeleporter.teleport(this, targetDimensionId, x + 0.5, y, z + 0.5, false);
               }
            } else {
               this.posX = x + 0.5;
               this.posY = y;
               this.posZ = z + 0.5;
            }

            if (destination.body == SolarSystem.Body.ORBIT) {
               WorldServer targetWorld = DimensionManager.getWorld(targetDimensionId);
               OrbitalStation.spawn(targetWorld, x, z);
            }
         } else {
            if (rocket.capsule.part instanceof ISatChip && destination.body != SolarSystem.Body.ORBIT) {
               WorldServer targetWorld = DimensionManager.getWorld(targetDimensionId);
               if (targetWorld == null) {
                  DimensionManager.initDimension(targetDimensionId);
                  targetWorld = DimensionManager.getWorld(targetDimensionId);
               }

               if (targetWorld != null) {
                  Satellite.orbit(targetWorld, Satellite.getIDFromItem(rocket.capsule.part), this.satFreq, this.posX, this.posY, this.posZ);
               }
            } else if (rocket.capsule.part == SpaceMissileParts.rp_station_core_20) {
               OrbitalStation.addStation(x, z, CelestialBody.getBody(this.worldObj));
               if (this.thrower != null && this.thrower instanceof EntityPlayer) {
                  EntityPlayer player = (EntityPlayer)this.thrower;
                  if (!player.capabilities.isCreativeMode && !ItemVOTVdrive.wasCopied(this.navDrive)) {
                     player.triggerAchievement(SpaceAchievements.achDriveFail);
                  }
               }
            }

            this.setDead();
         }
      }
   }

   public void beginCelestialTransfer(ItemVOTVdrive.Target from, ItemVOTVdrive.Target to) {
      this.motionX = 0.0;
      this.motionY = 0.0;
      this.motionZ = 0.0;
      this.setState(EntityRideableRocket.RocketState.TRANSFER);
      RocketStruct rocket = this.getRocket();
      SolarSystemWorldSavedData data = SolarSystemWorldSavedData.get(this.worldObj);
      OrbitalStation station = data.addStation(from.body);
      int size = 10;
      double distance = SolarSystem.calculateDistanceBetweenTwoBodies(this.worldObj, from.body, to.body);
      float thrust = rocket.getThrust();
      station.setState(OrbitalStation.StationState.TRANSFER, OrbitalStation.calculateTransferTime(distance, size, thrust));
      station.orbiting = from.body;
      station.target = to.body;
      EntityPlayer rider = (EntityPlayer)this.riddenByEntity;
      int x = station.dX * 1024 + 512;
      int y = 128;
      int z = station.dZ * 1024 + 512;
      if (this.worldObj.provider.dimensionId != SpaceConfig.orbitDimension) {
         if (rider != null) {
            CelestialTeleporter.teleport(rider, SpaceConfig.orbitDimension, x + 0.5, y, z + 0.5, false);
         } else {
            CelestialTeleporter.teleport(this, SpaceConfig.orbitDimension, x + 0.5, y, z + 0.5, false);
         }
      } else {
         this.posX = x + 0.5;
         this.posY = y;
         this.posZ = z + 0.5;
      }
   }

   public void attemptLaunch() {
      ItemVOTVdrive.Target from = CelestialBody.getTarget(this.worldObj, (int)this.posX, (int)this.posZ);
      ItemVOTVdrive.Target to = this.getTarget();
      EntityRideableRocket.RocketState transitionTo = from.inOrbit ? EntityRideableRocket.RocketState.UNDOCKING : EntityRideableRocket.RocketState.LAUNCHING;
      this.targetX = (int)this.posX - 10000;
      this.targetZ = (int)this.posZ;
      if (this.getRocket().hasSufficientFuel(from.body, to.body, from.inOrbit, to.inOrbit)) {
         this.setState(transitionTo);
      }
   }

   public boolean canExitCapsule() {
      EntityRideableRocket.RocketState state = this.getState();
      return state != EntityRideableRocket.RocketState.LANDING
         && state != EntityRideableRocket.RocketState.LAUNCHING
         && state != EntityRideableRocket.RocketState.DOCKING
         && state != EntityRideableRocket.RocketState.UNDOCKING
         && state != EntityRideableRocket.RocketState.TRANSFER;
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      EntityRideableRocket.RocketState state = this.getState();
      if (!this.sizeSet) {
         this.setSize(2.0F, (float)this.getRocket().getHeight() + 1.0F);
         if (!this.worldObj.isRemote
            && (
               state == EntityRideableRocket.RocketState.LANDED
                  || state == EntityRideableRocket.RocketState.AWAITING
                  || state == EntityRideableRocket.RocketState.NEEDSFUEL
            )) {
            TileEntity te = CompatExternal.getCoreFromPos(
               this.worldObj, MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY + this.height - 1.0), MathHelper.floor_double(this.posZ)
            );
            if (te instanceof TileEntityOrbitalStation) {
               ((TileEntityOrbitalStation)te).dockRocket(this);
            } else if (te instanceof TileEntityOrbitalStationLauncher) {
               ((TileEntityOrbitalStationLauncher)te).dockRocket(this);
            }
         }
      }

      EntityPlayer rider = (EntityPlayer)this.riddenByEntity;
      if (!this.worldObj.isRemote) {
         this.rotationYaw = -90.0F;
         if (this.navDrive != null && this.navDrive.getItem() instanceof ItemVOTVdrive) {
            ItemVOTVdrive.getTarget(this.navDrive, this.worldObj);
            this.setDrive(this.navDrive);
         }

         if (this.thrower == null && rider != null) {
            this.thrower = rider;
         }

         if (state == EntityRideableRocket.RocketState.AWAITING && (rider != null && com.hbm.hashup.space.util.SpaceEntityAccess.isJumping(rider) || !this.canRide())) {
            this.attemptLaunch();
            this.thrower = rider;
         }

         if (this.thrower != null && rider == null && !this.canExitCapsule() && this.forceExitTimer < 60) {
            this.thrower.mountEntity(this);
         }

         if (state == EntityRideableRocket.RocketState.LAUNCHING) {
            if (this.isReusable()) {
               this.rotationPitch = MathHelper.clamp_float((this.stateTimer - 60) * 0.3F, 0.0F, 45.0F);
               if (this.rocketVelocity < 4.0) {
                  this.rocketVelocity = this.rocketVelocity + MathHelper.clamp_double(this.stateTimer / 120.0 * 0.05, 0.0, 0.05);
               }
            } else {
               double acceleration = this.stateTimer / 120.0;
               this.rotationPitch = MathHelper.clamp_float((this.stateTimer - 80) * 0.3F, 0.0F, 45.0F);
               if (this.rocketVelocity < 4.0) {
                  this.rocketVelocity = this.rocketVelocity + MathHelper.clamp_double(acceleration * acceleration * 0.05, 0.0, 0.05);
               }
            }

            if (FMLCommonHandler.instance().getSide() == Side.CLIENT && FMLClientHandler.instance().hasOptifine()) {
               this.rotationPitch = 0.0F;
            }
         } else if (state == EntityRideableRocket.RocketState.LANDING) {
            double targetHeight = this.worldObj.getHeightValue((int)this.posX, (int)this.posZ);
            this.rotationPitch = 0.0F;
            if (this.isReusable()) {
               this.rocketVelocity = MathHelper.clamp_double((targetHeight - this.posY) * 0.01, -1.0, -0.005);
            } else {
               this.rocketVelocity = MathHelper.clamp_double((targetHeight - this.posY) * 0.005, -0.5, -0.005);
            }

            if (this.destinationOverride == null && this.navDrive != null && this.navDrive.getItem() instanceof ItemVOTVdrive) {
               ItemVOTVdrive.Destination destination = ItemVOTVdrive.getDestination(this.navDrive);
               AxisAlignedBB bb = this.boundingBox.copy();
               bb.minY = targetHeight;
               if (!this.worldObj.getEntitiesWithinAABBExcludingEntity(this, bb, entity -> entity instanceof EntityRideableRocket).isEmpty()) {
                  int distance = this.worldObj.rand.nextBoolean() ? -5 : 5;
                  if (this.worldObj.rand.nextBoolean()) {
                     destination.x += distance;
                     this.navDrive.stackTagCompound.setInteger("x", destination.x);
                  } else {
                     destination.z += distance;
                     this.navDrive.stackTagCompound.setInteger("z", destination.z);
                  }
               }

               this.posX = destination.x + 0.5;
               this.posZ = destination.z + 0.5;
            }
         } else if (state == EntityRideableRocket.RocketState.TIPPING) {
            float tipTime = this.stateTimer * 0.1F;
            this.rotationPitch = tipTime * tipTime;
            if (this.rotationPitch > 90.0F) {
               this.rotationPitch = 90.0F;
               if (this.willExplode) {
                  this.dropNDie(null);
                  ExplosionLarge.explode(this.worldObj, this.posX, this.posY, this.posZ, 5.0F, true, false, true);
                  ExplosionLarge.spawnShrapnelShower(this.worldObj, this.posX, this.posY, this.posZ, this.motionX, this.motionY, this.motionZ, 15, 0.075);
                  this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "hbm:entity.pipefail", 10000.0F, 0.8F + this.worldObj.rand.nextFloat() * 0.4F);
               }
            }

            this.rocketVelocity = 0.0;
         } else if (state == EntityRideableRocket.RocketState.DOCKING) {
            if (this.stateTimer > 20) {
               this.rocketVelocity = 0.1;
               this.rotationPitch = 0.0F;
               if (this.targetPort == null) {
                  this.targetPort = OrbitalStation.getPort((int)this.posX, (int)this.posZ);
               }

               if (this.targetPort != null) {
                  this.posX = this.targetPort.xCoord + 0.5;
                  this.posZ = this.targetPort.zCoord + 0.5;
                  this.targetPort.despawnRocket();
                  this.targetPort.reservePort();
                  if (this.posY + this.height > this.targetPort.yCoord + 1.5) {
                     this.setState(this.isReusable() ? EntityRideableRocket.RocketState.NEEDSFUEL : EntityRideableRocket.RocketState.LANDED);
                     this.destinationOverride = null;
                     this.posY = this.targetPort.yCoord + 1.5 - this.height;
                     this.targetPort.dockRocket(this);
                     this.targetPort = null;
                  }
               } else {
                  this.rocketVelocity = 0.0;
               }
            } else {
               this.rocketVelocity = 0.0;
               this.rotationPitch = 0.0F;
            }
         } else if (state == EntityRideableRocket.RocketState.UNDOCKING) {
            this.rocketVelocity = -0.1;
            this.rotationPitch = 0.0F;
         } else if (state != EntityRideableRocket.RocketState.TRANSFER) {
            this.rocketVelocity = 0.0;
            this.rotationPitch = 0.0F;
         } else {
            this.rocketVelocity = 0.0;
            this.rotationPitch = 90.0F;
            this.forceExitTimer = 0;
            OrbitalStation station = OrbitalStation.getStationFromPosition((int)this.posX, (int)this.posZ);
            station.update(this.worldObj);
            if (station.getUnscaledProgress(0.0F) > 0.99 || station.state == OrbitalStation.StationState.ARRIVING) {
               ItemVOTVdrive.Target from = CelestialBody.getTarget(this.worldObj, (int)this.posX, (int)this.posZ);
               ItemVOTVdrive.Target to = this.getTarget();
               this.beginLandingSequence(from, to);
               SolarSystemWorldSavedData data = SolarSystemWorldSavedData.get(this.worldObj);
               data.removeStation(station);
            }

            PacketDispatcher.wrapper.sendTo(new EntityBufPacket(this.getEntityId(), this), (EntityPlayerMP)rider);
         }

         if (state == EntityRideableRocket.RocketState.LAUNCHING) {
            Vec3 motion = SpaceMath.getDirectionFromAxisAngle(this.rotationPitch - 90.0F, 180.0F - this.rotationYaw, this.rocketVelocity);
            this.motionX = motion.xCoord;
            this.motionY = motion.yCoord;
            this.motionZ = motion.zCoord;
         } else {
            this.motionX = 0.0;
            this.motionY = this.rocketVelocity;
            this.motionZ = 0.0;
         }

         if (state == EntityRideableRocket.RocketState.LANDING) {
            Material material = this.worldObj
               .getBlock(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ))
               .getMaterial();
            if (material.isLiquid()) {
               this.setState(EntityRideableRocket.RocketState.TIPPING);
            }

            if (material == Material.lava) {
               this.setOnFireFromLava();
               this.willExplode = true;
            }
         }

         if (state == EntityRideableRocket.RocketState.LAUNCHING && this.posY > 900.0
            || state == EntityRideableRocket.RocketState.UNDOCKING && this.posY < 32.0) {
            ItemVOTVdrive.Target from = CelestialBody.getTarget(this.worldObj, (int)this.posX, (int)this.posZ);
            ItemVOTVdrive.Target to = this.getTarget();
            if (this.canRide() && from.body != to.body) {
               this.beginCelestialTransfer(from, to);
            } else {
               this.beginLandingSequence(from, to);
            }
         }

         if (this.height > 8.0F) {
            double offset = this.height - 4.0F;
            if (this.capDummy != null && !this.capDummy.isDead) {
               this.capDummy.setPosition(this.posX, this.posY + offset, this.posZ);
            } else {
               this.capDummy = new EntityRideableRocket.EntityRideableRocketDummy(this.worldObj, this);
               this.capDummy.parent = this;
               this.capDummy.setPosition(this.posX, this.posY + offset, this.posZ);
               this.worldObj.spawnEntityInWorld(this.capDummy);
            }
         } else if (this.capDummy != null) {
            this.capDummy.setDead();
            this.capDummy = null;
         }
      } else {
         if (state != this.lastState) {
            if (state == EntityRideableRocket.RocketState.LAUNCHING) {
               AudioWrapper ignition = MainRegistry.proxy
                  .getLoopedSound("hbmhashup:entity.rocketIgnition", (float)this.posX, (float)this.posY, (float)this.posZ, 1.0F, 250.0F, 1.0F, 5);
               ignition.setDoesRepeat(false);
               ignition.startSound();
            }

            this.lastState = state;
            this.stateTimer = 0;
         } else if (state == EntityRideableRocket.RocketState.LAUNCHING
            || state == EntityRideableRocket.RocketState.LANDING && this.motionY > -0.4
            || state == EntityRideableRocket.RocketState.TRANSFER && OrbitalStation.clientStation.getUnscaledProgress(0.0F) <= 0.15) {
            if (this.audio == null || !this.audio.isPlaying()) {
               String rocketAudio = this.getRocket().stages.size() <= 1 ? "hbmhashup:entity.rocketFlyLight" : "hbmhashup:entity.rocketFlyHeavy";
               this.audio = MainRegistry.proxy.getLoopedSound(rocketAudio, (float)this.posX, (float)this.posY, (float)this.posZ, 1.0F, 250.0F, 1.0F, 5);
               this.audio.startSound();
            }

            this.audio.updatePosition((float)this.posX, (float)this.posY, (float)this.posZ);
            this.audio.keepAlive();
         } else if (this.audio != null) {
            this.audio.stopSound();
            this.audio = null;
         }

         if (state == EntityRideableRocket.RocketState.TRANSFER) {
            OrbitalStation station = OrbitalStation.clientStation;
            station.update(this.worldObj);
            if (station.getUnscaledProgress(0.0F) > 0.2) {
               if (this.decoupleTimer == 0) {
                  AudioWrapper decouple = MainRegistry.proxy
                     .getLoopedSound(
                        "hbmhashup:entity.rocketStage",
                        (float)this.posX,
                        (float)this.posY,
                        (float)this.posZ,
                        0.5F,
                        250.0F,
                        0.9F + this.worldObj.rand.nextFloat() * 0.2F,
                        40
                     );
                  decouple.setDoesRepeat(false);
                  decouple.startSound();
               }

               if (this.decoupleTimer == 100 && this.getRocket().stages.size() > 1) {
                  AudioWrapper decouple = MainRegistry.proxy
                     .getLoopedSound(
                        "hbmhashup:entity.rocketStage",
                        (float)this.posX,
                        (float)this.posY,
                        (float)this.posZ,
                        0.5F,
                        250.0F,
                        1.2F + this.worldObj.rand.nextFloat() * 0.2F,
                        40
                     );
                  decouple.setDoesRepeat(false);
                  decouple.startSound();
               } else if (this.decoupleTimer > 100) {
                  this.shroudTimer++;
               }

               this.decoupleTimer++;
            }
         } else {
            this.decoupleTimer = 0;
            this.shroudTimer = 0;
         }
      }

      this.setStateTimer(++this.stateTimer);
   }

   public AxisAlignedBB getBoundingBox() {
      return this.motionMult() > 0.0 ? null : this.boundingBox;
   }

   @Override
   protected double motionMult() {
      EntityRideableRocket.RocketState state = this.getState();
      return state != EntityRideableRocket.RocketState.AWAITING
            && state != EntityRideableRocket.RocketState.LANDED
            && state != EntityRideableRocket.RocketState.NEEDSFUEL
         ? 4.0
         : 0.0;
   }

   public boolean interactFirst(EntityPlayer player) {
      if (!this.canRide()) {
         return false;
      } else if (super.interactFirst(player)) {
         return true;
      } else if (this.worldObj.isRemote || this.riddenByEntity != null && this.riddenByEntity != player) {
         return false;
      } else {
         player.mountEntity(this);
         return true;
      }
   }

   public boolean handleWaterMovement() {
      return false;
   }

   public boolean handleLavaMovement() {
      return false;
   }

   public boolean canRide() {
      return this.getRocket().capsule.part.attributes[0] == SpaceItemCustomMissilePart.WarheadType.APOLLO;
   }

   public boolean isReusable() {
      return this.getRocket().capsule.part == SpaceMissileParts.rp_pod_20;
   }

   public void recallPod(ItemVOTVdrive.Destination destination) {
      this.thrower = null;
      this.destinationOverride = destination;
      this.attemptLaunch();
   }

   public void updateRiderPosition() {
      if (this.riddenByEntity != null) {
         double length = this.getMountedYOffset() + this.riddenByEntity.getYOffset();
         Vec3 target = SpaceMath.getDirectionFromAxisAngle(this.rotationPitch - 90.0F, 180.0F - this.rotationYaw, length);
         this.riddenByEntity.setPosition(this.posX + target.xCoord, this.posY + target.yCoord, this.posZ + target.zCoord);
      }
   }

   @Override
   protected void onImpact(MovingObjectPosition mop) {
      EntityRideableRocket.RocketState state = this.getState();
      if (state == EntityRideableRocket.RocketState.LANDING || state == EntityRideableRocket.RocketState.DOCKING) {
         this.motionX = 0.0;
         this.motionY = 0.0;
         this.motionZ = 0.0;
         if (state != EntityRideableRocket.RocketState.DOCKING) {
            RocketStruct rocket = this.getRocket();
            if (rocket.stages.size() > 0 && rocket.stages.get(0).fins == null) {
               this.setState(EntityRideableRocket.RocketState.TIPPING);
               this.willExplode = true;
            } else {
               this.setState(EntityRideableRocket.RocketState.LANDED);
            }

            this.destinationOverride = null;
            this.posY = this.worldObj.getHeightValue((int)this.posX, (int)this.posZ);
         }
      }
   }

   @Override
   public void onMissileImpact(MovingObjectPosition mop) {
   }

   public double getMountedYOffset() {
      return this.isReusable() ? this.height - 2.5 : this.height - 3.0;
   }

   protected void setSize(float width, float height) {
      super.setSize(width, height);
      this.sizeSet = true;
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.worldObj.isRemote || this.isDead) {
         return true;
      } else if (this.isEntityInvulnerable()) {
         return false;
      } else {
         if (this.riddenByEntity == null && source.getEntity() instanceof EntityPlayer) {
            if ((this.getRocket().stages.size() != 0 || this.getRocket().capsule.part == SpaceMissileParts.rp_pod_20)
               && this.getState() != EntityRideableRocket.RocketState.TIPPING) {
               ItemStack stack = ((EntityPlayer)source.getEntity()).getHeldItem();
               if (stack != null && stack.getItem().canHarvestBlock(Blocks.stone, stack)) {
                  this.dropNDie(source);
               }
            } else {
               this.dropNDie(source);
            }
         }

         return true;
      }
   }

   public void dropNDie(DamageSource source) {
      this.setDead();
      RocketStruct rocket = this.getRocket();
      if (rocket.stages.size() == 0) {
         ItemStack stack = new ItemStack(rocket.capsule.part);
         this.entityDropItem(stack, 0.0F);
      } else {
         ItemStack stack = ItemCustomRocket.build(rocket, true);
         this.entityDropItem(stack, 0.0F);
      }

      if (this.navDrive != null) {
         this.entityDropItem(this.navDrive, 0.0F);
      }
   }

   @Override
   public void setDead() {
      super.setDead();
      if (this.capDummy != null) {
         this.capDummy.setDead();
      }
   }

   @Override
   protected void spawnContrail() {
      EntityRideableRocket.RocketState state = this.getState();
      if (state != EntityRideableRocket.RocketState.AWAITING
         && state != EntityRideableRocket.RocketState.LANDED
         && (state != EntityRideableRocket.RocketState.LANDING || !(this.motionY <= -0.4))
         && state != EntityRideableRocket.RocketState.DOCKING
         && state != EntityRideableRocket.RocketState.UNDOCKING
         && state != EntityRideableRocket.RocketState.NEEDSFUEL
         && (state != EntityRideableRocket.RocketState.TRANSFER || !(OrbitalStation.clientStation.getUnscaledProgress(0.0F) > 0.15))) {
         double x = this.posX;
         double y = this.posY;
         double z = this.posZ;
         if (this.motionY > 0.0) {
            x = this.lastTickPosX;
            y = this.lastTickPosY;
            z = this.lastTickPosZ;
         }

         RocketStruct rocket = this.getRocket();
         if (rocket.stages.size() != 0) {
            RocketStruct.RocketStage stage = rocket.stages.get(0);
            if (state == EntityRideableRocket.RocketState.LANDING) {
               ParticleUtil.spawnGasFlame(this.worldObj, x, y, z, 0.0, -1.0, 0.0);
               double groundHeight = this.worldObj.getHeightValue((int)x, (int)z);
               double distanceToGround = y - groundHeight;
               if (distanceToGround < 10.0) {
                  ExplosionLarge.spawnShock(this.worldObj, x, groundHeight + 0.5, z, 1 + this.worldObj.rand.nextInt(3), 1.0 + this.worldObj.rand.nextGaussian());
               }
            } else if (state == EntityRideableRocket.RocketState.LAUNCHING || this.getStateTimer() < 200) {
               this.spawnContrailWithOffset(0.0, 0.0, 0.0);
               int cluster = stage.getCluster();

               for (int c = 1; c < cluster; c++) {
                  float spin = (float)c / (cluster - 1);
                  double ox = Math.cos(spin * Math.PI * 2.0) * stage.fuselage.part.bottom.radius;
                  double oz = Math.sin(spin * Math.PI * 2.0) * stage.fuselage.part.bottom.radius;
                  this.spawnContrailWithOffset(ox, 0.0, oz);
               }
            }
         } else if (state != EntityRideableRocket.RocketState.TIPPING) {
            if (this.isReusable()) {
               ParticleUtil.spawnGasFlame(this.worldObj, x + 0.5, y, z, 0.0, -1.0, 0.0);
               ParticleUtil.spawnGasFlame(this.worldObj, x - 0.5, y, z, 0.0, -1.0, 0.0);
               ParticleUtil.spawnGasFlame(this.worldObj, x, y, z + 0.5, 0.0, -1.0, 0.0);
               ParticleUtil.spawnGasFlame(this.worldObj, x, y, z - 0.5, 0.0, -1.0, 0.0);
            } else {
               double r = rocket.capsule.part.bottom.radius * 0.5;
               ParticleUtil.spawnGasFlame(this.worldObj, x + r, y, z + r, 0.25, -0.75, 0.25);
               ParticleUtil.spawnGasFlame(this.worldObj, x - r, y, z + r, -0.25, -0.75, 0.25);
               ParticleUtil.spawnGasFlame(this.worldObj, x + r, y, z - r, 0.25, -0.75, -0.25);
               ParticleUtil.spawnGasFlame(this.worldObj, x - r, y, z - r, -0.25, -0.75, -0.25);
            }

            double groundHeight = this.worldObj.getHeightValue((int)x, (int)z);
            double distanceToGround = y - groundHeight;
            if (distanceToGround < 10.0) {
               ExplosionLarge.spawnShock(this.worldObj, x, groundHeight + 0.5, z, 1 + this.worldObj.rand.nextInt(3), 1.0 + this.worldObj.rand.nextGaussian());
            }
         }
      }
   }

   public RocketStruct getRocket() {
      return RocketStruct.readFromDataWatcher(this.dataWatcher, 11);
   }

   public void setRocket(RocketStruct rocket) {
      rocket.writeToDataWatcher(this.dataWatcher, 11);
   }

   public EntityRideableRocket.RocketState getState() {
      return EntityRideableRocket.RocketState.values()[this.dataWatcher.getWatchableObjectInt(8)];
   }

   public void setState(EntityRideableRocket.RocketState state) {
      this.dataWatcher.updateObject(8, state.ordinal());
      this.dataWatcher.updateObject(10, 0);
      this.stateTimer = 0;
   }

   public ItemVOTVdrive.Target getTarget() {
      if (this.destinationOverride != null) {
         return new ItemVOTVdrive.Target(this.destinationOverride.body.getBody(), false, true);
      } else {
         ItemStack drive = this.dataWatcher.getWatchableObjectItemStack(9);
         return ItemVOTVdrive.getTarget(drive, this.worldObj);
      }
   }

   public ItemVOTVdrive.Destination getDestination() {
      if (this.destinationOverride != null) {
         return this.destinationOverride;
      } else {
         ItemStack drive = this.dataWatcher.getWatchableObjectItemStack(9);
         return ItemVOTVdrive.getDestination(drive);
      }
   }

   public void setDrive(ItemStack drive) {
      this.dataWatcher.updateObject(9, drive);
   }

   public int getStateTimer() {
      return this.dataWatcher.getWatchableObjectInt(10);
   }

   public void setStateTimer(int timer) {
      this.dataWatcher.updateObject(10, timer);
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(8, EntityRideableRocket.RocketState.AWAITING.ordinal());
      this.dataWatcher.addObjectByDataType(9, 5);
      this.dataWatcher.addObject(10, 0);
      RocketStruct.setupDataWatcher(this.dataWatcher, 11);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbt) {
      super.readEntityFromNBT(nbt);
      this.setStateTimer(nbt.getInteger("timer"));
      this.setState(EntityRideableRocket.RocketState.values()[nbt.getInteger("state")]);
      this.setRocket(RocketStruct.readFromNBT(nbt.getCompoundTag("rocket")));
      if (nbt.hasKey("drive")) {
         this.navDrive = ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("drive"));
      } else {
         this.navDrive = null;
      }

      this.satFreq = nbt.getInteger("freq");
      if (nbt.getBoolean("hasOverride")) {
         SolarSystem.Body body = CelestialBody.getBody(nbt.getInteger("overrideDim")).getEnum();
         this.destinationOverride = new ItemVOTVdrive.Destination(body, nbt.getInteger("overrideX"), nbt.getInteger("overrideZ"));
      } else {
         this.destinationOverride = null;
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setInteger("timer", this.getStateTimer());
      nbt.setInteger("state", this.getState().ordinal());
      NBTTagCompound rocketTag = new NBTTagCompound();
      this.getRocket().writeToNBT(rocketTag);
      nbt.setTag("rocket", rocketTag);
      if (this.navDrive != null) {
         NBTTagCompound driveData = new NBTTagCompound();
         this.navDrive.writeToNBT(driveData);
         nbt.setTag("drive", driveData);
      }

      nbt.setInteger("freq", this.satFreq);
      if (this.destinationOverride != null) {
         nbt.setBoolean("hasOverride", true);
         nbt.setInteger("overrideDim", this.destinationOverride.body.getDimensionId());
         nbt.setInteger("overrideX", this.destinationOverride.x);
         nbt.setInteger("overrideZ", this.destinationOverride.z);
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      EntityRideableRocket.RocketState state = this.getState();
      if (state != EntityRideableRocket.RocketState.LAUNCHING
         && state != EntityRideableRocket.RocketState.LANDING
         && state != EntityRideableRocket.RocketState.TIPPING
         && state != EntityRideableRocket.RocketState.DOCKING
         && state != EntityRideableRocket.RocketState.UNDOCKING) {
         List<String> text = new ArrayList<>();
         if (state == EntityRideableRocket.RocketState.TRANSFER) {
            OrbitalStation station = OrbitalStation.clientStation;
            double progress = station.getUnscaledProgress(0.0F);
            text.add(
               EnumChatFormatting.AQUA
                  + I18nUtil.resolveKey("station.travelling")
                  + ": "
                  + EnumChatFormatting.RESET
                  + I18nUtil.resolveKey("body." + station.target.name)
            );
            text.add(
               EnumChatFormatting.AQUA + I18nUtil.resolveKey("station.progress") + ": " + EnumChatFormatting.RESET + "" + Math.round(progress * 100.0) + "%"
            );
            ILookOverlay.printGeneric(event, "Rocket", 16776960, 4210688, text);
         } else {
            RocketStruct rocket = this.getRocket();
            if (rocket.stages.size() != 0 || this.worldObj.provider.dimensionId == SpaceConfig.orbitDimension || this.isReusable()) {
               EntityPlayer player = Minecraft.getMinecraft().thePlayer;
               ItemVOTVdrive.Target from = CelestialBody.getTarget(world, (int)this.posX, (int)this.posZ);
               ItemVOTVdrive.Target to = this.getTarget();
               boolean canLaunch = to.body != null && state == EntityRideableRocket.RocketState.AWAITING;
               if (state == EntityRideableRocket.RocketState.NEEDSFUEL) {
                  text.add(EnumChatFormatting.RED + "Rocket has no fuel!");
               } else if (canLaunch && !rocket.hasSufficientFuel(from.body, to.body, from.inOrbit, to.inOrbit)) {
                  text.add(EnumChatFormatting.RED + "Rocket can't reach destination!");
                  canLaunch = false;
               }

               if (this.riddenByEntity == null) {
                  text.add("Interact to enter");
               } else if (this.riddenByEntity != player) {
                  text.add("OCCUPIED");
               } else {
                  if (to.inOrbit) {
                     text.add("Destination: ORBITAL STATION");
                  } else if (to.body != null) {
                     text.add("Destination: " + I18nUtil.resolveKey("body." + to.body.name));
                  } else {
                     text.add("Destination: NO DRIVE INSTALLED");
                  }

                  if (canLaunch) {
                     text.add("JUMP TO LAUNCH");
                  } else if (state == EntityRideableRocket.RocketState.LANDED) {
                     text.add("Insert next drive to continue");
                  }

                  ItemStack stack = player.getHeldItem();
                  if ((state == EntityRideableRocket.RocketState.LANDED || state == EntityRideableRocket.RocketState.AWAITING)
                     && stack != null
                     && stack.getItem() instanceof ItemVOTVdrive
                     && ItemVOTVdrive.getProcessed(stack)) {
                     text.add("Interact to swap drive");
                  }
               }

               ILookOverlay.printGeneric(event, "Rocket", 16776960, 4210688, text);
            }
         }
      }
   }

   public boolean canBePushed() {
      return true;
   }

   @Override
   public ItemStack getMissileItemForInfo() {
      return new ItemStack(SpaceItems.rocket_custom);
   }

   @Override
   public List<ItemStack> getDebris() {
      return null;
   }

   @Override
   public ItemStack getDebrisRareDrop() {
      return null;
   }

   @Override
   public void serialize(ByteBuf buf) {
      OrbitalStation.getStationFromPosition((int)this.posX, (int)this.posZ).serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      OrbitalStation.clientStation = OrbitalStation.deserialize(buf);
   }

   public static class EntityRideableRocketDummy extends Entity implements ILookOverlay {
      public EntityRideableRocket parent;
      private static final int WATCHABLE_PARENT_ID = 3;

      public EntityRideableRocketDummy(World world) {
         super(world);
         this.setSize(4.0F, 2.5F);
      }

      public EntityRideableRocketDummy(World world, EntityRideableRocket parent) {
         this(world);
         this.parent = parent;
         this.dataWatcher.updateObject(3, parent.getEntityId());
      }

      protected void entityInit() {
         this.dataWatcher.addObject(3, 0);
      }

      public void onUpdate() {
         if (!this.worldObj.isRemote) {
            if (this.parent == null || this.parent.isDead) {
               this.setDead();
            }
         } else if (this.parent == null) {
            Entity entity = this.worldObj.getEntityByID(this.dataWatcher.getWatchableObjectInt(3));
            if (entity != null && entity instanceof EntityRideableRocket) {
               this.parent = (EntityRideableRocket)entity;
            }
         }
      }

      protected void writeEntityToNBT(NBTTagCompound nbt) {
      }

      public boolean writeToNBTOptional(NBTTagCompound nbt) {
         return false;
      }

      public void readEntityFromNBT(NBTTagCompound nbt) {
         this.setDead();
      }

      @Override
      public void printHook(Pre event, World world, int x, int y, int z) {
         if (this.parent != null) {
            this.parent.printHook(event, world, x, y, z);
         }
      }

      public boolean interactFirst(EntityPlayer player) {
         return this.parent == null ? false : this.parent.interactFirst(player);
      }

      public boolean canBeCollidedWith() {
         return true;
      }

      public boolean attackEntityFrom(DamageSource source, float amount) {
         return this.parent == null ? false : this.parent.attackEntityFrom(source, amount);
      }
   }

   public static enum RocketState {
      AWAITING,
      LAUNCHING,
      LANDING,
      LANDED,
      TIPPING,
      DOCKING,
      UNDOCKING,
      NEEDSFUEL,
      TRANSFER;
   }
}
