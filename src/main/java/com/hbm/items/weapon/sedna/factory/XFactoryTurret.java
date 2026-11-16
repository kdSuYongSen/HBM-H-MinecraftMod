package com.hbm.items.weapon.sedna.factory;

import com.hbm.config.RunningConfig;
import com.hbm.config.ServerConfig;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.BlockAllocatorStandard;
import com.hbm.explosion.vanillant.standard.BlockProcessorStandard;
import com.hbm.explosion.vanillant.standard.EntityProcessorCrossSmooth;
import com.hbm.explosion.vanillant.standard.ExplosionEffectWeapon;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.items.ItemAmmoEnums;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.particle.SpentCasing;
import net.minecraft.item.ItemStack;

public class XFactoryTurret {
   public static RunningConfig.ConfigWrapper<Float> TURRET_CHEKHOV_DAMAGE = new RunningConfig.ConfigWrapper<>(10.0F);
   public static RunningConfig.ConfigWrapper<Float> TURRET_FRIENDLY_DAMAGE = new RunningConfig.ConfigWrapper<>(5.0F);
   public static RunningConfig.ConfigWrapper<Float> TURRET_FRITZ_DAMAGE = new RunningConfig.ConfigWrapper<>(1.0F);
   public static RunningConfig.ConfigWrapper<Float> TURRET_HOWARD_DAMAGE = new RunningConfig.ConfigWrapper<>(2.0F);
   public static RunningConfig.ConfigWrapper<Float> TURRET_METHUSALEM_DAMAGE = new RunningConfig.ConfigWrapper<>(2.0F);
   public static RunningConfig.ConfigWrapper<Float> TURRET_JEREMY_DAMAGE = new RunningConfig.ConfigWrapper<>(50.0F);
   public static RunningConfig.ConfigWrapper<Float> TURRET_MAXWELL_DAMAGE = new RunningConfig.ConfigWrapper<>(0.25F);
   public static RunningConfig.ConfigWrapper<Float> TURRET_RICHARD_DAMAGE = new RunningConfig.ConfigWrapper<>(30.0F);
   public static RunningConfig.ConfigWrapper<Float> TURRET_BROWN_DAMAGE = new RunningConfig.ConfigWrapper<>(5.0F);
   public static RunningConfig.ConfigWrapper<Float> TURRET_EDWIN_DAMAGE = new RunningConfig.ConfigWrapper<>(5.0F);
   public static RunningConfig.ConfigWrapper<Float> TURRET_TAUON_DAMAGE = new RunningConfig.ConfigWrapper<>(30.0F);
   public static BulletConfig dgk_normal;
   public static SpentCasing CASINNG240MM = new SpentCasing(SpentCasing.CasingType.BOTTLENECK)
      .setScale(7.5F)
      .setBounceMotion(0.02F, 0.05F)
      .setColor(15450974)
      .setupSmoke(1.0F, 0.5, 60, 20);
   public static BulletConfig shell_normal;
   public static BulletConfig shell_explosive;
   public static BulletConfig shell_ap;
   public static BulletConfig shell_du;
   public static BulletConfig shell_w9;

   public static void initConfig() {
      ServerConfig.configMap.put("TURRET_CHEKHOV_DAMAGE", TURRET_CHEKHOV_DAMAGE);
      ServerConfig.configMap.put("TURRET_FRIENDLY_DAMAGE", TURRET_FRIENDLY_DAMAGE);
      ServerConfig.configMap.put("TURRET_FRITZ_DAMAGE", TURRET_FRITZ_DAMAGE);
      ServerConfig.configMap.put("TURRET_HOWARD_DAMAGE", TURRET_HOWARD_DAMAGE);
      ServerConfig.configMap.put("TURRET_METHUSALEM_DAMAGE", TURRET_METHUSALEM_DAMAGE);
      ServerConfig.configMap.put("TURRET_JEREMY_DAMAGE", TURRET_JEREMY_DAMAGE);
      ServerConfig.configMap.put("TURRET_MAXWELL_DAMAGE", TURRET_MAXWELL_DAMAGE);
      ServerConfig.configMap.put("TURRET_RICHARD_DAMAGE", TURRET_RICHARD_DAMAGE);
      ServerConfig.configMap.put("TURRET_BROWN_DAMAGE", TURRET_BROWN_DAMAGE);
      ServerConfig.configMap.put("TURRET_EDWIN_DAMAGE", TURRET_EDWIN_DAMAGE);
      ServerConfig.configMap.put("TURRET_TAUON_DAMAGE", TURRET_TAUON_DAMAGE);
   }

   public static void init() {
      dgk_normal = new BulletConfig().setItem(new ItemStack(ModItems.ammo_dgk));
      shell_normal = new BulletConfig()
         .setItem(ModItems.ammo_shell.stackFromEnum(ItemAmmoEnums.Ammo240Shell.STOCK))
         .setDamage(1.0F)
         .setCasing(CASINNG240MM.clone().register("240standard"))
         .setOnImpact((bullet, mop) -> {
            Lego.standardExplode(bullet, mop, 10.0F);
            bullet.setDead();
         });
      shell_explosive = new BulletConfig()
         .setItem(ModItems.ammo_shell.stackFromEnum(ItemAmmoEnums.Ammo240Shell.EXPLOSIVE))
         .setDamage(1.5F)
         .setCasing(CASINNG240MM.clone().register("240ext"))
         .setOnImpact((bullet, mop) -> {
            ExplosionVNT vnt = new ExplosionVNT(bullet.worldObj, mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord, 10.0F);
            vnt.setBlockAllocator(new BlockAllocatorStandard());
            vnt.setBlockProcessor(new BlockProcessorStandard());
            vnt.setEntityProcessor(new EntityProcessorCrossSmooth(1.0, bullet.damage));
            vnt.setPlayerProcessor(new PlayerProcessorStandard());
            vnt.setSFX(new ExplosionEffectWeapon(10, 2.5F, 1.0F));
            vnt.explode();
            bullet.setDead();
         });
      shell_ap = new BulletConfig()
         .setItem(ModItems.ammo_shell.stackFromEnum(ItemAmmoEnums.Ammo240Shell.APFSDS_T))
         .setDamage(2.0F)
         .setDoesPenetrate(true)
         .setCasing(CASINNG240MM.clone().register("240w"));
      shell_du = new BulletConfig()
         .setItem(ModItems.ammo_shell.stackFromEnum(ItemAmmoEnums.Ammo240Shell.APFSDS_DU))
         .setDamage(2.5F)
         .setDoesPenetrate(true)
         .setDamageFalloffByPen(false)
         .setCasing(CASINNG240MM.clone().register("240u"));
      shell_w9 = new BulletConfig()
         .setItem(ModItems.ammo_shell.stackFromEnum(ItemAmmoEnums.Ammo240Shell.W9))
         .setDamage(2.5F)
         .setCasing(CASINNG240MM.clone().register("240n"))
         .setOnImpact(XFactoryCatapult.LAMBDA_NUKE_STANDARD);
   }
}
