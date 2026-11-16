package com.hbm.items.armor;

import com.hbm.items.ModItems;
import com.hbm.util.ArmorUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class ArmorEuphemium extends ItemArmor {
   public ArmorEuphemium(ArmorMaterial armorMaterial, int armorType) {
      super(armorMaterial, 0, armorType);
      this.setCreativeTab(null);
   }

   public String getArmorTexture(ItemStack stack, Entity entity, int slot, String layer) {
      if (stack.getItem().equals(ModItems.euphemium_helmet)
         || stack.getItem().equals(ModItems.euphemium_plate)
         || stack.getItem().equals(ModItems.euphemium_boots)) {
         return "hbm:textures/armor/euphemium_1.png";
      } else {
         return stack.getItem().equals(ModItems.euphemium_legs) ? "hbm:textures/armor/euphemium_2.png" : null;
      }
   }

   public void onArmorTick(World world, EntityPlayer player, ItemStack armor) {
      if (player instanceof EntityPlayer
         && ArmorUtil.checkArmor(player, ModItems.euphemium_helmet, ModItems.euphemium_plate, ModItems.euphemium_legs, ModItems.euphemium_boots)) {
         player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 5, 127, true));
         player.addPotionEffect(new PotionEffect(Potion.resistance.id, 5, 127, true));
         player.addPotionEffect(new PotionEffect(Potion.fireResistance.id, 5, 127, true));
         player.addPotionEffect(new PotionEffect(Potion.field_76443_y.id, 5, 127, true));
         if (player.motionY < -0.25) {
            player.motionY = -0.25;
            player.fallDistance = 0.0F;
         }
      }
   }

   public EnumRarity getRarity(ItemStack p_77613_1_) {
      return EnumRarity.epic;
   }

   public void setDamage(ItemStack stack, int damage) {
   }
}
