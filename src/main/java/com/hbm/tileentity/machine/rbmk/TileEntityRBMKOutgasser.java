package com.hbm.tileentity.machine.rbmk;

import api.hbm.fluidmk2.IFluidStandardSenderMK2;
import com.hbm.blocks.ModBlocks;
import com.hbm.entity.projectile.EntityRBMKDebris;
import com.hbm.handler.CompatHandler;
import com.hbm.handler.neutron.NeutronStream;
import com.hbm.handler.neutron.RBMKNeutronHandler;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.container.ContainerRBMKOutgasser;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIRBMKOutgasser;
import com.hbm.inventory.recipes.OutgasserRecipes;
import com.hbm.module.portmanager.ModulePortManFluidAdaptive;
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
import net.minecraft.world.World;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityRBMKOutgasser
   extends TileEntityRBMKSlottedBase
   implements IRBMKFluxReceiver,
   IFluidStandardSenderMK2,
   SimpleComponent,
   CompatHandler.OCComponent {
   public FluidTank gas = new FluidTank(Fluids.TRITIUM, 64000);
   public double progress;
   public static final int duration = 10000;
   protected ModulePortManFluidAdaptive ports = new ModulePortManFluidAdaptive(this).setOutputTanks(this.gas);

   public TileEntityRBMKOutgasser() {
      super(2);
   }

   @Override
   public String getName() {
      return "container.rbmkOutgasser";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.ports
            .update(
               this.worldObj.getBlock(this.xCoord, this.yCoord - 2, this.zCoord) == ModBlocks.rbmk_loader
                  ? this.getPortsClassicLoader()
                  : (
                     this.worldObj.getBlock(this.xCoord, this.yCoord - 1, this.zCoord) == ModBlocks.rbmk_loader
                        ? this.getPortsCloseLoader()
                        : this.getPortsNoLoader()
                  )
            );
         if (!this.canProcess()) {
            this.progress = 0.0;
         }
      }

      super.updateEntity();
   }

   @Override
   public void receiveFlux(NeutronStream stream) {
      if (this.canProcess()) {
         double efficiency = Math.min(1.0 - stream.fluxRatio * 0.8, 1.0);
         this.progress = this.progress + stream.fluxQuantity * efficiency * RBMKDials.getOutgasserMod(this.worldObj);
         if (this.progress > 10000.0) {
            this.process();
            this.markDirty();
         }
      }
   }

   public boolean canProcess() {
      if (this.slots[0] == null) {
         return false;
      } else {
         OutgasserRecipes.OutgasserRecipe output = OutgasserRecipes.getOutput(this.slots[0]);
         if (output == null) {
            return false;
         } else if (output.fusionOnly) {
            return false;
         } else {
            FluidStack fluid = output.liquidOutput;
            if (fluid != null) {
               if (this.gas.getTankType() != fluid.type && this.gas.getFill() > 0) {
                  return false;
               }

               this.gas.setTankType(fluid.type);
               if (this.gas.getFill() + fluid.fill > this.gas.getMaxFill()) {
                  return false;
               }
            }

            ItemStack out = output.solidOutput;
            return this.slots[1] != null && out != null
               ? this.slots[1].getItem() == out.getItem()
                  && this.slots[1].getItemDamage() == out.getItemDamage()
                  && this.slots[1].stackSize + out.stackSize <= this.slots[1].getMaxStackSize()
               : true;
         }
      }
   }

   private void process() {
      OutgasserRecipes.OutgasserRecipe output = OutgasserRecipes.getOutput(this.slots[0]);
      this.decrStackSize(0, 1);
      this.progress = 0.0;
      if (output.liquidOutput != null) {
         this.gas.setFill(this.gas.getFill() + output.liquidOutput.fill);
      }

      ItemStack out = output.solidOutput;
      if (out != null) {
         if (this.slots[1] == null) {
            this.slots[1] = out.copy();
         } else {
            this.slots[1].stackSize = this.slots[1].stackSize + out.stackSize;
         }
      }
   }

   @Override
   public void onMelt(int reduce) {
      int count = 4 + this.worldObj.rand.nextInt(2);

      for (int i = 0; i < count; i++) {
         this.spawnDebris(EntityRBMKDebris.DebrisType.BLANK);
      }

      super.onMelt(reduce);
   }

   @Override
   public RBMKNeutronHandler.RBMKType getRBMKType() {
      return RBMKNeutronHandler.RBMKType.OUTGASSER;
   }

   @Override
   public TileEntityRBMKConsole.ColumnType getConsoleType() {
      return TileEntityRBMKConsole.ColumnType.OUTGASSER;
   }

   @Override
   public NBTTagCompound getNBTForConsole() {
      NBTTagCompound data = new NBTTagCompound();
      data.setInteger("gas", this.gas.getFill());
      data.setInteger("maxGas", this.gas.getMaxFill());
      data.setShort("type", (short)this.gas.getTankType().getID());
      data.setDouble("progress", this.progress);
      return data;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.progress = nbt.getDouble("progress");
      this.gas.readFromNBT(nbt, "gas");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setDouble("progress", this.progress);
      this.gas.writeToNBT(nbt, "gas");
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      this.gas.serialize(buf);
      buf.writeDouble(this.progress);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.gas.deserialize(buf);
      this.progress = buf.readDouble();
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack itemStack) {
      return OutgasserRecipes.getOutput(itemStack) != null && i == 0;
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i == 1;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int p_94128_1_) {
      return new int[]{0, 1};
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.gas};
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.gas};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "rbmk_outgasser";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getGas(Context context, Arguments args) {
      return new Object[]{this.gas.getFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getGasMax(Context context, Arguments args) {
      return new Object[]{this.gas.getMaxFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getGasType(Context context, Arguments args) {
      return new Object[]{this.gas.getTankType().getName()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getProgress(Context context, Arguments args) {
      return new Object[]{this.progress};
   }

   @Callback(
      direct = true,
      doc = "Returns the unlocalized name and size of the stack that the outgasser is crafting (the input), or nil, nil if there is no stack"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getCrafting(Context context, Arguments args) {
      return this.slots[0] == null ? new Object[]{"", 0} : new Object[]{this.slots[0].getUnlocalizedName(), this.slots[0].stackSize};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getCoordinates(Context context, Arguments args) {
      return new Object[]{this.xCoord, this.yCoord, this.zCoord};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInfo(Context context, Arguments args) {
      ItemStack input = this.slots[0];
      return input != null
         ? new Object[]{
            this.gas.getFill(),
            this.gas.getMaxFill(),
            this.progress,
            this.gas.getTankType().getID(),
            this.xCoord,
            this.yCoord,
            this.zCoord,
            input.getUnlocalizedName(),
            input.stackSize
         }
         : new Object[]{this.gas.getFill(), this.gas.getMaxFill(), this.progress, this.gas.getTankType().getID(), this.xCoord, this.yCoord, this.zCoord, "", 0};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerRBMKOutgasser(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIRBMKOutgasser(player.inventory, this);
   }
}
