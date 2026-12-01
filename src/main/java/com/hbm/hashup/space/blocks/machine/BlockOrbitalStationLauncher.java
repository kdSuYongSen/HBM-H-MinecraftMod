// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/machine/BlockOrbitalStationLauncher.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.machine;

import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.items.ModItems;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.hashup.space.tileentity.machine.TileEntityOrbitalStationLauncher;
import com.hbm.hashup.space.util.SpaceMath;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;

public class BlockOrbitalStationLauncher extends BlockOrbitalStation implements ITooltipProvider {
   public BlockOrbitalStationLauncher(Material mat) {
      super(mat);
   }

   @Override
   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityOrbitalStationLauncher();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo(true, true, true) : null;
      }
   }

   @Override
   public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
      TileEntity te = world.getTileEntity(x, y, z);
      if (te instanceof TileEntityOrbitalStationLauncher) {
         ((TileEntityOrbitalStationLauncher)te).isBreaking = true;
      }

      super.breakBlock(world, x, y, z, block, meta);
   }

   @Override
   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (!CelestialBody.inOrbit(world)) {
         return false;
      } else {
         int[] pos = this.findCore(world, x, y, z);
         if (pos == null) {
            return false;
         } else if (Math.abs(pos[0] - x) < 2 && Math.abs(pos[2] - z) < 2) {
            TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
            if (!(te instanceof TileEntityOrbitalStationLauncher)) {
               return false;
            } else {
               TileEntityOrbitalStationLauncher station = (TileEntityOrbitalStationLauncher)te;
               if (world.isRemote) {
                  return true;
               } else if (station.hasDocked) {
                  if (!station.hasRider) {
                     station.enterCapsule(player);
                  }

                  return true;
               } else {
                  return this.standardOpenBehavior(world, x, y, z, player, 0);
               }
            }
         } else {
            return false;
         }
      }
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      this.addStandardInfo(stack, player, list, ext);
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      if (!CelestialBody.inOrbit(world)) {
         List<String> text = new ArrayList<>();
         text.add("&[" + (SpaceMath.getBlink() ? 16711680 : 16776960) + "&]! ! ! " + I18nUtil.resolveKey("atmosphere.noOrbit") + " ! ! !");
         ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
      } else {
         int[] pos = this.findCore(world, x, y, z);
         if (pos != null) {
            TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
            if (te instanceof TileEntityOrbitalStationLauncher) {
               TileEntityOrbitalStationLauncher pad = (TileEntityOrbitalStationLauncher)te;
               List<String> text = new ArrayList<>();
               if (pad.hasDocked) {
                  if (!pad.hasRider) {
                     text.add(I18nUtil.resolveKey("station.enterRocket"));
                  } else {
                     text.add(EnumChatFormatting.YELLOW + I18nUtil.resolveKey("station.occupiedRocket"));
                  }

                  ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
               } else if (pad.rocket != null && pad.rocket.validate()) {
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
