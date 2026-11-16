package com.hbm.tileentity.machine.storage;

import com.hbm.lib.Library;
import com.hbm.tileentity.TilePort;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.util.AxisAlignedBB;

@Deprecated
public class TileEntityMachineBAT9000 extends TileEntityBarrel {
   AxisAlignedBB bb = null;

   public TileEntityMachineBAT9000() {
      super(2048000);
   }

   @Override
   public String getName() {
      return "container.bat9000";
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
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + 1, this.yCoord, this.zCoord + 2, Library.POS_Z),
            TilePort.PortDef.make(this.xCoord - 1, this.yCoord, this.zCoord + 2, Library.POS_Z),
            TilePort.PortDef.make(this.xCoord + 1, this.yCoord, this.zCoord - 2, Library.NEG_Z),
            TilePort.PortDef.make(this.xCoord - 1, this.yCoord, this.zCoord - 2, Library.NEG_Z),
            TilePort.PortDef.make(this.xCoord + 2, this.yCoord, this.zCoord + 1, Library.POS_X),
            TilePort.PortDef.make(this.xCoord - 2, this.yCoord, this.zCoord + 1, Library.NEG_X),
            TilePort.PortDef.make(this.xCoord + 2, this.yCoord, this.zCoord - 1, Library.POS_X),
            TilePort.PortDef.make(this.xCoord - 2, this.yCoord, this.zCoord - 1, Library.NEG_X)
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
