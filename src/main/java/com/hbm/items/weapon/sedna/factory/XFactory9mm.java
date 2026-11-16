package com.hbm.items.weapon.sedna.factory;

import com.hbm.config.RunningConfig;
import com.hbm.config.ServerConfig;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.Crosshair;
import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.Receiver;
import com.hbm.items.weapon.sedna.mags.IMagazine;
import com.hbm.items.weapon.sedna.mags.MagazineFullReload;
import com.hbm.items.weapon.sedna.mods.XWeaponModManager;
import com.hbm.main.MainRegistry;
import com.hbm.main.ResourceManager;
import com.hbm.particle.SpentCasing;
import com.hbm.render.anim.AnimationEnums;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationKeyframe;
import com.hbm.render.anim.BusAnimationSequence;
import com.hbm.util.DamageResistanceHandler;
import com.hbm.util.EntityDamageUtil;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class XFactory9mm {
   public static RunningConfig.ConfigWrapper<Float> GUN_GREASEGUN_DAMAGE = new RunningConfig.ConfigWrapper<>(3.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_LONG_PISTOL_DAMAGE = new RunningConfig.ConfigWrapper<>(25.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_UZI_DAMAGE = new RunningConfig.ConfigWrapper<>(3.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_UZI_AKIMBO_LEFT_DAMAGE = new RunningConfig.ConfigWrapper<>(3.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_UZI_AKIMBO_RIGHT_DAMAGE = new RunningConfig.ConfigWrapper<>(3.0F);
   public static BulletConfig p9_sp;
   public static BulletConfig p9_fmj;
   public static BulletConfig p9_jhp;
   public static BulletConfig p9_ap;
   public static Function<ItemStack, String> LAMBDA_NAME_GREASEGUN = stack -> XWeaponModManager.hasUpgrade(stack, 0, 206)
      ? stack.getUnlocalizedName() + "_m3"
      : null;
   public static Function<ItemStack, String> LAMBDA_NAME_UZI = stack -> XWeaponModManager.hasUpgrade(stack, 0, 201)
      ? stack.getUnlocalizedName() + "_richter"
      : null;
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_RECOIL_GREASEGUN = (stack, ctx) -> ItemGunBaseNT.setupRecoil(
      2.0F, (float)(ctx.getPlayer().getRNG().nextGaussian() * 0.5)
   );
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_RECOIL_LAG = (stack, ctx) -> ItemGunBaseNT.setupRecoil(
      5.0F, (float)(ctx.getPlayer().getRNG().nextGaussian() * 1.5)
   );
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_RECOIL_UZI = (stack, ctx) -> ItemGunBaseNT.setupRecoil(
      1.0F, (float)(ctx.getPlayer().getRNG().nextGaussian() * 0.25)
   );
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_SECOND_UZI = (stack, ctx) -> {
      int index = ctx.configIndex;
      ItemGunBaseNT.GunState lastState = ItemGunBaseNT.getState(stack, index);
      GunStateDecider.deciderStandardFinishDraw(stack, lastState, index);
      GunStateDecider.deciderStandardClearJam(stack, lastState, index);
      GunStateDecider.deciderStandardReload(stack, ctx, lastState, 0, index);
      GunStateDecider.deciderAutoRefire(
         stack, ctx, lastState, 0, index, () -> ItemGunBaseNT.getSecondary(stack, index) && ItemGunBaseNT.getMode(stack, ctx.configIndex) == 0
      );
   };
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_FIRE_LAG = (stack, ctx) -> {
      AnimationEnums.GunAnimation type = ItemGunBaseNT.getLastAnim(stack, ctx.configIndex);
      int timer = ItemGunBaseNT.getAnimTimer(stack, ctx.configIndex);
      EntityPlayer player = ctx.getPlayer();
      if (player != null && type == AnimationEnums.GunAnimation.INSPECT && timer > 20 && timer < 60) {
         int index = ctx.configIndex;
         Receiver primary = ctx.config.getReceivers(stack)[0];
         IMagazine mag = primary.getMagazine(stack);
         BulletConfig config = (BulletConfig)mag.getType(stack, ctx.inventory);
         player.addStat(MainRegistry.statBullets, 1);
         mag.useUpAmmo(stack, ctx.inventory, 1);
         ItemGunBaseNT.setWear(stack, index, Math.min(ItemGunBaseNT.getWear(stack, index) + config.wear, ctx.config.getDurability(stack)));
         player.worldObj
            .playSoundEffect(player.posX, player.posY, player.posZ, primary.getFireSound(stack), primary.getFireVolume(stack), primary.getFirePitch(stack));
         ItemGunBaseNT.setState(stack, index, ItemGunBaseNT.GunState.COOLDOWN);
         ItemGunBaseNT.setTimer(stack, index, primary.getDelayAfterFire(stack));
         EntityDamageUtil.attackEntityFromNT(
            player, BulletConfig.getDamage(player, player, DamageResistanceHandler.DamageClass.PHYSICAL), 1000.0F, true, false, 1.0, 5.0F, 0.0F
         );
      } else {
         Lego.doStandardFire(stack, ctx, AnimationEnums.GunAnimation.CYCLE, 0, true);
      }
   };
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_SMOKE = (stack, ctx) -> Lego.handleStandardSmoke(
      ctx.entity, stack, 2000, 0.05, 1.1, ctx.configIndex
   );
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_GREASEGUN_ANIMS = (stack, type) -> {
      switch (type) {
         case EQUIP:
            return new BusAnimation()
               .addBus(
                  "EQUIP",
                  new BusAnimationSequence()
                     .addPos(80.0, 0.0, 0.0, 0)
                     .addPos(80.0, 0.0, 0.0, 500)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "STOCK",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, -4.0, 0)
                     .addPos(0.0, 0.0, -4.0, 200)
                     .addPos(0.0, 0.0, 0.0, 300, BusAnimationKeyframe.IType.SIN_FULL)
               );
         case CYCLE:
            return new BusAnimation()
               .addBus(
                  "RECOIL",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, ItemGunBaseNT.getIsAiming(stack) ? -0.25 : -0.5, 50, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "FLAP",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 15.0, 100, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, -5.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_FULL)
               );
         case CYCLE_DRY:
            return new BusAnimation()
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(-25.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(-25.0, 0.0, 0.0, 750)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "TURN",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(0.0, 0.0, -45.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, -45.0, 750)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "HANDLE",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(0.0, 0.0, 0.0, 250)
                     .addPos(-90.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
               );
         case RELOAD:
            boolean empty = ((ItemGunBaseNT)stack.getItem()).getConfig(stack, 0).getReceivers(stack)[0]
                  .getMagazine(stack)
                  .getAmount(stack, MainRegistry.proxy.me().inventory)
               <= 0;
            return new BusAnimation()
               .addBus(
                  "MAG",
                  new BusAnimationSequence()
                     .addPos(0.0, -8.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, -8.0, 0.0, 750)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_DOWN)
               )
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(-25.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(-25.0, 0.0, 0.0, 1750)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "TURN",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 1750)
                     .addPos(0.0, 0.0, -45.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, -45.0, 500)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "HANDLE",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 2000)
                     .addPos(-90.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus("BULLET", new BusAnimationSequence().addPos(empty ? 1.0 : 0.0, 0.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 1000));
         case JAMMED:
            return new BusAnimation()
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(-25.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(-25.0, 0.0, 0.0, 1500)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "TURN",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(0.0, 0.0, -45.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, -45.0, 1500)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "HANDLE",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(0.0, 0.0, 0.0, 250)
                     .addPos(-90.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 250)
                     .addPos(-90.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
               );
         case INSPECT:
            return new BusAnimation()
               .addBus(
                  "TURN",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, -45.0, 150)
                     .addPos(0.0, 0.0, 45.0, 150)
                     .addPos(0.0, 0.0, 45.0, 50)
                     .addPos(0.0, 0.0, 0.0, 250)
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(0.0, 0.0, 45.0, 150)
                     .addPos(0.0, 0.0, -45.0, 150)
                     .addPos(0.0, 0.0, 0.0, 150)
               )
               .addBus(
                  "FLAP",
                  new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 300).addPos(0.0, 0.0, 180.0, 150).addPos(0.0, 0.0, 180.0, 850).addPos(0.0, 0.0, 0.0, 150)
               );
         default:
            return null;
      }
   };
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_LAG_ANIMS = (stack, type) -> {
      switch (type) {
         case EQUIP:
            return new BusAnimation()
               .addBus("EQUIP", new BusAnimationSequence().addPos(-90.0, 0.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 350, BusAnimationKeyframe.IType.SIN_DOWN));
         case CYCLE:
            return ResourceManager.lag_anim.get("Firing");
         case CYCLE_DRY:
            return ResourceManager.lag_anim.get("Dryfire");
         case RELOAD:
            return ResourceManager.lag_anim.get("Reload");
         case JAMMED:
            return ResourceManager.lag_anim.get("Jam");
         case INSPECT:
            return ResourceManager.lag_anim
               .get("Inspect")
               .addBus("ADD_TRANS", new BusAnimationSequence().addPos(-4.0, 0.0, -3.0, 500).addPos(-4.0, 0.0, -3.0, 2000).addPos(0.0, 0.0, 0.0, 500))
               .addBus("ADD_ROT", new BusAnimationSequence().addPos(0.0, -2.0, 5.0, 500).addPos(0.0, -2.0, 5.0, 2000).addPos(0.0, 0.0, 0.0, 500));
         default:
            return null;
      }
   };
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_UZI_ANIMS = (stack, type) -> {
      switch (type) {
         case EQUIP:
            return new BusAnimation()
               .addBus(
                  "EQUIP",
                  new BusAnimationSequence()
                     .addPos(80.0, 0.0, 0.0, 0)
                     .addPos(80.0, 0.0, 0.0, 500)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus("STOCKBACK", new BusAnimationSequence().addPos(-200.0, 0.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL))
               .addBus("STOCKFRONT", new BusAnimationSequence().addPos(180.0, 0.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL));
         case CYCLE:
            return new BusAnimation()
               .addBus(
                  "RECOIL",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, ItemGunBaseNT.getIsAiming(stack) ? -0.5 : -0.75, 25, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 75, BusAnimationKeyframe.IType.SIN_FULL)
               );
         case CYCLE_DRY:
            return new BusAnimation()
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 250)
                     .addPos(-25.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(-25.0, 0.0, 0.0, 500)
                     .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "SLIDE",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(0.0, 0.0, -2.0, 150, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_UP)
               );
         case RELOAD:
            boolean empty = ((ItemGunBaseNT)stack.getItem()).getConfig(stack, 0).getReceivers(stack)[0]
                  .getMagazine(stack)
                  .getAmount(stack, MainRegistry.proxy.me().inventory)
               <= 0;
            return new BusAnimation()
               .addBus(
                  "MAG",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 250)
                     .addPos(0.0, -10.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, -10.0, 0.0, 750)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_DOWN)
               )
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .addPos(-25.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(-25.0, 0.0, 0.0, 2000)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "SLIDE",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 2000)
                     .addPos(0.0, 0.0, -2.0, 150, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "BULLET", new BusAnimationSequence().addPos(empty ? 0.0 : 1.0, 0.0, 0.0, 0).addPos(empty ? 0.0 : 1.0, 0.0, 0.0, 500).addPos(1.0, 0.0, 0.0, 0)
               );
         case JAMMED:
            return new BusAnimation()
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(-25.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(-25.0, 0.0, 0.0, 1250)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "SLIDE",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 1000)
                     .addPos(0.0, 0.0, -2.0, 150, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(0.0, 0.0, -2.0, 150, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_UP)
               );
         case INSPECT:
            return new BusAnimation()
               .addBus(
                  "YEET",
                  new BusAnimationSequence()
                     .addPos(0.0, -1.0, 0.0, 100)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, 12.0, 0.0, 350, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 350, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, -1.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus("SPEEN", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 250).addPos(-360.0, 0.0, 0.0, 600));
         default:
            return null;
      }
   };

   public static void initConfig() {
      ServerConfig.configMap.put("GUN_GREASEGUN_DAMAGE", GUN_GREASEGUN_DAMAGE);
      ServerConfig.configMap.put("GUN_LONG_PISTOL_DAMAGE", GUN_LONG_PISTOL_DAMAGE);
      ServerConfig.configMap.put("GUN_UZI_DAMAGE", GUN_UZI_DAMAGE);
      ServerConfig.configMap.put("GUN_UZI_AKIMBO_LEFT_DAMAGE", GUN_UZI_AKIMBO_LEFT_DAMAGE);
      ServerConfig.configMap.put("GUN_UZI_AKIMBO_RIGHT_DAMAGE", GUN_UZI_AKIMBO_RIGHT_DAMAGE);
   }

   public static void init() {
      SpentCasing casing9 = new SpentCasing(SpentCasing.CasingType.STRAIGHT).setColor(15450974).setScale(1.0F, 1.0F, 0.75F);
      p9_sp = new BulletConfig().setItem(GunFactory.EnumAmmo.P9_SP).setCasing(ItemEnums.EnumCasingType.SMALL, 12).setCasing(casing9.clone().register("p9"));
      p9_fmj = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.P9_FMJ)
         .setCasing(ItemEnums.EnumCasingType.SMALL, 12)
         .setDamage(0.8F)
         .setThresholdNegation(2.0F)
         .setArmorPiercing(0.1F)
         .setCasing(casing9.clone().register("p9fmj"));
      p9_jhp = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.P9_JHP)
         .setCasing(ItemEnums.EnumCasingType.SMALL, 12)
         .setDamage(1.5F)
         .setHeadshot(1.5F)
         .setArmorPiercing(-0.25F)
         .setCasing(casing9.clone().register("p9jhp"));
      p9_ap = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.P9_AP)
         .setCasing(ItemEnums.EnumCasingType.SMALL_STEEL, 12)
         .setDoesPenetrate(true)
         .setDamageFalloffByPen(false)
         .setDamage(1.25F)
         .setThresholdNegation(5.0F)
         .setArmorPiercing(0.15F)
         .setCasing(casing9.clone().setColor(4079166).register("p9ap"));
      ModItems.gun_greasegun = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.A_SIDE,
            new GunConfig()
               .dura(3000.0F)
               .draw(20)
               .inspect(31)
               .crosshair(Crosshair.L_CIRCLE)
               .smoke(LAMBDA_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_GREASEGUN_DAMAGE)
                     .delay(4)
                     .dry(40)
                     .auto(true)
                     .spread(0.015F)
                     .reload(60)
                     .jam(55)
                     .sound("hbm:weapon.fire.greaseGun", 1.0F, 1.0F)
                     .mag(new MagazineFullReload(0, 30).addConfigs(new BulletConfig[]{p9_sp, p9_fmj, p9_jhp, p9_ap}))
                     .offset(1.0, -0.15625, -0.25)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_GREASEGUN)
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_GREASEGUN_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_GREASEGUN)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.P9_SP, 30)
         .setNameMutator(LAMBDA_NAME_GREASEGUN)
         .setUnlocalizedName("gun_greasegun");
      ModItems.gun_lag = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.A_SIDE,
            new GunConfig()
               .dura(1700.0F)
               .draw(7)
               .inspect(31)
               .crosshair(Crosshair.CIRCLE)
               .smoke(LAMBDA_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_LONG_PISTOL_DAMAGE)
                     .delay(4)
                     .dry(10)
                     .spread(0.005F)
                     .reload(53)
                     .jam(44)
                     .sound("hbm:weapon.fire.pistol", 1.0F, 1.0F)
                     .mag(new MagazineFullReload(0, 17).addConfigs(new BulletConfig[]{p9_sp, p9_fmj, p9_jhp, p9_ap}))
                     .offset(1.0, -0.15625, -0.25)
                     .setupStandardFire()
                     .fire(LAMBDA_FIRE_LAG)
                     .recoil(LAMBDA_RECOIL_LAG)
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_LAG_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_LAG)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.P9_JHP, 17)
         .setUnlocalizedName("gun_lag");
      ModItems.gun_uzi = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.A_SIDE,
            new GunConfig()
               .dura(3000.0F)
               .draw(15)
               .inspect(31)
               .crosshair(Crosshair.CIRCLE)
               .smoke(LAMBDA_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_UZI_DAMAGE)
                     .delay(2)
                     .dry(25)
                     .auto(true)
                     .spread(0.005F)
                     .reload(55)
                     .jam(50)
                     .sound("hbm:weapon.fire.uzi", 1.0F, 1.0F)
                     .mag(new MagazineFullReload(0, 30).addConfigs(new BulletConfig[]{p9_sp, p9_fmj, p9_jhp, p9_ap}))
                     .offset(1.0, -0.15625, -0.25)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_UZI)
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_UZI_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_UZI)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.P9_SP, 30)
         .setNameMutator(LAMBDA_NAME_UZI)
         .setUnlocalizedName("gun_uzi");
      ModItems.gun_uzi_akimbo = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.B_SIDE,
            new GunConfig()
               .dura(3000.0F)
               .draw(15)
               .inspect(31)
               .crosshair(Crosshair.CIRCLE)
               .smoke(LAMBDA_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_UZI_AKIMBO_LEFT_DAMAGE)
                     .spreadHipfire(0.0F)
                     .delay(2)
                     .dry(25)
                     .auto(true)
                     .spread(0.005F)
                     .reload(55)
                     .jam(50)
                     .sound("hbm:weapon.fire.uzi", 1.0F, 1.0F)
                     .mag(new MagazineFullReload(0, 30).addConfigs(new BulletConfig[]{p9_sp, p9_fmj, p9_jhp, p9_ap}))
                     .offset(1.0, -0.15625, 0.375)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_UZI)
               )
               .pp(Lego.LAMBDA_STANDARD_CLICK_PRIMARY)
               .pr(Lego.LAMBDA_STANDARD_RELOAD)
               .decider(GunStateDecider.LAMBDA_STANDARD_DECIDER)
               .anim(LAMBDA_UZI_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_UZI_AKIMBO),
            new GunConfig()
               .dura(3000.0F)
               .draw(15)
               .inspect(31)
               .crosshair(Crosshair.CIRCLE)
               .smoke(LAMBDA_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_UZI_AKIMBO_RIGHT_DAMAGE)
                     .spreadHipfire(0.0F)
                     .delay(2)
                     .dry(25)
                     .auto(true)
                     .spread(0.005F)
                     .reload(55)
                     .jam(50)
                     .sound("hbm:weapon.fire.uzi", 1.0F, 1.0F)
                     .mag(new MagazineFullReload(1, 30).addConfigs(new BulletConfig[]{p9_sp, p9_fmj, p9_jhp, p9_ap}))
                     .offset(1.0, -0.15625, -0.375)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_UZI)
               )
               .ps(Lego.LAMBDA_STANDARD_CLICK_PRIMARY)
               .pr(Lego.LAMBDA_STANDARD_RELOAD)
               .decider(LAMBDA_SECOND_UZI)
               .anim(LAMBDA_UZI_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_UZI_AKIMBO)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.P9_SP, 60)
         .setUnlocalizedName("gun_uzi_akimbo");
   }
}
