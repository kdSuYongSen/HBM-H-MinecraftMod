package com.hbm.blocks.machine;

import api.hbm.fluidmk2.IFluidReceiverMK2;
import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.render.block.ct.CT;
import com.hbm.render.block.ct.CTStitchReceiver;
import com.hbm.render.block.ct.IBlockCT;
import com.hbm.tileentity.machine.TileEntityPWRController;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockPWR extends BlockContainer implements IBlockCT {
   @SideOnly(Side.CLIENT)
   protected IIcon iconPort;
   @SideOnly(Side.CLIENT)
   public CTStitchReceiver rec;
   @SideOnly(Side.CLIENT)
   public CTStitchReceiver recPort;

   public BlockPWR(Material mat) {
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
      this.iconPort = reg.registerIcon("hbm:pwr_casing_port");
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
      return block == ModBlocks.pwr_block || block == ModBlocks.pwr_controller;
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new BlockPWR.TileEntityBlockPWR();
   }

   public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
      TileEntity tile = world.getTileEntity(x, y, z);
      if (tile instanceof BlockPWR.TileEntityBlockPWR) {
         BlockPWR.TileEntityBlockPWR pwr = (BlockPWR.TileEntityBlockPWR)tile;
         world.removeTileEntity(x, y, z);
         if (pwr.block != null) {
            world.setBlock(x, y, z, pwr.block);
            TileEntity controller = world.getTileEntity(pwr.coreX, pwr.coreY, pwr.coreZ);
            if (controller instanceof TileEntityPWRController) {
               ((TileEntityPWRController)controller).assembled = false;
            }
         }
      } else {
         world.removeTileEntity(x, y, z);
      }

      super.breakBlock(world, x, y, z, block, meta);
   }

   public static class TileEntityBlockPWR extends TileEntity implements IFluidReceiverMK2, ISidedInventory, IRORValueProvider, IRORInteractive {
      public Block block;
      public int coreX;
      public int coreY;
      public int coreZ;
      public TileEntityPWRController cachedCore;
      public boolean isLoaded = true;

      public void updateEntity() {
         if (!this.worldObj.isRemote && this.worldObj.getTotalWorldTime() % 20L == 0L && this.block != null) {
            TileEntityPWRController controller = this.getCore();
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

      protected TileEntityPWRController getCore() {
         if (this.cachedCore != null && !this.cachedCore.isInvalid()) {
            return this.cachedCore;
         } else {
            if (this.worldObj.getChunkProvider().chunkExists(this.coreX >> 4, this.coreZ >> 4)) {
               TileEntity tile = this.worldObj.getTileEntity(this.coreX, this.coreY, this.coreZ);
               if (tile instanceof TileEntityPWRController) {
                  TileEntityPWRController controller = (TileEntityPWRController)tile;
                  this.cachedCore = controller;
                  return controller;
               }
            }

            return null;
         }
      }

      @Override
      public long transferFluid(FluidType type, int pressure, long fluid) {
         if (this.getBlockMetadata() != 1) {
            return fluid;
         } else if (this.block == null) {
            return fluid;
         } else {
            TileEntityPWRController controller = this.getCore();
            return controller != null ? controller.transferFluid(type, pressure, fluid) : fluid;
         }
      }

      @Override
      public long getDemand(FluidType type, int pressure) {
         if (this.getBlockMetadata() != 1) {
            return 0L;
         } else if (this.block == null) {
            return 0L;
         } else {
            TileEntityPWRController controller = this.getCore();
            return controller != null ? controller.getDemand(type, pressure) : 0L;
         }
      }

      @Override
      public FluidTank[] getAllTanks() {
         if (this.getBlockMetadata() != 1) {
            return FluidTank.EMPTY_ARRAY;
         } else if (this.block == null) {
            return FluidTank.EMPTY_ARRAY;
         } else {
            TileEntityPWRController controller = this.getCore();
            return controller != null ? controller.getAllTanks() : FluidTank.EMPTY_ARRAY;
         }
      }

      @Override
      public boolean canConnect(FluidType type, ForgeDirection dir) {
         return this.getBlockMetadata() == 1;
      }

      public int getSizeInventory() {
         if (this.getBlockMetadata() != 1) {
            return 0;
         } else if (this.block == null) {
            return 0;
         } else {
            TileEntityPWRController controller = this.getCore();
            return controller != null ? controller.getSizeInventory() : 0;
         }
      }

      public ItemStack getStackInSlot(int slot) {
         if (this.getBlockMetadata() != 1) {
            return null;
         } else if (this.block == null) {
            return null;
         } else {
            TileEntityPWRController controller = this.getCore();
            return controller != null ? controller.getStackInSlot(slot) : null;
         }
      }

      public ItemStack decrStackSize(int slot, int amount) {
         if (this.getBlockMetadata() != 1) {
            return null;
         } else if (this.block == null) {
            return null;
         } else {
            TileEntityPWRController controller = this.getCore();
            return controller != null ? controller.decrStackSize(slot, amount) : null;
         }
      }

      public ItemStack getStackInSlotOnClosing(int slot) {
         if (this.getBlockMetadata() != 1) {
            return null;
         } else if (this.block == null) {
            return null;
         } else {
            TileEntityPWRController controller = this.getCore();
            return controller != null ? controller.getStackInSlotOnClosing(slot) : null;
         }
      }

      public void setInventorySlotContents(int slot, ItemStack stack) {
         if (this.getBlockMetadata() == 1) {
            if (this.block != null) {
               TileEntityPWRController controller = this.getCore();
               if (controller != null) {
                  controller.setInventorySlotContents(slot, stack);
               }
            }
         }
      }

      public int getInventoryStackLimit() {
         if (this.getBlockMetadata() != 1) {
            return 0;
         } else if (this.block == null) {
            return 0;
         } else {
            TileEntityPWRController controller = this.getCore();
            return controller != null ? controller.getInventoryStackLimit() : 0;
         }
      }

      public boolean isUseableByPlayer(EntityPlayer player) {
         return false;
      }

      public void openInventory() {
      }

      public void closeInventory() {
      }

      public String getInventoryName() {
         return "";
      }

      public boolean hasCustomInventoryName() {
         return false;
      }

      public boolean isItemValidForSlot(int slot, ItemStack stack) {
         if (this.getBlockMetadata() != 1) {
            return false;
         } else if (this.block == null) {
            return false;
         } else {
            TileEntityPWRController controller = this.getCore();
            return controller != null ? controller.isItemValidForSlot(slot, stack) : false;
         }
      }

      public int[] getAccessibleSlotsFromSide(int side) {
         if (this.getBlockMetadata() != 1) {
            return new int[0];
         } else if (this.block == null) {
            return new int[0];
         } else {
            TileEntityPWRController controller = this.getCore();
            return controller != null ? controller.getAccessibleSlotsFromSide(side) : new int[0];
         }
      }

      public boolean canInsertItem(int slot, ItemStack stack, int side) {
         if (this.getBlockMetadata() != 1) {
            return false;
         } else if (this.block == null) {
            return false;
         } else {
            TileEntityPWRController controller = this.getCore();
            return controller != null ? controller.canInsertItem(slot, stack, side) : false;
         }
      }

      public boolean canExtractItem(int slot, ItemStack stack, int side) {
         if (this.getBlockMetadata() != 1) {
            return false;
         } else if (this.block == null) {
            return false;
         } else {
            TileEntityPWRController controller = this.getCore();
            return controller != null ? controller.canExtractItem(slot, stack, side) : false;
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
      public String[] getFunctionInfo() {
         return TileEntityPWRController.ROR;
      }

      @Override
      public String provideRORValue(String name) {
         if (this.getBlockMetadata() != 1) {
            return "";
         } else {
            TileEntityPWRController controller = this.getCore();
            return controller != null ? controller.provideRORValue(name) : null;
         }
      }

      @Override
      public String runRORFunction(String name, String[] params) {
         if (this.getBlockMetadata() != 1) {
            return "";
         } else {
            TileEntityPWRController controller = this.getCore();
            return controller != null ? controller.runRORFunction(name, params) : null;
         }
      }
   }
}
