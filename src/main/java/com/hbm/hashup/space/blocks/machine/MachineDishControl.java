// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/machine/MachineDishControl.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.hashup.space.tileentity.machine.TileEntityDishControl;
import com.hbm.util.ChatBuilder;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class MachineDishControl extends BlockDummyable implements ITooltipProvider {
   public MachineDishControl(Material p_i45386_1_) {
      super(p_i45386_1_);
   }

   public TileEntity createNewTileEntity(World p_149915_1_, int meta) {
      return (TileEntity)(meta >= 12 ? new TileEntityDishControl() : new TileEntityProxyCombo(false, false, false));
   }

   @Override
   public int[] getDimensions() {
      return new int[]{0, 0, 0, 0, 0, 1};
   }

   @Override
   public int getOffset() {
      return 0;
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (world.isRemote) {
         return true;
      } else if (!player.isSneaking()) {
         int[] pos = this.findCore(world, x, y, z);
         TileEntity e = world.getTileEntity(pos[0], pos[1], pos[2]);
         if (e instanceof TileEntityDishControl) {
            TileEntityDishControl entityDishControl = (TileEntityDishControl)e;
            if (!entityDishControl.isLinked) {
               player.addChatMessage(
                  ChatBuilder.start("[")
                     .color(EnumChatFormatting.DARK_AQUA)
                     .nextTranslation(this.getUnlocalizedName() + ".name")
                     .color(EnumChatFormatting.DARK_AQUA)
                     .next("] ")
                     .color(EnumChatFormatting.DARK_AQUA)
                     .next("Dish not linked!")
                     .color(EnumChatFormatting.RED)
                     .flush()
               );
               return false;
            } else {
               Block block = world.getBlock(entityDishControl.linkPosition[0], entityDishControl.linkPosition[1], entityDishControl.linkPosition[2]);
               if (!(block instanceof MachineStardar)) {
                  player.addChatMessage(
                     ChatBuilder.start("[")
                        .color(EnumChatFormatting.DARK_AQUA)
                        .nextTranslation(this.getUnlocalizedName() + ".name")
                        .color(EnumChatFormatting.DARK_AQUA)
                        .next("] ")
                        .color(EnumChatFormatting.DARK_AQUA)
                        .next("Missing control target!")
                        .color(EnumChatFormatting.RED)
                        .flush()
                  );
                  return false;
               } else {
                  MachineStardar stardarBlock = (MachineStardar)world.getBlock(
                     entityDishControl.linkPosition[0], entityDishControl.linkPosition[1], entityDishControl.linkPosition[2]
                  );
                  return stardarBlock.onBlockActivated(
                     world,
                     entityDishControl.linkPosition[0],
                     entityDishControl.linkPosition[1],
                     entityDishControl.linkPosition[2],
                     player,
                     side,
                     hitX,
                     hitY,
                     hitZ
                  );
               }
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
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
