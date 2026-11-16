package com.hbm.tileentity.machine.fusion;

import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.uninos.GenNode;
import com.hbm.uninos.UniNodespace;
import com.hbm.uninos.networkproviders.KlystronNetwork;
import com.hbm.uninos.networkproviders.KlystronNetworkProvider;
import com.hbm.uninos.networkproviders.PlasmaNetworkProvider;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityFusionCoupler extends TileEntityLoadedBase implements IFusionPowerReceiver {
   protected GenNode klystronNode;
   protected GenNode plasmaNode;
   AxisAlignedBB bb = null;

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getOpposite();
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         if (this.klystronNode == null || this.klystronNode.expired) {
            this.klystronNode = UniNodespace.getNode(
               this.worldObj, this.xCoord + rot.offsetX, this.yCoord + 2, this.zCoord + rot.offsetZ, KlystronNetworkProvider.THE_PROVIDER
            );
            if (this.klystronNode == null) {
               this.klystronNode = new GenNode<>(
                     KlystronNetworkProvider.THE_PROVIDER, new BlockPos(this.xCoord + rot.offsetX, this.yCoord + 2, this.zCoord + rot.offsetZ)
                  )
                  .setConnections(new DirPos(this.xCoord + rot.offsetX * 2, this.yCoord + 2, this.zCoord + rot.offsetZ * 2, rot));
               UniNodespace.createNode(this.worldObj, this.klystronNode);
            }
         }

         if (this.plasmaNode == null || this.plasmaNode.expired) {
            this.plasmaNode = UniNodespace.getNode(
               this.worldObj, this.xCoord - rot.offsetX, this.yCoord + 2, this.zCoord - rot.offsetZ, PlasmaNetworkProvider.THE_PROVIDER
            );
            if (this.plasmaNode == null) {
               this.plasmaNode = new GenNode<>(
                     PlasmaNetworkProvider.THE_PROVIDER, new BlockPos(this.xCoord - rot.offsetX, this.yCoord + 2, this.zCoord - rot.offsetZ)
                  )
                  .setConnections(new DirPos(this.xCoord - rot.offsetX * 2, this.yCoord + 2, this.zCoord - rot.offsetZ * 2, rot.getOpposite()));
               UniNodespace.createNode(this.worldObj, this.plasmaNode);
            }
         }

         if (this.klystronNode.net != null) {
            this.klystronNode.net.addProvider(this);
         }

         if (this.plasmaNode.net != null) {
            this.plasmaNode.net.addReceiver(this);
         }
      }
   }

   @Override
   public boolean receivesFusionPower() {
      return true;
   }

   @Override
   public void receiveFusionPower(long fusionPower, double neutronPower, float r, float g, float b) {
      if (this.klystronNode != null && this.klystronNode.net != null) {
         KlystronNetwork net = (KlystronNetwork)this.klystronNode.net;

         for (Object o : net.receiverEntries) {
            if (o instanceof TileEntityFusionTorus) {
               TileEntityFusionTorus torus = (TileEntityFusionTorus)o;
               if (torus.isLoaded() && !torus.isInvalid()) {
                  torus.klystronEnergy += fusionPower;
                  break;
               }
            }
         }
      }
   }

   @Override
   public void invalidate() {
      super.invalidate();
      if (!this.worldObj.isRemote) {
         if (this.klystronNode != null) {
            UniNodespace.destroyNode(this.worldObj, this.klystronNode);
         }

         if (this.plasmaNode != null) {
            UniNodespace.destroyNode(this.worldObj, this.plasmaNode);
         }
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 4, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
