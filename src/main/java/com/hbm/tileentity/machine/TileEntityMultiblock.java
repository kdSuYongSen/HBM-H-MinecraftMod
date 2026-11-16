package com.hbm.tileentity.machine;

import com.hbm.blocks.ModBlocks;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

public class TileEntityMultiblock extends TileEntity {
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.getBlockType() == ModBlocks.struct_launcher_core && this.isCompact()) {
            this.buildCompact();
         }

         if (this.getBlockType() == ModBlocks.struct_launcher_core_large) {
            int meta = this.isTable();
            if (meta != -1) {
               this.buildTable(meta);
            }
         }
      }
   }

   private boolean isCompact() {
      for (int i = -1; i <= 1; i++) {
         for (int j = -1; j <= 1; j++) {
            if ((i != 0 || j != 0) && this.worldObj.getBlock(this.xCoord + i, this.yCoord, this.zCoord + j) != ModBlocks.struct_launcher) {
               return false;
            }
         }
      }

      return true;
   }

   private int isTable() {
      for (int i = -4; i <= 4; i++) {
         for (int j = -4; j <= 4; j++) {
            if ((i != 0 || j != 0) && this.worldObj.getBlock(this.xCoord + i, this.yCoord, this.zCoord + j) != ModBlocks.struct_launcher) {
               return -1;
            }
         }
      }

      boolean flag = true;

      for (int k = 1; k < 12; k++) {
         if (this.worldObj.getBlock(this.xCoord + 3, this.yCoord + k, this.zCoord) != ModBlocks.struct_scaffold) {
            flag = false;
         }
      }

      if (flag) {
         return 0;
      } else {
         flag = true;

         for (int kx = 1; kx < 12; kx++) {
            if (this.worldObj.getBlock(this.xCoord - 3, this.yCoord + kx, this.zCoord) != ModBlocks.struct_scaffold) {
               flag = false;
            }
         }

         if (flag) {
            return 1;
         } else {
            flag = true;

            for (int kxx = 1; kxx < 12; kxx++) {
               if (this.worldObj.getBlock(this.xCoord, this.yCoord + kxx, this.zCoord + 3) != ModBlocks.struct_scaffold) {
                  flag = false;
               }
            }

            if (flag) {
               return 2;
            } else {
               flag = true;

               for (int kxxx = 1; kxxx < 12; kxxx++) {
                  if (this.worldObj.getBlock(this.xCoord, this.yCoord + kxxx, this.zCoord - 3) != ModBlocks.struct_scaffold) {
                     flag = false;
                  }
               }

               return flag ? 3 : -1;
            }
         }
      }
   }

   private void buildCompact() {
      this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, ModBlocks.compact_launcher);
      this.placeDummy(this.xCoord + 1, this.yCoord, this.zCoord + 1, this.xCoord, this.yCoord, this.zCoord, ModBlocks.dummy_port_compact_launcher);
      this.placeDummy(this.xCoord + 1, this.yCoord, this.zCoord, this.xCoord, this.yCoord, this.zCoord, ModBlocks.dummy_plate_compact_launcher);
      this.placeDummy(this.xCoord + 1, this.yCoord, this.zCoord - 1, this.xCoord, this.yCoord, this.zCoord, ModBlocks.dummy_port_compact_launcher);
      this.placeDummy(this.xCoord, this.yCoord, this.zCoord - 1, this.xCoord, this.yCoord, this.zCoord, ModBlocks.dummy_plate_compact_launcher);
      this.placeDummy(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord, this.yCoord, this.zCoord, ModBlocks.dummy_port_compact_launcher);
      this.placeDummy(this.xCoord - 1, this.yCoord, this.zCoord, this.xCoord, this.yCoord, this.zCoord, ModBlocks.dummy_plate_compact_launcher);
      this.placeDummy(this.xCoord - 1, this.yCoord, this.zCoord + 1, this.xCoord, this.yCoord, this.zCoord, ModBlocks.dummy_port_compact_launcher);
      this.placeDummy(this.xCoord, this.yCoord, this.zCoord + 1, this.xCoord, this.yCoord, this.zCoord, ModBlocks.dummy_plate_compact_launcher);
   }

   private void buildTable(int meta) {
      this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, ModBlocks.launch_table, meta, 2);
      switch (meta) {
         case 0:
            for (int ixxxxxx = 1; ixxxxxx < 12; ixxxxxx++) {
               this.worldObj.setBlock(this.xCoord + 3, this.yCoord + ixxxxxx, this.zCoord, Blocks.air);
            }

            for (int ixxxxxx = -4; ixxxxxx <= 4; ixxxxxx++) {
               if (ixxxxxx != 0) {
                  this.placeDummy(this.xCoord + ixxxxxx, this.yCoord, this.zCoord, this.xCoord, this.yCoord, this.zCoord, ModBlocks.dummy_port_launch_table);
               }
            }

            for (int ixxxxxxx = -4; ixxxxxxx <= 4; ixxxxxxx++) {
               if (ixxxxxxx != 0) {
                  this.placeDummy(this.xCoord, this.yCoord, this.zCoord + ixxxxxxx, this.xCoord, this.yCoord, this.zCoord, ModBlocks.dummy_plate_launch_table);
               }
            }
            break;
         case 1:
            for (int ixxxx = 1; ixxxx < 12; ixxxx++) {
               this.worldObj.setBlock(this.xCoord - 3, this.yCoord + ixxxx, this.zCoord, Blocks.air);
            }

            for (int ixxxx = -4; ixxxx <= 4; ixxxx++) {
               if (ixxxx != 0) {
                  this.placeDummy(this.xCoord + ixxxx, this.yCoord, this.zCoord, this.xCoord, this.yCoord, this.zCoord, ModBlocks.dummy_port_launch_table);
               }
            }

            for (int ixxxxx = -4; ixxxxx <= 4; ixxxxx++) {
               if (ixxxxx != 0) {
                  this.placeDummy(this.xCoord, this.yCoord, this.zCoord + ixxxxx, this.xCoord, this.yCoord, this.zCoord, ModBlocks.dummy_plate_launch_table);
               }
            }
            break;
         case 2:
            for (int ixx = 1; ixx < 12; ixx++) {
               this.worldObj.setBlock(this.xCoord, this.yCoord + ixx, this.zCoord + 3, Blocks.air);
            }

            for (int ixx = -4; ixx <= 4; ixx++) {
               if (ixx != 0) {
                  this.placeDummy(this.xCoord + ixx, this.yCoord, this.zCoord, this.xCoord, this.yCoord, this.zCoord, ModBlocks.dummy_plate_launch_table);
               }
            }

            for (int ixxx = -4; ixxx <= 4; ixxx++) {
               if (ixxx != 0) {
                  this.placeDummy(this.xCoord, this.yCoord, this.zCoord + ixxx, this.xCoord, this.yCoord, this.zCoord, ModBlocks.dummy_port_launch_table);
               }
            }
            break;
         case 3:
            for (int i = 1; i < 12; i++) {
               this.worldObj.setBlock(this.xCoord, this.yCoord + i, this.zCoord - 3, Blocks.air);
            }

            for (int i = -4; i <= 4; i++) {
               if (i != 0) {
                  this.placeDummy(this.xCoord + i, this.yCoord, this.zCoord, this.xCoord, this.yCoord, this.zCoord, ModBlocks.dummy_plate_launch_table);
               }
            }

            for (int ix = -4; ix <= 4; ix++) {
               if (ix != 0) {
                  this.placeDummy(this.xCoord, this.yCoord, this.zCoord + ix, this.xCoord, this.yCoord, this.zCoord, ModBlocks.dummy_port_launch_table);
               }
            }
      }

      for (int ixxxxxxxx = -4; ixxxxxxxx <= 4; ixxxxxxxx++) {
         for (int j = -4; j <= 4; j++) {
            if (ixxxxxxxx != 0 && j != 0) {
               this.placeDummy(this.xCoord + ixxxxxxxx, this.yCoord, this.zCoord + j, this.xCoord, this.yCoord, this.zCoord, ModBlocks.dummy_port_launch_table);
            }
         }
      }
   }

   private void placeDummy(int x, int y, int z, int xCoord, int yCoord, int zCoord, Block block) {
      this.worldObj.setBlock(x, y, z, block);
      TileEntity te = this.worldObj.getTileEntity(x, y, z);
      if (te instanceof TileEntityDummy) {
         TileEntityDummy dummy = (TileEntityDummy)te;
         dummy.targetX = xCoord;
         dummy.targetY = yCoord;
         dummy.targetZ = zCoord;
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
