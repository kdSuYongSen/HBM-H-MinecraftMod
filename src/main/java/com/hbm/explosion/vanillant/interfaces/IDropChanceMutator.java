package com.hbm.explosion.vanillant.interfaces;

import com.hbm.explosion.vanillant.ExplosionVNT;
import net.minecraft.block.Block;

public interface IDropChanceMutator {
   float mutateDropChance(ExplosionVNT var1, Block var2, int var3, int var4, int var5, float var6);
}
