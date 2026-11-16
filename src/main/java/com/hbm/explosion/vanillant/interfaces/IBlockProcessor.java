package com.hbm.explosion.vanillant.interfaces;

import com.hbm.explosion.vanillant.ExplosionVNT;
import java.util.HashSet;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;

public interface IBlockProcessor {
   void process(ExplosionVNT var1, World var2, double var3, double var5, double var7, HashSet<ChunkPosition> var9);
}
