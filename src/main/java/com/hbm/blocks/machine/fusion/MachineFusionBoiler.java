package com.hbm.blocks.machine.fusion;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.fusion.TileEntityFusionBoiler;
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

public class MachineFusionBoiler extends BlockDummyable implements ILookOverlay, ITooltipProvider {
   public MachineFusionBoiler() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityFusionBoiler();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo().fluid() : null;
      }
   }

   @Override
   public int[] getDimensions() {
      return new int[]{3, 0, 4, 4, 1, 1};
   }

   @Override
   public int getOffset() {
      return 4;
   }

   @Override
   public double[][] getAABBExtras() {
      return new double[][]{{1.5, 3.5, -4.5, -4.5, 1.0, -1.0}};
   }

   @Override
   public int[][] getAllPorts(ForgeDirection dir) {
      return this.rotatePorts(
         new int[][]{
            {1, 0, -1, ForgeDirection.EAST.ordinal()},
            {-1, 0, -1, ForgeDirection.WEST.ordinal()},
            {1, 0, 2, ForgeDirection.EAST.ordinal()},
            {-1, 0, 2, ForgeDirection.WEST.ordinal()}
         },
         dir
      );
   }

   @Override
   public boolean checkRequirement(World world, int x, int y, int z, ForgeDirection dir, int o) {
      return super.checkRequirement(world, x, y, z, dir, o);
   }

   @Override
   public void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      super.fillSpace(world, x, y, z, dir, o);

      for (int[] offset : this.getAllPorts(dir)) {
         this.makeExtra(world, x + offset[0], y + offset[1], z + offset[2]);
      }
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      int[] pos = this.findCore(world, x, y, z);
      if (pos != null) {
         TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
         if (te instanceof TileEntityFusionBoiler) {
            TileEntityFusionBoiler boiler = (TileEntityFusionBoiler)te;
            List<String> text = new ArrayList<>();
            text.add(EnumChatFormatting.GREEN + "-> " + EnumChatFormatting.RESET + BobMathUtil.format(boiler.plasmaEnergy) + " TU");

            for (int i = 0; i < boiler.getAllTanks().length; i++) {
               FluidTank tank = boiler.getAllTanks()[i];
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

            ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
         }
      }
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      this.addStandardInfo(stack, player, list, ext);
   }
}
