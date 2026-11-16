package com.hbm.blocks.network;

import api.hbm.block.IToolable;
import com.hbm.blocks.ModBlocks;
import com.hbm.items.ModItems;
import java.util.Random;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockConveyor extends BlockConveyorBendable {
   public Item getItemDropped(int meta, Random rand, int fortune) {
      return ModItems.conveyor_wand;
   }

   @Override
   public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, IToolable.ToolType tool) {
      if (tool != IToolable.ToolType.SCREWDRIVER) {
         return false;
      } else {
         int meta = world.getBlockMetadata(x, y, z);
         int dir = this.getPathDirection(meta);
         int newMeta;
         if (!player.isSneaking()) {
            if (meta > 9) {
               meta -= 8;
            }

            if (meta > 5) {
               meta -= 4;
            }

            newMeta = ForgeDirection.getOrientation(meta).getRotation(ForgeDirection.UP).ordinal() + dir * 4;
         } else {
            if (dir >= 2) {
               newMeta = meta - 8;
               world.setBlock(x, y, z, ModBlocks.conveyor_lift, newMeta, 3);
               return true;
            }

            newMeta = meta + 4;
         }

         world.setBlockMetadataWithNotify(x, y, z, newMeta, 3);
         return true;
      }
   }
}
