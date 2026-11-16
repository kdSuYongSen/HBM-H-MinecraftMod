package com.hbm.tileentity.network;

import com.hbm.interfaces.ICopiable;
import com.hbm.tileentity.IControlReceiverFilter;
import com.hbm.tileentity.TileEntityMachineBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public abstract class TileEntityCraneBase extends TileEntityMachineBase implements ICopiable {
   private ForgeDirection outputOverride = ForgeDirection.UNKNOWN;
   private ForgeDirection cachedOutputOverride = ForgeDirection.UNKNOWN;

   public TileEntityCraneBase(int scount) {
      super(scount);
   }

   @Override
   public void updateEntity() {
      if (this.hasWorldObj() && this.worldObj.isRemote && this.cachedOutputOverride != this.outputOverride) {
         this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
         this.cachedOutputOverride = this.outputOverride;
      }
   }

   public ForgeDirection getInputSide() {
      return ForgeDirection.getOrientation(this.getBlockMetadata());
   }

   public ForgeDirection getOutputSide() {
      ForgeDirection override = this.getOutputOverride();
      return override != ForgeDirection.UNKNOWN ? override : ForgeDirection.getOrientation(this.getBlockMetadata()).getOpposite();
   }

   public ForgeDirection getOutputOverride() {
      return this.outputOverride;
   }

   public void setOutputOverride(ForgeDirection direction) {
      ForgeDirection oldSide = this.getOutputSide();
      if (oldSide == direction) {
         direction = direction.getOpposite();
      }

      this.outputOverride = direction;
      if (direction == this.getInputSide()) {
         this.setInput(oldSide);
      } else {
         this.onBlockChanged();
      }
   }

   public void setInput(ForgeDirection direction) {
      this.outputOverride = this.getOutputSide();
      ForgeDirection oldSide = this.getInputSide();
      if (oldSide == direction) {
         direction = direction.getOpposite();
      }

      boolean needSwapOutput = direction == this.getOutputSide();
      this.worldObj.setBlockMetadataWithNotify(this.xCoord, this.yCoord, this.zCoord, direction.ordinal(), needSwapOutput ? 4 : 3);
      if (needSwapOutput) {
         this.setOutputOverride(oldSide);
      }
   }

   protected void onBlockChanged() {
      if (this.hasWorldObj()) {
         this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
         this.worldObj.notifyBlockChange(this.xCoord, this.yCoord, this.zCoord, this.getBlockType());
         this.markDirty();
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
      if (nbt.hasKey("CraneOutputOverride", 1)) {
         this.outputOverride = ForgeDirection.getOrientation(nbt.getByte("CraneOutputOverride"));
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setByte("CraneOutputOverride", (byte)this.outputOverride.ordinal());
   }

   @Override
   public NBTTagCompound getSettings(World world, int x, int y, int z) {
      NBTTagCompound nbt = new NBTTagCompound();
      nbt.setInteger("inputSide", this.getInputSide().ordinal());
      nbt.setInteger("outputSide", this.getOutputSide().ordinal());
      if (this instanceof IControlReceiverFilter) {
         IControlReceiverFilter filter = (IControlReceiverFilter)this;
         IInventory inv = this;
         NBTTagList tags = new NBTTagList();
         int count = 0;

         for (int i = filter.getFilterSlots()[0]; i < filter.getFilterSlots()[1]; i++) {
            NBTTagCompound slotNBT = new NBTTagCompound();
            if (inv.getStackInSlot(i) != null) {
               slotNBT.setByte("slot", (byte)count);
               inv.getStackInSlot(i).writeToNBT(slotNBT);
               tags.appendTag(slotNBT);
            }

            count++;
         }

         nbt.setTag("items", tags);
      }

      return nbt;
   }

   @Override
   public void pasteSettings(NBTTagCompound nbt, int index, World world, EntityPlayer player, int x, int y, int z) {
      if (index == 1) {
         if (nbt.hasKey("outputSide")) {
            this.outputOverride = ForgeDirection.getOrientation(nbt.getInteger("outputSide"));
            this.onBlockChanged();
         }

         if (nbt.hasKey("inputSide")) {
            this.worldObj.setBlockMetadataWithNotify(this.xCoord, this.yCoord, this.zCoord, nbt.getInteger("inputSide"), 3);
         }
      } else if (this instanceof IControlReceiverFilter) {
         IControlReceiverFilter filter = (IControlReceiverFilter)this;
         IInventory inv = this;
         NBTTagList items = nbt.getTagList("items", 10);
         int listSize = items.tagCount();
         if (listSize > 0) {
            int count = 0;

            for (int i = filter.getFilterSlots()[0]; i < filter.getFilterSlots()[1]; i++) {
               if (i < listSize) {
                  NBTTagCompound slotNBT = items.getCompoundTagAt(count);
                  byte slot = slotNBT.getByte("slot");
                  ItemStack loadedStack = ItemStack.loadItemStackFromNBT(slotNBT);
                  boolean router = nbt.hasKey("modes") && slot > index * 5 && slot < index * 5;
                  if (loadedStack != null && (slot < filter.getFilterSlots()[1] || router)) {
                     inv.setInventorySlotContents(slot + filter.getFilterSlots()[0], ItemStack.loadItemStackFromNBT(slotNBT));
                     filter.nextMode(slot);
                     this.getWorldObj().markTileEntityChunkModified(this.xCoord, this.yCoord, this.zCoord, this);
                  }
               }

               count++;
            }
         }
      }
   }

   @Override
   public String[] infoForDisplay(World world, int x, int y, int z) {
      return new String[]{"copytool.filter", "copytool.orientation"};
   }
}
