package com.hbm.items.armor;

import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.model.ModelArmorRPA;
import com.hbm.render.tileentity.IItemRendererProvider;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class ArmorRPA extends ArmorFSBPowered implements IItemRendererProvider, IPAWeaponsProvider {
   @SideOnly(Side.CLIENT)
   ModelArmorRPA[] models;
   public static final ArmorRPAMelee meleeComponent = new ArmorRPAMelee();

   public ArmorRPA(ArmorMaterial material, int slot, String texture, long maxPower, long chargeRate, long consumption, long drain) {
      super(material, slot, texture, maxPower, chargeRate, consumption, drain);
   }

   @SideOnly(Side.CLIENT)
   public ModelBiped getArmorModel(EntityLivingBase entityLiving, ItemStack itemStack, int armorSlot) {
      if (this.models == null) {
         this.models = new ModelArmorRPA[4];

         for (int i = 0; i < 4; i++) {
            this.models[i] = new ModelArmorRPA(i);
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
            if (ArmorRPA.this.armorType == 1) {
               GL11.glTranslated(0.0, 0.25, 0.0);
            }

            ArmorFSB.renderStandard(
               ResourceManager.armor_remnant,
               ArmorRPA.this.armorType,
               ResourceManager.rpa_helmet,
               ResourceManager.rpa_chest,
               ResourceManager.rpa_arm,
               ResourceManager.rpa_leg,
               "Head",
               "Body,Fan,Glow",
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

   @Override
   public IPAMelee getMeleeComponent(EntityPlayer entity) {
      return hasFSBArmorIgnoreCharge(entity) ? meleeComponent : null;
   }

   @Override
   public IPARanged getRangedComponent(EntityPlayer entity) {
      return null;
   }
}
