// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/machine/MachineStardar.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.handler.MultiblockHandlerXR;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.hashup.space.tileentity.machine.TileEntityMachineStardar;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class MachineStardar extends BlockDummyable implements ITooltipProvider {
   public MachineStardar(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityMachineStardar();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo(false, false, true) : null;
      }
   }

   @Override
   public int[] getDimensions() {
      return new int[]{0, 3, 2, 2, 2, 2};
   }

   @Override
   public int getOffset() {
      return 2;
   }

   @Override
   public int getHeightOffset() {
      return 3;
   }

   @Override
   public void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      x += dir.offsetX * o;
      z += dir.offsetZ * o;
      MultiblockHandlerXR.fillSpace(world, x, y, z, new int[]{0, 0, 2, 2, 2, 2}, this, dir);

      for (int ox = -2; ox <= 2; ox += 2) {
         for (int oz = -2; oz <= 2; oz += 2) {
            if (ox != 0 || oz != 0) {
               MultiblockHandlerXR.fillSpace(world, x + ox, y, z + oz, new int[]{0, 3, 0, 0, 0, 0}, this, dir);
            }
         }
      }

      BlockDummyable.safeRem = true;
      world.setBlock(x - rot.offsetX + dir.offsetX * 2, y - 2, z - rot.offsetZ + dir.offsetZ * 2, this, rot.ordinal(), 3);
      world.setBlock(x - rot.offsetX + dir.offsetX * 2, y - 3, z - rot.offsetZ + dir.offsetZ * 2, this, rot.ordinal(), 3);
      BlockDummyable.safeRem = false;
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      return this.standardOpenBehavior(world, x, y, z, player, 0);
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      this.addStandardInfo(stack, player, list, ext);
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
