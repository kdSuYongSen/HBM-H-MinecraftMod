package com.hbm.items.armor;

import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.model.ModelArmorTaurun;
import com.hbm.render.tileentity.IItemRendererProvider;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class ArmorTaurun extends ArmorFSB implements IItemRendererProvider {
   @SideOnly(Side.CLIENT)
   ModelArmorTaurun[] models;

   public ArmorTaurun(ArmorMaterial material, int slot, String texture) {
      super(material, slot, texture);
      this.setMaxDamage(0);
   }

   @SideOnly(Side.CLIENT)
   public ModelBiped getArmorModel(EntityLivingBase entityLiving, ItemStack itemStack, int armorSlot) {
      if (this.models == null) {
         this.models = new ModelArmorTaurun[4];

         for (int i = 0; i < 4; i++) {
            this.models[i] = new ModelArmorTaurun(i);
         }
      }

      return this.models[armorSlot];
   }

   @Override
   public Item getItemForRenderer() {
      return this;
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            if (ArmorTaurun.this.armorType == 0) {
               GL11.glTranslated(0.0, 1.0, 0.0);
            }

            if (ArmorTaurun.this.armorType == 1) {
               GL11.glTranslated(0.0, 1.5, 0.0);
            }

            ArmorFSB.setupRenderInv();
         }

         @Override
         public void renderNonInv() {
            ArmorFSB.setupRenderNonInv();
         }

         @Override
         public void renderCommon() {
            ArmorFSB.renderStandard(
               ResourceManager.armor_taurun,
               ArmorTaurun.this.armorType,
               ResourceManager.taurun_helmet,
               ResourceManager.taurun_chest,
               ResourceManager.taurun_arm,
               ResourceManager.taurun_leg,
               "Helmet",
               "Chest",
               "LeftArm",
               "RightArm",
               "LeftLeg",
               "RightLeg",
               "LeftBoot",
               "RightBoot"
            );
         }
      };
   }
}
