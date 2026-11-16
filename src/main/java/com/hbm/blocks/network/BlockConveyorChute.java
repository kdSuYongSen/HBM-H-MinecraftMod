package com.hbm.blocks.network;

import api.hbm.block.IToolable;
import api.hbm.conveyor.IConveyorBelt;
import api.hbm.conveyor.IEnterableBlock;
import com.hbm.blocks.ModBlocks;
import com.hbm.items.ModItems;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockConveyorChute extends BlockConveyorBase implements IToolable {
   public static int renderID = RenderingRegistry.getNextAvailableRenderId();

   @Override
   public Vec3 getTravelLocation(World world, int x, int y, int z, Vec3 itemPos, double speed) {
      Block below = world.getBlock(x, y - 1, z);
      if (!(below instanceof IConveyorBelt) && !(below instanceof IEnterableBlock)) {
         if (itemPos.yCoord > y + 0.25) {
            speed *= 3.0;
         }
      } else {
         speed *= 5.0;
      }

      return super.getTravelLocation(world, x, y, z, itemPos, speed);
   }

   @Override
   public ForgeDirection getInputDirection(World world, int x, int y, int z) {
      return ForgeDirection.UP;
   }

   @Override
   public ForgeDirection getOutputDirection(World world, int x, int y, int z) {
      return ForgeDirection.DOWN;
   }

   @Override
   public ForgeDirection getTravelDirection(World world, int x, int y, int z, Vec3 itemPos) {
      Block below = world.getBlock(x, y - 1, z);
      return !(below instanceof IConveyorBelt) && !(below instanceof IEnterableBlock) && !(itemPos.yCoord > y + 0.25)
         ? ForgeDirection.getOrientation(world.getBlockMetadata(x, y, z))
         : ForgeDirection.UP;
   }

   @Override
   public Vec3 getClosestSnappingPosition(World world, int x, int y, int z, Vec3 itemPos) {
      Block below = world.getBlock(x, y - 1, z);
      return !(below instanceof IConveyorBelt) && !(below instanceof IEnterableBlock) && !(itemPos.yCoord > y + 0.25)
         ? super.getClosestSnappingPosition(world, x, y, z, itemPos)
         : Vec3.createVectorHelper(x + 0.5, itemPos.yCoord, z + 0.5);
   }

   @Override
   public int getRenderType() {
      return renderID;
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      return AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1);
   }

   @SideOnly(Side.CLIENT)
   public boolean shouldSideBeRendered(IBlockAccess p_149646_1_, int p_149646_2_, int p_149646_3_, int p_149646_4_, int p_149646_5_) {
      return true;
   }

   public Item getItemDropped(int meta, Random rand, int fortune) {
      return ModItems.conveyor_wand;
   }

   @Override
   public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, IToolable.ToolType tool) {
      if (tool != IToolable.ToolType.SCREWDRIVER) {
         return false;
      } else {
         int meta = world.getBlockMetadata(x, y, z);
         if (!player.isSneaking()) {
            if (meta > 9) {
               meta -= 8;
            }

            if (meta > 5) {
               meta -= 4;
            }

            int newMeta = ForgeDirection.getOrientation(meta).getRotation(ForgeDirection.UP).ordinal();
            world.setBlockMetadataWithNotify(x, y, z, newMeta, 3);
         } else {
            world.setBlock(x, y, z, ModBlocks.conveyor, meta, 3);
         }

         return true;
      }
   }
}
