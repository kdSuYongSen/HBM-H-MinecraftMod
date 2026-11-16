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
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockConveyorLift extends BlockConveyorBase implements IToolable {
   public static int renderID = RenderingRegistry.getNextAvailableRenderId();

   @Override
   public ForgeDirection getInputDirection(World world, int x, int y, int z) {
      return ForgeDirection.DOWN;
   }

   @Override
   public ForgeDirection getOutputDirection(World world, int x, int y, int z) {
      return ForgeDirection.UP;
   }

   @Override
   public ForgeDirection getTravelDirection(World world, int x, int y, int z, Vec3 itemPos) {
      boolean bottom = !(world.getBlock(x, y - 1, z) instanceof IConveyorBelt);
      boolean top = !(world.getBlock(x, y + 1, z) instanceof IConveyorBelt) && !bottom && !(world.getBlock(x, y + 1, z) instanceof IEnterableBlock);
      return !top ? ForgeDirection.DOWN : ForgeDirection.getOrientation(world.getBlockMetadata(x, y, z));
   }

   @Override
   public Vec3 getClosestSnappingPosition(World world, int x, int y, int z, Vec3 itemPos) {
      boolean bottom = !(world.getBlock(x, y - 1, z) instanceof IConveyorBelt);
      boolean top = !(world.getBlock(x, y + 1, z) instanceof IConveyorBelt) && !bottom && !(world.getBlock(x, y + 1, z) instanceof IEnterableBlock);
      return !top ? Vec3.createVectorHelper(x + 0.5, itemPos.yCoord, z + 0.5) : super.getClosestSnappingPosition(world, x, y, z, itemPos);
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
      boolean bottom = !(world.getBlock(x, y - 1, z) instanceof IConveyorBelt);
      boolean top = !(world.getBlock(x, y + 1, z) instanceof IConveyorBelt) && !bottom && !(world.getBlock(x, y + 1, z) instanceof IEnterableBlock);
      if (top) {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
      } else {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      boolean bottom = !(world.getBlock(x, y - 1, z) instanceof IConveyorBelt);
      boolean top = !(world.getBlock(x, y + 1, z) instanceof IConveyorBelt) && !bottom && !(world.getBlock(x, y + 1, z) instanceof IEnterableBlock);
      return top ? AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 0.5, z + 1) : AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1);
   }

   @Override
   public int getRenderType() {
      return renderID;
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
            world.setBlock(x, y, z, ModBlocks.conveyor_chute, meta, 3);
         }

         return true;
      }
   }
}
