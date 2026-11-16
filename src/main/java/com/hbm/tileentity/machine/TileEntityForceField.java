package com.hbm.tileentity.machine;

import api.hbm.energymk2.IBatteryItem;
import api.hbm.energymk2.IEnergyReceiverMK2;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.inventory.container.ContainerForceField;
import com.hbm.inventory.gui.GUIForceField;
import com.hbm.items.ModItems;
import com.hbm.lib.Library;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.TEFFPacket;
import com.hbm.tileentity.IConfigurableMachine;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityForceField extends TileEntityLoadedBase implements ISidedInventory, IEnergyReceiverMK2, IGUIProvider, IConfigurableMachine {
   private ItemStack[] slots;
   public int health = 100;
   public int maxHealth = 100;
   public long power;
   public int powerCons;
   public int cooldown = 0;
   public int blink = 0;
   public float radius = 16.0F;
   public boolean isOn = false;
   public int color = 255;
   public static int baseCon = 1000;
   public static int radCon = 500;
   public static int shCon = 250;
   public static long maxPower = 1000000L;
   private static final int[] slots_top = new int[]{0};
   private static final int[] slots_bottom = new int[]{0};
   private static final int[] slots_side = new int[]{0};
   private String customName;
   public static int baseRadius = 16;
   public static int radUpgrade = 16;
   public static int shUpgrade = 50;
   public static double cooldownModif = 1.0;
   public static double healthRegenModif = 1.0;
   protected TilePort.PortDef[] cachedPorts;
   List<Entity> outside = new ArrayList<>();
   List<Entity> inside = new ArrayList<>();

   @Override
   public String getConfigName() {
      return "forcefield";
   }

   @Override
   public void readIfPresent(JsonObject obj) {
      maxPower = IConfigurableMachine.grab(obj, "L:powerCap", maxPower);
      baseCon = IConfigurableMachine.grab(obj, "I:baseConsumption", baseCon);
      radCon = IConfigurableMachine.grab(obj, "I:radiusConsumption", radCon);
      shCon = IConfigurableMachine.grab(obj, "I:shieldConsumption", shCon);
      baseRadius = IConfigurableMachine.grab(obj, "I:baseRadius", baseRadius);
      radUpgrade = IConfigurableMachine.grab(obj, "I:radiusUpgrade", radUpgrade);
      shUpgrade = IConfigurableMachine.grab(obj, "I:shieldUpgrade", shUpgrade);
      cooldownModif = IConfigurableMachine.grab(obj, "D:cooldownModifier", cooldownModif);
      healthRegenModif = IConfigurableMachine.grab(obj, "D:healthRegenModifier", healthRegenModif);
   }

   @Override
   public void writeConfig(JsonWriter writer) throws IOException {
      writer.name("L:powerCap").value(maxPower);
      writer.name("I:baseConsumption").value(baseCon);
      writer.name("I:radiusConsumption").value(radCon);
      writer.name("I:shieldConsumption").value(shCon);
      writer.name("I:baseRadius").value(baseRadius);
      writer.name("I:radiusUpgrade").value(radUpgrade);
      writer.name("I:shieldUpgrade").value(shUpgrade);
      writer.name("D:cooldownModifier").value(cooldownModif);
      writer.name("D:healthRegenModifier").value(healthRegenModif);
   }

   public TileEntityForceField() {
      this.slots = new ItemStack[3];
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.around(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   public int getSizeInventory() {
      return this.slots.length;
   }

   public ItemStack getStackInSlot(int i) {
      return this.slots[i];
   }

   public ItemStack getStackInSlotOnClosing(int i) {
      if (this.slots[i] != null) {
         ItemStack itemStack = this.slots[i];
         this.slots[i] = null;
         return itemStack;
      } else {
         return null;
      }
   }

   public void setInventorySlotContents(int i, ItemStack itemStack) {
      this.slots[i] = itemStack;
      if (itemStack != null && itemStack.stackSize > this.getInventoryStackLimit()) {
         itemStack.stackSize = this.getInventoryStackLimit();
      }
   }

   public String getInventoryName() {
      return this.hasCustomInventoryName() ? this.customName : "container.forceField";
   }

   public boolean hasCustomInventoryName() {
      return this.customName != null && this.customName.length() > 0;
   }

   public void setCustomName(String name) {
      this.customName = name;
      this.markDirty();
   }

   public int getInventoryStackLimit() {
      return 64;
   }

   public boolean isUseableByPlayer(EntityPlayer player) {
      return this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord) != this
         ? false
         : player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) <= 64.0;
   }

   public void openInventory() {
   }

   public void closeInventory() {
   }

   public boolean isItemValidForSlot(int i, ItemStack itemStack) {
      return i == 0 && itemStack.getItem() instanceof IBatteryItem ? true : i == 1;
   }

   public ItemStack decrStackSize(int i, int j) {
      if (this.slots[i] != null) {
         if (this.slots[i].stackSize <= j) {
            ItemStack itemStack = this.slots[i];
            this.slots[i] = null;
            return itemStack;
         } else {
            ItemStack itemStack1 = this.slots[i].splitStack(j);
            if (this.slots[i].stackSize == 0) {
               this.slots[i] = null;
            }

            return itemStack1;
         }
      } else {
         return null;
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      NBTTagList list = nbt.getTagList("items", 10);
      this.power = nbt.getLong("powerTime");
      this.health = nbt.getInteger("health");
      this.maxHealth = nbt.getInteger("maxHealth");
      this.cooldown = nbt.getInteger("cooldown");
      this.blink = nbt.getInteger("blink");
      this.radius = nbt.getFloat("radius");
      this.isOn = nbt.getBoolean("isOn");
      this.slots = new ItemStack[this.getSizeInventory()];

      for (int i = 0; i < list.tagCount(); i++) {
         NBTTagCompound nbt1 = list.getCompoundTagAt(i);
         byte b0 = nbt1.getByte("slot");
         if (b0 >= 0 && b0 < this.slots.length) {
            this.slots[b0] = ItemStack.loadItemStackFromNBT(nbt1);
         }
      }

      this.customName = nbt.getString("name");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("powerTime", this.power);
      nbt.setInteger("health", this.health);
      nbt.setInteger("maxHealth", this.maxHealth);
      nbt.setInteger("cooldown", this.cooldown);
      nbt.setInteger("blink", this.blink);
      nbt.setFloat("radius", this.radius);
      nbt.setBoolean("isOn", this.isOn);
      NBTTagList list = new NBTTagList();

      for (int i = 0; i < this.slots.length; i++) {
         if (this.slots[i] != null) {
            NBTTagCompound nbt1 = new NBTTagCompound();
            nbt1.setByte("slot", (byte)i);
            this.slots[i].writeToNBT(nbt1);
            list.appendTag(nbt1);
         }
      }

      nbt.setTag("items", list);
      if (this.customName != null) {
         nbt.setString("name", this.customName);
      }
   }

   public int[] getAccessibleSlotsFromSide(int p_94128_1_) {
      return p_94128_1_ == 0 ? slots_bottom : (p_94128_1_ == 1 ? slots_top : slots_side);
   }

   public boolean canInsertItem(int i, ItemStack itemStack, int j) {
      return this.isItemValidForSlot(i, itemStack);
   }

   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return false;
   }

   public int getHealthScaled(int i) {
      return this.health * i / this.maxHealth;
   }

   public long getPowerScaled(long i) {
      return this.power * i / maxPower;
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupPowerPorts(this.getPorts());
         this.updateAllPorts();
         this.receivePower();
         int rStack = 0;
         int hStack = 0;
         this.radius = baseRadius;
         this.maxHealth = 100;
         if (this.slots[1] != null && this.slots[1].getItem() == ModItems.upgrade_radius) {
            rStack = this.slots[1].stackSize;
            this.radius = this.radius + rStack * radUpgrade;
         }

         if (this.slots[2] != null && this.slots[2].getItem() == ModItems.upgrade_health) {
            hStack = this.slots[2].stackSize;
            this.maxHealth = this.maxHealth + hStack * shUpgrade;
         }

         this.powerCons = baseCon + rStack * radCon + hStack * shCon;
         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, maxPower);
         if (this.blink > 0) {
            this.blink--;
            this.color = 16711680;
         } else {
            this.color = 65280;
         }
      }

      if (this.cooldown > 0) {
         this.cooldown--;
      } else {
         if (this.health < this.maxHealth) {
            this.health = (int)(this.health + this.maxHealth / 100 * healthRegenModif);
         }

         if (this.health > this.maxHealth) {
            this.health = this.maxHealth;
         }
      }

      if (this.isOn && this.cooldown == 0 && this.health > 0 && this.power >= this.powerCons) {
         this.doField(this.radius);
         if (!this.worldObj.isRemote) {
            this.power = this.power - this.powerCons;
         }
      } else {
         this.outside.clear();
         this.inside.clear();
      }

      if (!this.worldObj.isRemote && this.power < this.powerCons) {
         this.power = 0L;
      }

      if (!this.worldObj.isRemote) {
         PacketDispatcher.wrapper
            .sendToAllAround(
               new TEFFPacket(
                  this.xCoord, this.yCoord, this.zCoord, this.radius, this.health, this.maxHealth, (int)this.power, this.isOn, this.color, this.cooldown
               ),
               new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 500.0)
            );
      }
   }

   private int impact(Entity e) {
      double mass = e.height * e.width * e.width;
      double speed = this.getMotionWithFallback(e);
      return (int)(mass * speed * 50.0);
   }

   private void damage(int ouch) {
      this.health -= ouch;
      if (ouch >= this.maxHealth / 250) {
         this.blink = 5;
      }

      if (this.health <= 0) {
         this.health = 0;
         this.cooldown = (int)(100.0F + this.radius * (float)cooldownModif);
      }
   }

   private void doField(float rad) {
      List<Entity> oLegacy = new ArrayList<>(this.outside);
      List<Entity> iLegacy = new ArrayList<>(this.inside);
      this.outside.clear();
      this.inside.clear();

      for (Object o : this.worldObj
         .getEntitiesWithinAABBExcludingEntity(
            null,
            AxisAlignedBB.getBoundingBox(
               this.xCoord + 0.5 - (rad + 25.0F),
               this.yCoord + 0.5 - (rad + 25.0F),
               this.zCoord + 0.5 - (rad + 25.0F),
               this.xCoord + 0.5 + (rad + 25.0F),
               this.yCoord + 0.5 + (rad + 25.0F),
               this.zCoord + 0.5 + (rad + 25.0F)
            )
         )) {
         if (o instanceof Entity && !(o instanceof EntityPlayer)) {
            Entity entity = (Entity)o;
            double dist = Math.sqrt(
               Math.pow(this.xCoord + 0.5 - entity.posX, 2.0) + Math.pow(this.yCoord + 0.5 - entity.posY, 2.0) + Math.pow(this.zCoord + 0.5 - entity.posZ, 2.0)
            );
            boolean out = dist > rad;
            if (!oLegacy.contains(entity) && !iLegacy.contains(entity)) {
               if (out) {
                  this.outside.add(entity);
               } else {
                  this.inside.add(entity);
               }
            } else if (oLegacy.contains(entity) && !out) {
               Vec3 vec = Vec3.createVectorHelper(this.xCoord + 0.5 - entity.posX, this.yCoord + 0.5 - entity.posY, this.zCoord + 0.5 - entity.posZ);
               vec = vec.normalize();
               double mx = -vec.xCoord * (rad + 1.0F);
               double my = -vec.yCoord * (rad + 1.0F);
               double mz = -vec.zCoord * (rad + 1.0F);
               entity.setLocationAndAngles(this.xCoord + 0.5 + mx, this.yCoord + 0.5 + my, this.zCoord + 0.5 + mz, 0.0F, 0.0F);
               double mo = Math.sqrt(Math.pow(entity.motionX, 2.0) + Math.pow(entity.motionY, 2.0) + Math.pow(entity.motionZ, 2.0));
               entity.motionX = vec.xCoord * -mo;
               entity.motionY = vec.yCoord * -mo;
               entity.motionZ = vec.zCoord * -mo;
               entity.posX = entity.posX - entity.motionX;
               entity.posY = entity.posY - entity.motionY;
               entity.posZ = entity.posZ - entity.motionZ;
               if (!this.muffled) {
                  this.worldObj.playSoundAtEntity(entity, "hbm:weapon.sparkShoot", 2.5F, 1.0F);
               }

               this.outside.add(entity);
               if (!this.worldObj.isRemote) {
                  this.damage(this.impact(entity));
               }
            } else if (iLegacy.contains(entity) && out) {
               Vec3 vecx = Vec3.createVectorHelper(this.xCoord + 0.5 - entity.posX, this.yCoord + 0.5 - entity.posY, this.zCoord + 0.5 - entity.posZ);
               vecx = vecx.normalize();
               double mxx = -vecx.xCoord * (rad - 1.0F);
               double myx = -vecx.yCoord * (rad - 1.0F);
               double mzx = -vecx.zCoord * (rad - 1.0F);
               entity.setLocationAndAngles(this.xCoord + 0.5 + mxx, this.yCoord + 0.5 + myx, this.zCoord + 0.5 + mzx, 0.0F, 0.0F);
               double mox = Math.sqrt(Math.pow(entity.motionX, 2.0) + Math.pow(entity.motionY, 2.0) + Math.pow(entity.motionZ, 2.0));
               entity.motionX = vecx.xCoord * mox;
               entity.motionY = vecx.yCoord * mox;
               entity.motionZ = vecx.zCoord * mox;
               entity.posX = entity.posX - entity.motionX;
               entity.posY = entity.posY - entity.motionY;
               entity.posZ = entity.posZ - entity.motionZ;
               this.worldObj.playSoundAtEntity(entity, "hbm:weapon.sparkShoot", 2.5F, 1.0F);
               this.inside.add(entity);
               if (!this.worldObj.isRemote) {
                  this.damage(this.impact(entity));
               }
            } else if (out) {
               this.outside.add(entity);
            } else {
               this.inside.add(entity);
            }
         }
      }
   }

   private double getMotionWithFallback(Entity e) {
      Vec3 v1 = Vec3.createVectorHelper(e.motionX, e.motionY, e.motionZ);
      Vec3 v2 = Vec3.createVectorHelper(e.posX - e.prevPosX, e.posY - e.prevPosY, e.posZ - e.prevPosZ);
      double s1 = v1.lengthVector();
      double s2 = v2.lengthVector();
      if (s1 == 0.0) {
         return s2;
      } else {
         return s2 == 0.0 ? s1 : Math.min(s1, s2);
      }
   }

   @Override
   public void setPower(long i) {
      this.power = i;
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public long getMaxPower() {
      return maxPower;
   }

   @Override
   public boolean canConnect(ForgeDirection dir) {
      return dir != ForgeDirection.UP && dir != ForgeDirection.UNKNOWN;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerForceField(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIForceField(player.inventory, this);
   }
}
