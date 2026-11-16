package com.hbm.blocks.machine.fusion;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.tileentity.machine.fusion.TileEntityFusionCoupler;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class MachineFusionCoupler extends BlockDummyable implements ITooltipProvider {
   public MachineFusionCoupler() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return meta >= 12 ? new TileEntityFusionCoupler() : null;
   }

   @Override
   public int[] getDimensions() {
      return new int[]{3, 0, 1, 1, 1, 1};
   }

   @Override
   public int getOffset() {
      return 0;
   }

   @Override
   public double[][] getAABBExtras() {
      return new double[][]{{1.5, 3.5, 1.0, -1.0, 1.5, 1.5}, {1.5, 3.5, 1.0, -1.0, -1.5, -1.5}};
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      this.addStandardInfo(stack, player, list, ext);
   }
}
