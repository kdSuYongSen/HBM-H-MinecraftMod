// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/bomb/LaunchPadRocket.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.bomb;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.handler.MultiblockHandlerXR;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.items.ModItems;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.hashup.space.tileentity.bomb.TileEntityLaunchPadRocket;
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
import net.minecraftforge.common.util.ForgeDirection;

public class LaunchPadRocket extends BlockDummyable implements ILookOverlay, ITooltipProvider {
   public LaunchPadRocket(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityLaunchPadRocket();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo().inventory().power().fluid() : null;
      }
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      return CelestialBody.inOrbit(world) ? false : this.standardOpenBehavior(world, x, y, z, player, 0);
   }

   @Override
   public int[] getDimensions() {
      return new int[]{2, 0, 7, 6, 6, 6};
   }

   @Override
   public int getOffset() {
      return 6;
   }

   @Override
   public void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      x += dir.offsetX * o;
      z += dir.offsetZ * o;
      MultiblockHandlerXR.fillSpace(world, x, y, z, new int[]{2, 0, 6, 6, 4, 4}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x - dir.offsetX * 2, y, z - dir.offsetZ * 2, new int[]{2, 0, 4, 0, 6, 6}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x + dir.offsetX * 2, y, z + dir.offsetZ * 2, new int[]{2, 0, 0, 4, 6, 6}, this, dir);
      BlockDummyable.safeRem = true;

      for (int or = 1; or < 5; or++) {
         for (int oy = 0; oy < 3; oy++) {
            world.setBlock(x - rot.offsetX * or - dir.offsetX * 7, y + oy, z - rot.offsetZ * or - dir.offsetZ * 7, this, dir.getOpposite().ordinal() + 6, 3);
         }
      }

      world.setBlock(x + rot.offsetX * 3 - dir.offsetX * 7, y, z + rot.offsetZ * 3 - dir.offsetZ * 7, this, dir.getOpposite().ordinal() + 6, 3);
      BlockDummyable.safeRem = false;
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      if (CelestialBody.inOrbit(world)) {
         List<String> text = new ArrayList<>();
         text.add("&[" + (SpaceMath.getBlink() ? 16711680 : 16776960) + "&]! ! ! " + I18nUtil.resolveKey("atmosphere.yesOrbit") + " ! ! !");
         ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
      } else {
         int[] pos = this.findCore(world, x, y, z);
         if (pos != null) {
            TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
            if (te instanceof TileEntityLaunchPadRocket) {
               TileEntityLaunchPadRocket pad = (TileEntityLaunchPadRocket)te;
               if (pad.rocket != null) {
                  if (y - pos[1] <= 2) {
                     List<String> text = new ArrayList<>();
                     text.add("Required fuels:");

                     for (int i = 0; i < pad.tanks.length; i++) {
                        FluidTank tank = pad.tanks[i];
                        if (tank.getTankType() != Fluids.NONE) {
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
                     }

                     if (pad.solidFuel.max > 0) {
                        text.add(
                           EnumChatFormatting.GREEN
                              + "-> "
                              + EnumChatFormatting.RESET
                              + I18nUtil.resolveKey(ModItems.rocket_fuel.getUnlocalizedName() + ".name")
                              + ": "
                              + pad.solidFuel.level
                              + "/"
                              + pad.solidFuel.max
                              + "kg"
                        );
                     }

                     if (text.size() > 1) {
                        ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
                     }
                  }
               }
            }
         }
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
