package com.hbm.uninos;

import api.hbm.tile.ILoadedTile;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.minecraft.tileentity.TileEntity;

public abstract class NodeNet<R, P, L extends GenNode> {
   public static Random rand = new Random();
   public boolean valid = true;
   public Set<L> links = new LinkedHashSet<>();
   public Set<R> receiverEntries = new HashSet<>();
   public Set<P> providerEntries = new HashSet<>();

   public NodeNet() {
      UniNodespace.activeNodeNets.add(this);
   }

   public boolean isSubscribed(R receiver) {
      return this.receiverEntries.contains(receiver);
   }

   public void addReceiver(R receiver) {
      this.receiverEntries.add(receiver);
   }

   public void removeReceiver(R receiver) {
      this.receiverEntries.remove(receiver);
   }

   public boolean isProvider(P provider) {
      return this.providerEntries.contains(provider);
   }

   public void addProvider(P provider) {
      this.providerEntries.add(provider);
   }

   public void removeProvider(P provider) {
      this.providerEntries.remove(provider);
   }

   public void joinNetworks(NodeNet network) {
      if (network != this) {
         List<L> oldNodes = new ArrayList<>(network.links.size());
         oldNodes.addAll(network.links);

         for (L conductor : oldNodes) {
            this.forceJoinLink(conductor);
         }

         network.links.clear();

         for (Object connector : network.receiverEntries) {
            this.addReceiver((R)connector);
         }

         for (Object connector : network.providerEntries) {
            this.addProvider((P)connector);
         }

         network.destroy();
      }
   }

   public NodeNet joinLink(L node) {
      if (node.net != null) {
         node.net.leaveLink(node);
      }

      return this.forceJoinLink(node);
   }

   public NodeNet forceJoinLink(L node) {
      this.links.add(node);
      node.setNet(this);
      return this;
   }

   public void leaveLink(L node) {
      node.setNet(null);
      this.links.remove(node);
   }

   public void invalidate() {
      this.valid = false;
      UniNodespace.activeNodeNets.remove(this);
   }

   public boolean isValid() {
      return this.valid;
   }

   public void resetTrackers() {
   }

   public abstract void update();

   public void destroy() {
      this.invalidate();

      for (GenNode link : this.links) {
         if (link.net == this) {
            link.setNet(null);
         }
      }

      this.links.clear();
      this.receiverEntries.clear();
      this.providerEntries.clear();
   }

   public static boolean isBadLink(Object o) {
      return o instanceof ILoadedTile && !((ILoadedTile)o).isLoaded() ? true : o instanceof TileEntity && ((TileEntity)o).isInvalid();
   }
}
