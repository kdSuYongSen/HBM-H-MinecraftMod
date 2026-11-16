package com.hbm.explosion.vanillant.standard;

import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.interfaces.IExplosionSFX;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.ExplosionVanillaNewTechnologyCompressedAffectedBlockPositionDataForClientEffectsAndParticleHandlingPacket;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import java.util.List;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;

public class ExplosionEffectStandard implements IExplosionSFX {
   @Override
   public void doEffect(ExplosionVNT explosion, World world, double x, double y, double z, float size) {
      if (!world.isRemote) {
         world.playSoundEffect(x, y, z, "random.explode", 4.0F, (1.0F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.2F) * 0.7F);
         PacketDispatcher.wrapper
            .sendToAllAround(
               new ExplosionVanillaNewTechnologyCompressedAffectedBlockPositionDataForClientEffectsAndParticleHandlingPacket(
                  x, y, z, explosion.size, explosion.compat.affectedBlockPositions
               ),
               new TargetPoint(world.provider.dimensionId, x, y, z, 250.0)
            );
      }
   }

   public static void performClient(World world, double x, double y, double z, float size, List affectedBlocks) {
      if (size >= 2.0F) {
         world.spawnParticle("hugeexplosion", x, y, z, 1.0, 0.0, 0.0);
      } else {
         world.spawnParticle("largeexplode", x, y, z, 1.0, 0.0, 0.0);
      }

      int count = affectedBlocks.size();

      for (int i = 0; i < count; i++) {
         ChunkPosition pos = (ChunkPosition)affectedBlocks.get(i);
         int pX = pos.chunkPosX;
         int pY = pos.chunkPosY;
         int pZ = pos.chunkPosZ;
         double oX = pX + world.rand.nextFloat();
         double oY = pY + world.rand.nextFloat();
         double oZ = pZ + world.rand.nextFloat();
         double dX = oX - x;
         double dY = oY - y;
         double dZ = oZ - z;
         double delta = MathHelper.sqrt_double(dX * dX + dY * dY + dZ * dZ) / 1.0;
         dX /= delta;
         dY /= delta;
         dZ /= delta;
         double mod = 0.5 / (delta / size + 0.1);
         mod *= world.rand.nextFloat() * world.rand.nextFloat() + 0.3F;
         dX *= mod;
         dY *= mod;
         dZ *= mod;
         world.spawnParticle("explode", (oX + x * 1.0) / 2.0, (oY + y * 1.0) / 2.0, (oZ + z * 1.0) / 2.0, dX, dY, dZ);
         world.spawnParticle("smoke", oX, oY, oZ, dX, dY, dZ);
      }
   }
}
