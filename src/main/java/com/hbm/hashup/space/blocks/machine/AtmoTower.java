// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/machine/AtmoTower.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.hashup.space.tileentity.machine.TileEntityAtmoTower;
import com.hbm.hashup.space.util.SpaceMath;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.util.ForgeDirection;

public class AtmoTower extends BlockDummyable implements ILookOverlay {
   public AtmoTower(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World p_149915_1_, int meta) {
      if (meta >= 12) {
         return new TileEntityAtmoTower();
      } else {
         return meta >= 8 ? new TileEntityProxyCombo(false, true, true) : null;
      }
   }

   @Override
   public int[] getDimensions() {
      return new int[]{6, 0, 1, 0, 0, 1};
   }

   @Override
   public int getOffset() {
      return 0;
   }

   @Override
   public void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      super.fillSpace(world, x, y, z, dir, o);
      x += dir.offsetX * o;
      z += dir.offsetZ * o;
      ForgeDirection dr2 = dir.getRotation(ForgeDirection.UP);
      this.makeExtra(world, x - dir.offsetX - dr2.offsetX, y, z - dir.offsetZ - dr2.offsetZ);
      this.makeExtra(world, x, y, z - dir.offsetZ - dr2.offsetZ);
      this.makeExtra(world, x - dir.offsetX - dr2.offsetX, y, z);
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      int[] pos = this.findCore(world, x, y, z);
      if (pos != null) {
         TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
         if (te instanceof TileEntityAtmoTower) {
            TileEntityAtmoTower tower = (TileEntityAtmoTower)te;
            List<String> text = new ArrayList<>();
            text.add(
               (tower.power < tower.getMaxPower() / 20L ? EnumChatFormatting.RED : EnumChatFormatting.GREEN)
                  + "Power: "
                  + SpaceMath.getShortNumber(tower.power)
                  + "HE"
            );

            for (int i = 0; i < tower.tanks.length; i++) {
               text.add(
                  (i < 1 ? EnumChatFormatting.GREEN + "-> " : EnumChatFormatting.RED + "<- ")
                     + EnumChatFormatting.RESET
                     + I18nUtil.resolveKey("hbmfluid." + tower.tanks[i].getTankType().getName().toLowerCase())
                     + ": "
                     + tower.tanks[i].getFill()
                     + "/"
                     + tower.tanks[i].getMaxFill()
                     + "mB"
               );
            }

            ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
         }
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
