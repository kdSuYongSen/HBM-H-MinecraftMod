package com.hbm.items.weapon.sedna.factory;

import com.hbm.config.RunningConfig;
import com.hbm.config.ServerConfig;
import com.hbm.entity.effect.EntityFireLingering;
import com.hbm.entity.projectile.EntityBulletBeamBase;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.EntityProcessorCrossSmooth;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.extprop.HbmLivingProps;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.Crosshair;
import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.Receiver;
import com.hbm.items.weapon.sedna.mags.MagazineBelt;
import com.hbm.items.weapon.sedna.mags.MagazineFullReload;
import com.hbm.main.MainRegistry;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.render.anim.AnimationEnums;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationKeyframe;
import com.hbm.render.anim.BusAnimationSequence;
import com.hbm.util.DamageResistanceHandler;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class XFactoryEnergy {
   public static final ResourceLocation scope_luna = new ResourceLocation("hbm", "textures/misc/scope_amat.png");
   public static RunningConfig.ConfigWrapper<Float> GUN_TESLA_CANNON_DAMAGE = new RunningConfig.ConfigWrapper<>(35.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_LASER_PISTOL_DAMAGE = new RunningConfig.ConfigWrapper<>(25.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_PEW_PEW_DAMAGE = new RunningConfig.ConfigWrapper<>(30.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_MORNING_GLORY_DAMAGE = new RunningConfig.ConfigWrapper<>(30.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_LASER_RIFLE_DAMAGE = new RunningConfig.ConfigWrapper<>(50.0F);
   public static BulletConfig energy_tesla;
   public static BulletConfig energy_tesla_overcharge;
   public static BulletConfig energy_tesla_ir;
   public static BulletConfig energy_tesla_ir_sub;
   public static BulletConfig energy_las;
   public static BulletConfig energy_las_overcharge;
   public static BulletConfig energy_las_ir;
   public static BulletConfig energy_emerald;
   public static BulletConfig energy_emerald_overcharge;
   public static BulletConfig energy_emerald_ir;
   public static BiConsumer<EntityBulletBeamBase, MovingObjectPosition> LAMBDA_LIGHTNING_HIT = (beam, mop) -> {
      if (mop.typeOfHit == MovingObjectType.BLOCK) {
         ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
         mop.hitVec.xCoord = mop.hitVec.xCoord + dir.offsetX * 0.5;
         mop.hitVec.yCoord = mop.hitVec.yCoord + dir.offsetY * 0.5;
         mop.hitVec.zCoord = mop.hitVec.zCoord + dir.offsetZ * 0.5;
      }

      ExplosionVNT vnt = new ExplosionVNT(beam.worldObj, mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord, 2.0F, beam.getThrower());
      vnt.setEntityProcessor(new EntityProcessorCrossSmooth(1.0, beam.damage).setDamageClass(beam.config.dmgClass));
      vnt.setPlayerProcessor(new PlayerProcessorStandard());
      vnt.explode();
      beam.worldObj
         .playSoundEffect(mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord, "hbm:entity.ufoBlast", 5.0F, 0.9F + beam.worldObj.rand.nextFloat() * 0.2F);
      beam.worldObj.playSoundEffect(mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord, "fireworks.blast", 5.0F, 0.5F);
      float yaw = beam.worldObj.rand.nextFloat() * 180.0F;

      for (int i = 0; i < 3; i++) {
         NBTTagCompound data = new NBTTagCompound();
         data.setString("type", "plasmablast");
         data.setFloat("r", 0.5F);
         data.setFloat("g", 0.5F);
         data.setFloat("b", 1.0F);
         data.setFloat("pitch", -60.0F + 60.0F * i);
         data.setFloat("yaw", yaw);
         data.setFloat("scale", 2.0F);
         PacketThreading.createAllAroundThreadedPacket(
            new AuxParticlePacketNT(data, mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord),
            new TargetPoint(beam.worldObj.provider.dimensionId, mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord, 100.0)
         );
      }

      if (mop.typeOfHit == MovingObjectType.ENTITY && mop.entityHit instanceof EntityLivingBase) {
         ((EntityLivingBase)mop.entityHit).addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 60, 9));
         ((EntityLivingBase)mop.entityHit).addPotionEffect(new PotionEffect(Potion.digSlowdown.id, 60, 9));
      }
   };
   public static BiConsumer<EntityBulletBeamBase, MovingObjectPosition> LAMBDA_LIGHTNING_SPLIT = (beam, mop) -> {
      LAMBDA_LIGHTNING_HIT.accept(beam, mop);
      if (mop.typeOfHit == MovingObjectType.ENTITY) {
         double range = 20.0;
         List<EntityLivingBase> potentialTargets = beam.worldObj
            .getEntitiesWithinAABB(
               EntityLivingBase.class,
               AxisAlignedBB.getBoundingBox(mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord, mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord)
                  .expand(range, range, range)
            );
         Collections.shuffle(potentialTargets);

         for (EntityLivingBase target : potentialTargets) {
            if (target != beam.thrower && target != mop.entityHit) {
               Vec3 delta = Vec3.createVectorHelper(
                  target.posX - mop.hitVec.xCoord, target.posY + target.height / 2.0F - mop.hitVec.yCoord, target.posZ - mop.hitVec.zCoord
               );
               if (!(delta.lengthVector() > 20.0)) {
                  EntityBulletBeamBase sub = new EntityBulletBeamBase(beam.thrower, energy_tesla_ir_sub, beam.damage);
                  sub.setPosition(mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord);
                  sub.setRotationsFromVector(delta);
                  sub.performHitscanExternal(delta.lengthVector());
                  beam.worldObj.spawnEntityInWorld(sub);
               }
            }
         }
      }
   };
   public static BiConsumer<EntityBulletBeamBase, MovingObjectPosition> LAMBDA_IR_HIT = (beam, mop) -> {
      BulletConfig.LAMBDA_STANDARD_BEAM_HIT.accept(beam, mop);
      if (mop.typeOfHit == MovingObjectType.ENTITY && mop.entityHit instanceof EntityLivingBase) {
         EntityLivingBase living = (EntityLivingBase)mop.entityHit;
         HbmLivingProps props = HbmLivingProps.getData(living);
         if (props.fire < 100) {
            props.fire = 100;
         }
      }

      if (mop.typeOfHit == MovingObjectType.BLOCK) {
         World world = beam.worldObj;
         Block b = world.getBlock(mop.blockX, mop.blockY, mop.blockZ);
         ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
         if (b.isFlammable(world, mop.blockX, mop.blockY, mop.blockZ, dir.getOpposite())
            && world.getBlock(mop.blockX + dir.offsetX, mop.blockY + dir.offsetY, mop.blockZ + dir.offsetZ)
               .isAir(world, mop.blockX + dir.offsetX, mop.blockY + dir.offsetY, mop.blockZ + dir.offsetZ)) {
            world.setBlock(mop.blockX + dir.offsetX, mop.blockY + dir.offsetY, mop.blockZ + dir.offsetZ, Blocks.fire);
            return;
         }

         EntityFireLingering fire = new EntityFireLingering(beam.worldObj).setArea(2.0F, 1.0F).setDuration(100).setType(EntityFireLingering.TYPE_DIESEL);
         fire.setPosition(mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord);
         beam.worldObj.spawnEntityInWorld(fire);
      }
   };
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_RECOIL_ENERGY = (stack, ctx) -> {};
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_TESLA_ANIMS = (stack, type) -> {
      int amount = ((ItemGunBaseNT)stack.getItem()).getConfig(stack, 0).getReceivers(stack)[0]
         .getMagazine(stack)
         .getAmount(stack, MainRegistry.proxy.me().inventory);
      switch (type) {
         case EQUIP:
            return new BusAnimation()
               .addBus("EQUIP", new BusAnimationSequence().addPos(60.0, 0.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 1000, BusAnimationKeyframe.IType.SIN_DOWN));
         case CYCLE:
            return new BusAnimation()
               .addBus(
                  "RECOIL",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, ItemGunBaseNT.getIsAiming(stack) ? -0.5 : -1.0, 100, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus("CYCLE", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 150).addPos(0.0, 0.0, 22.5, 350))
               .addBus("COUNT", new BusAnimationSequence().addPos(amount, 0.0, 0.0, 0));
         case RELOAD:
         case JAMMED:
         default:
            return null;
         case INSPECT:
            return new BusAnimation()
               .addBus(
                  "YOMI",
                  new BusAnimationSequence()
                     .addPos(8.0, -4.0, 0.0, 0)
                     .addPos(4.0, -1.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(4.0, -1.0, 0.0, 1000)
                     .addPos(6.0, -6.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "SQUEEZE",
                  new BusAnimationSequence().addPos(1.0, 1.0, 1.0, 0).addPos(1.0, 1.0, 1.0, 750).addPos(1.0, 1.0, 0.5, 125).addPos(1.0, 1.0, 1.0, 125)
               );
         case CYCLE_DRY:
            return new BusAnimation().addBus("CYCLE", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 150).addPos(0.0, 0.0, 22.5, 350));
      }
   };
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_LASER_PISTOL = (stack, type) -> {
      switch (type) {
         case EQUIP:
            return new BusAnimation()
               .addBus("EQUIP", new BusAnimationSequence().addPos(60.0, 0.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_DOWN));
         case CYCLE:
            return new BusAnimation()
               .addBus(
                  "RECOIL",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, -0.5, 50, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_FULL)
               );
         case RELOAD:
            return new BusAnimation()
               .addBus("LATCH", new BusAnimationSequence().addPos(0.0, -20.0, 0.0, 100).hold(1900).addPos(0.0, 0.0, 0.0, 100))
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .hold(100)
                     .addPos(-45.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(500)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "JOLT",
                  new BusAnimationSequence()
                     .hold(350)
                     .addPos(0.0, 0.0, 0.5, 100, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, -1.5, 100, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_FULL)
                     .holdUntil(2100)
                     .addPos(-0.0625, 0.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "BATTERY",
                  new BusAnimationSequence()
                     .hold(550)
                     .addPos(0.0, 0.0, 5.0, 250)
                     .hold(550)
                     .setPos(0.0, -2.0, -2.0)
                     .addPos(0.0, 0.0, -2.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_UP)
               );
         case JAMMED:
            return new BusAnimation()
               .addBus("LATCH", new BusAnimationSequence().hold(500).addPos(0.0, -20.0, 0.0, 100).hold(250).addPos(0.0, 0.0, 0.0, 100))
               .addBus(
                  "JOLT",
                  new BusAnimationSequence()
                     .hold(950)
                     .addPos(-0.0625, 0.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "EQUIP",
                  new BusAnimationSequence()
                     .hold(1500)
                     .addPos(7.5, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
               );
         case INSPECT:
            return new BusAnimation()
               .addBus(
                  "SWIRL",
                  new BusAnimationSequence()
                     .addPos(-720.0, 0.0, 0.0, 750, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(500)
                     .addPos(0.0, 0.0, 0.0, 750, BusAnimationKeyframe.IType.SIN_FULL)
               );
         default:
            return null;
      }
   };
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_LASRIFLE = (stack, type) -> {
      switch (type) {
         case EQUIP:
            return new BusAnimation()
               .addBus("EQUIP", new BusAnimationSequence().addPos(60.0, 0.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_DOWN));
         case CYCLE:
            return new BusAnimation()
               .addBus(
                  "RECOIL",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, -0.5, 50, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_FULL)
               );
         case RELOAD:
            return new BusAnimation()
               .addBus(
                  "LEVER",
                  new BusAnimationSequence()
                     .addPos(-90.0, 0.0, 0.0, 350, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(-90.0, 0.0, 0.0, 1500)
                     .addPos(0.0, 0.0, 0.0, 350, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "MAG",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 350)
                     .addPos(0.0, -5.0, 0.0, 350, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, -5.0, 0.0, 500)
                     .addPos(0.0, -0.25, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, -0.25, 0.0, 150)
                     .addPos(0.0, 0.0, 0.0, 350)
               )
               .addBus(
                  "EQUIP",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 1700)
                     .addPos(-2.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
               );
         case JAMMED:
            return new BusAnimation()
               .addBus(
                  "LEVER",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(-90.0, 0.0, 0.0, 350, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(-90.0, 0.0, 0.0, 600)
                     .addPos(0.0, 0.0, 0.0, 350, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "MAG",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(0.0, 0.0, 0.0, 350)
                     .addPos(0.0, -2.0, 0.0, 200, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, -0.25, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, -0.25, 0.0, 150)
                     .addPos(0.0, 0.0, 0.0, 350)
               )
               .addBus(
                  "EQUIP",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(0.0, 0.0, 0.0, 800)
                     .addPos(-2.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
               );
         case INSPECT:
            return new BusAnimation()
               .addBus(
                  "LEVER",
                  new BusAnimationSequence()
                     .addPos(-90.0, 0.0, 0.0, 350, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(-90.0, 0.0, 0.0, 600)
                     .addPos(0.0, 0.0, 0.0, 350, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "MAG",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 350)
                     .addPos(0.0, -2.0, 0.0, 200, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, -0.25, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, -0.25, 0.0, 150)
                     .addPos(0.0, 0.0, 0.0, 350)
               )
               .addBus(
                  "EQUIP",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 800)
                     .addPos(-2.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
               );
         default:
            return null;
      }
   };

   public static void initConfig() {
      ServerConfig.configMap.put("GUN_TESLA_CANNON_DAMAGE", GUN_TESLA_CANNON_DAMAGE);
      ServerConfig.configMap.put("GUN_LASER_PISTOL_DAMAGE", GUN_LASER_PISTOL_DAMAGE);
      ServerConfig.configMap.put("GUN_PEW_PEW_DAMAGE", GUN_PEW_PEW_DAMAGE);
      ServerConfig.configMap.put("GUN_MORNING_GLORY_DAMAGE", GUN_MORNING_GLORY_DAMAGE);
      ServerConfig.configMap.put("GUN_LASER_RIFLE_DAMAGE", GUN_LASER_RIFLE_DAMAGE);
   }

   public static void init() {
      energy_tesla = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.CAPACITOR)
         .setCasing(new ItemStack(ModItems.ingot_polymer, 2), 4)
         .setupDamageClass(DamageResistanceHandler.DamageClass.ELECTRIC)
         .setBeam()
         .setSpread(0.0F)
         .setLife(5)
         .setRenderRotations(false)
         .setDoesPenetrate(true)
         .setOnBeamImpact(LAMBDA_LIGHTNING_HIT);
      energy_tesla_overcharge = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.CAPACITOR_OVERCHARGE)
         .setCasing(new ItemStack(ModItems.ingot_polymer, 2), 4)
         .setupDamageClass(DamageResistanceHandler.DamageClass.ELECTRIC)
         .setBeam()
         .setSpread(0.0F)
         .setLife(5)
         .setRenderRotations(false)
         .setDoesPenetrate(true)
         .setDamage(1.5F)
         .setOnBeamImpact(LAMBDA_LIGHTNING_HIT);
      energy_tesla_ir = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.CAPACITOR_IR)
         .setCasing(new ItemStack(ModItems.ingot_polymer, 2), 4)
         .setupDamageClass(DamageResistanceHandler.DamageClass.ELECTRIC)
         .setBeam()
         .setSpread(0.0F)
         .setLife(5)
         .setRenderRotations(false)
         .setDamage(0.8F)
         .setOnBeamImpact(LAMBDA_LIGHTNING_SPLIT);
      energy_tesla_ir_sub = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.CAPACITOR_IR)
         .setupDamageClass(DamageResistanceHandler.DamageClass.ELECTRIC)
         .setBeam()
         .setSpread(0.0F)
         .setLife(3)
         .setWear(3.0F)
         .setRenderRotations(false)
         .setDoesPenetrate(true)
         .setDamage(0.5F)
         .setOnBeamImpact(BulletConfig.LAMBDA_STANDARD_BEAM_HIT);
      energy_las = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.CAPACITOR)
         .setCasing(new ItemStack(ModItems.ingot_polymer, 2), 4)
         .setupDamageClass(DamageResistanceHandler.DamageClass.LASER)
         .setBeam()
         .setSpread(0.0F)
         .setLife(5)
         .setRenderRotations(false)
         .setOnBeamImpact(BulletConfig.LAMBDA_STANDARD_BEAM_HIT);
      energy_las_overcharge = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.CAPACITOR_OVERCHARGE)
         .setCasing(new ItemStack(ModItems.ingot_polymer, 2), 4)
         .setupDamageClass(DamageResistanceHandler.DamageClass.LASER)
         .setBeam()
         .setSpread(0.0F)
         .setLife(5)
         .setRenderRotations(false)
         .setDoesPenetrate(true)
         .setOnBeamImpact(BulletConfig.LAMBDA_STANDARD_BEAM_HIT);
      energy_las_ir = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.CAPACITOR_IR)
         .setCasing(new ItemStack(ModItems.ingot_polymer, 2), 4)
         .setupDamageClass(DamageResistanceHandler.DamageClass.FIRE)
         .setBeam()
         .setSpread(0.0F)
         .setLife(5)
         .setRenderRotations(false)
         .setOnBeamImpact(LAMBDA_IR_HIT);
      energy_emerald = energy_las.clone().setArmorPiercing(0.5F).setThresholdNegation(50.0F);
      energy_emerald_overcharge = energy_las_overcharge.clone().setArmorPiercing(0.5F).setThresholdNegation(75.0F);
      energy_emerald_ir = energy_las_ir.clone().setArmorPiercing(0.5F).setThresholdNegation(50.0F);
      ModItems.gun_tesla_cannon = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.A_SIDE,
            new GunConfig()
               .dura(1000.0F)
               .draw(10)
               .inspect(33)
               .crosshair(Crosshair.CIRCLE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_TESLA_CANNON_DAMAGE)
                     .delay(20)
                     .spreadHipfire(1.5F)
                     .reload(44)
                     .jam(19)
                     .sound("hbm:weapon.fire.tesla", 1.0F, 1.0F)
                     .mag(new MagazineBelt().addConfigs(energy_tesla, energy_tesla_overcharge, energy_tesla_ir))
                     .offset(0.75, 0.0, -0.375)
                     .offsetScoped(0.75, 0.0, -0.25)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_ENERGY)
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_TESLA_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_TESLA)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.CAPACITOR, 15)
         .setUnlocalizedName("gun_tesla_cannon");
      ModItems.gun_laser_pistol = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.A_SIDE,
            new GunConfig()
               .dura(500.0F)
               .draw(10)
               .inspect(26)
               .crosshair(Crosshair.CIRCLE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_LASER_PISTOL_DAMAGE)
                     .delay(5)
                     .spread(1.0F)
                     .spreadHipfire(1.0F)
                     .reload(45)
                     .jam(37)
                     .sound("hbm:weapon.fire.laserPistol", 1.0F, 1.0F)
                     .mag(new MagazineFullReload(0, 30).addConfigs(new BulletConfig[]{energy_las, energy_las_overcharge, energy_las_ir}))
                     .offset(0.75, -0.09375, -0.1875)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_ENERGY)
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_LASER_PISTOL)
               .orchestra(Orchestras.ORCHESTRA_LASER_PISTOL)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.CAPACITOR, 15)
         .setUnlocalizedName("gun_laser_pistol");
      ModItems.gun_laser_pistol_pew_pew = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.B_SIDE,
            new GunConfig()
               .dura(500.0F)
               .draw(10)
               .inspect(26)
               .crosshair(Crosshair.CIRCLE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_PEW_PEW_DAMAGE)
                     .rounds(5)
                     .delay(10)
                     .spread(0.25F)
                     .spreadHipfire(1.0F)
                     .reload(45)
                     .jam(37)
                     .sound("hbm:weapon.fire.laserPistol", 1.0F, 0.8F)
                     .mag(new MagazineFullReload(0, 10).addConfigs(new BulletConfig[]{energy_las, energy_las_overcharge, energy_las_ir}))
                     .offset(0.75, -0.09375, -0.1875)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_ENERGY)
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_LASER_PISTOL)
               .orchestra(Orchestras.ORCHESTRA_LASER_PISTOL)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.CAPACITOR_OVERCHARGE, 10)
         .setUnlocalizedName("gun_laser_pistol_pew_pew");
      ModItems.gun_laser_pistol_morning_glory = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.LEGENDARY,
            new GunConfig()
               .dura(1500.0F)
               .draw(10)
               .inspect(26)
               .crosshair(Crosshair.CIRCLE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_MORNING_GLORY_DAMAGE)
                     .delay(7)
                     .spread(0.0F)
                     .spreadHipfire(0.5F)
                     .reload(45)
                     .jam(37)
                     .sound("hbm:weapon.fire.laserPistol", 1.0F, 1.1F)
                     .mag(new MagazineFullReload(0, 20).addConfigs(new BulletConfig[]{energy_emerald, energy_emerald_overcharge, energy_emerald_ir}))
                     .offset(0.75, -0.09375, -0.1875)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_ENERGY)
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_LASER_PISTOL)
               .orchestra(Orchestras.ORCHESTRA_LASER_PISTOL)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.CAPACITOR_OVERCHARGE, 20)
         .setUnlocalizedName("gun_laser_pistol_morning_glory");
      ModItems.gun_lasrifle = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.A_SIDE,
            new GunConfig()
               .dura(2000.0F)
               .draw(10)
               .inspect(26)
               .crosshair(Crosshair.CIRCLE)
               .scopeTexture(scope_luna)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_LASER_RIFLE_DAMAGE)
                     .delay(8)
                     .spreadHipfire(1.0F)
                     .reload(44)
                     .jam(36)
                     .sound("hbm:weapon.fire.laser", 1.0F, 1.0F)
                     .mag(new MagazineFullReload(0, 24).addConfigs(new BulletConfig[]{energy_las, energy_las_overcharge, energy_las_ir}))
                     .offset(0.75, -0.09375, -0.1875)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_ENERGY)
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_LASRIFLE)
               .orchestra(Orchestras.ORCHESTRA_LASRIFLE)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.CAPACITOR, 24)
         .setUnlocalizedName("gun_lasrifle");
   }
}
