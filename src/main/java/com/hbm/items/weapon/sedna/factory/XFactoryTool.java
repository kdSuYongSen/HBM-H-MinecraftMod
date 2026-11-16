package com.hbm.items.weapon.sedna.factory;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockNTMSand;
import com.hbm.config.RunningConfig;
import com.hbm.config.ServerConfig;
import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.BlockAllocatorBulkie;
import com.hbm.explosion.vanillant.standard.BlockAllocatorStandard;
import com.hbm.explosion.vanillant.standard.BlockMutatorDebris;
import com.hbm.explosion.vanillant.standard.BlockProcessorStandard;
import com.hbm.explosion.vanillant.standard.EntityProcessorCrossSmooth;
import com.hbm.explosion.vanillant.standard.ExplosionEffectWeapon;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.Crosshair;
import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.Receiver;
import com.hbm.items.weapon.sedna.impl.ItemGunChargeThrower;
import com.hbm.items.weapon.sedna.mags.MagazineFullReload;
import com.hbm.main.MainRegistry;
import com.hbm.particle.helper.ExplosionCreator;
import com.hbm.render.anim.AnimationEnums;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationKeyframe;
import com.hbm.render.anim.BusAnimationSequence;
import com.hbm.tileentity.IRepairable;
import com.hbm.util.CompatExternal;
import com.hbm.util.Vec3NT;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraftforge.common.util.ForgeDirection;

