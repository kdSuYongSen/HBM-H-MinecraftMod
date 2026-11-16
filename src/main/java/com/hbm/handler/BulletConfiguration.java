package com.hbm.handler;

import com.hbm.entity.projectile.EntityBulletBaseNT;
import com.hbm.inventory.RecipesCommon;
import com.hbm.main.MainRegistry;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;

@Deprecated
public class BulletConfiguration implements Cloneable {
   public RecipesCommon.ComparableStack ammo;
   public float velocity;
   public float spread;
   public int bulletsMin;
   public int bulletsMax;
   public float dmgMin;
   public float dmgMax;
   public float headshotMult = 1.0F;
   public double gravity;
   public int maxAge;
   public boolean doesRicochet;
   public double ricochetAngle;
   public int LBRC;
   public int HBRC;
   public double bounceMod;
   public int selfDamageDelay = 5;
   public boolean doesPenetrate;
   public boolean doesBreakGlass;
   public List<PotionEffect> effects;
   public int incendiary;
   public boolean blockDamage = true;
   public float explosive;
   public int leadChance;
   public boolean destroysBlocks;
   public EntityBulletBaseNT.IBulletImpactBehaviorNT bntImpact;
   public EntityBulletBaseNT.IBulletUpdateBehaviorNT bntUpdate;
   public int style;
   public int trail;
   public int plink;
   public String vPFX = "";
   public String damageType = "revolverBullet";
   public boolean dmgProj = true;
   public boolean dmgFire = false;
   public boolean dmgExplosion = false;
   public boolean dmgBypass = false;
   public static final int STYLE_NORMAL = 0;
   public static final int STYLE_FLECHETTE = 2;
   public static final int STYLE_BOLT = 4;
   public static final int STYLE_ROCKET = 6;
   public static final int STYLE_GRENADE = 10;
   public static final int STYLE_ORB = 12;
   public static final int STYLE_METEOR = 13;
   public static final int STYLE_BLADE = 15;
   public static final int PLINK_NONE = 0;
   public static final int PLINK_BULLET = 1;
   public static final int PLINK_GRENADE = 2;
   public static final int PLINK_ENERGY = 3;
   public static final int PLINK_SING = 4;
   public static final int BOLT_LACUNAE = 0;
   public static final int BOLT_NIGHTMARE = 1;
   public static final int BOLT_LASER = 2;
   public static final int BOLT_WORM = 4;

   public BulletConfiguration setToBolt(int trail) {
      this.style = 4;
      this.trail = trail;
      return this;
   }

   public BulletConfiguration setToFire(int duration) {
      this.incendiary = duration;
      return this;
   }

   public BulletConfiguration setHeadshot(float mult) {
      this.headshotMult = mult;
      return this;
   }

   public BulletConfiguration accuracyMod(float mod) {
      this.spread *= mod;
      return this;
   }

   public DamageSource getDamage(EntityBulletBaseNT bullet, EntityLivingBase shooter) {
      String unloc = this.damageType;
      if (unloc.equals("subAtomic")) {
         unloc = unloc + (bullet.worldObj.rand.nextInt(5) + 1);
      }

      DamageSource dmg;
      if (shooter != null) {
         dmg = new EntityDamageSourceIndirect(unloc, bullet, shooter);
      } else {
         dmg = new DamageSource(unloc);
      }

      if (this.dmgProj) {
         dmg.setProjectile();
      }

      if (this.dmgFire) {
         dmg.setFireDamage();
      }

      if (this.dmgExplosion) {
         dmg.setExplosion();
      }

      if (this.dmgBypass) {
         dmg.setDamageBypassesArmor();
      }

      return dmg;
   }

   public BulletConfiguration clone() {
      try {
         return (BulletConfiguration)super.clone();
      } catch (CloneNotSupportedException var2) {
         MainRegistry.logger.catching(var2);
         return new BulletConfiguration();
      }
   }
}
