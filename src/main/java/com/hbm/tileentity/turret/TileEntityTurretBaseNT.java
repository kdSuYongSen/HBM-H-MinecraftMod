package com.hbm.tileentity.turret;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.entity.IRadarDetectableNT;
import api.hbm.redstoneoverradio.IRORInteractive;
import com.hbm.entity.logic.EntityBomber;
import com.hbm.entity.missile.EntityMissileBaseNT;
import com.hbm.entity.projectile.EntityArtilleryRocket;
import com.hbm.entity.projectile.EntityArtilleryShell;
import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.entity.train.EntityRailCarBase;
import com.hbm.handler.CasingEjector;
import com.hbm.handler.CompatHandler;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.container.ContainerTurretBase;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemTurretBiometry;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.lib.Library;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.particle.SpentCasing;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.BufferUtil;
import com.hbm.util.CompatExternal;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiFunction;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.INpc;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.IAnimals;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public abstract class TileEntityTurretBaseNT
   extends TileEntityMachineBase
   implements IEnergyReceiverMK2,
   IControlReceiver,
   IGUIProvider,
   SimpleComponent,
   IRORInteractive,
   CompatHandler.OCComponent {
   public double rotationYaw;
   public double rotationPitch;
   public double lastRotationYaw;
   public double lastRotationPitch;
   public double syncRotationYaw;
   public double syncRotationPitch;
   protected int turnProgress;
   public boolean isOn = false;
   public boolean aligned = false;
   public int searchTimer;
   public long power;
   public boolean targetPlayers = false;
   public boolean targetAnimals = false;
   public boolean targetMobs = true;
   public boolean targetMachines = true;
   public Entity target;
   public Vec3 tPos;
   public int stattrak;
   public int casingDelay;
   protected SpentCasing cachedCasingConfig = null;
   protected TilePort.PortDef[] cachedPorts;
   @SideOnly(Side.CLIENT)
   protected List<ItemStack> ammoStacks;

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("del")) {
         this.removeName(data.getInteger("del"));
      } else if (data.hasKey("name")) {
         this.addName(data.getString("name"));
      }
   }

   public TileEntityTurretBaseNT() {
      super(11);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.solderer(this.xCoord, this.yCoord, this.zCoord, this.getBlockMetadata());
      }

      return this.cachedPorts;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.isOn = nbt.getBoolean("isOn");
      this.targetPlayers = nbt.getBoolean("targetPlayers");
      this.targetAnimals = nbt.getBoolean("targetAnimals");
      this.targetMobs = nbt.getBoolean("targetMobs");
      this.targetMachines = nbt.getBoolean("targetMachines");
      this.stattrak = nbt.getInteger("stattrak");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setBoolean("isOn", this.isOn);
      nbt.setBoolean("targetPlayers", this.targetPlayers);
      nbt.setBoolean("targetAnimals", this.targetAnimals);
      nbt.setBoolean("targetMobs", this.targetMobs);
      nbt.setBoolean("targetMachines", this.targetMachines);
      nbt.setInteger("stattrak", this.stattrak);
   }

   public void manualSetup() {
   }

   @Override
   public void updateEntity() {
      if (this.worldObj.isRemote) {
         this.lastRotationPitch = this.rotationPitch;
         this.lastRotationYaw = this.rotationYaw;
         this.rotationPitch = this.syncRotationPitch;
         this.rotationYaw = this.syncRotationYaw;
      }

      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.aligned = false;
         if (this.target != null && !this.target.isEntityAlive()) {
            this.target = null;
            this.stattrak++;
         }

         if (this.target != null && !this.entityInLOS(this.target)) {
            this.target = null;
         }

         if (this.target != null) {
            this.tPos = this.getEntityPos(this.target);
         } else {
            this.tPos = null;
         }

         if (!this.isOn() || !this.hasPower()) {
            this.target = null;
            this.tPos = null;
         } else if (this.tPos != null) {
            this.alignTurret();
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
               if (this.target == null) {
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
         if (this.usesCasings() && this.casingDelay() > 0) {
            if (this.casingDelay > 0) {
               this.casingDelay--;
            } else {
               this.spawnCasing();
            }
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
   public void serialize(ByteBuf buf) {
      BufferUtil.writeVec3(buf, this.tPos);
      buf.writeDouble(this.rotationPitch);
      buf.writeDouble(this.rotationYaw);
      buf.writeLong(this.power);
      buf.writeBoolean(this.isOn);
      buf.writeBoolean(this.targetPlayers);
      buf.writeBoolean(this.targetAnimals);
      buf.writeBoolean(this.targetMobs);
      buf.writeBoolean(this.targetMachines);
      buf.writeInt(this.stattrak);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.turnProgress = 2;
      this.tPos = BufferUtil.readVec3(buf);
      this.syncRotationPitch = buf.readDouble();
      this.syncRotationYaw = buf.readDouble();
      this.power = buf.readLong();
      this.isOn = buf.readBoolean();
      this.targetPlayers = buf.readBoolean();
      this.targetAnimals = buf.readBoolean();
      this.targetMobs = buf.readBoolean();
      this.targetMachines = buf.readBoolean();
      this.stattrak = buf.readInt();
   }

   @Override
   public void handleButtonPacket(int value, int meta) {
      switch (meta) {
         case 0:
            this.isOn = !this.isOn;
            break;
         case 1:
            this.targetPlayers = !this.targetPlayers;
            break;
         case 2:
            this.targetAnimals = !this.targetAnimals;
            break;
         case 3:
            this.targetMobs = !this.targetMobs;
            break;
         case 4:
            this.targetMachines = !this.targetMachines;
      }
   }

   public abstract void updateFiringTick();

   public boolean usesCasings() {
      return false;
   }

   public int casingDelay() {
      return 0;
   }

   public BulletConfig getFirstConfigLoaded() {
      List<Integer> list = this.getAmmoList();
      if (list != null && !list.isEmpty()) {
         for (int i = 1; i < 10; i++) {
            if (this.slots[i] != null) {
               for (Integer c : list) {
                  BulletConfig conf = BulletConfig.configs.get(c);
                  if (conf.ammo != null && conf.ammo.matchesRecipe(this.slots[i], true)) {
                     return conf;
                  }
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public abstract float getBaseDamage();

   public void spawnBullet(BulletConfig bullet) {
      Vec3 pos = this.getTurretPos();
      Vec3 vec = Vec3.createVectorHelper(this.getBarrelLength(), 0.0, 0.0);
      vec.rotateAroundZ((float)(-this.rotationPitch));
      vec.rotateAroundY((float)(-(this.rotationYaw + (Math.PI / 2))));
      EntityBulletBaseMK4 proj = new EntityBulletBaseMK4(
         this.worldObj, bullet, this.getBaseDamage(), bullet.spread, (float)this.rotationYaw, (float)this.rotationPitch
      );
      proj.setPositionAndRotation(pos.xCoord + vec.xCoord, pos.yCoord + vec.yCoord, pos.zCoord + vec.zCoord, proj.rotationYaw, proj.rotationPitch);
      this.worldObj.spawnEntityInWorld(proj);
      if (this.usesCasings()) {
         if (this.casingDelay() == 0) {
            this.spawnCasing();
         } else {
            this.casingDelay = this.casingDelay();
         }
      }
   }

   public void conusmeAmmo(RecipesCommon.ComparableStack ammo) {
      for (int i = 1; i < 10; i++) {
         if (this.slots[i] != null && ammo.matchesRecipe(this.slots[i], true)) {
            this.decrStackSize(i, 1);
            return;
         }
      }

      this.markDirty();
   }

   public List<String> getWhitelist() {
      if (this.slots[0] != null && this.slots[0].getItem() == ModItems.turret_chip) {
         String[] array = ItemTurretBiometry.getNames(this.slots[0]);
         return (List<String>)(array == null ? new ArrayList<>() : Arrays.asList(ItemTurretBiometry.getNames(this.slots[0])));
      } else {
         return null;
      }
   }

   public void addName(String name) {
      if (this.slots[0] != null && this.slots[0].getItem() == ModItems.turret_chip) {
         ItemTurretBiometry.addName(this.slots[0], name);
      }
   }

   public void removeName(int index) {
      if (this.slots[0] != null && this.slots[0].getItem() == ModItems.turret_chip) {
         String[] array = ItemTurretBiometry.getNames(this.slots[0]);
         if (array == null) {
            return;
         }

         List<String> names = new ArrayList<>(Arrays.asList(array));
         ItemTurretBiometry.clearNames(this.slots[0]);
         names.remove(index);

         for (String name : names) {
            ItemTurretBiometry.addName(this.slots[0], name);
         }
      }
   }

   protected void seekNewTarget() {
      Vec3 pos = this.getTurretPos();
      double range = this.getDecetorRange();
      List<Entity> entities = this.worldObj
         .getEntitiesWithinAABB(
            Entity.class, AxisAlignedBB.getBoundingBox(pos.xCoord, pos.yCoord, pos.zCoord, pos.xCoord, pos.yCoord, pos.zCoord).expand(range, range, range)
         );
      Entity target = null;
      double closest = range;

      for (Entity entity : entities) {
         Vec3 ent = this.getEntityPos(entity);
         Vec3 delta = Vec3.createVectorHelper(ent.xCoord - pos.xCoord, ent.yCoord - pos.yCoord, ent.zCoord - pos.zCoord);
         double dist = delta.lengthVector();
         if (!(dist > range) && this.entityAcceptableTarget(entity) && this.entityInLOS(entity) && dist < closest) {
            closest = dist;
            target = entity;
         }
      }

      this.target = target;
      if (target != null) {
         this.tPos = this.getEntityPos(this.target);
      }
   }

   protected void alignTurret() {
      this.turnTowards(this.tPos);
   }

   public void turnTowards(Vec3 ent) {
      Vec3 pos = this.getTurretPos();
      Vec3 delta = Vec3.createVectorHelper(ent.xCoord - pos.xCoord, ent.yCoord - pos.yCoord, ent.zCoord - pos.zCoord);
      double targetPitch = Math.asin(delta.yCoord / delta.lengthVector());
      double targetYaw = -Math.atan2(delta.xCoord, delta.zCoord);
      this.turnTowardsAngle(targetPitch, targetYaw);
   }

   public void turnTowardsAngle(double targetPitch, double targetYaw) {
      double turnYaw = Math.toRadians(this.getTurretYawSpeed());
      double turnPitch = Math.toRadians(this.getTurretPitchSpeed());
      double pi2 = Math.PI * 2;
      if (Math.abs(this.rotationPitch - targetPitch) < turnPitch || Math.abs(this.rotationPitch - targetPitch) > pi2 - turnPitch) {
         this.rotationPitch = targetPitch;
      } else if (targetPitch > this.rotationPitch) {
         this.rotationPitch += turnPitch;
      } else {
         this.rotationPitch -= turnPitch;
      }

      double deltaYaw = (targetYaw - this.rotationYaw) % pi2;
      int dir = 0;
      if (deltaYaw < -Math.PI) {
         dir = 1;
      } else if (deltaYaw < 0.0) {
         dir = -1;
      } else if (deltaYaw > Math.PI) {
         dir = -1;
      } else if (deltaYaw > 0.0) {
         dir = 1;
      }

      if (!(Math.abs(this.rotationYaw - targetYaw) < turnYaw) && !(Math.abs(this.rotationYaw - targetYaw) > pi2 - turnYaw)) {
         this.rotationYaw += turnYaw * dir;
      } else {
         this.rotationYaw = targetYaw;
      }

      double deltaPitch = targetPitch - this.rotationPitch;
      deltaYaw = targetYaw - this.rotationYaw;
      double deltaAngle = Math.sqrt(deltaYaw * deltaYaw + deltaPitch * deltaPitch);
      this.rotationYaw %= pi2;
      this.rotationPitch %= pi2;
      if (deltaAngle <= Math.toRadians(this.getAcceptableInaccuracy())) {
         this.aligned = true;
      }
   }

   public boolean entityInLOS(Entity e) {
      if (!e.isDead && e.isEntityAlive()) {
         if (!this.hasThermalVision() && e instanceof EntityLivingBase && ((EntityLivingBase)e).isPotionActive(Potion.invisibility)) {
            return false;
         } else {
            Vec3 pos = this.getTurretPos();
            Vec3 ent = this.getEntityPos(e);
            Vec3 delta = Vec3.createVectorHelper(ent.xCoord - pos.xCoord, ent.yCoord - pos.yCoord, ent.zCoord - pos.zCoord);
            double length = delta.lengthVector();
            if (!(length < this.getDecetorGrace()) && !(length > this.getDecetorRange() * 1.1)) {
               delta = delta.normalize();
               double pitch = Math.asin(delta.yCoord / delta.lengthVector());
               double pitchDeg = Math.toDegrees(pitch);
               return !(pitchDeg < -this.getTurretDepression()) && !(pitchDeg > this.getTurretElevation())
                  ? !Library.isObstructedOpaque(this.worldObj, ent.xCoord, ent.yCoord, ent.zCoord, pos.xCoord, pos.yCoord, pos.zCoord)
                  : false;
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   public boolean entityAcceptableTarget(Entity e) {
      if (!e.isDead && e.isEntityAlive()) {
         for (Class c : CompatExternal.turretTargetBlacklist) {
            if (c.isAssignableFrom(e.getClass())) {
               return false;
            }
         }

         for (Class cx : CompatExternal.turretTargetCondition.keySet()) {
            if (cx.isAssignableFrom(e.getClass())) {
               BiFunction<Entity, Object, Integer> lambda = CompatExternal.turretTargetCondition.get(cx);
               if (lambda != null) {
                  int result = lambda.apply(e, this);
                  if (result == -1) {
                     return false;
                  }

                  if (result == 1) {
                     return true;
                  }
               }
            }
         }

         List<String> wl = this.getWhitelist();
         if (wl != null) {
            if (e instanceof EntityPlayer) {
               if (wl.contains(((EntityPlayer)e).getDisplayName())) {
                  return false;
               }
            } else if (e instanceof EntityLiving && wl.contains(((EntityLiving)e).getCustomNameTag())) {
               return false;
            }
         }

         if (this.targetAnimals) {
            if (e instanceof IAnimals) {
               return true;
            }

            if (e instanceof INpc) {
               return true;
            }

            for (Class cxx : CompatExternal.turretTargetFriendly) {
               if (cxx.isAssignableFrom(e.getClass())) {
                  return true;
               }
            }
         }

         if (this.targetMobs) {
            if (e instanceof EntityDragon) {
               return false;
            }

            if (e instanceof EntityDragonPart) {
               return true;
            }

            if (e instanceof IMob) {
               return true;
            }

            for (Class cxxx : CompatExternal.turretTargetHostile) {
               if (cxxx.isAssignableFrom(e.getClass())) {
                  return true;
               }
            }
         }

         if (this.targetMachines) {
            if (e instanceof IRadarDetectableNT && !((IRadarDetectableNT)e).canBeSeenBy(this)) {
               return false;
            }

            if (e instanceof EntityMissileBaseNT) {
               return e.motionY < 0.0;
            }

            if (e instanceof EntityMinecart) {
               return true;
            }

            if (e instanceof EntityRailCarBase) {
               return true;
            }

            if (e instanceof EntityBomber) {
               return true;
            }

            if (e instanceof EntityArtilleryRocket) {
               return true;
            }

            if (e instanceof EntityArtilleryShell) {
               return true;
            }

            for (Class cxxxx : CompatExternal.turretTargetMachine) {
               if (cxxxx.isAssignableFrom(e.getClass())) {
                  return true;
               }
            }
         }

         if (this.targetPlayers) {
            if (e instanceof FakePlayer) {
               return false;
            }

            if (e instanceof EntityPlayer) {
               return true;
            }

            for (Class cxxxxx : CompatExternal.turretTargetPlayer) {
               if (cxxxxx.isAssignableFrom(e.getClass())) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public double getAcceptableInaccuracy() {
      return 5.0;
   }

   public double getTurretYawSpeed() {
      return 4.5;
   }

   public double getTurretPitchSpeed() {
      return 3.0;
   }

   public double getTurretDepression() {
      return 30.0;
   }

   public double getTurretElevation() {
      return 30.0;
   }

   public int getDecetorInterval() {
      return 10;
   }

   public double getDecetorRange() {
      return 32.0;
   }

   public double getDecetorGrace() {
      return 3.0;
   }

   public double getHeightOffset() {
      return 1.5;
   }

   public double getBarrelLength() {
      return 1.0;
   }

   public boolean hasThermalVision() {
      return true;
   }

   public Vec3 getTurretPos() {
      Vec3 offset = this.getHorizontalOffset();
      return Vec3.createVectorHelper(this.xCoord + offset.xCoord, this.yCoord + this.getHeightOffset(), this.zCoord + offset.zCoord);
   }

   public Vec3 getHorizontalOffset() {
      int meta = this.getBlockMetadata() - 10;
      if (meta == 2) {
         return Vec3.createVectorHelper(1.0, 0.0, 1.0);
      } else if (meta == 4) {
         return Vec3.createVectorHelper(1.0, 0.0, 0.0);
      } else {
         return meta == 5 ? Vec3.createVectorHelper(0.0, 0.0, 1.0) : Vec3.createVectorHelper(0.0, 0.0, 0.0);
      }
   }

   public Vec3 getEntityPos(Entity e) {
      return Vec3.createVectorHelper(e.posX, e.posY + e.height * 0.5 - e.getYOffset(), e.posZ);
   }

   protected abstract List<Integer> getAmmoList();

   @SideOnly(Side.CLIENT)
   public List<ItemStack> getAmmoTypesForDisplay() {
      if (this.ammoStacks != null) {
         return this.ammoStacks;
      } else {
         this.ammoStacks = new ArrayList<>();

         for (Integer i : this.getAmmoList()) {
            BulletConfig config = BulletConfig.configs.get(i);
            if (config != null && config.ammo != null) {
               this.ammoStacks.add(config.ammo.toStack());
            }
         }

         return this.ammoStacks;
      }
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9};
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack itemStack) {
      return true;
   }

   public boolean hasPower() {
      return this.getPower() >= this.getConsumption();
   }

   public boolean isOn() {
      return this.isOn;
   }

   @Override
   public void setPower(long i) {
      this.power = i;
   }

   @Override
   public long getPower() {
      return this.power;
   }

   public int getPowerScaled(int scale) {
      return (int)(this.power * scale / this.getMaxPower());
   }

   public long getConsumption() {
      return 100L;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public void openInventory() {
      this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, "hbm:block.openC", 1.0F, 1.0F);
   }

   @Override
   public void closeInventory() {
      this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, "hbm:block.closeC", 1.0F, 1.0F);
   }

   protected Vec3 getCasingSpawnPos() {
      return this.getTurretPos();
   }

   protected CasingEjector getEjector() {
      return null;
   }

   protected void spawnCasing() {
      if (this.cachedCasingConfig != null) {
         CasingEjector ej = this.getEjector();
         Vec3 spawn = this.getCasingSpawnPos();
         NBTTagCompound data = new NBTTagCompound();
         data.setString("type", "casing");
         data.setFloat("pitch", (float)(-this.rotationPitch));
         data.setFloat("yaw", (float)this.rotationYaw);
         data.setBoolean("crouched", false);
         data.setString("name", this.cachedCasingConfig.getName());
         if (ej != null) {
            data.setInteger("ej", ej.getId());
         }

         PacketThreading.createAllAroundThreadedPacket(
            new AuxParticlePacketNT(data, spawn.xCoord, spawn.yCoord, spawn.zCoord),
            new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 50.0)
         );
         this.cachedCasingConfig = null;
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerTurretBase(player.inventory, this);
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_turret";
   }

   @Callback(
      direct = true,
      limit = 4
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setActive(Context context, Arguments args) {
      this.isOn = args.checkBoolean(0);
      return new Object[0];
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] isActive(Context context, Arguments args) {
      return new Object[]{this.isOn};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getEnergyInfo(Context context, Arguments args) {
      return new Object[]{this.getPower(), this.getMaxPower()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getWhitelisted(Context context, Arguments args) {
      if (this.slots[0] != null && this.slots[0].getItem() == ModItems.turret_chip) {
         String[] array = ItemTurretBiometry.getNames(this.slots[0]);
         return new Object[]{array};
      } else {
         return new Object[0];
      }
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] addWhitelist(Context context, Arguments args) {
      if (this.getWhitelist() != null) {
         List<String> names = this.getWhitelist();
         if (names.contains(args.checkString(0))) {
            return new Object[]{false};
         }
      }

      this.addName(args.checkString(0));
      return new Object[]{true};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] removeWhitelist(Context context, Arguments args) {
      List<String> names = this.getWhitelist();
      if (!names.contains(args.checkString(0))) {
         return new Object[]{false};
      } else {
         this.removeName(names.indexOf(args.checkString(0)));
         return new Object[]{true};
      }
   }

   @Callback(
      direct = true,
      limit = 4
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setTargeting(Context context, Arguments args) {
      this.targetPlayers = args.checkBoolean(0);
      this.targetAnimals = args.checkBoolean(1);
      this.targetMobs = args.checkBoolean(2);
      this.targetMachines = args.checkBoolean(3);
      return new Object[0];
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getTargeting(Context context, Arguments args) {
      return new Object[]{this.targetPlayers, this.targetAnimals, this.targetMobs, this.targetMachines};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] hasTarget(Context context, Arguments args) {
      return new Object[]{this.target != null};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getAngle(Context context, Arguments args) {
      return new Object[]{Math.toDegrees(this.rotationPitch), Math.toDegrees(this.rotationYaw)};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] isAligned(Context context, Arguments args) {
      return new Object[]{this.aligned};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getPos(Context context, Arguments args) {
      return new Object[]{this.xCoord, this.yCoord, this.zCoord};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public boolean canConnectNode(ForgeDirection side) {
      return side == ForgeDirection.DOWN;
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
         "getPos"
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
         case "getPos":
            return this.getPos(context, args);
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
         "FUN:removewhitelist!name"
      };
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:setactive".equals(name) && params.length > 0) {
         try {
            this.isOn = Integer.parseInt(params[0]) == 1;
            this.markChanged();
         } catch (NumberFormatException var9) {
         }
      }

      if ("FUN:targetplayers".equals(name) && params.length > 0) {
         try {
            this.targetPlayers = Integer.parseInt(params[0]) == 1;
            this.markChanged();
         } catch (NumberFormatException var8) {
         }
      }

      if ("FUN:targetanimals".equals(name) && params.length > 0) {
         try {
            this.targetAnimals = Integer.parseInt(params[0]) == 1;
            this.markChanged();
         } catch (NumberFormatException var7) {
         }
      }

      if ("FUN:targetmobs".equals(name) && params.length > 0) {
         try {
            this.targetMobs = Integer.parseInt(params[0]) == 1;
            this.markChanged();
         } catch (NumberFormatException var6) {
         }
      }

      if ("FUN:targetmachines".equals(name) && params.length > 0) {
         try {
            this.targetMachines = Integer.parseInt(params[0]) == 1;
            this.markChanged();
         } catch (NumberFormatException var5) {
         }
      }

      if ("FUN:addwhitelist".equals(name) && params.length > 0) {
         String playerName = params[0];
         List<String> whitelist = this.getWhitelist();
         if (whitelist != null) {
            if (!whitelist.contains(playerName)) {
               this.addName(playerName);
            }

            this.markChanged();
         }
      }

      if ("FUN:removewhitelist".equals(name) && params.length > 0) {
         String playerName = params[0];
         List<String> whitelist = this.getWhitelist();
         if (whitelist != null) {
            if (whitelist.contains(playerName)) {
               this.removeName(whitelist.indexOf(playerName));
            }

            this.markChanged();
         }
      }

      return null;
   }
}
