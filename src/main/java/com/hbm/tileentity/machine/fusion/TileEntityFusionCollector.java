package com.hbm.tileentity.machine.fusion;

import com.hbm.uninos.GenNode;
import com.hbm.uninos.UniNodespace;
import com.hbm.uninos.networkproviders.PlasmaNetworkProvider;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityFusionCollector extends TileEntity {
   protected GenNode plasmaNode;
   AxisAlignedBB bb = null;

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.plasmaNode == null || this.plasmaNode.expired) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getOpposite();
            this.plasmaNode = UniNodespace.getNode(
               this.worldObj, this.xCoord + dir.offsetX * 2, this.yCoord + 2, this.zCoord + dir.offsetZ * 2, PlasmaNetworkProvider.THE_PROVIDER
            );
            if (this.plasmaNode == null) {
               this.plasmaNode = new GenNode<>(
                     PlasmaNetworkProvider.THE_PROVIDER, new BlockPos(this.xCoord + dir.offsetX * 2, this.yCoord + 2, this.zCoord + dir.offsetZ * 2)
                  )
                  .setConnections(new DirPos(this.xCoord + dir.offsetX * 3, this.yCoord + 2, this.zCoord + dir.offsetZ * 3, dir));
               UniNodespace.createNode(this.worldObj, this.plasmaNode);
            }
         }

         if (this.plasmaNode != null && this.plasmaNode.hasValidNet()) {
            this.plasmaNode.net.addReceiver(this);
         }
      }
   }

   public void invalidate() {
      super.invalidate();
      if (!this.worldObj.isRemote && this.plasmaNode != null) {
         UniNodespace.destroyNode(this.worldObj, this.plasmaNode);
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 2, this.yCoord, this.zCoord - 2, this.xCoord + 3, this.yCoord + 4, this.zCoord + 3);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
