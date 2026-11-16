package com.hbm.tileentity.machine.oil;

import api.hbm.energymk2.IEnergyProviderMK2;
import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import api.hbm.tile.IInfoProviderEC;
import com.hbm.blocks.ModBlocks;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.container.ContainerMachineGasFlare;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Flammable;
import com.hbm.inventory.fluid.trait.FluidTrait;
import com.hbm.inventory.fluid.trait.FluidTraitSimple;
import com.hbm.inventory.gui.GUIMachineGasFlare;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.ParticleUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class TileEntityMachineGasFlare
   extends TileEntityMachineBase
   implements IEnergyProviderMK2,
   IFluidStandardReceiverMK2,
   IControlReceiver,
   IGUIProvider,
   IUpgradeInfoProvider,
   IInfoProviderEC,
   IFluidCopiable,
   IRORInteractive,
   IRORValueProvider {
   public long power;
   public static final long maxPower = 100000L;
   public FluidTank tank;
   public boolean isOn = false;
   public boolean doesBurn = false;
   protected int fluidUsed = 0;
   protected int output = 0;
   public UpgradeManagerNT upgradeManager = new UpgradeManagerNT();
   protected TilePort.PortDef[] cachedPorts;

   public TileEntityMachineGasFlare() {
      super(6);
      this.tank = new FluidTank(Fluids.GAS, 64000);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.flare(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.gasFlare";
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("powerTime");
      this.tank.readFromNBT(nbt, "gas");
      this.isOn = nbt.getBoolean("isOn");
      this.doesBurn = nbt.getBoolean("doesBurn");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("powerTime", this.power);
      this.tank.writeToNBT(nbt, "gas");
      nbt.setBoolean("isOn", this.isOn);
      nbt.setBoolean("doesBurn", this.doesBurn);
   }

   public long getPowerScaled(long i) {
      return this.power * i / 100000L;
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return player.getDistanceSq(this.xCoord, this.yCoord, this.zCoord) <= 256.0;
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("valve")) {
         this.isOn = !this.isOn;
      }

      if (data.hasKey("dial")) {
         this.doesBurn = !this.doesBurn;
      }

      this.worldObj.markTileEntityChunkModified(this.xCoord, this.yCoord, this.zCoord, this);
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPOFIFO();
         this.checkTilt(TileEntityLoadedBase.TiltType.CONFIG, false);
         this.fluidUsed = 0;
         this.output = 0;
         this.tank.setType(3, this.slots);
         this.tank.loadTank(1, 2, this.slots);
         int maxVent = 50;
         int maxBurn = 10;
         if (this.isOn && this.tank.getFill() > 0 && !this.tilted) {
            this.upgradeManager.checkSlots(this, this.slots, 4, 5);
            int burn = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED);
            int yield = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.EFFECT);
            maxVent += maxVent * burn;
            maxBurn += maxBurn * burn;
            if (this.doesBurn && this.tank.getTankType().hasTrait(FT_Flammable.class)) {
               if (this.tank.getTankType().hasTrait(FT_Flammable.class)) {
                  int eject = Math.min(maxBurn, this.tank.getFill());
                  this.fluidUsed = eject;
                  this.tank.setFill(this.tank.getFill() - eject);
                  int penalty = 5;
                  if (!this.tank.getTankType().hasTrait(FluidTraitSimple.FT_Gaseous.class)
                     && !this.tank.getTankType().hasTrait(FluidTraitSimple.FT_Gaseous_ART.class)) {
                     penalty = 10;
                  }

                  long powerProd = this.tank.getTankType().getTrait(FT_Flammable.class).getHeatEnergy() * eject / 1000L;
                  powerProd /= penalty;
                  powerProd += powerProd * yield / 3L;
                  this.output = (int)powerProd;
                  this.power += powerProd;
                  if (this.power > 100000L) {
                     this.power = 100000L;
                  }

                  ParticleUtil.spawnGasFlame(
                     this.worldObj,
                     this.xCoord + 0.5F,
                     this.yCoord + 11.75F,
                     this.zCoord + 0.5F,
                     this.worldObj.rand.nextGaussian() * 0.15,
                     0.2,
                     this.worldObj.rand.nextGaussian() * 0.15
                  );

                  for (Entity e : this.worldObj
                     .getEntitiesWithinAABB(
                        Entity.class,
                        AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord + 12, this.zCoord - 2, this.xCoord + 2, this.yCoord + 17, this.zCoord + 2)
                     )) {
                     e.setFire(5);
                     e.attackEntityFrom(DamageSource.onFire, 5.0F);
                  }

                  if (this.worldObj.getTotalWorldTime() % 3L == 0L) {
                     this.worldObj.playSoundEffect(this.xCoord, this.yCoord + 11, this.zCoord, "hbm:weapon.flamethrowerShoot", this.getVolume(1.5F), 0.75F);
                  }

                  if (this.worldObj.getTotalWorldTime() % 5L == 0L && eject > 0) {
                     FluidTrait.onRelease(
                        this.worldObj, this.xCoord, this.yCoord, this.zCoord, this.tank.getTankType(), this.tank, FluidTrait.FluidReleaseType.BURN, eject * 5
                     );
                  }
               }
            } else if (this.tank.getTankType().hasTrait(FluidTraitSimple.FT_Gaseous.class)
               || this.tank.getTankType().hasTrait(FluidTraitSimple.FT_Gaseous_ART.class)) {
               int ejectx = Math.min(maxVent, this.tank.getFill());
               this.fluidUsed = ejectx;
               this.tank.setFill(this.tank.getFill() - ejectx);
               this.tank.getTankType().onFluidRelease(this, this.tank, ejectx);
               if (this.worldObj.getTotalWorldTime() % 7L == 0L) {
                  this.worldObj.playSoundEffect(this.xCoord, this.yCoord + 11, this.zCoord, "random.fizz", this.getVolume(1.5F), 0.5F);
               }

               if (this.worldObj.getTotalWorldTime() % 5L == 0L && ejectx > 0) {
                  FluidTrait.onRelease(
                     this.worldObj, this.xCoord, this.yCoord, this.zCoord, this.tank.getTankType(), this.tank, FluidTrait.FluidReleaseType.SPILL, ejectx * 5
                  );
               }
            }
         }

         this.power = Library.chargeItemsFromTE(this.slots, 0, this.power, 100000L);
         this.networkPackNT(50);
      } else if (this.isOn && this.tank.getFill() > 0) {
         if ((!this.doesBurn || !this.tank.getTankType().hasTrait(FT_Flammable.class))
            && (this.tank.getTankType().hasTrait(FluidTraitSimple.FT_Gaseous.class) || this.tank.getTankType().hasTrait(FluidTraitSimple.FT_Gaseous_ART.class))
            )
          {
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "tower");
            data.setFloat("lift", 1.0F);
            data.setFloat("base", 0.25F);
            data.setFloat("max", 3.0F);
            data.setInteger("life", 150 + this.worldObj.rand.nextInt(20));
            data.setInteger("color", this.tank.getTankType().getColor());
            data.setDouble("posX", this.xCoord + 0.5);
            data.setDouble("posZ", this.zCoord + 0.5);
            data.setDouble("posY", this.yCoord + 11);
            MainRegistry.proxy.effectNT(data);
         }

         if (this.doesBurn
            && this.tank.getTankType().hasTrait(FT_Flammable.class)
            && MainRegistry.proxy.me().getDistanceSq(this.xCoord, this.yCoord + 10, this.zCoord) <= 1024.0) {
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "vanillaExt");
            data.setString("mode", "smoke");
            data.setBoolean("noclip", true);
            data.setInteger("overrideAge", 50);
            if (this.worldObj.getTotalWorldTime() % 2L == 0L) {
               data.setDouble("posX", this.xCoord + 1.5);
               data.setDouble("posZ", this.zCoord + 1.5);
               data.setDouble("posY", this.yCoord + 10.75);
            } else {
               data.setDouble("posX", this.xCoord + 1.125);
               data.setDouble("posZ", this.zCoord - 0.5);
               data.setDouble("posY", this.yCoord + 11.75);
            }

            MainRegistry.proxy.effectNT(data);
         }
      }
   }

   @Override
   public int getFloorCount() {
      return 4;
   }

   @Override
   public BlockPos getFloorPosFromIndex(int index) {
      return this.standardFloor3x3(index);
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeBoolean(this.isOn);
      buf.writeBoolean(this.doesBurn);
      this.tank.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.isOn = buf.readBoolean();
      this.doesBurn = buf.readBoolean();
      this.tank.deserialize(buf);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public long getMaxPower() {
      return 100000L;
   }

   @Override
   public void setPower(long i) {
      this.power = i;
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public IEnergyReceiverMK2.ConnectionPriority getFluidPriority() {
      return IEnergyReceiverMK2.ConnectionPriority.LOW;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineGasFlare(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineGasFlare(player.inventory, this);
   }

   @Override
   public boolean canProvideInfo(ItemMachineUpgrade.UpgradeType type, int level, boolean extendedInfo) {
      return type == ItemMachineUpgrade.UpgradeType.SPEED || type == ItemMachineUpgrade.UpgradeType.EFFECT;
   }

   @Override
   public void provideInfo(ItemMachineUpgrade.UpgradeType type, int level, List<String> info, boolean extendedInfo) {
      info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.machine_flare));
      if (type == ItemMachineUpgrade.UpgradeType.SPEED) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.consumption", "+" + level * 100 + "%"));
      }

      if (type == ItemMachineUpgrade.UpgradeType.EFFECT) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.efficiency", "+" + 100 * level / 3 + "%"));
      }
   }

   @Override
   public HashMap<ItemMachineUpgrade.UpgradeType, Integer> getValidUpgrades() {
      HashMap<ItemMachineUpgrade.UpgradeType, Integer> upgrades = new HashMap<>();
      upgrades.put(ItemMachineUpgrade.UpgradeType.SPEED, 3);
      upgrades.put(ItemMachineUpgrade.UpgradeType.EFFECT, 3);
      return upgrades;
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setBoolean("active", this.fluidUsed > 0);
      data.setDouble("consumption", this.fluidUsed);
      data.setDouble("output", this.output);
   }

   @Override
   public NBTTagCompound getSettings(World world, int x, int y, int z) {
      NBTTagCompound tag = new NBTTagCompound();
      tag.setIntArray("fluidID", new int[]{this.tank.getTankType().getID()});
      tag.setBoolean("isOn", this.isOn);
      tag.setBoolean("doesBurn", this.doesBurn);
      return tag;
   }

   @Override
   public void pasteSettings(NBTTagCompound nbt, int index, World world, EntityPlayer player, int x, int y, int z) {
      int id = nbt.getIntArray("fluidID")[index];
      this.tank.setTankType(Fluids.fromID(id));
      if (nbt.hasKey("isOn")) {
         this.isOn = nbt.getBoolean("isOn");
      }

      if (nbt.hasKey("doesBurn")) {
         this.doesBurn = nbt.getBoolean("doesBurn");
      }
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:flowstate", "VAL:ignitionstate", "VAL:output", "VAL:power", "VAL:fluid", "FUN:setflowstate!state", "FUN:setignitionstate!state"};
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:flowstate".equals(name)) {
         return this.isOn ? "1" : "0";
      } else if ("VAL:ignitionstate".equals(name)) {
         return this.doesBurn ? "1" : "0";
      } else if ("VAL:output".equals(name)) {
         return "" + this.output;
      } else if ("VAL:power".equals(name)) {
         return "" + this.power;
      } else {
         return "VAL:fluid".equals(name) ? "" + this.tank.getFill() : null;
      }
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:setflowstate".equals(name) && params.length == 1) {
         this.isOn = IRORInteractive.parseBool(params[0]);
         this.markChanged();
         return null;
      } else if ("FUN:setignitionstate".equals(name) && params.length == 1) {
         this.doesBurn = IRORInteractive.parseBool(params[0]);
         this.markChanged();
         return null;
      } else {
         return null;
      }
   }
}
