package com.hbm.explosion.vanillant.standard;

import com.hbm.entity.grenade.EntityGrenadeUniversal;
import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.interfaces.ICustomDamageHandler;
import com.hbm.explosion.vanillant.interfaces.IEntityProcessor;
import com.hbm.explosion.vanillant.interfaces.IEntityRangeMutator;
import com.hbm.interfaces.NotableComments;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.enchantment.EnchantmentProtection;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.ForgeEventFactory;

@NotableComments
public class EntityProcessorCross implements IEntityProcessor {
   protected double nodeDist = 2.0;
   protected IEntityRangeMutator range;
   protected ICustomDamageHandler damage;
   protected double knockbackMult = 1.0;
   protected boolean allowSelfDamage = false;

   public EntityProcessorCross() {
      this(0.0);
   }

   public EntityProcessorCross(double nodeDist) {
      this.nodeDist = nodeDist;
   }

   public EntityProcessorCross setAllowSelfDamage() {
      this.allowSelfDamage = true;
      return this;
   }

   public EntityProcessorCross setKnockback(double mult) {
      this.knockbackMult = mult;
      return this;
   }

   @Override
   public HashMap<EntityPlayer, Vec3> process(ExplosionVNT explosion, World world, double x, double y, double z, float size) {
      HashMap<EntityPlayer, Vec3> affectedPlayers = new HashMap<>();
      size *= 2.0F;
      if (this.range != null) {
         size = this.range.mutateRange(explosion, size);
      }

      double minX = x - size - 1.0;
      double maxX = x + size + 1.0;
      double minY = y - size - 1.0;
      double maxY = y + size + 1.0;
      double minZ = z - size - 1.0;
      double maxZ = z + size + 1.0;
      List list = world.getEntitiesWithinAABBExcludingEntity(
         this.allowSelfDamage ? null : explosion.exploder, AxisAlignedBB.getBoundingBox(minX, minY, minZ, maxX, maxY, maxZ)
      );
      ForgeEventFactory.onExplosionDetonate(world, explosion.compat, list, size);
      Vec3[] nodes;
      if (this.nodeDist > 0.0) {
         nodes = new Vec3[7];

         for (int i = 0; i < 7; i++) {
            ForgeDirection dir = ForgeDirection.getOrientation(i);
            nodes[i] = Vec3.createVectorHelper(x + dir.offsetX * this.nodeDist, y + dir.offsetY * this.nodeDist, z + dir.offsetZ * this.nodeDist);
         }
      } else {
         nodes = new Vec3[1];
         nodes[0] = Vec3.createVectorHelper(x, y, z);
      }

      HashMap<Entity, Float> damageMap = new HashMap<>();

      for (int index = 0; index < list.size(); index++) {
         Entity entity = (Entity)list.get(index);
         double xDist = entity.boundingBox.minX <= x && entity.boundingBox.maxX >= x
            ? 0.0
            : Math.min(Math.abs(entity.boundingBox.minX - x), Math.abs(entity.boundingBox.maxX - x));
         double yDist = entity.boundingBox.minY <= y && entity.boundingBox.maxY >= y
            ? 0.0
            : Math.min(Math.abs(entity.boundingBox.minY - y), Math.abs(entity.boundingBox.maxY - y));
         double zDist = entity.boundingBox.minZ <= z && entity.boundingBox.maxZ >= z
            ? 0.0
            : Math.min(Math.abs(entity.boundingBox.minZ - z), Math.abs(entity.boundingBox.maxZ - z));
         double dist = Math.sqrt(xDist * xDist + yDist * yDist + zDist * zDist);
         double distanceScaled = dist / size;
         if (distanceScaled <= 1.0) {
            double deltaX = entity.posX - x;
            double deltaY = entity.posY + entity.getEyeHeight() - y;
            double deltaZ = entity.posZ - z;
            double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
            if (distance != 0.0) {
               deltaX /= distance;
               deltaY /= distance;
               deltaZ /= distance;
               double density = 0.0;

               for (Vec3 vec : nodes) {
                  double d = world.getBlockDensity(vec, entity.boundingBox);
                  if (d > density) {
                     density = d;
                  }
               }

               double knockback = (1.0 - distanceScaled) * density;
               float dmg = this.calculateDamage(distanceScaled, density, knockback, size);
               if (!damageMap.containsKey(entity) || damageMap.get(entity) < dmg) {
                  damageMap.put(entity, dmg);
               }

               double enchKnockback = EnchantmentProtection.func_92092_a(entity, knockback);
               if (shouldDealKnockback(entity)) {
                  entity.motionX = entity.motionX + deltaX * enchKnockback * this.knockbackMult;
                  entity.motionY = entity.motionY + deltaY * enchKnockback * this.knockbackMult;
                  entity.motionZ = entity.motionZ + deltaZ * enchKnockback * this.knockbackMult;
               }

               if (entity instanceof EntityPlayer) {
                  affectedPlayers.put(
                     (EntityPlayer)entity,
                     Vec3.createVectorHelper(
                        deltaX * knockback * this.knockbackMult, deltaY * knockback * this.knockbackMult, deltaZ * knockback * this.knockbackMult
                     )
                  );
               }
            }
         }
      }

      for (Entry<Entity, Float> entry : damageMap.entrySet()) {
         Entity entity = entry.getKey();
         this.attackEntity(entity, explosion, entry.getValue());
         if (this.damage != null) {
            double xDist = entity.boundingBox.minX <= x && entity.boundingBox.maxX >= x
               ? 0.0
               : Math.min(Math.abs(entity.boundingBox.minX - x), Math.abs(entity.boundingBox.maxX - x));
            double yDist = entity.boundingBox.minY <= y && entity.boundingBox.maxY >= y
               ? 0.0
               : Math.min(Math.abs(entity.boundingBox.minY - y), Math.abs(entity.boundingBox.maxY - y));
            double zDist = entity.boundingBox.minZ <= z && entity.boundingBox.maxZ >= z
               ? 0.0
               : Math.min(Math.abs(entity.boundingBox.minZ - z), Math.abs(entity.boundingBox.maxZ - z));
            double dist = Math.sqrt(xDist * xDist + yDist * yDist + zDist * zDist);
            double distanceScaled = dist / size;
            this.damage.handleAttack(explosion, entity, distanceScaled);
         }
      }

      return affectedPlayers;
   }

   public static boolean shouldDealKnockback(Entity entity) {
      return entity instanceof EntityBulletBaseMK4 ? false : !(entity instanceof EntityGrenadeUniversal);
   }

   public void attackEntity(Entity entity, ExplosionVNT source, float amount) {
      entity.attackEntityFrom(setExplosionSource(source.compat), amount);
   }

   public float calculateDamage(double distanceScaled, double density, double knockback, float size) {
      return (int)((knockback * knockback + knockback) / 2.0 * 8.0 * size + 1.0);
   }

   public static DamageSource setExplosionSource(Explosion explosion) {
      return explosion != null && explosion.getExplosivePlacedBy() != null
         ? new EntityDamageSource("explosion.player", explosion.getExplosivePlacedBy()).setExplosion()
         : new DamageSource("explosion").setExplosion();
   }

   public EntityProcessorCross withRangeMod(final float mod) {
      this.range = new IEntityRangeMutator() {
         @Override
         public float mutateRange(ExplosionVNT explosion, float range) {
            return range * mod;
         }
      };
      return this;
   }

   public EntityProcessorCross withDamageMod(ICustomDamageHandler damage) {
      this.damage = damage;
      return this;
   }
}
