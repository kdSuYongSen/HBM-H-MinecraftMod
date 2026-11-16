package com.hbm.tileentity.network;

import com.hbm.inventory.RecipesCommon;
import com.hbm.util.HashedSet;
import com.hbm.util.fauxpointtwelve.BlockPos;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.item.ItemStack;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;

public class RequestNetwork {
   private static int timer = 0;
   public static HashMap<World, HashMap<ChunkCoordIntPair, HashedSet<RequestNetwork.PathNode>>> activeWaypoints = new HashMap<>();
   public static final int maxAge = 2000;

   public static void updateEntries() {
      if (timer < 0) {
         timer--;
      } else {
         timer = 20;
         Iterator worldIt = activeWaypoints.entrySet().iterator();

         while (worldIt.hasNext()) {
            Entry<World, HashMap<ChunkCoordIntPair, HashedSet<RequestNetwork.PathNode>>> worldEntry = (Entry<World, HashMap<ChunkCoordIntPair, HashedSet<RequestNetwork.PathNode>>>)worldIt.next();
            Iterator chunkIt = worldEntry.getValue().entrySet().iterator();

            while (chunkIt.hasNext()) {
               Entry<ChunkCoordIntPair, HashedSet<RequestNetwork.PathNode>> chunkEntry = (Entry<ChunkCoordIntPair, HashedSet<RequestNetwork.PathNode>>)chunkIt.next();
               Iterator<RequestNetwork.PathNode> pathIt = chunkEntry.getValue().iterator();

               while (pathIt.hasNext()) {
                  RequestNetwork.PathNode node = pathIt.next();
                  if (node.lease < System.currentTimeMillis() - 2000L) {
                     node.reachableNodes.clear();
                     pathIt.remove();
                  }
               }

               if (chunkEntry.getValue().size() == 0) {
                  chunkIt.remove();
               }
            }

            if (worldEntry.getValue().size() == 0) {
               worldIt.remove();
            }
         }
      }
   }

   public static class OfferNode extends RequestNetwork.PathNode {
      public List<ItemStack> offer;

      public OfferNode(BlockPos pos, HashedSet<RequestNetwork.PathNode> reachableNodes, List<ItemStack> offer) {
         super(pos, reachableNodes);
         this.offer = offer;
         this.torchWaypoint = false;
      }
   }

   public static class PathNode {
      public BlockPos pos;
      public long lease;
      public boolean active = true;
      public boolean torchWaypoint;
      public HashedSet<RequestNetwork.PathNode> reachableNodes;

      public PathNode(BlockPos pos, HashedSet<RequestNetwork.PathNode> reachableNodes) {
         this.pos = pos;
         this.reachableNodes = new HashedSet<>(reachableNodes);
         this.lease = System.currentTimeMillis();
         this.torchWaypoint = true;
      }

      @Override
      public int hashCode() {
         return this.pos.hashCode();
      }

      @Override
      public boolean equals(Object toCompare) {
         if (this == toCompare) {
            return true;
         } else if (!(toCompare instanceof RequestNetwork.PathNode)) {
            return false;
         } else {
            RequestNetwork.PathNode node = (RequestNetwork.PathNode)toCompare;
            if (this.pos.getX() != node.pos.getX()) {
               return false;
            } else {
               return this.pos.getY() != node.pos.getY() ? false : this.pos.getZ() == node.pos.getZ();
            }
         }
      }
   }

   public static class RequestNode extends RequestNetwork.PathNode {
      public List<RecipesCommon.AStack> request;

      public RequestNode(BlockPos pos, HashedSet<RequestNetwork.PathNode> reachableNodes, List<RecipesCommon.AStack> request) {
         super(pos, reachableNodes);
         this.request = request;
         this.torchWaypoint = false;
      }
   }
}
