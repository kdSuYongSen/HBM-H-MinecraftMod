package com.hbm.blocks.machine.albion;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.albion.TileEntityPADipole;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockPADipole extends BlockDummyable implements ITooltipProvider {
   public BlockPADipole() {
      super(Material.iron);
      this.setCreativeTab(MainRegistry.machineTab);
      this.setBlockTextureName("hbm:block_steel");
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityPADipole();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo().power().fluid() : null;
      }
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      return this.standardOpenBehavior(world, x, y, z, player, side);
   }

   @Override
   public int[] getDimensions() {
      return new int[]{1, 1, 1, 1, 1, 1};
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
   public int[][] getAllPorts(ForgeDirection dir) {
      return this.rotatePorts(
         new int[][]{
            {1, -1, 0, ForgeDirection.DOWN.ordinal()},
            {-1, -1, 0, ForgeDirection.DOWN.ordinal()},
            {0, -1, 1, ForgeDirection.DOWN.ordinal()},
            {0, -1, -1, ForgeDirection.DOWN.ordinal()},
            {1, 1, 0, ForgeDirection.UP.ordinal()},
            {-1, 1, 0, ForgeDirection.UP.ordinal()},
            {0, 1, 1, ForgeDirection.UP.ordinal()},
            {0, 1, -1, ForgeDirection.UP.ordinal()}
         },
         dir
      );
   }

   @Override
   public double[][] getAABBExtras() {
      return new double[][]{
         {0.9, 0.1, -0.4, 0.4, 1.5, 1.5}, {0.9, 0.1, -0.4, 0.4, -1.5, -1.5}, {0.9, 0.1, 1.5, 1.5, -0.4, 0.4}, {0.9, 0.1, -1.5, -1.5, -0.4, 0.4}
      };
   }

   @Override
   public void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      super.fillSpace(world, x, y, z, dir, o);

      for (int[] offset : this.getAllPorts(dir)) {
         this.makeExtra(world, x + offset[0], y + offset[1], z + offset[2]);
      }
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      this.addStandardInfo(stack, player, list, ext);
   }
}
