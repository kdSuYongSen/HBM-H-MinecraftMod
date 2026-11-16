package com.hbm.blocks.generic;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

public class BlockLithium extends BlockBeaconable {
   public BlockLithium(Material material) {
      super(material);
   }

   private boolean touchesWater(World world, int x, int y, int z) {
      return world.isRemote
         ? false
         : world.getBlock(x + 1, y, z).getMaterial() == Material.water
            || world.getBlock(x - 1, y, z).getMaterial() == Material.water
            || world.getBlock(x, y + 1, z).getMaterial() == Material.water
            || world.getBlock(x, y - 1, z).getMaterial() == Material.water
            || world.getBlock(x, y, z + 1).getMaterial() == Material.water
            || world.getBlock(x, y, z - 1).getMaterial() == Material.water;
   }

   public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
      if (this.touchesWater(world, x, y, z)) {
         world.func_147480_a(x, y, z, false);
         world.newExplosion(null, x + 0.5, y + 0.5, z + 0.5, 15.0F, false, true);
      }
   }

   public int onBlockPlaced(World world, int x, int y, int z, int side, float fx, float fy, float fz, int meta) {
      if (this.touchesWater(world, x, y, z)) {
         world.func_147480_a(x, y, z, false);
         world.newExplosion(null, x + 0.5, y + 0.5, z + 0.5, 15.0F, false, true);
      }

      return meta;
   }

   @SideOnly(Side.CLIENT)
   public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
      if (world.canLightningStrikeAt(x, y + 1, z)) {
         float ox = rand.nextFloat();
         float oz = rand.nextFloat();
         world.spawnParticle("largesmoke", x + ox, y + 1, z + oz, 0.0, 0.0, 0.0);
      }
   }
}
