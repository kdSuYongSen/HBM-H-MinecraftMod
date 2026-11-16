package com.hbm.handler.neutron;

import com.hbm.blocks.machine.rbmk.RBMKBase;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.tileentity.machine.rbmk.IRBMKFluxReceiver;
import com.hbm.tileentity.machine.rbmk.RBMKDials;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKAbsorber;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKBase;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKControl;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKOutgasser;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKRod;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKRodReaSim;
import com.hbm.util.Compat;
import com.hbm.util.fauxpointtwelve.BlockPos;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class RBMKNeutronHandler {
   static double moderatorEfficiency;
   static double reflectorEfficiency;
   static double absorberEfficiency;
   static int columnHeight;
   static int fluxRange;

   private static TileEntity blockPosToTE(World worldObj, BlockPos pos) {
      return Compat.getTileStandard(worldObj, pos.getX(), pos.getY(), pos.getZ());
   }

   public static RBMKNeutronHandler.RBMKNeutronNode makeNode(NeutronNodeWorld.StreamWorld streamWorld, TileEntityRBMKBase tile) {
      BlockPos pos = new BlockPos(tile);
      RBMKNeutronHandler.RBMKNeutronNode node = (RBMKNeutronHandler.RBMKNeutronNode)streamWorld.getNode(pos);
      return node != null ? node : new RBMKNeutronHandler.RBMKNeutronNode(tile, tile.getRBMKType(), tile.hasLid());
   }

   public static class RBMKNeutronNode extends NeutronNode {
      protected BlockPos posInstance;
      private int x;
      private int z;

      public RBMKNeutronNode(TileEntityRBMKBase tile, RBMKNeutronHandler.RBMKType type, boolean hasLid) {
         super(tile, NeutronStream.NeutronType.RBMK);
         this.data.put("hasLid", hasLid);
         this.data.put("type", type);
         this.posInstance = new BlockPos(tile);
      }

      public void addLid() {
         this.data.replace("hasLid", true);
      }

      public void removeLid() {
         this.data.replace("hasLid", false);
      }

      public Iterator<BlockPos> getReaSimNodes() {
         this.x = -RBMKNeutronHandler.fluxRange;
         this.z = -RBMKNeutronHandler.fluxRange;
         return new Iterator<BlockPos>() {
            @Override
            public boolean hasNext() {
               return (RBMKNeutronHandler.fluxRange + RBMKNeutronNode.this.x) * (RBMKNeutronHandler.fluxRange * 2 + 1)
                     + RBMKNeutronNode.this.z
                     + RBMKNeutronHandler.fluxRange
                     + 1
                  < (RBMKNeutronHandler.fluxRange * 2 + 1) * (RBMKNeutronHandler.fluxRange * 2 + 1);
            }

            public BlockPos next() {
               if (Math.pow(RBMKNeutronNode.this.x, 2.0) + Math.pow(RBMKNeutronNode.this.z, 2.0) <= RBMKNeutronHandler.fluxRange * RBMKNeutronHandler.fluxRange
                  )
                {
                  RBMKNeutronNode.this.z++;
                  if (RBMKNeutronNode.this.z > RBMKNeutronHandler.fluxRange) {
                     RBMKNeutronNode.this.z = -RBMKNeutronHandler.fluxRange;
                     RBMKNeutronNode.this.x++;
                  }

                  return RBMKNeutronNode.this.posInstance
                     .mutate(
                        RBMKNeutronNode.this.tile.xCoord + RBMKNeutronNode.this.x,
                        RBMKNeutronNode.this.tile.yCoord,
                        RBMKNeutronNode.this.tile.zCoord + RBMKNeutronNode.this.z
                     );
               } else {
                  RBMKNeutronNode.this.z++;
                  if (RBMKNeutronNode.this.z > RBMKNeutronHandler.fluxRange) {
                     RBMKNeutronNode.this.z = -RBMKNeutronHandler.fluxRange;
                     RBMKNeutronNode.this.x++;
                  }

                  return null;
               }
            }
         };
      }

      public List<BlockPos> checkNode(NeutronNodeWorld.StreamWorld streamWorld) {
         List<BlockPos> list = new ArrayList<>();
         BlockPos pos = new BlockPos(this.tile);
         RBMKNeutronHandler.RBMKNeutronStream[] streams = new RBMKNeutronHandler.RBMKNeutronStream[TileEntityRBMKRod.fluxDirs.length];
         ForgeDirection[] fluxDirs = TileEntityRBMKRod.fluxDirs;

         for (int i = 0; i < fluxDirs.length; i++) {
            streams[i] = new RBMKNeutronHandler.RBMKNeutronStream(this, Vec3.createVectorHelper(fluxDirs[i].offsetX, 0.0, fluxDirs[i].offsetZ));
         }

         if (this.tile instanceof TileEntityRBMKRod && !(this.tile instanceof TileEntityRBMKRodReaSim)) {
            TileEntityRBMKRod rod = (TileEntityRBMKRod)this.tile;
            if (!rod.hasRod || rod.lastFluxQuantity == 0.0) {
               for (RBMKNeutronHandler.RBMKNeutronStream stream : streams) {
                  for (NeutronNode node : stream.getNodes(streamWorld, false)) {
                     if (node != null) {
                        list.add(new BlockPos(node.tile));
                     }
                  }
               }

               return list;
            }
         }

         Iterator<BlockPos> reaSimNodes = this.getReaSimNodes();
         if (this.tile instanceof TileEntityRBMKRodReaSim) {
            TileEntityRBMKRodReaSim rod = (TileEntityRBMKRodReaSim)this.tile;
            if (!rod.hasRod || rod.lastFluxQuantity == 0.0) {
               reaSimNodes.forEachRemaining(a -> {
                  if (a != null) {
                     list.add(a.clone());
                  }
               });
               return list;
            }
         }

         reaSimNodes = this.getReaSimNodes();
         boolean hasRod = false;

         while (reaSimNodes.hasNext()) {
            BlockPos nodePos = reaSimNodes.next();
            if (nodePos != null) {
               NeutronNode nodex = streamWorld.getNode(nodePos);
               if (nodex != null && nodex.tile instanceof TileEntityRBMKRod) {
                  TileEntityRBMKRod rod = (TileEntityRBMKRod)nodex.tile;
                  if (rod.hasRod && rod.lastFluxQuantity > 0.0) {
                     hasRod = true;
                     break;
                  }
               }
            }
         }

         if (!hasRod) {
            list.add(pos);
            return list;
         } else {
            for (RBMKNeutronHandler.RBMKNeutronStream stream : streams) {
               NeutronNode[] nodes = stream.getNodes(streamWorld, false);

               for (NeutronNode nodex : nodes) {
                  if (nodex != null && nodex.tile instanceof TileEntityRBMKRod) {
                     return list;
                  }
               }
            }

            list.add(pos);
            return list;
         }
      }
   }

   public static class RBMKNeutronStream extends NeutronStream {
      public RBMKNeutronStream(NeutronNode origin, Vec3 vector) {
         super(origin, vector);
      }

      public RBMKNeutronStream(NeutronNode origin, Vec3 vector, double flux, double ratio) {
         super(origin, vector, flux, ratio, NeutronStream.NeutronType.RBMK);
      }

      public NeutronNode[] getNodes(NeutronNodeWorld.StreamWorld streamWorld, boolean addNode) {
         NeutronNode[] positions = new RBMKNeutronHandler.RBMKNeutronNode[RBMKNeutronHandler.fluxRange];
         BlockPos pos = new BlockPos(this.origin.tile);
         World world = this.origin.tile.getWorldObj();

         for (int i = 1; i <= RBMKNeutronHandler.fluxRange; i++) {
            int x = (int)Math.floor(0.5 + this.vector.xCoord * i);
            int z = (int)Math.floor(0.5 + this.vector.zCoord * i);
            pos.mutate(this.origin.tile.xCoord + x, this.origin.tile.yCoord, this.origin.tile.zCoord + z);
            NeutronNode node = streamWorld.getNode(pos);
            if (node instanceof RBMKNeutronHandler.RBMKNeutronNode) {
               positions[i - 1] = node;
            } else if (this.origin.tile.getBlockType() instanceof RBMKBase) {
               TileEntity te = RBMKNeutronHandler.blockPosToTE(world, pos);
               if (te instanceof TileEntityRBMKBase) {
                  TileEntityRBMKBase rbmkBase = (TileEntityRBMKBase)te;
                  NeutronNode var12 = RBMKNeutronHandler.makeNode(streamWorld, rbmkBase);
                  positions[i - 1] = var12;
                  if (addNode) {
                     streamWorld.addNode(var12);
                  }
               }
            }
         }

         return positions;
      }

      @Override
      public void runStreamInteraction(World worldObj, NeutronNodeWorld.StreamWorld streamWorld) {
         if (this.fluxQuantity != 0.0) {
            BlockPos pos = new BlockPos(this.origin.tile);
            NeutronNode node = streamWorld.getNode(pos);
            TileEntityRBMKBase originTE;
            if (node != null) {
               originTE = (TileEntityRBMKBase)node.tile;
            } else {
               TileEntity tile = RBMKNeutronHandler.blockPosToTE(worldObj, pos);
               if (!(tile instanceof TileEntityRBMKBase)) {
                  return;
               }

               originTE = (TileEntityRBMKBase)tile;
               streamWorld.addNode(new RBMKNeutronHandler.RBMKNeutronNode(originTE, originTE.getRBMKType(), originTE.hasLid()));
            }

            int moderatedCount = 0;
            Iterator<BlockPos> iterator = this.getBlocks(RBMKNeutronHandler.fluxRange);

            while (iterator.hasNext()) {
               BlockPos targetPos = iterator.next();
               if (this.fluxQuantity == 0.0) {
                  return;
               }

               NeutronNode targetNode = streamWorld.getNode(targetPos);
               if (targetNode == null) {
                  TileEntity te = RBMKNeutronHandler.blockPosToTE(worldObj, targetPos);
                  if (!(te instanceof TileEntityRBMKBase)) {
                     int hits = this.getHits(targetPos);
                     if (hits == RBMKNeutronHandler.columnHeight) {
                        return;
                     }

                     if (hits > 0) {
                        this.irradiateFromFlux(pos, hits);
                        this.fluxQuantity = this.fluxQuantity * (1.0 - (double)hits / RBMKNeutronHandler.columnHeight);
                     } else {
                        this.irradiateFromFlux(pos, 0);
                     }
                     continue;
                  }

                  targetNode = RBMKNeutronHandler.makeNode(streamWorld, (TileEntityRBMKBase)te);
                  streamWorld.addNode(targetNode);
               }

               RBMKNeutronHandler.RBMKType type = (RBMKNeutronHandler.RBMKType)targetNode.data.get("type");
               if (type != RBMKNeutronHandler.RBMKType.OTHER && type != null) {
                  TileEntityRBMKBase nodeTE = (TileEntityRBMKBase)targetNode.tile;
                  if (!(Boolean)targetNode.data.get("hasLid")) {
                     ChunkRadiationManager.proxy
                        .incrementRad(worldObj, targetPos.getX(), targetPos.getY(), targetPos.getZ(), (float)(this.fluxQuantity * 0.05F));
                  }

                  if (type == RBMKNeutronHandler.RBMKType.MODERATOR || nodeTE.isModerated()) {
                     moderatedCount++;
                     this.moderateStream();
                  }

                  if (nodeTE instanceof IRBMKFluxReceiver) {
                     IRBMKFluxReceiver column = (IRBMKFluxReceiver)nodeTE;
                     if (type == RBMKNeutronHandler.RBMKType.ROD) {
                        TileEntityRBMKRod rod = (TileEntityRBMKRod)column;
                        if (rod.hasRod) {
                           rod.receiveFlux(this);
                           return;
                        }
                     } else if (type == RBMKNeutronHandler.RBMKType.OUTGASSER) {
                        TileEntityRBMKOutgasser outgasser = (TileEntityRBMKOutgasser)column;
                        if (outgasser.canProcess()) {
                           column.receiveFlux(this);
                           return;
                        }
                     }
                  } else if (type == RBMKNeutronHandler.RBMKType.CONTROL_ROD) {
                     TileEntityRBMKControl rod = (TileEntityRBMKControl)nodeTE;
                     if (!(rod.level > 0.0)) {
                        return;
                     }

                     this.fluxQuantity = this.fluxQuantity * rod.getMult();
                  } else if (type == RBMKNeutronHandler.RBMKType.REFLECTOR) {
                     if (((TileEntityRBMKBase)this.origin.tile).isModerated()) {
                        moderatedCount++;
                     }

                     if (this.fluxRatio > 0.0 && moderatedCount > 0) {
                        for (int i = 0; i < moderatedCount; i++) {
                           this.moderateStream();
                        }
                     }

                     if (RBMKNeutronHandler.reflectorEfficiency == 1.0) {
                        ((TileEntityRBMKRod)originTE).receiveFlux(this);
                        return;
                     }

                     this.fluxQuantity = this.fluxQuantity * RBMKNeutronHandler.reflectorEfficiency;
                  } else if (type == RBMKNeutronHandler.RBMKType.ABSORBER) {
                     ((TileEntityRBMKAbsorber)nodeTE).heat = ((TileEntityRBMKAbsorber)nodeTE).heat
                        + RBMKDials.getAbsorberHeatConversion(worldObj) * this.fluxQuantity;
                     if (RBMKNeutronHandler.absorberEfficiency == 1.0) {
                        return;
                     }

                     this.fluxQuantity = this.fluxQuantity * RBMKNeutronHandler.absorberEfficiency;
                  }
               }
            }

            NeutronNode[] nodes = this.getNodes(streamWorld, true);
            NeutronNode lastNode = nodes[nodes.length - 1];
            if (lastNode == null) {
               this.irradiateFromFlux(
                  new BlockPos(this.origin.tile.xCoord + this.vector.xCoord, (double)this.origin.tile.yCoord, this.origin.tile.zCoord + this.vector.zCoord)
               );
            } else {
               RBMKNeutronHandler.RBMKType lastNodeType = (RBMKNeutronHandler.RBMKType)lastNode.data.get("type");
               if (lastNodeType == RBMKNeutronHandler.RBMKType.CONTROL_ROD) {
                  TileEntityRBMKControl rod = (TileEntityRBMKControl)lastNode.tile;
                  if (rod.getMult() > 0.0) {
                     this.fluxQuantity = this.fluxQuantity * rod.getMult();
                     BlockPos posAfter = new BlockPos(
                        lastNode.tile.xCoord + this.vector.xCoord, (double)lastNode.tile.yCoord, lastNode.tile.zCoord + this.vector.zCoord
                     );
                     if (NeutronNodeWorld.getNode(worldObj, pos) == null) {
                        TileEntity te = RBMKNeutronHandler.blockPosToTE(worldObj, posAfter);
                        if (te instanceof TileEntityRBMKBase) {
                           RBMKNeutronHandler.RBMKNeutronNode nodeAfter = RBMKNeutronHandler.makeNode(
                              NeutronNodeWorld.getOrAddWorld(worldObj), (TileEntityRBMKBase)te
                           );
                           NeutronNodeWorld.getOrAddWorld(worldObj).addNode(nodeAfter);
                        } else {
                           this.irradiateFromFlux(posAfter);
                        }
                     }
                  }
               }
            }
         }
      }

      public int getHits(BlockPos pos) {
         int hits = 0;

         for (int h = 0; h < RBMKNeutronHandler.columnHeight; h++) {
            Block block = this.origin.tile.getWorldObj().getBlock(pos.getX(), pos.getY() + h, pos.getZ());
            if (block.isOpaqueCube()) {
               hits++;
            }
         }

         return hits;
      }

      public void irradiateFromFlux(BlockPos pos) {
         ChunkRadiationManager.proxy
            .incrementRad(
               this.origin.tile.getWorldObj(),
               pos.getX(),
               pos.getY(),
               pos.getZ(),
               (float)(this.fluxQuantity * 0.05F * (1.0 - (double)this.getHits(pos) / RBMKNeutronHandler.columnHeight))
            );
      }

      public void irradiateFromFlux(BlockPos pos, int hits) {
         ChunkRadiationManager.proxy
            .incrementRad(
               this.origin.tile.getWorldObj(),
               pos.getX(),
               pos.getY(),
               pos.getZ(),
               (float)(this.fluxQuantity * 0.05F * (1.0 - (double)hits / RBMKNeutronHandler.columnHeight))
            );
      }

      public void moderateStream() {
         this.fluxRatio = this.fluxRatio * (1.0 - RBMKNeutronHandler.moderatorEfficiency);
      }
   }

   public static enum RBMKType {
      ROD,
      MODERATOR,
      CONTROL_ROD,
      REFLECTOR,
      ABSORBER,
      OUTGASSER,
      OTHER;
   }
}
