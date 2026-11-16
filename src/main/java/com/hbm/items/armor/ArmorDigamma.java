package com.hbm.items.armor;

import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.model.ModelArmorDigamma;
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

public class ArmorDigamma extends ArmorFSBPowered implements IItemRendererProvider {
   @SideOnly(Side.CLIENT)
   ModelArmorDigamma[] models;

   public ArmorDigamma(ArmorMaterial material, int slot, String texture, long maxPower, long chargeRate, long consumption, long drain) {
      super(material, slot, texture, maxPower, chargeRate, consumption, drain);
   }

   @SideOnly(Side.CLIENT)
   public ModelBiped getArmorModel(EntityLivingBase entityLiving, ItemStack itemStack, int armorSlot) {
      if (this.models == null) {
         this.models = new ModelArmorDigamma[4];

         for (int i = 0; i < 4; i++) {
            this.models[i] = new ModelArmorDigamma(i);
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
            if (ArmorDigamma.this.armorType == 0) {
               GL11.glScaled(0.875, 0.875, 0.875);
               GL11.glTranslated(0.0, -2.0, 0.0);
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
               ResourceManager.armor_fau,
               ArmorDigamma.this.armorType,
               ResourceManager.fau_helmet,
               ResourceManager.fau_chest,
               ResourceManager.fau_arm,
               ResourceManager.fau_leg,
               "Head",
               "Body,Cassette",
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
