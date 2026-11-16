package com.hbm.tileentity.network;

import api.hbm.energymk2.Nodespace;
import com.hbm.util.ColorUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ForgeDirection;

public abstract class TileEntityPylonBase extends TileEntityCableBaseNT {
   protected List<int[]> connected = new ArrayList<>();
   public int color;

   public static int canConnect(TileEntityPylonBase first, TileEntityPylonBase second) {
      if (first.getConnectionType() != second.getConnectionType()) {
         return 1;
      } else if (first == second) {
         return 2;
      } else {
         double len = Math.min(first.getMaxWireLength(), second.getMaxWireLength());
         Vec3 firstPos = first.getConnectionPoint();
         Vec3 secondPos = second.getConnectionPoint();
         Vec3 delta = Vec3.createVectorHelper(secondPos.xCoord - firstPos.xCoord, secondPos.yCoord - firstPos.yCoord, secondPos.zCoord - firstPos.zCoord);
         return len >= delta.lengthVector() ? 0 : 3;
      }
   }

   public boolean setColor(ItemStack stack) {
      if (stack == null) {
         return false;
      } else {
         int color = ColorUtil.getColorFromDye(stack);
         if (color != 0 && color != this.color) {
            stack.stackSize--;
            this.color = color;
            this.markDirty();
            if (this.worldObj instanceof WorldServer) {
               WorldServer world = (WorldServer)this.worldObj;
               world.getPlayerManager().markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
            }

            return true;
         } else {
            return false;
         }
      }
   }

   @Override
   public Nodespace.PowerNode createNode() {
      Nodespace.PowerNode node = new Nodespace.PowerNode(new BlockPos(super.xCoord, super.yCoord, super.zCoord))
         .setConnections(new DirPos(this.xCoord, this.yCoord, this.zCoord, ForgeDirection.UNKNOWN));

      for (int[] pos : this.connected) {
         node.addConnection(new DirPos(pos[0], pos[1], pos[2], ForgeDirection.UNKNOWN));
      }

      return node;
   }

   public void addConnection(int x, int y, int z) {
      this.connected.add(new int[]{x, y, z});
      Nodespace.PowerNode node = Nodespace.getNode(this.worldObj, this.xCoord, this.yCoord, this.zCoord);
      node.recentlyChanged = true;
      node.addConnection(new DirPos(x, y, z, ForgeDirection.UNKNOWN));
      this.markDirty();
      if (this.worldObj instanceof WorldServer) {
         WorldServer world = (WorldServer)this.worldObj;
         world.getPlayerManager().markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
      }
   }

   public void disconnectAll() {
      for (int[] pos : this.connected) {
         TileEntity te = this.worldObj.getTileEntity(pos[0], pos[1], pos[2]);
         if (te != this && te instanceof TileEntityPylonBase) {
            TileEntityPylonBase pylon = (TileEntityPylonBase)te;
            Nodespace.destroyNode(this.worldObj, pos[0], pos[1], pos[2]);

            for (int i = 0; i < pylon.connected.size(); i++) {
               int[] conPos = pylon.connected.get(i);
               if (conPos[0] == this.xCoord && conPos[1] == this.yCoord && conPos[2] == this.zCoord) {
                  pylon.connected.remove(i);
                  i--;
               }
            }

            pylon.markDirty();
            if (this.worldObj instanceof WorldServer) {
               WorldServer world = (WorldServer)this.worldObj;
               world.getPlayerManager().markBlockForUpdate(pylon.xCoord, pylon.yCoord, pylon.zCoord);
            }
         }
      }

      Nodespace.destroyNode(this.worldObj, this.xCoord, this.yCoord, this.zCoord);
   }

   public abstract TileEntityPylonBase.ConnectionType getConnectionType();

   public abstract Vec3[] getMountPos();

   public abstract double getMaxWireLength();

   public Vec3 getConnectionPoint() {
      Vec3[] mounts = this.getMountPos();
      return mounts != null && mounts.length != 0
         ? mounts[0].addVector(this.xCoord, this.yCoord, this.zCoord)
         : Vec3.createVectorHelper(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5);
   }

   public List<int[]> getConnected() {
      return this.connected;
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("conCount", this.connected.size());
      nbt.setInteger("color", this.color);

      for (int i = 0; i < this.connected.size(); i++) {
         nbt.setIntArray("con" + i, this.connected.get(i));
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      int count = nbt.getInteger("conCount");
      this.color = nbt.getInteger("color");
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
      SINGLE,
      TRIPLE,
      QUAD;
   }
}
