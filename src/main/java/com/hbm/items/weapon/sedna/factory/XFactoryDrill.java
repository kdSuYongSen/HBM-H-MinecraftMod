package com.hbm.items.weapon.sedna.factory;

import com.hbm.blocks.ICustomBlockHighlight;
import com.hbm.blocks.ModBlocks;
import com.hbm.config.RunningConfig;
import com.hbm.config.ServerConfig;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.Crosshair;
import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.Receiver;
import com.hbm.items.weapon.sedna.impl.ItemGunDrill;
import com.hbm.items.weapon.sedna.mags.IMagazine;
import com.hbm.items.weapon.sedna.mags.MagazineLiquidEngine;
import com.hbm.items.weapon.sedna.mods.XWeaponModManager;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.ParticleBurstPacket;
import com.hbm.render.anim.AnimationEnums;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationKeyframe;
import com.hbm.render.anim.BusAnimationSequence;
import com.hbm.render.anim.HbmAnimations;
import com.hbm.util.EntityDamageUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S28PacketEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;

public class XFactoryDrill {
   public static RunningConfig.ConfigWrapper<Float> GUN_DRILL_DAMAGE = new RunningConfig.ConfigWrapper<>(10.0F);
   public static final String D_REACH = "D_REACH";
   public static final String F_DTNEG = "F_DTNEG";
   public static final String F_PIERCE = "F_PIERCE";
   public static final String I_AOE = "I_AOE";
   public static final String I_HARVEST = "I_HARVEST";
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_DRILL_FIRE = (stack, ctx) -> doStandardFire(
      stack, ctx, AnimationEnums.GunAnimation.CYCLE, true
   );
   public static boolean didPlink = false;
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_DRILL_ANIMS = (stack, type) -> {
      switch (type) {
         case EQUIP:
            return new BusAnimation()
               .addBus("EQUIP", new BusAnimationSequence().setPos(-1.0, 0.0, 0.0).addPos(0.0, 0.0, 0.0, 750, BusAnimationKeyframe.IType.SIN_DOWN));
         case CYCLE:
            double deploy = HbmAnimations.getRelevantTransformation("DEPLOY")[0];
            double speed = HbmAnimations.getRelevantTransformation("SPEED")[0];
            double spin = HbmAnimations.getRelevantTransformation("SPIN")[0] % 360.0;
            return new BusAnimation()
               .addBus(
                  "DEPLOY",
                  new BusAnimationSequence()
                     .setPos(deploy, 0.0, 0.0)
                     .addPos(1.0, 0.0, 0.0, (int)(500.0 * (1.0 - deploy)), BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(1000)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "SPIN",
                  new BusAnimationSequence()
                     .setPos(spin, 0.0, 0.0)
                     .addPos(spin + 540.0, 0.0, 0.0, 1500)
                     .addPos(1080.0, 0.0, 0.0, 750 + (int)(1000.0 * (1.0 - spin / 360.0)), BusAnimationKeyframe.IType.SIN_DOWN)
               )
               .addBus(
                  "SPEED",
                  new BusAnimationSequence()
                     .setPos(speed, 0.0, 0.0)
                     .addPos(1.0, 0.0, 0.0, 500)
                     .hold(1000)
                     .addPos(0.0, 0.0, 0.0, 750 + (int)(1000.0 * (1.0 - spin / 360.0)), BusAnimationKeyframe.IType.SIN_DOWN)
               );
         case CYCLE_DRY:
            return new BusAnimation()
               .addBus(
                  "DEPLOY",
                  new BusAnimationSequence()
                     .addPos(0.25, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus("SPIN", new BusAnimationSequence().addPos(360.0, 0.0, 0.0, 1500, BusAnimationKeyframe.IType.SIN_DOWN))
               .addBus("SPEED", new BusAnimationSequence().addPos(0.75, 0.0, 0.0, 250).addPos(0.0, 0.0, 0.0, 1000, BusAnimationKeyframe.IType.SIN_DOWN));
         case INSPECT:
            return new BusAnimation()
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .addPos(-45.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(1000)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_DOWN)
               );
         default:
            return null;
      }
   };

   public static void initConfig() {
      ServerConfig.configMap.put("GUN_DOUBLE_BARREL_DAMAGE", GUN_DRILL_DAMAGE);
   }

   public static void init() {
      ModItems.gun_drill = new ItemGunDrill(
            ItemGunBaseNT.WeaponQuality.UTILITY,
            new GunConfig()
               .dura(3000.0F)
               .draw(10)
               .inspect(55)
               .hideCrosshair(false)
               .crosshair(Crosshair.L_CIRCUMFLEX)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_DRILL_DAMAGE)
                     .delay(20)
                     .dry(30)
                     .auto(true)
                     .jam(0)
                     .mag(new MagazineLiquidEngine(0, 4000, Fluids.GASOLINE, Fluids.GASOLINE_LEADED, Fluids.COALGAS, Fluids.COALGAS_LEADED))
                     .offset(1.0, -0.15625, -0.25)
                     .canFire(Lego.LAMBDA_STANDARD_CAN_FIRE)
                     .fire(LAMBDA_DRILL_FIRE)
               )
               .pp(Lego.LAMBDA_STANDARD_CLICK_PRIMARY)
               .pr(Lego.LAMBDA_STANDARD_RELOAD)
               .decider(GunStateDecider.LAMBDA_STANDARD_DECIDER)
               .anim(LAMBDA_DRILL_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_DRILL)
         )
         .setUnlocalizedName("gun_drill");
   }

