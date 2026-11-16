package com.hbm.blocks.bomb;

import com.hbm.blocks.BlockDummyable;
import com.hbm.interfaces.IBomb;
import com.hbm.tileentity.bomb.TileEntityLaunchPadRusted;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public class LaunchPadRusted extends BlockDummyable implements IBomb {
   public LaunchPadRusted(Material mat) {
      super(mat);
      this.bounding.add(AxisAlignedBB.getBoundingBox(-1.5, 0.0, -1.5, -0.5, 1.0, -0.5));
      this.bounding.add(AxisAlignedBB.getBoundingBox(0.5, 0.0, -1.5, 1.5, 1.0, -0.5));
      this.bounding.add(AxisAlignedBB.getBoundingBox(-1.5, 0.0, 0.5, -0.5, 1.0, 1.5));
      this.bounding.add(AxisAlignedBB.getBoundingBox(0.5, 0.0, 0.5, 1.5, 1.0, 1.5));
      this.bounding.add(AxisAlignedBB.getBoundingBox(-0.5, 0.5, -1.5, 0.5, 1.0, 1.5));
      this.bounding.add(AxisAlignedBB.getBoundingBox(-1.5, 0.5, -0.5, 1.5, 1.0, 0.5));
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return meta >= 12 ? new TileEntityLaunchPadRusted() : null;
   }

   public Item getItemDropped(int i, Random rand, int j) {
      return null;
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      return this.standardOpenBehavior(world, x, y, z, player, 0);
   }

   @Override
   public int[] getDimensions() {
      return new int[]{0, 0, 1, 1, 1, 1};
   }

   @Override
   public int getOffset() {
      return 1;
   }

   @Override
   public IBomb.BombReturnCode explode(World world, int x, int y, int z) {
      if (!world.isRemote) {
         int[] corePos = this.findCore(world, x, y, z);
         if (corePos != null) {
            TileEntity core = world.getTileEntity(corePos[0], corePos[1], corePos[2]);
            if (core instanceof TileEntityLaunchPadRusted) {
               TileEntityLaunchPadRusted entity = (TileEntityLaunchPadRusted)core;
               return entity.launch();
            }
         }
      }

      return IBomb.BombReturnCode.UNDEFINED;
   }

   @Override
   public void onNeighborBlockChange(World world, int x, int y, int z, Block blockIn) {
      if (!world.isRemote) {
         int[] corePos = this.findCore(world, x, y, z);
         if (corePos != null) {
            TileEntity core = world.getTileEntity(corePos[0], corePos[1], corePos[2]);
            if (core instanceof TileEntityLaunchPadRusted) {
               TileEntityLaunchPadRusted launchpad = (TileEntityLaunchPadRusted)core;
               launchpad.updateRedstonePower(x, y, z);
            }
         }
      }

      super.onNeighborBlockChange(world, x, y, z, blockIn);
   }
}
