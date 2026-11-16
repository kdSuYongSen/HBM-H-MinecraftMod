package com.hbm.blocks.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.blocks.ModBlocks;
import com.hbm.render.block.ct.CT;
import com.hbm.render.block.ct.CTStitchReceiver;
import com.hbm.render.block.ct.IBlockCT;
import com.hbm.tileentity.machine.TileEntityICFController;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockICF extends BlockContainer implements IBlockCT {
   @SideOnly(Side.CLIENT)
   protected IIcon iconPort;
   @SideOnly(Side.CLIENT)
   public CTStitchReceiver rec;
   @SideOnly(Side.CLIENT)
   public CTStitchReceiver recPort;

   public BlockICF(Material mat) {
      super(mat);
   }

   public int getRenderType() {
      return CT.renderID;
   }

   public Item getItemDropped(int i, Random rand, int j) {
      return null;
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister reg) {
      super.registerBlockIcons(reg);
      this.iconPort = reg.registerIcon("hbm:icf_block_port");
      this.rec = IBlockCT.primeReceiver(reg, this.blockIcon.getIconName(), this.blockIcon);
      this.recPort = IBlockCT.primeReceiver(reg, this.iconPort.getIconName(), this.iconPort);
   }

   @Override
   public IIcon[] getFragments(IBlockAccess world, int x, int y, int z, int side) {
      int meta = world.getBlockMetadata(x, y, z);
      return meta == 1 ? this.recPort.fragCache : this.rec.fragCache;
   }

   @Override
   public boolean canConnect(IBlockAccess world, int x, int y, int z, Block block) {
      return block == ModBlocks.icf_block || block == ModBlocks.icf_controller;
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new BlockICF.TileEntityBlockICF();
   }

   public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
      TileEntity tile = world.getTileEntity(x, y, z);
      if (tile instanceof BlockICF.TileEntityBlockICF) {
         BlockICF.TileEntityBlockICF icf = (BlockICF.TileEntityBlockICF)tile;
         world.removeTileEntity(x, y, z);
         if (icf.block != null) {
            world.setBlock(x, y, z, icf.block, icf.meta, 3);
            TileEntity controller = world.getTileEntity(icf.coreX, icf.coreY, icf.coreZ);
            if (controller instanceof TileEntityICFController) {
               ((TileEntityICFController)controller).assembled = false;
            }
         }
      } else {
         world.removeTileEntity(x, y, z);
      }

      super.breakBlock(world, x, y, z, block, meta);
   }

   public static class TileEntityBlockICF extends TileEntity implements IEnergyReceiverMK2 {
      public Block block;
      public int meta;
      public int coreX;
      public int coreY;
      public int coreZ;
      public TileEntityICFController cachedCore;
      public boolean isLoaded = true;

      public void updateEntity() {
         if (!this.worldObj.isRemote && this.worldObj.getTotalWorldTime() % 20L == 0L && this.block != null) {
            TileEntityICFController controller = this.getCore();
            if (controller != null) {
               if (!controller.assembled) {
                  this.getBlockType().breakBlock(this.worldObj, this.xCoord, this.yCoord, this.zCoord, this.getBlockType(), this.getBlockMetadata());
               }
            } else if (this.worldObj.getChunkProvider().chunkExists(this.coreX >> 4, this.coreZ >> 4)) {
               this.getBlockType().breakBlock(this.worldObj, this.xCoord, this.yCoord, this.zCoord, this.getBlockType(), this.getBlockMetadata());
            }
         }
      }

      public void readFromNBT(NBTTagCompound nbt) {
         super.readFromNBT(nbt);
         this.block = Block.getBlockById(nbt.getInteger("block"));
         if (this.block != Blocks.air) {
            this.meta = nbt.getInteger("meta");
            this.coreX = nbt.getInteger("cX");
            this.coreY = nbt.getInteger("cY");
            this.coreZ = nbt.getInteger("cZ");
         } else {
            this.block = null;
         }
      }

      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         if (this.block != null) {
            nbt.setInteger("block", Block.getIdFromBlock(this.block));
            nbt.setInteger("meta", this.meta);
            nbt.setInteger("cX", this.coreX);
            nbt.setInteger("cY", this.coreY);
            nbt.setInteger("cZ", this.coreZ);
         }
      }

      public void markDirty() {
         if (this.worldObj != null) {
            this.worldObj.markTileEntityChunkModified(this.xCoord, this.yCoord, this.zCoord, this);
         }
      }

      protected TileEntityICFController getCore() {
         if (this.cachedCore != null && !this.cachedCore.isInvalid()) {
            return this.cachedCore;
         } else {
            if (this.worldObj.getChunkProvider().chunkExists(this.coreX >> 4, this.coreZ >> 4)) {
               TileEntity tile = this.worldObj.getTileEntity(this.coreX, this.coreY, this.coreZ);
               if (tile instanceof TileEntityICFController) {
                  TileEntityICFController controller = (TileEntityICFController)tile;
                  this.cachedCore = controller;
                  return controller;
               }
            }

            return null;
         }
      }

      @Override
      public long getPower() {
         if (this.getBlockMetadata() != 1) {
            return 0L;
         } else if (this.block == null) {
            return 0L;
         } else {
            TileEntityICFController controller = this.getCore();
            return controller != null ? controller.getPower() : 0L;
         }
      }

      @Override
      public void setPower(long power) {
         if (this.getBlockMetadata() == 1) {
            if (this.block != null) {
               TileEntityICFController controller = this.getCore();
               if (controller != null) {
                  controller.setPower(power);
               }
            }
         }
      }

      @Override
      public long getMaxPower() {
         if (this.getBlockMetadata() != 1) {
            return 0L;
         } else if (this.block == null) {
            return 0L;
         } else {
            TileEntityICFController controller = this.getCore();
            return controller != null ? controller.getMaxPower() : 0L;
         }
      }

      @Override
      public boolean isLoaded() {
         return this.isLoaded;
      }

      public void onChunkUnload() {
         super.onChunkUnload();
         this.isLoaded = false;
      }

      @Override
      public boolean canConnect(ForgeDirection dir) {
         return this.getBlockMetadata() != 1 ? false : dir != ForgeDirection.UNKNOWN;
      }
   }
}
