package com.hbm.items.armor;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.hbm.handler.ArmorModHandler;
import com.hbm.items.ModItems;
import com.hbm.render.model.ModelM65;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class ArmorLiquidator extends ArmorFSB {
   private ModelM65 model;
   private ResourceLocation hazmatBlur = new ResourceLocation("hbm:textures/misc/overlay_dark.png");

   public ArmorLiquidator(ArmorMaterial material, int slot, String texture) {
      super(material, slot, texture);
   }

   @SideOnly(Side.CLIENT)
   public ModelBiped getArmorModel(EntityLivingBase entityLiving, ItemStack itemStack, int armorSlot) {
      if (this == ModItems.liquidator_helmet && armorSlot == 0) {
         if (this.model == null) {
            this.model = new ModelM65();
         }

         return this.model;
      } else {
         return super.getArmorModel(entityLiving, itemStack, armorSlot);
      }
   }

   public Multimap getItemAttributeModifiers() {
      Multimap multimap = HashMultimap.create();
      multimap.put(
         SharedMonsterAttributes.knockbackResistance.getAttributeUnlocalizedName(),
         new AttributeModifier(ArmorModHandler.fixedUUIDs[this.armorType], "Armor modifier", 100.0, 0)
      );
      multimap.put(
         SharedMonsterAttributes.movementSpeed.getAttributeUnlocalizedName(),
         new AttributeModifier(ArmorModHandler.fixedUUIDs[this.armorType], "Armor modifier", -0.1, 1)
      );
      return multimap;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void renderHelmetOverlay(
      ItemStack stack, EntityPlayer player, ScaledResolution resolution, float partialTicks, boolean hasScreen, int mouseX, int mouseY
   ) {
      GL11.glEnable(3042);
      GL11.glDisable(2929);
      GL11.glDepthMask(false);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDisable(3008);
      Minecraft.getMinecraft().getTextureManager().bindTexture(this.hazmatBlur);
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();
      tessellator.addVertexWithUV(0.0, resolution.getScaledHeight(), -90.0, 0.0, 1.0);
      tessellator.addVertexWithUV(resolution.getScaledWidth(), resolution.getScaledHeight(), -90.0, 1.0, 1.0);
      tessellator.addVertexWithUV(resolution.getScaledWidth(), 0.0, -90.0, 1.0, 0.0);
      tessellator.addVertexWithUV(0.0, 0.0, -90.0, 0.0, 0.0);
      tessellator.draw();
      GL11.glDepthMask(true);
      GL11.glEnable(2929);
      GL11.glEnable(3008);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }
}
