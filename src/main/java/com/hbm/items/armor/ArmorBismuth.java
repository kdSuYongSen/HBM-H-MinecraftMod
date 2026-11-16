package com.hbm.items.armor;

import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.model.ModelArmorBismuth;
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

public class ArmorBismuth extends ArmorFSB implements IItemRendererProvider {
   @SideOnly(Side.CLIENT)
   ModelArmorBismuth[] models;

   public ArmorBismuth(ArmorMaterial material, int slot, String texture) {
      super(material, slot, texture);
   }

   @SideOnly(Side.CLIENT)
   public ModelBiped getArmorModel(EntityLivingBase entityLiving, ItemStack itemStack, int armorSlot) {
      if (this.models == null) {
         this.models = new ModelArmorBismuth[4];

         for (int i = 0; i < 4; i++) {
            this.models[i] = new ModelArmorBismuth(i);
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
            ArmorFSB.setupRenderInv();
         }

         @Override
         public void renderNonInv() {
            ArmorFSB.setupRenderNonInv();
         }

         @Override
         public void renderCommon() {
            if (ArmorBismuth.this.armorType == 0) {
               GL11.glTranslated(0.0, -0.5, 0.0);
               GL11.glScaled(0.625, 0.625, 0.625);
            }

            if (ArmorBismuth.this.armorType == 1) {
               GL11.glScaled(0.875, 0.875, 0.875);
            }

            GL11.glDisable(2884);
            ArmorFSB.renderStandard(
               ResourceManager.armor_bismuth,
               ArmorBismuth.this.armorType,
               ResourceManager.armor_bismuth_tex,
               ResourceManager.armor_bismuth_tex,
               ResourceManager.armor_bismuth_tex,
               ResourceManager.armor_bismuth_tex,
               "Head",
               "Body",
               "LeftArm",
               "RightArm",
               "LeftLeg",
               "RightLeg",
               "LeftFoot",
               "RightFoot"
            );
            GL11.glEnable(2884);
         }
      };
   }
}
