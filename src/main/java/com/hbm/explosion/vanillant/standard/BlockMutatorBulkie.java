package com.hbm.explosion.vanillant.standard;

import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.interfaces.IBlockMutator;
import com.hbm.inventory.RecipesCommon;
import net.minecraft.block.Block;
import net.minecraft.util.Vec3;

public class BlockMutatorBulkie implements IBlockMutator {
   protected RecipesCommon.MetaBlock metaBlock;

   public BlockMutatorBulkie(Block block) {
      this(block, 0);
   }

   public BlockMutatorBulkie(Block block, int meta) {
      this.metaBlock = new RecipesCommon.MetaBlock(block, meta);
   }

   @Override
   public void mutatePre(ExplosionVNT explosion, Block block, int meta, int x, int y, int z) {
      if (block.isNormalCube()) {
         Vec3 vec = Vec3.createVectorHelper(x + 0.5 - explosion.posX, y + 0.5 - explosion.posY, z + 0.5 - explosion.posZ);
         if (vec.lengthVector() >= explosion.size - 0.5) {
            explosion.world.setBlock(x, y, z, this.metaBlock.block, this.metaBlock.meta, 3);
         }
      }
   }

   @Override
   public void mutatePost(ExplosionVNT explosion, int x, int y, int z) {
   }
}
