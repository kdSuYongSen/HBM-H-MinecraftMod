package com.hbm.tileentity.machine.storage;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.fauxpointtwelve.BlockPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineBigAssTank extends TileEntityBarrel {
   AxisAlignedBB bb = null;

   public TileEntityMachineBigAssTank() {
      super(16000000);
   }

   @Override
   public String getName() {
      return "container.bigAssTank";
   }

   @Override
   public long getReceiverSpeed(FluidType type, int pressure) {
      return this.mode != 0 && this.mode != 1 ? 0L : Math.max(50000, (this.tank.getMaxFill() - this.tank.getFill()) / 100);
   }

   @Override
   public long getProviderSpeed(FluidType type, int pressure) {
      return this.mode != 1 && this.mode != 2 ? 0L : Math.max(50000, this.tank.getFill() / 100);
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.checkTilt(TileEntityLoadedBase.TiltType.UNAVOIDABLE, true);
      }

      super.updateEntity();
   }

   @Override
   public int getFloorCount() {
      return 16;
   }

   @Override
   public BlockPos getFloorPosFromIndex(int index) {
      return this.standardFloor7x7(index);
   }

   @Override
   public void checkFluidInteraction() {
      if (this.tank.getTankType().isAntimatter()) {
         this.worldObj.func_147480_a(this.xCoord, this.yCoord, this.zCoord, false);
         this.worldObj.newExplosion(null, this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, 10.0F, true, true);
      }
   }

   @Override
   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 6, this.yCoord, this.zCoord + dir.offsetZ * 6, dir),
            TilePort.PortDef.make(this.xCoord - dir.offsetX * 6, this.yCoord, this.zCoord - dir.offsetZ * 6, dir.getOpposite())
         };
      }

      return this.cachedPorts;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 6, this.yCoord, this.zCoord - 6, this.xCoord + 7, this.yCoord + 5, this.zCoord + 7);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
