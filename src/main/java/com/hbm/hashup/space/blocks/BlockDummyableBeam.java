// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/BlockDummyableBeam.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;

public class BlockDummyableBeam extends BlockDummyable implements ILookOverlay {
   public BlockDummyableBeam(Material mat) {
      super(mat);
      this.setLightLevel(1.0F);
      this.setLightOpacity(0);
   }

   @Override
   public int getRenderType() {
      return -1;
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return null;
   }

   @Override
   public int[] getDimensions() {
      return new int[]{0, 0, 0, 0, 0, 0};
   }

   @Override
   public int getOffset() {
      return 0;
   }

   public int[] findCore(World world, int x, int y, int z) {
      int metadata = world.getBlockMetadata(x, y, z);
      if (metadata >= 6) {
         metadata -= 6;
      }

      ForgeDirection dir = ForgeDirection.getOrientation(metadata).getOpposite();
      x += dir.offsetX;
      y += dir.offsetY;
      z += dir.offsetZ;
      Block b = world.getBlock(x, y, z);
      return b instanceof BlockDummyable && !(b instanceof BlockDummyableBeam) ? ((BlockDummyable)b).findCore(world, x, y, z) : null;
   }

   @Override
   public void breakBlock(World world, int x, int y, int z, Block block, int i) {
      int metadata = world.getBlockMetadata(x, y, z);
      if (metadata >= 6) {
         metadata -= 6;
      }

      ForgeDirection dir = ForgeDirection.getOrientation(metadata).getOpposite();
      x += dir.offsetX;
      y += dir.offsetY;
      z += dir.offsetZ;
      Block b = world.getBlock(x, y, z);
      if (b instanceof BlockDummyable) {
         ((BlockDummyable)b).breakBlock(world, x, y, z, b, i);
      }
   }

   @Override
   public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
      if (!world.isRemote && !safeRem) {
         int metadata = world.getBlockMetadata(x, y, z);
         if (metadata >= 6) {
            metadata -= 6;
         }

         ForgeDirection dir = ForgeDirection.getOrientation(metadata).getOpposite();
         Block b = world.getBlock(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ);
         if (!(b instanceof BlockDummyable)) {
            world.setBlockToAir(x, y, z);
         }
      }
   }

   @Override
   public void updateTick(World world, int x, int y, int z, Random rand) {
      if (!world.isRemote) {
         int metadata = world.getBlockMetadata(x, y, z);
         if (metadata >= 6) {
            metadata -= 6;
         }

         ForgeDirection dir = ForgeDirection.getOrientation(metadata).getOpposite();
         Block b = world.getBlock(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ);
         if (!(b instanceof BlockDummyable)) {
            world.setBlockToAir(x, y, z);
         }
      }
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      int metadata = world.getBlockMetadata(x, y, z);
      if (metadata >= 6) {
         metadata -= 6;
      }

      ForgeDirection dir = ForgeDirection.getOrientation(metadata).getOpposite();
      x += dir.offsetX;
      y += dir.offsetY;
      z += dir.offsetZ;
      Block b = world.getBlock(x, y, z);
      return b instanceof BlockDummyable && !(b instanceof BlockDummyableBeam)
         ? ((BlockDummyable)b).onBlockActivated(world, x, y, z, player, side, hitX, hitY, hitZ)
         : false;
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      int metadata = world.getBlockMetadata(x, y, z);
      if (metadata >= 6) {
         metadata -= 6;
      }

      ForgeDirection dir = ForgeDirection.getOrientation(metadata).getOpposite();
      x += dir.offsetX;
      y += dir.offsetY;
      z += dir.offsetZ;
      Block b = world.getBlock(x, y, z);
      if (b instanceof BlockDummyable && !(b instanceof BlockDummyableBeam) && b instanceof ILookOverlay) {
         ((ILookOverlay)b).printHook(event, world, x, y, z);
      }
   }

    /**
     * 中键拾取与掉落统一成 0 号变体：这类方块把朝向/状态写在元数据里，
     * 按元数据掉落会让同一个方块变成互不相堆的几堆（中键也只会拿到 1 个）。
     */
    @Override
    public int getDamageValue(net.minecraft.world.World world, int x, int y, int z) {
        return 0;
    }

    @Override
    public net.minecraft.item.ItemStack getPickBlock(net.minecraft.util.MovingObjectPosition target,
        net.minecraft.world.World world, int x, int y, int z, net.minecraft.entity.player.EntityPlayer player) {
        net.minecraft.item.Item item = net.minecraft.item.Item.getItemFromBlock(this);
        return item == null ? null : new net.minecraft.item.ItemStack(item, item.getItemStackLimit(), 0);
    }
}
