package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityCondenserPowered;
import com.hbm.util.BobMathUtil;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.util.ForgeDirection;

public class MachineCondenserPowered extends BlockDummyable implements ILookOverlay {
   public MachineCondenserPowered(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World p_149915_1_, int meta) {
      if (meta >= 12) {
         return new TileEntityCondenserPowered();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo().power().fluid() : null;
      }
   }

   @Override
   public int[] getDimensions() {
      return new int[]{2, 0, 1, 1, 3, 3};
   }

   @Override
   public int getOffset() {
      return 1;
   }

   @Override
   public int[][] getAllPorts(ForgeDirection dir) {
      return this.rotatePorts(
         new int[][]{
            {3, 1, 0, ForgeDirection.EAST.ordinal()},
            {-3, 1, 0, ForgeDirection.WEST.ordinal()},
            {1, 1, 1, ForgeDirection.SOUTH.ordinal()},
            {-1, 1, 1, ForgeDirection.SOUTH.ordinal()},
            {1, 1, -1, ForgeDirection.NORTH.ordinal()},
            {-1, 1, -1, ForgeDirection.NORTH.ordinal()}
         },
         dir
      );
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
         if (te instanceof TileEntityCondenserPowered) {
            TileEntityCondenserPowered tower = (TileEntityCondenserPowered)te;
            List<String> text = new ArrayList<>();
            text.add(BobMathUtil.getShortNumber(tower.power) + "HE / " + BobMathUtil.getShortNumber(TileEntityCondenserPowered.maxPower) + "HE");

            for (int i = 0; i < tower.tanks.length; i++) {
               text.add(
                  (i < 1 ? EnumChatFormatting.GREEN + "-> " : EnumChatFormatting.RED + "<- ")
                     + EnumChatFormatting.RESET
                     + tower.tanks[i].getTankType().getLocalizedName()
                     + ": "
                     + String.format(Locale.US, "%,d", tower.tanks[i].getFill())
                     + "/"
                     + String.format(Locale.US, "%,d", tower.tanks[i].getMaxFill())
                     + "mB"
               );
            }

            ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
         }
      }
   }
}
