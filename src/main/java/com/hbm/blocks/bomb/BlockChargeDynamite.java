package com.hbm.blocks.bomb;

import com.hbm.explosion.ExplosionNT;
import com.hbm.interfaces.IBomb;
import com.hbm.particle.helper.ExplosionSmallCreator;
import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.world.World;

public class BlockChargeDynamite extends BlockChargeBase {
   public static int renderID = RenderingRegistry.getNextAvailableRenderId();

   @Override
   public IBomb.BombReturnCode explode(World world, int x, int y, int z) {
      if (!world.isRemote) {
         safe = true;
         world.setBlockToAir(x, y, z);
         safe = false;
         ExplosionNT exp = new ExplosionNT(world, null, x + 0.5, y + 0.5, z + 0.5, 4.0F);
         exp.explode();
         ExplosionSmallCreator.composeEffect(world, x + 0.5, y + 0.5, z + 0.5, 15, 3.0F, 1.25F);
         return IBomb.BombReturnCode.DETONATED;
      } else {
         return IBomb.BombReturnCode.UNDEFINED;
      }
   }

   public int getRenderType() {
      return renderID;
   }
}
