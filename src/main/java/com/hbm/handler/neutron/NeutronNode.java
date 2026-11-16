package com.hbm.handler.neutron;

import com.hbm.util.fauxpointtwelve.BlockPos;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.tileentity.TileEntity;

public abstract class NeutronNode {
   protected NeutronStream.NeutronType type;
   protected BlockPos pos;
   protected TileEntity tile;
   protected Map<String, Object> data = new HashMap<>();

   public NeutronNode(TileEntity tile, NeutronStream.NeutronType type) {
      this.type = type;
      this.tile = tile;
      this.pos = new BlockPos(tile);
   }
}
