package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyProviderMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import api.hbm.tile.IInfoProviderEC;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.container.ContainerRadiolysis;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIRadiolysis;
import com.hbm.inventory.recipes.RadiolysisRecipes;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemRTGPellet;
import com.hbm.items.machine.ItemRTGPelletDepleted;
import com.hbm.lib.Library;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.RTGUtil;
import com.hbm.util.Tuple;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineRadiolysis
   extends TileEntityMachineBase
   implements IEnergyProviderMK2,
   IFluidStandardTransceiverMK2,
   IGUIProvider,
   IInfoProviderEC,
   IFluidCopiable {
   public long power;
   public static final int maxPower = 1000000;
   public int heat;
   public FluidTank[] tanks = new FluidTank[3];
   private static final int[] slot_io = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 12, 13};
   private static final int[] slot_rtg = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9};
   protected TilePort.PortDef[] cachedPorts;

   public TileEntityMachineRadiolysis() {
      super(15);
      this.tanks[0] = new FluidTank(Fluids.NONE, 2000);
      this.tanks[1] = new FluidTank(Fluids.NONE, 2000);
      this.tanks[2] = new FluidTank(Fluids.NONE, 2000);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.flare(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.radiolysis";
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack itemStack) {
      return i == 12 || i < 10 && itemStack.getItem() instanceof ItemRTGPellet;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return slot_io;
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i < 10 && itemStack.getItem() instanceof ItemRTGPelletDepleted || i == 13;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.heat = nbt.getInteger("heat");
      this.tanks[0].readFromNBT(nbt, "input");
      this.tanks[1].readFromNBT(nbt, "output1");
      this.tanks[2].readFromNBT(nbt, "output2");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setInteger("heat", this.heat);
      this.tanks[0].writeToNBT(nbt, "input");
      this.tanks[1].writeToNBT(nbt, "output1");
      this.tanks[2].writeToNBT(nbt, "output2");
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPOFIFO();
         this.power = Library.chargeItemsFromTE(this.slots, 14, this.power, 1000000L);
         this.heat = RTGUtil.updateRTGs(this.slots, slot_rtg);
         this.power = this.power + this.heat * 10;
         if (this.power > 1000000L) {
            this.power = 1000000L;
         }

         this.tanks[0].setType(10, 11, this.slots);
         this.setupTanks();
         if (this.heat > 100) {
            int crackTime = (int)Math.max(-0.1 * (this.heat - 100) + 30.0, 5.0);
            if (this.worldObj.getTotalWorldTime() % crackTime == 0L) {
               this.crack();
            }

            if (this.heat >= 200 && this.worldObj.getTotalWorldTime() % 100L == 0L) {
               this.sterilize();
            }
         }

         this.networkPackNT(50);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeInt(this.heat);
      this.tanks[0].serialize(buf);
      this.tanks[1].serialize(buf);
      this.tanks[2].serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.heat = buf.readInt();
      this.tanks[0].deserialize(buf);
      this.tanks[1].deserialize(buf);
      this.tanks[2].deserialize(buf);
   }

   private void crack() {
      Tuple.Pair<FluidStack, FluidStack> quart = RadiolysisRecipes.getRadiolysis(this.tanks[0].getTankType());
      if (quart != null) {
         int left = quart.getKey().fill;
         int right = quart.getValue().fill;
         if (this.tanks[0].getFill() >= 100 && this.hasSpace(left, right)) {
            this.tanks[0].setFill(this.tanks[0].getFill() - 100);
            this.tanks[1].setFill(this.tanks[1].getFill() + left);
            this.tanks[2].setFill(this.tanks[2].getFill() + right);
         }
      }
   }

   private boolean hasSpace(int left, int right) {
      return this.tanks[1].getFill() + left <= this.tanks[1].getMaxFill() && this.tanks[2].getFill() + right <= this.tanks[2].getMaxFill();
   }

   private void setupTanks() {
      Tuple.Pair<FluidStack, FluidStack> quart = RadiolysisRecipes.getRadiolysis(this.tanks[0].getTankType());
      if (quart != null) {
         this.tanks[1].setTankType(quart.getKey().type);
         this.tanks[2].setTankType(quart.getValue().type);
      } else {
         this.tanks[0].setTankType(Fluids.NONE);
         this.tanks[1].setTankType(Fluids.NONE);
         this.tanks[2].setTankType(Fluids.NONE);
      }
   }

   private void sterilize() {
      if (this.slots[12] != null) {
         if (this.slots[12].getItem() instanceof ItemFood && this.slots[12].getItem() != ModItems.pancake) {
            this.decrStackSize(12, 1);
         }

         if (!this.checkIfValid()) {
            return;
         }

         ItemStack output = this.slots[12].copy();
         output.stackSize = 1;
         if (this.slots[13] == null) {
            this.decrStackSize(12, output.stackSize);
            this.slots[13] = output;
            this.slots[13].stackTagCompound.removeTag("ntmContagion");
            if (this.slots[13].stackTagCompound.hasNoTags()) {
               this.slots[13].stackTagCompound = null;
            }
         } else if (this.slots[13].isItemEqual(output) && this.slots[13].stackSize + output.stackSize <= this.slots[13].getMaxStackSize()) {
            this.decrStackSize(12, output.stackSize);
            this.slots[13].stackSize = this.slots[13].stackSize + output.stackSize;
            if (this.slots[13].hasTagCompound()) {
               this.slots[13].stackTagCompound.removeTag("ntmContagion");
               if (this.slots[13].stackTagCompound.hasNoTags()) {
                  this.slots[13].stackTagCompound = null;
               }
            }
         }
      }
   }

   private boolean checkIfValid() {
      if (this.slots[12] == null) {
         return false;
      } else {
         return !this.slots[12].hasTagCompound() ? false : this.slots[12].getTagCompound().getBoolean("ntmContagion");
      }
   }

   @Override
   public void setPower(long power) {
      this.power = power;
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public long getMaxPower() {
      return 1000000L;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tanks[1], this.tanks[2]};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0]};
   }

   @Override
   public boolean canConnect(FluidType type, ForgeDirection dir) {
      return dir != ForgeDirection.UNKNOWN && dir != ForgeDirection.DOWN;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 3, this.zCoord + 2);
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerRadiolysis(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIRadiolysis(player.inventory, this);
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setDouble("output", this.heat * 10);
   }
}
