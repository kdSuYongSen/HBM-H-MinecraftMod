package com.hbm.blocks.turret;

import java.util.Random;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

public abstract class TurretBase extends BlockContainer {
   Random rand = new Random();

   public TurretBase(Material mat) {
      super(mat);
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

   public abstract boolean executeHoldAction(World var1, int var2, double var3, double var5, int var7, int var8, int var9);

   public abstract void executeReleaseAction(World var1, int var2, double var3, double var5, int var7, int var8, int var9);
}
