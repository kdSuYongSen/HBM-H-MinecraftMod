package com.hbm.tileentity.network.pneumatic;

import api.hbm.ntl.IPneumaticConnector;
import api.hbm.ntl.StackCache;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.uninos.UniNodespace;
import com.hbm.uninos.networkproviders.PneumaticNetworkProvider;
import com.hbm.util.fauxpointtwelve.BlockPos;

public abstract class TileEntityPneumaticMachineBase extends TileEntityMachineBase implements IPneumaticConnector, IGUIProvider {
   protected TileEntityPneumoTube.PneumaticNode node;
   public StackCache cache;

   public TileEntityPneumaticMachineBase(int slotCount) {
      super(slotCount);
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.node == null || this.node.expired) {
            if (this.cache != null) {
               this.cache.dissolveCache();
            }

            this.node = (TileEntityPneumoTube.PneumaticNode)UniNodespace.getNode(
               this.worldObj, this.xCoord, this.yCoord, this.zCoord, PneumaticNetworkProvider.THE_PROVIDER
            );
            if (this.node == null || this.node.expired) {
               this.node = (TileEntityPneumoTube.PneumaticNode)new TileEntityPneumoTube.PneumaticNode(new BlockPos(this.xCoord, this.yCoord, this.zCoord))
                  .setStandardConnections(this.xCoord, this.yCoord, this.zCoord);
               UniNodespace.createNode(this.worldObj, this.node);
            }
         }

         if (this.cache == null || this.cache.hasExpired) {
            this.cache = new StackCache(this.xCoord, this.yCoord, this.zCoord);
         }

         if (this.node != null && this.node.hasValidNet()) {
            this.node.net.addStackCache(this.cache);
         }
      }
   }

   @Override
   public void invalidate() {
      super.invalidate();
      if (!this.worldObj.isRemote && this.node != null) {
         UniNodespace.destroyNode(this.worldObj, this.xCoord, this.yCoord, this.zCoord, PneumaticNetworkProvider.THE_PROVIDER);
      }

      if (this.cache != null) {
         this.cache.dissolveCache();
      }
   }

   @Override
   public void onChunkUnload() {
      super.onChunkUnload();
      if (!this.worldObj.isRemote && this.node != null) {
         UniNodespace.destroyNode(this.worldObj, this.xCoord, this.yCoord, this.zCoord, PneumaticNetworkProvider.THE_PROVIDER);
      }

      if (this.cache != null) {
         this.cache.dissolveCache();
      }
   }
}
