package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Flammable;
import com.hbm.inventory.fluid.trait.FluidTrait;
import com.hbm.inventory.fluid.trait.FluidTraitSimple;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineDrain extends TileEntityLoadedBase implements IFluidStandardReceiverMK2, IBufPacketReceiver, IFluidCopiable {
   public FluidTank tank;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityMachineDrain() {
      this.tank = new FluidTank(Fluids.NONE, 2000);
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupFluidPorts(this.getPorts());
         this.updatePortFIFO();
         this.networkPackNT(50);
         if (this.tank.getFill() > 0) {
            if (this.tank.getTankType().hasTrait(FluidTraitSimple.FT_Amat.class)) {
               this.worldObj.newExplosion(null, this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, 10.0F, true, true);
               return;
            }

            int toSpill = Math.max(this.tank.getFill() / 2, 1);
            this.tank.setFill(this.tank.getFill() - toSpill);
            FluidTrait.onRelease(
               this.worldObj, this.xCoord, this.yCoord, this.zCoord, this.tank.getTankType(), this.tank, FluidTrait.FluidReleaseType.SPILL, toSpill
            );
            if (toSpill >= 100
               && this.worldObj.rand.nextInt(20) == 0
               && this.tank.getTankType().hasTrait(FluidTraitSimple.FT_Liquid.class)
               && this.tank.getTankType().hasTrait(FluidTraitSimple.FT_Viscous.class)
               && this.tank.getTankType().hasTrait(FT_Flammable.class)) {
               ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
               Vec3 start = Vec3.createVectorHelper(this.xCoord + 0.5 - dir.offsetX * 3, this.yCoord + 0.5, this.zCoord + 0.5 - dir.offsetZ * 3);
               Vec3 end = start.addVector(this.worldObj.rand.nextGaussian() * 5.0, -25.0, this.worldObj.rand.nextGaussian() * 5.0);
               MovingObjectPosition mop = this.worldObj.func_147447_a(start, end, false, true, false);
               if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK && mop.sideHit == 1) {
                  Block block = this.worldObj.getBlock(mop.blockX, mop.blockY + 1, mop.blockZ);
                  if (!block.getMaterial().isLiquid()
                     && block.isReplaceable(this.worldObj, mop.blockX, mop.blockY + 1, mop.blockZ)
                     && ModBlocks.oil_spill.canPlaceBlockAt(this.worldObj, mop.blockX, mop.blockY + 1, mop.blockZ)) {
                     this.worldObj.setBlock(mop.blockX, mop.blockY + 1, mop.blockZ, ModBlocks.oil_spill);
                  }
               }
            }
         }
      } else if (this.tank.getFill() > 0 && MainRegistry.proxy.me().getDistance(this.xCoord, this.yCoord, this.zCoord) < 100.0) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         NBTTagCompound data = new NBTTagCompound();
         if (this.tank.getTankType().hasTrait(FluidTraitSimple.FT_Gaseous.class)) {
            data.setString("type", "tower");
            data.setFloat("lift", 0.5F);
            data.setFloat("base", 0.375F);
            data.setFloat("max", 3.0F);
            data.setInteger("life", 100 + this.worldObj.rand.nextInt(50));
         } else {
            data.setString("type", "splash");
         }

         data.setInteger("color", this.tank.getTankType().getColor());
         data.setDouble("posX", this.xCoord + 0.5 - dir.offsetX * 2.5);
         data.setDouble("posZ", this.zCoord + 0.5 - dir.offsetZ * 2.5);
         data.setDouble("posY", this.yCoord + 0.5);
         MainRegistry.proxy.effectNT(data);
      }
   }

   public DirPos[] getConPos() {
      ForgeDirection dir0 = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection dir1 = dir0.getRotation(ForgeDirection.UP);
      ForgeDirection dir2 = dir0.getRotation(ForgeDirection.DOWN);
      return new DirPos[]{
         new DirPos(this.xCoord + dir0.offsetX, this.yCoord, this.zCoord + dir0.offsetZ, dir0),
         new DirPos(this.xCoord + dir1.offsetX, this.yCoord, this.zCoord + dir1.offsetZ, dir1),
         new DirPos(this.xCoord + dir2.offsetX, this.yCoord, this.zCoord + dir2.offsetZ, dir2)
      };
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir0 = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection dir1 = dir0.getRotation(ForgeDirection.UP);
         ForgeDirection dir2 = dir0.getRotation(ForgeDirection.DOWN);
         this.cachedPorts = new TilePort.PortDef[]{TilePort.PortDef.make(this.xCoord, this.yCoord, this.zCoord, dir0, dir1, dir2)};
      }

      return this.cachedPorts;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.tank.readFromNBT(nbt, "t");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.tank.writeToNBT(nbt, "t");
   }

   @Override
   public void serialize(ByteBuf buf) {
      this.tank.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.tank.deserialize(buf);
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public IEnergyReceiverMK2.ConnectionPriority getFluidPriority() {
      return IEnergyReceiverMK2.ConnectionPriority.LOW;
   }

   @Override
   public boolean canConnect(FluidType type, ForgeDirection dir) {
      return dir != ForgeDirection.UP && dir != ForgeDirection.DOWN;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 2, this.yCoord, this.zCoord - 2, this.xCoord + 3, this.yCoord + 1, this.zCoord + 3);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public FluidTank getTankToPaste() {
      return this.tank;
   }
}
