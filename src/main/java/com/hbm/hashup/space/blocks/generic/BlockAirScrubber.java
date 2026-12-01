// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/generic/BlockAirScrubber.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.generic;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.hashup.space.tileentity.machine.TileEntityAirScrubber;
import com.hbm.hashup.space.util.SpaceMath;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;

public class BlockAirScrubber extends BlockDummyable implements ILookOverlay, ITooltipProvider {
   public BlockAirScrubber(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityAirScrubber();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo(false, true, true) : null;
      }
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      int[] pos = this.findCore(world, x, y, z);
      if (pos != null) {
         TileEntity tile = world.getTileEntity(pos[0], pos[1], pos[2]);
         if (tile instanceof TileEntityAirScrubber) {
            TileEntityAirScrubber scrubber = (TileEntityAirScrubber)tile;
            List<String> text = new ArrayList<>();
            text.add(
               (scrubber.getPower() <= 200L ? EnumChatFormatting.RED : EnumChatFormatting.GREEN)
                  + "Power: "
                  + SpaceMath.getShortNumber(scrubber.getPower())
                  + "HE"
            );
            text.add(
               EnumChatFormatting.RED
                  + "<- "
                  + EnumChatFormatting.RESET
                  + scrubber.tank.getTankType().getLocalizedName()
                  + ": "
                  + scrubber.tank.getFill()
                  + "/"
                  + scrubber.tank.getMaxFill()
                  + "mB"
            );
            ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
         }
      }
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      this.addStandardInfo(stack, player, list, ext);
   }

   @Override
   public int[] getDimensions() {
      return new int[]{1, 0, 0, 0, 0, 0};
   }

   @Override
   public int getOffset() {
      return 0;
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
