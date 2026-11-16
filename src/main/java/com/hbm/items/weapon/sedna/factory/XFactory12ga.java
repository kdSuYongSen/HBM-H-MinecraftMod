package com.hbm.items.weapon.sedna.factory;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.bomb.BlockDetonatable;
import com.hbm.config.RunningConfig;
import com.hbm.config.ServerConfig;
import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.entity.projectile.EntityDuchessGambit;
import com.hbm.extprop.HbmLivingProps;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.Crosshair;
import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.Receiver;
import com.hbm.items.weapon.sedna.mags.MagazineBelt;
import com.hbm.items.weapon.sedna.mags.MagazineFullReload;
import com.hbm.items.weapon.sedna.mags.MagazineSingleReload;
import com.hbm.items.weapon.sedna.mods.XWeaponModManager;
import com.hbm.main.MainRegistry;
import com.hbm.main.ResourceManager;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.particle.SpentCasing;
import com.hbm.render.anim.AnimationEnums;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationKeyframe;
import com.hbm.render.anim.BusAnimationSequence;
import com.hbm.util.BobMathUtil;
import com.hbm.util.DamageResistanceHandler;
import com.hbm.util.EntityDamageUtil;
import com.hbm.util.TrackerUtil;
import com.hbm.util.Vec3NT;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ForgeDirection;

