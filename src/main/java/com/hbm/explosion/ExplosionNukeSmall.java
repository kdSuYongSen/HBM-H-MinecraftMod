package com.hbm.explosion;

import com.hbm.config.BombConfig;
import com.hbm.entity.logic.EntityNukeExplosionMK5;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.main.MainRegistry;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.world.WorldUtil;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

@Deprecated
public class ExplosionNukeSmall {
   public static ExplosionNukeSmall.MukeParams PARAMS_SAFE = new ExplosionNukeSmall.MukeParams() {
      {
         this.safe = true;
         this.killRadius = 45.0F;
         this.radiationLevel = 2.0F;
      }
   };
   public static ExplosionNukeSmall.MukeParams PARAMS_TOTS = new ExplosionNukeSmall.MukeParams() {
      {
         this.blastRadius = 10.0F;
         this.killRadius = 30.0F;
         this.particle = "tinytot";
         this.shrapnelCount = 0;
         this.resolution = 32;
         this.radiationLevel = 1.0F;
      }
   };
   public static ExplosionNukeSmall.MukeParams PARAMS_LOW = new ExplosionNukeSmall.MukeParams() {
      {
         this.blastRadius = 15.0F;
         this.killRadius = 45.0F;
         this.radiationLevel = 2.0F;
      }
   };
   public static ExplosionNukeSmall.MukeParams PARAMS_MEDIUM = new ExplosionNukeSmall.MukeParams() {
      {
         this.blastRadius = 20.0F;
         this.killRadius = 55.0F;
         this.radiationLevel = 3.0F;
      }
   };
   public static ExplosionNukeSmall.MukeParams PARAMS_HIGH = new ExplosionNukeSmall.MukeParams() {
      {
         this.miniNuke = false;
         this.blastRadius = BombConfig.fatmanRadius;
         this.shrapnelCount = 0;
      }
   };

   public static void explode(World world, double posX, double posY, double posZ, ExplosionNukeSmall.MukeParams params) {
      if (params.particle != null) {
         NBTTagCompound data = new NBTTagCompound();
         data.setString("type", params.particle);
         if (params.particle.equals("muke") && (MainRegistry.polaroidID == 11 || world.rand.nextInt(100) == 0)) {
            data.setBoolean("balefire", true);
         }

         PacketThreading.createAllAroundThreadedPacket(
            new AuxParticlePacketNT(data, posX, posY + 0.5, posZ), new TargetPoint(world.provider.dimensionId, posX, posY, posZ, 250.0)
         );
      }

      world.playSoundEffect(posX, posY, posZ, "hbm:weapon.mukeExplosion", 15.0F, 1.0F);
      if (params.shrapnelCount > 0) {
         ExplosionLarge.spawnShrapnels(world, posX, posY, posZ, params.shrapnelCount);
      }

      if (params.miniNuke && !params.safe) {
         new ExplosionNT(world, null, posX, posY, posZ, params.blastRadius)
            .addAllAttrib(params.explosionAttribs)
            .overrideResolution(params.resolution)
            .explode();
      }

      if (params.killRadius > 0.0F) {
         ExplosionNukeGeneric.dealDamage(world, posX, posY, posZ, params.killRadius);
      }

      if (!params.miniNuke) {
         WorldUtil.loadAndSpawnEntityInWorld(EntityNukeExplosionMK5.statFac(world, (int)params.blastRadius, posX, posY, posZ));
      }

      if (params.miniNuke) {
         float radMod = params.radiationLevel / 3.0F;

         for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
               if (Math.abs(i) + Math.abs(j) < 4) {
                  ChunkRadiationManager.proxy
                     .incrementRad(
                        world,
                        (int)Math.floor(posX + i * 16),
                        (int)Math.floor(posY),
                        (int)Math.floor(posZ + j * 16),
                        50 / (Math.abs(i) + Math.abs(j) + 1) * radMod
                     );
               }
            }
         }
      }
   }

   public static class MukeParams {
      public boolean miniNuke = true;
      public boolean safe = false;
      public float blastRadius;
      public float killRadius;
      public float radiationLevel = 1.0F;
      public String particle = "muke";
      public int shrapnelCount = 25;
      public int resolution = 64;
      public ExplosionNT.ExAttrib[] explosionAttribs = new ExplosionNT.ExAttrib[]{
         ExplosionNT.ExAttrib.FIRE, ExplosionNT.ExAttrib.NOPARTICLE, ExplosionNT.ExAttrib.NOSOUND, ExplosionNT.ExAttrib.NODROP, ExplosionNT.ExAttrib.NOHURT
      };
   }
}