   public static void doStandardFire(ItemStack stack, ItemGunBaseNT.LambdaContext ctx, AnimationEnums.GunAnimation anim, boolean calcWear) {
      EntityPlayer player = ctx.getPlayer();
      int index = ctx.configIndex;
      if (anim != null) {
         ItemGunBaseNT.playAnimation(player, stack, anim, ctx.configIndex);
      }

      Receiver primary = ctx.config.getReceivers(stack)[0];
      IMagazine mag = primary.getMagazine(stack);
      MovingObjectPosition mop = EntityDamageUtil.getMouseOver(ctx.getPlayer(), getModdableReach(stack, 5.0));
      if (mop != null) {
         if (mop.typeOfHit == MovingObjectType.ENTITY) {
            float damage = primary.getBaseDamage(stack);
            if (mop.entityHit instanceof EntityLivingBase) {
               EntityDamageUtil.attackEntityFromNT(
                  (EntityLivingBase)mop.entityHit,
                  DamageSource.causePlayerDamage(ctx.getPlayer()),
                  damage,
                  true,
                  true,
                  0.1F,
                  getModdableDTNegation(stack, 2.0F),
                  getModdablePiercing(stack, 0.15F)
               );
            } else {
               mop.entityHit.attackEntityFrom(DamageSource.causePlayerDamage(ctx.getPlayer()), damage);
            }
         }

         if (player != null && mop.typeOfHit == MovingObjectType.BLOCK) {
            int aoe = player.isSneaking() ? 0 : getModdableAoE(stack, 1);
            breakExtraBlock(player.worldObj, mop.blockX, mop.blockY, mop.blockZ, player, mop.blockX, mop.blockY, mop.blockZ);

            for (int i = -aoe; i <= aoe; i++) {
               for (int j = -aoe; j <= aoe; j++) {
                  for (int k = -aoe; k <= aoe; k++) {
                     if (i != 0 || j != 0 || k != 0) {
                        breakExtraBlock(player.worldObj, mop.blockX + i, mop.blockY + j, mop.blockZ + k, player, mop.blockX, mop.blockY, mop.blockZ);
                     }
                  }
               }
            }

            didPlink = false;
         }
      }

      int ammoToUse = 10;
      if (XWeaponModManager.hasUpgrade(stack, 0, 228)) {
         ammoToUse = 1000;
      }

      mag.useUpAmmo(stack, ctx.inventory, ammoToUse);
      if (calcWear) {
         ItemGunBaseNT.setWear(stack, index, Math.min(ItemGunBaseNT.getWear(stack, index), ctx.config.getDurability(stack)));
      }
   }

