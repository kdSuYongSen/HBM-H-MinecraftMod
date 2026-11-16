package com.hbm.tileentity.bomb;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import api.hbm.item.IDesignatorItem;
import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.config.GeneralConfig;
import com.hbm.entity.missile.EntityMissileAntiBallistic;
import com.hbm.entity.missile.EntityMissileBaseNT;
import com.hbm.entity.missile.EntityMissileShuttle;
import com.hbm.entity.missile.EntityMissileStealth;
import com.hbm.entity.missile.EntityMissileTier0;
import com.hbm.entity.missile.EntityMissileTier1;
import com.hbm.entity.missile.EntityMissileTier2;
import com.hbm.entity.missile.EntityMissileTier3;
import com.hbm.entity.missile.EntityMissileTier4;
import com.hbm.handler.CompatHandler;
import com.hbm.interfaces.IBomb;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.container.ContainerLaunchPadLarge;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUILaunchPadLarge;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.ItemMissile;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IRadarCommandReceiver;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.TrackerUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import org.apache.logging.log4j.Level;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public abstract class TileEntityLaunchPadBase
   extends TileEntityMachineBase
   implements IEnergyReceiverMK2,
   IFluidStandardReceiverMK2,
   IGUIProvider,
   IRadarCommandReceiver,
   SimpleComponent,
   CompatHandler.OCComponent,
   IFluidCopiable,
   IRORValueProvider,
   IRORInteractive {
   public static final HashMap<RecipesCommon.ComparableStack, Class<? extends EntityMissileBaseNT>> missiles = new HashMap<>();
   public ItemStack toRender;
   public long power;
   public final long maxPower = 100000L;
   public int prevRedstonePower;
   public int redstonePower;
   public Set<BlockPos> activatedBlocks = new HashSet<>(4);
   public int state = 0;
   public static final int STATE_MISSING = 0;
   public static final int STATE_LOADING = 1;
   public static final int STATE_READY = 2;
   public FluidTank[] tanks = new FluidTank[2];
   protected TilePort.PortDef[] cachedPorts;

   public static void registerLaunchables() {
      missiles.put(new RecipesCommon.ComparableStack(ModItems.missile_test), EntityMissileTier0.EntityMissileTest.class);
      missiles.put(new RecipesCommon.ComparableStack(ModItems.missile_micro), EntityMissileTier0.EntityMissileMicro.class);
      missiles.put(new RecipesCommon.ComparableStack(ModItems.missile_schrabidium), EntityMissileTier0.EntityMissileSchrabidium.class);
      missiles.put(new RecipesCommon.ComparableStack(ModItems.missile_bhole), EntityMissileTier0.EntityMissileBHole.class);
      missiles.put(new RecipesCommon.ComparableStack(ModItems.missile_taint), EntityMissileTier0.EntityMissileTaint.class);
      missiles.put(new RecipesCommon.ComparableStack(ModItems.missile_emp), EntityMissileTier0.EntityMissileEMP.class);
      missiles.put(new RecipesCommon.ComparableStack(ModItems.missile_generic), EntityMissileTier1.EntityMissileGeneric.class);
      missiles.put(new RecipesCommon.ComparableStack(ModItems.missile_decoy), EntityMissileTier1.EntityMissileDecoy.class);
      missiles.put(new RecipesCommon.ComparableStack(ModItems.missile_incendiary), EntityMissileTier1.EntityMissileIncendiary.class);
      missiles.put(new RecipesCommon.ComparableStack(ModItems.missile_cluster), EntityMissileTier1.EntityMissileCluster.class);
      missiles.put(new RecipesCommon.ComparableStack(ModItems.missile_buster), EntityMissileTier1.EntityMissileBunkerBuster.class);
      missiles.put(new RecipesCommon.ComparableStack(ModItems.missile_strong), EntityMissileTier2.EntityMissileStrong.class);
      missiles.put(new RecipesCommon.ComparableStack(ModItems.missile_incendiary_strong), EntityMissileTier2.EntityMissileIncendiaryStrong.class);
      missiles.put(new RecipesCommon.ComparableStack(ModItems.missile_cluster_strong), EntityMissileTier2.EntityMissileClusterStrong.class);
      missiles.put(new RecipesCommon.ComparableStack(ModItems.missile_buster_strong), EntityMissileTier2.EntityMissileBusterStrong.class);
      missiles.put(new RecipesCommon.ComparableStack(ModItems.missile_emp_strong), EntityMissileTier2.EntityMissileEMPStrong.class);
      missiles.put(new RecipesCommon.ComparableStack(ModItems.missile_burst), EntityMissileTier3.EntityMissileBurst.class);
      missiles.put(new RecipesCommon.ComparableStack(ModItems.missile_inferno), EntityMissileTier3.EntityMissileInferno.class);
      missiles.put(new RecipesCommon.ComparableStack(ModItems.missile_rain), EntityMissileTier3.EntityMissileRain.class);
      missiles.put(new RecipesCommon.ComparableStack(ModItems.missile_drill), EntityMissileTier3.EntityMissileDrill.class);
      missiles.put(new RecipesCommon.ComparableStack(ModItems.missile_shuttle), EntityMissileShuttle.class);
      missiles.put(new RecipesCommon.ComparableStack(ModItems.missile_nuclear), EntityMissileTier4.EntityMissileNuclear.class);
      missiles.put(new RecipesCommon.ComparableStack(ModItems.missile_nuclear_cluster), EntityMissileTier4.EntityMissileMirv.class);
      missiles.put(new RecipesCommon.ComparableStack(ModItems.missile_volcano), EntityMissileTier4.EntityMissileVolcano.class);
      missiles.put(new RecipesCommon.ComparableStack(ModItems.missile_doomsday), EntityMissileTier4.EntityMissileDoomsday.class);
      missiles.put(new RecipesCommon.ComparableStack(ModItems.missile_stealth), EntityMissileStealth.class);
   }

   public TileEntityLaunchPadBase() {
      super(7);
      this.tanks[0] = new FluidTank(Fluids.NONE, 24000);
      this.tanks[1] = new FluidTank(Fluids.NONE, 24000);
   }

   public abstract TilePort.PortDef[] getPorts();

   @Override
   public String getName() {
      return "container.launchPad";
   }

   @Override
   public boolean canExtractItem(int slot, ItemStack itemStack, int side) {
      return false;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{0};
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      return slot == 0 && this.isMissileValid(stack);
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         if (this.redstonePower > 0 && this.prevRedstonePower <= 0) {
            this.launchFromDesignator();
         }

         this.prevRedstonePower = this.redstonePower;
         this.power = Library.chargeTEFromItems(this.slots, 2, this.power, 100000L);
         this.tanks[0].loadTank(3, 4, this.slots);
         this.tanks[1].loadTank(5, 6, this.slots);
         if (this.isMissileValid() && this.slots[0].getItem() instanceof ItemMissile) {
            ItemMissile missile = (ItemMissile)this.slots[0].getItem();
            this.setFuel(missile);
         }

         this.networkPackNT(250);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeInt(this.state);
      this.tanks[0].serialize(buf);
      this.tanks[1].serialize(buf);
      if (this.slots[0] != null) {
         buf.writeBoolean(true);
         buf.writeInt(Item.getIdFromItem(this.slots[0].getItem()));
         buf.writeShort((short)this.slots[0].getItemDamage());
      } else {
         buf.writeBoolean(false);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.state = buf.readInt();
      this.tanks[0].deserialize(buf);
      this.tanks[1].deserialize(buf);
      if (buf.readBoolean()) {
         this.toRender = new ItemStack(Item.getItemById(buf.readInt()), 1, buf.readShort());
      } else {
         this.toRender = null;
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.tanks[0].readFromNBT(nbt, "t0");
      this.tanks[1].readFromNBT(nbt, "t1");
      this.redstonePower = nbt.getInteger("redstonePower");
      this.prevRedstonePower = nbt.getInteger("prevRedstonePower");
      NBTTagCompound activatedBlocks = nbt.getCompoundTag("activatedBlocks");
      this.activatedBlocks.clear();

      for (int i = 0; i < activatedBlocks.func_150296_c().size() / 3; i++) {
         this.activatedBlocks.add(new BlockPos(activatedBlocks.getInteger("x" + i), activatedBlocks.getInteger("y" + i), activatedBlocks.getInteger("z" + i)));
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      this.tanks[0].writeToNBT(nbt, "t0");
      this.tanks[1].writeToNBT(nbt, "t1");
      nbt.setInteger("redstonePower", this.redstonePower);
      nbt.setInteger("prevRedstonePower", this.prevRedstonePower);
      NBTTagCompound activatedBlocks = new NBTTagCompound();
      int i = 0;

      for (BlockPos p : this.activatedBlocks) {
         activatedBlocks.setInteger("x" + i, p.getX());
         activatedBlocks.setInteger("y" + i, p.getY());
         activatedBlocks.setInteger("z" + i, p.getZ());
         i++;
      }

      nbt.setTag("activatedBlocks", activatedBlocks);
   }

   public void updateRedstonePower(int x, int y, int z) {
      BlockPos pos = new BlockPos(x, y, z);
      boolean powered = this.worldObj.isBlockIndirectlyGettingPowered(x, y, z);
      boolean contained = this.activatedBlocks.contains(pos);
      if (!contained && powered) {
         this.activatedBlocks.add(pos);
         if (this.redstonePower == -1) {
            this.redstonePower = 0;
         }

         this.redstonePower++;
      } else if (contained && !powered) {
         this.activatedBlocks.remove(pos);
         this.redstonePower--;
         if (this.redstonePower == 0) {
            this.redstonePower = -1;
         }
      }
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
      return 100000L;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return this.tanks;
   }

   @Override
   public boolean canConnect(ForgeDirection dir) {
      return dir != ForgeDirection.UP && dir != ForgeDirection.DOWN;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerLaunchPadLarge(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUILaunchPadLarge(player.inventory, this);
   }

   public void setFuel(ItemMissile missile) {
      switch (missile.fuel) {
         case ETHANOL_PEROXIDE:
            this.tanks[0].setTankType(Fluids.ETHANOL);
            this.tanks[1].setTankType(Fluids.PEROXIDE);
            break;
         case KEROSENE_PEROXIDE:
            this.tanks[0].setTankType(Fluids.KEROSENE);
            this.tanks[1].setTankType(Fluids.PEROXIDE);
            break;
         case KEROSENE_LOXY:
            this.tanks[0].setTankType(Fluids.KEROSENE);
            this.tanks[1].setTankType(Fluids.OXYGEN);
            break;
         case JETFUEL_LOXY:
            this.tanks[0].setTankType(Fluids.KEROSENE_REFORM);
            this.tanks[1].setTankType(Fluids.OXYGEN);
      }
   }

   public boolean isMissileValid() {
      return this.slots[0] != null && this.isMissileValid(this.slots[0]);
   }

   public boolean isMissileValid(ItemStack stack) {
      return stack.getItem() instanceof ItemMissile && ((ItemMissile)stack.getItem()).launchable;
   }

   public boolean hasFuel() {
      if (this.power < 75000L) {
         return false;
      } else if (this.slots[0] != null && this.slots[0].getItem() instanceof ItemMissile) {
         ItemMissile missile = (ItemMissile)this.slots[0].getItem();
         return this.tanks[0].getFill() < missile.fuelCap ? false : this.tanks[1].getFill() >= missile.fuelCap;
      } else {
         return false;
      }
   }

   public Entity instantiateMissile(int targetX, int targetZ) {
      if (this.slots[0] == null) {
         return null;
      } else {
         Class<? extends EntityMissileBaseNT> clazz = missiles.get(new RecipesCommon.ComparableStack(this.slots[0]).makeSingular());
         if (clazz != null) {
            try {
               EntityMissileBaseNT missile = clazz.getConstructor(World.class, float.class, float.class, float.class, int.class, int.class)
                  .newInstance(this.worldObj, this.xCoord + 0.5F, this.yCoord + (float)this.getLaunchOffset(), this.zCoord + 0.5F, targetX, targetZ);
               if (GeneralConfig.enableExtendedLogging) {
                  MainRegistry.logger
                     .log(
                        Level.INFO,
                        "[MISSILE] Tried to launch missile at "
                           + this.xCoord
                           + " / "
                           + this.yCoord
                           + " / "
                           + this.zCoord
                           + " to "
                           + this.xCoord
                           + " / "
                           + this.zCoord
                           + "!"
                     );
               }

               missile.getDataWatcher().updateObject(3, (byte)MathHelper.clamp_int(this.getBlockMetadata() - 10, 2, 5));
               return missile;
            } catch (Exception var5) {
            }
         }

         if (this.slots[0].getItem() == ModItems.missile_anti_ballistic) {
            EntityMissileAntiBallistic missile = new EntityMissileAntiBallistic(this.worldObj);
            missile.posX = this.xCoord + 0.5;
            missile.posY = this.yCoord + this.getLaunchOffset();
            missile.posZ = this.zCoord + 0.5;
            return missile;
         } else {
            return null;
         }
      }
   }

   public void finalizeLaunch(Entity missile) {
      this.worldObj.spawnEntityInWorld(missile);
      TrackerUtil.setTrackingRange(this.worldObj, missile, 500);
      this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord, this.zCoord + 0.5, "hbm:weapon.missileTakeOff", 2.0F, 1.0F);
      this.power -= 75000L;
      if (this.slots[0] != null && this.slots[0].getItem() instanceof ItemMissile) {
         ItemMissile item = (ItemMissile)this.slots[0].getItem();
         this.tanks[0].setFill(this.tanks[0].getFill() - item.fuelCap);
         this.tanks[1].setFill(this.tanks[1].getFill() - item.fuelCap);
      }

      this.decrStackSize(0, 1);
   }

   public IBomb.BombReturnCode launchFromDesignator() {
      if (!this.canLaunch()) {
         return IBomb.BombReturnCode.ERROR_MISSING_COMPONENT;
      } else {
         boolean needsDesignator = this.needsDesignator(this.slots[0].getItem());
         int targetX = this.xCoord;
         int targetZ = this.zCoord;
         if (this.slots[1] != null && this.slots[1].getItem() instanceof IDesignatorItem) {
            IDesignatorItem designator = (IDesignatorItem)this.slots[1].getItem();
            if (needsDesignator) {
               if (!designator.isReady(this.worldObj, this.slots[1], this.xCoord, this.yCoord, this.zCoord)) {
                  return IBomb.BombReturnCode.ERROR_MISSING_COMPONENT;
               }

               Vec3 coords = designator.getCoords(this.worldObj, this.slots[1], this.xCoord, this.yCoord, this.zCoord);
               targetX = (int)Math.floor(coords.xCoord);
               targetZ = (int)Math.floor(coords.zCoord);
            }
         } else if (needsDesignator) {
            return IBomb.BombReturnCode.ERROR_MISSING_COMPONENT;
         }

         return this.launchToCoordinate(targetX, targetZ);
      }
   }

   public IBomb.BombReturnCode launchToEntity(Entity entity) {
      if (!this.canLaunch()) {
         return IBomb.BombReturnCode.ERROR_MISSING_COMPONENT;
      } else {
         Entity e = this.instantiateMissile((int)Math.floor(entity.posX), (int)Math.floor(entity.posZ));
         if (e != null) {
            if (e instanceof EntityMissileAntiBallistic) {
               EntityMissileAntiBallistic abm = (EntityMissileAntiBallistic)e;
               abm.tracking = entity;
            }

            this.finalizeLaunch(e);
            return IBomb.BombReturnCode.LAUNCHED;
         } else {
            return IBomb.BombReturnCode.ERROR_MISSING_COMPONENT;
         }
      }
   }

   public IBomb.BombReturnCode launchToCoordinate(int targetX, int targetZ) {
      if (!this.canLaunch()) {
         return IBomb.BombReturnCode.ERROR_MISSING_COMPONENT;
      } else {
         Entity e = this.instantiateMissile(targetX, targetZ);
         if (e != null) {
            this.finalizeLaunch(e);
            return IBomb.BombReturnCode.LAUNCHED;
         } else {
            return IBomb.BombReturnCode.ERROR_MISSING_COMPONENT;
         }
      }
   }

   @Override
   public boolean sendCommandPosition(int x, int y, int z) {
      return this.launchToCoordinate(x, z) == IBomb.BombReturnCode.LAUNCHED;
   }

   @Override
   public boolean sendCommandEntity(Entity target) {
      return this.launchToEntity(target) == IBomb.BombReturnCode.LAUNCHED;
   }

   public boolean needsDesignator(Item item) {
      return item != ModItems.missile_anti_ballistic;
   }

   public boolean canLaunch() {
      return this.isMissileValid() && this.hasFuel() && this.isReadyForLaunch();
   }

   public int getFuelState() {
      return this.getGaugeState(0);
   }

   public int getOxidizerState() {
      return this.getGaugeState(1);
   }

   public int getGaugeState(int tank) {
      if (this.slots[0] == null) {
         return 0;
      } else if (this.slots[0].getItem() instanceof ItemMissile) {
         ItemMissile missile = (ItemMissile)this.slots[0].getItem();
         ItemMissile.MissileFuel fuel = missile.fuel;
         if (fuel == ItemMissile.MissileFuel.SOLID) {
            return 0;
         } else {
            return this.tanks[tank].getFill() >= missile.fuelCap ? 1 : -1;
         }
      } else {
         return 0;
      }
   }

   public abstract boolean isReadyForLaunch();

   public abstract double getLaunchOffset();

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:state", "VAL:power", "VAL:fuel", "VAL:oxidizer", "VAL:canlaunch", "FUN:launch", "FUN:launch!entity", "FUN:launch!x:z"};
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:state".equals(name)) {
         return "" + this.state;
      } else if ("VAL:power".equals(name)) {
         return "" + this.power;
      } else if ("VAL:fuel".equals(name)) {
         return "" + this.tanks[0].getFill();
      } else if ("VAL:oxidizer".equals(name)) {
         return "" + this.tanks[1].getFill();
      } else if ("VAL:canlaunch".equals(name)) {
         return this.canLaunch() ? "1" : "0";
      } else {
         return null;
      }
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:launch".equals(name)) {
         switch (params.length) {
            case 0:
               this.launchFromDesignator();
               return null;
            case 1:
               Entity entity = this.worldObj.getEntityByID(IRORInteractive.parseInt(params[0]));
               if (entity != null && entity.isEntityAlive()) {
                  this.launchToEntity(entity);
               }

               return null;
            case 2:
               this.launchToCoordinate(IRORInteractive.parseInt(params[0]), IRORInteractive.parseInt(params[1]));
               return null;
         }
      }

      return null;
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_launch_pad";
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
   public Object[] getFluid(Context context, Arguments args) {
      return new Object[]{
         this.tanks[0].getFill(),
         this.tanks[0].getMaxFill(),
         this.tanks[0].getTankType().getUnlocalizedName(),
         this.tanks[1].getFill(),
         this.tanks[1].getMaxFill(),
         this.tanks[1].getTankType().getUnlocalizedName()
      };
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] canLaunch(Context context, Arguments args) {
      return new Object[]{this.canLaunch()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getTier(Context context, Arguments args) {
      if (!this.isMissileValid()) {
         return new Object[0];
      } else {
         ItemMissile missile = (ItemMissile)this.slots[0].getItem();
         if (missile.tier == ItemMissile.MissileTier.TIER0) {
            return new Object[]{0};
         } else if (missile.tier == ItemMissile.MissileTier.TIER1) {
            return new Object[]{1};
         } else if (missile.tier == ItemMissile.MissileTier.TIER2) {
            return new Object[]{2};
         } else if (missile.tier == ItemMissile.MissileTier.TIER3) {
            return new Object[]{3};
         } else {
            return missile.tier == ItemMissile.MissileTier.TIER4 ? new Object[]{4} : new Object[]{5};
         }
      }
   }

   @Callback
   @Method(
      modid = "OpenComputers"
   )
   public Object[] launch(Context context, Arguments args) {
      return this.canLaunch() ? new Object[]{this.sendCommandPosition(args.checkInteger(0), -1, args.checkInteger(1))} : new Object[]{false};
   }

   @Callback
   @Method(
      modid = "OpenComputers"
   )
   public Object[] launchEntity(Context context, Arguments args) {
      Entity entity = this.worldObj.getEntityByID(args.checkInteger(0));
      return this.canLaunch() && entity != null && entity.isEntityAlive() ? new Object[]{this.sendCommandEntity(entity)} : new Object[]{false};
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
   public String[] methods() {
      return new String[]{"getEnergyInfo", "getFluid", "canLaunch", "getTier", "launch", "launchEntity", "getPos"};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public Object[] invoke(String method, Context context, Arguments args) throws Exception {
      switch (method) {
         case "getEnergyInfo":
            return this.getEnergyInfo(context, args);
         case "getFluid":
            return this.getFluid(context, args);
         case "canLaunch":
            return this.canLaunch(context, args);
         case "getTier":
            return this.getTier(context, args);
         case "launch":
            return this.launch(context, args);
         case "launchEntity":
            return this.launchEntity(context, args);
         case "getPos":
            return this.getPos(context, args);
         default:
            throw new NoSuchMethodException();
      }
   }

   @Override
   public int[] getFluidIDToCopy() {
      return new int[]{this.tanks[0].getTankType().getID(), this.tanks[1].getTankType().getID()};
   }

   @Override
   public FluidTank getTankToPaste() {
      return null;
   }
}
