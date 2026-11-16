package com.hbm.blocks.turret;

import com.hbm.tileentity.turret.TileEntityTurretHowardDamaged;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class TurretHowardDamaged extends TurretBaseNT {
   public TurretHowardDamaged(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return meta >= 12 ? new TileEntityTurretHowardDamaged() : null;
   }

   @Override
   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float fX, float fY, float fZ) {
      return false;
   }

   public Item getItemDropped(int i, Random rand, int j) {
      return null;
   }
}
