package com.hbm.explosion.vanillant.interfaces;

import com.hbm.explosion.vanillant.ExplosionVNT;
import java.util.HashMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public interface IEntityProcessor {
   HashMap<EntityPlayer, Vec3> process(ExplosionVNT var1, World var2, double var3, double var5, double var7, float var9);
}
