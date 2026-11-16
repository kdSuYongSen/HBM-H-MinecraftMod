package com.hbm.tileentity.machine.oil;

import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import api.hbm.tile.IHeatSource;
import com.hbm.handler.CompatHandler;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.container.ContainerMachineCoker;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIMachineCoker;
import com.hbm.inventory.recipes.CokerRecipes;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.Tuple;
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
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "opencomputers"
   )})
public class TileEntityMachineCoker
   extends TileEntityMachineBase
   implements SimpleComponent,
   CompatHandler.OCComponent,
   IFluidStandardTransceiverMK2,
   IGUIProvider,
   IFluidCopiable {
   public boolean wasOn;
   public int progress;
   public static int processTime = 20000;
   public int heat;
   public static int maxHeat = 100000;
   public static double diffusion = 0.25;
   public FluidTank[] tanks;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityMachineCoker() {
      super(2);
      this.tanks = new FluidTank[2];
      this.tanks[0] = new FluidTank(Fluids.HEAVYOIL, 16000);
      this.tanks[1] = new FluidTank(Fluids.OIL_COKER, 8000);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.refinery(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.machineCoker";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupFluidPorts(this.getPorts());
         this.updatePortFIFO();
         this.tryPullHeat();
         this.tanks[0].setType(0, this.slots);
         this.wasOn = false;
         if (this.canProcess()) {
            int burn = this.heat / 100;
            if (burn > 0) {
               this.wasOn = true;
               this.progress += burn;
               this.heat -= burn;
               if (this.progress >= processTime) {
                  this.markChanged();
                  this.progress = this.progress - processTime;
                  Tuple.Triplet<Integer, ItemStack, FluidStack> recipe = CokerRecipes.getOutput(this.tanks[0].getTankType());
                  int fillReq = recipe.getX();
                  ItemStack output = recipe.getY();
                  FluidStack byproduct = recipe.getZ();
                  if (output != null) {
                     if (this.slots[1] == null) {
                        this.slots[1] = output.copy();
                     } else {
                        this.slots[1].stackSize = this.slots[1].stackSize + output.stackSize;
                     }
                  }

                  if (byproduct != null) {
                     this.tanks[1].setFill(this.tanks[1].getFill() + byproduct.fill);
                  }

                  this.tanks[0].setFill(this.tanks[0].getFill() - fillReq);
               }
            }

            if (this.wasOn && this.worldObj.getTotalWorldTime() % 5L == 0L) {
               PollutionHandler.incrementPollution(this.worldObj, this.xCoord, this.yCoord, this.zCoord, PollutionHandler.PollutionType.SOOT, 0.19999999F);
            }
         }

         this.networkPackNT(25);
      } else if (this.wasOn && this.worldObj.getTotalWorldTime() % 2L == 0L) {
         NBTTagCompound fx = new NBTTagCompound();
         fx.setString("type", "tower");
         fx.setFloat("lift", 10.0F);
         fx.setFloat("base", 0.75F);
         fx.setFloat("max", 3.0F);
         fx.setInteger("life", 200 + this.worldObj.rand.nextInt(50));
         fx.setInteger("color", 4210752);
         fx.setDouble("posX", this.xCoord + 0.5);
         fx.setDouble("posY", this.yCoord + 22);
         fx.setDouble("posZ", this.zCoord + 0.5);
         MainRegistry.proxy.effectNT(fx);
      }
   }

   public boolean canProcess() {
      Tuple.Triplet<Integer, ItemStack, FluidStack> recipe = CokerRecipes.getOutput(this.tanks[0].getTankType());
      if (recipe == null) {
         return false;
      } else {
         int fillReq = recipe.getX();
         ItemStack output = recipe.getY();
         FluidStack byproduct = recipe.getZ();
         if (byproduct != null) {
            this.tanks[1].setTankType(byproduct.type);
         }

         if (this.tanks[0].getFill() < fillReq) {
            return false;
         } else if (byproduct != null && byproduct.fill + this.tanks[1].getFill() > this.tanks[1].getMaxFill()) {
            return false;
         } else {
            if (output != null && this.slots[1] != null) {
               if (output.getItem() != this.slots[1].getItem()) {
                  return false;
               }

               if (output.getItemDamage() != this.slots[1].getItemDamage()) {
                  return false;
               }

               if (output.stackSize + this.slots[1].stackSize > output.getMaxStackSize()) {
                  return false;
               }
            }

            return true;
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(this.wasOn);
      buf.writeInt(this.heat);
      buf.writeInt(this.progress);
      this.tanks[0].serialize(buf);
      this.tanks[1].serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.wasOn = buf.readBoolean();
      this.heat = buf.readInt();
      this.progress = buf.readInt();
      this.tanks[0].deserialize(buf);
      this.tanks[1].deserialize(buf);
   }

   protected void tryPullHeat() {
      if (this.heat < maxHeat) {
         TileEntity con = this.worldObj.getTileEntity(this.xCoord, this.yCoord - 1, this.zCoord);
         if (con instanceof IHeatSource) {
            IHeatSource source = (IHeatSource)con;
            int diff = source.getHeatStored() - this.heat;
            if (diff == 0) {
               return;
            }

            if (diff > 0) {
               diff = (int)Math.ceil(diff * diffusion);
               source.useUpHeat(diff);
               this.heat += diff;
               if (this.heat > maxHeat) {
                  this.heat = maxHeat;
               }

               return;
            }
         }

         this.heat = Math.max(this.heat - Math.max(this.heat / 1000, 1), 0);
      }
   }

   @Override
   public boolean canExtractItem(int slot, ItemStack stack, int side) {
      return true;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{1};
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.tanks[0].readFromNBT(nbt, "t0");
      this.tanks[1].readFromNBT(nbt, "t1");
      this.progress = nbt.getInteger("prog");
      this.heat = nbt.getInteger("heat");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.tanks[0].writeToNBT(nbt, "t0");
      this.tanks[1].writeToNBT(nbt, "t1");
      nbt.setInteger("prog", this.progress);
      nbt.setInteger("heat", this.heat);
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tanks[1]};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0]};
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 2, this.yCoord, this.zCoord - 2, this.xCoord + 3, this.yCoord + 23, this.zCoord + 3);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineCoker(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineCoker(player.inventory, this);
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_coker";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getTypeStored(Context context, Arguments args) {
      return new Object[]{this.tanks[0].getTankType().getName(), this.tanks[1].getTankType().getName()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getFluidStored(Context context, Arguments args) {
      return new Object[]{this.tanks[0].getFill(), this.tanks[1].getFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getHeat(Context context, Arguments args) {
      return new Object[]{this.heat};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInfo(Context context, Arguments args) {
      return new Object[]{
         this.tanks[0].getTankType().getName(), this.tanks[1].getTankType().getName(), this.tanks[0].getFill(), this.tanks[1].getFill(), this.heat
      };
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String[] methods() {
      return new String[]{"getFluidStored", "getTypeStored", "getHeat", "getInfo"};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public Object[] invoke(String method, Context context, Arguments args) throws Exception {
      switch (method) {
         case "getFluidStored":
            return this.getFluidStored(context, args);
         case "getTypeStored":
            return this.getTypeStored(context, args);
         case "getHeat":
            return this.getHeat(context, args);
         case "getInfo":
            return this.getInfo(context, args);
         default:
            throw new NoSuchMethodException();
      }
   }
}
