package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityMachineIntake;
import com.hbm.util.BobMathUtil;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.util.ForgeDirection;

public class MachineIntake extends BlockDummyable implements ILookOverlay {
   public MachineIntake() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return (TileEntity)(meta >= 12 ? new TileEntityMachineIntake() : new TileEntityProxyCombo().power().fluid());
   }

   @Override
   public int[] getDimensions() {
      return new int[]{0, 0, 1, 0, 1, 0};
   }

   @Override
   public int getOffset() {
      return 0;
   }

   @Override
   public int[][] getAllPorts(ForgeDirection dir) {
      return this.rotatePorts(
         new int[][]{
            {1, 0, 0, ForgeDirection.SOUTH.ordinal()},
            {0, 0, 0, ForgeDirection.SOUTH.ordinal()},
            {0, 0, -1, ForgeDirection.NORTH.ordinal()},
            {1, 0, -1, ForgeDirection.NORTH.ordinal()},
            {1, 0, 0, ForgeDirection.EAST.ordinal()},
            {1, 0, -1, ForgeDirection.EAST.ordinal()},
            {0, 0, 0, ForgeDirection.WEST.ordinal()},
            {0, 0, -1, ForgeDirection.WEST.ordinal()}
         },
         dir
      );
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      int[] pos = this.findCore(world, x, y, z);
      if (pos != null) {
         TileEntity te = world.getTileEntity(pos[0], pos[1], pos[2]);
         if (te instanceof TileEntityMachineIntake) {
            TileEntityMachineIntake intake = (TileEntityMachineIntake)te;
            List<String> text = new ArrayList<>();
            text.add(
               (intake.power < intake.getMaxPower() / 20L ? EnumChatFormatting.RED : EnumChatFormatting.GREEN)
                  + "Power: "
                  + BobMathUtil.getShortNumber(intake.power)
                  + "HE"
            );
            text.add(
               EnumChatFormatting.RED
                  + "<- "
                  + EnumChatFormatting.RESET
                  + intake.compair.getTankType().getLocalizedName()
                  + ": "
                  + intake.compair.getFill()
                  + "/"
                  + intake.compair.getMaxFill()
                  + "mB"
            );
            ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
         }
      }
   }
}
