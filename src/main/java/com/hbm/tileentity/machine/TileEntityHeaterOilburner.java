package com.hbm.tileentity.machine;

import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import api.hbm.tile.IHeatSource;
import com.hbm.blocks.ModBlocks;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.container.ContainerOilburner;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Flammable;
import com.hbm.inventory.fluid.trait.FluidTrait;
import com.hbm.inventory.gui.GUIOilburner;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.TileEntityMachinePolluting;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.BobMathUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class TileEntityHeaterOilburner
   extends TileEntityMachinePolluting
   implements IGUIProvider,
   IFluidStandardTransceiverMK2,
   IHeatSource,
   IControlReceiver,
   IFluidCopiable,
   IRORValueProvider,
   IRORInteractive,
   IUpgradeInfoProvider {
   public boolean isOn = false;
   public FluidTank tank;
   public int burnRate = 1;
   public int maxBurnRate = 10;
   public UpgradeManagerNT upgradeManager = new UpgradeManagerNT(this);
   public int heatEnergy;
   public int maxHeatEnergy = 500000;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityHeaterOilburner() {
      super(4, 100);
      this.tank = new FluidTank(Fluids.HEATINGOIL, 16000);
   }

   @Override
   public String getName() {
      return "container.heaterOilburner";
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.flare(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupFluidPorts(this.getPorts());
         this.updatePortFIFO();
         this.tank.loadTank(0, 1, this.slots);
         this.tank.setType(2, this.slots);
         this.upgradeManager.checkSlots(this.slots, 3, 3);
         int od = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.OVERDRIVE);
         this.maxBurnRate = 10 * (od + 1);
         this.maxHeatEnergy = 500000 * (od + 1);
         this.burnRate = Math.min(this.burnRate, this.maxBurnRate);
         this.heatEnergy = Math.min(this.heatEnergy, this.maxHeatEnergy);
         boolean shouldCool = true;
         if (this.isOn && this.heatEnergy < this.maxHeatEnergy && this.tank.getTankType().hasTrait(FT_Flammable.class)) {
            FT_Flammable type = this.tank.getTankType().getTrait(FT_Flammable.class);
            int toBurn = Math.min(this.burnRate, this.tank.getFill());
            this.tank.setFill(this.tank.getFill() - toBurn);
            int heat = (int)(type.getHeatEnergy() / 1000L);
            this.heatEnergy += heat * toBurn;
            if (this.worldObj.getTotalWorldTime() % 5L == 0L && toBurn > 0) {
               super.pollute(this.tank.getTankType(), FluidTrait.FluidReleaseType.BURN, toBurn * 5);
            }

            shouldCool = false;
         }

         if (this.heatEnergy >= this.maxHeatEnergy) {
            shouldCool = false;
         }

         if (shouldCool) {
            this.heatEnergy = Math.max(this.heatEnergy - Math.max(this.heatEnergy / 1000, 1), 0);
         }

         this.networkPackNT(25);
      }
   }

   @Override
   public boolean canProvideInfo(ItemMachineUpgrade.UpgradeType type, int level, boolean extendedInfo) {
      return type == ItemMachineUpgrade.UpgradeType.OVERDRIVE;
   }

   @Override
   public void provideInfo(ItemMachineUpgrade.UpgradeType type, int level, List<String> info, boolean extendedInfo) {
      info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.heater_oilburner));
      if (type == ItemMachineUpgrade.UpgradeType.OVERDRIVE) {
         info.add((BobMathUtil.getBlink() ? EnumChatFormatting.RED : EnumChatFormatting.DARK_GRAY) + "YES");
      }
   }

   @Override
   public HashMap<ItemMachineUpgrade.UpgradeType, Integer> getValidUpgrades() {
      HashMap<ItemMachineUpgrade.UpgradeType, Integer> upgrades = new HashMap<>(1);
      upgrades.put(ItemMachineUpgrade.UpgradeType.OVERDRIVE, 3);
      return upgrades;
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      this.tank.serialize(buf);
      buf.writeBoolean(this.isOn);
      buf.writeInt(this.heatEnergy);
      buf.writeInt(this.maxHeatEnergy);
      buf.writeByte(this.burnRate);
      buf.writeByte(this.maxBurnRate);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.tank.deserialize(buf);
      this.isOn = buf.readBoolean();
      this.heatEnergy = buf.readInt();
      this.maxHeatEnergy = buf.readInt();
      this.burnRate = buf.readByte();
      this.maxBurnRate = buf.readByte();
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.tank.readFromNBT(nbt, "tank");
      this.isOn = nbt.getBoolean("isOn");
      this.heatEnergy = nbt.getInteger("heatEnergy");
      this.burnRate = nbt.getByte("setting");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.tank.writeToNBT(nbt, "tank");
      nbt.setBoolean("isOn", this.isOn);
      nbt.setInteger("heatEnergy", this.heatEnergy);
      nbt.setByte("setting", (byte)this.burnRate);
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerOilburner(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIOilburner(player.inventory, this);
   }

   @Override
   public int getHeatStored() {
      return this.heatEnergy;
   }

   @Override
   public void useUpHeat(int heat) {
      this.heatEnergy = Math.max(0, this.heatEnergy - heat);
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return player.getDistanceSq(this.xCoord, this.yCoord, this.zCoord) <= 256.0;
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("toggle")) {
         this.isOn = !this.isOn;
      }

      if (data.hasKey("burnRate")) {
         this.burnRate = data.getInteger("burnRate");
      }

      this.markChanged();
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 2, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return this.getSmokeTanks();
   }

   @Override
   public NBTTagCompound getSettings(World world, int x, int y, int z) {
      NBTTagCompound tag = new NBTTagCompound();
      tag.setIntArray("fluidID", new int[]{this.tank.getTankType().getID()});
      tag.setInteger("burnRate", this.burnRate);
      tag.setBoolean("isOn", this.isOn);
      return tag;
   }

   @Override
   public void pasteSettings(NBTTagCompound nbt, int index, World world, EntityPlayer player, int x, int y, int z) {
      int id = nbt.getIntArray("fluidID")[index];
      this.tank.setTankType(Fluids.fromID(id));
      if (nbt.hasKey("isOn")) {
         this.isOn = nbt.getBoolean("isOn");
      }

      if (nbt.hasKey("burnRate")) {
         this.burnRate = Math.min(nbt.getInteger("burnRate"), this.maxBurnRate);
      }
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:heat", "VAL:fuel", "VAL:burnRate", "VAL:state", "FUN:setstate!active", "FUN:setburnrate!rate"};
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:heat".equals(name)) {
         return "" + this.heatEnergy;
      } else if ("VAL:fuel".equals(name)) {
         return "" + this.tank.getFill();
      } else if ("VAL:burnrate".equals(name)) {
         return "" + this.burnRate;
      } else if ("VAL:state".equals(name)) {
         return this.isOn ? "1" : "0";
      } else {
         return null;
      }
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:setstate".equals(name) && params.length > 0) {
         this.isOn = IRORInteractive.parseBool(params[0]);
         this.markChanged();
         return null;
      } else if ("FUN:setburnrate".equals(name) && params.length > 0) {
         this.burnRate = IRORInteractive.parseInt(params[0], 1, this.maxBurnRate);
         this.markChanged();
         return null;
      } else {
         return null;
      }
   }
}
