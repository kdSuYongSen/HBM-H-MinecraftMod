package com.hbm.blocks.machine;

import com.hbm.tileentity.TileEntityData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class SpotlightBeam extends BlockBeamBase {
   public void breakBlock(World world, int x, int y, int z, Block block, int metadata) {
      if (!world.isRemote) {
         for (ForgeDirection dir : getDirections(world, x, y, z)) {
            Spotlight.unpropagateBeam(world, x, y, z, dir);
         }
      }

      super.breakBlock(world, x, y, z, block, metadata);
   }

   public void onNeighborBlockChange(World world, int x, int y, int z, Block neighborBlock) {
      if (!world.isRemote) {
         if (!(neighborBlock instanceof SpotlightBeam)) {
            for (ForgeDirection dir : getDirections(world, x, y, z)) {
               Spotlight.backPropagate(world, x, y, z, dir, world.getBlockMetadata(x, y, z));
            }
         }
      }
   }

   public static List<ForgeDirection> getDirections(World world, int x, int y, int z) {
      TileEntityData te = (TileEntityData)world.getTileEntity(x, y, z);
      return (List<ForgeDirection>)(te == null ? new ArrayList<>() : getDirections(te.metadata));
   }

   public static List<ForgeDirection> getDirections(int metadata) {
      List<ForgeDirection> directions = new ArrayList<>(6);

      for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
         if ((metadata & dir.flag) == dir.flag) {
            directions.add(dir);
         }
      }

      return directions;
   }

   public static int setDirection(World world, int x, int y, int z, ForgeDirection dir, boolean state) {
      TileEntityData te = (TileEntityData)world.getTileEntity(x, y, z);
      if (te == null) {
         return 0;
      } else {
         int transformedMetadata = applyDirection(te.metadata, dir, state);
         te.metadata = transformedMetadata;
         return transformedMetadata;
      }
   }

   public static int applyDirection(int metadata, ForgeDirection direction, boolean state) {
      return state ? metadata | direction.flag : metadata & ~direction.flag;
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new TileEntityData();
   }
}
