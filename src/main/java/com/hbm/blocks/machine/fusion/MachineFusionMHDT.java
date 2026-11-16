package com.hbm.blocks.machine.fusion;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.handler.MultiblockHandlerXR;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.fusion.TileEntityFusionMHDT;
import com.hbm.util.BobMathUtil;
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

public class MachineFusionMHDT extends BlockDummyable implements ILookOverlay, ITooltipProvider {
   public MachineFusionMHDT() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityFusionMHDT();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo().power().fluid() : null;
      }
   }

   @Override
   public int[] getDimensions() {
      return new int[]{2, 0, 6, 7, 2, 2};
   }

   @Override
   public int getOffset() {
      return 7;
   }

   @Override
   public int[][] getAllDimensions() {
      return new int[][]{
         {2, 0, 6, 7, 2, 2}, {3, -2, 6, 2, 1, 1}, {3, -2, -6, 7, 1, 1}, {3, -2, -3, 5, 2, 2}, {4, -3, -3, 5, 1, 1}, {1, 0, 0, 1, 3, 3, 3, 0, 0}
      };
   }

   @Override
   public double[][] getAABBExtras() {
      return new double[][]{{1.5, 3.5, -6.5, -6.5, 1.0, -1.0}};
   }

   @Override
   public int[][] getAllPorts(ForgeDirection dir) {
      return this.rotatePorts(
         new int[][]{{3, 0, 4, ForgeDirection.EAST.ordinal()}, {-3, 0, 4, ForgeDirection.WEST.ordinal()}, {0, 1, 7, ForgeDirection.SOUTH.ordinal()}}, dir
      );
   }

   @Override
   public boolean checkRequirement(World world, int x, int y, int z, ForgeDirection dir, int o) {
      return super.checkRequirement(world, x, y, z, dir, o)
         && MultiblockHandlerXR.checkSpace(world, x + dir.offsetX * o, y + dir.offsetY * o, z + dir.offsetZ * o, new int[]{3, -2, 6, 2, 1, 1}, x, y, z, dir)
         && MultiblockHandlerXR.checkSpace(world, x + dir.offsetX * o, y + dir.offsetY * o, z + dir.offsetZ * o, new int[]{3, -2, -6, 7, 1, 1}, x, y, z, dir)
         && MultiblockHandlerXR.checkSpace(world, x + dir.offsetX * o, y + dir.offsetY * o, z + dir.offsetZ * o, new int[]{3, -2, -3, 5, 2, 2}, x, y, z, dir)
         && MultiblockHandlerXR.checkSpace(world, x + dir.offsetX * o, y + dir.offsetY * o, z + dir.offsetZ * o, new int[]{4, -3, -3, 5, 1, 1}, x, y, z, dir)
         && MultiblockHandlerXR.checkSpace(world, x + dir.offsetX * (o + 3), y, z + dir.offsetZ * (o + 3), new int[]{1, 0, 0, 1, 3, 3}, x, y, z, dir);
   }

   @Override
   public void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      super.fillSpace(world, x, y, z, dir, o);
      MultiblockHandlerXR.fillSpace(world, x + dir.offsetX * o, y, z + dir.offsetZ * o, new int[]{3, -2, 6, 2, 1, 1}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x + dir.offsetX * o, y, z + dir.offsetZ * o, new int[]{3, -2, -6, 7, 1, 1}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x + dir.offsetX * o, y, z + dir.offsetZ * o, new int[]{3, -2, -3, 5, 2, 2}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x + dir.offsetX * o, y, z + dir.offsetZ * o, new int[]{4, -3, -3, 5, 1, 1}, this, dir);
      MultiblockHandlerXR.fillSpace(world, x + dir.offsetX * (o + 3), y, z + dir.offsetZ * (o + 3), new int[]{1, 0, 0, 1, 3, 3}, this, dir);

      for (int[] offset : this.getAllPorts(dir)) {
         this.makeExtra(world, x + offset[0], y + offset[1], z + offset[2]);
      }
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      int[] pos = this.findCore(world, x, y, z);
      if (pos != null) {
         TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
         if (te instanceof TileEntityFusionMHDT) {
            TileEntityFusionMHDT turbine = (TileEntityFusionMHDT)te;
            boolean hasPlasma = turbine.hasMinimumPlasma();
            boolean isCool = turbine.isCool();
            long power = (long)Math.floor(turbine.plasmaEnergy * 1.35);
            if (!hasPlasma) {
               power /= 2L;
            }

            List<String> text = new ArrayList<>();
            text.add(
               EnumChatFormatting.GREEN
                  + "-> "
                  + (hasPlasma ? EnumChatFormatting.RESET : EnumChatFormatting.GOLD)
                  + BobMathUtil.getShortNumber(turbine.plasmaEnergy)
                  + "TU/t / "
                  + BobMathUtil.getShortNumber(TileEntityFusionMHDT.MINIMUM_PLASMA)
                  + "TU/t"
            );
            text.add(EnumChatFormatting.RED + "<- " + EnumChatFormatting.RESET + BobMathUtil.getShortNumber(!isCool ? 0L : power) + "HE/t");

            for (int i = 0; i < turbine.getAllTanks().length; i++) {
               FluidTank tank = turbine.getAllTanks()[i];
               text.add(
                  (i == 0 ? EnumChatFormatting.GREEN + "-> " : EnumChatFormatting.RED + "<- ")
                     + EnumChatFormatting.RESET
                     + tank.getTankType().getLocalizedName()
                     + ": "
                     + tank.getFill()
                     + "/"
                     + tank.getMaxFill()
                     + "mB"
               );
            }

            if (turbine.plasmaEnergy > 0L && !hasPlasma) {
               text.add("&[" + (BobMathUtil.getBlink() ? 16744448 : 16776960) + "&]! LOW POWER !");
            }

            if (!isCool) {
               text.add("&[" + (BobMathUtil.getBlink() ? 16711680 : 16776960) + "&]! ! ! INSUFFICIENT COOLING ! ! !");
            }

            ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
         }
      }
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      this.addStandardInfo(stack, player, list, ext);
   }
}
