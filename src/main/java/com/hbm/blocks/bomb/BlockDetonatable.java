package com.hbm.blocks.bomb;

import api.hbm.block.IFuckingExplode;
import com.hbm.blocks.generic.BlockFlammable;
import com.hbm.entity.item.EntityTNTPrimedBase;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;

public abstract class BlockDetonatable extends BlockFlammable implements IFuckingExplode {
   protected int popFuse;
   protected boolean detonateOnCollision;
   protected boolean detonateOnShot;

   public BlockDetonatable(Material mat, int en, int flam, int popFuse, boolean detonateOnCollision, boolean detonateOnShot) {
      super(mat, en, flam);
      this.popFuse = popFuse;
      this.detonateOnCollision = detonateOnCollision;
      this.detonateOnShot = detonateOnShot;
   }

   public void onBlockDestroyedByExplosion(World world, int x, int y, int z, Explosion explosion) {
      if (!world.isRemote) {
         EntityTNTPrimedBase tntPrimed = new EntityTNTPrimedBase(
            world, x + 0.5, y + 0.5, z + 0.5, explosion != null ? explosion.getExplosivePlacedBy() : null, this
         );
         tntPrimed.fuse = this.popFuse <= 0 ? 0 : world.rand.nextInt(this.popFuse) + this.popFuse / 2;
         tntPrimed.detonateOnCollision = this.detonateOnCollision;
         world.spawnEntityInWorld(tntPrimed);
      }
   }

   public boolean canDropFromExplosion(Explosion explosion) {
      return false;
   }

   public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
      if (!world.isRemote && this.shouldIgnite(world, x, y, z)) {
         world.setBlockToAir(x, y, z);
         this.onBlockDestroyedByExplosion(world, x, y, z, null);
      }
   }

   public void onShot(World world, int x, int y, int z) {
      if (this.detonateOnShot) {
         world.setBlockToAir(x, y, z);
         this.explodeEntity(world, x, y, z, null);
      }
   }
}