public class XFactoryTool {
   public static RunningConfig.ConfigWrapper<Float> GUN_EXTINGUISHER_DAMAGE = new RunningConfig.ConfigWrapper<>(0.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_CHARGE_THROWER_DAMAGE = new RunningConfig.ConfigWrapper<>(10.0F);
   public static final ResourceLocation scope = new ResourceLocation("hbm", "textures/misc/scope_tool.png");
   public static BulletConfig fext_water;
   public static BulletConfig fext_foam;
   public static BulletConfig fext_sand;
   public static BulletConfig ct_hook;
   public static BulletConfig ct_mortar;
   public static BulletConfig ct_mortar_charge;
   public static BiConsumer<EntityBulletBaseMK4, MovingObjectPosition> LAMBDA_WATER_HIT = (bullet, mop) -> {
      if (!bullet.worldObj.isRemote) {
         int ix = mop.blockX;
         int iy = mop.blockY;
         int iz = mop.blockZ;
         boolean fizz = false;

         for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
               for (int k = -1; k <= 1; k++) {
                  Block block = bullet.worldObj.getBlock(ix + i, iy + j, iz + k);
                  if (block == Blocks.fire || block == ModBlocks.foam_layer || block == ModBlocks.block_foam) {
                     bullet.worldObj.setBlock(ix + i, iy + j, iz + k, Blocks.air);
                     fizz = true;
                  }
               }
            }
         }

         TileEntity core = CompatExternal.getCoreFromPos(bullet.worldObj, ix, iy, iz);
         if (core instanceof IRepairable) {
            ((IRepairable)core).tryExtinguish(bullet.worldObj, ix, iy, iz, IRepairable.EnumExtinguishType.WATER);
         }

         if (fizz) {
            bullet.worldObj.playSoundEffect(bullet.posX, bullet.posY, bullet.posZ, "random.fizz", 1.0F, 1.5F + bullet.worldObj.rand.nextFloat() * 0.5F);
         }

         bullet.setDead();
      }
   };
   public static Consumer<Entity> LAMBDA_WATER_UPDATE = bullet -> {
      if (bullet.worldObj.isRemote) {
         NBTTagCompound data = new NBTTagCompound();
         data.setString("type", "vanillaExt");
         data.setString("mode", "blockdust");
         data.setInteger("block", Block.getIdFromBlock(Blocks.water));
         data.setDouble("posX", bullet.posX);
         data.setDouble("posY", bullet.posY);
         data.setDouble("posZ", bullet.posZ);
         data.setDouble("mX", bullet.motionX + bullet.worldObj.rand.nextGaussian() * 0.05);
         data.setDouble("mY", bullet.motionY - 0.2 + bullet.worldObj.rand.nextGaussian() * 0.05);
         data.setDouble("mZ", bullet.motionZ + bullet.worldObj.rand.nextGaussian() * 0.05);
         MainRegistry.proxy.effectNT(data);
      } else {
         int x = (int)Math.floor(bullet.posX);
         int y = (int)Math.floor(bullet.posY);
         int z = (int)Math.floor(bullet.posZ);
         if (bullet.worldObj.getBlock(x, y, z) == ModBlocks.volcanic_lava_block && bullet.worldObj.getBlockMetadata(x, y, z) == 0) {
            bullet.worldObj.setBlock(x, y, z, Blocks.obsidian);
            bullet.setDead();
         }
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, MovingObjectPosition> LAMBDA_FOAM_HIT = (bullet, mop) -> {
      if (!bullet.worldObj.isRemote) {
         int ix = mop.blockX;
         int iy = mop.blockY;
         int iz = mop.blockZ;
         boolean fizz = false;

         for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
               for (int k = -1; k <= 1; k++) {
                  Block b = bullet.worldObj.getBlock(ix + i, iy + j, iz + k);
                  if (b.getMaterial() == Material.fire) {
                     bullet.worldObj.setBlock(ix + i, iy + j, iz + k, Blocks.air);
                     fizz = true;
                  }
               }
            }
         }

         TileEntity core = CompatExternal.getCoreFromPos(bullet.worldObj, ix, iy, iz);
         if (core instanceof IRepairable) {
            ((IRepairable)core).tryExtinguish(bullet.worldObj, ix, iy, iz, IRepairable.EnumExtinguishType.FOAM);
            return;
         }

         if (bullet.worldObj.rand.nextBoolean()) {
            ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
            ix += dir.offsetX;
            iy += dir.offsetY;
            iz += dir.offsetZ;
         }

         Block b = bullet.worldObj.getBlock(ix, iy, iz);
         if (b.isReplaceable(bullet.worldObj, ix, iy, iz) && ModBlocks.foam_layer.canPlaceBlockAt(bullet.worldObj, ix, iy, iz)) {
            if (b != ModBlocks.foam_layer) {
               bullet.worldObj.setBlock(ix, iy, iz, ModBlocks.foam_layer);
            } else {
               int meta = bullet.worldObj.getBlockMetadata(ix, iy, iz);
               if (meta < 6) {
                  bullet.worldObj.setBlockMetadataWithNotify(ix, iy, iz, meta + 1, 3);
               } else {
                  bullet.worldObj.setBlock(ix, iy, iz, ModBlocks.block_foam);
               }
            }
         }

         if (fizz) {
            bullet.worldObj.playSoundEffect(bullet.posX, bullet.posY, bullet.posZ, "random.fizz", 1.0F, 1.5F + bullet.worldObj.rand.nextFloat() * 0.5F);
         }
      }
   };
   public static Consumer<Entity> LAMBDA_FOAM_UPDATE = bullet -> {
      if (bullet.worldObj.isRemote) {
         NBTTagCompound data = new NBTTagCompound();
         data.setString("type", "vanillaExt");
         data.setString("mode", "blockdust");
         data.setInteger("block", Block.getIdFromBlock(ModBlocks.block_foam));
         data.setDouble("posX", bullet.posX);
         data.setDouble("posY", bullet.posY);
         data.setDouble("posZ", bullet.posZ);
         data.setDouble("mX", bullet.motionX + bullet.worldObj.rand.nextGaussian() * 0.1);
         data.setDouble("mY", bullet.motionY - 0.2 + bullet.worldObj.rand.nextGaussian() * 0.1);
         data.setDouble("mZ", bullet.motionZ + bullet.worldObj.rand.nextGaussian() * 0.1);
         MainRegistry.proxy.effectNT(data);
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, MovingObjectPosition> LAMBDA_SAND_HIT = (bullet, mop) -> {
      if (!bullet.worldObj.isRemote) {
         int ix = mop.blockX;
         int iy = mop.blockY;
         int iz = mop.blockZ;
         TileEntity core = CompatExternal.getCoreFromPos(bullet.worldObj, ix, iy, iz);
         if (core instanceof IRepairable) {
            ((IRepairable)core).tryExtinguish(bullet.worldObj, ix, iy, iz, IRepairable.EnumExtinguishType.SAND);
            return;
         }

         if (bullet.worldObj.rand.nextBoolean()) {
            ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
            ix += dir.offsetX;
            iy += dir.offsetY;
            iz += dir.offsetZ;
         }

         Block b = bullet.worldObj.getBlock(ix, iy, iz);
         if ((b.isReplaceable(bullet.worldObj, ix, iy, iz) || b == ModBlocks.sand_boron_layer)
            && ModBlocks.sand_boron_layer.canPlaceBlockAt(bullet.worldObj, ix, iy, iz)) {
            if (b != ModBlocks.sand_boron_layer) {
               bullet.worldObj.setBlock(ix, iy, iz, ModBlocks.sand_boron_layer);
            } else {
               int meta = bullet.worldObj.getBlockMetadata(ix, iy, iz);
               if (meta < 6) {
                  bullet.worldObj.setBlockMetadataWithNotify(ix, iy, iz, meta + 1, 3);
               } else {
                  bullet.worldObj.setBlock(ix, iy, iz, ModBlocks.sand_mix, BlockNTMSand.EnumSandType.BORON.ordinal(), 3);
               }
            }

            if (b.getMaterial() == Material.fire) {
               bullet.worldObj.playSoundEffect(bullet.posX, bullet.posY, bullet.posZ, "random.fizz", 1.0F, 1.5F + bullet.worldObj.rand.nextFloat() * 0.5F);
            }
         }
      }
   };
   public static Consumer<Entity> LAMBDA_SAND_UPDATE = bullet -> {
      if (bullet.worldObj.isRemote) {
         NBTTagCompound data = new NBTTagCompound();
         data.setString("type", "vanillaExt");
         data.setString("mode", "blockdust");
         data.setInteger("block", Block.getIdFromBlock(ModBlocks.sand_mix));
         data.setInteger("meta", BlockNTMSand.EnumSandType.BORON.ordinal());
         data.setDouble("posX", bullet.posX);
         data.setDouble("posY", bullet.posY);
         data.setDouble("posZ", bullet.posZ);
         data.setDouble("mX", bullet.motionX + bullet.worldObj.rand.nextGaussian() * 0.1);
         data.setDouble("mY", bullet.motionY - 0.2 + bullet.worldObj.rand.nextGaussian() * 0.1);
         data.setDouble("mZ", bullet.motionZ + bullet.worldObj.rand.nextGaussian() * 0.1);
         MainRegistry.proxy.effectNT(data);
      }
   };
   public static Consumer<Entity> LAMBDA_SET_HOOK = entity -> {
      EntityBulletBaseMK4 bullet = (EntityBulletBaseMK4)entity;
      if (!bullet.worldObj.isRemote && bullet.ticksExisted < 2 && bullet.getThrower() instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)bullet.getThrower();
         if (player.getHeldItem() != null && player.getHeldItem().getItem() == ModItems.gun_charge_thrower) {
            ItemGunChargeThrower.setLastHook(player.getHeldItem(), bullet.getEntityId());
         }
      }

      bullet.ignoreFrustumCheck = true;
   };
   public static BiConsumer<EntityBulletBaseMK4, MovingObjectPosition> LAMBDA_HOOK = (bullet, mop) -> {
      if (mop.typeOfHit == MovingObjectType.BLOCK) {
         Vec3NT vec = new Vec3NT(-bullet.motionX, -bullet.motionY, -bullet.motionZ).normalizeSelf().multiply(0.05);
         bullet.setPosition(mop.hitVec.xCoord + vec.xCoord, mop.hitVec.yCoord + vec.yCoord, mop.hitVec.zCoord + vec.zCoord);
         bullet.getStuck(mop.blockX, mop.blockY, mop.blockZ, mop.sideHit);
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, MovingObjectPosition> LAMBDA_MORTAR = (bullet, mop) -> {
      if (mop.typeOfHit != MovingObjectType.ENTITY || bullet.ticksExisted >= 3 || mop.entityHit != bullet.getThrower()) {
         ExplosionVNT vnt = new ExplosionVNT(bullet.worldObj, mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord, 5.0F, bullet.getThrower());
         vnt.setBlockAllocator(new BlockAllocatorBulkie(60.0, 8));
         vnt.setBlockProcessor(new BlockProcessorStandard());
         vnt.setEntityProcessor(
            new EntityProcessorCrossSmooth(1.0, bullet.damage).setupPiercing(bullet.config.armorThresholdNegation, bullet.config.armorPiercingPercent)
         );
         vnt.setPlayerProcessor(new PlayerProcessorStandard());
         vnt.setSFX(new ExplosionEffectWeapon(10, 2.5F, 1.0F));
         vnt.explode();
         bullet.setDead();
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, MovingObjectPosition> LAMBDA_MORTAR_CHARGE = (bullet, mop) -> {
      if (mop.typeOfHit != MovingObjectType.ENTITY || bullet.ticksExisted >= 3 || mop.entityHit != bullet.getThrower()) {
         ExplosionVNT vnt = new ExplosionVNT(bullet.worldObj, mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord, 15.0F, bullet.getThrower());
         vnt.setBlockAllocator(new BlockAllocatorStandard());
         vnt.setBlockProcessor(new BlockProcessorStandard().setNoDrop().withBlockEffect(new BlockMutatorDebris(ModBlocks.block_slag, 1)));
         vnt.setEntityProcessor(
            new EntityProcessorCrossSmooth(1.0, bullet.damage).setupPiercing(bullet.config.armorThresholdNegation, bullet.config.armorPiercingPercent)
         );
         vnt.setPlayerProcessor(new PlayerProcessorStandard());
         ExplosionCreator.composeEffectSmall(bullet.worldObj, mop.hitVec.xCoord, mop.hitVec.yCoord + 0.5, mop.hitVec.zCoord);
         vnt.explode();
         bullet.setDead();
      }
   };
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_RECOIL_CT = (stack, ctx) -> ItemGunBaseNT.setupRecoil(
      10.0F, (float)(ctx.getPlayer().getRNG().nextGaussian() * 1.5)
   );
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_CT_ANIMS = (stack, type) -> {
      switch (type) {
         case EQUIP:
            return new BusAnimation()
               .addBus("EQUIP", new BusAnimationSequence().addPos(-45.0, 0.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_DOWN));
         case CYCLE:
            return new BusAnimation()
               .addBus(
                  "RECOIL",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, -1.0, 100, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
               );
         case RELOAD:
            return new BusAnimation()
               .addBus(
                  "RAISE",
                  new BusAnimationSequence()
                     .addPos(-45.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(2000)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "AMMO",
                  new BusAnimationSequence()
                     .setPos(0.0, -10.0, -5.0)
                     .hold(500)
                     .addPos(0.0, 0.0, 5.0, 750, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_UP)
                     .hold(4000)
               )
               .addBus("TWIST", new BusAnimationSequence().setPos(0.0, 0.0, 25.0).hold(2000).addPos(0.0, 0.0, 0.0, 150));
         case INSPECT:
            return new BusAnimation()
               .addBus(
                  "TURN",
                  new BusAnimationSequence()
                     .addPos(0.0, 60.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(1750)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "ROLL",
                  new BusAnimationSequence()
                     .hold(750)
                     .addPos(0.0, 0.0, -90.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(1000)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               );
         default:
            return null;
      }
   };

   public static void initConfig() {
      ServerConfig.configMap.put("GUN_EXTINGUISHER_DAMAGE", GUN_EXTINGUISHER_DAMAGE);
      ServerConfig.configMap.put("GUN_CHARGE_THROWER_DAMAGE", GUN_CHARGE_THROWER_DAMAGE);
   }

   public static void init() {
      fext_water = new BulletConfig()
         .setItem(new ItemStack(ModItems.ammo_fireext, 1, 0))
         .setReloadCount(300)
         .setLife(100)
         .setVel(0.75F)
         .setGrav(0.04)
         .setSpread(0.025F)
         .setOnUpdate(LAMBDA_WATER_UPDATE)
         .setOnEntityHit((bulletEntity, target) -> {
            if (target.entityHit != null) {
               target.entityHit.extinguish();
            }
         })
         .setOnRicochet(LAMBDA_WATER_HIT);
      fext_foam = new BulletConfig()
         .setItem(new ItemStack(ModItems.ammo_fireext, 1, 1))
         .setReloadCount(300)
         .setLife(100)
         .setVel(0.75F)
         .setGrav(0.04)
         .setSpread(0.05F)
         .setOnUpdate(LAMBDA_FOAM_UPDATE)
         .setOnEntityHit((bulletEntity, target) -> {
            if (target.entityHit != null) {
               target.entityHit.extinguish();
            }
         })
         .setOnRicochet(LAMBDA_FOAM_HIT);
      fext_sand = new BulletConfig()
         .setItem(new ItemStack(ModItems.ammo_fireext, 1, 2))
         .setReloadCount(300)
         .setLife(100)
         .setVel(0.75F)
         .setGrav(0.04)
         .setSpread(0.05F)
         .setOnUpdate(LAMBDA_SAND_UPDATE)
         .setOnEntityHit((bulletEntity, target) -> {
            if (target.entityHit != null) {
               target.entityHit.extinguish();
            }
         })
         .setOnRicochet(LAMBDA_SAND_HIT);
      ct_hook = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.CT_HOOK)
         .setRenderRotations(false)
         .setLife(6000)
         .setVel(3.0F)
         .setGrav(0.035)
         .setDoesPenetrate(true)
         .setDamageFalloffByPen(false)
         .setOnUpdate(LAMBDA_SET_HOOK)
         .setOnImpact(LAMBDA_HOOK);
      ct_mortar = new BulletConfig().setItem(GunFactory.EnumAmmo.CT_MORTAR).setDamage(2.5F).setLife(200).setVel(3.0F).setGrav(0.035).setOnImpact(LAMBDA_MORTAR);
      ct_mortar_charge = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.CT_MORTAR_CHARGE)
         .setDamage(5.0F)
         .setLife(200)
         .setVel(3.0F)
         .setGrav(0.035)
         .setOnImpact(LAMBDA_MORTAR_CHARGE);
      ModItems.gun_fireext = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.UTILITY,
            new GunConfig()
               .dura(5000.0F)
               .draw(10)
               .inspect(55)
               .reloadChangeType(true)
               .hideCrosshair(false)
               .crosshair(Crosshair.L_CIRCLE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_EXTINGUISHER_DAMAGE)
                     .delay(1)
                     .dry(0)
                     .auto(true)
                     .spread(0.0F)
                     .spreadHipfire(0.0F)
                     .reload(20)
                     .jam(0)
                     .sound("hbm:weapon.extinguisher", 1.0F, 1.0F)
                     .mag(new MagazineFullReload(0, 300).addConfigs(new BulletConfig[]{fext_water, fext_foam, fext_sand}))
                     .offset(1.0, -0.15625, -0.25)
                     .setupStandardFire()
               )
               .setupStandardConfiguration()
               .orchestra(Orchestras.ORCHESTRA_FIREEXT)
         )
         .setUnlocalizedName("gun_fireext");
      ModItems.gun_charge_thrower = new ItemGunChargeThrower(
            ItemGunBaseNT.WeaponQuality.UTILITY,
            new GunConfig()
               .dura(3000.0F)
               .draw(10)
               .inspect(55)
               .reloadChangeType(true)
               .hideCrosshair(false)
               .crosshair(Crosshair.L_CIRCUMFLEX)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_CHARGE_THROWER_DAMAGE)
                     .delay(4)
                     .dry(10)
                     .auto(true)
                     .spread(0.0F)
                     .spreadHipfire(0.0F)
                     .reload(60)
                     .jam(0)
                     .sound("hbm:weapon.fire.grenade", 1.0F, 1.0F)
                     .mag(new MagazineFullReload(0, 1).addConfigs(new BulletConfig[]{ct_hook, ct_mortar, ct_mortar_charge}))
                     .offset(1.0, -0.15625, -0.25)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_CT)
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_CT_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_CHARGE_THROWER)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.CT_MORTAR, 3)
         .setUnlocalizedName("gun_charge_thrower");
   }
}
