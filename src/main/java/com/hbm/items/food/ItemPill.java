package com.hbm.items.food;

import com.hbm.config.VersatileConfig;
import com.hbm.extprop.HbmLivingProps;
import com.hbm.items.ModItems;
import com.hbm.lib.ModDamageSource;
import com.hbm.potion.HbmPotion;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class ItemPill extends ItemFood {
   Random rand = new Random();

   public ItemPill(int hunger) {
      super(hunger, false);
      this.setAlwaysEdible();
   }

   protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
      if (!world.isRemote) {
         VersatileConfig.applyPotionSickness(player, 5);
         if (this == ModItems.pill_iodine) {
            player.removePotionEffect(Potion.blindness.id);
            player.removePotionEffect(Potion.confusion.id);
            player.removePotionEffect(Potion.digSlowdown.id);
            player.removePotionEffect(Potion.hunger.id);
            player.removePotionEffect(Potion.moveSlowdown.id);
            player.removePotionEffect(Potion.poison.id);
            player.removePotionEffect(Potion.weakness.id);
            player.removePotionEffect(Potion.wither.id);
            player.removePotionEffect(HbmPotion.radiation.id);
         }

         if (this == ModItems.plan_c) {
            for (int i = 0; i < 10; i++) {
               player.attackEntityFrom(this.rand.nextBoolean() ? ModDamageSource.euthanizedSelf : ModDamageSource.euthanizedSelf2, 1000.0F);
            }
         }

         if (this == ModItems.pill_red) {
            player.addPotionEffect(new PotionEffect(HbmPotion.death.id, 72000, 0));
         }

         if (this == ModItems.radx) {
            player.addPotionEffect(new PotionEffect(HbmPotion.radx.id, 3600, 0));
         }

         if (this == ModItems.siox) {
            HbmLivingProps.setAsbestos(player, 0);
            HbmLivingProps.setBlackLung(player, Math.min(HbmLivingProps.getBlackLung(player), 28800));
         }

         if (this == ModItems.pill_herbal) {
            HbmLivingProps.setAsbestos(player, 0);
            HbmLivingProps.setBlackLung(player, Math.min(HbmLivingProps.getBlackLung(player), 28800));
            HbmLivingProps.incrementRadiation(player, -100.0F);
            player.addPotionEffect(new PotionEffect(Potion.confusion.id, 200, 0));
            player.addPotionEffect(new PotionEffect(Potion.weakness.id, 12000, 2));
            player.addPotionEffect(new PotionEffect(Potion.digSlowdown.id, 12000, 2));
            player.addPotionEffect(new PotionEffect(Potion.poison.id, 100, 2));
            PotionEffect eff = new PotionEffect(HbmPotion.potionsickness.id, 12000);
            eff.setCurativeItems(new ArrayList());
            player.addPotionEffect(eff);
         }

         if (this == ModItems.xanax) {
            float digamma = HbmLivingProps.getDigamma(player);
            HbmLivingProps.setDigamma(player, Math.max(digamma - 0.5F, 0.0F));
         }

         if (this == ModItems.chocolate) {
            if (this.rand.nextInt(25) == 0) {
               player.attackEntityFrom(ModDamageSource.overdose, 1000.0F);
            }

            player.addPotionEffect(new PotionEffect(Potion.digSpeed.id, 1200, 3));
            player.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 1200, 3));
            player.addPotionEffect(new PotionEffect(Potion.jump.id, 1200, 3));
         }

         if (this == ModItems.fmn) {
            float digamma = HbmLivingProps.getDigamma(player);
            HbmLivingProps.setDigamma(player, Math.min(digamma, 2.0F));
            player.addPotionEffect(new PotionEffect(Potion.blindness.id, 60, 0));
         }

         if (this == ModItems.five_htp) {
            HbmLivingProps.setDigamma(player, 0.0F);
            player.addPotionEffect(new PotionEffect(HbmPotion.stability.id, 12000, 0));
         }
      }
   }

   public void addInformation(ItemStack itemstack, EntityPlayer player, List list, boolean bool) {
      String unloc = this.getUnlocalizedName() + ".desc";
      String loc = I18nUtil.resolveKey(unloc);
      if (!unloc.equals(loc)) {
         String[] locs = loc.split("\\$");

         for (String s : locs) {
            list.add(s);
         }
      }
   }

   public int getMaxItemUseDuration(ItemStack p_77626_1_) {
      return 10;
   }

   public ItemStack onItemRightClick(ItemStack p_77659_1_, World p_77659_2_, EntityPlayer p_77659_3_) {
      if (!VersatileConfig.hasPotionSickness(p_77659_3_)) {
         p_77659_3_.setItemInUse(p_77659_1_, this.getMaxItemUseDuration(p_77659_1_));
      }

      return p_77659_1_;
   }
}
