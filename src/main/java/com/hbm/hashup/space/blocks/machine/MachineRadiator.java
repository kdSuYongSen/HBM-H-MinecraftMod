// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/machine/MachineRadiator.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.trait.CBT_Atmosphere;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.hashup.space.tileentity.machine.TileEntityRadiator;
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

public class MachineRadiator extends BlockDummyable implements ILookOverlay {
   public MachineRadiator(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityRadiator();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo(false, false, true) : null;
      }
   }

   @Override
   public void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      super.fillSpace(world, x, y, z, dir, o);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      x += dir.offsetX * o;
      z += dir.offsetZ * o;
      this.makeExtra(world, x + rot.offsetX, y + 1, z + rot.offsetZ);
      this.makeExtra(world, x + rot.offsetX, y - 1, z + rot.offsetZ);
      this.makeExtra(world, x - rot.offsetX, y + 1, z - rot.offsetZ);
      this.makeExtra(world, x - rot.offsetX, y - 1, z - rot.offsetZ);
   }

   @Override
   public int[] getDimensions() {
      return new int[]{1, 1, 0, 0, 1, 1};
   }

   @Override
   public int getOffset() {
      return 0;
   }

   @Override
   public int getHeightOffset() {
      return 1;
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      int[] pos = this.findCore(world, x, y, z);
      if (pos != null) {
         TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
         if (te instanceof TileEntityRadiator) {
            TileEntityRadiator tower = (TileEntityRadiator)te;
            List<String> text = new ArrayList<>();
            if (true) { // 主分支 TileEntityCondenser 没有 vacuumOptimised 字段，按未优化处理
               CBT_Atmosphere atmosphere = CelestialBody.getTrait(world, CBT_Atmosphere.class);
               if (CelestialBody.inOrbit(world) || atmosphere == null || atmosphere.getPressure() < 0.01) {
                  text.add("&[" + (SpaceMath.getBlink() ? 16711680 : 16776960) + "&]! ! ! " + I18nUtil.resolveKey("atmosphere.noVacuum") + " ! ! !");
               }
            }

            for (int i = 0; i < tower.tanks.length; i++) {
               text.add(
                  (i < 1 ? EnumChatFormatting.GREEN + "-> " : EnumChatFormatting.RED + "<- ")
                     + EnumChatFormatting.RESET
                     + tower.tanks[i].getTankType().getLocalizedName()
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
