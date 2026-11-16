package com.hbm.potion;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.PotionConfig;
import com.hbm.config.ServerConfig;
import com.hbm.entity.mob.EntityCreeperTainted;
import com.hbm.entity.mob.EntityTaintCrab;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.extprop.HbmLivingProps;
import com.hbm.items.ModItems;
import com.hbm.lib.ModDamageSource;
import com.hbm.util.ContaminationUtil;
import cpw.mods.fml.relauncher.ReflectionHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.lang.reflect.Field;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.util.ResourceLocation;

public class HbmPotion extends Potion {
   public static HbmPotion taint;
   public static HbmPotion radiation;
   public static HbmPotion bang;
   public static HbmPotion mutation;
   public static HbmPotion radx;
   public static HbmPotion lead;
   public static HbmPotion radaway;
   public static HbmPotion phosphorus;
   public static HbmPotion stability;
   public static HbmPotion potionsickness;
   public static HbmPotion death;

   public HbmPotion(int id, boolean isBad, int color) {
      super(id, isBad, color);
   }

   public static void init() {
      taint = registerPotion(PotionConfig.taintID, true, 8388736, "potion.hbm_taint", 0, 0);
      radiation = registerPotion(PotionConfig.radiationID, true, 8700200, "potion.hbm_radiation", 1, 0);
      bang = registerPotion(PotionConfig.bangID, true, 1118481, "potion.hbm_bang", 3, 0);
      mutation = registerPotion(PotionConfig.mutationID, false, 8388736, "potion.hbm_mutation", 2, 0);
      radx = registerPotion(PotionConfig.radxID, false, 12274432, "potion.hbm_radx", 5, 0);
      lead = registerPotion(PotionConfig.leadID, true, 7763586, "potion.hbm_lead", 6, 0);
      radaway = registerPotion(PotionConfig.radawayID, false, 12274432, "potion.hbm_radaway", 7, 0);
      phosphorus = registerPotion(PotionConfig.phosphorusID, true, 16776960, "potion.hbm_phosphorus", 1, 1);
      stability = registerPotion(PotionConfig.stabilityID, false, 13684944, "potion.hbm_stability", 2, 1);
      potionsickness = registerPotion(PotionConfig.potionsicknessID, false, 16744576, "potion.hbm_potionsickness", 3, 1);
      death = registerPotion(PotionConfig.deathID, false, 1118481, "potion.hbm_death", 4, 1);
   }

   public static HbmPotion registerPotion(int id, boolean isBad, int color, String name, int x, int y) {
      if (id >= Potion.potionTypes.length) {
         Potion[] newArray = new Potion[Math.max(256, id)];
         System.arraycopy(Potion.potionTypes, 0, newArray, 0, Potion.potionTypes.length);
         Field field = ReflectionHelper.findField(Potion.class, new String[]{"field_76425_a", "potionTypes"});
         field.setAccessible(true);

         try {
            Field modfield = Field.class.getDeclaredField("modifiers");
            modfield.setAccessible(true);
            modfield.setInt(field, field.getModifiers() & -17);
            field.set(null, newArray);
         } catch (Exception var9) {
         }
      }

      HbmPotion effect = new HbmPotion(id, isBad, color);
      effect.setPotionName(name);
      effect.setIconIndex(x, y);
      return effect;
   }

   @SideOnly(Side.CLIENT)
   public int getStatusIconIndex() {
      ResourceLocation loc = new ResourceLocation("hbm", "textures/gui/potions.png");
      Minecraft.getMinecraft().renderEngine.bindTexture(loc);
      return super.getStatusIconIndex();
   }

   public void performEffect(EntityLivingBase entity, int level) {
      if (!entity.worldObj.isRemote) {
         if (this == taint) {
            if (!(entity instanceof EntityCreeperTainted) && !(entity instanceof EntityTaintCrab) && entity.worldObj.rand.nextInt(40) == 0) {
               entity.attackEntityFrom(ModDamageSource.taint, level + 1);
            }

            if (ServerConfig.ENTITY_TAINT_TRAILS.get() && !entity.worldObj.isRemote) {
               int x = (int)Math.floor(entity.posX);
               int y = (int)Math.floor(entity.posY);
               int z = (int)Math.floor(entity.posZ);
               Block b = entity.worldObj.getBlock(x, y - 1, z);
               if (y > 1 && b.isNormalCube() && !b.isAir(entity.worldObj, x, y - 1, z)) {
                  entity.worldObj.setBlock(x, y - 1, z, ModBlocks.taint, 14, 2);
               }
            }
         }

         if (this == radiation) {
            ContaminationUtil.contaminate(entity, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.CREATIVE, (level + 1.0F) * 0.05F);
         }

         if (this == radaway) {
            HbmLivingProps.incrementRadiation(entity, -(level + 1));
         }

         if (this == bang) {
            entity.attackEntityFrom(ModDamageSource.bang, 1000.0F);
            entity.setHealth(0.0F);
            if (!(entity instanceof EntityPlayer)) {
               entity.setDead();
            }

            entity.worldObj.playSoundEffect(entity.posX, entity.posY, entity.posZ, "hbm:weapon.laserBang", 100.0F, 1.0F);
            ExplosionLarge.spawnParticles(entity.worldObj, entity.posX, entity.posY, entity.posZ, 10);
            if (entity instanceof EntityCow) {
               EntityCow cow = (EntityCow)entity;
               int toDrop = cow.isChild() ? 10 : 3;
               cow.entityDropItem(new ItemStack(ModItems.cheese, toDrop), 1.0F);
            }
         }

         if (this == lead) {
            entity.attackEntityFrom(ModDamageSource.lead, level + 1);
         }

         if (this == phosphorus) {
            entity.setFire(1);
         }
      }
   }

   public boolean isReady(int par1, int par2) {
      if (this == taint) {
         return par1 % 2 == 0;
      } else if (this == radiation || this == radaway || this == phosphorus) {
         return true;
      } else if (this == bang) {
         return par1 <= 10;
      } else if (this == lead) {
         int k = 60;
         return k > 0 ? par1 % k == 0 : true;
      } else {
         return false;
      }
   }

   public static boolean getIsBadEffect(Potion potion) {
      try {
         Field isBadEffect = ReflectionHelper.findField(Potion.class, new String[]{"isBadEffect", "field_76418_K"});
         return isBadEffect.getBoolean(potion);
      } catch (Exception var3) {
         return false;
      }
   }
}
