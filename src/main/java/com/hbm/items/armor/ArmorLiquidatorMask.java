package com.hbm.items.armor;

import api.hbm.item.IGasMask;
import com.hbm.util.ArmorRegistry;
import com.hbm.util.ArmorUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.world.World;

public class ArmorLiquidatorMask extends ArmorLiquidator implements IGasMask {
   public ArmorLiquidatorMask(ArmorMaterial material, int slot, String texture) {
      super(material, slot, texture);
   }

   @Override
   public ArrayList<ArmorRegistry.HazardClass> getBlacklist(ItemStack stack, EntityLivingBase entity) {
      return new ArrayList<>();
   }

   @Override
   public ItemStack getFilter(ItemStack stack, EntityLivingBase entity) {
      return ArmorUtil.getGasMaskFilter(stack);
   }

   @Override
   public void installFilter(ItemStack stack, EntityLivingBase entity, ItemStack filter) {
      ArmorUtil.installGasMaskFilter(stack, filter);
   }

   @Override
   public void damageFilter(ItemStack stack, EntityLivingBase entity, int damage) {
      ArmorUtil.damageGasMaskFilter(stack, damage);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      ArmorUtil.addGasMaskTooltip(stack, player, list, ext);
   }

   @Override
   public boolean isFilterApplicable(ItemStack stack, EntityLivingBase entity, ItemStack filter) {
      return true;
   }

   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      if (player.isSneaking()) {
         ItemStack filter = this.getFilter(stack, player);
         if (filter != null) {
            ArmorUtil.removeFilter(stack);
            if (!player.inventory.addItemStackToInventory(filter)) {
               player.dropPlayerItemWithRandomChoice(filter, true);
            }

            return stack;
         }
      }

      return super.onItemRightClick(stack, world, player);
   }
}
