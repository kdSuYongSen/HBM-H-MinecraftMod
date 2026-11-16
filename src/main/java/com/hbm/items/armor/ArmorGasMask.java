package com.hbm.items.armor;

import api.hbm.item.IGasMask;
import com.hbm.items.ModItems;
import com.hbm.render.model.ModelGasMask;
import com.hbm.render.model.ModelM65;
import com.hbm.util.ArmorRegistry;
import com.hbm.util.ArmorUtil;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

public class ArmorGasMask extends ItemArmor implements IGasMask {
   @SideOnly(Side.CLIENT)
   private ModelGasMask modelGas;
   @SideOnly(Side.CLIENT)
   private ModelM65 modelM65;
   private ResourceLocation[] googleBlur = new ResourceLocation[]{
      new ResourceLocation("hbm:textures/misc/overlay_goggles_0.png"),
      new ResourceLocation("hbm:textures/misc/overlay_goggles_1.png"),
      new ResourceLocation("hbm:textures/misc/overlay_goggles_2.png"),
      new ResourceLocation("hbm:textures/misc/overlay_goggles_3.png"),
      new ResourceLocation("hbm:textures/misc/overlay_goggles_4.png"),
      new ResourceLocation("hbm:textures/misc/overlay_goggles_5.png")
   };
   private ResourceLocation[] maskBlur = new ResourceLocation[]{
      new ResourceLocation("hbm:textures/misc/overlay_gasmask_0.png"),
      new ResourceLocation("hbm:textures/misc/overlay_gasmask_1.png"),
      new ResourceLocation("hbm:textures/misc/overlay_gasmask_2.png"),
      new ResourceLocation("hbm:textures/misc/overlay_gasmask_3.png"),
      new ResourceLocation("hbm:textures/misc/overlay_gasmask_4.png"),
      new ResourceLocation("hbm:textures/misc/overlay_gasmask_5.png")
   };

   public ArmorGasMask() {
      super(ArmorMaterial.IRON, 0, 0);
   }

   @SideOnly(Side.CLIENT)
   public ModelBiped getArmorModel(EntityLivingBase entityLiving, ItemStack itemStack, int armorSlot) {
      if (this == ModItems.gas_mask && armorSlot == 0) {
         if (this.modelGas == null) {
            this.modelGas = new ModelGasMask();
         }

         return this.modelGas;
      } else if ((this == ModItems.gas_mask_m65 || this == ModItems.gas_mask_olde || this == ModItems.gas_mask_mono) && armorSlot == 0) {
         if (this.modelM65 == null) {
            this.modelM65 = new ModelM65();
         }

         return this.modelM65;
      } else {
         return null;
      }
   }

   public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
      if (stack.getItem() == ModItems.gas_mask) {
         return "hbm:textures/models/GasMask.png";
      } else if (stack.getItem() == ModItems.gas_mask_m65) {
         return "hbm:textures/models/ModelM65.png";
      } else if (stack.getItem() == ModItems.gas_mask_olde) {
         return "hbm:textures/armor/mask_olde.png";
      } else {
         return stack.getItem() == ModItems.gas_mask_mono ? "hbm:textures/models/ModelM65Mono.png" : null;
      }
   }

   @SideOnly(Side.CLIENT)
   public void renderHelmetOverlay(
      ItemStack stack, EntityPlayer player, ScaledResolution resolution, float partialTicks, boolean hasScreen, int mouseX, int mouseY
   ) {
      ResourceLocation tex = null;
      if (this == ModItems.goggles || this == ModItems.gas_mask_m65) {
         int index = (int)((double)stack.getItemDamage() / stack.getMaxDamage() * 6.0);
         tex = this.googleBlur[Math.min(index, 5)];
      }

      if (this == ModItems.gas_mask) {
         int index = (int)((double)stack.getItemDamage() / stack.getMaxDamage() * 6.0);
         tex = this.maskBlur[Math.min(index, 5)];
      }

      if (tex != null) {
         Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
         GL11.glEnable(3042);
         GL11.glDisable(2929);
         GL11.glDepthMask(false);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glDisable(3008);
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

   @Override
   public ArrayList<ArmorRegistry.HazardClass> getBlacklist(ItemStack stack, EntityLivingBase entity) {
      return this == ModItems.gas_mask_mono
         ? new ArrayList<>(Arrays.asList(ArmorRegistry.HazardClass.GAS_LUNG, ArmorRegistry.HazardClass.GAS_BLISTERING, ArmorRegistry.HazardClass.BACTERIA))
         : new ArrayList<>(Arrays.asList(ArmorRegistry.HazardClass.GAS_BLISTERING));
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
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      ArmorUtil.addGasMaskTooltip(stack, player, list, ext);
      List<ArmorRegistry.HazardClass> haz = this.getBlacklist(stack, player);
      if (!haz.isEmpty()) {
         list.add(EnumChatFormatting.RED + I18nUtil.resolveKey("hazard.neverProtects"));

         for (ArmorRegistry.HazardClass clazz : haz) {
            list.add(EnumChatFormatting.DARK_RED + " -" + I18nUtil.resolveKey(clazz.lang));
         }
      }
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
