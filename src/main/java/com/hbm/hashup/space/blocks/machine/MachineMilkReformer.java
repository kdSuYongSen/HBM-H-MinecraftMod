// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/machine/MachineMilkReformer.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.hashup.space.tileentity.machine.TileEntityMachineMilkReformer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class MachineMilkReformer extends BlockDummyable {
   public MachineMilkReformer(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityMachineMilkReformer();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo().fluid().power() : null;
      }
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      return this.standardOpenBehavior(world, x, y, z, player, side);
   }

   @Override
   protected void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      super.fillSpace(world, x, y, z, dir, o);
      this.makeExtra(world, x - dir.offsetX + 1, y, z - dir.offsetZ + 1);
      this.makeExtra(world, x - dir.offsetX + 1, y, z - dir.offsetZ - 1);
      this.makeExtra(world, x - dir.offsetX - 1, y, z - dir.offsetZ + 1);
      this.makeExtra(world, x - dir.offsetX - 1, y, z - dir.offsetZ - 1);
   }

   @Override
   public int[] getDimensions() {
      return new int[]{6, 0, 1, 1, 1, 1};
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
