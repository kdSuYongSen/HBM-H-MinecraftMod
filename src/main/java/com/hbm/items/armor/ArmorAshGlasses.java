package com.hbm.items.armor;

import com.hbm.render.model.ModelGlasses;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemArmor.ArmorMaterial;

public class ArmorAshGlasses extends ItemArmor {
   @SideOnly(Side.CLIENT)
   private ModelGlasses modelGoggles;
   @SideOnly(Side.CLIENT)
   ModelGlasses model;

   public ArmorAshGlasses(ArmorMaterial armorMaterial, int armorType) {
      super(armorMaterial, 0, armorType);
   }

   @SideOnly(Side.CLIENT)
   public ModelBiped getArmorModel(EntityLivingBase entityLiving, ItemStack itemStack, int armorSlot) {
      if (this.model == null) {
         this.model = new ModelGlasses(0);
      }

      return this.model;
   }
}
