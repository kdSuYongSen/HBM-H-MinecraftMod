package com.hbm.tileentity;

import api.hbm.block.ICrucibleAcceptor;
import api.hbm.energymk2.IEnergyConductorMK2;
import api.hbm.energymk2.IEnergyConnectorMK2;
import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidConnectorMK2;
import api.hbm.fluidmk2.IFluidReceiverMK2;
import api.hbm.redstoneoverradio.IRORInfo;
import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import api.hbm.tile.IHeatSource;
import com.hbm.handler.CompatHandler;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.material.Mats;
import com.hbm.util.Compat;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "com.hbm.handler.CompatHandler.OCComponent",
      modid = "opencomputers"
   ), @Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "opencomputers"
   )})
public class TileEntityProxyCombo
   extends TileEntityProxyBase
   implements IEnergyReceiverMK2,
   IEnergyConductorMK2,
   ISidedInventory,
   IFluidReceiverMK2,
   IHeatSource,
   ICrucibleAcceptor,
   SimpleComponent,
   CompatHandler.OCComponent,
   IRORValueProvider,
   IRORInteractive {
   TileEntity tile;
   boolean inventory;
   boolean power;
   boolean conductor;
   boolean fluid;
   boolean heat;
   public boolean moltenMetal;
   String componentName = "ntm_null";
   public static final FluidTank[] EMPTY_TANKS = new FluidTank[0];

   public TileEntityProxyCombo() {
   }

   @Deprecated
   public TileEntityProxyCombo(boolean inventory, boolean power, boolean fluid) {
      this.inventory = inventory;
      this.power = power;
      this.fluid = fluid;
   }

   public TileEntityProxyCombo inventory() {
      this.inventory = true;
      return this;
   }

   public TileEntityProxyCombo power() {
      this.power = true;
      return this;
   }

   public TileEntityProxyCombo conductor() {
      this.conductor = true;
      return this;
   }

   public TileEntityProxyCombo moltenMetal() {
      this.moltenMetal = true;
      return this;
   }

   public TileEntityProxyCombo fluid() {
      this.fluid = true;
      return this;
   }

   public TileEntityProxyCombo heatSource() {
      this.heat = true;
      return this;
   }

   public TileEntity getTile() {
      if (this.tile == null || this.tile.isInvalid() || this.tile instanceof TileEntityLoadedBase && !((TileEntityLoadedBase)this.tile).isLoaded) {
         this.tile = this.getTE();
      }

      return this.tile;
   }

   protected Object getCoreObject() {
      return this.getTile();
   }

   @Override
   public void setPower(long i) {
      if (this.power) {
         if (this.getCoreObject() instanceof IEnergyReceiverMK2) {
            ((IEnergyReceiverMK2)this.getCoreObject()).setPower(i);
         }
      }
   }

   @Override
   public long getPower() {
      if (!this.power) {
         return 0L;
      } else {
         return this.getCoreObject() instanceof IEnergyReceiverMK2 ? ((IEnergyReceiverMK2)this.getCoreObject()).getPower() : 0L;
      }
   }

   @Override
   public long getMaxPower() {
      if (!this.power) {
         return 0L;
      } else {
         return this.getCoreObject() instanceof IEnergyReceiverMK2 ? ((IEnergyReceiverMK2)this.getCoreObject()).getMaxPower() : 0L;
      }
   }

   @Override
   public long transferPower(long power) {
      if (!this.power) {
         return power;
      } else {
         return this.getCoreObject() instanceof IEnergyReceiverMK2 ? ((IEnergyReceiverMK2)this.getCoreObject()).transferPower(power) : power;
      }
   }

   @Override
   public boolean canConnect(ForgeDirection dir) {
      if (this.power && this.getCoreObject() instanceof IEnergyConnectorMK2) {
         return ((IEnergyConnectorMK2)this.getCoreObject()).canConnect(dir);
      } else {
         return this.conductor && this.getCoreObject() instanceof IEnergyConductorMK2 ? ((IEnergyConductorMK2)this.getCoreObject()).canConnect(dir) : false;
      }
   }

   @Override
   public FluidTank[] getAllTanks() {
      if (!this.fluid) {
         return EMPTY_TANKS;
      } else {
         return this.getCoreObject() instanceof IFluidReceiverMK2 ? ((IFluidReceiverMK2)this.getCoreObject()).getAllTanks() : EMPTY_TANKS;
      }
   }

   @Override
   public long transferFluid(FluidType type, int pressure, long amount) {
      if (!this.fluid) {
         return amount;
      } else {
         return this.getCoreObject() instanceof IFluidReceiverMK2 ? ((IFluidReceiverMK2)this.getCoreObject()).transferFluid(type, pressure, amount) : amount;
      }
   }

   @Override
   public long getDemand(FluidType type, int pressure) {
      if (!this.fluid) {
         return 0L;
      } else {
         return this.getCoreObject() instanceof IFluidReceiverMK2 ? ((IFluidReceiverMK2)this.getCoreObject()).getDemand(type, pressure) : 0L;
      }
   }

   @Override
   public boolean canConnect(FluidType type, ForgeDirection dir) {
      if (!this.fluid) {
         return false;
      } else {
         return this.getCoreObject() instanceof IFluidConnectorMK2 ? ((IFluidConnectorMK2)this.getCoreObject()).canConnect(type, dir) : true;
      }
   }

   public int getSizeInventory() {
      if (!this.inventory) {
         return 0;
      } else {
         return this.getCoreObject() instanceof ISidedInventory ? ((ISidedInventory)this.getCoreObject()).getSizeInventory() : 0;
      }
   }

   public ItemStack getStackInSlot(int slot) {
      if (!this.inventory) {
         return null;
      } else {
         return this.getCoreObject() instanceof ISidedInventory ? ((ISidedInventory)this.getCoreObject()).getStackInSlot(slot) : null;
      }
   }

   public ItemStack decrStackSize(int i, int j) {
      return this.getCoreObject() instanceof ISidedInventory ? ((ISidedInventory)this.getCoreObject()).decrStackSize(i, j) : null;
   }

   public ItemStack getStackInSlotOnClosing(int slot) {
      if (!this.inventory) {
         return null;
      } else {
         return this.getCoreObject() instanceof ISidedInventory ? ((ISidedInventory)this.getCoreObject()).getStackInSlotOnClosing(slot) : null;
      }
   }

   public void setInventorySlotContents(int slot, ItemStack stack) {
      if (this.inventory) {
         if (this.getCoreObject() instanceof ISidedInventory) {
            ((ISidedInventory)this.getCoreObject()).setInventorySlotContents(slot, stack);
         }
      }
   }

   public String getInventoryName() {
      if (!this.inventory) {
         return null;
      } else {
         return this.getCoreObject() instanceof ISidedInventory ? ((ISidedInventory)this.getCoreObject()).getInventoryName() : null;
      }
   }

   public boolean hasCustomInventoryName() {
      if (!this.inventory) {
         return false;
      } else {
         return this.getCoreObject() instanceof ISidedInventory ? ((ISidedInventory)this.getCoreObject()).hasCustomInventoryName() : false;
      }
   }

   public int getInventoryStackLimit() {
      if (!this.inventory) {
         return 0;
      } else {
         return this.getCoreObject() instanceof ISidedInventory ? ((ISidedInventory)this.getCoreObject()).getInventoryStackLimit() : 0;
      }
   }

   public boolean isUseableByPlayer(EntityPlayer player) {
      if (!this.inventory) {
         return false;
      } else {
         return this.getCoreObject() instanceof ISidedInventory ? ((ISidedInventory)this.getCoreObject()).isUseableByPlayer(player) : false;
      }
   }

   public void openInventory() {
      if (this.inventory) {
         if (this.getCoreObject() instanceof ISidedInventory) {
            ((ISidedInventory)this.getCoreObject()).openInventory();
         }
      }
   }

   public void closeInventory() {
      if (this.inventory) {
         if (this.getCoreObject() instanceof ISidedInventory) {
            ((ISidedInventory)this.getCoreObject()).closeInventory();
         }
      }
   }

   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      if (!this.inventory) {
         return false;
      } else if (this.getCoreObject() instanceof ISidedInventory) {
         return this.getCoreObject() instanceof IConditionalInvAccess
            ? ((IConditionalInvAccess)this.getCoreObject()).isItemValidForSlot(this.xCoord, this.yCoord, this.zCoord, slot, stack)
            : ((ISidedInventory)this.getCoreObject()).isItemValidForSlot(slot, stack);
      } else {
         return false;
      }
   }

   public int[] getAccessibleSlotsFromSide(int side) {
      if (!this.inventory) {
         return new int[0];
      } else if (this.getCoreObject() instanceof ISidedInventory) {
         return this.getCoreObject() instanceof IConditionalInvAccess
            ? ((IConditionalInvAccess)this.getCoreObject()).getAccessibleSlotsFromSide(this.xCoord, this.yCoord, this.zCoord, side)
            : ((ISidedInventory)this.getCoreObject()).getAccessibleSlotsFromSide(side);
      } else {
         return new int[0];
      }
   }

   public boolean canInsertItem(int i, ItemStack stack, int j) {
      if (!this.inventory) {
         return false;
      } else if (this.getCoreObject() instanceof ISidedInventory) {
         return this.getCoreObject() instanceof IConditionalInvAccess
            ? ((IConditionalInvAccess)this.getCoreObject()).canInsertItem(this.xCoord, this.yCoord, this.zCoord, i, stack, j)
            : ((ISidedInventory)this.getCoreObject()).canInsertItem(i, stack, j);
      } else {
         return false;
      }
   }

   public boolean canExtractItem(int i, ItemStack stack, int j) {
      if (!this.inventory) {
         return false;
      } else if (this.getCoreObject() instanceof ISidedInventory) {
         return this.getCoreObject() instanceof IConditionalInvAccess
            ? ((IConditionalInvAccess)this.getCoreObject()).canExtractItem(this.xCoord, this.yCoord, this.zCoord, i, stack, j)
            : ((ISidedInventory)this.getCoreObject()).canExtractItem(i, stack, j);
      } else {
         return false;
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.inventory = nbt.getBoolean("inv");
      this.power = nbt.getBoolean("power");
      this.conductor = nbt.getBoolean("conductor");
      this.fluid = nbt.getBoolean("fluid");
      this.moltenMetal = nbt.getBoolean("metal");
      this.heat = nbt.getBoolean("heat");
      if (Loader.isModLoaded("OpenComputers")) {
         this.componentName = nbt.getString("ocname");
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("inv", this.inventory);
      nbt.setBoolean("power", this.power);
      nbt.setBoolean("conductor", this.conductor);
      nbt.setBoolean("fluid", this.fluid);
      nbt.setBoolean("metal", this.moltenMetal);
      nbt.setBoolean("heat", this.heat);
      if (Loader.isModLoaded("OpenComputers")) {
         nbt.setString("ocname", this.componentName);
      }
   }

   @Override
   public int getHeatStored() {
      if (!this.heat) {
         return 0;
      } else {
         return this.getCoreObject() instanceof IHeatSource ? ((IHeatSource)this.getCoreObject()).getHeatStored() : 0;
      }
   }

   @Override
   public void useUpHeat(int heat) {
      if (this.heat) {
         if (this.getCoreObject() instanceof IHeatSource) {
            ((IHeatSource)this.getCoreObject()).useUpHeat(heat);
         }
      }
   }

   @Override
   public boolean canAcceptPartialPour(World world, int x, int y, int z, double dX, double dY, double dZ, ForgeDirection side, Mats.MaterialStack stack) {
      return this.moltenMetal && this.getCoreObject() instanceof ICrucibleAcceptor
         ? ((ICrucibleAcceptor)this.getCoreObject()).canAcceptPartialPour(world, x, y, z, dX, dY, dZ, side, stack)
         : false;
   }

   @Override
   public Mats.MaterialStack pour(World world, int x, int y, int z, double dX, double dY, double dZ, ForgeDirection side, Mats.MaterialStack stack) {
      return this.moltenMetal && this.getCoreObject() instanceof ICrucibleAcceptor
         ? ((ICrucibleAcceptor)this.getCoreObject()).pour(world, x, y, z, dX, dY, dZ, side, stack)
         : null;
   }

   @Override
   public boolean canAcceptPartialFlow(World world, int x, int y, int z, ForgeDirection side, Mats.MaterialStack stack) {
      return this.moltenMetal && this.getCoreObject() instanceof ICrucibleAcceptor
         ? ((ICrucibleAcceptor)this.getCoreObject()).canAcceptPartialFlow(world, x, y, z, side, stack)
         : false;
   }

   @Override
   public Mats.MaterialStack flow(World world, int x, int y, int z, ForgeDirection side, Mats.MaterialStack stack) {
      return this.moltenMetal && this.getCoreObject() instanceof ICrucibleAcceptor
         ? ((ICrucibleAcceptor)this.getCoreObject()).flow(world, x, y, z, side, stack)
         : null;
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      if (this.worldObj == null) {
         return this.componentName;
      } else if (!(this.getCoreObject() instanceof CompatHandler.OCComponent)) {
         return CompatHandler.OCComponent.super.getComponentName();
      } else {
         if (this.componentName == null || this.componentName.equals(CompatHandler.OCComponent.super.getComponentName())) {
            this.componentName = ((CompatHandler.OCComponent)this.getCoreObject()).getComponentName();
         }

         return this.componentName;
      }
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public boolean canConnectNode(ForgeDirection side) {
      if (this.getCoreObject() instanceof CompatHandler.OCComponent) {
         boolean isComponent = false;
         if (this.worldObj != null) {
            Object nodeTE = Compat.getTileStandard(this.worldObj, this.xCoord + side.offsetX, this.yCoord + side.offsetY, this.zCoord + side.offsetZ);
            if (nodeTE instanceof TileEntityProxyCombo) {
               TileEntityProxyCombo proxy = (TileEntityProxyCombo)nodeTE;
               if (proxy.getCoreObject() == this.getCoreObject()) {
                  isComponent = true;
               }
            } else if (nodeTE == this.getCoreObject()) {
               isComponent = true;
            }
         }

         return this.getBlockMetadata() >= 6
            && this.getBlockMetadata() <= 11
            && (this.power || this.fluid || this.getCoreObject() instanceof IRORInteractive)
            && ((CompatHandler.OCComponent)this.getCoreObject()).canConnectNode(side)
            && !isComponent;
      } else {
         return CompatHandler.OCComponent.super.canConnectNode(null);
      }
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String[] methods() {
      return this.getCoreObject() instanceof CompatHandler.OCComponent
         ? ((CompatHandler.OCComponent)this.getCoreObject()).methods()
         : CompatHandler.OCComponent.super.methods();
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public Object[] invoke(String method, Context context, Arguments args) throws Exception {
      return this.getCoreObject() instanceof CompatHandler.OCComponent
         ? ((CompatHandler.OCComponent)this.getCoreObject()).invoke(method, context, args)
         : CompatHandler.OCComponent.super.invoke(null, null, null);
   }

   @Override
   public String[] getFunctionInfo() {
      return this.getCoreObject() instanceof IRORInfo ? ((IRORInfo)this.getCoreObject()).getFunctionInfo() : new String[0];
   }

   @Override
   public String provideRORValue(String name) {
      return this.getCoreObject() instanceof IRORValueProvider ? ((IRORValueProvider)this.getCoreObject()).provideRORValue(name) : null;
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      return this.getCoreObject() instanceof IRORInteractive ? ((IRORInteractive)this.getCoreObject()).runRORFunction(name, params) : null;
   }
}
