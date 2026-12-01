// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/machine/MachineHTRF4.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.hashup.space.tileentity.machine.TileEntityMachineHTRF4;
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

public class MachineHTRF4 extends BlockDummyable implements ILookOverlay {
   public MachineHTRF4() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityMachineHTRF4();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo(false, true, true) : null;
      }
   }

   @Override
   public int[] getDimensions() {
      return new int[]{2, 2, 2, 2, 11, 9};
   }

   @Override
   public int getOffset() {
      return 11;
   }

   @Override
   public int getHeightOffset() {
      return 2;
   }

   @Override
   public ForgeDirection getDirModified(ForgeDirection dir) {
      return dir.getRotation(ForgeDirection.DOWN);
   }

   @Override
   public void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      super.fillSpace(world, x, y, z, dir, o);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      x += dir.offsetX * o;
      z += dir.offsetZ * o;
      this.makeExtra(world, x - rot.offsetX * 9, y, z - rot.offsetZ * 9);
      this.makeExtra(world, x - rot.offsetX * 9 + dir.offsetX, y, z - rot.offsetZ * 9 + dir.offsetZ);
      this.makeExtra(world, x - rot.offsetX * 9 - dir.offsetX, y, z - rot.offsetZ * 9 - dir.offsetZ);
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      if (CelestialBody.inOrbit(world)) {
         int[] pos = this.findCore(world, x, y, z);
         if (pos != null) {
            TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
            if (te instanceof TileEntityMachineHTRF4) {
               TileEntityMachineHTRF4 thruster = (TileEntityMachineHTRF4)te;
               List<String> text = new ArrayList<>();
               if (!thruster.isFacingPrograde()) {
                  text.add("&[" + (SpaceMath.getBlink() ? 16711680 : 16776960) + "&]! ! ! " + I18nUtil.resolveKey("atmosphere.engineFacing") + " ! ! !");
               } else {
                  text.add((thruster.power == 0L ? EnumChatFormatting.RED : EnumChatFormatting.GREEN) + SpaceMath.getShortNumber(thruster.power) + "HE");

                  for (int i = 0; i < thruster.tanks.length; i++) {
                     FluidTank tank = thruster.tanks[i];
                     text.add(
                        EnumChatFormatting.GREEN
                           + "-> "
                           + EnumChatFormatting.RESET
                           + tank.getTankType().getLocalizedName()
                           + ": "
                           + tank.getFill()
                           + "/"
                           + tank.getMaxFill()
                           + "mB"
                     );
                  }

                  if (world.getTileEntity(x, y, z) instanceof TileEntityProxyCombo) {
                     if (pos[0] != x && pos[2] != z) {
                        text.add("Connect to power from here");
                     } else {
                        text.add("Connect to Plasma Heater from here");
                     }
                  }
               }

               ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
            }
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
