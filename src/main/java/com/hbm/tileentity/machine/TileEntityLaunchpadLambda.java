package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.entity.missile.EntityRocketLambda;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerLaunchpadLambda;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUILaunchpadLambda;
import com.hbm.items.ISatChip;
import com.hbm.items.ModItems;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.Vec3NT;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityLaunchpadLambda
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
   public static final int INDEX_DOORS = 0;
   public static final int INDEX_ERECTOR = 1;
   public static final int INDEX_ROTOR = 2;
   public static final int INDEX_CLAMPS = 3;
   public static final int INDEX_PISTONS = 4;
   public float[] positions = new float[5];
   public float[] prevPositions = new float[5];
   public float[] speed = new float[5];
   public float[] target = new float[5];
   public float[] syncPositions = new float[5];
   protected int turnProgress;
   public boolean erected = false;
   public boolean erecting = false;
   public int animationProgress = 0;
   public int animationDelay = 0;
   public boolean autolaunch = false;
   private AudioWrapper[] audios;
   public static final int COUNTDOWN_DURATION = 200;
   public int countdown;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityLaunchpadLambda() {
      super(7);
      this.tanks = new FluidTank[2];
      this.tanks[0] = new FluidTank(Fluids.GASOLINE_LEADED, 64000);
      this.tanks[1] = new FluidTank(Fluids.PEROXIDE, 64000);
      this.audios = new AudioWrapper[4];
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 7 - rot.offsetX * 2, this.yCoord + 1, this.zCoord + dir.offsetZ * 7 - rot.offsetZ * 2, dir),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 7 - rot.offsetX * 3, this.yCoord + 1, this.zCoord + dir.offsetZ * 7 - rot.offsetZ * 3, dir),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 7 - rot.offsetX * 4, this.yCoord + 1, this.zCoord + dir.offsetZ * 7 - rot.offsetZ * 4, dir),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 7 - rot.offsetX * 5, this.yCoord + 1, this.zCoord + dir.offsetZ * 7 - rot.offsetZ * 5, dir),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 7 - rot.offsetX * 6, this.yCoord + 1, this.zCoord + dir.offsetZ * 7 - rot.offsetZ * 6, dir)
         };
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.launchpadLambda";
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      if (slot == 0) {
         return stack.getItem() == ModItems.missile_lambda;
      } else if (slot != 1) {
         if (slot == 2) {
            return this.isFluidContainer(stack, this.tanks[0]);
         } else if (slot == 3) {
            return false;
         } else if (slot == 4) {
            return this.isFluidContainer(stack, this.tanks[1]);
         } else if (slot == 5) {
            return false;
         } else {
            return slot == 6 ? this.isBattery(stack) : true;
         }
      } else {
         return stack.getItem() instanceof ISatChip && !TileEntityLaunchpadSoyuz.needsOrbiter(stack);
      }
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{0, 1};
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.power = Library.chargeTEFromItems(this.slots, 6, this.power, 1000000L);
         this.tanks[0].loadTank(2, 3, this.slots);
         this.tanks[1].loadTank(4, 5, this.slots);
         if (!this.hasRocketLoaded()) {
            this.erected = false;
            this.erecting = false;
            this.countdown = 0;
         }

         if (this.power >= 10000L) {
            this.updateStates();
            this.move();
            this.power -= 10000L;
            if (this.autolaunch && this.erected && this.canLaunch() && this.countdown <= 0) {
               this.countdown = 200;
            }
         }

         this.networkPackNT(300);
      } else {
         for (int i = 0; i < this.positions.length; i++) {
            this.prevPositions[i] = this.positions[i];
            if (this.turnProgress > 0) {
               this.positions[i] = this.positions[i] + (this.syncPositions[i] - this.positions[i]) / this.turnProgress;
               this.turnProgress--;
            } else {
               this.positions[i] = this.syncPositions[i];
            }
         }

         if (this.erected && this.hasOxidizer() && MainRegistry.proxy.me().getDistanceSq(this.xCoord + 0.5, this.yCoord + 2, this.zCoord + 0.5) <= 10000.0) {
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "tower");
            data.setFloat("lift", 0.0F);
            data.setFloat("base", 0.5F);
            data.setFloat("max", 2.0F);
            data.setInteger("life", 70 + this.worldObj.rand.nextInt(30));
            data.setDouble("posX", this.xCoord + 0.5 + this.worldObj.rand.nextGaussian() * 0.25);
            data.setDouble("posZ", this.zCoord + 0.5 + this.worldObj.rand.nextGaussian() * 0.25);
            data.setDouble("posY", this.yCoord + 2);
            data.setBoolean("noWind", true);
            data.setFloat("alphaMod", 2.0F);
            data.setFloat("strafe", 0.075F);

            for (int ix = 0; ix < 3; ix++) {
               MainRegistry.proxy.effectNT(data);
            }
         }

         this.handleSound(0, this.syncPositions[0] > 0.0F && this.syncPositions[0] < 3.0F);
         this.handleSound(1, !this.finishedMoving(1) && this.wasMoving(1));
         this.handleSound(2, this.syncPositions[2] > 0.0F && this.syncPositions[2] < 180.0F);
         this.handleSound(3, this.countdown > 0);
         if (this.wasMoving(3) && this.syncPositions[3] == 90.0F) {
            MainRegistry.proxy.playSoundClient(this.xCoord + 0.5F, this.yCoord + 12, this.zCoord + 0.5F, "hbm:door.sliding_seal_stop", 25.0F, 0.75F);
         }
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
         if (Math.abs(this.positions[1] - this.prevPositions[1]) > 5.0F) {
            return;
         }

         Vec3NT pos = this.getSoundPosition(index);
         if (index == 0) {
            MainRegistry.proxy.playSoundClient((float)pos.xCoord, (float)pos.yCoord, (float)pos.zCoord, "hbm:door.garage_stop", 35.0F, 1.0F);
         }

         if (index == 1 && this.target[1] == 25.0F) {
            MainRegistry.proxy.playSoundClient((float)pos.xCoord, (float)pos.yCoord, (float)pos.zCoord, "hbm:door.wgh_big_stop", 25.0F, 0.5F);
         }

         if (index == 1 && this.target[1] != 25.0F) {
            MainRegistry.proxy.playSoundClient((float)pos.xCoord, (float)pos.yCoord, (float)pos.zCoord, "hbm:door.wgh_stop", 25.0F, 1.0F);
         }

         if (index == 2) {
            MainRegistry.proxy.playSoundClient((float)pos.xCoord, (float)pos.yCoord, (float)pos.zCoord, "hbm:door.wgh_big_stop", 25.0F, 0.75F);
         }
      }
   }

   protected AudioWrapper createSound(int index) {
      Vec3NT pos = this.getSoundPosition(index);
      if (index == 0) {
         return MainRegistry.proxy.getLoopedSound("hbm:door.garage_move", (float)pos.xCoord, (float)pos.yCoord, (float)pos.zCoord, 2.0F, 35.0F, 1.0F, 10);
      } else if (index == 1) {
         return MainRegistry.proxy.getLoopedSound("hbm:door.wgh_start", (float)pos.xCoord, (float)pos.yCoord, (float)pos.zCoord, 2.0F, 35.0F, 1.0F, 10);
      } else if (index == 2) {
         return MainRegistry.proxy.getLoopedSound("hbm:door.wgh_big_start", (float)pos.xCoord, (float)pos.yCoord, (float)pos.zCoord, 2.0F, 35.0F, 0.75F, 10);
      } else {
         return index == 3
            ? MainRegistry.proxy.getLoopedSound("hbm:alarm.regularSiren", (float)pos.xCoord, (float)pos.yCoord, (float)pos.zCoord, 10.0F, 50.0F, 1.0F, 20)
            : null;
      }
   }

   protected Vec3NT getSoundPosition(int index) {
      double x = this.xCoord + 0.5;
      double y = this.yCoord + 3;
      double z = this.zCoord + 0.5;
      if (index == 2) {
         y += 12.0;
      }

      return new Vec3NT(x, y, z);
   }

   public void updateStates() {
      if (this.finishedAllMoving() && this.erecting && !this.erected) {
         if (this.erectorDown() && this.doorsClosed()) {
            this.setTarget(0, 3.0F, 3.0F, 60);
            this.setTarget(4, 0.0F, 1.0F, 1);
            this.setTarget(3, 0.0F, 1.0F, 1);
            this.setTarget(2, 180.0F, 180.0F, 1);
         } else if (this.erectorDown() && this.doorsOpen()) {
            this.animationDelay = 20;
            this.setTarget(1, 27.0F, 27.0F, 100);
         } else if (this.erectorUp() && this.rotorDown()) {
            this.animationDelay = 20;
            this.setTarget(2, 0.0F, 180.0F, 60);
            this.setTarget(0, 0.0F, 3.0F, 60);
         } else if (this.erectorUp() && this.rotorUp() && this.doorsClosed()) {
            this.animationDelay = 20;
            this.setTarget(1, 25.0F, 2.0F, 60);
         } else if (this.erectorCenter() && this.rotorUp() && this.doorsClosed()) {
            this.erected = true;
            this.markChanged();
         } else {
            this.erecting = false;
            this.markChanged();
         }
      }

      if (this.erected && this.countdown <= 20 && this.countdown > 0) {
         this.erecting = false;
         this.markChanged();
      }

      if (this.finishedAllMoving() && !this.erecting) {
         this.setTarget(0, 0.0F, 3.0F, 60);
         if (this.clampsOn()) {
            this.setTarget(4, 0.75F, 0.75F, 20);
         } else if (this.clampsOff() && this.clampsDown()) {
            this.animationDelay = 10;
            this.setTarget(3, 90.0F, 90.0F, 40);
         } else if (this.clampsUp() && !this.erectorDown()) {
            this.animationDelay = 20;
            this.setTarget(1, 0.0F, 25.0F, 100);
         } else if (this.erectorDown() && this.doorsClosed() && this.hasRocketLoaded()) {
            this.erecting = true;
            this.markChanged();
         }
      }

      if (this.erected && this.countdown > 0) {
         this.countdown--;
         if (this.countdown <= 0) {
            this.markChanged();
            this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:entity.soyuzTakeoff", 100.0F, 1.1F);
            this.liftOff();
         }
      }
   }

   public void liftOff() {
      double x = this.xCoord + 0.5;
      double y = this.yCoord + 2;
      double z = this.zCoord + 0.5;
      EntityRocketLambda soyuz = new EntityRocketLambda(this.worldObj);
      soyuz.setLocationAndAngles(x, y, z, 0.0F, 0.0F);
      this.worldObj.spawnEntityInWorld(soyuz);
      this.tanks[0].setFill(this.tanks[0].getFill() - 24000);
      this.tanks[1].setFill(this.tanks[1].getFill() - 24000);
      soyuz.setSat(this.slots[1]);
      this.slots[0] = null;
      this.slots[1] = null;
      this.erected = false;
      this.markChanged();
   }

   public boolean doorsClosed() {
      return this.positions[0] == 0.0F;
   }

   public boolean doorsOpen() {
      return this.positions[0] == 3.0F;
   }

   public boolean erectorDown() {
      return this.positions[1] == 0.0F;
   }

   public boolean erectorCenter() {
      return this.positions[1] == 25.0F;
   }

   public boolean erectorUp() {
      return this.positions[1] == 27.0F;
   }

   public boolean rotorUp() {
      return this.positions[2] == 0.0F;
   }

   public boolean rotorDown() {
      return this.positions[2] == 180.0F;
   }

   public boolean clampsOn() {
      return this.positions[4] == 0.0F;
   }

   public boolean clampsOff() {
      return this.positions[4] == 0.75F;
   }

   public boolean clampsUp() {
      return this.positions[3] == 90.0F;
   }

   public boolean clampsDown() {
      return this.positions[3] == 0.0F;
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:countdown", "VAL:power", "VAL:fuel", "VAL:oxidizer", "VAL:isauto", "VAL:canlaunch", "FUN:launch", "FUN:setauto!on/off"};
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:countdown".equals(name)) {
         return "" + this.countdown;
      } else if ("VAL:power".equals(name)) {
         return "" + this.power;
      } else if ("VAL:fuel".equals(name)) {
         return "" + this.tanks[0].getFill();
      } else if ("VAL:oxidizer".equals(name)) {
         return "" + this.tanks[1].getFill();
      } else if ("VAL:isauto".equals(name)) {
         return this.autolaunch ? "1" : "0";
      } else if ("VAL:canlaunch".equals(name)) {
         return this.canLaunch() ? "1" : "0";
      } else {
         return null;
      }
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:setauto".equals(name) && params.length == 1) {
         this.autolaunch = IRORInteractive.parseBool(params[0]);
         this.markChanged();
         return null;
      } else if ("FUN:launch".equals(name)) {
         if (this.canLaunch()) {
            this.countdown = 200;
         }

         return null;
      } else {
         return null;
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      this.tanks[0].serialize(buf);
      this.tanks[1].serialize(buf);
      buf.writeLong(this.power);
      buf.writeBoolean(this.erecting);
      buf.writeBoolean(this.erected);
      buf.writeBoolean(this.autolaunch);
      buf.writeInt(this.countdown);

      for (int i = 0; i < this.target.length; i++) {
         buf.writeFloat(this.target[i]);
      }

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
      this.erecting = buf.readBoolean();
      this.erected = buf.readBoolean();
      this.autolaunch = buf.readBoolean();
      this.countdown = buf.readInt();

      for (int i = 0; i < this.target.length; i++) {
         this.target[i] = buf.readFloat();
      }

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

         for (int i = 0; i < 5; i++) {
            this.positions[i] = nbt.getFloat("p" + i);
            this.speed[i] = nbt.getFloat("s" + i);
            this.target[i] = nbt.getFloat("t" + i);
         }

         this.erected = nbt.getBoolean("erected");
         this.erecting = nbt.getBoolean("erecting");
         this.animationProgress = nbt.getInteger("animationProgress");
         this.animationDelay = nbt.getInteger("animationDelay");
         this.autolaunch = nbt.getBoolean("autolaunch");
         this.countdown = nbt.getInteger("countdown");
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      this.tanks[0].writeToNBT(nbt, "tank0");
      this.tanks[1].writeToNBT(nbt, "tank1");

      for (int i = 0; i < 5; i++) {
         nbt.setFloat("p" + i, this.positions[i]);
         nbt.setFloat("s" + i, this.speed[i]);
         nbt.setFloat("t" + i, this.target[i]);
      }

      nbt.setBoolean("erected", this.erected);
      nbt.setBoolean("erecting", this.erecting);
      nbt.setInteger("animationProgress", this.animationProgress);
      nbt.setInteger("animationDelay", this.animationDelay);
      nbt.setBoolean("autolaunch", this.autolaunch);
      nbt.setInteger("countdown", this.countdown);
   }

   public void setTarget(int index, float target, float span, int duration) {
      if (span <= 0.0F) {
         span = 1.0F;
      }

      this.target[index] = target;
      this.speed[index] = span / duration;
   }

   public void move() {
      if (this.animationDelay > 0) {
         this.animationDelay--;
      }

      for (int i = 0; i < this.positions.length; i++) {
         this.prevPositions[i] = this.positions[i];
         if (this.animationDelay <= 0) {
            if (Math.abs(this.positions[i] - this.target[i]) <= this.speed[i]) {
               this.positions[i] = this.target[i];
            } else if (this.positions[i] < this.target[i]) {
               this.positions[i] = this.positions[i] + this.speed[i];
            } else {
               this.positions[i] = this.positions[i] - this.speed[i];
            }
         }
      }
   }

   public boolean canLaunch() {
      if (!this.hasRocketLoaded()) {
         return false;
      } else if (!this.hasAllFuel()) {
         return false;
      } else if (this.power < 10000L) {
         return false;
      } else if (this.slots[1] == null) {
         return false;
      } else {
         return !this.isItemValidForSlot(1, this.slots[1]) ? false : !TileEntityLaunchpadSoyuz.needsOrbiter(this.slots[1]);
      }
   }

   public boolean hasRocketLoaded() {
      return this.slots[0] != null && this.slots[0].getItem() == ModItems.missile_lambda;
   }

   public boolean finishedMoving(int index) {
      return this.positions[index] == this.target[index];
   }

   public boolean wasMoving(int index) {
      return this.positions[index] != this.prevPositions[index];
   }

   public boolean finishedAllMoving() {
      for (int i = 0; i < this.positions.length; i++) {
         if (!this.finishedMoving(i)) {
            return false;
         }
      }

      return true;
   }

   public float getInterpPos(int index, float interp) {
      return this.prevPositions[index] + (this.positions[index] - this.prevPositions[index]) * interp;
   }

   public boolean hasAllFuel() {
      return this.hasJetFuel() && this.hasOxidizer();
   }

   public boolean hasJetFuel() {
      return this.tanks[0].getFill() >= 24000;
   }

   public boolean hasOxidizer() {
      return this.tanks[1].getFill() >= 24000;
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
      return new ContainerLaunchpadLambda(player.inventory, this);
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUILaunchpadLambda(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 7, this.yCoord, this.zCoord - 7, this.xCoord + 8, this.yCoord + 30, this.zCoord + 8);
      }

      return this.bb;
   }

   @Override
   public double getUseRange() {
      return 24.0;
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("auto")) {
         this.autolaunch = data.getBoolean("auto");
         this.markChanged();
      }

      if (data.hasKey("launch") && this.canLaunch()) {
         this.countdown = 200;
      }
   }
}
