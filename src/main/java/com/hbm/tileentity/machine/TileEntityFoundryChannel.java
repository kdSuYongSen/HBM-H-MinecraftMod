package com.hbm.tileentity.machine;

import api.hbm.block.ICrucibleAcceptor;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.FoundryChannel;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.lib.Library;
import com.hbm.uninos.UniNodespace;
import com.hbm.uninos.networkproviders.FoundryNetworkProvider;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityFoundryChannel extends TileEntityFoundryBase {
   public int nextUpdate;
   public int lastFlow = 0;
   protected FoundryChannel.FoundryNode node;

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.initNode();
         if (this.node.type != null && this.amount == 0) {
            this.node.type = null;
         }

         if (this.type == null && this.amount != 0) {
            this.amount = 0;
         }

         this.nextUpdate--;
         if (this.nextUpdate <= 0 && this.amount > 0 && this.type != null) {
            boolean hasOp = false;
            this.nextUpdate = 5;
            List<Integer> ints = new ArrayList<Integer>() {
               {
                  this.add(2);
                  this.add(3);
                  this.add(4);
                  this.add(5);
               }
            };
            Collections.shuffle(ints);
            if (this.lastFlow > 0) {
               ints.remove(Integer.valueOf(this.lastFlow));
               ints.add(this.lastFlow);
            }

            for (Integer i : ints) {
               ForgeDirection dir = ForgeDirection.getOrientation(i);
               Block b = this.worldObj.getBlock(this.xCoord + dir.offsetX, this.yCoord, this.zCoord + dir.offsetZ);
               if (b instanceof ICrucibleAcceptor && b != ModBlocks.foundry_channel) {
                  ICrucibleAcceptor acc = (ICrucibleAcceptor)b;
                  if (acc.canAcceptPartialFlow(
                     this.worldObj,
                     this.xCoord + dir.offsetX,
                     this.yCoord,
                     this.zCoord + dir.offsetZ,
                     dir.getOpposite(),
                     new Mats.MaterialStack(this.type, this.amount)
                  )) {
                     Mats.MaterialStack left = acc.flow(
                        this.worldObj,
                        this.xCoord + dir.offsetX,
                        this.yCoord,
                        this.zCoord + dir.offsetZ,
                        dir.getOpposite(),
                        new Mats.MaterialStack(this.type, this.amount)
                     );
                     if (left == null) {
                        this.type = null;
                        this.amount = 0;
                        this.node.type = null;
                     } else {
                        this.amount = left.amount;
                     }

                     hasOp = true;
                     break;
                  }
               }
            }

            if (!hasOp) {
               for (Integer ix : ints) {
                  ForgeDirection dir = ForgeDirection.getOrientation(ix);
                  TileEntity b = this.worldObj.getTileEntity(this.xCoord + dir.offsetX, this.yCoord, this.zCoord + dir.offsetZ);
                  if (b instanceof TileEntityFoundryChannel) {
                     TileEntityFoundryChannel acc = (TileEntityFoundryChannel)b;
                     if (acc.type == null || acc.type == this.type || acc.amount == 0) {
                        acc.type = this.type;
                        acc.initNode();
                        acc.node.type = this.type;
                        acc.lastFlow = dir.getOpposite().ordinal();
                        if (this.worldObj.rand.nextInt(5) != 0 && this.amount != 1) {
                           int diff = this.amount - acc.amount;
                           if (diff > 0) {
                              diff /= 2;
                              this.amount -= diff;
                              acc.amount += diff;
                           }
                        } else {
                           int buf = this.amount;
                           this.amount = acc.amount;
                           acc.amount = buf;
                        }
                     }
                  }
               }
            }
         }

         if (this.amount == 0) {
            this.lastFlow = 0;
            this.nextUpdate = 5;
         }
      }

      super.updateEntity();
   }

   protected void initNode() {
      if (this.node == null || this.node.expired) {
         this.node = (FoundryChannel.FoundryNode)UniNodespace.getNode(this.worldObj, this.xCoord, this.yCoord, this.zCoord, FoundryNetworkProvider.THE_PROVIDER);
         if (this.node == null || this.node.expired) {
            this.node = this.createNode();
            this.node.type = this.type;
            UniNodespace.createNode(this.worldObj, this.node);
         }
      }
   }

   @Override
   public int getCapacity() {
      return MaterialShapes.INGOT.q(2);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.lastFlow = nbt.getByte("flow");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setByte("flow", (byte)this.lastFlow);
   }

   @Override
   public void invalidate() {
      super.invalidate();
      if (!this.worldObj.isRemote && this.node != null) {
         UniNodespace.destroyNode(this.worldObj, this.xCoord, this.yCoord, this.zCoord, FoundryNetworkProvider.THE_PROVIDER);
      }
   }

   public FoundryChannel.FoundryNode createNode() {
      return new FoundryChannel.FoundryNode(FoundryNetworkProvider.THE_PROVIDER, new BlockPos(super.xCoord, super.yCoord, super.zCoord))
         .setConnections(
            new DirPos(super.xCoord + 1, super.yCoord, super.zCoord, Library.POS_X),
            new DirPos(super.xCoord - 1, super.yCoord, super.zCoord, Library.NEG_X),
            new DirPos(super.xCoord, super.yCoord, super.zCoord + 1, Library.POS_Z),
            new DirPos(super.xCoord, super.yCoord, super.zCoord - 1, Library.NEG_Z)
         );
   }

   @Override
   public boolean canAcceptPartialPour(World world, int x, int y, int z, double dX, double dY, double dZ, ForgeDirection side, Mats.MaterialStack stack) {
      if (this.node != null && this.node.hasValidNet()) {
         for (Object o : this.node.net.links) {
            FoundryChannel.FoundryNode node = (FoundryChannel.FoundryNode)o;
            if (node.type != null && node.type != stack.material) {
               return false;
            }
         }

         return super.canAcceptPartialPour(world, x, y, z, dX, dY, dZ, side, stack);
      } else {
         return false;
      }
   }

   @Override
   public Mats.MaterialStack flow(World world, int x, int y, int z, ForgeDirection side, Mats.MaterialStack stack) {
      if (this.node != null) {
         this.node.type = stack.material;
      }

      return super.flow(world, x, y, z, side, stack);
   }

   @Override
   public Mats.MaterialStack pour(World world, int x, int y, int z, double dX, double dY, double dZ, ForgeDirection side, Mats.MaterialStack stack) {
      if (this.node != null) {
         this.node.type = stack.material;
      }

      return super.pour(world, x, y, z, dX, dY, dZ, side, stack);
   }
}
