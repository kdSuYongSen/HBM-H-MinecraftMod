package com.hbm.blocks.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityMachineIGenerator;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.util.ForgeDirection;

public class MachineIGenerator extends BlockDummyable implements ILookOverlay {
   public MachineIGenerator(Material p_i45386_1_) {
      super(p_i45386_1_);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityMachineIGenerator();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo(false, true, true) : new TileEntityProxyCombo(true, false, false);
      }
   }

   @Override
   public int getRenderType() {
      return -1;
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public boolean renderAsNormalBlock() {
      return false;
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (world.isRemote) {
         return true;
      } else if (!player.isSneaking()) {
         int[] pos = this.findCore(world, x, y, z);
         return pos != null;
      } else {
         return false;
      }
   }

   @Override
   public void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      super.fillSpace(world, x, y, z, dir, o);
   }

   @Override
   public int[] getDimensions() {
      return new int[]{0, 0, 0, 0, 0, 0};
   }

   @Override
   public int getOffset() {
      return 0;
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      List<String> text = new ArrayList<>();
      text.add("In memory of all that we have lost");
      ILookOverlay.printGeneric(event, "Industrial Generator Memorial", 16744448, 8404992, text);
   }
}
