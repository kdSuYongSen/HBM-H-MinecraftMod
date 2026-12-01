// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/machine/MachineDysonConverterTU.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.hashup.space.tileentity.machine.TileEntityDysonConverterTU;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class MachineDysonConverterTU extends BlockDummyable {
   public MachineDysonConverterTU(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityDysonConverterTU();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo().heatSource() : null;
      }
   }

   @Override
   public int[] getDimensions() {
      return new int[]{2, 0, 1, 6, 1, 1};
   }

   @Override
   public int getOffset() {
      return 6;
   }

   @Override
   public void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      super.fillSpace(world, x, y, z, dir, o);
      x += dir.offsetX * o;
      z += dir.offsetZ * o;
      this.makeExtra(world, x, y + 1, z);
      this.makeExtra(world, x, y + 2, z);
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
