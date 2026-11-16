package com.hbm.entity.mob.glyphid;

import com.hbm.lib.ModDamageSource;
import com.hbm.potion.HbmPotion;
import net.minecraft.util.DamageSource;

public abstract class GlyphidStats {
   public static GlyphidStats GLYPHID_STATS_70K = new GlyphidStats.GlyphidStats70K();
   public static GlyphidStats GLYPHID_STATS_NT = new GlyphidStats.GlyphidStatsNT();
   protected GlyphidStats.StatBundle statsGrunt;
   protected GlyphidStats.StatBundle statsBombardier;
   protected GlyphidStats.StatBundle statsBrawler;
   protected GlyphidStats.StatBundle statsDigger;
   protected GlyphidStats.StatBundle statsBlaster;
   protected GlyphidStats.StatBundle statsBehemoth;
   protected GlyphidStats.StatBundle statsBrenda;
   protected GlyphidStats.StatBundle statsNuclear;
   protected GlyphidStats.StatBundle statsScout;

   public static GlyphidStats getStats() {
      return GLYPHID_STATS_NT;
   }

   public abstract boolean handleAttack(EntityGlyphid var1, DamageSource var2, float var3);

   public GlyphidStats.StatBundle getGrunt() {
      return this.statsGrunt;
   }

   public GlyphidStats.StatBundle getBombardier() {
      return this.statsBombardier;
   }

   public GlyphidStats.StatBundle getBrawler() {
      return this.statsBrawler;
   }

   public GlyphidStats.StatBundle getDigger() {
      return this.statsDigger;
   }

   public GlyphidStats.StatBundle getBlaster() {
      return this.statsBlaster;
   }

   public GlyphidStats.StatBundle getBehemoth() {
      return this.statsBehemoth;
   }

   public GlyphidStats.StatBundle getBrenda() {
      return this.statsBrenda;
   }

   public GlyphidStats.StatBundle getNuclear() {
      return this.statsNuclear;
   }

   public GlyphidStats.StatBundle getScout() {
      return this.statsScout;
   }

   public static class GlyphidStats70K extends GlyphidStats {
      public GlyphidStats70K() {
         this.statsGrunt = new GlyphidStats.StatBundle(30.0, 1.0, 5.0, 1.0F, 0.5F);
         this.statsBombardier = new GlyphidStats.StatBundle(20.0, 1.0, 5.0, 1.0F, 0.5F);
         this.statsBrawler = new GlyphidStats.StatBundle(50.0, 1.0, 10.0, 3.0F, 1.0F);
         this.statsDigger = new GlyphidStats.StatBundle(50.0, 1.0, 5.0, 1.0F, 0.5F);
         this.statsBlaster = new GlyphidStats.StatBundle(50.0, 1.0, 10.0, 2.0F, 1.0F);
         this.statsBehemoth = new GlyphidStats.StatBundle(130.0, 0.8, 25.0, 4.0F, 2.5F);
         this.statsBrenda = new GlyphidStats.StatBundle(250.0, 1.2, 50.0, 5.0F, 10.0F);
         this.statsNuclear = new GlyphidStats.StatBundle(100.0, 0.8, 50.0, 5.0F, 10.0F);
         this.statsScout = new GlyphidStats.StatBundle(20.0, 1.5, 2.0, 1.0F, 0.5F);
      }

      @Override
      public boolean handleAttack(EntityGlyphid glyphid, DamageSource source, float amount) {
         if (!source.isDamageAbsolute()
            && !source.isUnblockable()
            && !glyphid.worldObj.isRemote
            && !source.isFireDamage()
            && !source.getDamageType().equals("ice")) {
            byte armor = glyphid.getDataWatcher().getWatchableObjectByte(17);
            if (armor != 0) {
               if (amount < glyphid.getStats().damageThreshold) {
                  return false;
               }

               if (amount > 1.0F && glyphid.isArmorBroken(amount)) {
                  glyphid.breakOffArmor();
                  amount *= 0.25F;
               }

               amount -= glyphid.getStats().damageThreshold;
               if (amount < 0.0F) {
                  return true;
               }
            }
         }

         if (source.isFireDamage()) {
            amount *= 0.7F;
         } else if (source.getDamageType().equals("player")) {
            amount = (float)(amount * (glyphid.getScale() < 1.25 ? 1.5 : (glyphid.getScale() < 1.3 ? 0.8 : 0.5)));
         } else if (source == ModDamageSource.acid || "acidPlayer".equals(source.getDamageType())) {
            amount = 0.0F;
         } else if (source == DamageSource.inWall) {
            amount *= 15.0F;
         }

         if (glyphid.isPotionActive(HbmPotion.phosphorus.getId())) {
            amount *= 1.5F;
         }

         return glyphid.attackSuperclass(source, amount);
      }
   }

   public static class GlyphidStatsNT extends GlyphidStats {
      public GlyphidStatsNT() {
         this.statsGrunt = new GlyphidStats.StatBundle(20.0, 1.0, 2.0, 0.25F, 0.0F, 1.0F, 0.1F);
         this.statsBombardier = new GlyphidStats.StatBundle(15.0, 1.0, 2.0, 0.25F, 0.0F, 1.0F, 0.1F);
         this.statsBrawler = new GlyphidStats.StatBundle(35.0, 1.0, 10.0, 0.5F, 0.5F, 2.0F, 0.15F);
         this.statsDigger = new GlyphidStats.StatBundle(50.0, 1.0, 10.0, 0.5F, 0.5F, 3.0F, 0.2F);
         this.statsBlaster = new GlyphidStats.StatBundle(35.0, 1.0, 10.0, 0.5F, 0.5F, 2.0F, 0.15F);
         this.statsBehemoth = new GlyphidStats.StatBundle(125.0, 0.8, 25.0, 1.5F, 2.0F, 5.0F, 0.35F);
         this.statsBrenda = new GlyphidStats.StatBundle(250.0, 1.2, 50.0, 2.5F, 5.0F, 10.0F, 0.5F);
         this.statsNuclear = new GlyphidStats.StatBundle(100.0, 0.8, 50.0, 2.5F, 5.0F, 10.0F, 0.5F);
         this.statsScout = new GlyphidStats.StatBundle(20.0, 1.5, 5.0, 0.5F, 0.0F, 0.5F, 0.5F);
      }

      @Override
      public boolean handleAttack(EntityGlyphid glyphid, DamageSource source, float amount) {
         return (source == ModDamageSource.acid || "acidPlayer".equals(source.getDamageType())) && source.getSourceOfDamage() instanceof EntityGlyphid
            ? false
            : glyphid.attackSuperclass(source, amount);
      }
   }

   public static class StatBundle {
      public final double health;
      public final double speed;
      public final double damage;
      @Deprecated
      public final float divisor;
      @Deprecated
      public final float damageThreshold;
      public final float thresholdMultForArmor;
      public final float resistanceMult;

      public StatBundle(double health, double speed, double damage, float divisor, float damageThreshold) {
         this(health, speed, damage, divisor, damageThreshold, 0.0F, 0.0F);
      }

      public StatBundle(double health, double speed, double damage, float divisor, float damageThreshold, float thresholdMultPerArmor, float resistanceMult) {
         this.health = health;
         this.speed = speed;
         this.damage = damage;
         this.divisor = divisor;
         this.damageThreshold = damageThreshold;
         this.thresholdMultForArmor = thresholdMultPerArmor;
         this.resistanceMult = resistanceMult;
      }
   }
}
