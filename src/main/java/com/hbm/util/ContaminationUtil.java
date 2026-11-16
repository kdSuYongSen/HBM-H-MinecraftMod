package com.hbm.util;

import api.hbm.entity.IRadiationImmune;
import com.hbm.entity.mob.EntityCreeperNuclear;
import com.hbm.entity.mob.EntityDuck;
import com.hbm.entity.mob.EntityQuackos;
import com.hbm.extprop.HbmLivingProps;
import com.hbm.handler.HazmatRegistry;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.potion.HbmPotion;
import java.util.HashSet;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class ContaminationUtil {
   public static HashSet<Class> immuneEntities = new HashSet<>();

   public static float calculateRadiationMod(EntityLivingBase entity) {
      if (entity instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)entity;
         float koeff = 10.0F;
         return (float)Math.pow(koeff, -HazmatRegistry.getResistance(player));
      } else {
         return 1.0F;
      }
   }

   public static float getRads(Entity e) {
      if (!(e instanceof EntityLivingBase)) {
         return 0.0F;
      } else if (isRadImmune(e)) {
         return 0.0F;
      } else {
         EntityLivingBase entity = (EntityLivingBase)e;
         return HbmLivingProps.getRadiation(entity);
      }
   }

   public static boolean isRadImmune(Entity e) {
      if (e instanceof EntityLivingBase && ((EntityLivingBase)e).isPotionActive(HbmPotion.mutation)) {
         return true;
      } else {
         if (immuneEntities.isEmpty()) {
            immuneEntities.add(EntityCreeperNuclear.class);
            immuneEntities.add(EntityMooshroom.class);
            immuneEntities.add(EntityZombie.class);
            immuneEntities.add(EntitySkeleton.class);
            immuneEntities.add(EntityQuackos.class);
            immuneEntities.add(EntityOcelot.class);
            immuneEntities.add(IRadiationImmune.class);
         }

         Class entityClass = e.getClass();

         for (Class clazz : immuneEntities) {
            if (clazz.isAssignableFrom(entityClass)) {
               return true;
            }
         }

         return "cyano.lootable.entities.EntityLootableBody".equals(entityClass.getName());
      }
   }

   public static void applyAsbestos(Entity e, int i) {
      if (e instanceof EntityLivingBase) {
         if (!(e instanceof EntityPlayer) || !((EntityPlayer)e).capabilities.isCreativeMode) {
            if (!(e instanceof EntityPlayer) || e.ticksExisted >= 200) {
               EntityLivingBase entity = (EntityLivingBase)e;
               if (ArmorRegistry.hasAllProtection(entity, 3, ArmorRegistry.HazardClass.PARTICLE_FINE)) {
                  ArmorUtil.damageGasMaskFilter(entity, i);
               } else {
                  HbmLivingProps.incrementAsbestos(entity, i);
               }
            }
         }
      }
   }

   public static void applyDigammaData(Entity e, float f) {
      if (e instanceof EntityLivingBase) {
         if (!(e instanceof EntityDuck) && !(e instanceof EntityOcelot)) {
            if (!(e instanceof EntityPlayer) || !((EntityPlayer)e).capabilities.isCreativeMode) {
               if (!(e instanceof EntityPlayer) || e.ticksExisted >= 200) {
                  EntityLivingBase entity = (EntityLivingBase)e;
                  if (!entity.isPotionActive(HbmPotion.stability.id)) {
                     if (!(entity instanceof EntityPlayer) || !ArmorUtil.checkForDigamma((EntityPlayer)entity)) {
                        HbmLivingProps.incrementDigamma(entity, f);
                     }
                  }
               }
            }
         }
      }
   }

   public static void applyDigammaDirect(Entity e, float f) {
      if (e instanceof EntityLivingBase) {
         if (!(e instanceof IRadiationImmune)) {
            if (!(e instanceof EntityPlayer) || !((EntityPlayer)e).capabilities.isCreativeMode) {
               EntityLivingBase entity = (EntityLivingBase)e;
               HbmLivingProps.incrementDigamma(entity, f);
            }
         }
      }
   }

   public static float getDigamma(Entity e) {
      if (!(e instanceof EntityLivingBase)) {
         return 0.0F;
      } else {
         EntityLivingBase entity = (EntityLivingBase)e;
         return HbmLivingProps.getDigamma(entity);
      }
   }

   public static void printGeigerData(EntityPlayer player) {
      World world = player.worldObj;
      double eRad = (int)(HbmLivingProps.getRadiation(player) * 10.0F) / 10.0;
      double rads = (int)(
            ChunkRadiationManager.proxy.getRadiation(world, (int)Math.floor(player.posX), (int)Math.floor(player.posY), (int)Math.floor(player.posZ)) * 10.0F
         )
         / 10.0;
      double env = (int)(HbmLivingProps.getRadBuf(player) * 10.0) / 10.0;
      double res = (int)(10000.0 - calculateRadiationMod(player) * 10000.0) / 100.0;
      double resKoeff = (int)(HazmatRegistry.getResistance(player) * 100.0) / 100.0;
      String chunkPrefix = getPreffixFromRad(rads);
      String envPrefix = getPreffixFromRad(env);
      String radPrefix = "";
      String resPrefix = "" + EnumChatFormatting.WHITE;
      if (eRad < 200.0) {
         radPrefix = radPrefix + EnumChatFormatting.GREEN;
      } else if (eRad < 400.0) {
         radPrefix = radPrefix + EnumChatFormatting.YELLOW;
      } else if (eRad < 600.0) {
         radPrefix = radPrefix + EnumChatFormatting.GOLD;
      } else if (eRad < 800.0) {
         radPrefix = radPrefix + EnumChatFormatting.RED;
      } else if (eRad < 1000.0) {
         radPrefix = radPrefix + EnumChatFormatting.DARK_RED;
      } else {
         radPrefix = radPrefix + EnumChatFormatting.DARK_GRAY;
      }

      if (resKoeff > 0.0) {
         resPrefix = resPrefix + EnumChatFormatting.GREEN;
      }

      player.addChatMessage(
         new ChatComponentText("===== \u2622 ")
            .appendSibling(new ChatComponentTranslation("geiger.title", new Object[0]))
            .appendSibling(new ChatComponentText(" \u2622 ====="))
            .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GOLD))
      );
      player.addChatMessage(
         new ChatComponentTranslation("geiger.chunkRad", new Object[0])
            .appendSibling(new ChatComponentText(" " + chunkPrefix + rads + " RAD/s"))
            .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.YELLOW))
      );
      player.addChatMessage(
         new ChatComponentTranslation("geiger.envRad", new Object[0])
            .appendSibling(new ChatComponentText(" " + envPrefix + env + " RAD/s"))
            .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.YELLOW))
      );
      player.addChatMessage(
         new ChatComponentTranslation("geiger.playerRad", new Object[0])
            .appendSibling(new ChatComponentText(" " + radPrefix + eRad + " RAD"))
            .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.YELLOW))
      );
      player.addChatMessage(
         new ChatComponentTranslation("geiger.playerRes", new Object[0])
            .appendSibling(new ChatComponentText(" " + resPrefix + res + "% (" + resKoeff + ")"))
            .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.YELLOW))
      );
   }

   public static void printDosimeterData(EntityPlayer player) {
      double env = (int)(HbmLivingProps.getRadBuf(player) * 10.0) / 10.0;
      boolean limit = false;
      if (env > 3.6) {
         env = 3.6;
         limit = true;
      }

      String envPrefix = getPreffixFromRad(env);
      player.addChatMessage(
         new ChatComponentText("===== \u2622 ")
            .appendSibling(new ChatComponentTranslation("geiger.title.dosimeter", new Object[0]))
            .appendSibling(new ChatComponentText(" \u2622 ====="))
            .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GOLD))
      );
      player.addChatMessage(
         new ChatComponentTranslation("geiger.envRad", new Object[0])
            .appendSibling(new ChatComponentText(" " + envPrefix + (limit ? ">" : "") + env + " RAD/s"))
            .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.YELLOW))
      );
   }

   public static String getPreffixFromRad(double rads) {
      String chunkPrefix = "";
      if (rads == 0.0) {
         chunkPrefix = chunkPrefix + EnumChatFormatting.GREEN;
      } else if (rads < 1.0) {
         chunkPrefix = chunkPrefix + EnumChatFormatting.YELLOW;
      } else if (rads < 10.0) {
         chunkPrefix = chunkPrefix + EnumChatFormatting.GOLD;
      } else if (rads < 100.0) {
         chunkPrefix = chunkPrefix + EnumChatFormatting.RED;
      } else if (rads < 1000.0) {
         chunkPrefix = chunkPrefix + EnumChatFormatting.DARK_RED;
      } else {
         chunkPrefix = chunkPrefix + EnumChatFormatting.DARK_GRAY;
      }

      return chunkPrefix;
   }

   public static void printDiagnosticData(EntityPlayer player) {
      double digamma = (int)(HbmLivingProps.getDigamma(player) * 100.0F) / 100.0;
      double halflife = (int)((1.0 - Math.pow(0.5, digamma)) * 10000.0) / 100.0;
      player.addChatMessage(
         new ChatComponentText("===== \u03dc ")
            .appendSibling(new ChatComponentTranslation("digamma.title", new Object[0]))
            .appendSibling(new ChatComponentText(" \u03dc ====="))
            .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.DARK_PURPLE))
      );
      player.addChatMessage(
         new ChatComponentTranslation("digamma.playerDigamma", new Object[0])
            .appendSibling(new ChatComponentText(EnumChatFormatting.RED + " " + digamma + " DRX"))
            .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.LIGHT_PURPLE))
      );
      player.addChatMessage(
         new ChatComponentTranslation("digamma.playerHealth", new Object[0])
            .appendSibling(new ChatComponentText(EnumChatFormatting.RED + " " + halflife + "%"))
            .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.LIGHT_PURPLE))
      );
      player.addChatMessage(
         new ChatComponentTranslation("digamma.playerRes", new Object[0])
            .appendSibling(new ChatComponentText(EnumChatFormatting.BLUE + " N/A"))
            .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.LIGHT_PURPLE))
      );
   }

   public static boolean contaminate(EntityLivingBase entity, ContaminationUtil.HazardType hazard, ContaminationUtil.ContaminationType cont, float amount) {
      if (hazard == ContaminationUtil.HazardType.RADIATION) {
         float radEnv = HbmLivingProps.getRadEnv(entity);
         HbmLivingProps.setRadEnv(entity, radEnv + amount);
      }

      if (entity instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)entity;
         switch (cont) {
            case FARADAY:
               if (ArmorUtil.checkForFaraday(player)) {
                  return false;
               }
               break;
            case HAZMAT:
               if (ArmorUtil.checkForHazmat(player)) {
                  return false;
               }
               break;
            case HAZMAT2:
               if (ArmorUtil.checkForHaz2(player)) {
                  return false;
               }
               break;
            case DIGAMMA:
               if (ArmorUtil.checkForDigamma(player)) {
                  return false;
               }

               if (ArmorUtil.checkForDigamma2(player)) {
                  return false;
               }
               break;
            case DIGAMMA2:
               if (ArmorUtil.checkForDigamma2(player)) {
                  return false;
               }
         }

         if (player.capabilities.isCreativeMode && cont != ContaminationUtil.ContaminationType.NONE && cont != ContaminationUtil.ContaminationType.DIGAMMA2) {
            return false;
         }

         if (player.ticksExisted < 200) {
            return false;
         }
      }

      if (hazard == ContaminationUtil.HazardType.RADIATION && isRadImmune(entity)) {
         return false;
      } else {
         switch (hazard) {
            case RADIATION:
               HbmLivingProps.incrementRadiation(
                  entity, amount * (cont == ContaminationUtil.ContaminationType.RAD_BYPASS ? 1.0F : calculateRadiationMod(entity))
               );
               break;
            case DIGAMMA:
               HbmLivingProps.incrementDigamma(entity, amount);
         }

         return true;
      }
   }

   public static enum ContaminationType {
      FARADAY,
      HAZMAT,
      HAZMAT2,
      DIGAMMA,
      DIGAMMA2,
      CREATIVE,
      RAD_BYPASS,
      NONE;
   }

   public static enum HazardType {
      RADIATION,
      DIGAMMA;
   }
}
