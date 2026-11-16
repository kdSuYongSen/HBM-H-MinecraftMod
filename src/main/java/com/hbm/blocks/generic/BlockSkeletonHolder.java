package com.hbm.blocks.generic;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class BlockSkeletonHolder extends BlockContainer {
   public BlockSkeletonHolder() {
      super(Material.rock);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new BlockSkeletonHolder.TileEntitySkeletonHolder();
   }

   public int getRenderType() {
      return -1;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack itemStack) {
      int i = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5) & 3;
      if (i == 0) {
         world.setBlockMetadataWithNotify(x, y, z, 5, 2);
      }

      if (i == 1) {
         world.setBlockMetadataWithNotify(x, y, z, 3, 2);
      }

      if (i == 2) {
         world.setBlockMetadataWithNotify(x, y, z, 4, 2);
      }

      if (i == 3) {
         world.setBlockMetadataWithNotify(x, y, z, 2, 2);
      }
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (player.isSneaking()) {
         return false;
      } else {
         BlockSkeletonHolder.TileEntitySkeletonHolder pedestal = (BlockSkeletonHolder.TileEntitySkeletonHolder)world.getTileEntity(x, y, z);
         if (pedestal.item == null && player.getHeldItem() != null) {
            if (world.isRemote) {
               return true;
            } else {
               pedestal.item = player.getHeldItem().copy();
               player.inventory.mainInventory[player.inventory.currentItem] = null;
               pedestal.markDirty();
               world.markBlockForUpdate(x, y, z);
               return true;
            }
         } else if (pedestal.item == null || player.getHeldItem() != null) {
            return false;
         } else if (world.isRemote) {
            return true;
         } else {
            player.inventory.mainInventory[player.inventory.currentItem] = pedestal.item.copy();
            pedestal.item = null;
            pedestal.markDirty();
            world.markBlockForUpdate(x, y, z);
            return true;
         }
      }
   }

   public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
      if (!world.isRemote) {
         BlockSkeletonHolder.TileEntitySkeletonHolder entity = (BlockSkeletonHolder.TileEntitySkeletonHolder)world.getTileEntity(x, y, z);
         if (entity != null && entity.item != null) {
            EntityItem item = new EntityItem(world, x + 0.5, y, z + 0.5, entity.item.copy());
            world.spawnEntityInWorld(item);
         }
      }

      super.breakBlock(world, x, y, z, block, meta);
   }

   public static class TileEntitySkeletonHolder extends TileEntity {
      public ItemStack item;

      public boolean canUpdate() {
         return false;
      }

      public Packet getDescriptionPacket() {
         NBTTagCompound nbt = new NBTTagCompound();
         this.writeToNBT(nbt);
         return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 0, nbt);
      }

      public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
         this.readFromNBT(pkt.func_148857_g());
      }

      public void readFromNBT(NBTTagCompound nbt) {
         super.readFromNBT(nbt);
         this.item = ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("item"));
      }

      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         if (this.item != null) {
            NBTTagCompound stack = new NBTTagCompound();
            this.item.writeToNBT(stack);
            nbt.setTag("item", stack);
         }
      }
   }
}
