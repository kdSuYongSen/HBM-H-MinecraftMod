package com.hbm.blocks.turret;

import com.hbm.tileentity.turret.TileEntityTurretSentryDamaged;
import java.util.Random;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class TurretSentryDamaged extends BlockContainer {
   public TurretSentryDamaged() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new TileEntityTurretSentryDamaged();
   }

   public int getRenderType() {
      return -1;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public Item getItemDropped(int i, Random rand, int j) {
      return null;
   }
}
