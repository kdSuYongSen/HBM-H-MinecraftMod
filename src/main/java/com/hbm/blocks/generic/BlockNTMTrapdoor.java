package com.hbm.blocks.generic;

import net.minecraft.block.Block;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockNTMTrapdoor extends BlockTrapDoor {
   public BlockNTMTrapdoor(Material material) {
      super(material);
   }

   public boolean isLadder(IBlockAccess world, int x, int y, int z, EntityLivingBase entity) {
      int meta = world.getBlockMetadata(x, y, z);
      if (!func_150118_d(meta)) {
         return false;
      } else {
         Block blockBelow = world.getBlock(x, y - 1, z);
         return blockBelow != null && blockBelow.isLadder(world, x, y - 1, z, entity);
      }
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      if (this.isLadder(world, x, y, z, null)) {
         int meta = world.getBlockMetadata(x, y, z);
         float thickness = 0.125F;
         if ((meta & 3) == 0) {
            return AxisAlignedBB.getBoundingBox(x, y, z + 1.0F - thickness, x + 1.0F, y + 1.0F, z + 1.0F);
         }

         if ((meta & 3) == 1) {
            return AxisAlignedBB.getBoundingBox(x, y, z, x + 1.0F, y + 1.0F, z + thickness);
         }

         if ((meta & 3) == 2) {
            return AxisAlignedBB.getBoundingBox(x + 1.0F - thickness, y, z, x + 1.0F, y + 1.0F, z + 1.0F);
         }

         if ((meta & 3) == 3) {
            return AxisAlignedBB.getBoundingBox(x, y, z, x + thickness, y + 1.0F, z + 1.0F);
         }
      }

      return super.getCollisionBoundingBoxFromPool(world, x, y, z);
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      int meta = world.getBlockMetadata(x, y, z);
      world.setBlockMetadataWithNotify(x, y, z, meta ^ 4, 2);
      world.playAuxSFXAtEntity(player, 1003, x, y, z, 0);
      return true;
   }
}
