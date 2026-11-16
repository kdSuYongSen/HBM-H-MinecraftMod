package com.hbm.uninos;

import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import net.minecraft.world.World;

public interface INetworkProvider<T extends NodeNet> {
   T provideNetwork();

   GenNode<T> provideNode(BlockPos... var1);

   default void spawnDebugParticles(World world, DirPos pos, boolean receive) {
   }
}
