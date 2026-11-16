package com.hbm.items.weapon.grenade;

import com.hbm.entity.effect.EntityCloudFleija;
import com.hbm.entity.effect.EntityFireLingering;
import com.hbm.entity.grenade.EntityGrenadeUniversal;
import com.hbm.entity.logic.EntityNukeExplosionMK3;
import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.entity.projectile.EntityBulletBeamBase;
import com.hbm.explosion.ExplosionNukeGeneric;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.BlockAllocatorStandard;
import com.hbm.explosion.vanillant.standard.BlockMutatorFire;
import com.hbm.explosion.vanillant.standard.BlockProcessorStandard;
import com.hbm.explosion.vanillant.standard.EntityProcessorCrossSmooth;
import com.hbm.explosion.vanillant.standard.ExplosionEffectTiny;
import com.hbm.explosion.vanillant.standard.ExplosionEffectWeapon;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.items.ItemEnumMulti;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.factory.Lego;
import com.hbm.items.weapon.sedna.factory.XFactoryCatapult;
import com.hbm.main.MainRegistry;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.saveddata.satellites.SatelliteDetector;
import com.hbm.util.DamageResistanceHandler;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class ItemGrenadeFilling extends ItemEnumMulti {
   public static BulletConfig fragmentation;
   public static BulletConfig pellets;
   public static BulletConfig pellets_heavy;
   public static BulletConfig laser;
   public static Consumer<EntityGrenadeUniversal> EXPLODE_POWDER = grenade -> standardExplode(grenade, 5.0F, 10.0F, 5.0F, 0.0F);
   public static Consumer<EntityGrenadeUniversal> EXPLODE_HE = grenade -> standardExplode(grenade, 7.5F, 25.0F, 10.0F, 0.1F);
   public static Consumer<EntityGrenadeUniversal> EXPLODE_CLUSTER = grenade -> {
      standardExplode(grenade, 7.5F, 15.0F, 10.0F, 0.1F);
      int frags = 30;
      if (grenade.getShell() == ItemGrenadeShell.EnumGrenadeShell.FRAG) {
         frags = (int)(frags * 1.25);
      }

      for (int i = 0; i < frags; i++) {
         EntityBulletBaseMK4 bullet = new EntityBulletBaseMK4(
            grenade.worldObj,
            pellets,
            15.0F,
            0.0F,
            grenade.worldObj.rand.nextFloat() * 2.0F * (float) Math.PI,
            (grenade.worldObj.rand.nextFloat() * 0.5F + 0.5F) * (float) Math.PI
         );
         bullet.setPosition(grenade.posX, grenade.posY + 0.05, grenade.posZ);
         bullet.motionX *= 0.5;
         bullet.motionY *= 0.75;
         bullet.motionZ *= 0.5;
         grenade.worldObj.spawnEntityInWorld(bullet);
      }
   };
   public static Consumer<EntityGrenadeUniversal> EXPLODE_CLUSTER_HEAVY = grenade -> {
      standardExplode(grenade, 7.5F, 15.0F, 10.0F, 0.1F);
      int frags = 15;

      for (int i = 0; i < frags; i++) {
         EntityBulletBaseMK4 bullet = new EntityBulletBaseMK4(
            grenade.worldObj,
            pellets_heavy,
            30.0F,
            0.0F,
            grenade.worldObj.rand.nextFloat() * 2.0F * (float) Math.PI,
            (grenade.worldObj.rand.nextFloat() * 0.5F + 0.5F) * (float) Math.PI
         );
         bullet.setPosition(grenade.posX, grenade.posY + 0.05, grenade.posZ);
         bullet.motionX *= 0.5;
         bullet.motionY *= 1.25;
         bullet.motionZ *= 0.5;
         grenade.worldObj.spawnEntityInWorld(bullet);
      }
   };
   public static Consumer<EntityGrenadeUniversal> EXPLODE_DEMO = grenade -> {
      ExplosionVNT vnt = new ExplosionVNT(grenade.worldObj, grenade.posX, grenade.posY, grenade.posZ, 5.0F, grenade.getThrower());
      vnt.setBlockAllocator(new BlockAllocatorStandard());
      vnt.setBlockProcessor(new BlockProcessorStandard());
      vnt.setEntityProcessor(new EntityProcessorCrossSmooth(1.0, 10.0F));
      vnt.setPlayerProcessor(new PlayerProcessorStandard());
      vnt.setSFX(new ExplosionEffectWeapon(10, 2.5F, 1.0F));
      vnt.explode();
   };
   public static Consumer<EntityGrenadeUniversal> EXPLODE_INC = grenade -> {
      World world = grenade.worldObj;
      standardExplode(grenade, 3.0F, 10.0F);
      EntityFireLingering fire = new EntityFireLingering(world).setArea(6.0F, 2.0F).setDuration(200).setType(EntityFireLingering.TYPE_DIESEL);
      fire.setPosition(grenade.posX, grenade.posY, grenade.posZ);
      world.spawnEntityInWorld(fire);

      for (int dx = -2; dx <= 2; dx++) {
         for (int dy = -2; dy <= 2; dy++) {
            for (int dz = -2; dz <= 2; dz++) {
               int x = (int)Math.floor(grenade.posX) + dx;
               int y = (int)Math.floor(grenade.posY) + dy;
               int z = (int)Math.floor(grenade.posZ) + dz;
               if (world.getBlock(x, y, z).isAir(grenade.worldObj, x, y, z)) {
                  for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
                     if (world.getBlock(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ)
                        .isFlammable(world, x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ, dir.getOpposite())) {
                        world.setBlock(x, y, z, Blocks.fire);
                        break;
                     }
                  }
               }
            }
         }
      }
   };
   public static Consumer<EntityGrenadeUniversal> EXPLODE_WP = grenade -> {
      World world = grenade.worldObj;
      standardExplode(grenade, 3.0F, 10.0F);
      EntityFireLingering fire = new EntityFireLingering(world).setArea(6.0F, 2.0F).setDuration(600).setType(EntityFireLingering.TYPE_PHOSPHORUS);
      fire.setPosition(grenade.posX, grenade.posY, grenade.posZ);
      world.spawnEntityInWorld(fire);

      for (int dx = -3; dx <= 3; dx++) {
         for (int dy = -3; dy <= 3; dy++) {
            for (int dz = -3; dz <= 3; dz++) {
               int x = (int)Math.floor(grenade.posX) + dx;
               int y = (int)Math.floor(grenade.posY) + dy;
               int z = (int)Math.floor(grenade.posZ) + dz;
               if (world.getBlock(x, y, z).isAir(grenade.worldObj, x, y, z)) {
                  for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
                     if (world.getBlock(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ)
                        .isFlammable(world, x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ, dir.getOpposite())) {
                        world.setBlock(x, y, z, Blocks.fire);
                        break;
                     }
                  }
               }
            }
         }
      }

      for (int i = 0; i < 3; i++) {
         NBTTagCompound haze = new NBTTagCompound();
         haze.setString("type", "haze");
         PacketThreading.createAllAroundThreadedPacket(
            new AuxParticlePacketNT(
               haze, grenade.posX + grenade.worldObj.rand.nextGaussian() * 4.0, grenade.posY, grenade.posZ + grenade.worldObj.rand.nextGaussian() * 4.0
            ),
            new TargetPoint(grenade.dimension, grenade.posX, grenade.posY, grenade.posZ, 150.0)
         );
      }
   };
   public static Consumer<EntityGrenadeUniversal> EXPLODE_EMP = grenade -> {
      explodeStandardEnergy(grenade, 15.0F, 3.0F, DamageResistanceHandler.DamageClass.ELECTRIC, 0.5F, 0.5F, 1.0F, 3.0F);
      ExplosionNukeGeneric.empBlast(grenade.worldObj, (int)Math.floor(grenade.posX), (int)Math.floor(grenade.posY), (int)Math.floor(grenade.posZ), 5);
   };
   public static Consumer<EntityGrenadeUniversal> EXPLODE_PLASMA = grenade -> explodeStandardEnergy(
      grenade, 50.0F, 5.0F, DamageResistanceHandler.DamageClass.PLASMA, 0.5F, 1.0F, 0.5F, 4.0F
   );
   public static Consumer<EntityGrenadeUniversal> EXPLODE_LASER = grenade -> {
      tinyExplode(grenade, 2.0F, 5.0F);
      double x = grenade.posX;
      double y = grenade.posY + 0.125;
      double z = grenade.posZ;
      double range = 15.0;
      List<EntityLivingBase> potentialTargets = grenade.worldObj
         .getEntitiesWithinAABB(EntityLivingBase.class, AxisAlignedBB.getBoundingBox(x, y, z, x, y, z).expand(range, range, range));
      Collections.shuffle(potentialTargets);

      for (EntityLivingBase target : potentialTargets) {
         if (target != grenade.getThrower()) {
            Vec3 delta = Vec3.createVectorHelper(target.posX - x, target.posY + target.height / 2.0F - y, target.posZ - z);
            if (!(delta.lengthVector() > range)) {
               EntityBulletBeamBase sub = new EntityBulletBeamBase(grenade.worldObj, laser, 30.0F);
               sub.thrower = grenade.getThrower();
               sub.setPosition(x, y, z);
               sub.setRotationsFromVector(delta);
               sub.performHitscanExternal(delta.lengthVector());
               grenade.worldObj.spawnEntityInWorld(sub);
            }
         }
      }
   };
   public static Consumer<EntityGrenadeUniversal> EXPLODE_NUKE = grenade -> {
      ExplosionVNT vnt = new ExplosionVNT(grenade.worldObj, grenade.posX, grenade.posY, grenade.posZ, 10.0F);
      vnt.setEntityProcessor(new EntityProcessorCrossSmooth(2.0, 100.0F).withRangeMod(1.5F));
      vnt.setPlayerProcessor(new PlayerProcessorStandard());
      vnt.explode();
      XFactoryCatapult.incrementRad(grenade.worldObj, grenade.posX, grenade.posY, grenade.posZ, 1.0F);
      spawnMush(grenade);
   };
   public static Consumer<EntityGrenadeUniversal> EXPLODE_NUKE_DEMO = grenade -> {
      ExplosionVNT vnt = new ExplosionVNT(grenade.worldObj, grenade.posX, grenade.posY, grenade.posZ, 10.0F);
      vnt.setBlockAllocator(new BlockAllocatorStandard(64));
      vnt.setBlockProcessor(new BlockProcessorStandard().withBlockEffect(new BlockMutatorFire()));
      vnt.setEntityProcessor(new EntityProcessorCrossSmooth(2.0, 50.0F).withRangeMod(1.5F));
      vnt.setPlayerProcessor(new PlayerProcessorStandard());
      vnt.explode();
      XFactoryCatapult.incrementRad(grenade.worldObj, grenade.posX, grenade.posY, grenade.posZ, 1.5F);
      spawnMush(grenade);
   };
   public static Consumer<EntityGrenadeUniversal> EXPLODE_SCHRAB = grenade -> {
      EntityNukeExplosionMK3 ex = EntityNukeExplosionMK3.statFacFleija(grenade.worldObj, grenade.posX, grenade.posY, grenade.posZ, 20);
      if (!ex.isDead) {
         grenade.worldObj.playSoundEffect(grenade.posX, grenade.posY, grenade.posZ, "random.explode", 100.0F, grenade.worldObj.rand.nextFloat() * 0.1F + 0.9F);
         grenade.worldObj.spawnEntityInWorld(ex);
         EntityCloudFleija cloud = new EntityCloudFleija(grenade.worldObj, 20);
         cloud.setPosition(grenade.posX, grenade.posY, grenade.posZ);
         grenade.worldObj.spawnEntityInWorld(cloud);
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, MovingObjectPosition> LAMBDA_TINY_EXPLODE = (bullet, mop) -> {
      if (bullet.ticksExisted >= 2) {
         Lego.tinyExplode(bullet, mop, 1.5F);
         bullet.setDead();
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, MovingObjectPosition> LAMBDA_EXPLODE = (bullet, mop) -> {
      if (bullet.ticksExisted >= 2) {
         Lego.standardExplode(bullet, mop, 5.0F);
         bullet.setDead();
      }
   };

   public ItemGrenadeFilling() {
      super(ItemGrenadeFilling.EnumGrenadeFilling.class, true, true);
      fragmentation = new BulletConfig().setLife(3).setThresholdNegation(5.0F).setRicochetAngle(90.0F).setRicochetCount(2);
      pellets = new BulletConfig().setLife(100).setGrav(0.04).setVel(1.5F).setOnImpact(LAMBDA_TINY_EXPLODE);
      pellets_heavy = new BulletConfig().setLife(100).setGrav(0.04).setVel(1.5F).setOnImpact(LAMBDA_EXPLODE);
      laser = new BulletConfig()
         .setBeam()
         .setupDamageClass(DamageResistanceHandler.DamageClass.LASER)
         .setLife(3)
         .setRenderRotations(false)
         .setThresholdNegation(10.0F)
         .setOnBeamImpact(BulletConfig.LAMBDA_STANDARD_BEAM_HIT);
   }

   public static void incrementRad(World world, double posX, double posY, double posZ, float mult) {
      for (int i = -2; i <= 2; i++) {
         for (int j = -2; j <= 2; j++) {
            if (Math.abs(i) + Math.abs(j) < 4) {
               ChunkRadiationManager.proxy
                  .incrementRad(
                     world,
                     (int)Math.floor(posX + i * 16),
                     (int)Math.floor(posY),
                     (int)Math.floor(posZ + j * 16),
                     50.0F / (Math.abs(i) + Math.abs(j) + 1) * mult
                  );
            }
         }
      }
   }

   public static void spawnMush(EntityGrenadeUniversal grenade) {
      SatelliteDetector.reportEvent(grenade.worldObj, 300, SatelliteDetector.BurstIntensity.LOW, grenade.posX, grenade.posZ);
      grenade.worldObj.playSoundEffect(grenade.posX, grenade.posY, grenade.posZ, "hbm:weapon.mukeExplosion", 15.0F, 1.0F);
      NBTTagCompound data = new NBTTagCompound();
      data.setString("type", "muke");
      data.setBoolean("balefire", MainRegistry.polaroidID == 11 || grenade.worldObj.rand.nextInt(100) == 0);
      PacketThreading.createAllAroundThreadedPacket(
         new AuxParticlePacketNT(data, grenade.posX, grenade.posY + 0.5, grenade.posZ),
         new TargetPoint(grenade.dimension, grenade.posX, grenade.posY, grenade.posZ, 250.0)
      );
   }

   public static void explodeStandardEnergy(
      EntityGrenadeUniversal grenade, float damage, float range, DamageResistanceHandler.DamageClass damageClass, float r, float g, float b, float scale
   ) {
      ExplosionVNT vnt = new ExplosionVNT(grenade.worldObj, grenade.posX, grenade.posY, grenade.posZ, range, grenade.getThrower());
      vnt.setEntityProcessor(new EntityProcessorCrossSmooth(1.0, damage).setDamageClass(damageClass));
      vnt.setPlayerProcessor(new PlayerProcessorStandard());
      vnt.explode();
      grenade.worldObj.playSoundEffect(grenade.posX, grenade.posY, grenade.posZ, "hbm:entity.ufoBlast", 5.0F, 0.9F + grenade.worldObj.rand.nextFloat() * 0.2F);
      grenade.worldObj.playSoundEffect(grenade.posX, grenade.posY, grenade.posZ, "fireworks.blast", 5.0F, 0.5F);
      float yaw = grenade.worldObj.rand.nextFloat() * 180.0F;

      for (int i = 0; i < 3; i++) {
         NBTTagCompound data = new NBTTagCompound();
         data.setString("type", "plasmablast");
         data.setFloat("r", r);
         data.setFloat("g", g);
         data.setFloat("b", b);
         data.setFloat("pitch", -60.0F + 60.0F * i);
         data.setFloat("yaw", yaw);
         data.setFloat("scale", scale);
         PacketThreading.createAllAroundThreadedPacket(
            new AuxParticlePacketNT(data, grenade.posX, grenade.posY + 0.125, grenade.posZ),
            new TargetPoint(grenade.dimension, grenade.posX, grenade.posY, grenade.posZ, 100.0)
         );
      }
   }

   public static void standardExplode(EntityGrenadeUniversal grenade, float range, float damage) {
      standardExplode(grenade, range, damage, 0.0F, 0.0F);
   }

   public static void standardExplode(EntityGrenadeUniversal grenade, float range, float damage, float dt, float dr) {
      ExplosionVNT vnt = new ExplosionVNT(grenade.worldObj, grenade.posX, grenade.posY, grenade.posZ, range, grenade.getThrower());
      vnt.setEntityProcessor(new EntityProcessorCrossSmooth(1.0, damage).setupPiercing(dt, dr));
      vnt.setPlayerProcessor(new PlayerProcessorStandard());
      vnt.setSFX(new ExplosionEffectWeapon(10, 2.5F, 1.0F));
      vnt.explode();
   }

   public static void tinyExplode(EntityGrenadeUniversal grenade, float range, float damage) {
      tinyExplode(grenade, range, damage, 0.0F, 0.0F);
   }

   public static void tinyExplode(EntityGrenadeUniversal grenade, float range, float damage, float dt, float dr) {
      ExplosionVNT vnt = new ExplosionVNT(grenade.worldObj, grenade.posX, grenade.posY, grenade.posZ, range, grenade.getThrower());
      vnt.setEntityProcessor(new EntityProcessorCrossSmooth(0.5, damage).setupPiercing(dt, dr).setKnockback(0.25));
      vnt.setPlayerProcessor(new PlayerProcessorStandard());
      vnt.setSFX(new ExplosionEffectTiny());
      vnt.explode();
   }

   public static void standardFragmentation(EntityGrenadeUniversal grenade, float frags) {
      if (grenade.getShell() == ItemGrenadeShell.EnumGrenadeShell.FRAG) {
         frags = (float)(frags * 1.5);
      }

      for (int i = 0; i < frags; i++) {
         EntityBulletBaseMK4 bullet = new EntityBulletBaseMK4(
            grenade.worldObj,
            fragmentation,
            10.0F,
            0.0F,
            grenade.worldObj.rand.nextFloat() * 2.0F * (float) Math.PI,
            (grenade.worldObj.rand.nextFloat() - 0.5F) * 2.0F * (float) Math.PI
         );
         bullet.setPosition(grenade.posX, grenade.posY + 0.05, grenade.posZ);
         grenade.worldObj.spawnEntityInWorld(bullet);
      }
   }

   public static enum EnumGrenadeFilling {
      POWDER(ItemGrenadeFilling.EXPLODE_POWDER, 4342338, 9671030, ItemGrenadeShell.EnumGrenadeShell.FRAG, ItemGrenadeShell.EnumGrenadeShell.STICK),
      HE(ItemGrenadeFilling.EXPLODE_HE, 5854515, 10788194, ItemGrenadeShell.EnumGrenadeShell.FRAG, ItemGrenadeShell.EnumGrenadeShell.STICK),
      DEMO(ItemGrenadeFilling.EXPLODE_DEMO, 5854515, 14499881, ItemGrenadeShell.EnumGrenadeShell.FRAG, ItemGrenadeShell.EnumGrenadeShell.STICK),
      INC(ItemGrenadeFilling.EXPLODE_INC, 5921370, 16736033, ItemGrenadeShell.EnumGrenadeShell.FRAG, ItemGrenadeShell.EnumGrenadeShell.STICK),
      WP(ItemGrenadeFilling.EXPLODE_WP, 14474460, 16736033, ItemGrenadeShell.EnumGrenadeShell.FRAG, ItemGrenadeShell.EnumGrenadeShell.STICK),
      CLUSTER(ItemGrenadeFilling.EXPLODE_CLUSTER, 5921370, 16762641, ItemGrenadeShell.EnumGrenadeShell.FRAG, ItemGrenadeShell.EnumGrenadeShell.STICK),
      EMP(ItemGrenadeFilling.EXPLODE_EMP, 9675180, 65535, ItemGrenadeShell.EnumGrenadeShell.TECH),
      PLASMA(ItemGrenadeFilling.EXPLODE_PLASMA, 6642476, 5046016, ItemGrenadeShell.EnumGrenadeShell.TECH),
      LASER(ItemGrenadeFilling.EXPLODE_LASER, 4799034, 16711680, ItemGrenadeShell.EnumGrenadeShell.TECH),
      CLUSTER_HEAVY(ItemGrenadeFilling.EXPLODE_CLUSTER_HEAVY, 5921370, 16736033, ItemGrenadeShell.EnumGrenadeShell.NUKE),
      NUCLEAR(ItemGrenadeFilling.EXPLODE_NUKE, 14669736, 10788194, ItemGrenadeShell.EnumGrenadeShell.NUKE),
      NUCLEAR_DEMO(ItemGrenadeFilling.EXPLODE_NUKE_DEMO, 14669736, 14499881, ItemGrenadeShell.EnumGrenadeShell.NUKE),
      SCHRAB(ItemGrenadeFilling.EXPLODE_SCHRAB, 48573, 0, ItemGrenadeShell.EnumGrenadeShell.NUKE);

      public Consumer<EntityGrenadeUniversal> explode;
      public Set<ItemGrenadeShell.EnumGrenadeShell> compatibleShells = new HashSet<>();
      public int bodyColor;
      public int labelColor;

      private EnumGrenadeFilling(Consumer<EntityGrenadeUniversal> explode, int bodyColor, int labelColor, ItemGrenadeShell.EnumGrenadeShell... compatibleShells) {
         this.explode = explode;

         for (ItemGrenadeShell.EnumGrenadeShell shell : compatibleShells) {
            this.compatibleShells.add(shell);
         }

         this.bodyColor = bodyColor;
         this.labelColor = labelColor;
      }
   }
}
