package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyProviderMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Coolable;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.IConfigurableMachine;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntitySteamEngine
   extends TileEntityLoadedBase
   implements IEnergyProviderMK2,
   IFluidStandardTransceiverMK2,
   IBufPacketReceiver,
   IConfigurableMachine,
   IFluidCopiable {
   public long powerBuffer;
   public float rotor;
   public float lastRotor;
   private float syncRotor;
   public FluidTank[] tanks;
   private int turnProgress;
   private float acceleration = 0.0F;
   private static int steamCap = 2000;
   private static int ldsCap = 20;
   private static double efficiency = 0.85;
   protected ByteBuf buf;
   protected TilePort.PortDef[] cachedPorts;

   public TileEntitySteamEngine() {
      this.tanks = new FluidTank[2];
      this.tanks[0] = new FluidTank(Fluids.STEAM, steamCap);
      this.tanks[1] = new FluidTank(Fluids.SPENTSTEAM, ldsCap);
   }

   @Override
   public String getConfigName() {
      return "steamengine";
   }

   @Override
   public void readIfPresent(JsonObject obj) {
      steamCap = IConfigurableMachine.grab(obj, "I:steamCap", steamCap);
      ldsCap = IConfigurableMachine.grab(obj, "I:ldsCap", ldsCap);
      efficiency = IConfigurableMachine.grab(obj, "D:efficiency", efficiency);
   }

   @Override
   public void writeConfig(JsonWriter writer) throws IOException {
      writer.name("I:steamCap").value(steamCap);
      writer.name("I:ldsCap").value(ldsCap);
      writer.name("D:efficiency").value(efficiency);
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPOFIFO();
         if (this.buf != null) {
            this.buf.release();
         }

         this.buf = Unpooled.buffer();
         this.powerBuffer = 0L;
         this.tanks[0].setTankType(Fluids.STEAM);
         this.tanks[1].setTankType(Fluids.SPENTSTEAM);
         this.tanks[0].serialize(this.buf);
         FT_Coolable trait = this.tanks[0].getTankType().getTrait(FT_Coolable.class);
         double eff = trait.getEfficiency(FT_Coolable.CoolingType.TURBINE) * efficiency;
         int inputOps = this.tanks[0].getFill() / trait.amountReq;
         int outputOps = (this.tanks[1].getMaxFill() - this.tanks[1].getFill()) / trait.amountProduced;
         int ops = Math.min(inputOps, outputOps);
         this.tanks[0].setFill(this.tanks[0].getFill() - ops * trait.amountReq);
         this.tanks[1].setFill(this.tanks[1].getFill() + ops * trait.amountProduced);
         this.powerBuffer = (long)(this.powerBuffer + ops * trait.heatEnergy * eff);
         if (ops > 0) {
            this.acceleration += 0.1F;
         } else {
            this.acceleration -= 0.1F;
         }

         this.acceleration = MathHelper.clamp_float(this.acceleration, 0.0F, 40.0F);
         this.rotor = this.rotor + this.acceleration;
         if (this.rotor >= 360.0) {
            this.rotor = (float)(this.rotor - 360.0);
            this.worldObj
               .playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:block.steamEngineOperate", this.getVolume(1.0F), 0.5F + this.acceleration / 80.0F);
         }

         this.buf.writeLong(this.powerBuffer);
         this.buf.writeFloat(this.rotor);
         this.tanks[1].serialize(this.buf);
         this.networkPackNT(150);
      } else {
         this.lastRotor = this.rotor;
         if (this.turnProgress > 0) {
            double d = MathHelper.wrapAngleTo180_double((double)this.syncRotor - this.rotor);
            this.rotor = (float)(this.rotor + d / this.turnProgress);
            this.turnProgress--;
         } else {
            this.rotor = this.syncRotor;
         }
      }
   }

   protected DirPos[] getConPos() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      return new DirPos[]{
         new DirPos(this.xCoord + rot.offsetX * 2, this.yCoord + 1, this.zCoord + rot.offsetZ * 2, rot),
         new DirPos(this.xCoord + rot.offsetX * 2 + dir.offsetX, this.yCoord + 1, this.zCoord + rot.offsetZ * 2 + dir.offsetZ, rot),
         new DirPos(this.xCoord + rot.offsetX * 2 - dir.offsetX, this.yCoord + 1, this.zCoord + rot.offsetZ * 2 - dir.offsetZ, rot)
      };
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + rot.offsetX * 1, this.yCoord + 1, this.zCoord + rot.offsetZ * 1, rot),
            TilePort.PortDef.make(this.xCoord + rot.offsetX * 1 + dir.offsetX, this.yCoord + 1, this.zCoord + rot.offsetZ * 1 + dir.offsetZ, rot),
            TilePort.PortDef.make(this.xCoord + rot.offsetX * 1 - dir.offsetX, this.yCoord + 1, this.zCoord + rot.offsetZ * 1 - dir.offsetZ, rot)
         };
      }

      return this.cachedPorts;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.powerBuffer = nbt.getLong("powerBuffer");
      this.acceleration = nbt.getFloat("acceleration");
      this.tanks[0].readFromNBT(nbt, "s");
      this.tanks[1].readFromNBT(nbt, "w");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("powerBuffer", this.powerBuffer);
      nbt.setFloat("acceleration", this.acceleration);
      this.tanks[0].writeToNBT(nbt, "s");
      this.tanks[1].writeToNBT(nbt, "w");
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public boolean canConnect(ForgeDirection dir) {
      return dir != ForgeDirection.UP && dir != ForgeDirection.DOWN && dir != ForgeDirection.UNKNOWN;
   }

   @Override
   public long getPower() {
      return this.powerBuffer;
   }

   @Override
   public long getMaxPower() {
      return this.powerBuffer;
   }

   @Override
   public void setPower(long power) {
      this.powerBuffer = power;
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
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeBytes(this.buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.tanks[0].deserialize(buf);
      this.powerBuffer = buf.readLong();
      this.syncRotor = buf.readFloat();
      this.tanks[1].deserialize(buf);
      this.turnProgress = 3;
   }

   @Override
   public FluidTank getTankToPaste() {
      return null;
   }
}
