package com.hbm.tileentity.machine.fusion;

import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.hbm.handler.CompatHandler;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.container.ContainerFusionBreeder;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIFusionBreeder;
import com.hbm.inventory.recipes.FluidBreederRecipes;
import com.hbm.inventory.recipes.OutgasserRecipes;
import com.hbm.items.ModItems;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.uninos.GenNode;
import com.hbm.uninos.UniNodespace;
import com.hbm.uninos.networkproviders.PlasmaNetworkProvider;
import com.hbm.util.Tuple;
import com.hbm.util.fauxpointtwelve.BlockPos;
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
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityFusionBreeder
   extends TileEntityMachineBase
   implements IFluidStandardTransceiverMK2,
   IFusionPowerReceiver,
   IGUIProvider,
   SimpleComponent,
   CompatHandler.OCComponent {
   protected GenNode plasmaNode;
   public FluidTank[] tanks;
   public double neutronEnergy;
   public double neutronEnergySync;
   public double progress;
   public static final double capacity = 10000.0;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityFusionBreeder() {
      super(3);
      this.tanks = new FluidTank[2];
      this.tanks[0] = new FluidTank(Fluids.NONE, 16000);
      this.tanks[1] = new FluidTank(Fluids.NONE, 16000);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 2, this.yCoord + 2, this.zCoord + dir.offsetZ * 2, dir),
            TilePort.PortDef.make(this.xCoord + rot.offsetX * 1, this.yCoord, this.zCoord + rot.offsetZ * 1, rot),
            TilePort.PortDef.make(this.xCoord - rot.offsetX * 1, this.yCoord, this.zCoord - rot.offsetZ * 1, rot.getOpposite()),
            TilePort.PortDef.make(this.xCoord + dir.offsetX + rot.offsetX * 1, this.yCoord, this.zCoord + dir.offsetZ + rot.offsetZ * 1, rot),
            TilePort.PortDef.make(this.xCoord + dir.offsetX - rot.offsetX * 1, this.yCoord, this.zCoord + dir.offsetZ - rot.offsetZ * 1, rot.getOpposite())
         };
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.fusionBreeder";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupFluidPorts(this.getPorts());
         this.updatePortFIFO();
         this.tanks[0].setType(0, this.slots);
         if (!this.canProcessSolid() && !this.canProcessLiquid()) {
            this.progress = 0.0;
         }

         this.neutronEnergySync = this.neutronEnergy;
         if (this.plasmaNode == null || this.plasmaNode.expired) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getOpposite();
            this.plasmaNode = UniNodespace.getNode(
               this.worldObj, this.xCoord + dir.offsetX * 2, this.yCoord + 2, this.zCoord + dir.offsetZ * 2, PlasmaNetworkProvider.THE_PROVIDER
            );
            if (this.plasmaNode == null) {
               this.plasmaNode = new GenNode<>(
                     PlasmaNetworkProvider.THE_PROVIDER, new BlockPos(this.xCoord + dir.offsetX * 2, this.yCoord + 2, this.zCoord + dir.offsetZ * 2)
                  )
                  .setConnections(new DirPos(this.xCoord + dir.offsetX * 3, this.yCoord + 2, this.zCoord + dir.offsetZ * 3, dir));
               UniNodespace.createNode(this.worldObj, this.plasmaNode);
            }
         }

         if (this.plasmaNode != null && this.plasmaNode.hasValidNet()) {
            this.plasmaNode.net.addReceiver(this);
         }

         this.networkPackNT(25);
         this.neutronEnergy = 0.0;
      }
   }

   public boolean canProcessSolid() {
      if (this.slots[1] == null) {
         return false;
      } else if (this.slots[1].getItem() == ModItems.meteorite_sword_irradiated && this.slots[2] == null) {
         return true;
      } else {
         OutgasserRecipes.OutgasserRecipe output = OutgasserRecipes.getOutput(this.slots[1]);
         if (output == null) {
            return false;
         } else {
            FluidStack fluid = output.liquidOutput;
            if (fluid != null) {
               if (this.tanks[1].getTankType() != fluid.type && this.tanks[1].getFill() > 0) {
                  return false;
               }

               this.tanks[1].setTankType(fluid.type);
               if (this.tanks[1].getFill() + fluid.fill > this.tanks[1].getMaxFill()) {
                  return false;
               }
            }

            ItemStack out = output.solidOutput;
            return this.slots[2] != null && out != null
               ? this.slots[2].getItem() == out.getItem()
                  && this.slots[2].getItemDamage() == out.getItemDamage()
                  && this.slots[2].stackSize + out.stackSize <= this.slots[2].getMaxStackSize()
               : true;
         }
      }
   }

   public boolean canProcessLiquid() {
      Tuple.Pair<Integer, FluidStack> output = FluidBreederRecipes.getOutput(this.tanks[0].getTankType());
      if (output == null) {
         return false;
      } else if (this.tanks[0].getFill() < output.getKey()) {
         return false;
      } else {
         FluidStack fluid = output.getValue();
         if (this.tanks[1].getTankType() != fluid.type && this.tanks[1].getFill() > 0) {
            return false;
         } else {
            this.tanks[1].setTankType(fluid.type);
            return this.tanks[1].getFill() + fluid.fill <= this.tanks[1].getMaxFill();
         }
      }
   }

   private void processSolid() {
      if (this.slots[1].getItem() == ModItems.meteorite_sword_irradiated) {
         this.decrStackSize(1, 1);
         this.slots[2] = new ItemStack(ModItems.meteorite_sword_fused);
         this.progress = 0.0;
      } else {
         OutgasserRecipes.OutgasserRecipe output = OutgasserRecipes.getOutput(this.slots[1]);
         this.decrStackSize(1, 1);
         this.progress = 0.0;
         if (output.liquidOutput != null) {
            this.tanks[1].setFill(this.tanks[1].getFill() + output.liquidOutput.fill);
         }

         ItemStack out = output.solidOutput;
         if (out != null) {
            if (this.slots[2] == null) {
               this.slots[2] = out.copy();
            } else {
               this.slots[2].stackSize = this.slots[2].stackSize + out.stackSize;
            }
         }
      }
   }

   private void processLiquid() {
      Tuple.Pair<Integer, FluidStack> output = FluidBreederRecipes.getOutput(this.tanks[0].getTankType());
      this.tanks[0].setFill(this.tanks[0].getFill() - output.getKey());
      this.tanks[1].setFill(this.tanks[1].getFill() + output.getValue().fill);
   }

   public void doProgress() {
      if (this.canProcessSolid()) {
         this.progress = this.progress + this.neutronEnergy;
         if (this.progress > 10000.0) {
            this.processSolid();
            this.progress = 0.0;
            this.markDirty();
         }
      } else if (this.canProcessLiquid()) {
         this.progress = this.progress + this.neutronEnergy;
         if (this.progress > 10000.0) {
            this.processLiquid();
            this.progress = 0.0;
            this.markDirty();
         }
      } else {
         this.progress = 0.0;
      }
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      if (slot == 0) {
         return stack.getItem() instanceof IItemFluidIdentifier;
      } else {
         return slot == 1 ? OutgasserRecipes.getOutput(stack) != null : false;
      }
   }

   @Override
   public boolean canExtractItem(int slot, ItemStack itemStack, int side) {
      return slot == 2;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{1, 2};
   }

   @Override
   public void invalidate() {
      super.invalidate();
      if (!this.worldObj.isRemote && this.plasmaNode != null) {
         UniNodespace.destroyNode(this.worldObj, this.plasmaNode);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeDouble(this.neutronEnergySync);
      buf.writeDouble(this.progress);
      this.tanks[0].serialize(buf);
      this.tanks[1].serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.neutronEnergy = buf.readDouble();
      this.progress = buf.readDouble();
      this.tanks[0].deserialize(buf);
      this.tanks[1].deserialize(buf);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.progress = nbt.getDouble("progress");
      this.tanks[0].readFromNBT(nbt, "t0");
      this.tanks[1].readFromNBT(nbt, "t1");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setDouble("progress", this.progress);
      this.tanks[0].writeToNBT(nbt, "t0");
      this.tanks[1].writeToNBT(nbt, "t1");
   }

   @Override
   public boolean receivesFusionPower() {
      return false;
   }

   @Override
   public void receiveFusionPower(long fusionPower, double neutronPower, float r, float g, float b) {
      this.neutronEnergy = neutronPower;
      this.doProgress();
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0]};
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tanks[1]};
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerFusionBreeder(player.inventory, this);
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIFusionBreeder(player.inventory, this);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 2, this.yCoord, this.zCoord - 2, this.xCoord + 3, this.yCoord + 4, this.zCoord + 3);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_fusion_breeder";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getNeutronEnergy(Context context, Arguments args) {
      return new Object[]{this.neutronEnergySync};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getProgress(Context context, Arguments args) {
      return new Object[]{this.progress / 10000.0};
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
   public Object[] getCrafting(Context context, Arguments args) {
      ItemStack input = this.slots[1];
      String inputName = "";
      int inputSize = 0;
      if (input != null) {
         inputName = input.getUnlocalizedName();
         inputSize = input.stackSize;
      }

      ItemStack output = this.slots[2];
      String outputName = "";
      int outputSize = 0;
      if (output != null) {
         outputName = output.getUnlocalizedName();
         outputSize = output.stackSize;
      }

      return new Object[]{inputName, inputSize, outputName, outputSize};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInfo(Context context, Arguments args) {
      ItemStack input = this.slots[1];
      String inputName = "";
      int inputSize = 0;
      if (input != null) {
         inputName = input.getUnlocalizedName();
         inputSize = input.stackSize;
      }

      ItemStack output = this.slots[2];
      String outputName = "";
      int outputSize = 0;
      if (output != null) {
         outputName = output.getUnlocalizedName();
         outputSize = output.stackSize;
      }

      return new Object[]{
         this.neutronEnergySync,
         this.progress / 10000.0,
         this.tanks[0].getFill(),
         this.tanks[0].getMaxFill(),
         this.tanks[0].getTankType().getUnlocalizedName(),
         this.tanks[1].getFill(),
         this.tanks[1].getMaxFill(),
         this.tanks[1].getTankType().getUnlocalizedName(),
         inputName,
         inputSize,
         outputName,
         outputSize
      };
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String[] methods() {
      return new String[]{"getNeutronEnergy", "getProgress", "getFluid", "getCrafting", "getInfo"};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public Object[] invoke(String method, Context context, Arguments args) throws Exception {
      switch (method) {
         case "getNeutronEnergy":
            return this.getNeutronEnergy(context, args);
         case "getProgress":
            return this.getProgress(context, args);
         case "getFluid":
            return this.getFluid(context, args);
         case "getCrafting":
            return this.getCrafting(context, args);
         case "getInfo":
            return this.getInfo(context, args);
         default:
            throw new NoSuchMethodException();
      }
   }
}
