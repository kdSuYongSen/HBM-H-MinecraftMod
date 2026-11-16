package com.hbm.blocks.machine.fusion;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.lib.Library;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.fusion.TileEntityFusionTorus;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class MachineFusionTorus extends BlockDummyable implements ITooltipProvider {
   public static final int[][][] layout = new int[][][]{
      {
            {0, 0, 0, 0, 3, 3, 3, 3, 3, 3, 3, 0, 0, 0, 0},
            {0, 0, 0, 3, 1, 1, 1, 1, 1, 1, 1, 3, 0, 0, 0},
            {0, 0, 3, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3, 0, 0},
            {0, 3, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3, 0},
            {3, 1, 1, 1, 1, 3, 3, 3, 3, 3, 1, 1, 1, 1, 3},
            {3, 1, 1, 1, 3, 3, 3, 3, 3, 3, 3, 1, 1, 1, 3},
            {3, 1, 1, 1, 3, 3, 3, 3, 3, 3, 3, 1, 1, 1, 3},
            {3, 1, 1, 1, 3, 3, 3, 3, 3, 3, 3, 1, 1, 1, 3},
            {3, 1, 1, 1, 3, 3, 3, 3, 3, 3, 3, 1, 1, 1, 3},
            {3, 1, 1, 1, 3, 3, 3, 3, 3, 3, 3, 1, 1, 1, 3},
            {3, 1, 1, 1, 1, 3, 3, 3, 3, 3, 1, 1, 1, 1, 3},
            {0, 3, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3, 0},
            {0, 0, 3, 1, 1, 1, 1, 1, 1, 1, 1, 1, 3, 0, 0},
            {0, 0, 0, 3, 1, 1, 1, 1, 1, 1, 1, 3, 0, 0, 0},
            {0, 0, 0, 0, 3, 3, 3, 3, 3, 3, 3, 0, 0, 0, 0}
      },
      {
            {0, 0, 0, 0, 1, 1, 3, 3, 3, 1, 1, 0, 0, 0, 0},
            {0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0},
            {0, 0, 1, 1, 2, 2, 2, 2, 2, 2, 2, 1, 1, 0, 0},
            {0, 1, 1, 2, 1, 1, 1, 1, 1, 1, 1, 2, 1, 1, 0},
            {1, 1, 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 1, 1},
            {1, 1, 2, 1, 1, 3, 3, 3, 3, 3, 1, 1, 2, 1, 1},
            {3, 1, 2, 1, 1, 3, 3, 3, 3, 3, 1, 1, 2, 1, 3},
            {3, 1, 2, 1, 1, 3, 3, 3, 3, 3, 1, 1, 2, 1, 3},
            {3, 1, 2, 1, 1, 3, 3, 3, 3, 3, 1, 1, 2, 1, 3},
            {1, 1, 2, 1, 1, 3, 3, 3, 3, 3, 1, 1, 2, 1, 1},
            {1, 1, 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 1, 1},
            {0, 1, 1, 2, 1, 1, 1, 1, 1, 1, 1, 2, 1, 1, 0},
            {0, 0, 1, 1, 2, 2, 2, 2, 2, 2, 2, 1, 1, 0, 0},
            {0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0},
            {0, 0, 0, 0, 1, 1, 3, 3, 3, 1, 1, 0, 0, 0, 0}
      },
      {
            {0, 0, 0, 0, 1, 1, 3, 3, 3, 1, 1, 0, 0, 0, 0},
            {0, 0, 0, 1, 2, 2, 2, 2, 2, 2, 2, 1, 0, 0, 0},
            {0, 0, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 1, 0, 0},
            {0, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 1, 0},
            {1, 2, 2, 2, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 1},
            {1, 2, 2, 2, 1, 3, 3, 3, 3, 3, 1, 2, 2, 2, 1},
            {3, 2, 2, 2, 1, 3, 3, 3, 3, 3, 1, 2, 2, 2, 3},
            {3, 2, 2, 2, 1, 3, 3, 3, 3, 3, 1, 2, 2, 2, 3},
            {3, 2, 2, 2, 1, 3, 3, 3, 3, 3, 1, 2, 2, 2, 3},
            {1, 2, 2, 2, 1, 3, 3, 3, 3, 3, 1, 2, 2, 2, 1},
            {1, 2, 2, 2, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 1},
            {0, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 1, 0},
            {0, 0, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 1, 0, 0},
            {0, 0, 0, 1, 2, 2, 2, 2, 2, 2, 2, 1, 0, 0, 0},
            {0, 0, 0, 0, 1, 1, 3, 3, 3, 1, 1, 0, 0, 0, 0}
      }
   };

   public MachineFusionTorus() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityFusionTorus();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo().inventory().power().fluid() : null;
      }
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      return super.standardOpenBehavior(world, x, y, z, player, 0);
   }

   @Override
   public int[] getDimensions() {
      return new int[]{4, 0, 7, 7, 7, 7};
   }

   @Override
   public int getOffset() {
      return 7;
   }

   @Override
   public int[][] getAllDimensions() {
      return new int[][]{{4, 0, 7, 7, 3, 3}, {4, 0, 6, 6, 4, 4}, {4, 0, 5, 5, 5, 5}, {4, 0, 4, 4, 6, 6}, {4, 0, 3, 3, 7, 7}};
   }

   @Override
   public double[][] getAABBExtras() {
      return new double[][]{
         {3.5, 1.5, 7.5, 7.5, 1.0, -1.0}, {3.5, 1.5, -7.5, -7.5, 1.0, -1.0}, {3.5, 1.5, 1.0, -1.0, 7.5, 7.5}, {3.5, 1.5, 1.0, -1.0, -7.5, -7.5}
      };
   }

   @Override
   public int[][] getAllPorts(ForgeDirection dir) {
      return this.rotatePorts(
         new int[][]{
            {0, 4, 0, Library.ORD_UP},
            {0, 0, 0, Library.ORD_DOWN},
            {2, 0, 6, Library.ORD_DOWN},
            {2, 4, 6, Library.ORD_UP},
            {2, 0, -6, Library.ORD_DOWN},
            {2, 4, -6, Library.ORD_UP},
            {-2, 0, 6, Library.ORD_DOWN},
            {-2, 4, 6, Library.ORD_UP},
            {-2, 0, -6, Library.ORD_DOWN},
            {-2, 4, -6, Library.ORD_UP},
            {6, 0, 0, Library.ORD_DOWN},
            {6, 4, 0, Library.ORD_UP},
            {6, 0, 2, Library.ORD_DOWN},
            {6, 4, 2, Library.ORD_UP},
            {6, 0, -2, Library.ORD_DOWN},
            {6, 4, -2, Library.ORD_UP},
            {-6, 0, 0, Library.ORD_DOWN},
            {-6, 4, 0, Library.ORD_UP},
            {-6, 0, 2, Library.ORD_DOWN},
            {-6, 4, 2, Library.ORD_UP},
            {-6, 0, -2, Library.ORD_DOWN},
            {-6, 4, -2, Library.ORD_UP},
            {0, 0, 6, Library.ORD_DOWN},
            {0, 4, 6, Library.ORD_UP},
            {0, 0, -6, Library.ORD_DOWN},
            {0, 4, -6, Library.ORD_UP}
         },
         dir
      );
   }

   @Override
   public boolean checkRequirement(World world, int x, int y, int z, ForgeDirection dir, int o) {
      x += dir.offsetX * o;
      z += dir.offsetZ * o;

      for (int iy = 0; iy < 5; iy++) {
         int l = iy > 2 ? 4 - iy : iy;
         int[][] layer = layout[l];

         for (int ix = 0; ix < layer.length; ix++) {
            for (int iz = 0; iz < layer.length; iz++) {
               int ex = ix - layer.length / 2;
               int ez = iz - layer.length / 2;
               if (layout[l][ix][iz] > 0 && !world.getBlock(x + ex, y + iy, z + ez).canPlaceBlockAt(world, x + ex, y + iy, z + ez)) {
                  return false;
               }
            }
         }
      }

      return true;
   }

   @Override
   public void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      int cx = x + dir.offsetX * o;
      int cz = z + dir.offsetZ * o;
      safeRem = true;

      for (int iy = 0; iy < 5; iy++) {
         int l = iy > 2 ? 4 - iy : iy;
         int[][] layer = layout[l];

         for (int ix = 0; ix < layer.length; ix++) {
            for (int iz = 0; iz < layer[0].length; iz++) {
               int ex = ix - layer.length / 2;
               int ez = iz - layer.length / 2;
               int meta = 0;
               if (iy > 0) {
                  meta = Library.ORD_UP;
               } else if (ex < 0) {
                  meta = Library.ORD_WEST;
               } else if (ex > 0) {
                  meta = Library.ORD_EAST;
               } else if (ez < 0) {
                  meta = Library.ORD_NORTH;
               } else {
                  if (ez <= 0) {
                     continue;
                  }

                  meta = Library.ORD_SOUTH;
               }

               if (layout[l][ix][iz] > 0) {
                  world.setBlock(cx + ex, y + iy, cz + ez, this, meta, 3);
               }
            }
         }
      }

      safeRem = false;

      for (int[] offset : this.getAllPorts(dir)) {
         this.makeExtra(world, x + offset[0], y + offset[1], z + offset[2]);
      }
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      this.addStandardInfo(stack, player, list, ext);
   }
}
