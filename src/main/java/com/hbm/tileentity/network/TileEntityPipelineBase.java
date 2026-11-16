package com.hbm.tileentity.network;

import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.uninos.GenNode;
import com.hbm.uninos.INetworkProvider;
import com.hbm.uninos.NodeNet;
import com.hbm.uninos.UniNodespace;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ForgeDirection;

public abstract class TileEntityPipelineBase extends TileEntityLoadedBase {
   protected List<int[]> connected = new ArrayList<>();

   protected abstract void addNodeConnection(int var1, int var2, int var3);

   protected abstract void destroyNode(int var1, int var2, int var3);

   protected <T extends NodeNet, N extends GenNode<T>> N ensureNode(N node, INetworkProvider<T> provider, Supplier<N> createNode) {
      if (node == null || node.expired) {
         node = (N)UniNodespace.getNode(this.worldObj, this.xCoord, this.yCoord, this.zCoord, provider);
         if (node == null || node.expired) {
            node = (N)createNode.get();
            UniNodespace.createNode(this.worldObj, node);
         }
      }

      return node;
   }

   protected <N extends GenNode<?>> N initNode(N node) {
      ForgeDirection dir = this.getOppositeDir();
      node.setConnections(
         new DirPos(this.xCoord, this.yCoord, this.zCoord, ForgeDirection.UNKNOWN),
         new DirPos(this.xCoord + dir.offsetX, this.yCoord + dir.offsetY, this.zCoord + dir.offsetZ, dir)
      );

      for (int[] pos : this.connected) {
         node.addConnection(new DirPos(pos[0], pos[1], pos[2], ForgeDirection.UNKNOWN));
      }

      return node;
   }

   protected void linkNode(GenNode<?> node, int x, int y, int z) {
      node.recentlyChanged = true;
      node.addConnection(new DirPos(x, y, z, ForgeDirection.UNKNOWN));
   }

   public ForgeDirection getOppositeDir() {
      return ForgeDirection.getOrientation(this.getBlockMetadata()).getOpposite();
   }

   public abstract TileEntityPipelineBase.NetworkType getNetworkType();

   public TileEntityPipelineBase.ConnectionType getConnectionType() {
      return TileEntityPipelineBase.ConnectionType.SMALL;
   }

   public Vec3 getMountPos() {
      return Vec3.createVectorHelper(0.5, 0.5, 0.5);
   }

   public double getMaxPipeLength() {
      return 10.0;
   }

   public void addConnection(int x, int y, int z) {
      this.connected.add(new int[]{x, y, z});
      this.addNodeConnection(x, y, z);
      this.markDirty();
      if (this.worldObj instanceof WorldServer) {
         WorldServer world = (WorldServer)this.worldObj;
         world.getPlayerManager().markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
      }
   }

   public void disconnectAll() {
      for (int[] pos : this.connected) {
         TileEntity te = this.worldObj.getTileEntity(pos[0], pos[1], pos[2]);
         if (te != this && te instanceof TileEntityPipelineBase) {
            TileEntityPipelineBase pipeline = (TileEntityPipelineBase)te;
            this.destroyNode(pos[0], pos[1], pos[2]);

            for (int i = 0; i < pipeline.connected.size(); i++) {
               int[] conPos = pipeline.connected.get(i);
               if (conPos[0] == this.xCoord && conPos[1] == this.yCoord && conPos[2] == this.zCoord) {
                  pipeline.connected.remove(i);
                  i--;
               }
            }

            pipeline.markDirty();
            if (this.worldObj instanceof WorldServer) {
               WorldServer world = (WorldServer)this.worldObj;
               world.getPlayerManager().markBlockForUpdate(pipeline.xCoord, pipeline.yCoord, pipeline.zCoord);
            }
         }
      }

      this.destroyNode(this.xCoord, this.yCoord, this.zCoord);
   }

   @Override
   public void invalidate() {
      super.invalidate();
      this.disconnectAll();
   }

   public static int canConnect(TileEntityPipelineBase first, TileEntityPipelineBase second) {
      if (first.getNetworkType() != second.getNetworkType()) {
         return 1;
      } else if (first.getConnectionType() != second.getConnectionType()) {
         return 1;
      } else if (first == second) {
         return 2;
      } else {
         int ret = first.canConnect(second);
         if (ret != 0) {
            return ret;
         } else {
            double len = Math.min(first.getMaxPipeLength(), second.getMaxPipeLength());
            Vec3 firstPos = first.getConnectionPoint();
            Vec3 secondPos = second.getConnectionPoint();
            Vec3 delta = Vec3.createVectorHelper(secondPos.xCoord - firstPos.xCoord, secondPos.yCoord - firstPos.yCoord, secondPos.zCoord - firstPos.zCoord);
            return len >= delta.lengthVector() ? 0 : 3;
         }
      }
   }

   protected int canConnect(TileEntityPipelineBase other) {
      return 0;
   }

   public Vec3 getConnectionPoint() {
      Vec3 mount = this.getMountPos();
      return mount.addVector(this.xCoord, this.yCoord, this.zCoord);
   }

   public List<int[]> getConnected() {
      return this.connected;
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("conCount", this.connected.size());

      for (int i = 0; i < this.connected.size(); i++) {
         nbt.setIntArray("con" + i, this.connected.get(i));
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      int count = nbt.getInteger("conCount");
      this.connected.clear();

      for (int i = 0; i < count; i++) {
         this.connected.add(nbt.getIntArray("con" + i));
      }
   }

   public Packet getDescriptionPacket() {
      NBTTagCompound nbt = new NBTTagCompound();
      this.writeToNBT(nbt);
      return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 0, nbt);
   }

   public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
      this.readFromNBT(pkt.func_148857_g());
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   public static enum ConnectionType {
      SMALL;
   }

   public static enum NetworkType {
      FLUID,
      EXHAUST,
      PNEUMATIC;
   }
}
