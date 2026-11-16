package com.hbm.items.armor;

import com.google.common.collect.Multimap;
import com.hbm.extprop.HbmLivingProps;
import com.hbm.handler.ArmorModHandler;
import com.hbm.items.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

public class ItemModInsert extends ItemArmorMod {
   float damageMod;
   float projectileMod;
   float explosionMod;
   float speed;

   public ItemModInsert(int durability, float damageMod, float projectileMod, float explosionMod, float speed) {
      super(6, false, true, false, false);
      this.damageMod = damageMod;
      this.projectileMod = projectileMod;
      this.explosionMod = explosionMod;
      this.speed = speed;
      this.setMaxDamage(durability);
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      if (this.damageMod != 1.0F) {
         list.add(EnumChatFormatting.RED + (this.damageMod < 1.0F ? "-" : "+") + Math.abs(Math.round((1.0F - this.damageMod) * 100.0F)) + "% damage");
      }

      if (this.projectileMod != 1.0F) {
         list.add(EnumChatFormatting.YELLOW + "-" + Math.round((1.0F - this.projectileMod) * 100.0F) + "% projectile damage");
      }

      if (this.explosionMod != 1.0F) {
         list.add(EnumChatFormatting.YELLOW + "-" + Math.round((1.0F - this.explosionMod) * 100.0F) + "% explosion damage");
      }

      if (this.speed != 1.0F) {
         list.add(EnumChatFormatting.BLUE + "-" + Math.round((1.0F - this.speed) * 100.0F) + "% speed");
      }

      if (this == ModItems.insert_polonium) {
         list.add(EnumChatFormatting.DARK_RED + "+100 RAD/s");
      }

      list.add(stack.getMaxDamage() - stack.getItemDamage() + "/" + stack.getMaxDamage() + "HP");
      list.add("");
      super.addInformation(stack, player, list, bool);
   }

   @Override
   public void addDesc(List list, ItemStack stack, ItemStack armor) {
      List<String> desc = new ArrayList<>();
      if (this.damageMod != 1.0F) {
         desc.add((this.damageMod < 1.0F ? "-" : "+") + Math.abs(Math.round((1.0F - this.damageMod) * 100.0F)) + "% dmg");
      }

      if (this.projectileMod != 1.0F) {
         desc.add("-" + Math.round((1.0F - this.projectileMod) * 100.0F) + "% proj");
      }

      if (this.explosionMod != 1.0F) {
         desc.add("-" + Math.round((1.0F - this.explosionMod) * 100.0F) + "% exp");
      }

      if (this.explosionMod != 1.0F) {
         desc.add("-" + Math.round((1.0F - this.speed) * 100.0F) + "% speed");
      }

      if (this == ModItems.insert_polonium) {
         desc.add("+100 RAD/s");
      }

      String join = String.join(" / ", desc);
      list.add(EnumChatFormatting.DARK_PURPLE + "  " + stack.getDisplayName() + " (" + join + " / " + (stack.getMaxDamage() - stack.getItemDamage()) + "HP)");
   }

   @Override
   public void modDamage(LivingHurtEvent event, ItemStack armor) {
      event.ammount = event.ammount * this.damageMod;
      if (event.source.isProjectile()) {
         event.ammount = event.ammount * this.projectileMod;
      }

      if (event.source.isExplosion()) {
         event.ammount = event.ammount * this.explosionMod;
      }

      ItemStack insert = ArmorModHandler.pryMods(armor)[6];
      if (insert != null) {
         insert.setItemDamage(insert.getItemDamage() + 1);
         if (!event.entity.worldObj.isRemote && this == ModItems.insert_era) {
            event.entity
               .worldObj
               .newExplosion(
                  event.entity, event.entity.posX, event.entity.posY - event.entity.yOffset + event.entity.height * 0.5, event.entity.posZ, 0.05F, false, false
               );
         }

         if (insert.getItemDamage() >= insert.getMaxDamage()) {
            ArmorModHandler.removeMod(armor, 6);
         } else {
            ArmorModHandler.applyMod(armor, insert);
         }
      }
   }

   @Override
   public void modUpdate(EntityLivingBase entity, ItemStack armor) {
      if (!entity.worldObj.isRemote && this == ModItems.insert_polonium) {
         HbmLivingProps.incrementRadiation(entity, 100.0F);
      }
   }

   @Override
   public Multimap getModifiers(ItemStack armor) {
      if (this.speed == 1.0F) {
         return null;
      } else {
         Multimap multimap = super.getAttributeModifiers(armor);
         multimap.put(
            SharedMonsterAttributes.movementSpeed.getAttributeUnlocalizedName(),
            new AttributeModifier(ArmorModHandler.UUIDs[((ItemArmor)armor.getItem()).armorType], "NTM Armor Mod Speed", -1.0F + this.speed, 2)
         );
         return multimap;
      }
   }
}
