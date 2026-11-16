package com.hbm.explosion;

import com.hbm.blocks.ModBlocks;
import com.hbm.entity.particle.EntityCloudFX;
import com.hbm.entity.particle.EntityModFX;
import com.hbm.entity.particle.EntityOrangeFX;
import com.hbm.entity.particle.EntityPinkCloudFX;
import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.interfaces.Spaghetti;
import com.hbm.items.weapon.sedna.factory.XFactoryCatapult;
import com.hbm.lib.ModDamageSource;
import com.hbm.potion.HbmPotion;
import com.hbm.util.ArmorRegistry;
import com.hbm.util.ArmorUtil;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.init.Blocks;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@Deprecated
@Spaghetti("my eyes are bleeding")
public class ExplosionChaos {
   private static final Random random = new Random();
   private static Random rand = new Random();

   public static void hardenVirus(World world, int x, int y, int z, int bombStartStrength) {
      int r = bombStartStrength;
      int r2 = bombStartStrength * bombStartStrength;
      int r22 = r2 / 2;

      for (int xx = -bombStartStrength; xx < r; xx++) {
         int X = xx + x;
         int XX = xx * xx;

         for (int yy = -r; yy < r; yy++) {
            int Y = yy + y;
            int YY = XX + yy * yy;

            for (int zz = -r; zz < r; zz++) {
               int Z = zz + z;
               int ZZ = YY + zz * zz;
               if (ZZ < r22 && world.getBlock(X, Y, Z) == ModBlocks.crystal_virus) {
                  world.setBlock(X, Y, Z, ModBlocks.crystal_hardened);
               }
            }
         }
      }
   }

   public static void igniteFlammableBlocks(World world, int x, int y, int z, int bound) {
      int r = bound;
      int r2 = bound * bound;
      int r22 = r2 / 2;

      for (int xx = -bound; xx < r; xx++) {
         int X = xx + x;
         int XX = xx * xx;

         for (int yy = -r; yy < r; yy++) {
            int Y = yy + y;
            int YY = XX + yy * yy;

            for (int zz = -r; zz < r; zz++) {
               int Z = zz + z;
               int ZZ = YY + zz * zz;
               if (ZZ < r22 && world.getBlock(X, Y, Z).isFlammable(world, XX, YY, ZZ, ForgeDirection.UP) && world.getBlock(X, Y + 1, Z) == Blocks.air) {
                  world.setBlock(X, Y + 1, Z, Blocks.fire);
               }
            }
         }
      }
   }

   public static void igniteAllBlocks(World world, int x, int y, int z, int bound) {
      int r = bound;
      int r2 = bound * bound;
      int r22 = r2 / 2;

      for (int xx = -bound; xx < r; xx++) {
         int X = xx + x;
         int XX = xx * xx;

         for (int yy = -r; yy < r; yy++) {
            int Y = yy + y;
            int YY = XX + yy * yy;

            for (int zz = -r; zz < r; zz++) {
               int Z = zz + z;
               int ZZ = YY + zz * zz;
               if (ZZ < r22
                  && (world.getBlock(X, Y + 1, Z) == Blocks.air || world.getBlock(X, Y + 1, Z) == Blocks.snow_layer)
                  && world.getBlock(X, Y, Z) != Blocks.air) {
                  world.setBlock(X, Y + 1, Z, Blocks.fire);
               }
            }
         }
      }
   }

   @Deprecated
   public static void spawnPoisonCloud(World world, double x, double y, double z, int count, double speed, int type) {
      for (int i = 0; i < count; i++) {
         EntityModFX fx = null;
         if (type == 1) {
            fx = new EntityCloudFX(world, x, y, z, 0.0, 0.0, 0.0);
         } else if (type == 2) {
            fx = new EntityPinkCloudFX(world, x, y, z, 0.0, 0.0, 0.0);
         } else {
            fx = new EntityOrangeFX(world, x, y, z, 0.0, 0.0, 0.0);
         }

         fx.motionY = rand.nextGaussian() * speed;
         fx.motionX = rand.nextGaussian() * speed;
         fx.motionZ = rand.nextGaussian() * speed;
         world.spawnEntityInWorld(fx);
      }
   }

   public static void spawnVolley(World world, double x, double y, double z, int count, double speed) {
      for (int i = 0; i < count; i++) {
         EntityModFX fx = new EntityOrangeFX(world, x, y, z, 0.0, 0.0, 0.0);
         fx.motionX = rand.nextGaussian() * speed;
         fx.motionZ = rand.nextGaussian() * speed;
         fx.motionY = rand.nextDouble() * speed * 7.5;
         world.spawnEntityInWorld(fx);
      }
   }

   public static void cluster(World world, double x, double y, double z, int count, float yaw, float pitch, float yawRand, float pitchRand, float speed) {
      for (int i = 0; i < count; i++) {
         EntityBulletBaseMK4 bullet = new EntityBulletBaseMK4(
            world,
            XFactoryCatapult.cluster_submunition,
            50.0F,
            0.0F,
            yaw + (float)(yawRand * world.rand.nextGaussian()),
            pitch + (float)(pitchRand * world.rand.nextGaussian())
         );
         bullet.setPosition(x, y, z);
         bullet.motionX *= speed;
         bullet.motionY *= speed;
         bullet.motionZ *= speed;
         world.spawnEntityInWorld(bullet);
      }
   }

