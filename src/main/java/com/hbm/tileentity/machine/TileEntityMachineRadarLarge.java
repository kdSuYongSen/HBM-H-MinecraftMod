package com.hbm.tileentity.machine;

import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.tileentity.IConfigurableMachine;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import java.io.IOException;
import net.minecraft.util.AxisAlignedBB;

public class TileEntityMachineRadarLarge extends TileEntityMachineRadarNT {
   public static int radarLargeRange = 3000;

   @Override
   public String getConfigName() {
      return "radar_large";
   }

   @Override
   public void readIfPresent(JsonObject obj) {
      radarLargeRange = IConfigurableMachine.grab(obj, "I:radarLargeRange", radarLargeRange);
   }

   @Override
   public void writeConfig(JsonWriter writer) throws IOException {
      writer.name("I:radarLargeRange").value(radarLargeRange);
   }

   @Override
   public int getRange() {
      return radarLargeRange;
   }

   @Override
   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.flare(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 5, this.yCoord, this.zCoord - 5, this.xCoord + 6, this.yCoord + 10, this.zCoord + 6);
      }

      return this.bb;
   }
}
