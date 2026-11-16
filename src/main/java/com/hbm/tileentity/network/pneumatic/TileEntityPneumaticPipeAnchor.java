package com.hbm.tileentity.network.pneumatic;

import api.hbm.ntl.IPneumaticConnector;
import com.hbm.tileentity.network.TileEntityPipelineBase;
import com.hbm.uninos.UniNodespace;
import com.hbm.uninos.networkproviders.PneumaticNetworkProvider;
import com.hbm.util.fauxpointtwelve.BlockPos;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityPneumaticPipeAnchor extends TileEntityPipelineBase implements IPneumaticConnector {
   protected TileEntityPneumoTube.PneumaticNode node;

   @Override
   public TileEntityPipelineBase.NetworkType getNetworkType() {
      return TileEntityPipelineBase.NetworkType.PNEUMATIC;
   }

   @Override
   public boolean canConnectPneumatic(ForgeDirection dir) {
      return this.getOppositeDir() == dir;
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.updateNode();
      }
   }

   @Override
   protected void addNodeConnection(int x, int y, int z) {
      this.updateNode();
      this.linkNode(this.node, x, y, z);
   }

   @Override
   protected void destroyNode(int x, int y, int z) {
      UniNodespace.destroyNode(this.worldObj, x, y, z, PneumaticNetworkProvider.THE_PROVIDER);
   }

   private void updateNode() {
      this.node = this.ensureNode(
         this.node,
         PneumaticNetworkProvider.THE_PROVIDER,
         () -> this.initNode(new TileEntityPneumoTube.PneumaticNode(new BlockPos(this.xCoord, this.yCoord, this.zCoord)))
      );
   }
}
