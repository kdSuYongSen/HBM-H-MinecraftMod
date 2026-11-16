package com.hbm.handler.neutron;

import api.hbm.block.IPileNeutronReceiver;
import com.hbm.blocks.ModBlocks;
import com.hbm.tileentity.machine.pile.TileEntityPileBase;
import com.hbm.util.ContaminationUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class PileNeutronHandler {
   public static int range = 5;

   public static PileNeutronHandler.PileNeutronNode makeNode(NeutronNodeWorld.StreamWorld streamWorld, TileEntityPileBase tile) {
      BlockPos pos = new BlockPos(tile);
      PileNeutronHandler.PileNeutronNode node = (PileNeutronHandler.PileNeutronNode)streamWorld.getNode(pos);
      return node != null ? node : new PileNeutronHandler.PileNeutronNode(tile);
   }

   private static TileEntity blockPosToTE(World worldObj, BlockPos pos) {
      return worldObj.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
   }

   public static class PileNeutronNode extends NeutronNode {
      public PileNeutronNode(TileEntityPileBase tile) {
         super(tile, NeutronStream.NeutronType.PILE);
      }
   }

   public static class PileNeutronStream extends NeutronStream {
      public PileNeutronStream(NeutronNode origin, Vec3 vector, double flux) {
         super(origin, vector, flux, 0.0, NeutronStream.NeutronType.PILE);
      }

      @Override
      public void runStreamInteraction(World worldObj, NeutronNodeWorld.StreamWorld streamWorld) {
         TileEntityPileBase originTE = (TileEntityPileBase)this.origin.tile;
         BlockPos pos = new BlockPos(originTE);

         for (float i = 1.0F; i <= PileNeutronHandler.range; i += 0.5F) {
            BlockPos nodePos = new BlockPos(
               (int)Math.floor(pos.getX() + 0.5 + this.vector.xCoord * i),
               (int)Math.floor(pos.getY() + 0.5 + this.vector.yCoord * i),
               (int)Math.floor(pos.getZ() + 0.5 + this.vector.zCoord * i)
            );
            if (!nodePos.equals(pos)) {
               pos.mutate(nodePos.getX(), nodePos.getY(), nodePos.getZ());
               NeutronNode node = streamWorld.getNode(nodePos);
               TileEntity tile;
               if (node != null && node instanceof PileNeutronHandler.PileNeutronNode) {
                  tile = node.tile;
               } else {
                  tile = PileNeutronHandler.blockPosToTE(worldObj, nodePos);
                  if (tile == null) {
                     return;
                  }

                  if (tile instanceof TileEntityPileBase) {
                     streamWorld.addNode(new PileNeutronHandler.PileNeutronNode((TileEntityPileBase)tile));
                  }
               }

               Block block = tile.getBlockType();
               int meta = tile.getBlockMetadata();
               if (!(tile instanceof TileEntityPileBase)) {
                  if (block == ModBlocks.block_boron) {
                     return;
                  }

                  if (block == ModBlocks.concrete
                     || block == ModBlocks.concrete_smooth
                     || block == ModBlocks.concrete_asbestos
                     || block == ModBlocks.concrete_colored
                     || block == ModBlocks.brick_concrete) {
                     this.fluxQuantity *= 0.25;
                  }

                  if (block == ModBlocks.block_graphite_rod && (meta & 8) == 0) {
                     return;
                  }
               }

               if (tile instanceof IPileNeutronReceiver) {
                  IPileNeutronReceiver rec = (IPileNeutronReceiver)tile;
                  rec.receiveNeutrons((int)Math.floor(this.fluxQuantity));
                  if (block != ModBlocks.block_graphite_detector || (meta & 8) == 0) {
                     return;
                  }
               }

               int x = (int)(nodePos.getX() + 0.5);
               int y = (int)(nodePos.getY() + 0.5);
               int z = (int)(nodePos.getZ() + 0.5);
               List<EntityLivingBase> entities = worldObj.getEntitiesWithinAABB(EntityLivingBase.class, AxisAlignedBB.getBoundingBox(x, y, z, x, y, z));
               if (entities != null) {
                  for (EntityLivingBase e : entities) {
                     ContaminationUtil.contaminate(
                        e, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.CREATIVE, (float)(this.fluxQuantity / 4.0)
                     );
                  }
               }
            }
         }
      }
   }
}
