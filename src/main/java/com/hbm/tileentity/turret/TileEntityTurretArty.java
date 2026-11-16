package com.hbm.tileentity.turret;

import api.hbm.redstoneoverradio.IRORInteractive;
import com.hbm.entity.projectile.EntityArtilleryShell;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.inventory.container.ContainerTurretBase;
import com.hbm.inventory.gui.GUITurretArty;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.ItemAmmoArty;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.particle.helper.CasingCreator;
import com.hbm.tileentity.IGUIProvider;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class TileEntityTurretArty extends TileEntityTurretBaseArtillery implements IGUIProvider {
   public short mode = 0;
   public static final short MODE_ARTILLERY = 0;
   public static final short MODE_CANNON = 1;
   public static final short MODE_MANUAL = 2;
   private boolean didJustShoot = false;
   private boolean retracting = false;
   public double barrelPos = 0.0;
   public double lastBarrelPos = 0.0;
   int timer;

   @SideOnly(Side.CLIENT)
   @Override
   public List<ItemStack> getAmmoTypesForDisplay() {
      if (this.ammoStacks != null) {
         return this.ammoStacks;
      } else {
         this.ammoStacks = new ArrayList<>();
         List list = new ArrayList();
         ModItems.ammo_arty.getSubItems(ModItems.ammo_arty, MainRegistry.weaponTab, list);
         this.ammoStacks.addAll(list);
         return this.ammoStacks;
      }
   }

   @Override
   protected List<Integer> getAmmoList() {
      return new ArrayList<>();
   }

   @Override
   public String getName() {
      return "container.turretArty";
   }

   @Override
   public long getMaxPower() {
      return 100000L;
   }

   @Override
   public double getBarrelLength() {
      return 9.0;
   }

   @Override
   public double getAcceptableInaccuracy() {
      return 0.0;
   }

   @Override
   public double getHeightOffset() {
      return 3.0;
   }

   @Override
   public double getDecetorRange() {
      return this.mode == 1 ? 250.0 : 3000.0;
   }

   @Override
   public double getDecetorGrace() {
      return this.mode == 1 ? 32.0 : 250.0;
   }

   @Override
   public double getTurretYawSpeed() {
      return 1.0;
   }

   @Override
   public double getTurretPitchSpeed() {
      return 0.5;
   }

   @Override
   public double getTurretDepression() {
      return 30.0;
   }

   @Override
   public double getTurretElevation() {
      return 90.0;
   }

   @Override
   public int getDecetorInterval() {
      return this.mode == 1 ? 20 : 200;
   }

   @Override
   public boolean doLOSCheck() {
      return this.mode == 1;
   }

   @Override
   protected void alignTurret() {
      Vec3 pos = this.getTurretPos();
      Vec3 barrel = Vec3.createVectorHelper(this.getBarrelLength(), 0.0, 0.0);
      barrel.rotateAroundZ((float)(-this.rotationPitch));
      barrel.rotateAroundY((float)(-(this.rotationYaw + (Math.PI / 2))));
      pos.xCoord = pos.xCoord + barrel.xCoord;
      pos.yCoord = pos.yCoord + barrel.yCoord;
      pos.zCoord = pos.zCoord + barrel.zCoord;
      Vec3 delta = Vec3.createVectorHelper(this.tPos.xCoord - pos.xCoord, this.tPos.yCoord - pos.yCoord, this.tPos.zCoord - pos.zCoord);
      double targetYaw = -Math.atan2(delta.xCoord, delta.zCoord);
      double x = Math.sqrt(delta.xCoord * delta.xCoord + delta.zCoord * delta.zCoord);
      double y = delta.yCoord;
      double v0 = this.getV0();
      double v02 = v0 * v0;
      double g = 0.49050000000000005;
      double upperLower = this.mode == 1 ? -1.0 : 1.0;
      double targetPitch = Math.atan((v02 + Math.sqrt(v02 * v02 - g * (g * x * x + 2.0 * y * v02)) * upperLower) / (g * x));
      this.turnTowardsAngle(targetPitch, targetYaw);
   }

   public double getV0() {
      return this.mode == 1 ? 20.0 : 50.0;
   }

   public ItemStack getShellLoaded() {
      for (int i = 1; i < 10; i++) {
         if (this.slots[i] != null && this.slots[i].getItem() == ModItems.ammo_arty) {
            return this.slots[i];
         }
      }

      return null;
   }

   public void conusmeAmmo(Item ammo) {
      for (int i = 1; i < 10; i++) {
         if (this.slots[i] != null && this.slots[i].getItem() == ammo) {
            this.decrStackSize(i, 1);
            return;
         }
      }

      this.markDirty();
   }

   public void spawnShell(ItemStack type) {
      Vec3 pos = this.getTurretPos();
      Vec3 vec = Vec3.createVectorHelper(this.getBarrelLength(), 0.0, 0.0);
      vec.rotateAroundZ((float)(-this.rotationPitch));
      vec.rotateAroundY((float)(-(this.rotationYaw + (Math.PI / 2))));
      EntityArtilleryShell proj = new EntityArtilleryShell(this.worldObj);
      proj.setPositionAndRotation(pos.xCoord + vec.xCoord, pos.yCoord + vec.yCoord, pos.zCoord + vec.zCoord, 0.0F, 0.0F);
      proj.setThrowableHeading(vec.xCoord, vec.yCoord, vec.zCoord, (float)this.getV0(), 0.0F);
      proj.setTarget((int)this.tPos.xCoord, (int)this.tPos.yCoord, (int)this.tPos.zCoord);
      proj.setType(type.getItemDamage());
      if (type.getItemDamage() == 8 && type.hasTagCompound()) {
         NBTTagCompound cargo = type.stackTagCompound.getCompoundTag("cargo");
         if (cargo != null) {
            proj.setCargo(ItemStack.loadItemStackFromNBT(cargo));
         }
      }

      if (this.mode != 1) {
         proj.setWhistle(true);
      }

      this.worldObj.spawnEntityInWorld(proj);
      this.casingDelay = this.casingDelay();
   }

   @Override
   public int casingDelay() {
      return 7;
   }

   @Override
   public void updateEntity() {
      if (this.worldObj.isRemote) {
         this.lastBarrelPos = this.barrelPos;
         if (this.retracting) {
            this.barrelPos += 0.5;
            if (this.barrelPos >= 1.0) {
               this.retracting = false;
            }
         } else {
            this.barrelPos -= 0.05;
            if (this.barrelPos < 0.0) {
               this.barrelPos = 0.0;
            }
         }

         this.lastRotationPitch = this.rotationPitch;
         this.lastRotationYaw = this.rotationYaw;
         this.rotationPitch = this.syncRotationPitch;
         this.rotationYaw = this.syncRotationYaw;
      }

      if (!this.worldObj.isRemote) {
         this.setupPowerPorts(this.getPorts());
         this.updateAllPorts();
         this.receivePower();
         if (this.mode == 2) {
            if (!this.targetQueue.isEmpty()) {
               this.tPos = this.targetQueue.get(0);
            }
         } else {
            this.targetQueue.clear();
         }

         this.aligned = false;
         if (this.target != null && !this.target.isEntityAlive()) {
            this.target = null;
            this.stattrak++;
         }

         if (this.target != null && this.mode != 2 && !this.entityInLOS(this.target)) {
            this.target = null;
         }

         if (this.target != null) {
            this.tPos = this.getEntityPos(this.target);
         } else if (this.mode != 2) {
            this.tPos = null;
         }

         if (!this.isOn() || !this.hasPower()) {
            this.target = null;
            this.tPos = null;
         } else if (this.tPos != null) {
            this.alignTurret();
         }

         if (!this.isOn()) {
            this.targetQueue.clear();
         }

         if (this.target != null && !this.target.isEntityAlive()) {
            this.target = null;
            this.tPos = null;
            this.stattrak++;
         }

         if (this.isOn() && this.hasPower()) {
            this.searchTimer--;
            this.setPower(this.getPower() - this.getConsumption());
            if (this.searchTimer <= 0) {
               this.searchTimer = this.getDecetorInterval();
               if (this.target == null && this.mode != 2) {
                  this.seekNewTarget();
               }
            }
         } else {
            this.searchTimer = 0;
         }

         if (this.aligned) {
            this.updateFiringTick();
         }

         this.power = Library.chargeTEFromItems(this.slots, 10, this.power, this.getMaxPower());
         this.networkPackNT(250);
         this.didJustShoot = false;
         if (this.casingDelay > 0) {
            this.casingDelay--;
         } else {
            this.spawnCasing();
         }
      } else if (Math.abs(this.lastRotationYaw - this.rotationYaw) > Math.PI) {
         if (this.lastRotationYaw < this.rotationYaw) {
            this.lastRotationYaw += Math.PI * 2;
         } else {
            this.lastRotationYaw -= Math.PI * 2;
         }
      }
   }

   @Override
   public void updateFiringTick() {
      this.timer++;
      int delay = this.mode == 0 ? 300 : 40;
      if (this.timer % delay == 0) {
         ItemStack conf = this.getShellLoaded();
         if (conf != null) {
            this.cachedCasingConfig = ItemAmmoArty.itemTypes[conf.getItemDamage()].casing;
            this.spawnShell(conf);
            this.conusmeAmmo(ModItems.ammo_arty);
            this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:turret.jeremy_fire", 25.0F, 1.0F);
            Vec3 pos = this.getTurretPos();
            Vec3 vec = Vec3.createVectorHelper(this.getBarrelLength(), 0.0, 0.0);
            vec.rotateAroundZ((float)(-this.rotationPitch));
            vec.rotateAroundY((float)(-(this.rotationYaw + (Math.PI / 2))));
            this.didJustShoot = true;
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "vanillaExt");
            data.setString("mode", "largeexplode");
            data.setFloat("size", 0.0F);
            data.setByte("count", (byte)5);
            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(data, pos.xCoord + vec.xCoord, pos.yCoord + vec.yCoord, pos.zCoord + vec.zCoord),
               new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 150.0)
            );
         }

         if (this.mode == 2 && !this.targetQueue.isEmpty()) {
            this.targetQueue.remove(0);
            this.tPos = null;
         }
      }
   }

   @Override
   protected Vec3 getCasingSpawnPos() {
      return this.getTurretPos();
   }

   @Override
   public void handleButtonPacket(int value, int meta) {
      if (meta == 5) {
         this.mode++;
         if (this.mode > 2) {
            this.mode = 0;
         }

         this.tPos = null;
         this.targetQueue.clear();
      } else {
         super.handleButtonPacket(value, meta);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeShort(this.mode);
      buf.writeBoolean(this.didJustShoot);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.mode = buf.readShort();
      this.retracting = buf.readBoolean();
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.mode = nbt.getShort("mode");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setShort("mode", this.mode);
   }

   @Override
   protected void spawnCasing() {
      if (this.cachedCasingConfig != null) {
         Vec3 spawn = this.getCasingSpawnPos();
         float yaw = (float)Math.toDegrees(this.rotationYaw);
         float pitch = (float)(-Math.toDegrees(this.rotationPitch));
         CasingCreator.composeEffect(
            this.worldObj,
            spawn.xCoord,
            spawn.yCoord,
            spawn.zCoord,
            yaw,
            pitch,
            -0.6,
            0.3,
            0.0,
            0.01,
            this.worldObj.rand.nextFloat() * 20.0F - 10.0F,
            0.0F,
            this.cachedCasingConfig.getName(),
            true,
            200,
            1.0,
            20
         );
         this.cachedCasingConfig = null;
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerTurretBase(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUITurretArty(player.inventory, this);
   }

   @Callback
   @Method(
      modid = "OpenComputers"
   )
   public Object[] addCoords(Context context, Arguments args) {
      this.mode = 2;
      if (Math.sqrt(
            Math.pow(this.xCoord - args.checkDouble(0), 2.0)
               + Math.pow(this.yCoord - args.checkDouble(1), 2.0)
               + Math.pow(this.zCoord - args.checkDouble(2), 2.0)
         )
         >= this.getDecetorRange()) {
         return new Object[]{false};
      } else {
         this.targetQueue.add(Vec3.createVectorHelper(args.checkDouble(0), args.checkDouble(1), args.checkDouble(2)));
         return new Object[]{true};
      }
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String[] methods() {
      return new String[]{
         "setActive",
         "isActive",
         "getEnergyInfo",
         "getWhitelisted",
         "addWhitelist",
         "removeWhitelist",
         "setTargeting",
         "getTargeting",
         "hasTarget",
         "getAngle",
         "isAligned",
         "getCurrentTarget",
         "getTargetDistance",
         "addCoords"
      };
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public Object[] invoke(String method, Context context, Arguments args) throws Exception {
      switch (method) {
         case "setActive":
            return this.setActive(context, args);
         case "isActive":
            return this.isActive(context, args);
         case "getEnergyInfo":
            return this.getEnergyInfo(context, args);
         case "getWhitelisted":
            return this.getWhitelisted(context, args);
         case "addWhitelist":
            return this.addWhitelist(context, args);
         case "removeWhitelist":
            return this.removeWhitelist(context, args);
         case "setTargeting":
            return this.setTargeting(context, args);
         case "getTargeting":
            return this.getTargeting(context, args);
         case "hasTarget":
            return this.hasTarget(context, args);
         case "getAngle":
            return this.getAngle(context, args);
         case "isAligned":
            return this.isAligned(context, args);
         case "getCurrentTarget":
            return this.getCurrentTarget(context, args);
         case "getTargetDistance":
            return this.getTargetDistance(context, args);
         case "addCoords":
            return this.addCoords(context, args);
         default:
            throw new NoSuchMethodException();
      }
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{
         "FUN:setactive!active (0 or 1)",
         "FUN:targetplayers!enabled (0 or 1)",
         "FUN:targetanimals!enabled (0 or 1)",
         "FUN:targetmobs!enabled (0 or 1)",
         "FUN:targetmachines!enabled (0 or 1)",
         "FUN:addwhitelist!name",
         "FUN:removewhitelist!name",
         "FUN:setmode!mode",
         "FUN:enqueue!x:y:z"
      };
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      super.runRORFunction(name, params);
      if ("FUN:setmode".equals(name) && params.length == 1) {
         this.mode = (short)IRORInteractive.parseInt(params[0], 0, 2);
         this.markChanged();
      }

      return null;
   }
}
