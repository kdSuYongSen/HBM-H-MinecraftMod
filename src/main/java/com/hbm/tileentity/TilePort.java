package com.hbm.tileentity;

import com.hbm.config.ServerConfig;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.uninos.GenNode;
import com.hbm.uninos.INetworkProvider;
import com.hbm.uninos.NodeNet;
import com.hbm.uninos.UniNodespace;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TilePort {
   protected GenNode node;
   protected NodeNet prevNet;
   protected INetworkProvider type;
   public BlockPos[] positions;
   public DirPos[] connections;
   public boolean needsRebuild = false;
   protected boolean isEnabled = true;
   protected int timeSinceNetworkChange = 0;
   protected Object owner;

   public TilePort setupOwner(Object owner) {
      this.owner = owner;
      return this;
   }

   public TilePort setupType(INetworkProvider type) {
      if (this.type != type) {
         this.type = type;
         this.needsRebuild = true;
      }

      return this;
   }

   public TilePort setupPort(TilePort.PortDef def) {
      return this.setupPositions(def.portPositions).setupConnections(def.portConnections);
   }

   public TilePort setupPositions(BlockPos... pos) {
      this.positions = pos;
      this.needsRebuild = true;
      return this;
   }

   public TilePort setupConnections(DirPos... pos) {
      this.connections = pos;
      this.needsRebuild = true;
      return this;
   }

   public void update(World world) {
      if (this.positions != null && this.positions.length != 0 && this.connections != null && this.connections.length != 0 && this.owner != null) {
         NodeNet current = this.node != null ? this.node.net : null;
         if (current != this.prevNet) {
            this.timeSinceNetworkChange = 0;
            if (this.prevNet != null) {
               this.prevNet.removeReceiver(this.owner);
            }

            if (this.prevNet != null) {
               this.prevNet.removeProvider(this.owner);
            }
         } else {
            this.timeSinceNetworkChange++;
         }

         this.prevNet = this.node != null ? this.node.net : null;
         if (this.needsRebuild) {
            this.disableIfPresent(world);
            this.needsRebuild = false;
         }

         if (this.isEnabled()) {
            this.enableIfMissing(world);
         } else {
            this.disableIfPresent(world);
         }
      }
   }

   public void enableIfMissing(World world) {
      if (this.node == null || this.node.expired) {
         BlockPos pos = this.positions[0];
         this.node = UniNodespace.getNode(world, pos.getX(), pos.getY(), pos.getZ(), this.type);
      }

      if (this.node == null || this.node.expired) {
         this.createNode(world);
      }
   }

   public void disableIfPresent(World world) {
      if (this.node != null) {
         UniNodespace.destroyNode(world, this.node);
         this.node = null;
      }
   }

   protected void createNode(World world) {
      this.node = this.type.provideNode(this.positions);
      this.node.setConnections(this.connections);
      UniNodespace.createNode(world, this.node);
   }

   public void checkSubscribe(World world) {
      if (this.node != null) {
         if (this.timeSinceNetworkChange < 2 && this.node.net != null) {
            this.node.net.addReceiver(this.owner);
         }

         if (ServerConfig.DEBUG_PORT_VIEW.get() && this.type != null) {
            for (DirPos pos : this.connections) {
               this.type.spawnDebugParticles(world, pos, true);
            }
         }
      }
   }

   public void checkProvide(World world) {
      if (this.node != null) {
         if (this.timeSinceNetworkChange < 2 && this.node.net != null) {
            this.node.net.addProvider(this.owner);
         }

         if (ServerConfig.DEBUG_PORT_VIEW.get() && this.type != null) {
            for (DirPos pos : this.connections) {
               this.type.spawnDebugParticles(world, pos, false);
            }
         }
      }
   }

   public void forceRebuild() {
      this.needsRebuild = true;
   }

   public void enable() {
      if (!this.isEnabled) {
         this.isEnabled = true;
         this.forceRebuild();
      }
   }

   public void disable() {
      if (this.isEnabled) {
         this.isEnabled = false;
         this.forceRebuild();
      }
   }

   protected boolean isEnabled() {
      if (!this.isEnabled) {
         return false;
      } else {
         return this.type == null ? false : this.type != Fluids.NONE.getNetworkProvider();
      }
   }

   public static TilePort[] oneToMany(Object owner, int portCount, TilePort.PortDef def) {
      TilePort[] ports = new TilePort[portCount];

      for (int i = 0; i < portCount; i++) {
         ports[i] = new TilePort().setupOwner(owner).setupPositions(def.portPositions).setupConnections(def.portConnections);
      }

      return ports;
   }

   public static TilePort[] manyToMany(Object owner, TilePort.PortDef... defs) {
      TilePort[] ports = new TilePort[defs.length];

      for (int i = 0; i < defs.length; i++) {
         ports[i] = new TilePort().setupOwner(owner).setupPositions(defs[i].portPositions).setupConnections(defs[i].portConnections);
      }

      return ports;
   }

   public NodeNet getNetwork() {
      return this.node != null && !this.node.expired && this.node.net != null && this.node.net.isValid() ? this.node.net : null;
   }

   public static class PortDef {
      public BlockPos[] portPositions;
      public DirPos[] portConnections;

      public TilePort.PortDef atPos(BlockPos... pos) {
         this.portPositions = pos;
         return this;
      }

      public TilePort.PortDef withCon(DirPos... pos) {
         this.portConnections = pos;
         return this;
      }

      public static TilePort.PortDef make(int x, int y, int z, ForgeDirection... dirs) {
         DirPos[] cons = new DirPos[dirs.length];
         TilePort.PortDef def = new TilePort.PortDef().atPos(new BlockPos(x, y, z));

         for (int i = 0; i < cons.length; i++) {
            cons[i] = new DirPos(x + dirs[i].offsetX, y + dirs[i].offsetY, z + dirs[i].offsetZ, dirs[i]);
         }

         def.withCon(cons);
         return def;
      }

      public static TilePort.PortDef combine(TilePort.PortDef... defs) {
         TilePort.PortDef single = new TilePort.PortDef();
         List<BlockPos> pos = new ArrayList<>();
         List<DirPos> con = new ArrayList<>();

         for (TilePort.PortDef def : defs) {
            for (BlockPos p : def.portPositions) {
               pos.add(p);
            }

            for (DirPos c : def.portConnections) {
               con.add(c);
            }
         }

         single.atPos(pos.toArray(new BlockPos[0])).withCon(con.toArray(new DirPos[0]));
         return single;
      }
   }
}
