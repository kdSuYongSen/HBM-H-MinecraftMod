package com.hbm.tileentity.turret;

import api.hbm.redstoneoverradio.IRORInteractive;
import com.hbm.entity.projectile.EntityArtilleryRocket;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.container.ContainerTurretBase;
import com.hbm.inventory.gui.GUITurretHIMARS;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.ItemAmmoHIMARS;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.IGUIProvider;
import cpw.mods.fml.common.Optional.Method;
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
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class TileEntityTurretHIMARS extends TileEntityTurretBaseArtillery implements IGUIProvider {
   public short mode = 0;
   public static final short MODE_AUTO = 0;
   public static final short MODE_MANUAL = 1;
   public int typeLoaded = -1;
   public int ammo = 0;
   public float crane;
   public float lastCrane;
   int timer;

   @SideOnly(Side.CLIENT)
   @Override
   public List<ItemStack> getAmmoTypesForDisplay() {
      if (this.ammoStacks != null) {
         return this.ammoStacks;
      } else {
         this.ammoStacks = new ArrayList<>();
         List list = new ArrayList();
         ModItems.ammo_himars.getSubItems(ModItems.ammo_himars, MainRegistry.weaponTab, list);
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
      return "container.turretHIMARS";
   }

   @Override
   public long getMaxPower() {
      return 1000000L;
   }

   @Override
   public double getBarrelLength() {
      return 0.5;
   }

   @Override
   public double getAcceptableInaccuracy() {
      return 5.0;
   }

   @Override
   public double getHeightOffset() {
      return 5.0;
   }

   @Override
   public double getDecetorRange() {
      return 5000.0;
   }

   @Override
   public double getDecetorGrace() {
      return 250.0;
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
   public boolean doLOSCheck() {
      return false;
   }

   @Override
   protected void alignTurret() {
      Vec3 pos = this.getTurretPos();
      Vec3 delta = Vec3.createVectorHelper(this.tPos.xCoord - pos.xCoord, this.tPos.yCoord - pos.yCoord, this.tPos.zCoord - pos.zCoord);
      double targetYaw = -Math.atan2(delta.xCoord, delta.zCoord);
      double targetPitch = Math.PI / 4;
      this.turnTowardsAngle(targetPitch, targetYaw);
   }

   public int getSpareRocket() {
      for (int i = 1; i < 10; i++) {
         if (this.slots[i] != null && this.slots[i].getItem() == ModItems.ammo_himars) {
            return this.slots[i].getItemDamage();
         }
      }

      return -1;
   }

   @Override
   public void updateEntity() {
      if (this.worldObj.isRemote) {
         this.lastRotationPitch = this.rotationPitch;
         this.lastRotationYaw = this.rotationYaw;
         this.lastCrane = this.crane;
         this.rotationPitch = this.syncRotationPitch;
         this.rotationYaw = this.syncRotationYaw;
      }

      if (!this.worldObj.isRemote) {
         this.setupPowerPorts(this.getPorts());
         this.updateAllPorts();
         this.receivePower();
         if (this.mode == 1) {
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

         if (this.target != null && this.mode != 1 && !this.entityInLOS(this.target)) {
            this.target = null;
         }

         if (this.target != null) {
            this.tPos = this.getEntityPos(this.target);
         } else if (this.mode != 1) {
            this.tPos = null;
         }

         if (!this.isOn() || !this.hasPower()) {
            this.target = null;
            this.tPos = null;
         } else if (!this.hasAmmo() || this.crane > 0.0F) {
            this.turnTowardsAngle(0.0, this.rotationYaw);
            if (this.aligned) {
               if (this.hasAmmo()) {
                  this.crane -= 0.0125F;
               } else {
                  this.crane += 0.0125F;
                  if (this.crane >= 1.0F) {
                     int available = this.getSpareRocket();
                     if (available != -1) {
                        ItemAmmoHIMARS.HIMARSRocket type = ItemAmmoHIMARS.itemTypes[available];
                        this.typeLoaded = available;
                        this.ammo = type.amount;
                        this.conusmeAmmo(new RecipesCommon.ComparableStack(ModItems.ammo_himars, 1, available));
                     }
                  }
               }
            }

            this.crane = MathHelper.clamp_float(this.crane, 0.0F, 1.0F);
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
               if (this.target == null && this.mode != 1) {
                  this.seekNewTarget();
               }
            }
         } else {
            this.searchTimer = 0;
         }

         if (this.aligned && this.crane <= 0.0F) {
            this.updateFiringTick();
         }

         this.power = Library.chargeTEFromItems(this.slots, 10, this.power, this.getMaxPower());
         this.networkPackNT(250);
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
      super.serialize(buf);
      buf.writeShort(this.mode);
      buf.writeShort(this.typeLoaded);
      buf.writeInt(this.ammo);
      buf.writeFloat(this.crane);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.mode = buf.readShort();
      this.typeLoaded = buf.readShort();
      this.ammo = buf.readInt();
      this.crane = buf.readFloat();
   }

   public boolean hasAmmo() {
      return this.typeLoaded >= 0 && this.ammo > 0;
   }

   @Override
   public void updateFiringTick() {
      this.timer++;
      int delay = 40;
      if (this.timer % delay == 0) {
         if (this.hasAmmo() && this.tPos != null) {
            this.spawnShell(this.typeLoaded);
            this.ammo--;
            this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:weapon.rocketFlame", 25.0F, 1.0F);
         }

         if (this.mode == 1 && !this.targetQueue.isEmpty()) {
            this.targetQueue.remove(0);
            this.tPos = null;
         }
      }
   }

   public void spawnShell(int type) {
      Vec3 pos = this.getTurretPos();
      Vec3 vec = Vec3.createVectorHelper(this.getBarrelLength(), 0.0, 0.0);
      vec.rotateAroundZ((float)(-this.rotationPitch));
      vec.rotateAroundY((float)(-(this.rotationYaw + (Math.PI / 2))));
      EntityArtilleryRocket proj = new EntityArtilleryRocket(this.worldObj);
      proj.setPositionAndRotation(pos.xCoord + vec.xCoord, pos.yCoord + vec.yCoord, pos.zCoord + vec.zCoord, 0.0F, 0.0F);
      proj.setThrowableHeading(vec.xCoord, vec.yCoord, vec.zCoord, 25.0F, 0.0F);
      if (this.target != null) {
         proj.setTarget(this.target);
      } else {
         proj.setTarget(this.tPos.xCoord, this.tPos.yCoord, this.tPos.zCoord);
      }

      proj.setType(type);
      this.worldObj.spawnEntityInWorld(proj);
   }

   @Override
   public void handleButtonPacket(int value, int meta) {
      if (meta == 5) {
         this.mode++;
         if (this.mode > 1) {
            this.mode = 0;
         }

         this.tPos = null;
         this.targetQueue.clear();
      } else {
         super.handleButtonPacket(value, meta);
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.mode = nbt.getShort("mode");
      this.typeLoaded = nbt.getShort("type");
      this.ammo = nbt.getInteger("ammo");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setShort("mode", this.mode);
      nbt.setInteger("type", this.typeLoaded);
      nbt.setInteger("ammo", this.ammo);
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerTurretBase(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUITurretHIMARS(player.inventory, this);
   }

   @Callback
   @Method(
      modid = "OpenComputers"
   )
   public Object[] addCoords(Context context, Arguments args) {
      this.mode = 1;
      this.targetQueue.add(Vec3.createVectorHelper(args.checkDouble(0), args.checkDouble(1), args.checkDouble(2)));
      return new Object[0];
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{
         "FUN:setactive!active (0 or 1)",
         "FUN:setmanual!enabled (0 or 1)",
         "FUN:targetplayers!enabled (0 or 1)",
         "FUN:targetanimals!enabled (0 or 1)",
         "FUN:targetmobs!enabled (0 or 1)",
         "FUN:targetmachines!enabled (0 or 1)",
         "FUN:addwhitelist!name",
         "FUN:removewhitelist!name",
         "FUN:enqueue!x:y:z"
      };
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      super.runRORFunction(name, params);
      if ("FUN:setmanual".equals(name) && params.length == 1) {
         this.mode = (short)IRORInteractive.parseInt(params[0], 0, 1);
         this.markChanged();
      }

      return null;
   }
}
