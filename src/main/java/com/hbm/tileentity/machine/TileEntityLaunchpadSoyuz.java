package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import api.hbm.item.IDesignatorItem;
import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.entity.missile.EntityRocketSoyuz;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerLaunchpadSoyuz;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUILaunchpadSoyuz;
import com.hbm.items.ISatChip;
import com.hbm.items.ModItems;
import com.hbm.items.special.ItemSatellite;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.module.portmanager.ModulePortManFluidAdaptive;
import com.hbm.module.portmanager.ModulePortManPower;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.EnumUtil;
import com.hbm.util.Vec3NT;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityLaunchpadSoyuz
   extends TileEntityMachineBase
   implements IEnergyReceiverMK2,
   IFluidStandardReceiverMK2,
   IGUIProvider,
   IControlReceiver,
   IRORValueProvider,
   IRORInteractive {
   public long power;
   public static final long maxPower = 1000000L;
   public static final long CONSUMPTION = 10000L;
   public FluidTank[] tanks;
   public static final int INDEX_STRUT1 = 0;
   public static final int INDEX_STRUT2 = 1;
   public static final int INDEX_STRUT3 = 2;
   public static final int INDEX_STRUT4 = 3;
   public static final int INDEX_STRUT5 = 4;
   public static final int INDEX_CARRIAGE = 5;
   public static final int INDEX_ROTOR = 6;
   public static final int INDEX_TILT = 7;
   public float[] positions = new float[8];
   public float[] prevPositions = new float[8];
   public float[] speed = new float[8];
   public float[] target = new float[8];
   public float[] syncPositions = new float[8];
   protected int turnProgress;
   public TileEntityLaunchpadSoyuz.SoyuzStatus soyuzStatus = TileEntityLaunchpadSoyuz.SoyuzStatus.ABSENT;
   public TileEntityLaunchpadSoyuz.ComponentStatus strutStatus = TileEntityLaunchpadSoyuz.ComponentStatus.RETRACT;
   public TileEntityLaunchpadSoyuz.ComponentStatus carriageStatus = TileEntityLaunchpadSoyuz.ComponentStatus.RETRACT;
   public TileEntityLaunchpadSoyuz.ComponentStatus rotorStatus = TileEntityLaunchpadSoyuz.ComponentStatus.RETRACT;
   public boolean cargoMode = false;
   public int loadedType = -1;
   public int fuelCountdown = 0;
   public static final int FUEL_DURATION = 300;
   public static final int COUNTDOWN_DURATION = 600;
   public int countdown;
   private AudioWrapper[] audios;
   private Integer targetX;
   private Integer targetZ;
   protected ModulePortManFluidAdaptive moduleFluidPorts;
   protected ModulePortManPower modulePowerPorts;
   protected TilePort.PortDef[] cachedPorts;

   public TileEntityLaunchpadSoyuz() {
      super(27);
      this.tanks = new FluidTank[2];
      this.tanks[0] = new FluidTank(Fluids.KEROSENE_REFORM, 128000);
      this.tanks[1] = new FluidTank(Fluids.OXYGEN, 128000);
      this.audios = new AudioWrapper[3];
      this.moduleFluidPorts = new ModulePortManFluidAdaptive(this).setInputTanks(this.getReceivingTanks());
      this.modulePowerPorts = new ModulePortManPower(this);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 2 + rot.offsetX * 1, this.yCoord + 1, this.zCoord + dir.offsetZ * 2 + rot.offsetZ * 1, dir),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 2 - rot.offsetX * 1, this.yCoord + 1, this.zCoord + dir.offsetZ * 2 - rot.offsetZ * 1, dir),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 2 - rot.offsetX * 7, this.yCoord + 1, this.zCoord + dir.offsetZ * 2 - rot.offsetZ * 7, dir),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 2 - rot.offsetX * 9, this.yCoord + 1, this.zCoord + dir.offsetZ * 2 - rot.offsetZ * 9, dir),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 10 + rot.offsetX * 1, this.yCoord + 1, this.zCoord - dir.offsetZ * 10 + rot.offsetZ * 1, dir.getOpposite()
            ),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 10 - rot.offsetX * 1, this.yCoord + 1, this.zCoord - dir.offsetZ * 10 - rot.offsetZ * 1, dir.getOpposite()
            ),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 10 - rot.offsetX * 7, this.yCoord + 1, this.zCoord - dir.offsetZ * 10 - rot.offsetZ * 7, dir.getOpposite()
            ),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 10 - rot.offsetX * 9, this.yCoord + 1, this.zCoord - dir.offsetZ * 10 - rot.offsetZ * 9, dir.getOpposite()
            ),
            TilePort.PortDef.make(
               this.xCoord + dir.offsetX * 1 - rot.offsetX * 10, this.yCoord + 1, this.zCoord + dir.offsetZ * 1 - rot.offsetZ * 10, rot.getOpposite()
            ),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 1 - rot.offsetX * 10, this.yCoord + 1, this.zCoord - dir.offsetZ * 1 - rot.offsetZ * 10, rot.getOpposite()
            ),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 7 - rot.offsetX * 10, this.yCoord + 1, this.zCoord - dir.offsetZ * 7 - rot.offsetZ * 10, rot.getOpposite()
            ),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 9 - rot.offsetX * 10, this.yCoord + 1, this.zCoord - dir.offsetZ * 9 - rot.offsetZ * 10, rot.getOpposite()
            )
         };
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.launchpadSoyuz";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.moduleFluidPorts.update(this.getPorts());
         this.modulePowerPorts.update(this.getPorts());
         this.power = Library.chargeTEFromItems(this.slots, 8, this.power, 1000000L);
         this.tanks[0].loadTank(4, 5, this.slots);
         this.tanks[1].loadTank(6, 7, this.slots);
         if (this.hasRocketLoaded()) {
            this.loadedType = this.slots[0].getItemDamage();
         } else {
            boolean isMoving = false;

            for (int i = 0; i < this.positions.length; i++) {
               if (!this.finishedMoving(i)) {
                  isMoving = true;
                  break;
               }
            }

            if (!isMoving) {
               this.soyuzStatus = TileEntityLaunchpadSoyuz.SoyuzStatus.ABSENT;
            }

            this.loadedType = -1;
         }

         if (this.power >= 10000L) {
            this.updateStates();
            this.move();
            this.power -= 10000L;
         }

         for (int ix = 0; ix <= 4; ix++) {
            if (this.finishedMoving(ix) && this.wasMoving(ix)) {
               ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
               ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
               double x = this.xCoord + 0.5 - dir.offsetX * 4 + rot.offsetX * 2;
               double z = this.zCoord + 0.5 - dir.offsetZ * 4 + rot.offsetZ * 2;
               this.worldObj.playSoundEffect(x, this.yCoord + 25, z, "hbm:door.sliding_seal_stop", 35.0F, 0.75F);
            }
         }

         this.networkPackNT(300);
      } else {
         for (int ixx = 0; ixx < this.positions.length; ixx++) {
            this.prevPositions[ixx] = this.positions[ixx];
            if (this.turnProgress > 0) {
               this.positions[ixx] = this.positions[ixx] + (this.syncPositions[ixx] - this.positions[ixx]) / this.turnProgress;
               this.turnProgress--;
            } else {
               this.positions[ixx] = this.syncPositions[ixx];
            }
         }

         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         double x = this.xCoord + 0.5 - dir.offsetX * 4 - rot.offsetX * 4;
         double z = this.zCoord + 0.5 - dir.offsetZ * 4 - rot.offsetZ * 4;
         if ((
               this.soyuzStatus == TileEntityLaunchpadSoyuz.SoyuzStatus.FUELING
                  || this.soyuzStatus == TileEntityLaunchpadSoyuz.SoyuzStatus.READY
                  || this.soyuzStatus == TileEntityLaunchpadSoyuz.SoyuzStatus.LAUNCHING
            )
            && this.hasOxidizer()
            && MainRegistry.proxy.me().getDistanceSq(this.xCoord + 0.5, this.yCoord + 2, this.zCoord + 0.5) <= 10000.0) {
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "tower");
            data.setFloat("lift", 0.0F);
            data.setFloat("base", 0.5F);
            data.setFloat("max", 2.0F);
            data.setInteger("life", 70 + this.worldObj.rand.nextInt(30));
            data.setDouble("posX", x + this.worldObj.rand.nextGaussian() * 0.75);
            data.setDouble("posZ", z + this.worldObj.rand.nextGaussian() * 0.75);
            data.setDouble("posY", this.yCoord + 4);
            data.setBoolean("noWind", true);
            data.setFloat("alphaMod", 2.0F);
            data.setFloat("strafe", 0.075F);

            for (int ixxx = 0; ixxx < 3; ixxx++) {
               MainRegistry.proxy.effectNT(data);
            }
         }

         List<EntityRocketSoyuz> entities = this.worldObj
            .getEntitiesWithinAABB(EntityRocketSoyuz.class, AxisAlignedBB.getBoundingBox(x - 1.0, this.yCoord + 4, z - 1.0, x + 1.0, this.yCoord + 14, z + 1.0));
         if (!entities.isEmpty() || this.soyuzStatus == TileEntityLaunchpadSoyuz.SoyuzStatus.LAUNCHING && this.countdown <= 20) {
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "smoke");
            data.setString("mode", "shockRand");
            data.setInteger("count", 50);
            data.setDouble("strength", this.worldObj.rand.nextGaussian() * 3.0 + 6.0);
            data.setDouble("posX", x);
            data.setDouble("posY", this.yCoord + 1);
            data.setDouble("posZ", z);
            MainRegistry.proxy.effectNT(data);
         }

         this.handleSound(0, this.soyuzStatus == TileEntityLaunchpadSoyuz.SoyuzStatus.LAUNCHING);
         this.handleSound(1, this.power >= 10000L && this.positions[5] > 0.0F && this.positions[5] < 1.0F);
         this.handleSound(2, this.power >= 10000L && this.positions[6] > 0.0F && this.positions[6] < 1.0F);
      }
   }

   protected void handleSound(int index, boolean isRunning) {
      if (isRunning) {
         if (this.audios[index] == null) {
            this.audios[index] = this.createSound(index);
            this.audios[index].startSound();
         } else if (!this.audios[index].isPlaying()) {
            this.audios[index].stopSound();
            this.audios[index] = this.createSound(index);
            this.audios[index].startSound();
         }

         Vec3NT pos = this.getSoundPosition(index);
         this.audios[index].keepAlive();
         this.audios[index].updatePosition((float)pos.xCoord, (float)pos.yCoord, (float)pos.zCoord);
      } else if (this.audios[index] != null) {
         this.audios[index].stopSound();
         this.audios[index] = null;
         Vec3NT pos = this.getSoundPosition(index);
         if (index == 1) {
            MainRegistry.proxy.playSoundClient((float)pos.xCoord, (float)pos.yCoord, (float)pos.zCoord, "hbm:door.garage_stop", 35.0F, 1.0F);
         }

         if (index == 2) {
            MainRegistry.proxy.playSoundClient((float)pos.xCoord, (float)pos.yCoord, (float)pos.zCoord, "hbm:door.wgh_big_stop", 35.0F, 0.75F);
         }
      }
   }

   protected AudioWrapper createSound(int index) {
      Vec3NT pos = this.getSoundPosition(index);
      if (index == 0) {
         return MainRegistry.proxy.getLoopedSound("hbm:block.soyuzReady", (float)pos.xCoord, (float)pos.yCoord, (float)pos.zCoord, 2.0F, 100.0F, 1.0F, 10);
      } else if (index == 1) {
         return MainRegistry.proxy.getLoopedSound("hbm:door.garage_move", (float)pos.xCoord, (float)pos.yCoord, (float)pos.zCoord, 2.0F, 35.0F, 1.0F, 10);
      } else {
         return index == 2
            ? MainRegistry.proxy.getLoopedSound("hbm:door.wgh_big_start", (float)pos.xCoord, (float)pos.yCoord, (float)pos.zCoord, 2.0F, 50.0F, 0.75F, 10)
            : null;
      }
   }

   protected Vec3NT getSoundPosition(int index) {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      double x = this.xCoord + 0.5 - dir.offsetX * 4 - rot.offsetX * 4;
      double y = this.yCoord;
      double z = this.zCoord + 0.5 - dir.offsetZ * 4 - rot.offsetZ * 4;
      if (index == 1) {
         double dist = 24.0 + 20.5 * (1.0F - this.positions[5]);
         x -= rot.offsetX * dist;
         z -= rot.offsetZ * dist;
      }

      if (index == 2) {
         double dist = 18.0 + 20.5 * (1.0F - this.positions[5]);
         x -= rot.offsetX * dist;
         z -= rot.offsetZ * dist;
      }

      return new Vec3NT(x, y + 4.0, z);
   }

   public void updateStates() {
      if (this.soyuzStatus == TileEntityLaunchpadSoyuz.SoyuzStatus.ABSENT) {
         if (this.strutStatus == TileEntityLaunchpadSoyuz.ComponentStatus.DEPLOY) {
            this.strutStatus = TileEntityLaunchpadSoyuz.ComponentStatus.RETRACT;

            for (int i = 0; i <= 4; i++) {
               this.setTarget(i, false, 60 + this.worldObj.rand.nextInt(21));
            }
         }

         if (this.carriageStatus == TileEntityLaunchpadSoyuz.ComponentStatus.DEPLOY) {
            this.carriageStatus = TileEntityLaunchpadSoyuz.ComponentStatus.RETRACT;
            this.setTarget(5, false, 100);
         }

         if (this.carriageStatus == TileEntityLaunchpadSoyuz.ComponentStatus.RETRACT && this.finishedMoving(5)) {
            if (this.wasMoving(5)) {
               this.setTarget(7, true, 3);
            }

            if (this.target[7] == 0.0F && this.rotorStatus == TileEntityLaunchpadSoyuz.ComponentStatus.DEPLOY) {
               this.rotorStatus = TileEntityLaunchpadSoyuz.ComponentStatus.RETRACT;
               this.setTarget(6, false, 100);
            }
         }

         if (this.target[7] > 0.0F && this.finishedMoving(7)) {
            this.setTarget(7, false, 3);
         }

         if (this.hasRocketLoaded()
            && this.carriageStatus == TileEntityLaunchpadSoyuz.ComponentStatus.RETRACT
            && this.finishedMoving(5)
            && this.rotorStatus == TileEntityLaunchpadSoyuz.ComponentStatus.RETRACT
            && this.finishedMoving(6)) {
            this.carriageStatus = TileEntityLaunchpadSoyuz.ComponentStatus.DEPLOY;
            this.setTarget(5, true, 200);
            this.soyuzStatus = TileEntityLaunchpadSoyuz.SoyuzStatus.LOADING;
            return;
         }
      }

      if (this.soyuzStatus == TileEntityLaunchpadSoyuz.SoyuzStatus.LOADING) {
         if (this.rotorStatus == TileEntityLaunchpadSoyuz.ComponentStatus.RETRACT && this.finishedMoving(5)) {
            this.rotorStatus = TileEntityLaunchpadSoyuz.ComponentStatus.DEPLOY;
            this.setTarget(6, true, 200);
         }

         if (this.carriageStatus == TileEntityLaunchpadSoyuz.ComponentStatus.DEPLOY
            && this.finishedMoving(5)
            && this.rotorStatus == TileEntityLaunchpadSoyuz.ComponentStatus.DEPLOY
            && this.finishedMoving(6)) {
            if (this.strutStatus == TileEntityLaunchpadSoyuz.ComponentStatus.RETRACT) {
               this.strutStatus = TileEntityLaunchpadSoyuz.ComponentStatus.DEPLOY;

               for (int i = 0; i <= 4; i++) {
                  this.setTarget(i, true, 60 + this.worldObj.rand.nextInt(21));
               }
            } else {
               boolean strutsDeployed = true;

               for (int i = 0; i <= 4; i++) {
                  if (!this.finishedMoving(i)) {
                     strutsDeployed = false;
                  }
               }

               if (strutsDeployed) {
                  this.fuelCountdown = 300;
                  this.soyuzStatus = TileEntityLaunchpadSoyuz.SoyuzStatus.FUELING;
                  return;
               }
            }
         }
      }

      if (this.soyuzStatus == TileEntityLaunchpadSoyuz.SoyuzStatus.FUELING && this.hasAllFuel()) {
         if (this.fuelCountdown <= 0) {
            this.soyuzStatus = TileEntityLaunchpadSoyuz.SoyuzStatus.READY;
            return;
         }

         this.fuelCountdown--;
      }

      if (this.soyuzStatus == TileEntityLaunchpadSoyuz.SoyuzStatus.READY && !this.hasAllFuel()) {
         this.fuelCountdown = 300;
         this.soyuzStatus = TileEntityLaunchpadSoyuz.SoyuzStatus.FUELING;
      } else {
         if (this.soyuzStatus == TileEntityLaunchpadSoyuz.SoyuzStatus.LAUNCHING) {
            if (this.carriageStatus == TileEntityLaunchpadSoyuz.ComponentStatus.DEPLOY) {
               this.carriageStatus = TileEntityLaunchpadSoyuz.ComponentStatus.RETRACT;
               this.setTarget(5, false, 100);
            }

            if (this.carriageStatus == TileEntityLaunchpadSoyuz.ComponentStatus.RETRACT && this.finishedMoving(5)) {
               if (this.wasMoving(5)) {
                  this.setTarget(7, true, 3);
               }

               if (this.target[7] == 0.0F && this.rotorStatus == TileEntityLaunchpadSoyuz.ComponentStatus.DEPLOY) {
                  this.rotorStatus = TileEntityLaunchpadSoyuz.ComponentStatus.RETRACT;
                  this.setTarget(6, false, 100);
               }
            }

            if (this.target[7] > 0.0F && this.finishedMoving(7)) {
               this.setTarget(7, false, 3);
            }

            if (this.countdown > 0) {
               this.countdown--;
               if (this.countdown % 100 == 0 && this.countdown > 0) {
                  this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:alarm.hatch", 100.0F, 1.1F);
               }

               if (this.countdown == 20) {
                  this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:entity.soyuzTakeoff", 100.0F, 1.1F);
               }
            } else {
               if (this.canLaunch()) {
                  this.soyuzStatus = TileEntityLaunchpadSoyuz.SoyuzStatus.ABSENT;
                  this.liftOff();
               } else {
                  this.soyuzStatus = TileEntityLaunchpadSoyuz.SoyuzStatus.READY;
               }

               for (int ix = 0; ix <= 4; ix++) {
                  this.setTarget(ix, false, 18 + this.worldObj.rand.nextInt(8));
               }
            }
         }
      }
   }

   public boolean hasRocketLoaded() {
      return this.slots[0] != null && this.slots[0].getItem() == ModItems.missile_soyuz;
   }

   public boolean finishedMoving(int index) {
      return this.positions[index] == this.target[index];
   }

   public boolean wasMoving(int index) {
      return this.positions[index] != this.prevPositions[index];
   }

   public boolean hasAllFuel() {
      return this.hasJetFuel() && this.hasOxidizer();
   }

   public boolean hasJetFuel() {
      return this.tanks[0].getFill() >= 100000;
   }

   public boolean hasOxidizer() {
      return this.tanks[1].getFill() >= 100000;
   }

   public void setTarget(int index, boolean deploy, int duration) {
      this.target[index] = deploy ? 1.0F : 0.0F;
      this.speed[index] = 1.0F / duration;
   }

   public void move() {
      for (int i = 0; i < this.positions.length; i++) {
         this.prevPositions[i] = this.positions[i];
         if (Math.abs(this.positions[i] - this.target[i]) <= this.speed[i]) {
            this.positions[i] = this.target[i];
         } else if (this.positions[i] < this.target[i]) {
            this.positions[i] = this.positions[i] + this.speed[i];
         } else {
            this.positions[i] = this.positions[i] - this.speed[i];
         }
      }
   }

   public float getInterpPos(int index, float interp) {
      return this.prevPositions[index] + (this.positions[index] - this.prevPositions[index]) * interp;
   }

   private boolean confirmTarget() {
      if (this.slots[1] != null) {
         this.targetX = this.slots[1].stackTagCompound.getInteger("xCoord");
         this.targetZ = this.slots[1].stackTagCompound.getInteger("zCoord");
         return true;
      } else {
         return this.targetX != null && this.targetZ != null;
      }
   }

   public boolean canLaunch() {
      if (this.loadedType < 0) {
         return false;
      } else if (!this.hasAllFuel()) {
         return false;
      } else if (this.power < 10000L) {
         return false;
      } else if (!this.cargoMode) {
         return this.orbital() == 1 ? false : this.slots[2] != null;
      } else {
         if (this.confirmTarget()) {
            for (int i = 9; i < 27; i++) {
               if (this.slots[i] != null) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   public void liftOff() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      double x = this.xCoord + 0.5 - dir.offsetX * 4 - rot.offsetX * 4;
      double y = this.yCoord + 4;
      double z = this.zCoord + 0.5 - dir.offsetZ * 4 - rot.offsetZ * 4;
      EntityRocketSoyuz soyuz = new EntityRocketSoyuz(this.worldObj);
      soyuz.setSkin(this.loadedType);
      soyuz.mode = this.cargoMode ? 1 : 0;
      soyuz.setLocationAndAngles(x, y, z, 0.0F, 0.0F);
      this.worldObj.spawnEntityInWorld(soyuz);
      this.tanks[0].setFill(this.tanks[0].getFill() - 100000);
      this.tanks[1].setFill(this.tanks[1].getFill() - 100000);
      if (this.cargoMode) {
         List<ItemStack> payload = new ArrayList<>();

         for (int i = 9; i < 27; i++) {
            payload.add(this.slots[i]);
            this.slots[i] = null;
         }

         soyuz.setPayload(payload);
         soyuz.targetX = this.targetX;
         soyuz.targetZ = this.targetZ;
         this.targetX = this.targetZ = null;
      } else {
         soyuz.setSat(this.slots[2]);
         if (this.orbital() == 2) {
            this.slots[3] = null;
         }

         this.slots[2] = null;
      }

      this.slots[0] = null;
      this.markChanged();
   }

   public int orbital() {
      if (this.cargoMode) {
         return 0;
      } else if (needsOrbiter(this.slots[2])) {
         return this.slots[3] != null && this.slots[3].getItem() == ModItems.missile_soyuz_lander ? 2 : 1;
      } else {
         return 0;
      }
   }

   public static boolean needsOrbiter(ItemStack stack) {
      return stack != null && (stack.getItem() == ModItems.sat_gerald || stack.getItemDamage() == ItemSatellite.EnumSatType.MINER_LUNAR.ordinal());
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      if (slot == 0) {
         return stack.getItem() == ModItems.missile_soyuz;
      } else if (slot == 1) {
         return stack.getItem() instanceof IDesignatorItem;
      } else if (slot == 2) {
         return stack.getItem() instanceof ISatChip && !this.cargoMode;
      } else if (slot != 3) {
         if (slot == 4) {
            return this.isFluidContainer(stack, this.tanks[0]);
         } else if (slot == 5) {
            return false;
         } else if (slot == 6) {
            return this.isFluidContainer(stack, this.tanks[1]);
         } else if (slot == 7) {
            return false;
         } else if (slot == 8) {
            return this.isBattery(stack);
         } else if (slot > 8) {
            if (!this.cargoMode) {
               return false;
            } else {
               for (int i = 0; i <= 3; i++) {
                  if (this.isItemValidForSlot(i, stack)) {
                     return false;
                  }
               }

               return true;
            }
         } else {
            return true;
         }
      } else {
         return stack.getItem() == ModItems.missile_soyuz_lander && !this.cargoMode;
      }
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{0, 2, 3, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26};
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{
         "VAL:state",
         "VAL:countdown",
         "VAL:power",
         "VAL:fuel",
         "VAL:oxidizer",
         "VAL:canlaunch",
         "VAL:cargomode",
         "FUN:launch",
         "FUN:launch!x:z",
         "FUN:setcargomode!on/off"
      };
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:state".equals(name)) {
         return "" + this.soyuzStatus;
      } else if ("VAL:countdown".equals(name)) {
         return "" + this.countdown;
      } else if ("VAL:power".equals(name)) {
         return "" + this.power;
      } else if ("VAL:fuel".equals(name)) {
         return "" + this.tanks[0].getFill();
      } else if ("VAL:oxidizer".equals(name)) {
         return "" + this.tanks[1].getFill();
      } else if ("VAL:canlaunch".equals(name)) {
         return this.canLaunch() ? "1" : "0";
      } else if ("VAL:cargomode".equals(name)) {
         return this.cargoMode ? "1" : "0";
      } else {
         return null;
      }
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:launch".equals(name)) {
         switch (params.length) {
            case 0:
               this.launch();
               return null;
            case 2:
               this.targetX = IRORInteractive.parseInt(params[0]);
               this.targetZ = IRORInteractive.parseInt(params[1]);
               this.launch();
               return null;
         }
      } else if ("FUN:setcargomode".equals(name) && params.length == 1) {
         this.cargoMode = IRORInteractive.parseBool(params[0]);
         this.markChanged();
      }

      return null;
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      this.tanks[0].serialize(buf);
      this.tanks[1].serialize(buf);
      buf.writeLong(this.power);
      buf.writeInt(this.loadedType);
      buf.writeBoolean(this.cargoMode);
      buf.writeInt(this.countdown);
      buf.writeByte((byte)this.soyuzStatus.ordinal());

      for (int i = 0; i < this.positions.length; i++) {
         buf.writeFloat(this.positions[i]);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.tanks[0].deserialize(buf);
      this.tanks[1].deserialize(buf);
      this.power = buf.readLong();
      this.loadedType = buf.readInt();
      this.cargoMode = buf.readBoolean();
      this.countdown = buf.readInt();
      this.soyuzStatus = EnumUtil.grabEnumSafely(TileEntityLaunchpadSoyuz.SoyuzStatus.class, buf.readByte());

      for (int i = 0; i < this.positions.length; i++) {
         float newSync = buf.readFloat();
         if (this.syncPositions[i] != newSync) {
            this.syncPositions[i] = newSync;
            this.turnProgress = 3;
         }
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      if (nbt.hasKey("power")) {
         this.power = nbt.getLong("power");
         this.tanks[0].readFromNBT(nbt, "tank0");
         this.tanks[1].readFromNBT(nbt, "tank1");

         for (int i = 0; i < 8; i++) {
            this.positions[i] = nbt.getFloat("p" + i);
            this.speed[i] = nbt.getFloat("s" + i);
            this.target[i] = nbt.getFloat("t" + i);
         }

         this.soyuzStatus = EnumUtil.grabEnumSafely(TileEntityLaunchpadSoyuz.SoyuzStatus.class, nbt.getInteger("soyuzStatus"));
         this.strutStatus = EnumUtil.grabEnumSafely(TileEntityLaunchpadSoyuz.ComponentStatus.class, nbt.getInteger("strutStatus"));
         this.carriageStatus = EnumUtil.grabEnumSafely(TileEntityLaunchpadSoyuz.ComponentStatus.class, nbt.getInteger("carriageStatus"));
         this.rotorStatus = EnumUtil.grabEnumSafely(TileEntityLaunchpadSoyuz.ComponentStatus.class, nbt.getInteger("rotorStatus"));
         this.cargoMode = nbt.getBoolean("cargoMode");
         this.fuelCountdown = nbt.getInteger("fuelCountdown");
         this.countdown = nbt.getInteger("countdown");
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      this.tanks[0].writeToNBT(nbt, "tank0");
      this.tanks[1].writeToNBT(nbt, "tank1");

      for (int i = 0; i < 8; i++) {
         nbt.setFloat("p" + i, this.positions[i]);
         nbt.setFloat("s" + i, this.speed[i]);
         nbt.setFloat("t" + i, this.target[i]);
      }

      nbt.setInteger("soyuzStatus", this.soyuzStatus.ordinal());
      nbt.setInteger("strutStatus", this.strutStatus.ordinal());
      nbt.setInteger("carriageStatus", this.carriageStatus.ordinal());
      nbt.setInteger("rotorStatus", this.rotorStatus.ordinal());
      nbt.setBoolean("cargoMode", this.cargoMode);
      nbt.setInteger("fuelCountdown", this.fuelCountdown);
      nbt.setInteger("countdown", this.countdown);
   }

   @Override
   public void onChunkUnload() {
      super.onChunkUnload();
      this.modulePowerPorts.destroy();
      this.moduleFluidPorts.destroy();
   }

   @Override
   public void invalidate() {
      super.invalidate();
      this.modulePowerPorts.destroy();
      this.moduleFluidPorts.destroy();
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public void setPower(long power) {
      this.power = power;
   }

   @Override
   public long getMaxPower() {
      return 1000000L;
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerLaunchpadSoyuz(player.inventory, this);
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUILaunchpadSoyuz(player.inventory, this);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public double getUseRange() {
      return 50.0;
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("cargo")) {
         this.cargoMode = data.getBoolean("cargo");
         this.markChanged();
      }

      if (data.hasKey("launch")) {
         this.launch();
      }
   }

   private void launch() {
      if (this.soyuzStatus == TileEntityLaunchpadSoyuz.SoyuzStatus.READY && this.canLaunch()) {
         this.soyuzStatus = TileEntityLaunchpadSoyuz.SoyuzStatus.LAUNCHING;
         this.countdown = 600;
         this.markChanged();
      }
   }

   public static enum ComponentStatus {
      DEPLOY,
      RETRACT;
   }

   public static enum SoyuzStatus {
      ABSENT,
      LOADING,
      FUELING,
      READY,
      LAUNCHING;
   }
}
