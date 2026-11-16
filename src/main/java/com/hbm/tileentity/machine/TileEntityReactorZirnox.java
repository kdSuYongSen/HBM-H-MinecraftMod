package com.hbm.tileentity.machine;

import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import api.hbm.tile.IInfoProviderEC;
import com.hbm.blocks.ModBlocks;
import com.hbm.config.MobConfig;
import com.hbm.entity.projectile.EntityZirnoxDebris;
import com.hbm.explosion.ExplosionNukeGeneric;
import com.hbm.handler.CompatHandler;
import com.hbm.handler.MultiblockHandlerXR;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.container.ContainerReactorZirnox;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIReactorZirnox;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemZirnoxRod;
import com.hbm.main.MainRegistry;
import com.hbm.saveddata.satellites.SatelliteRayScan;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.EnumUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityReactorZirnox
   extends TileEntityMachineBase
   implements IControlReceiver,
   IFluidStandardTransceiverMK2,
   SimpleComponent,
   IGUIProvider,
   IInfoProviderEC,
   CompatHandler.OCComponent,
   IRORValueProvider,
   IRORInteractive {
   public int heat;
   public static final int maxHeat = 100000;
   public boolean redstonePowered = false;
   public int pressure;
   public static final int maxPressure = 100000;
   public boolean isOn = false;
   public FluidTank steam;
   public FluidTank carbonDioxide;
   public FluidTank water;
   protected int output;
   private int rorSlot = 0;
   private static final int[] slots_io = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23};
   public static final HashMap<RecipesCommon.ComparableStack, ItemStack> fuelMap = new HashMap<>();
   protected TilePort.PortDef[] cachedPorts;

   public TileEntityReactorZirnox() {
      super(28);
      this.steam = new FluidTank(Fluids.SUPERHOTSTEAM, 8000);
      this.carbonDioxide = new FluidTank(Fluids.CARBONDIOXIDE, 16000);
      this.water = new FluidTank(Fluids.WATER, 32000);
   }

   public void setRedstonePowered(boolean powered) {
      if (!powered && this.redstonePowered) {
         this.isOn = false;
      }

      this.redstonePowered = powered;
   }

   @Override
   public String getName() {
      return "container.zirnox";
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return slots_io;
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack stack) {
      return i < 24 && stack.getItem() instanceof ItemZirnoxRod;
   }

   @Override
   public boolean canExtractItem(int i, ItemStack stack, int j) {
      return i < 24 && !(stack.getItem() instanceof ItemZirnoxRod);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.heat = nbt.getInteger("heat");
      this.pressure = nbt.getInteger("pressure");
      this.isOn = nbt.getBoolean("isOn");
      this.steam.readFromNBT(nbt, "steam");
      this.carbonDioxide.readFromNBT(nbt, "carbondioxide");
      this.water.readFromNBT(nbt, "water");
      this.redstonePowered = nbt.getBoolean("redstonePowered");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("heat", this.heat);
      nbt.setInteger("pressure", this.pressure);
      nbt.setBoolean("isOn", this.isOn);
      this.steam.writeToNBT(nbt, "steam");
      this.carbonDioxide.writeToNBT(nbt, "carbondioxide");
      this.water.writeToNBT(nbt, "water");
      nbt.setBoolean("redstonePowered", this.redstonePowered);
   }

   public int getGaugeScaled(int i, int type) {
      switch (type) {
         case 0:
            return this.steam.getFill() * i / this.steam.getMaxFill();
         case 1:
            return this.carbonDioxide.getFill() * i / this.carbonDioxide.getMaxFill();
         case 2:
            return this.water.getFill() * i / this.water.getMaxFill();
         case 3:
            return this.heat * i / 100000;
         case 4:
            return this.pressure * i / 100000;
         default:
            return 1;
      }
   }

   private int[] getNeighbouringSlots(int id) {
      switch (id) {
         case 0:
            return new int[]{1, 7};
         case 1:
            return new int[]{0, 2, 8};
         case 2:
            return new int[]{1, 9};
         case 3:
            return new int[]{4, 10};
         case 4:
            return new int[]{3, 5, 11};
         case 5:
            return new int[]{4, 6, 12};
         case 6:
            return new int[]{5, 13};
         case 7:
            return new int[]{0, 8, 14};
         case 8:
            return new int[]{1, 7, 9, 15};
         case 9:
            return new int[]{2, 8, 16};
         case 10:
            return new int[]{3, 11, 17};
         case 11:
            return new int[]{4, 10, 12, 18};
         case 12:
            return new int[]{5, 11, 13, 19};
         case 13:
            return new int[]{6, 12, 20};
         case 14:
            return new int[]{7, 15, 21};
         case 15:
            return new int[]{8, 14, 16, 22};
         case 16:
            return new int[]{9, 15, 23};
         case 17:
            return new int[]{10, 18};
         case 18:
            return new int[]{11, 17, 19};
         case 19:
            return new int[]{12, 18, 20};
         case 20:
            return new int[]{13, 19};
         case 21:
            return new int[]{14, 22};
         case 22:
            return new int[]{15, 21, 23};
         case 23:
            return new int[]{16, 22};
         default:
            return null;
      }
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + rot.offsetX * 2, this.yCoord + 1, this.zCoord + rot.offsetZ * 2, rot),
            TilePort.PortDef.make(this.xCoord + rot.offsetX * 2, this.yCoord + 3, this.zCoord + rot.offsetZ * 2, rot),
            TilePort.PortDef.make(this.xCoord - rot.offsetX * 2, this.yCoord + 1, this.zCoord - rot.offsetZ * 2, rot.getOpposite()),
            TilePort.PortDef.make(this.xCoord - rot.offsetX * 2, this.yCoord + 3, this.zCoord - rot.offsetZ * 2, rot.getOpposite())
         };
      }

      return this.cachedPorts;
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.checkTilt(TileEntityLoadedBase.TiltType.CONFIG, true);
         this.setupFluidPorts(this.getPorts());
         this.updatePortFIFO();
         if (this.redstonePowered) {
            this.isOn = true;
         }

         this.output = 0;
         this.carbonDioxide.loadTank(24, 26, this.slots);
         this.water.loadTank(25, 27, this.slots);
         if (this.isOn) {
            for (int i = 0; i < 24; i++) {
               if (this.slots[i] != null) {
                  if (this.slots[i].getItem() instanceof ItemZirnoxRod) {
                     this.decay(i);
                  } else if (this.slots[i].getItem() == ModItems.meteorite_sword_bred) {
                     this.slots[i] = new ItemStack(ModItems.meteorite_sword_irradiated);
                  }
               }
            }
         }

         this.pressure = this.carbonDioxide.getFill() * 2 + (int)(this.heat * ((float)this.carbonDioxide.getFill() / this.carbonDioxide.getMaxFill()));
         if (this.heat > 0 && this.heat < 100000) {
            if (this.water.getFill() > 0 && this.carbonDioxide.getFill() > 0 && this.steam.getFill() < this.steam.getMaxFill()) {
               this.generateSteam();
               this.heat = this.heat - (int)((float)this.heat * this.pressure / 1000000.0F);
            } else {
               this.heat -= 10;
            }

            if (this.worldObj.getTotalWorldTime() % 100L == 0L) {
               SatelliteRayScan.reportEvent(this.worldObj, this.xCoord, this.yCoord, this.zCoord, "NEUTRON_EMISSION", 200);
            }
         }

         this.checkIfMeltdown();
         this.networkPackNT(150);
      }
   }

   @Override
   public long getProviderSpeed(FluidType type, int pressure) {
      return this.tilted ? 0L : 1000000L;
   }

   @Override
   public long getReceiverSpeed(FluidType type, int pressure) {
      return this.tilted ? 0L : 1000000L;
   }

   @Override
   public int getFloorCount() {
      return 9;
   }

   @Override
   public BlockPos getFloorPosFromIndex(int index) {
      return this.standardFloor5x5(index);
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeInt(this.heat);
      buf.writeInt(this.pressure);
      buf.writeBoolean(this.isOn);
      buf.writeBoolean(this.redstonePowered);
      this.steam.serialize(buf);
      this.carbonDioxide.serialize(buf);
      this.water.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.heat = buf.readInt();
      this.pressure = buf.readInt();
      this.isOn = buf.readBoolean();
      this.redstonePowered = buf.readBoolean();
      this.steam.deserialize(buf);
      this.carbonDioxide.deserialize(buf);
      this.water.deserialize(buf);
   }

   private void generateSteam() {
      if (this.heat > 10256) {
         float mult = 7.5F;
         int cycle = (int)((this.heat - 10256.0F) / 100000.0F * Math.min(this.carbonDioxide.getFill() / 14000.0F, 1.0F) * 25.0F * mult);
         this.output = cycle;
         this.water.setFill(this.water.getFill() - cycle);
         this.steam.setFill(this.steam.getFill() + cycle);
         if (this.water.getFill() < 0) {
            this.water.setFill(0);
         }

         if (this.steam.getFill() > this.steam.getMaxFill()) {
            this.steam.setFill(this.steam.getMaxFill());
         }
      }
   }

   private boolean hasFuelRod(int id) {
      if (this.slots[id] != null && this.slots[id].getItem() instanceof ItemZirnoxRod) {
         ItemZirnoxRod.EnumZirnoxType num = EnumUtil.grabEnumSafely(ItemZirnoxRod.EnumZirnoxType.class, this.slots[id].getItemDamage());
         return !num.breeding;
      } else {
         return false;
      }
   }

   private int getNeighbourCount(int id) {
      int[] neighbours = this.getNeighbouringSlots(id);
      if (neighbours == null) {
         return 0;
      } else {
         int count = 0;

         for (int i = 0; i < neighbours.length; i++) {
            if (this.hasFuelRod(neighbours[i])) {
               count++;
            }
         }

         return count;
      }
   }

   private void decay(int id) {
      int decay = this.getNeighbourCount(id);
      ItemZirnoxRod.EnumZirnoxType num = EnumUtil.grabEnumSafely(ItemZirnoxRod.EnumZirnoxType.class, this.slots[id].getItemDamage());
      if (!num.breeding) {
         decay++;
      }

      for (int i = 0; i < decay; i++) {
         this.heat = this.heat + num.heat;
         ItemZirnoxRod.incrementLifeTime(this.slots[id]);
         if (ItemZirnoxRod.getLifeTime(this.slots[id]) > num.maxLife) {
            this.slots[id] = fuelMap.get(new RecipesCommon.ComparableStack(this.getStackInSlot(id))).copy();
            break;
         }
      }
   }

   private void checkIfMeltdown() {
      if (this.pressure > 100000 || this.heat > 100000) {
         this.meltdown();
      }
   }

   private void spawnDebris(EntityZirnoxDebris.DebrisType type) {
      EntityZirnoxDebris debris = new EntityZirnoxDebris(this.worldObj, this.xCoord + 0.5, this.yCoord + 4.0, this.zCoord + 0.5, type);
      debris.motionX = this.worldObj.rand.nextGaussian() * 0.75;
      debris.motionZ = this.worldObj.rand.nextGaussian() * 0.75;
      debris.motionY = 0.01 + this.worldObj.rand.nextDouble() * 1.25;
      if (type == EntityZirnoxDebris.DebrisType.CONCRETE) {
         debris.motionX *= 0.25;
         debris.motionY = debris.motionY + this.worldObj.rand.nextDouble();
         debris.motionZ *= 0.25;
      }

      if (type == EntityZirnoxDebris.DebrisType.EXCHANGER) {
         debris.motionX += 0.5;
         debris.motionY *= 0.1;
         debris.motionZ += 0.5;
      }

      this.worldObj.spawnEntityInWorld(debris);
   }

   private void zirnoxDebris() {
      for (int i = 0; i < 2; i++) {
         this.spawnDebris(EntityZirnoxDebris.DebrisType.EXCHANGER);
      }

      for (int i = 0; i < 20; i++) {
         this.spawnDebris(EntityZirnoxDebris.DebrisType.CONCRETE);
         this.spawnDebris(EntityZirnoxDebris.DebrisType.BLANK);
      }

      for (int i = 0; i < 10; i++) {
         this.spawnDebris(EntityZirnoxDebris.DebrisType.ELEMENT);
         this.spawnDebris(EntityZirnoxDebris.DebrisType.GRAPHITE);
         this.spawnDebris(EntityZirnoxDebris.DebrisType.SHRAPNEL);
      }
   }

   private void meltdown() {
      for (int i = 0; i < this.slots.length; i++) {
         this.slots[i] = null;
      }

      int[] dimensions = new int[]{1, 0, 2, 2, 2, 2};
      this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, ModBlocks.zirnox_destroyed, this.getBlockMetadata(), 3);
      MultiblockHandlerXR.fillSpace(
         this.worldObj,
         this.xCoord,
         this.yCoord,
         this.zCoord,
         dimensions,
         ModBlocks.zirnox_destroyed,
         ForgeDirection.getOrientation(this.getBlockMetadata() - 10)
      );
      this.worldObj.playSoundEffect(this.xCoord, this.yCoord + 2, this.zCoord, "hbm:block.rbmk_explosion", 10.0F, 1.0F);
      this.worldObj.createExplosion(null, this.xCoord, this.yCoord + 3, this.zCoord, 12.0F, true);
      this.zirnoxDebris();
      ExplosionNukeGeneric.waste(this.worldObj, this.xCoord, this.yCoord, this.zCoord, 35);
      List<EntityPlayer> players = this.worldObj
         .getEntitiesWithinAABB(
            EntityPlayer.class,
            AxisAlignedBB.getBoundingBox(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5)
               .expand(100.0, 100.0, 100.0)
         );

      for (EntityPlayer player : players) {
         player.triggerAchievement(MainRegistry.achZIRNOXBoom);
      }

      if (MobConfig.enableElementals) {
         for (EntityPlayer player : players) {
            player.getEntityData().getCompoundTag("PlayerPersisted").setBoolean("radMark", true);
         }
      }
   }

   public List<FluidTank> getTanks() {
      List<FluidTank> list = new ArrayList<>();
      list.add(this.steam);
      list.add(this.carbonDioxide);
      list.add(this.water);
      return list;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return AxisAlignedBB.getBoundingBox(this.xCoord - 2, this.yCoord, this.zCoord - 2, this.xCoord + 3, this.yCoord + 5, this.zCoord + 3);
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return Vec3.createVectorHelper(this.xCoord - player.posX, this.yCoord - player.posY, this.zCoord - player.posZ).lengthVector() < 20.0;
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("control") && !this.redstonePowered) {
         this.isOn = !this.isOn;
      }

      if (data.hasKey("vent")) {
         int fill = this.carbonDioxide.getFill();
         this.carbonDioxide.setFill(fill - 1000);
         if (this.carbonDioxide.getFill() < 0) {
            this.carbonDioxide.setFill(0);
         }
      }

      this.markDirty();
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.steam};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.water, this.carbonDioxide};
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.water, this.steam, this.carbonDioxide};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "zirnox_reactor";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getTemp(Context context, Arguments args) {
      return new Object[]{Math.round(this.heat * 1.0E-5 * 780.0 + 20.0)};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getPressure(Context context, Arguments args) {
      return new Object[]{Math.round(this.pressure * 1.0E-5 * 30.0)};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getWater(Context context, Arguments args) {
      return new Object[]{this.water.getFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getSteam(Context context, Arguments args) {
      return new Object[]{this.steam.getFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getCarbonDioxide(Context context, Arguments args) {
      return new Object[]{this.carbonDioxide.getFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] ventCarbonDioxide(Context context, Arguments args) {
      int ventAmount = MathHelper.clamp_int(args.optInteger(0, 1000), 0, this.carbonDioxide.getMaxFill());
      int fill = this.carbonDioxide.getFill();
      this.carbonDioxide.setFill(Math.max(fill - ventAmount, 0));
      return new Object[0];
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getFuel(Context context, Arguments args) {
      int i = args.checkInteger(0);
      if (i >= 0 && i < 24 && this.hasFuelRod(i)) {
         ItemZirnoxRod.EnumZirnoxType num = EnumUtil.grabEnumSafely(ItemZirnoxRod.EnumZirnoxType.class, this.slots[i].getItemDamage());
         return new Object[]{num.name(), ItemZirnoxRod.getLifeTime(this.slots[i]), num.maxLife};
      } else {
         return new Object[]{"", 0, 0};
      }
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
   public Object[] getInfo(Context context, Arguments args) {
      return new Object[]{
         Math.round(this.heat * 1.0E-5 * 780.0 + 20.0),
         Math.round(this.pressure * 1.0E-5 * 30.0),
         this.water.getFill(),
         this.steam.getFill(),
         this.carbonDioxide.getFill(),
         this.isOn
      };
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String[] methods() {
      return new String[]{
         "getTemp", "getPressure", "getWater", "getSteam", "getCarbonDioxide", "ventCarbonDioxide", "getFuel", "isActive", "setActive", "getInfo"
      };
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public Object[] invoke(String method, Context context, Arguments args) throws Exception {
      switch (method) {
         case "getTemp":
            return this.getTemp(context, args);
         case "getPressure":
            return this.getPressure(context, args);
         case "getWater":
            return this.getWater(context, args);
         case "getSteam":
            return this.getSteam(context, args);
         case "getCarbonDioxide":
            return this.getCarbonDioxide(context, args);
         case "ventCarbonDioxide":
            return this.ventCarbonDioxide(context, args);
         case "getFuel":
            return this.getFuel(context, args);
         case "isActive":
            return this.isActive(context, args);
         case "setActive":
            return this.setActive(context, args);
         case "getInfo":
            return this.getInfo(context, args);
         default:
            throw new NoSuchMethodException();
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerReactorZirnox(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIReactorZirnox(player.inventory, this);
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setDouble("heat", Math.round(this.heat * 1.0E-5 * 780.0 + 20.0));
      data.setDouble("maxHeat", Math.round(800.0));
      data.setLong("bar", Math.round(this.pressure * 1.0E-5 * 30.0));
      data.setDouble("consumption", this.output);
      data.setDouble("outputmb", this.output);
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{
         "VAL:heat",
         "VAL:pressure",
         "VAL:water",
         "VAL:steam",
         "VAL:co2",
         "VAL:state",
         "VAL:slottype",
         "VAL:slotdep",
         "VAL:slotmaxdep",
         "FUN:setslot!id (0 to 23)",
         "FUN:setstate!active (0 or 1)",
         "FUN:ventco2"
      };
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:heat".equals(name)) {
         return "" + (int)Math.round(this.heat * 1.0E-5 * 780.0 + 20.0);
      } else if ("VAL:pressure".equals(name)) {
         return "" + (int)Math.round(this.pressure * 1.0E-5 * 30.0);
      } else if ("VAL:water".equals(name)) {
         return "" + this.water.getFill();
      } else if ("VAL:steam".equals(name)) {
         return "" + this.steam.getFill();
      } else if ("VAL:co2".equals(name)) {
         return "" + this.carbonDioxide.getFill();
      } else if ("VAL:state".equals(name)) {
         return "" + (this.isOn ? 1 : 0);
      } else if ("VAL:slottype".equals(name)) {
         if (this.hasFuelRod(this.rorSlot)) {
            ItemZirnoxRod.EnumZirnoxType num = EnumUtil.grabEnumSafely(ItemZirnoxRod.EnumZirnoxType.class, this.slots[this.rorSlot].getItemDamage());
            return num.name();
         } else {
            return "";
         }
      } else if ("VAL:slotmaxdep".equals(name) && this.hasFuelRod(this.rorSlot)) {
         ItemZirnoxRod.EnumZirnoxType num = EnumUtil.grabEnumSafely(ItemZirnoxRod.EnumZirnoxType.class, this.slots[this.rorSlot].getItemDamage());
         return "" + num.maxLife;
      } else {
         return "VAL:slotdep".equals(name) && this.hasFuelRod(this.rorSlot) ? "" + ItemZirnoxRod.getLifeTime(this.slots[this.rorSlot]) : null;
      }
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:setslot".equals(name) && params.length > 0) {
         if (this.redstonePowered) {
            return null;
         } else {
            try {
               int val = Integer.parseInt(params[0]);
               if (val >= 0 && val < 24) {
                  this.rorSlot = val;
               }
            } catch (NumberFormatException var4) {
            }

            return null;
         }
      } else if ("FUN:setstate".equals(name) && params.length > 0) {
         if (this.redstonePowered) {
            return null;
         } else {
            try {
               int val = Integer.parseInt(params[0]);
               this.isOn = val == 1;
               this.markDirty();
            } catch (NumberFormatException var5) {
            }

            return null;
         }
      } else if ("FUN:ventco2".equals(name)) {
         int fill = this.carbonDioxide.getFill();
         this.carbonDioxide.setFill(Math.max(fill - 1000, 0));
         this.markDirty();
         return null;
      } else {
         return null;
      }
   }

   static {
      fuelMap.put(
         new RecipesCommon.ComparableStack(ModItems.rod_zirnox, 1, ItemZirnoxRod.EnumZirnoxType.NATURAL_URANIUM_FUEL.ordinal()),
         new ItemStack(ModItems.rod_zirnox_natural_uranium_fuel_depleted)
      );
      fuelMap.put(
         new RecipesCommon.ComparableStack(ModItems.rod_zirnox, 1, ItemZirnoxRod.EnumZirnoxType.URANIUM_FUEL.ordinal()),
         new ItemStack(ModItems.rod_zirnox_uranium_fuel_depleted)
      );
      fuelMap.put(
         new RecipesCommon.ComparableStack(ModItems.rod_zirnox, 1, ItemZirnoxRod.EnumZirnoxType.TH232.ordinal()),
         new ItemStack(ModItems.rod_zirnox, 1, ItemZirnoxRod.EnumZirnoxType.THORIUM_FUEL.ordinal())
      );
      fuelMap.put(
         new RecipesCommon.ComparableStack(ModItems.rod_zirnox, 1, ItemZirnoxRod.EnumZirnoxType.THORIUM_FUEL.ordinal()),
         new ItemStack(ModItems.rod_zirnox_thorium_fuel_depleted)
      );
      fuelMap.put(
         new RecipesCommon.ComparableStack(ModItems.rod_zirnox, 1, ItemZirnoxRod.EnumZirnoxType.MOX_FUEL.ordinal()),
         new ItemStack(ModItems.rod_zirnox_mox_fuel_depleted)
      );
      fuelMap.put(
         new RecipesCommon.ComparableStack(ModItems.rod_zirnox, 1, ItemZirnoxRod.EnumZirnoxType.PLUTONIUM_FUEL.ordinal()),
         new ItemStack(ModItems.rod_zirnox_plutonium_fuel_depleted)
      );
      fuelMap.put(
         new RecipesCommon.ComparableStack(ModItems.rod_zirnox, 1, ItemZirnoxRod.EnumZirnoxType.U233_FUEL.ordinal()),
         new ItemStack(ModItems.rod_zirnox_u233_fuel_depleted)
      );
      fuelMap.put(
         new RecipesCommon.ComparableStack(ModItems.rod_zirnox, 1, ItemZirnoxRod.EnumZirnoxType.U235_FUEL.ordinal()),
         new ItemStack(ModItems.rod_zirnox_u235_fuel_depleted)
      );
      fuelMap.put(
         new RecipesCommon.ComparableStack(ModItems.rod_zirnox, 1, ItemZirnoxRod.EnumZirnoxType.LES_FUEL.ordinal()),
         new ItemStack(ModItems.rod_zirnox_les_fuel_depleted)
      );
      fuelMap.put(
         new RecipesCommon.ComparableStack(ModItems.rod_zirnox, 1, ItemZirnoxRod.EnumZirnoxType.LITHIUM.ordinal()), new ItemStack(ModItems.rod_zirnox_tritium)
      );
      fuelMap.put(
         new RecipesCommon.ComparableStack(ModItems.rod_zirnox, 1, ItemZirnoxRod.EnumZirnoxType.ZFB_MOX.ordinal()),
         new ItemStack(ModItems.rod_zirnox_zfb_mox_depleted)
      );
   }
}
