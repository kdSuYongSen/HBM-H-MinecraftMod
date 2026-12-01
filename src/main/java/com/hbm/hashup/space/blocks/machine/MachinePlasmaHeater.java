// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/machine/MachinePlasmaHeater.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.handler.MultiblockHandlerXR;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.hashup.space.tileentity.machine.TileEntityMachinePlasmaHeater;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class MachinePlasmaHeater extends BlockDummyable {
   public MachinePlasmaHeater() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityMachinePlasmaHeater();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo(false, true, true) : null;
      }
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (world.isRemote) {
         return true;
      } else if (!player.isSneaking()) {
         int[] pos = this.findCore(world, x, y, z);
         if (pos == null) {
            return false;
         } else {
            TileEntityMachinePlasmaHeater entity = (TileEntityMachinePlasmaHeater)world.getTileEntity(pos[0], pos[1], pos[2]);
            if (entity != null) {
               FMLNetworkHandler.openGui(player, MainRegistry.instance, 0, world, pos[0], pos[1], pos[2]);
            }

            return true;
         }
      } else {
         return false;
      }
   }

   @Override
   public void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      super.fillSpace(world, x, y, z, dir, o);
      MultiblockHandlerXR.fillSpace(world, x + dir.offsetX * o, y + dir.offsetY * o, z + dir.offsetZ * o, new int[]{4, -3, 2, 1, 1, 1}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x + dir.offsetX * o, y + 2, z + dir.offsetZ * o, new int[]{0, 1, 10, -8, 0, 0}, this, dir);
      ForgeDirection side = dir.getRotation(ForgeDirection.UP);

      for (int i = 1; i < 4; i++) {
         for (int j = -1; j < 2; j++) {
            this.makeExtra(world, x + side.offsetX * j, y + i, z + side.offsetZ * j);
         }
      }
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      float f = 0.0625F;
      if (world.getBlockMetadata(x, y, z) == ForgeDirection.UP.ordinal() && world.getBlock(x, y + 1, z) != this) {
         return AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + f * 8.0F, z + 1);
      } else {
         return world.getBlockMetadata(x, y, z) == ForgeDirection.DOWN.ordinal() && world.getBlock(x, y - 1, z) != this
            ? AxisAlignedBB.getBoundingBox(x, y + f * 8.0F, z, x + 1, y + 1, z + 1)
            : AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1);
      }
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
      float f = 0.0625F;
      if (world.getBlockMetadata(x, y, z) == ForgeDirection.UP.ordinal() && world.getBlock(x, y + 1, z) != this) {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, f * 8.0F, 1.0F);
      } else if (world.getBlockMetadata(x, y, z) == ForgeDirection.DOWN.ordinal() && world.getBlock(x, y - 1, z) != this) {
         this.setBlockBounds(0.0F, f * 8.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      } else {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   @Override
   protected boolean checkRequirement(World world, int x, int y, int z, ForgeDirection dir, int o) {
      if (!MultiblockHandlerXR.checkSpace(world, x + dir.offsetX * o, y + dir.offsetY * o, z + dir.offsetZ * o, this.getDimensions(), x, y, z, dir)) {
         return false;
      } else {
         return !MultiblockHandlerXR.checkSpace(
               world, x + dir.offsetX * o, y + dir.offsetY * o, z + dir.offsetZ * o, new int[]{4, -3, 1, 1, 1, 1}, x, y, z, dir
            )
            ? false
            : MultiblockHandlerXR.checkSpace(world, x + dir.offsetX * o, y + 2, z + dir.offsetZ * o, new int[]{0, 1, 10, -8, 0, 0}, x, y, z, dir);
      }
   }

   @Override
   public int[] getDimensions() {
      return new int[]{3, 0, 8, 1, 1, 1};
   }

   @Override
   public int getOffset() {
      return 1;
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
