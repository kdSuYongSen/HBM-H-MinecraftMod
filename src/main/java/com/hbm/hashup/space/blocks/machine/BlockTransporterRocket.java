// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/machine/BlockTransporterRocket.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.handler.MultiblockHandlerXR;
import com.hbm.items.ModItems;
import com.hbm.hashup.space.main.ChunkLoaderManager;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.hashup.space.tileentity.machine.TileEntityTransporterBase;
import com.hbm.hashup.space.tileentity.machine.TileEntityTransporterRocket;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.content.SpaceMiscItems;

public class BlockTransporterRocket extends BlockDummyable {
   public BlockTransporterRocket(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityTransporterRocket();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo().fluid() : null;
      }
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (!world.isRemote) {
         return player.getHeldItem() != null && player.getHeldItem().getItem() == SpaceMiscItems.transporter_linker
            ? false
            : this.standardOpenBehavior(world, x, y, z, player, 0);
      } else {
         return player.getHeldItem() == null || player.getHeldItem().getItem() != SpaceMiscItems.transporter_linker;
      }
   }

   @Override
   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack itemStack) {
      super.onBlockPlacedBy(world, x, y, z, player, itemStack);
      if (!world.isRemote) {
         int[] pos = this.findCore(world, x, y, z);
         if (pos != null) {
            ChunkLoaderManager.forceChunk(world, pos[0], pos[1], pos[2]);
         }
      }
   }

   @Override
   public void breakBlock(World world, int x, int y, int z, Block b, int meta) {
      if (meta >= 12) {
         ChunkLoaderManager.unforceChunk(world, x, y, z);
         TileEntity te = world.getTileEntity(x, y, z);
         if (te != null && te instanceof TileEntityTransporterBase) {
            ((TileEntityTransporterBase)te).unlinkTransporter();
         }
      }

      super.breakBlock(world, x, y, z, b, meta);
   }

   @Override
   public int[] getDimensions() {
      return new int[]{1, 0, 1, 1, 1, 2};
   }

   @Override
   public int getOffset() {
      return 1;
   }

   @Override
   public void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      x += dir.offsetX * o;
      z += dir.offsetZ * o;
      MultiblockHandlerXR.fillSpace(world, x, y, z, new int[]{0, 0, 1, 1, 1, 2}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x, y, z, new int[]{1, 0, 1, 1, 0, 0}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x, y, z, new int[]{1, 0, 1, 1, -2, 2}, this, dir);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      this.makeExtra(world, x + 1, y, z + 1);
      this.makeExtra(world, x + 1, y, z - 1);
      this.makeExtra(world, x - 1, y, z + 1);
      this.makeExtra(world, x - 1, y, z - 1);
      this.makeExtra(world, x + dir.offsetX - rot.offsetX * 2, y, z + dir.offsetZ - rot.offsetZ * 2);
      this.makeExtra(world, x - dir.offsetX - rot.offsetX * 2, y, z - dir.offsetZ - rot.offsetZ * 2);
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