   public static void breakExtraBlock(World world, int x, int y, int z, EntityPlayer playerEntity, int refX, int refY, int refZ) {
      if (!world.isAirBlock(x, y, z)) {
         if (playerEntity instanceof EntityPlayerMP) {
            EntityPlayerMP player = (EntityPlayerMP)playerEntity;
            Block block = world.getBlock(x, y, z);
            int meta = world.getBlockMetadata(x, y, z);
            if (block.canHarvestBlock(player, meta)
               && (block.getBlockHardness(world, x, y, z) != -1.0F || block.getPlayerRelativeBlockHardness(player, world, x, y, z) != 0.0F)
               && block != ModBlocks.stone_keyhole) {
               boolean harvested = player.theItemInWorldManager.tryHarvestBlock(x, y, z);
               if (harvested) {
                  if (x == refX && y == refY && z == refZ) {
                     player.playerNetServerHandler.sendPacket(new S28PacketEffect(2001, x, y, z, Block.getIdFromBlock(block) + (meta << 12), false));
                  } else {
                     PacketDispatcher.wrapper.sendTo(new ParticleBurstPacket(x, y, z, Block.getIdFromBlock(block), meta), player);
                  }
               }
            } else {
               if (!didPlink) {
                  world.playSoundAtEntity(player, "random.break", 0.5F, 0.8F + world.rand.nextFloat() * 0.6F);
                  didPlink = true;
               }
            }
         }
      }
   }

   public static double getModdableReach(ItemStack stack, double base) {
      return XWeaponModManager.eval(base, stack, "D_REACH", ModItems.gun_drill, 0);
   }

   public static float getModdableDTNegation(ItemStack stack, float base) {
      return XWeaponModManager.eval(base, stack, "F_DTNEG", ModItems.gun_drill, 0);
   }

   public static float getModdablePiercing(ItemStack stack, float base) {
      return XWeaponModManager.eval(base, stack, "F_PIERCE", ModItems.gun_drill, 0);
   }

   public static int getModdableAoE(ItemStack stack, int base) {
      return XWeaponModManager.eval(base, stack, "I_AOE", ModItems.gun_drill, 0);
   }

   public static int getModdableHarvestLevel(ItemStack stack, int base) {
      return XWeaponModManager.eval(base, stack, "I_HARVEST", ModItems.gun_drill, 0);
   }

   @SideOnly(Side.CLIENT)
   public static void drawBlockHighlight(EntityPlayer player, ItemStack drill, float interp) {
      MovingObjectPosition mop = EntityDamageUtil.getMouseOver(player, getModdableReach(drill, 5.0));
      if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK) {
         double dX = player.lastTickPosX + (player.posX - player.lastTickPosX) * interp;
         double dY = player.lastTickPosY + (player.posY - player.lastTickPosY) * interp;
         double dZ = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * interp;
         ICustomBlockHighlight.setup();
         int aoe = player.isSneaking() ? 0 : getModdableAoE(drill, 1);
         float exp = 0.002F;
         AxisAlignedBB aabb = AxisAlignedBB.getBoundingBox(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
         RenderGlobal.drawOutlinedBoundingBox(
            aabb.expand(exp, exp, exp).getOffsetBoundingBox(mop.blockX - dX, mop.blockY - dY, mop.blockZ - dZ), aoe > 0 ? -1 : 8388608
         );
         if (aoe > 0) {
            aabb = AxisAlignedBB.getBoundingBox(-aoe, -aoe, -aoe, 1 + aoe, 1 + aoe, 1 + aoe);
            RenderGlobal.drawOutlinedBoundingBox(aabb.expand(exp, exp, exp).getOffsetBoundingBox(mop.blockX - dX, mop.blockY - dY, mop.blockZ - dZ), 8388608);
         }

         ICustomBlockHighlight.cleanup();
      }
   }
}
