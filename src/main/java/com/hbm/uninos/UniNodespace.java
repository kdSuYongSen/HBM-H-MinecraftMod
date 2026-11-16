package com.hbm.uninos;

import com.hbm.util.Tuple;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;

public class UniNodespace {
   public static Map<World, UniNodespace.UniNodeWorld> worlds = new HashMap<>();
   public static Set<NodeNet> activeNodeNets = new HashSet<>();
   private static int reapTimer = 0;

   public static GenNode getNode(World world, int x, int y, int z, INetworkProvider type) {
      UniNodespace.UniNodeWorld nodeWorld = worlds.get(world);
      return nodeWorld != null ? nodeWorld.nodes.get(new Tuple.Pair<>(new BlockPos(x, y, z), type)) : null;
   }

   public static void createNode(World world, GenNode node) {
      UniNodespace.UniNodeWorld nodeWorld = worlds.get(world);
      if (nodeWorld == null) {
         nodeWorld = new UniNodespace.UniNodeWorld();
         worlds.put(world, nodeWorld);
      }

      nodeWorld.pushNode(node);
   }

   public static void destroyNode(World world, int x, int y, int z, INetworkProvider type) {
      GenNode node = getNode(world, x, y, z, type);
      if (node != null) {
         worlds.get(world).popNode(node);
      }
   }

   public static void destroyNode(World world, GenNode node) {
      if (node != null) {
         worlds.get(world).popNode(node);
      }
   }

   public static void updateNodespace() {
      for (World world : MinecraftServer.getServer().worldServers) {
         UniNodespace.UniNodeWorld nodeWorld = worlds.get(world);
         if (nodeWorld != null) {
            for (Entry<Tuple.Pair<BlockPos, INetworkProvider>, GenNode> entry : nodeWorld.nodes.entrySet()) {
               GenNode node = entry.getValue();
               INetworkProvider provider = entry.getKey().getValue();
               if (!node.hasValidNet() || node.recentlyChanged) {
                  checkNodeConnection(world, node, provider);
                  node.recentlyChanged = false;
               }
            }
         }
      }

      updateNetworks();
      updateReapTimer();
   }

   private static void updateNetworks() {
      for (NodeNet net : activeNodeNets) {
         net.resetTrackers();
      }

      for (NodeNet net : activeNodeNets) {
         net.update();
      }

      if (reapTimer <= 0) {
         activeNodeNets.forEach(netx -> netx.links.removeIf(link -> ((GenNode)link).expired));
         activeNodeNets.removeIf(netx -> netx.links.size() <= 0);
      }
   }

   private static void updateReapTimer() {
      if (reapTimer <= 0) {
         reapTimer = 6000;
      } else {
         reapTimer--;
      }
   }

   private static void checkNodeConnection(World world, GenNode node, INetworkProvider provider) {
      for (DirPos con : node.connections) {
         GenNode conNode = getNode(world, con.getX(), con.getY(), con.getZ(), provider);
         if (conNode != null && (!conNode.hasValidNet() || conNode.net != node.net) && checkConnection(conNode, con, false)) {
            connectToNode(node, conNode);
         }
      }

      if (node.net == null || !node.net.isValid()) {
         provider.provideNetwork().joinLink(node);
      }
   }

   public static boolean checkConnection(GenNode connectsTo, DirPos connectFrom, boolean skipSideCheck) {
      for (DirPos revCon : connectsTo.connections) {
         if (revCon.getX() - revCon.getDir().offsetX == connectFrom.getX()
            && revCon.getY() - revCon.getDir().offsetY == connectFrom.getY()
            && revCon.getZ() - revCon.getDir().offsetZ == connectFrom.getZ()
            && (revCon.getDir() == connectFrom.getDir().getOpposite() || skipSideCheck)) {
            return true;
         }
      }

      return false;
   }

   private static void connectToNode(GenNode origin, GenNode connection) {
      if (origin.hasValidNet() && connection.hasValidNet()) {
         if (origin.net.links.size() > connection.net.links.size()) {
            origin.net.joinNetworks(connection.net);
         } else {
            connection.net.joinNetworks(origin.net);
         }
      } else if (!origin.hasValidNet() && connection.hasValidNet()) {
         connection.net.joinLink(origin);
      } else if (origin.hasValidNet() && !connection.hasValidNet()) {
         origin.net.joinLink(connection);
      }
   }

   public static class UniNodeWorld {
      public HashMap<Tuple.Pair<BlockPos, INetworkProvider>, GenNode> nodes = new LinkedHashMap<>();

      public void pushNode(GenNode node) {
         for (BlockPos pos : node.positions) {
            this.nodes.put(new Tuple.Pair<>(pos, node.networkProvider), node);
         }
      }

      public void popNode(GenNode node) {
         if (node.net != null) {
            node.net.destroy();
         }

         for (BlockPos pos : node.positions) {
            this.nodes.remove(new Tuple.Pair<>(pos, node.networkProvider));
         }

         node.expired = true;
      }
   }
}
