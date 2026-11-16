package com.hbm.tileentity.network;

import api.hbm.fluidmk2.FluidNode;
import api.hbm.fluidmk2.IFluidPipeSingle;
import com.hbm.blocks.network.IBlockFluidDuct;
import com.hbm.extprop.HbmPlayerProps;
import com.hbm.handler.HbmKeybinds;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.uninos.UniNodespace;
import com.hbm.util.fauxpointtwelve.BlockPos;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityFluidPipeAnchor extends TileEntityPipelineBase implements IFluidPipeSingle, IFluidCopiable {
   protected FluidNode node;
   protected FluidType type = Fluids.NONE;
   protected FluidType lastType = Fluids.NONE;

   @Override
   public TileEntityPipelineBase.NetworkType getNetworkType() {
      return TileEntityPipelineBase.NetworkType.FLUID;
   }

   @Override
   public FluidNode createNode(FluidType type) {
      return this.initNode(new FluidNode(type.getNetworkProvider(), new BlockPos(this.xCoord, this.yCoord, this.zCoord)));
   }

   @Override
   public boolean canConnect(FluidType type, ForgeDirection dir) {
      return this.getOppositeDir() == dir && type == this.type;
   }

   public void updateEntity() {
      if (this.worldObj.isRemote && this.lastType != this.type) {
         this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
         this.lastType = this.type;
      }

      if (!this.worldObj.isRemote) {
         this.updateNode();
      }
   }

   @Override
   protected void addNodeConnection(int x, int y, int z) {
      this.updateNode();
      this.linkNode(this.node, x, y, z);
   }

   @Override
   protected void destroyNode(int x, int y, int z) {
      UniNodespace.destroyNode(this.worldObj, x, y, z, this.type.getNetworkProvider());
   }

   @Override
   protected int canConnect(TileEntityPipelineBase other) {
      if (!(other instanceof TileEntityFluidPipeAnchor)) {
         return 1;
      } else {
         TileEntityFluidPipeAnchor pipe = (TileEntityFluidPipeAnchor)other;
         if (this.type == Fluids.NONE && pipe.type != this.type) {
            this.setType(pipe.type);
         }

         if (pipe.type == Fluids.NONE && this.type != pipe.type) {
            pipe.setType(this.type);
         }

         return this.type != pipe.type ? 4 : 0;
      }
   }

   @Override
   public FluidType getType() {
      return this.type;
   }

   @Override
   public void setType(FluidType type) {
      FluidType prev = this.type;
      this.type = type;
      this.markDirty();
      if (this.worldObj instanceof WorldServer) {
         WorldServer world = (WorldServer)this.worldObj;
         world.getPlayerManager().markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
      }

      UniNodespace.destroyNode(this.worldObj, this.xCoord, this.yCoord, this.zCoord, prev.getNetworkProvider());
      if (this.node != null) {
         this.node = null;
      }
   }

   @Override
   public int[] getFluidIDToCopy() {
      return new int[]{this.type.getID()};
   }

   @Override
   public void pasteSettings(NBTTagCompound nbt, int index, World world, EntityPlayer player, int x, int y, int z) {
      int[] ids = nbt.getIntArray("fluidID");
      if (ids.length > 0) {
         int id;
         if (index < ids.length) {
            id = ids[index];
         } else {
            id = 0;
         }

         FluidType fluid = Fluids.fromID(id);
         if (HbmPlayerProps.getData(player).getKeyPressed(HbmKeybinds.EnumKeybind.TOOL_CTRL)) {
            IBlockFluidDuct pipe = (IBlockFluidDuct)world.getBlock(x, y, z);
            pipe.changeTypeRecursively(world, x, y, z, this.getType(), fluid, 64);
         } else {
            this.setType(fluid);
         }
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("type", this.type.getID());
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.type = Fluids.fromID(nbt.getInteger("type"));
   }

   private void updateNode() {
      this.node = this.ensureNode(this.node, this.type.getNetworkProvider(), () -> this.createNode(this.type));
   }
}
