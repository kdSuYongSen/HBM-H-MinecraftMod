package com.hbm.tileentity.machine.storage;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.CompatHandler;
import com.hbm.inventory.FluidContainerRegistry;
import com.hbm.inventory.container.ContainerBarrel;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FluidTrait;
import com.hbm.inventory.gui.GUIBarrel;
import com.hbm.saveddata.TomSaveData;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IPersistentNBT;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "opencomputers"
   )})
public class TileEntityBarrel
   extends TileEntityMachineBase
   implements SimpleComponent,
   IFluidStandardTransceiverMK2,
   IPersistentNBT,
   IGUIProvider,
   CompatHandler.OCComponent,
   IFluidCopiable,
   IRORValueProvider,
   IRORInteractive {
   public FluidTank tank;
   public short mode = 0;
   public static final short modes = 4;
   public int age = 0;
   public byte lastRedstone = 0;
   protected TilePort.PortDef[] cachedPorts;

   public TileEntityBarrel() {
      super(6);
      this.tank = new FluidTank(Fluids.NONE, 0);
   }

   public TileEntityBarrel(int capacity) {
      super(6);
      this.tank = new FluidTank(Fluids.NONE, capacity);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.around(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.barrel";
   }

   public byte getComparatorPower() {
      if (this.tank.getFill() == 0) {
         return 0;
      } else {
         double frac = (double)this.tank.getFill() / this.tank.getMaxFill() * 15.0;
         return (byte)MathHelper.clamp_int((int)frac + 1, 0, 15);
      }
   }

   @Override
   public long getDemand(FluidType type, int pressure) {
      if (this.tilted) {
         return 0L;
      } else if (this.mode != 2 && this.mode != 3) {
         if (this.tank.getPressure() != pressure) {
            return 0L;
         } else {
            return type == this.tank.getTankType() ? this.tank.getMaxFill() - this.tank.getFill() : 0L;
         }
      } else {
         return 0L;
      }
   }

   @Override
   public long getFluidAvailable(FluidType type, int pressure) {
      if (this.tilted) {
         return 0L;
      } else if (this.mode != 0 && this.mode != 3) {
         if (this.tank.getPressure() != pressure) {
            return 0L;
         } else {
            return type == this.tank.getTankType() ? this.tank.getFill() : 0L;
         }
      } else {
         return 0L;
      }
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupFluidPorts(this.getPorts());
         this.updatePortFIFO();
         byte comp = this.getComparatorPower();
         if (comp != this.lastRedstone) {
            this.markDirty();

            for (TilePort.PortDef port : this.getPorts()) {
               for (DirPos pos : port.portConnections) {
                  this.triggerNeighborUpdate(pos);
               }
            }
         }

         this.lastRedstone = comp;
         this.tank.setType(0, 1, this.slots);
         this.tank.loadTank(2, 3, this.slots);
         this.tank.unloadTank(4, 5, this.slots);
         if (this.tank.getFill() > 0) {
            this.checkFluidInteraction();
         }

         this.networkPackNT(this.trackingRange());
      }
   }

   public int trackingRange() {
      return 50;
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeShort(this.mode);
      this.tank.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.mode = buf.readShort();
      this.tank.deserialize(buf);
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack itemStack) {
      ItemStack full = FluidContainerRegistry.getFullContainer(itemStack, this.tank.getTankType());
      if (i == 4 && full != null && FluidContainerRegistry.getFluidContent(full, this.tank.getTankType()) <= this.tank.getMaxFill()) {
         return true;
      } else {
         int content = FluidContainerRegistry.getFluidContent(itemStack, this.tank.getTankType());
         return i == 2 && content > 0 && content <= this.tank.getMaxFill();
      }
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i == 3 || i == 5;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int p_94128_1_) {
      return new int[]{2, 3, 4, 5};
   }

   public void checkFluidInteraction() {
      Block b = this.getBlockType();
      if (b != ModBlocks.barrel_antimatter && this.tank.getTankType().isAntimatter()) {
         this.worldObj.func_147480_a(this.xCoord, this.yCoord, this.zCoord, false);
         this.worldObj.newExplosion(null, this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, 5.0F, true, true);
      }

      if (b == ModBlocks.barrel_plastic && (this.tank.getTankType().isCorrosive() || this.tank.getTankType().isHot())) {
         this.worldObj.func_147480_a(this.xCoord, this.yCoord, this.zCoord, false);
         this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, "random.fizz", 1.0F, 1.0F);
      }

      if (b == ModBlocks.barrel_corroded) {
         if (this.worldObj.rand.nextInt(3) == 0) {
            this.tank.setFill(this.tank.getFill() - 1);
            FluidTrait.onRelease(this.worldObj, this.xCoord, this.yCoord, this.zCoord, this.tank.getTankType(), this.tank, FluidTrait.FluidReleaseType.SPILL, 1);
         }

         if (this.worldObj.rand.nextInt(3600) == 0) {
            this.worldObj.func_147480_a(this.xCoord, this.yCoord, this.zCoord, false);
         }
      }

      if (b == ModBlocks.barrel_steel && this.tank.getTankType().isHighlyCorrosive()) {
         this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, ModBlocks.barrel_corroded);
         TileEntityBarrel barrel = (TileEntityBarrel)this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord);
         barrel.tank.setTankType(this.tank.getTankType());
         barrel.tank.setFill(this.tank.getFill());
      }

      if (this.tank.getTankType() == Fluids.WATER && TomSaveData.forWorld(this.worldObj).fire > 1.0E-5) {
         int light = this.worldObj.getSavedLightValue(EnumSkyBlock.Sky, this.xCoord, this.yCoord, this.zCoord);
         if (light > 7) {
            this.worldObj.newExplosion(null, this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, 5.0F, true, true);
         }
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.mode = nbt.getShort("mode");
      this.tank.readFromNBT(nbt, "tank");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setShort("mode", this.mode);
      this.tank.writeToNBT(nbt, "tank");
   }

   @Override
   public boolean canConnect(FluidType fluid, ForgeDirection dir) {
      return fluid == this.tank.getTankType();
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tank};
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
   public long getProviderSpeed(FluidType type, int pressure) {
      return this.mode != 1 && this.mode != 2 ? 0L : 1000000000L;
   }

   @Override
   public long getReceiverSpeed(FluidType type, int pressure) {
      return this.mode != 0 && this.mode != 1 ? 0L : 1000000000L;
   }

   @Override
   public IEnergyReceiverMK2.ConnectionPriority getFluidPriority() {
      return this.mode == 1 ? IEnergyReceiverMK2.ConnectionPriority.LOW : IEnergyReceiverMK2.ConnectionPriority.NORMAL;
   }

   @Override
   public int[] getFluidIDToCopy() {
      return new int[]{this.tank.getTankType().getID()};
   }

   @Override
   public FluidTank getTankToPaste() {
      return this.tank;
   }

   @Override
   public void writeNBT(NBTTagCompound nbt) {
      if (this.tank.getFill() != 0) {
         NBTTagCompound data = new NBTTagCompound();
         this.tank.writeToNBT(data, "tank");
         data.setShort("mode", this.mode);
         nbt.setTag("persistent", data);
      }
   }

   @Override
   public void readNBT(NBTTagCompound nbt) {
      NBTTagCompound data = nbt.getCompoundTag("persistent");
      this.tank.readFromNBT(data, "tank");
      this.mode = data.getShort("nbt");
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerBarrel(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIBarrel(player.inventory, this);
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_fluid_tank";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getFluidStored(Context context, Arguments args) {
      return new Object[]{this.tank.getFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getMaxStored(Context context, Arguments args) {
      return new Object[]{this.tank.getMaxFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getTypeStored(Context context, Arguments args) {
      return new Object[]{this.tank.getTankType().getName()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInfo(Context context, Arguments args) {
      return new Object[]{this.tank.getFill(), this.tank.getMaxFill(), this.tank.getTankType().getName()};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String[] methods() {
      return new String[]{"getFluidStored", "getMaxStored", "getTypeStored", "getInfo"};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public Object[] invoke(String method, Context context, Arguments args) throws Exception {
      switch (method) {
         case "getFluidStored":
            return this.getFluidStored(context, args);
         case "getMaxStored":
            return this.getMaxStored(context, args);
         case "getTypeStored":
            return this.getTypeStored(context, args);
         case "getInfo":
            return this.getInfo(context, args);
         default:
            throw new NoSuchMethodException();
      }
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:type", "VAL:fill", "VAL:fillpercent", "FUN:setmode!mode (0-3)", "FUN:setmode!mode:fallback (0-3)"};
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:type".equals(name)) {
         return this.tank.getTankType().getName();
      } else if ("VAL:fill".equals(name)) {
         return "" + this.tank.getFill();
      } else {
         return "VAL:fillpercent".equals(name) ? "" + this.tank.getFill() * 100 / this.tank.getMaxFill() : null;
      }
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:setmode".equals(name) && params.length > 0) {
         int mode = IRORInteractive.parseInt(params[0], 0, 3);
         if (mode != this.mode) {
            this.mode = (short)mode;
            this.markChanged();
            return null;
         } else if (params.length > 1) {
            int altmode = IRORInteractive.parseInt(params[1], 0, 3);
            this.mode = (short)altmode;
            this.markChanged();
            return null;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }
}
