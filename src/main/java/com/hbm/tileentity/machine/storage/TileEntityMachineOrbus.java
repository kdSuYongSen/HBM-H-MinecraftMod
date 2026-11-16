package com.hbm.tileentity.machine.storage;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.lib.Library;
import com.hbm.tileentity.TilePort;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineOrbus extends TileEntityBarrel {
   AxisAlignedBB bb = null;

   public TileEntityMachineOrbus() {
      super(512000);
   }

   @Override
   public String getName() {
      return "container.orbus";
   }

   @Override
   public long getReceiverSpeed(FluidType type, int pressure) {
      return this.mode != 0 && this.mode != 1 ? 0L : Math.max(1000, (this.tank.getMaxFill() - this.tank.getFill()) / 100);
   }

   @Override
   public long getProviderSpeed(FluidType type, int pressure) {
      return this.mode != 1 && this.mode != 2 ? 0L : Math.max(1000, this.tank.getFill() / 100);
   }

   @Override
   public void checkFluidInteraction() {
   }

   @Override
   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getOpposite();
         ForgeDirection rot = dir.getRotation(ForgeDirection.DOWN);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord, this.yCoord, this.zCoord, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord + dir.offsetX, this.yCoord, this.zCoord + dir.offsetZ, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord + rot.offsetX, this.yCoord, this.zCoord + rot.offsetZ, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord + dir.offsetX + rot.offsetX, this.yCoord, this.zCoord + dir.offsetZ + rot.offsetZ, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord, this.yCoord + 4, this.zCoord, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord + dir.offsetX, this.yCoord + 4, this.zCoord + dir.offsetZ, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord + rot.offsetX, this.yCoord + 4, this.zCoord + rot.offsetZ, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord + dir.offsetX + rot.offsetX, this.yCoord + 4, this.zCoord + dir.offsetZ + rot.offsetZ, Library.POS_Y)
         };
      }

      return this.cachedPorts;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 2, this.yCoord, this.zCoord - 2, this.xCoord + 3, this.yCoord + 5, this.zCoord + 3);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
