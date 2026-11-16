package com.hbm.explosion.vanillant.interfaces;

import com.hbm.explosion.vanillant.ExplosionVNT;
import net.minecraft.block.Block;

public interface IBlockMutator {
   void mutatePre(ExplosionVNT var1, Block var2, int var3, int var4, int var5, int var6);

   void mutatePost(ExplosionVNT var1, int var2, int var3, int var4);
}
