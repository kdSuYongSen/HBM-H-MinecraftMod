// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/handler/atmosphere/IBlockSealable.java（1:1，仅重写包名）
package com.hbm.hashup.space.handler.atmosphere;

import com.hbm.blocks.BlockDummyable;
import com.hbm.handler.MultiblockHandlerXR;
import com.hbm.hashup.space.handler.SpaceThreeInts;
import java.util.List;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public interface IBlockSealable {
   boolean isSealed(World var1, int var2, int var3, int var4);

   default void updateSealedState(World world, int x, int y, int z) {
      SpaceThreeInts pos = new SpaceThreeInts(x, y, z);
      List<AtmosphereBlob> nearbyBlobs = ChunkAtmosphereManager.proxy.getBlobsWithinRadius(world, pos);
      if (this instanceof BlockDummyable) {
         BlockDummyable block = (BlockDummyable)this;
         int meta = world.getBlockMetadata(x, y, z);
         int[] rot = MultiblockHandlerXR.rotate(block.getDimensions(), ForgeDirection.getOrientation(meta - 10));

         for (int a = x - rot[4]; a <= x + rot[5]; a++) {
            for (int b = y - rot[1]; b <= y + rot[0]; b++) {
               for (int c = z - rot[2]; c <= z + rot[3]; c++) {
                  ChunkAtmosphereManager.proxy.onSealableChange(world, new SpaceThreeInts(a, b, c), this, nearbyBlobs);
               }
            }
         }
      } else {
         ChunkAtmosphereManager.proxy.onSealableChange(world, pos, this, nearbyBlobs);
      }
   }
}
