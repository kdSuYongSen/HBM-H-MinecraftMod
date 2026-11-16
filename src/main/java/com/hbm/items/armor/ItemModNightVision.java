package com.hbm.items.armor;

import com.hbm.extprop.HbmPlayerProps;
import com.hbm.util.i18n.I18nUtil;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumChatFormatting;

public class ItemModNightVision extends ItemArmorMod {
   private static final String NIGHT_VISION_ACTIVE_NBT_KEY = "ITEM_MOD_NV_ACTIVE";

   public ItemModNightVision() {
      super(0, true, false, false, false);
   }

   @Override
   public void addInformation(ItemStack itemstack, EntityPlayer player, List list, boolean bool) {
      list.add(EnumChatFormatting.AQUA + I18nUtil.format("item.night_vision.description.item"));
      list.add("");
      super.addInformation(itemstack, player, list, bool);
   }

   @Override
   public void addDesc(List list, ItemStack stack, ItemStack armor) {
      list.add(EnumChatFormatting.YELLOW + I18nUtil.format("item.night_vision.description.in_armor", stack.getDisplayName()));
   }

   @Override
   public void modUpdate(EntityLivingBase entity, ItemStack armor) {
      if (!entity.worldObj.isRemote
         && entity instanceof EntityPlayer
         && armor.getItem() instanceof ArmorFSBPowered
         && ArmorFSBPowered.hasFSBArmor((EntityPlayer)entity)) {
         if (HbmPlayerProps.getData((EntityPlayer)entity).enableHUD) {
            entity.addPotionEffect(new PotionEffect(Potion.nightVision.id, 300, 0));
            if (!armor.hasTagCompound()) {
               armor.setTagCompound(new NBTTagCompound());
            }

            if (!armor.getTagCompound().hasKey("ITEM_MOD_NV_ACTIVE")) {
               armor.getTagCompound().setBoolean("ITEM_MOD_NV_ACTIVE", true);
            }

            if (entity.getRNG().nextInt(200) == 0) {
               armor.damageItem(1, entity);
            }
         } else if (armor.hasTagCompound() && armor.getTagCompound().hasKey("ITEM_MOD_NV_ACTIVE")) {
            entity.removePotionEffect(Potion.nightVision.id);
            armor.getTagCompound().removeTag("ITEM_MOD_NV_ACTIVE");
         }
      }
   }
}
