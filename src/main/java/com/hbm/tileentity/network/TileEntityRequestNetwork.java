package com.hbm.tileentity.network;

import com.hbm.interfaces.NotableComments;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.util.HashedSet;
import com.hbm.util.ParticleUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import java.util.HashMap;
import java.util.Iterator;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;

@NotableComments
public abstract class TileEntityRequestNetwork extends TileEntityLoadedBase {
   public HashedSet<RequestNetwork.PathNode> reachableNodes = new HashedSet<>();
   public HashedSet<RequestNetwork.PathNode> knownNodes = new HashedSet<>();
   public static final int maxRange = 24;

   public void updateEntity() {
      if (!this.worldObj.isRemote && this.worldObj.getTotalWorldTime() % 20L == 0L) {
         BlockPos pos = this.getCoord();
         RequestNetwork.PathNode newNode = this.createNode(pos);
         if (this.worldObj.isBlockIndirectlyGettingPowered(this.xCoord, this.yCoord, this.zCoord)) {
            newNode.active = false;
         } else {
            newNode.active = true;
         }

         push(this.worldObj, newNode);
         Iterator<RequestNetwork.PathNode> it = this.knownNodes.iterator();
         HashedSet<RequestNetwork.PathNode> localNodes = getAllLocalNodes(this.worldObj, this.xCoord, this.zCoord, 2);
         localNodes.remove(pos);

         while (it.hasNext()) {
            RequestNetwork.PathNode node = it.next();
            if (!localNodes.contains(node)) {
               this.reachableNodes.remove(node);
               it.remove();
            }
         }

         for (RequestNetwork.PathNode known : this.knownNodes) {
            if (this.reachableNodes.contains(known)) {
               ParticleUtil.spawnDroneLine(
                  this.worldObj,
                  pos.getX() + 0.5,
                  pos.getY() + 0.5,
                  pos.getZ() + 0.5,
                  (known.pos.getX() - pos.getX()) / 2.0,
                  (known.pos.getY() - pos.getY()) / 2.0,
                  (known.pos.getZ() - pos.getZ()) / 2.0,
                  this.reachableNodes.contains(known) ? '\uff00' : 16711680
               );
            }
         }

         for (RequestNetwork.PathNode knownx : this.knownNodes) {
            if (!hasPath(this.worldObj, pos, knownx.pos)) {
               this.reachableNodes.remove(knownx);
            } else {
               this.reachableNodes.add(knownx);
            }
         }

         int newNodeLimit = 5;

         for (RequestNetwork.PathNode node : localNodes) {
            if (areNodesConnectable(node, newNode)) {
               if (!this.knownNodes.contains(node) && !node.equals(pos)) {
                  newNodeLimit--;
                  this.knownNodes.add(node);
                  if (hasPath(this.worldObj, pos, node.pos)) {
                     this.reachableNodes.add(node);
                  }
               }

               if (newNodeLimit <= 0) {
                  break;
               }
            }
         }
      }
   }

   public static boolean areNodesConnectable(RequestNetwork.PathNode node1, RequestNetwork.PathNode node2) {
      return node1.torchWaypoint || node2.torchWaypoint;
   }

   public abstract RequestNetwork.PathNode createNode(BlockPos var1);

   public BlockPos getCoord() {
      return new BlockPos(this.xCoord, this.yCoord + 1, this.zCoord);
   }

   public static boolean hasPath(World world, BlockPos pos1, BlockPos pos2) {
      Vec3 vec1 = Vec3.createVectorHelper(pos1.getX() + 0.5, pos1.getY() + 0.5, pos1.getZ() + 0.5);
      Vec3 vec2 = Vec3.createVectorHelper(pos2.getX() + 0.5, pos2.getY() + 0.5, pos2.getZ() + 0.5);
      Vec3 vec3 = vec1.subtract(vec2);
      if (vec3.lengthVector() > 24.0) {
         return false;
      } else {
         MovingObjectPosition mop0 = world.func_147447_a(vec1, vec2, false, true, false);
         MovingObjectPosition mop2 = world.func_147447_a(vec2, vec1, false, true, false);
         return (mop0 == null || mop0.typeOfHit == MovingObjectType.MISS) && (mop2 == null || mop2.typeOfHit == MovingObjectType.MISS);
      }
   }

   public static void push(World world, RequestNetwork.PathNode node) {
      HashMap<ChunkCoordIntPair, HashedSet<RequestNetwork.PathNode>> coordMap = RequestNetwork.activeWaypoints.get(world);
      if (coordMap == null) {
         coordMap = new HashMap<>();
         RequestNetwork.activeWaypoints.put(world, coordMap);
      }

      ChunkCoordIntPair chunkPos = new ChunkCoordIntPair(node.pos.getX() >> 4, node.pos.getZ() >> 4);
      HashedSet<RequestNetwork.PathNode> posList = coordMap.get(chunkPos);
      if (posList == null) {
         posList = new HashedSet<>();
         coordMap.put(chunkPos, posList);
      }

      posList.add(node);
   }

   public static HashedSet<RequestNetwork.PathNode> getAllLocalNodes(World world, int x, int z, int range) {
      HashedSet<RequestNetwork.PathNode> nodes = new HashedSet<>();
      HashedSet<BlockPos> pos = new HashedSet<>();
      x >>= 4;
      z >>= 4;
      HashMap<ChunkCoordIntPair, HashedSet<RequestNetwork.PathNode>> coordMap = RequestNetwork.activeWaypoints.get(world);
      if (coordMap == null) {
         return nodes;
      } else {
         for (int i = -range; i <= range; i++) {
            for (int j = -range; j <= range; j++) {
               HashedSet<RequestNetwork.PathNode> nodeList = coordMap.get(new ChunkCoordIntPair(x + i, z + j));
               if (nodeList != null) {
                  for (RequestNetwork.PathNode node : nodeList) {
                     if (!pos.contains(node.pos)) {
                        nodes.add(node);
                     }
                  }
               }
            }
         }

         return nodes;
      }
   }
}