   public static void poison(World world, double x, double y, double z, double range) {
      for (EntityLivingBase entity : world.getEntitiesWithinAABB(
         EntityLivingBase.class, AxisAlignedBB.getBoundingBox(x - range, y - range, z - range, x + range, y + range, z + range)
      )) {
         if (!(entity.getDistance(x, y, z) > range)) {
            if (ArmorRegistry.hasAnyProtection(entity, 3, ArmorRegistry.HazardClass.GAS_LUNG, ArmorRegistry.HazardClass.GAS_BLISTERING)) {
               ArmorUtil.damageGasMaskFilter(entity, 1);
            } else {
               entity.addPotionEffect(new PotionEffect(Potion.blindness.getId(), 100, 0));
               entity.addPotionEffect(new PotionEffect(Potion.poison.getId(), 400, 2));
               entity.addPotionEffect(new PotionEffect(Potion.wither.getId(), 20, 1));
               entity.addPotionEffect(new PotionEffect(Potion.moveSlowdown.getId(), 600, 1));
               entity.addPotionEffect(new PotionEffect(Potion.digSlowdown.getId(), 600, 2));
            }
         }
      }
   }

   public static void pc(World world, double x, double y, double z, double range) {
      for (EntityLivingBase entity : world.getEntitiesWithinAABB(
         EntityLivingBase.class, AxisAlignedBB.getBoundingBox(x - range, y - range, z - range, x + range, y + range, z + range)
      )) {
         if (!(entity.getDistance(x, y, z) > range)) {
            ArmorUtil.damageSuit(entity, 0, 25);
            ArmorUtil.damageSuit(entity, 1, 25);
            ArmorUtil.damageSuit(entity, 2, 25);
            ArmorUtil.damageSuit(entity, 3, 25);
            entity.attackEntityFrom(ModDamageSource.pc, 5.0F);
         }
      }
   }

   public static void c(World world, double x, double y, double z, double range) {
      for (EntityLivingBase entity : world.getEntitiesWithinAABB(
         EntityLivingBase.class, AxisAlignedBB.getBoundingBox(x - range, y - range, z - range, x + range, y + range, z + range)
      )) {
         if (!(entity.getDistance(x, y, z) > range)) {
            ArmorUtil.damageSuit(entity, 0, 25);
            ArmorUtil.damageSuit(entity, 1, 25);
            ArmorUtil.damageSuit(entity, 2, 25);
            ArmorUtil.damageSuit(entity, 3, 25);
            if (!ArmorUtil.checkForHazmat(entity)) {
               if (entity.isPotionActive(HbmPotion.taint.id)) {
                  entity.removePotionEffect(HbmPotion.taint.id);
                  entity.addPotionEffect(new PotionEffect(HbmPotion.mutation.id, 72000, 0, false));
               }

               entity.attackEntityFrom(ModDamageSource.cloud, 5.0F);
            }
         }
      }
   }

   public static void floater(World world, int x, int y, int z, int radi, int height) {
      int r = radi;
      int r2 = radi * radi;
      int r22 = r2 / 2;

      for (int xx = -radi; xx < r; xx++) {
         int X = xx + x;
         int XX = xx * xx;

         for (int yy = -r; yy < r; yy++) {
            int Y = yy + y;
            int YY = XX + yy * yy;

            for (int zz = -r; zz < r; zz++) {
               int Z = zz + z;
               int ZZ = YY + zz * zz;
               if (ZZ < r22) {
                  Block save = world.getBlock(X, Y, Z);
                  int meta = world.getBlockMetadata(X, Y, Z);
                  world.setBlock(X, Y, Z, Blocks.air);
                  if (save != Blocks.air) {
                     world.setBlock(X, Y + height, Z, save);
                     world.setBlockMetadataWithNotify(X, Y + height, Z, meta, 2);
                  }
               }
            }
         }
      }
   }

   public static void move(World world, int x, int y, int z, int radius, int a, int b, int c) {
      float f = radius;
      double wat = radius;
      int rand = 0;
      radius = (int)(radius * 2.0F);
      int i = MathHelper.floor_double(x - wat - 1.0);
      int j = MathHelper.floor_double(x + wat + 1.0);
      int k = MathHelper.floor_double(y - wat - 1.0);
      int i2 = MathHelper.floor_double(y + wat + 1.0);
      int l = MathHelper.floor_double(z - wat - 1.0);
      int j2 = MathHelper.floor_double(z + wat + 1.0);
      List list = world.getEntitiesWithinAABBExcludingEntity(null, AxisAlignedBB.getBoundingBox(i, k, l, j, i2, j2));

      for (int i1 = 0; i1 < list.size(); i1++) {
         Entity entity = (Entity)list.get(i1);
         double d4 = entity.getDistance(x, y, z) / radius;
         if (d4 <= 1.0) {
            double d5 = entity.posX - x;
            double d6 = entity.posY + entity.getEyeHeight() - y;
            double d7 = entity.posZ - z;
            if (entity instanceof EntityLiving && !(entity instanceof EntitySheep)) {
               rand = random.nextInt(2);
               if (rand == 0) {
                  ((EntityLiving)entity).setCustomNameTag("Dinnerbone");
               } else {
                  ((EntityLiving)entity).setCustomNameTag("Grumm");
               }
            }

            if (entity instanceof EntitySheep) {
               ((EntityLiving)entity).setCustomNameTag("jeb_");
            }

            double d9 = MathHelper.sqrt_double(d5 * d5 + d6 * d6 + d7 * d7);
            if (d9 < wat) {
               entity.setPosition(entity.posX += a, entity.posY += b, entity.posZ += c);
            }
         }
      }

      radius = (int)f;
   }
}