public class XFactory12ga {
   public static BulletConfig g12_bp;
   public static BulletConfig g12_bp_magnum;
   public static BulletConfig g12_bp_slug;
   public static BulletConfig g12;
   public static BulletConfig g12_slug;
   public static BulletConfig g12_flechette;
   public static BulletConfig g12_magnum;
   public static BulletConfig g12_explosive;
   public static BulletConfig g12_phosphorus;
   public static BulletConfig g12_equestrian_bj;
   public static BulletConfig g12_equestrian_tkr;
   public static BulletConfig g12_shredder;
   public static BulletConfig g12_shredder_slug;
   public static BulletConfig g12_shredder_flechette;
   public static BulletConfig g12_shredder_magnum;
   public static BulletConfig g12_shredder_explosive;
   public static BulletConfig g12_shredder_phosphorus;
   public static BulletConfig g12_sub;
   public static BulletConfig g12_sub_slug;
   public static BulletConfig g12_sub_flechette;
   public static BulletConfig g12_sub_magnum;
   public static BulletConfig g12_sub_explosive;
   public static BulletConfig g12_sub_phosphorus;
   public static BiConsumer<EntityBulletBaseMK4, MovingObjectPosition> LAMBDA_STANDARD_EXPLODE = (bullet, mop) -> {
      Lego.standardExplode(bullet, mop, 2.0F);
      bullet.setDead();
   };
   public static BiConsumer<EntityBulletBaseMK4, MovingObjectPosition> LAMBDA_BOAT = (bullet, mop) -> {
      EntityDuchessGambit pippo = new EntityDuchessGambit(bullet.worldObj);
      pippo.posX = mop.hitVec.xCoord;
      pippo.posY = mop.hitVec.yCoord + 50.0;
      pippo.posZ = mop.hitVec.zCoord;
      bullet.worldObj.spawnEntityInWorld(pippo);
      bullet.worldObj.playSoundEffect(pippo.posX, pippo.posY + 50.0, pippo.posZ, "hbm:weapon.boat", 100.0F, 1.0F);
      bullet.setDead();
   };
   public static BiConsumer<EntityBulletBaseMK4, MovingObjectPosition> LAMBDA_SHREDDER_RICOCHET = (bullet, mop) -> {
      if (mop.typeOfHit == MovingObjectType.BLOCK) {
         Block b = bullet.worldObj.getBlock(mop.blockX, mop.blockY, mop.blockZ);
         if (b.getMaterial() == Material.glass) {
            bullet.worldObj.func_147480_a(mop.blockX, mop.blockY, mop.blockZ, false);
            bullet.setPosition(mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord);
            return;
         }

         if (b instanceof BlockDetonatable) {
            ((BlockDetonatable)b).onShot(bullet.worldObj, mop.blockX, mop.blockY, mop.blockZ);
         }

         if (b == ModBlocks.deco_crt) {
            int meta = bullet.worldObj.getBlockMetadata(mop.blockX, mop.blockY, mop.blockZ);
            bullet.worldObj.setBlockMetadataWithNotify(mop.blockX, mop.blockY, mop.blockZ, meta % 4 + 4, 3);
         }

         ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
         Vec3 face = Vec3.createVectorHelper(dir.offsetX, dir.offsetY, dir.offsetZ);
         Vec3 vel = Vec3.createVectorHelper(bullet.motionX, bullet.motionY, bullet.motionZ).normalize();
         double angle = Math.abs(BobMathUtil.getCrossAngle(vel, face) - 90.0);
         if (angle <= bullet.config.ricochetAngle) {
            spawnPulse(bullet.worldObj, mop, bullet.rotationYaw, bullet.rotationPitch);
            List<Entity> blast = bullet.worldObj
               .getEntitiesWithinAABBExcludingEntity(
                  bullet, AxisAlignedBB.getBoundingBox(bullet.posX, bullet.posY, bullet.posZ, bullet.posX, bullet.posY, bullet.posZ).expand(0.5, 0.5, 0.5)
               );
            DamageSource source = BulletConfig.getDamage(bullet, bullet.getThrower(), DamageResistanceHandler.DamageClass.PLASMA);

            for (Entity e : blast) {
               if (e.isEntityAlive()) {
                  if (e instanceof EntityLivingBase) {
                     EntityDamageUtil.attackEntityFromNT((EntityLivingBase)e, source, bullet.damage, true, false, 0.0, 0.0F, 0.0F);
                     if (!e.isEntityAlive()) {
                        ConfettiUtil.decideConfetti((EntityLivingBase)e, source);
                     }
                  } else {
                     e.attackEntityFrom(source, bullet.damage);
                  }
               }
            }

            bullet.ricochets++;
            if (bullet.ricochets > bullet.config.maxRicochetCount) {
               bullet.setPosition(mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord);
               bullet.setDead();
            }

            switch (mop.sideHit) {
               case 0:
               case 1:
                  bullet.motionY *= -1.0;
                  break;
               case 2:
               case 3:
                  bullet.motionZ *= -1.0;
                  break;
               case 4:
               case 5:
                  bullet.motionX *= -1.0;
            }

            bullet.setPosition(mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord);
            if (bullet.worldObj instanceof WorldServer) {
               TrackerUtil.sendTeleport((WorldServer)bullet.worldObj, bullet);
            }

            return;
         }

         bullet.setPosition(mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord);
         bullet.setDead();
      }
   };
   public static RunningConfig.ConfigWrapper<Float> GUN_MARES_LEG_DAMAGE = new RunningConfig.ConfigWrapper<>(16.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_MARES_LEG_AKIMBO_LEFT_DAMAGE = new RunningConfig.ConfigWrapper<>(16.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_MARES_LEG_AKIMBO_RIGHT_DAMAGE = new RunningConfig.ConfigWrapper<>(16.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_BROKEN_DAMAGE = new RunningConfig.ConfigWrapper<>(48.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_LIBERATOR_DAMAGE = new RunningConfig.ConfigWrapper<>(16.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_SPAS_DAMAGE = new RunningConfig.ConfigWrapper<>(32.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_AUTOSHOTGUN_DAMAGE = new RunningConfig.ConfigWrapper<>(48.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_SHREDDER_DAMAGE = new RunningConfig.ConfigWrapper<>(50.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_SEXY_DAMAGE = new RunningConfig.ConfigWrapper<>(64.0F);
   public static Function<ItemStack, String> LAMBDA_NAME_MARESLEG = stack -> XWeaponModManager.hasUpgrade(stack, 0, 203)
      ? stack.getUnlocalizedName() + "_short"
      : null;
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_RECOIL_MARESLEG = (stack, ctx) -> ItemGunBaseNT.setupRecoil(
      10.0F, (float)(ctx.getPlayer().getRNG().nextGaussian() * 1.5)
   );
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_RECOIL_LIBERATOR = (stack, ctx) -> ItemGunBaseNT.setupRecoil(
      5.0F, (float)(ctx.getPlayer().getRNG().nextGaussian() * 1.5)
   );
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_RECOIL_AUTOSHOTGUN = (stack, ctx) -> ItemGunBaseNT.setupRecoil(
      (float)(ctx.getPlayer().getRNG().nextGaussian() * 1.5) + 1.5F, (float)(ctx.getPlayer().getRNG().nextGaussian() * 0.5)
   );
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_RECOIL_SEXY = (stack, ctx) -> ItemGunBaseNT.setupRecoil(
      (float)(ctx.getPlayer().getRNG().nextGaussian() * 0.5), (float)(ctx.getPlayer().getRNG().nextGaussian() * 0.5)
   );
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_SPAS_SECONDARY = (stack, ctx) -> {
      EntityLivingBase entity = ctx.entity;
      EntityPlayer player = ctx.getPlayer();
      Receiver rec = ctx.config.getReceivers(stack)[0];
      int index = ctx.configIndex;
      ItemGunBaseNT.GunState state = ItemGunBaseNT.getState(stack, index);
      if (state == ItemGunBaseNT.GunState.IDLE) {
         if (rec.getCanFire(stack).apply(stack, ctx)) {
            rec.getOnFire(stack).accept(stack, ctx);
            int remaining = rec.getRoundsPerCycle(stack);
            int timeFired = 1;

            for (int i = 0; i < remaining; i++) {
               if (rec.getCanFire(stack).apply(stack, ctx)) {
                  rec.getOnFire(stack).accept(stack, ctx);
                  timeFired++;
               }
            }

            if (rec.getFireSound(stack) != null) {
               entity.worldObj
                  .playSoundEffect(
                     entity.posX,
                     entity.posY,
                     entity.posZ,
                     rec.getFireSound(stack),
                     rec.getFireVolume(stack),
                     rec.getFirePitch(stack) * (timeFired > 1 ? 0.9F : 1.0F)
                  );
            }

            ItemGunBaseNT.setState(stack, index, ItemGunBaseNT.GunState.COOLDOWN);
            ItemGunBaseNT.setTimer(stack, index, 20);
         } else if (rec.getDoesDryFire(stack)) {
            ItemGunBaseNT.playAnimation(player, stack, AnimationEnums.GunAnimation.CYCLE_DRY, index);
            ItemGunBaseNT.setState(stack, index, ItemGunBaseNT.GunState.DRAWING);
            ItemGunBaseNT.setTimer(stack, index, rec.getDelayAfterDryFire(stack));
         }
      }

      if (state == ItemGunBaseNT.GunState.RELOADING) {
         ItemGunBaseNT.setReloadCancel(stack, true);
      }
   };
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_MARESLEG_ANIMS = (stack, type) -> {
      switch (type) {
         case EQUIP:
            return new BusAnimation()
               .addBus("EQUIP", new BusAnimationSequence().addPos(-60.0, 0.0, 0.0, 0).addPos(0.0, 0.0, -3.0, 500, BusAnimationKeyframe.IType.SIN_DOWN));
         case CYCLE:
            return new BusAnimation()
               .addBus("RECOIL", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 50).addPos(0.0, 0.0, -1.0, 50).addPos(0.0, 0.0, 0.0, 250))
               .addBus(
                  "SIGHT",
                  new BusAnimationSequence()
                     .addPos(35.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus("LEVER", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 600).addPos(-85.0, 0.0, 0.0, 200).addPos(0.0, 0.0, 0.0, 200))
               .addBus(
                  "TURN",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 600)
                     .addPos(0.0, 0.0, 45.0, 200, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 200, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus("HAMMER", new BusAnimationSequence().addPos(30.0, 0.0, 0.0, 50).addPos(30.0, 0.0, 0.0, 550).addPos(0.0, 0.0, 0.0, 200));
         case CYCLE_DRY:
            return new BusAnimation()
               .addBus("LEVER", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 600).addPos(-90.0, 0.0, 0.0, 200).addPos(0.0, 0.0, 0.0, 200))
               .addBus(
                  "TURN",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 600)
                     .addPos(0.0, 0.0, 45.0, 200, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 200, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus("HAMMER", new BusAnimationSequence().addPos(30.0, 0.0, 0.0, 50).addPos(30.0, 0.0, 0.0, 550).addPos(0.0, 0.0, 0.0, 200));
         case RELOAD:
            boolean empty = ((ItemGunBaseNT)stack.getItem()).getConfig(stack, 0).getReceivers(stack)[0]
                  .getMagazine(stack)
                  .getAmount(stack, MainRegistry.proxy.me().inventory)
               <= 0;
            return new BusAnimation()
               .addBus("LIFT", new BusAnimationSequence().addPos(30.0, 0.0, 0.0, 400, BusAnimationKeyframe.IType.SIN_FULL))
               .addBus("LEVER", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 400).addPos(-85.0, 0.0, 0.0, 200))
               .addBus(
                  "SHELL",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 600)
                     .addPos(0.0, 0.25, -3.0, 0)
                     .addPos(0.0, empty ? 0.25 : 0.125, -1.5, 150, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, empty ? 0.25 : -0.25, 0.0, 150, BusAnimationKeyframe.IType.SIN_DOWN)
               )
               .addBus("FLAG", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, empty ? 900 : 0).addPos(1.0, 1.0, 1.0, 0));
         case INSPECT:
            return new BusAnimation()
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .addPos(-35.0, 0.0, 0.0, 300, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(-35.0, 0.0, 0.0, 1150)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "TURN",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 450)
                     .addPos(0.0, 0.0, -90.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, -90.0, 500)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               );
         case JAMMED:
            return new BusAnimation()
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .addPos(30.0, 0.0, 0.0, 0)
                     .addPos(30.0, 0.0, 0.0, 250)
                     .addPos(0.0, 0.0, 0.0, 400, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "LEVER",
                  new BusAnimationSequence()
                     .addPos(-85.0, 0.0, 0.0, 0)
                     .addPos(-15.0, 0.0, 0.0, 200)
                     .addPos(-15.0, 0.0, 0.0, 650)
                     .addPos(-85.0, 0.0, 0.0, 200)
                     .addPos(-15.0, 0.0, 0.0, 200)
                     .addPos(-15.0, 0.0, 0.0, 200)
                     .addPos(-85.0, 0.0, 0.0, 200)
                     .addPos(0.0, 0.0, 0.0, 200)
               )
               .addBus(
                  "TURN",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 850)
                     .addPos(0.0, 0.0, 45.0, 200, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 45.0, 800)
                     .addPos(0.0, 0.0, 0.0, 200, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus("FLAG", new BusAnimationSequence().addPos(1.0, 1.0, 1.0, 0));
         case ALT_CYCLE:
         default:
            return null;
         case RELOAD_CYCLE:
            return new BusAnimation()
               .addBus("LIFT", new BusAnimationSequence().addPos(30.0, 0.0, 0.0, 0))
               .addBus("LEVER", new BusAnimationSequence().addPos(-85.0, 0.0, 0.0, 0))
               .addBus(
                  "SHELL",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.25, -3.0, 0)
                     .addPos(0.0, 0.125, -1.5, 150, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, -0.125, 0.0, 150, BusAnimationKeyframe.IType.SIN_DOWN)
               )
               .addBus("FLAG", new BusAnimationSequence().addPos(1.0, 1.0, 1.0, 0));
         case RELOAD_END:
            return new BusAnimation()
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .addPos(30.0, 0.0, 0.0, 0)
                     .addPos(30.0, 0.0, 0.0, 250)
                     .addPos(0.0, 0.0, 0.0, 400, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus("LEVER", new BusAnimationSequence().addPos(-85.0, 0.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 200))
               .addBus("FLAG", new BusAnimationSequence().addPos(1.0, 1.0, 1.0, 0));
      }
   };
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_MARESLEG_SHORT_ANIMS = (stack, type) -> {
      switch (type) {
         case EQUIP:
            return new BusAnimation()
               .addBus("EQUIP", new BusAnimationSequence().addPos(-60.0, 0.0, 0.0, 0).addPos(0.0, 0.0, -3.0, 250, BusAnimationKeyframe.IType.SIN_DOWN));
         case CYCLE:
            return new BusAnimation()
               .addBus("RECOIL", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 50).addPos(0.0, 0.0, -1.0, 50).addPos(0.0, 0.0, 0.0, 250))
               .addBus(
                  "SIGHT",
                  new BusAnimationSequence()
                     .addPos(35.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus("LEVER", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 600).addPos(-85.0, 0.0, 0.0, 200).addPos(0.0, 0.0, 0.0, 200))
               .addBus("HAMMER", new BusAnimationSequence().addPos(30.0, 0.0, 0.0, 50).addPos(30.0, 0.0, 0.0, 550).addPos(0.0, 0.0, 0.0, 200))
               .addBus("FLIP", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 600).addPos(360.0, 0.0, 0.0, 400))
               .addBus("SHELL", new BusAnimationSequence().addPos(-20.0, 0.0, 0.0, 0));
         case CYCLE_DRY:
            return new BusAnimation()
               .addBus("LEVER", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 600).addPos(-90.0, 0.0, 0.0, 200).addPos(0.0, 0.0, 0.0, 200))
               .addBus("HAMMER", new BusAnimationSequence().addPos(30.0, 0.0, 0.0, 50).addPos(30.0, 0.0, 0.0, 550).addPos(0.0, 0.0, 0.0, 200))
               .addBus("FLIP", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 600).addPos(360.0, 0.0, 0.0, 400))
               .addBus("SHELL", new BusAnimationSequence().addPos(-20.0, 0.0, 0.0, 0));
         case RELOAD:
         case INSPECT:
         default:
            return LAMBDA_MARESLEG_ANIMS.apply(stack, type);
         case JAMMED:
            return new BusAnimation()
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .addPos(30.0, 0.0, 0.0, 0)
                     .addPos(30.0, 0.0, 0.0, 250)
                     .addPos(0.0, 0.0, 0.0, 400, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "LEVER",
                  new BusAnimationSequence()
                     .addPos(-85.0, 0.0, 0.0, 0)
                     .addPos(-15.0, 0.0, 0.0, 200)
                     .addPos(-15.0, 0.0, 0.0, 650)
                     .addPos(-85.0, 0.0, 0.0, 200)
                     .addPos(-15.0, 0.0, 0.0, 200)
                     .addPos(-15.0, 0.0, 0.0, 200)
                     .addPos(-85.0, 0.0, 0.0, 200)
                     .addPos(0.0, 0.0, 0.0, 200)
               )
               .addBus("FLAG", new BusAnimationSequence().addPos(1.0, 1.0, 1.0, 0));
      }
   };
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_LIBERATOR_ANIMS = (stack, type) -> {
      int ammo = ((ItemGunBaseNT)stack.getItem()).getConfig(stack, 0).getReceivers(stack)[0]
         .getMagazine(stack)
         .getAmount(stack, MainRegistry.proxy.me().inventory);
      switch (type) {
         case EQUIP:
            return new BusAnimation()
               .addBus("EQUIP", new BusAnimationSequence().addPos(60.0, 0.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_DOWN));
         case CYCLE:
            return new BusAnimation()
               .addBus(
                  "RECOIL",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, -2.5, 50, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 350, BusAnimationKeyframe.IType.SIN_FULL)
               );
         case CYCLE_DRY:
            return new BusAnimation();
         case RELOAD:
            if (ammo == 0) {
               return new BusAnimation()
                  .addBus("LATCH", new BusAnimationSequence().addPos(15.0, 0.0, 0.0, 100))
                  .addBus("BREAK", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 100).addPos(60.0, 0.0, 0.0, 350, BusAnimationKeyframe.IType.SIN_DOWN))
                  .addBus(
                     "SHELL1",
                     new BusAnimationSequence()
                        .addPos(2.0, -4.0, -2.0, 0)
                        .addPos(2.0, -4.0, -2.0, 400)
                        .addPos(0.0, 0.0, -2.0, 450, BusAnimationKeyframe.IType.SIN_FULL)
                        .addPos(0.0, 0.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_UP)
                  )
                  .addBus("SHELL2", new BusAnimationSequence().addPos(2.0, -4.0, -2.0, 0))
                  .addBus("SHELL3", new BusAnimationSequence().addPos(2.0, -4.0, -2.0, 0))
                  .addBus("SHELL4", new BusAnimationSequence().addPos(2.0, -4.0, -2.0, 0));
            } else if (ammo == 1) {
               return new BusAnimation()
                  .addBus("LATCH", new BusAnimationSequence().addPos(15.0, 0.0, 0.0, 100))
                  .addBus("BREAK", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 100).addPos(60.0, 0.0, 0.0, 350, BusAnimationKeyframe.IType.SIN_DOWN))
                  .addBus("SHELL1", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 0))
                  .addBus(
                     "SHELL2",
                     new BusAnimationSequence()
                        .addPos(2.0, -4.0, -2.0, 0)
                        .addPos(2.0, -4.0, -2.0, 400)
                        .addPos(0.0, 0.0, -2.0, 450, BusAnimationKeyframe.IType.SIN_FULL)
                        .addPos(0.0, 0.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_UP)
                  )
                  .addBus("SHELL3", new BusAnimationSequence().addPos(2.0, -4.0, -2.0, 0))
                  .addBus("SHELL4", new BusAnimationSequence().addPos(2.0, -4.0, -2.0, 0));
            } else if (ammo == 2) {
               return new BusAnimation()
                  .addBus("LATCH", new BusAnimationSequence().addPos(15.0, 0.0, 0.0, 100))
                  .addBus("BREAK", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 100).addPos(60.0, 0.0, 0.0, 350, BusAnimationKeyframe.IType.SIN_DOWN))
                  .addBus("SHELL1", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 0))
                  .addBus("SHELL2", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 0))
                  .addBus(
                     "SHELL3",
                     new BusAnimationSequence()
                        .addPos(2.0, -4.0, -2.0, 0)
                        .addPos(2.0, -4.0, -2.0, 400)
                        .addPos(0.0, 0.0, -2.0, 450, BusAnimationKeyframe.IType.SIN_FULL)
                        .addPos(0.0, 0.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_UP)
                  )
                  .addBus("SHELL4", new BusAnimationSequence().addPos(2.0, -4.0, -2.0, 0));
            } else if (ammo == 3) {
               return new BusAnimation()
                  .addBus("LATCH", new BusAnimationSequence().addPos(15.0, 0.0, 0.0, 100))
                  .addBus("BREAK", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 100).addPos(60.0, 0.0, 0.0, 350, BusAnimationKeyframe.IType.SIN_DOWN))
                  .addBus("SHELL1", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 0))
                  .addBus("SHELL2", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 0))
                  .addBus("SHELL3", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 0))
                  .addBus(
                     "SHELL4",
                     new BusAnimationSequence()
                        .addPos(2.0, -4.0, -2.0, 0)
                        .addPos(2.0, -4.0, -2.0, 400)
                        .addPos(0.0, 0.0, -2.0, 450, BusAnimationKeyframe.IType.SIN_FULL)
                        .addPos(0.0, 0.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_UP)
                  );
            }
         case RELOAD_CYCLE:
            if (ammo == 0) {
               return new BusAnimation()
                  .addBus("LATCH", new BusAnimationSequence().addPos(15.0, 0.0, 0.0, 0))
                  .addBus("BREAK", new BusAnimationSequence().addPos(60.0, 0.0, 0.0, 0))
                  .addBus("SHELL1", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 0))
                  .addBus(
                     "SHELL2",
                     new BusAnimationSequence()
                        .addPos(2.0, -4.0, -2.0, 0)
                        .addPos(0.0, 0.0, -2.0, 450, BusAnimationKeyframe.IType.SIN_FULL)
                        .addPos(0.0, 0.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_UP)
                  )
                  .addBus("SHELL3", new BusAnimationSequence().addPos(2.0, -4.0, -2.0, 0))
                  .addBus("SHELL4", new BusAnimationSequence().addPos(2.0, -4.0, -2.0, 0));
            } else if (ammo == 1) {
               return new BusAnimation()
                  .addBus("LATCH", new BusAnimationSequence().addPos(15.0, 0.0, 0.0, 0))
                  .addBus("BREAK", new BusAnimationSequence().addPos(60.0, 0.0, 0.0, 0))
                  .addBus("SHELL1", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 0))
                  .addBus("SHELL2", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 0))
                  .addBus(
                     "SHELL3",
                     new BusAnimationSequence()
                        .addPos(2.0, -4.0, -2.0, 0)
                        .addPos(0.0, 0.0, -2.0, 450, BusAnimationKeyframe.IType.SIN_FULL)
                        .addPos(0.0, 0.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_UP)
                  )
                  .addBus("SHELL4", new BusAnimationSequence().addPos(2.0, -4.0, -2.0, 0));
            } else {
               if (ammo == 2) {
                  return new BusAnimation()
                     .addBus("LATCH", new BusAnimationSequence().addPos(15.0, 0.0, 0.0, 0))
                     .addBus("BREAK", new BusAnimationSequence().addPos(60.0, 0.0, 0.0, 0))
                     .addBus("SHELL1", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 0))
                     .addBus("SHELL2", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 0))
                     .addBus("SHELL3", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 0))
                     .addBus(
                        "SHELL4",
                        new BusAnimationSequence()
                           .addPos(2.0, -4.0, -2.0, 0)
                           .addPos(0.0, 0.0, -2.0, 450, BusAnimationKeyframe.IType.SIN_FULL)
                           .addPos(0.0, 0.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_UP)
                     );
               }

               return null;
            }
         case INSPECT:
            return new BusAnimation()
               .addBus("LATCH", new BusAnimationSequence().addPos(15.0, 0.0, 0.0, 100).addPos(15.0, 0.0, 0.0, 1100).addPos(0.0, 0.0, 0.0, 50))
               .addBus(
                  "BREAK",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 100)
                     .addPos(60.0, 0.0, 0.0, 350, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(60.0, 0.0, 0.0, 500)
                     .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(ammo > 0 ? "SHELL1" : "NULL", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 0))
               .addBus(ammo > 1 ? "SHELL2" : "NULL", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 0))
               .addBus(ammo > 2 ? "SHELL3" : "NULL", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 0))
               .addBus(ammo > 3 ? "SHELL4" : "NULL", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 0))
               .addBus(ammo < 1 ? "SHELL1" : "NULL", new BusAnimationSequence().addPos(2.0, -8.0, -2.0, 0))
               .addBus(ammo < 2 ? "SHELL2" : "NULL", new BusAnimationSequence().addPos(2.0, -8.0, -2.0, 0))
               .addBus(ammo < 3 ? "SHELL3" : "NULL", new BusAnimationSequence().addPos(2.0, -8.0, -2.0, 0))
               .addBus(ammo < 4 ? "SHELL4" : "NULL", new BusAnimationSequence().addPos(2.0, -8.0, -2.0, 0));
         case JAMMED:
            return new BusAnimation()
               .addBus(
                  "LATCH",
                  new BusAnimationSequence()
                     .addPos(15.0, 0.0, 0.0, 0)
                     .addPos(15.0, 0.0, 0.0, 250)
                     .addPos(0.0, 0.0, 0.0, 50)
                     .addPos(0.0, 0.0, 0.0, 550)
                     .addPos(15.0, 0.0, 0.0, 100)
                     .addPos(15.0, 0.0, 0.0, 600)
                     .addPos(0.0, 0.0, 0.0, 50)
               )
               .addBus(
                  "BREAK",
                  new BusAnimationSequence()
                     .addPos(60.0, 0.0, 0.0, 0)
                     .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, 0.0, 0.0, 600)
                     .addPos(45.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(45.0, 0.0, 0.0, 300)
                     .addPos(0.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(ammo >= 0 ? "SHELL1" : "NULL", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 0))
               .addBus(ammo >= 1 ? "SHELL2" : "NULL", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 0))
               .addBus(ammo >= 2 ? "SHELL3" : "NULL", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 0))
               .addBus(ammo >= 3 ? "SHELL4" : "NULL", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 0))
               .addBus(ammo < 0 ? "SHELL1" : "NULL", new BusAnimationSequence().addPos(2.0, -8.0, -2.0, 0))
               .addBus(ammo < 1 ? "SHELL2" : "NULL", new BusAnimationSequence().addPos(2.0, -8.0, -2.0, 0))
               .addBus(ammo < 2 ? "SHELL3" : "NULL", new BusAnimationSequence().addPos(2.0, -8.0, -2.0, 0))
               .addBus(ammo < 3 ? "SHELL4" : "NULL", new BusAnimationSequence().addPos(2.0, -8.0, -2.0, 0));
         case ALT_CYCLE:
         default:
            return null;
         case RELOAD_END:
            return new BusAnimation()
               .addBus("LATCH", new BusAnimationSequence().addPos(15.0, 0.0, 0.0, 0).addPos(15.0, 0.0, 0.0, 250).addPos(0.0, 0.0, 0.0, 50))
               .addBus("BREAK", new BusAnimationSequence().addPos(60.0, 0.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_UP))
               .addBus(ammo >= 0 ? "SHELL1" : "NULL", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 0))
               .addBus(ammo >= 1 ? "SHELL2" : "NULL", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 0))
               .addBus(ammo >= 2 ? "SHELL3" : "NULL", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 0))
               .addBus(ammo >= 3 ? "SHELL4" : "NULL", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 0))
               .addBus(ammo < 0 ? "SHELL1" : "NULL", new BusAnimationSequence().addPos(2.0, -8.0, -2.0, 0))
               .addBus(ammo < 1 ? "SHELL2" : "NULL", new BusAnimationSequence().addPos(2.0, -8.0, -2.0, 0))
               .addBus(ammo < 2 ? "SHELL3" : "NULL", new BusAnimationSequence().addPos(2.0, -8.0, -2.0, 0))
               .addBus(ammo < 3 ? "SHELL4" : "NULL", new BusAnimationSequence().addPos(2.0, -8.0, -2.0, 0));
      }
   };
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_SPAS_ANIMS = (stack, type) -> {
      switch (type) {
         case EQUIP:
            return new BusAnimation()
               .addBus("EQUIP", new BusAnimationSequence().addPos(-60.0, 0.0, 0.0, 0).addPos(0.0, 0.0, -3.0, 500, BusAnimationKeyframe.IType.SIN_DOWN));
         case CYCLE:
            return ResourceManager.spas_12_anim.get("Fire");
         case CYCLE_DRY:
            return ResourceManager.spas_12_anim.get("FireDry");
         case RELOAD:
            boolean empty = ((ItemGunBaseNT)stack.getItem()).getConfig(stack, 0).getReceivers(stack)[0]
                  .getMagazine(stack)
                  .getAmount(stack, MainRegistry.proxy.me().inventory)
               <= 0;
            return ResourceManager.spas_12_anim.get(empty ? "ReloadEmptyStart" : "ReloadStart");
         case INSPECT:
            return ResourceManager.spas_12_anim.get("Inspect");
         case JAMMED:
            return ResourceManager.spas_12_anim.get("Jammed");
         case ALT_CYCLE:
            return ResourceManager.spas_12_anim.get("FireAlt");
         case RELOAD_CYCLE:
            return ResourceManager.spas_12_anim.get("Reload");
         case RELOAD_END:
            return ResourceManager.spas_12_anim.get("ReloadEnd");
         default:
            return null;
      }
   };
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_SHREDDER_ANIMS = (stack, type) -> {
      switch (type) {
         case EQUIP:
            return new BusAnimation()
               .addBus("EQUIP", new BusAnimationSequence().addPos(60.0, 0.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_DOWN));
         case CYCLE:
            return new BusAnimation()
               .addBus(
                  "RECOIL",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, -1.0, 50, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus("CYCLE", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 150).addPos(0.0, 0.0, 18.0, 100));
         case CYCLE_DRY:
            return new BusAnimation().addBus("CYCLE", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 150).addPos(0.0, 0.0, 18.0, 100));
         case RELOAD:
            return new BusAnimation()
               .addBus(
                  "MAG",
                  new BusAnimationSequence()
                     .addPos(0.0, -8.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, -8.0, 0.0, 1000)
                     .addPos(0.0, 0.0, 0.0, 300)
               )
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 750)
                     .addPos(-25.0, 0.0, 0.0, 300, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(-25.0, 0.0, 0.0, 500)
                     .addPos(-27.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(-25.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(-25.0, 0.0, 0.0, 150)
                     .addPos(0.0, 0.0, 0.0, 300, BusAnimationKeyframe.IType.SIN_FULL)
               );
         case INSPECT:
            return new BusAnimation()
               .addBus(
                  "MAG",
                  new BusAnimationSequence()
                     .addPos(0.0, -1.0, 0.0, 150)
                     .addPos(6.0, -1.0, 0.0, 150)
                     .addPos(6.0, 12.0, 0.0, 350, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(6.0, -2.0, 0.0, 350, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(6.0, -1.0, 0.0, 50)
                     .addPos(6.0, -1.0, 0.0, 100)
                     .addPos(0.0, -1.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus("SPEEN", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 300).addPos(360.0, 0.0, 0.0, 700))
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 1450)
                     .addPos(-2.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
               );
         case JAMMED:
            return new BusAnimation()
               .addBus(
                  "MAG",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(0.0, -2.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, 0.0, 0.0, 100)
               )
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 750)
                     .addPos(-2.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
               );
         default:
            return null;
      }
   };
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_SEXY_ANIMS = (stack, type) -> {
      switch (type) {
         case EQUIP:
            return new BusAnimation()
               .addBus("EQUIP", new BusAnimationSequence().addPos(45.0, 0.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 1000, BusAnimationKeyframe.IType.SIN_DOWN));
         case CYCLE:
            int amount = ((ItemGunBaseNT)stack.getItem()).getConfig(stack, 0).getReceivers(stack)[0].getMagazine(stack).getAmount(stack, null);
            return new BusAnimation()
               .addBus(
                  "RECOIL",
                  new BusAnimationSequence()
                     .hold(50)
                     .addPos(0.0, 0.0, -0.25, 50, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus("BARREL", new BusAnimationSequence().addPos(0.0, 0.0, -1.0, 50, BusAnimationKeyframe.IType.SIN_DOWN).addPos(0.0, 0.0, 0.0, 150))
               .addBus("CYCLE", new BusAnimationSequence().addPos(1.0, 0.0, 0.0, 150))
               .addBus(
                  "HOOD",
                  new BusAnimationSequence()
                     .hold(50)
                     .addPos(3.0, 0.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus("SHELLS", new BusAnimationSequence().setPos(amount - 1, 0.0, 0.0));
         case CYCLE_DRY:
            return new BusAnimation().addBus("CYCLE", new BusAnimationSequence().addPos(0.0, 0.0, 18.0, 50));
         case RELOAD:
            return new BusAnimation()
               .addBus(
                  "LOWER",
                  new BusAnimationSequence()
                     .addPos(15.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(2750)
                     .addPos(12.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(15.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(1050)
                     .addPos(18.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(15.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(300)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus("LEVER", new BusAnimationSequence().addPos(0.0, 0.0, 1.0, 150).hold(4700).addPos(0.0, 0.0, 0.0, 150))
               .addBus(
                  "HOOD",
                  new BusAnimationSequence()
                     .hold(250)
                     .addPos(60.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(3250)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "BELT",
                  new BusAnimationSequence()
                     .setPos(1.0, 0.0, 0.0)
                     .hold(750)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_UP)
                     .hold(2000)
                     .addPos(1.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "MAG",
                  new BusAnimationSequence()
                     .hold(1500)
                     .addPos(0.0, -1.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(2.0, -1.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(7.0, 1.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(15.0, 2.0, 0.0, 250)
                     .setPos(0.0, -2.0, 0.0)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus("MAGROT", new BusAnimationSequence().hold(2250).addPos(0.0, 0.0, -180.0, 500, BusAnimationKeyframe.IType.SIN_FULL).setPos(0.0, 0.0, 0.0));
         case INSPECT:
            return new BusAnimation()
               .addBus(
                  "BOTTLE",
                  new BusAnimationSequence()
                     .setPos(8.0, -8.0, -2.0)
                     .addPos(6.0, -4.0, -2.0, 500, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(3.0, -3.0, -5.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(3.0, -2.0, -5.0, 1000)
                     .addPos(4.0, -6.0, -2.0, 750, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(6.0, -8.0, -2.0, 500, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "SIP",
                  new BusAnimationSequence()
                     .setPos(25.0, 0.0, 0.0)
                     .hold(500)
                     .addPos(-90.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(-110.0, 0.0, 0.0, 1000)
                     .addPos(25.0, 0.0, 0.0, 750, BusAnimationKeyframe.IType.SIN_FULL)
               );
         default:
            return null;
      }
   };

   public static BulletConfig makeShredderConfig(BulletConfig original, BulletConfig submunition) {
      BulletConfig cfg = new BulletConfig()
         .setBeam()
         .setRenderRotations(false)
         .setLife(5)
         .setDamage(original.damageMult * original.projectilesMax)
         .setupDamageClass(DamageResistanceHandler.DamageClass.LASER);
      cfg.setItem(original.ammo);
      cfg.setCasing(original.casing);
      cfg.setOnBeamImpact(
         (beam, mop) -> {
            int projectiles = submunition.projectilesMin;
            if (submunition.projectilesMax > submunition.projectilesMin) {
               projectiles += beam.worldObj.rand.nextInt(submunition.projectilesMax - submunition.projectilesMin + 1);
            }

            if (mop.typeOfHit == MovingObjectType.BLOCK) {
               ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
               mop.hitVec.xCoord = mop.hitVec.xCoord + dir.offsetX * 0.1;
               mop.hitVec.yCoord = mop.hitVec.yCoord + dir.offsetY * 0.1;
               mop.hitVec.zCoord = mop.hitVec.zCoord + dir.offsetZ * 0.1;
               spawnPulse(beam.worldObj, mop, beam.rotationYaw, beam.rotationPitch);
               List<Entity> blast = beam.worldObj
                  .getEntitiesWithinAABBExcludingEntity(
                     beam,
                     AxisAlignedBB.getBoundingBox(
                           mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord, mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord
                        )
                        .expand(0.75, 0.75, 0.75)
                  );
               DamageSource source = BulletConfig.getDamage(beam, beam.getThrower(), DamageResistanceHandler.DamageClass.LASER);

               for (Entity e : blast) {
                  if (e.isEntityAlive()) {
                     if (e instanceof EntityLivingBase) {
                        EntityDamageUtil.attackEntityFromNT((EntityLivingBase)e, source, beam.damage, true, false, 0.0, 0.0F, 0.0F);
                        if (!e.isEntityAlive()) {
                           ConfettiUtil.decideConfetti((EntityLivingBase)e, source);
                        }
                     } else {
                        e.attackEntityFrom(source, beam.damage);
                     }
                  }
               }

               for (int i = 0; i < projectiles; i++) {
                  EntityBulletBaseMK4 bullet = new EntityBulletBaseMK4(
                     beam.worldObj,
                     beam.thrower,
                     submunition,
                     beam.damage * submunition.damageMult,
                     0.2F,
                     mop.hitVec.xCoord,
                     mop.hitVec.yCoord,
                     mop.hitVec.zCoord,
                     dir.offsetX,
                     dir.offsetY,
                     dir.offsetZ
                  );
                  bullet.worldObj.spawnEntityInWorld(bullet);
               }
            }

            if (mop.typeOfHit == MovingObjectType.ENTITY) {
               spawnPulse(beam.worldObj, mop, beam.rotationYaw, beam.rotationPitch);

               for (int i = 0; i < projectiles; i++) {
                  Vec3NT vec = new Vec3NT(beam.worldObj.rand.nextGaussian(), beam.worldObj.rand.nextGaussian(), beam.worldObj.rand.nextGaussian())
                     .normalizeSelf();
                  EntityBulletBaseMK4 bullet = new EntityBulletBaseMK4(
                     beam.worldObj,
                     beam.thrower,
                     submunition,
                     beam.damage * submunition.damageMult,
                     0.2F,
                     mop.hitVec.xCoord,
                     mop.hitVec.yCoord,
                     mop.hitVec.zCoord,
                     vec.xCoord,
                     vec.yCoord,
                     vec.zCoord
                  );
                  bullet.worldObj.spawnEntityInWorld(bullet);
               }
            }
         }
      );
      return cfg;
   }

   public static BulletConfig makeShredderSubmunition(BulletConfig original) {
      BulletConfig cfg = original.clone();
      cfg.setRicochetAngle(90.0F)
         .setRicochetCount(3)
         .setVel(0.5F)
         .setLife(50)
         .setupDamageClass(DamageResistanceHandler.DamageClass.PLASMA)
         .setOnRicochet(LAMBDA_SHREDDER_RICOCHET);
      return cfg;
   }

   public static void spawnPulse(World world, MovingObjectPosition mop, float yaw, float pitch) {
      double x = mop.hitVec.xCoord;
      double y = mop.hitVec.yCoord;
      double z = mop.hitVec.zCoord;
      if (mop.typeOfHit == MovingObjectType.BLOCK) {
         if (mop.sideHit == ForgeDirection.UP.ordinal()) {
            yaw = 0.0F;
            pitch = 0.0F;
         }

         if (mop.sideHit == ForgeDirection.DOWN.ordinal()) {
            yaw = 0.0F;
            pitch = 0.0F;
         }

         if (mop.sideHit == ForgeDirection.NORTH.ordinal()) {
            yaw = 0.0F;
            pitch = 90.0F;
         }

         if (mop.sideHit == ForgeDirection.SOUTH.ordinal()) {
            yaw = 180.0F;
            pitch = 90.0F;
         }

         if (mop.sideHit == ForgeDirection.EAST.ordinal()) {
            yaw = 90.0F;
            pitch = 90.0F;
         }

         if (mop.sideHit == ForgeDirection.WEST.ordinal()) {
            yaw = 270.0F;
            pitch = 90.0F;
         }

         ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
         x += dir.offsetX * 0.05;
         y += dir.offsetY * 0.05;
         z += dir.offsetZ * 0.05;
      }

      NBTTagCompound data = new NBTTagCompound();
      data.setString("type", "plasmablast");
      data.setFloat("r", 0.5F);
      data.setFloat("g", 0.5F);
      data.setFloat("b", 1.0F);
      data.setFloat("pitch", pitch);
      data.setFloat("yaw", yaw);
      data.setFloat("scale", 0.75F);
      PacketDispatcher.wrapper.sendToAllAround(new AuxParticlePacketNT(data, x, y, z), new TargetPoint(world.provider.dimensionId, x, y, z, 100.0));
   }

   public static void initConfig() {
      ServerConfig.configMap.put("GUN_MARES_LEG_DAMAGE", GUN_MARES_LEG_DAMAGE);
      ServerConfig.configMap.put("GUN_MARES_LEG_AKIMBO_LEFT_DAMAGE", GUN_MARES_LEG_AKIMBO_LEFT_DAMAGE);
      ServerConfig.configMap.put("GUN_MARES_LEG_AKIMBO_RIGHT_DAMAGE", GUN_MARES_LEG_AKIMBO_RIGHT_DAMAGE);
      ServerConfig.configMap.put("GUN_BROKEN_DAMAGE", GUN_BROKEN_DAMAGE);
      ServerConfig.configMap.put("GUN_LIBERATOR_DAMAGE", GUN_LIBERATOR_DAMAGE);
      ServerConfig.configMap.put("GUN_SPAS_DAMAGE", GUN_SPAS_DAMAGE);
      ServerConfig.configMap.put("GUN_AUTOSHOTGUN_DAMAGE", GUN_AUTOSHOTGUN_DAMAGE);
      ServerConfig.configMap.put("GUN_SHREDDER_DAMAGE", GUN_SHREDDER_DAMAGE);
      ServerConfig.configMap.put("GUN_SEXY_DAMAGE", GUN_SEXY_DAMAGE);
   }

   public static void init() {
      float buckshotSpread = 0.035F;
      float magnumSpread = 0.015F;
      g12_bp = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.G12_BP)
         .setCasing(ItemEnums.EnumCasingType.SHOTSHELL, 12)
         .setBlackPowder(true)
         .setProjectiles(8)
         .setDamage(0.09375F)
         .setSpread(buckshotSpread)
         .setRicochetAngle(15.0F)
         .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN).setColor(15450974, 15450974).setScale(0.75F).register("12GA_BP"));
      g12_bp_magnum = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.G12_BP_MAGNUM)
         .setCasing(ItemEnums.EnumCasingType.SHOTSHELL, 12)
         .setBlackPowder(true)
         .setProjectiles(4)
         .setDamage(0.1875F)
         .setSpread(buckshotSpread)
         .setRicochetAngle(25.0F)
         .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN).setColor(15450974, 15450974).setScale(0.75F).register("12GA_BP_MAGNUM"));
      g12_bp_slug = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.G12_BP_SLUG)
         .setCasing(ItemEnums.EnumCasingType.SHOTSHELL, 12)
         .setBlackPowder(true)
         .setDamage(0.75F)
         .setSpread(0.01F)
         .setRicochetAngle(5.0F)
         .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN).setColor(15450974, 15450974).setScale(0.75F).register("12GA_BP_SLUG"));
      g12 = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.G12)
         .setCasing(ItemEnums.EnumCasingType.BUCKSHOT, 6)
         .setProjectiles(8)
         .setDamage(0.125F)
         .setSpread(buckshotSpread)
         .setRicochetAngle(15.0F)
         .setThresholdNegation(2.0F)
         .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN).setColor(11873067, 15450974).setScale(0.75F).register("12GA"));
      g12_slug = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.G12_SLUG)
         .setCasing(ItemEnums.EnumCasingType.BUCKSHOT, 6)
         .setHeadshot(1.5F)
         .setSpread(0.0F)
         .setRicochetAngle(25.0F)
         .setThresholdNegation(4.0F)
         .setArmorPiercing(0.15F)
         .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN).setColor(3750201, 15450974).setScale(0.75F).register("12GA_SLUG"));
      g12_flechette = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.G12_FLECHETTE)
         .setCasing(ItemEnums.EnumCasingType.BUCKSHOT, 6)
         .setProjectiles(8)
         .setDamage(0.125F)
         .setThresholdNegation(5.0F)
         .setArmorPiercing(0.2F)
         .setSpread(0.025F)
         .setRicochetAngle(5.0F)
         .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN).setColor(3965168, 15450974).setScale(0.75F).register("12GA_FLECHETTE"));
      g12_magnum = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.G12_MAGNUM)
         .setCasing(ItemEnums.EnumCasingType.BUCKSHOT_ADVANCED, 6)
         .setProjectiles(4)
         .setDamage(0.5F)
         .setSpread(magnumSpread)
         .setRicochetAngle(15.0F)
         .setThresholdNegation(4.0F)
         .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN).setColor(2589696, 7697781).setScale(0.75F).register("12GA_MAGNUM"));
      g12_explosive = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.G12_EXPLOSIVE)
         .setCasing(ItemEnums.EnumCasingType.BUCKSHOT_ADVANCED, 6)
         .setDamage(2.5F)
         .setOnImpact(LAMBDA_STANDARD_EXPLODE)
         .setSpread(0.0F)
         .setRicochetAngle(15.0F)
         .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN).setColor(14303527, 7697781).setScale(0.75F).register("12GA_EXPLOSIVE"));
      g12_phosphorus = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.G12_PHOSPHORUS)
         .setCasing(ItemEnums.EnumCasingType.BUCKSHOT_ADVANCED, 6)
         .setProjectiles(8)
         .setDamage(0.125F)
         .setSpread(magnumSpread)
         .setRicochetAngle(15.0F)
         .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN).setColor(9502721, 7697781).setScale(0.75F).register("12GA_PHOSPHORUS"))
         .setOnImpact((bullet, mop) -> {
            if (mop.entityHit != null && mop.entityHit instanceof EntityLivingBase) {
               HbmLivingProps data = HbmLivingProps.getData((EntityLivingBase)mop.entityHit);
               if (data.phosphorus < 300) {
                  data.phosphorus = 300;
               }
            }
         });
      g12_equestrian_bj = new BulletConfig()
         .setItem(GunFactory.EnumAmmoSecret.G12_EQUESTRIAN)
         .setDamage(0.0F)
         .setOnImpact(LAMBDA_BOAT)
         .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN).setColor(11873067, 9796512).setScale(0.75F).register("12gaEquestrianBJ"));
      g12_equestrian_tkr = new BulletConfig()
         .setItem(GunFactory.EnumAmmoSecret.G12_EQUESTRIAN)
         .setDamage(0.0F)
         .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN).setColor(11873067, 9796512).setScale(0.75F).register("12gaEquestrianTKR"));
      BulletConfig[] all = new BulletConfig[]{g12_bp, g12_bp_magnum, g12_bp_slug, g12, g12_slug, g12_flechette, g12_magnum, g12_explosive, g12_phosphorus};
      g12_sub = makeShredderSubmunition(g12);
      g12_sub_slug = makeShredderSubmunition(g12_slug);
      g12_sub_flechette = makeShredderSubmunition(g12_flechette);
      g12_sub_magnum = makeShredderSubmunition(g12_magnum);
      g12_sub_explosive = makeShredderSubmunition(g12_explosive);
      g12_sub_phosphorus = makeShredderSubmunition(g12_phosphorus);
      g12_shredder = makeShredderConfig(g12, g12_sub);
      g12_shredder_slug = makeShredderConfig(g12_slug, g12_sub_slug);
      g12_shredder_flechette = makeShredderConfig(g12_flechette, g12_sub_flechette);
      g12_shredder_magnum = makeShredderConfig(g12_magnum, g12_sub_magnum);
      g12_shredder_explosive = makeShredderConfig(g12_explosive, g12_sub_explosive);
      g12_shredder_phosphorus = makeShredderConfig(g12_phosphorus, g12_sub_phosphorus);
      ModItems.gun_maresleg = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.A_SIDE,
            new GunConfig()
               .dura(600.0F)
               .draw(10)
               .inspect(39)
               .reloadSequential(true)
               .crosshair(Crosshair.L_CIRCLE)
               .smoke(Lego.LAMBDA_STANDARD_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_MARES_LEG_DAMAGE)
                     .delay(20)
                     .reload(22, 10, 13, 0)
                     .jam(24)
                     .sound("hbm:weapon.fire.shotgun", 1.0F, 1.0F)
                     .mag(new MagazineSingleReload(0, 6).addConfigs(all))
                     .offset(0.75, -0.0625, -0.1875)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_MARESLEG)
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_MARESLEG_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_MARESLEG)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.G12, 12)
         .setNameMutator(LAMBDA_NAME_MARESLEG)
         .setUnlocalizedName("gun_maresleg");
      ModItems.gun_maresleg_akimbo = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.B_SIDE,
            new GunConfig()
               .dura(600.0F)
               .draw(5)
               .inspect(39)
               .reloadSequential(true)
               .crosshair(Crosshair.L_CIRCLE)
               .smoke(Lego.LAMBDA_STANDARD_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_MARES_LEG_AKIMBO_LEFT_DAMAGE)
                     .spreadHipfire(0.0F)
                     .spreadAmmo(1.35F)
                     .delay(20)
                     .reload(22, 10, 13, 0)
                     .jam(24)
                     .sound("hbm:weapon.fire.shotgun", 1.0F, 1.0F)
                     .mag(new MagazineSingleReload(0, 6).addConfigs(all))
                     .offset(0.75, -0.0625, 0.1875)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_MARESLEG)
               )
               .pp(Lego.LAMBDA_STANDARD_CLICK_PRIMARY)
               .pr(Lego.LAMBDA_STANDARD_RELOAD)
               .decider(GunStateDecider.LAMBDA_STANDARD_DECIDER)
               .anim(LAMBDA_MARESLEG_SHORT_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_MARESLEG_AKIMBO),
            new GunConfig()
               .dura(600.0F)
               .draw(5)
               .inspect(39)
               .reloadSequential(true)
               .crosshair(Crosshair.L_CIRCLE)
               .smoke(Lego.LAMBDA_STANDARD_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_MARES_LEG_AKIMBO_RIGHT_DAMAGE)
                     .spreadHipfire(0.0F)
                     .spreadAmmo(1.35F)
                     .delay(20)
                     .reload(22, 10, 13, 0)
                     .jam(24)
                     .sound("hbm:weapon.fire.shotgun", 1.0F, 1.0F)
                     .mag(new MagazineSingleReload(1, 6).addConfigs(all))
                     .offset(0.75, -0.0625, -0.1875)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_MARESLEG)
               )
               .ps(Lego.LAMBDA_STANDARD_CLICK_PRIMARY)
               .pr(Lego.LAMBDA_STANDARD_RELOAD)
               .decider(GunStateDecider.LAMBDA_STANDARD_DECIDER)
               .anim(LAMBDA_MARESLEG_SHORT_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_MARESLEG_AKIMBO)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.G12, 24)
         .setUnlocalizedName("gun_maresleg_akimbo");
      ModItems.gun_maresleg_broken = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.LEGENDARY,
            new GunConfig()
               .dura(0.0F)
               .draw(5)
               .inspect(39)
               .reloadSequential(true)
               .crosshair(Crosshair.L_CIRCLE)
               .smoke(Lego.LAMBDA_STANDARD_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_BROKEN_DAMAGE)
                     .spreadAmmo(1.15F)
                     .delay(20)
                     .reload(22, 10, 13, 0)
                     .jam(24)
                     .sound("hbm:weapon.fire.shotgun", 1.0F, 1.0F)
                     .mag(
                        new MagazineSingleReload(0, 6)
                           .addConfigs(
                              new BulletConfig[]{
                                 g12_equestrian_tkr,
                                 g12_bp,
                                 g12_bp_magnum,
                                 g12_bp_slug,
                                 g12,
                                 g12_slug,
                                 g12_flechette,
                                 g12_magnum,
                                 g12_explosive,
                                 g12_phosphorus
                              }
                           )
                     )
                     .offset(0.75, -0.0625, -0.1875)
                     .canFire(Lego.LAMBDA_STANDARD_CAN_FIRE)
                     .fire(Lego.LAMBDA_NOWEAR_FIRE)
                     .recoil(LAMBDA_RECOIL_MARESLEG)
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_MARESLEG_SHORT_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_MARESLEG_SHORT)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.G12_MAGNUM, 24)
         .setUnlocalizedName("gun_maresleg_broken");
      ModItems.gun_liberator = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.A_SIDE,
            new GunConfig()
               .dura(200.0F)
               .draw(20)
               .inspect(21)
               .reloadSequential(true)
               .crosshair(Crosshair.L_CIRCLE)
               .smoke(Lego.LAMBDA_STANDARD_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_LIBERATOR_DAMAGE)
                     .delay(20)
                     .rounds(4)
                     .reload(25, 15, 7, 0)
                     .jam(45)
                     .sound("hbm:weapon.fire.shotgunAlt", 1.0F, 1.0F)
                     .mag(new MagazineSingleReload(0, 4).addConfigs(all))
                     .offset(0.75, -0.0625, -0.1875)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_LIBERATOR)
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_LIBERATOR_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_LIBERATOR)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.G12, 12)
         .setUnlocalizedName("gun_liberator");
      ModItems.gun_spas12 = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.A_SIDE,
            new GunConfig()
               .dura(600.0F)
               .draw(20)
               .inspect(39)
               .reloadSequential(true)
               .reloadChangeType(true)
               .crosshair(Crosshair.L_CIRCLE)
               .smoke(Lego.LAMBDA_STANDARD_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_SPAS_DAMAGE)
                     .spreadHipfire(0.0F)
                     .delay(20)
                     .reload(5, 10, 10, 10, 0)
                     .jam(36)
                     .sound("hbm:weapon.shotgunShoot", 1.0F, 1.0F)
                     .mag(new MagazineSingleReload(0, 8).addConfigs(all))
                     .offset(0.75, -0.0625, -0.1875)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_MARESLEG)
               )
               .setupStandardConfiguration()
               .ps(LAMBDA_SPAS_SECONDARY)
               .pt(null)
               .anim(LAMBDA_SPAS_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_SPAS)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.G12, 16)
         .setUnlocalizedName("gun_spas12");
      ModItems.gun_autoshotgun = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.A_SIDE,
            new GunConfig()
               .dura(2000.0F)
               .draw(10)
               .inspect(33)
               .reloadSequential(true)
               .crosshair(Crosshair.L_CIRCLE)
               .smoke(Lego.LAMBDA_STANDARD_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_AUTOSHOTGUN_DAMAGE)
                     .delay(10)
                     .auto(true)
                     .autoAfterDry(true)
                     .dryfireAfterAuto(true)
                     .reload(44)
                     .jam(19)
                     .sound("hbm:weapon.fire.shotgunAuto", 1.0F, 1.0F)
                     .mag(new MagazineFullReload(0, 20).addConfigs(all))
                     .offset(0.75, -0.125, -0.25)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_AUTOSHOTGUN)
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_SHREDDER_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_SHREDDER)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.G12, 20)
         .setUnlocalizedName("gun_autoshotgun");
      ModItems.gun_autoshotgun_shredder = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.B_SIDE,
            new GunConfig()
               .dura(2000.0F)
               .draw(10)
               .inspect(33)
               .reloadSequential(true)
               .crosshair(Crosshair.L_CIRCLE)
               .smoke(Lego.LAMBDA_STANDARD_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_SHREDDER_DAMAGE)
                     .delay(10)
                     .auto(true)
                     .autoAfterDry(true)
                     .dryfireAfterAuto(true)
                     .reload(44)
                     .jam(19)
                     .sound("hbm:weapon.fire.shotgunAuto", 1.0F, 1.0F)
                     .mag(
                        new MagazineBelt()
                           .addConfigs(
                              g12_shredder, g12_shredder_slug, g12_shredder_flechette, g12_shredder_magnum, g12_shredder_explosive, g12_shredder_phosphorus
                           )
                     )
                     .offset(0.75, -0.125, -0.25)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_AUTOSHOTGUN)
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_SHREDDER_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_SHREDDER)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.G12, 20)
         .setUnlocalizedName("gun_autoshotgun_shredder");
      ModItems.gun_autoshotgun_sexy = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.LEGENDARY,
            new GunConfig()
               .dura(5000.0F)
               .draw(20)
               .inspect(65)
               .reloadSequential(true)
               .inspectCancel(false)
               .crosshair(Crosshair.L_CIRCLE)
               .hideCrosshair(false)
               .smoke(Lego.LAMBDA_STANDARD_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_SEXY_DAMAGE)
                     .delay(4)
                     .auto(true)
                     .dryfireAfterAuto(true)
                     .reload(110)
                     .jam(19)
                     .sound("hbm:weapon.fire.shotgunAuto", 1.0F, 1.0F)
                     .mag(
                        new MagazineFullReload(0, 100)
                           .addConfigs(
                              new BulletConfig[]{
                                 g12_equestrian_bj, g12_bp, g12_bp_magnum, g12_bp_slug, g12, g12_slug, g12_flechette, g12_magnum, g12_explosive, g12_phosphorus
                              }
                           )
                     )
                     .offset(0.75, -0.125, -0.25)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_SEXY)
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_SEXY_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_SHREDDER_SEXY)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.G12_MAGNUM, 50)
         .setUnlocalizedName("gun_autoshotgun_sexy");
   }
}
