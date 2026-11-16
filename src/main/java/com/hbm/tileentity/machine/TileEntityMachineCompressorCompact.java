package com.hbm.tileentity.machine;

import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import net.minecraft.util.AxisAlignedBB;

public class TileEntityMachineCompressorCompact extends TileEntityMachineCompressorBase {
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   @Override
   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.condenser(this.xCoord, this.yCoord, this.zCoord, this.getBlockMetadata());
      }

      return this.cachedPorts;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 3, this.yCoord, this.zCoord - 3, this.xCoord + 4, this.yCoord + 3, this.zCoord + 4);
      }

      return this.bb;
   }
}
