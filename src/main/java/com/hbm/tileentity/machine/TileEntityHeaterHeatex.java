package com.hbm.tileentity.machine;

import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import api.hbm.redstoneoverradio.IRORValueProvider;
import api.hbm.tile.IHeatSource;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerHeaterHeatex;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Coolable;
import com.hbm.inventory.gui.GUIHeaterHeatex;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityHeaterHeatex
   extends TileEntityMachineBase
   implements IHeatSource,
   IFluidStandardTransceiverMK2,
   IGUIProvider,
   IControlReceiver,
   IFluidCopiable,
   IRORValueProvider {
   public FluidTank[] tanks;
   public int amountToCool = 24000;
   public int tickDelay = 1;
   public int heatEnergy;
   ByteBuf buf;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityHeaterHeatex() {
      super(1);
      this.tanks = new FluidTank[2];
      this.tanks[0] = new FluidTank(Fluids.COOLANT_HOT, 24000);
      this.tanks[1] = new FluidTank(Fluids.COOLANT, 24000);
   }

   @Override
   public String getName() {
      return "container.heaterHeatex";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupFluidPorts(this.getPorts());
         this.updatePortFIFO();
         if (this.buf != null) {
            this.buf.release();
         }

         this.buf = Unpooled.buffer();
         this.tanks[0].setType(0, this.slots);
         this.setupTanks();
         this.heatEnergy = (int)(this.heatEnergy * 0.999);
         this.tanks[0].serialize(this.buf);
         this.tryConvert();
         this.tanks[1].serialize(this.buf);
         this.networkPackNT(25);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeBytes(this.buf);
      buf.writeInt(this.heatEnergy);
      buf.writeInt(this.amountToCool);
      buf.writeInt(this.tickDelay);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.tanks[0].deserialize(buf);
      this.tanks[1].deserialize(buf);
      this.heatEnergy = buf.readInt();
      this.amountToCool = buf.readInt();
      this.tickDelay = buf.readInt();
   }

   protected void setupTanks() {
      if (this.tanks[0].getTankType().hasTrait(FT_Coolable.class)) {
         FT_Coolable trait = this.tanks[0].getTankType().getTrait(FT_Coolable.class);
         if (trait.getEfficiency(FT_Coolable.CoolingType.HEATEXCHANGER) > 0.0) {
            this.tanks[1].setTankType(trait.coolsTo);
            return;
         }
      }

      this.tanks[0].setTankType(Fluids.NONE);
      this.tanks[1].setTankType(Fluids.NONE);
   }

   protected void tryConvert() {
      if (this.tanks[0].getTankType().hasTrait(FT_Coolable.class)) {
         if (this.tickDelay < 1) {
            this.tickDelay = 1;
         }

         if (this.worldObj.getTotalWorldTime() % this.tickDelay == 0L) {
            FT_Coolable trait = this.tanks[0].getTankType().getTrait(FT_Coolable.class);
            int inputOps = this.tanks[0].getFill() / trait.amountReq;
            int outputOps = (this.tanks[1].getMaxFill() - this.tanks[1].getFill()) / trait.amountProduced;
            int opCap = this.amountToCool;
            int ops = Math.min(inputOps, Math.min(outputOps, opCap));
            this.tanks[0].setFill(this.tanks[0].getFill() - trait.amountReq * ops);
            this.tanks[1].setFill(this.tanks[1].getFill() + trait.amountProduced * ops);
            this.heatEnergy = (int)(this.heatEnergy + trait.heatEnergy * ops * trait.getEfficiency(FT_Coolable.CoolingType.HEATEXCHANGER));
            this.markChanged();
         }
      }
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + dir.offsetX + rot.offsetX, this.yCoord, this.zCoord + dir.offsetZ + rot.offsetZ, dir),
            TilePort.PortDef.make(this.xCoord + dir.offsetX - rot.offsetX, this.yCoord, this.zCoord + dir.offsetZ - rot.offsetZ, dir),
            TilePort.PortDef.make(this.xCoord - dir.offsetX + rot.offsetX, this.yCoord, this.zCoord - dir.offsetZ + rot.offsetZ, dir.getOpposite()),
            TilePort.PortDef.make(this.xCoord - dir.offsetX - rot.offsetX, this.yCoord, this.zCoord - dir.offsetZ - rot.offsetZ, dir.getOpposite())
         };
      }

      return this.cachedPorts;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.tanks[0].readFromNBT(nbt, "0");
      this.tanks[1].readFromNBT(nbt, "1");
      this.heatEnergy = nbt.getInteger("heatEnergy");
      this.amountToCool = nbt.getInteger("toCool");
      this.tickDelay = nbt.getInteger("delay");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.tanks[0].writeToNBT(nbt, "0");
      this.tanks[1].writeToNBT(nbt, "1");
      nbt.setInteger("heatEnergy", this.heatEnergy);
      nbt.setInteger("toCool", this.amountToCool);
      nbt.setInteger("delay", this.tickDelay);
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

   @Override
   public boolean canConnect(FluidType type, ForgeDirection dir) {
      ForgeDirection facing = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      return dir == facing || dir == facing.getOpposite();
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerHeaterHeatex(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIHeaterHeatex(player.inventory, this);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 1, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return player.getDistance(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) < 16.0;
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("toCool")) {
         this.amountToCool = MathHelper.clamp_int(data.getInteger("toCool"), 1, this.tanks[0].getMaxFill());
      }

      if (data.hasKey("delay")) {
         this.tickDelay = Math.max(data.getInteger("delay"), 1);
      }

      this.markChanged();
   }

   @Override
   public NBTTagCompound getSettings(World world, int x, int y, int z) {
      NBTTagCompound nbt = new NBTTagCompound();
      nbt.setInteger("toCool", this.amountToCool);
      if (this.getFluidIDToCopy().length > 0) {
         nbt.setIntArray("fluidID", this.getFluidIDToCopy());
      }

      return nbt;
   }

   @Override
   public void pasteSettings(NBTTagCompound nbt, int index, World world, EntityPlayer player, int x, int y, int z) {
      int[] ids = nbt.getIntArray("fluidID");
      if (ids.length > 0) {
         int id = ids[index];
         this.tanks[0].setTankType(Fluids.fromID(id));
      }

      if (nbt.hasKey("toCool")) {
         this.amountToCool = nbt.getInteger("toCool");
      }
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:hotfluid", "VAL:coldfluid", "VAL:heat"};
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:hotfluid".equals(name)) {
         return "" + this.tanks[0].getFill();
      } else if ("VAL:coldfluid".equals(name)) {
         return "" + this.tanks[1].getFill();
      } else {
         return "VAL:heat".equals(name) ? "" + this.heatEnergy : null;
      }
   }
}
