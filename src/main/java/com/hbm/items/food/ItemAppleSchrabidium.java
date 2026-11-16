package com.hbm.items.food;

import com.hbm.items.ModItems;
import com.hbm.lib.ModDamageSource;
import com.hbm.potion.HbmPotion;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class ItemAppleSchrabidium extends ItemFood {
   public ItemAppleSchrabidium(int p_i45339_1_, float p_i45339_2_, boolean p_i45339_3_) {
      super(p_i45339_1_, p_i45339_2_, p_i45339_3_);
      this.setHasSubtypes(true);
      this.setAlwaysEdible();
   }

   @SideOnly(Side.CLIENT)
   public boolean hasEffect(ItemStack p_77636_1_) {
      return p_77636_1_.getItemDamage() == 2;
   }

   protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
      if (!world.isRemote) {
         if (stack.getItem() == ModItems.apple_schrabidium) {
            if (stack.getItemDamage() == 0) {
               player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 600, 4));
               player.addPotionEffect(new PotionEffect(Potion.resistance.id, 6000, 0));
               player.addPotionEffect(new PotionEffect(Potion.fireResistance.id, 6000, 0));
            }

            if (stack.getItemDamage() == 1) {
               player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 1200, 4));
               player.addPotionEffect(new PotionEffect(Potion.resistance.id, 1200, 4));
               player.addPotionEffect(new PotionEffect(Potion.fireResistance.id, 1200, 0));
               player.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 1200, 4));
               player.addPotionEffect(new PotionEffect(Potion.digSpeed.id, 1200, 2));
               player.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 1200, 2));
               player.addPotionEffect(new PotionEffect(Potion.jump.id, 1200, 4));
               player.addPotionEffect(new PotionEffect(Potion.field_76434_w.id, 1200, 9));
               player.addPotionEffect(new PotionEffect(Potion.field_76444_x.id, 1200, 4));
               player.addPotionEffect(new PotionEffect(Potion.field_76443_y.id, 1200, 9));
            }

            if (stack.getItemDamage() == 2) {
               player.addPotionEffect(new PotionEffect(Potion.regeneration.id, Integer.MAX_VALUE, 4));
               player.addPotionEffect(new PotionEffect(Potion.resistance.id, Integer.MAX_VALUE, 1));
               player.addPotionEffect(new PotionEffect(Potion.fireResistance.id, Integer.MAX_VALUE, 0));
               player.addPotionEffect(new PotionEffect(Potion.damageBoost.id, Integer.MAX_VALUE, 9));
               player.addPotionEffect(new PotionEffect(Potion.digSpeed.id, Integer.MAX_VALUE, 4));
               player.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, Integer.MAX_VALUE, 3));
               player.addPotionEffect(new PotionEffect(Potion.jump.id, Integer.MAX_VALUE, 4));
               player.addPotionEffect(new PotionEffect(Potion.field_76434_w.id, Integer.MAX_VALUE, 24));
               player.addPotionEffect(new PotionEffect(Potion.field_76444_x.id, Integer.MAX_VALUE, 14));
               player.addPotionEffect(new PotionEffect(Potion.field_76443_y.id, Integer.MAX_VALUE, 99));
            }
         }

         if (stack.getItem() == ModItems.apple_lead) {
            if (stack.getItemDamage() == 0) {
               player.addPotionEffect(new PotionEffect(HbmPotion.lead.id, 300, 2));
            }

            if (stack.getItemDamage() == 1) {
               player.addPotionEffect(new PotionEffect(HbmPotion.lead.id, 1200, 4));
            }

            if (stack.getItemDamage() == 2) {
               player.attackEntityFrom(ModDamageSource.lead, 500.0F);
            }
         }
      }
   }

   public EnumRarity getRarity(ItemStack p_77613_1_) {
      if (p_77613_1_.getItemDamage() == 0) {
         return EnumRarity.uncommon;
      } else if (p_77613_1_.getItemDamage() == 1) {
         return EnumRarity.rare;
      } else {
         return p_77613_1_.getItemDamage() == 2 ? EnumRarity.epic : EnumRarity.common;
      }
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item p_150895_1_, CreativeTabs p_150895_2_, List p_150895_3_) {
      p_150895_3_.add(new ItemStack(p_150895_1_, 1, 0));
      p_150895_3_.add(new ItemStack(p_150895_1_, 1, 1));
      p_150895_3_.add(new ItemStack(p_150895_1_, 1, 2));
   }
}
