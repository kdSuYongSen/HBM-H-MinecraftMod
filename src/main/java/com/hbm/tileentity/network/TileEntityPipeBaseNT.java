package com.hbm.tileentity.network;

import api.hbm.fluidmk2.FluidNode;
import api.hbm.fluidmk2.IFluidPipeSingle;
import com.hbm.blocks.network.IBlockFluidDuct;
import com.hbm.extprop.HbmPlayerProps;
import com.hbm.handler.HbmKeybinds;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.uninos.UniNodespace;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityPipeBaseNT extends TileEntityLoadedBase implements IFluidPipeSingle, IFluidCopiable {
   protected FluidNode node;
   protected FluidType type = Fluids.NONE;
   protected FluidType lastType = Fluids.NONE;
   public boolean isLoaded = true;

   public void updateEntity() {
      if (this.worldObj.isRemote && this.lastType != this.type) {
         this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
         this.lastType = this.type;
      }

      if (!this.worldObj.isRemote && (this.node == null || this.node.expired) && this.shouldCreateNode()) {
         this.node = (FluidNode)UniNodespace.getNode(this.worldObj, this.xCoord, this.yCoord, this.zCoord, this.type.getNetworkProvider());
         if (this.node == null || this.node.expired) {
            this.node = this.createNode(this.type);
            UniNodespace.createNode(this.worldObj, this.node);
         }
      }
   }

   public boolean shouldCreateNode() {
      return true;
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
   public boolean canConnect(FluidType type, ForgeDirection dir) {
      return dir != ForgeDirection.UNKNOWN && type == this.type;
   }

   @Override
   public void invalidate() {
      super.invalidate();
      if (!this.worldObj.isRemote && this.node != null) {
         UniNodespace.destroyNode(this.worldObj, this.xCoord, this.yCoord, this.zCoord, this.type.getNetworkProvider());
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

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.type = Fluids.fromID(nbt.getInteger("type"));
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("type", this.type.getID());
   }

   @Override
   public boolean isLoaded() {
      return this.isLoaded;
   }

   @Override
   public void onChunkUnload() {
      super.onChunkUnload();
      this.isLoaded = false;
   }

   @Override
   public int[] getFluidIDToCopy() {
      return new int[]{this.type.getID()};
   }

   @Override
   public FluidTank getTankToPaste() {
      return null;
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
}
