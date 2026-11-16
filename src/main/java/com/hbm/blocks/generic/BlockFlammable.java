package com.hbm.blocks.generic;

import com.hbm.blocks.BlockBase;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockFlammable extends BlockBase {
   public int encouragement;
   public int flammability;

   public BlockFlammable(Material mat, int en, int flam) {
      super(mat);
      this.encouragement = en;
      this.flammability = flam;
   }

   public int getFlammability(IBlockAccess world, int x, int y, int z, ForgeDirection face) {
      return this.flammability;
   }

   public int getFireSpreadSpeed(IBlockAccess world, int x, int y, int z, ForgeDirection face) {
      return this.encouragement;
   }

   public boolean shouldIgnite(World world, int x, int y, int z) {
      if (this.flammability == 0) {
         return false;
      } else {
         for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            if (world.getBlock(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ) == Blocks.fire) {
               return true;
            }
         }

         return false;
      }
   }
}
