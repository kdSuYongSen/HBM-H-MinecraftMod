package com.hbm.items.armor;

import com.hbm.items.ModItems;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.common.ISpecialArmor;
import net.minecraftforge.common.ISpecialArmor.ArmorProperties;
import org.lwjgl.opengl.GL11;

public class ArmorAsbestos extends ItemArmor implements ISpecialArmor {
   private ResourceLocation asbestosBlur = new ResourceLocation("hbm:textures/misc/overlay_asbestos.png");

   public ArmorAsbestos(ArmorMaterial armorMaterial, int armorType) {
      super(armorMaterial, 0, armorType);
   }

   public String getArmorTexture(ItemStack stack, Entity entity, int slot, String layer) {
      if (stack.getItem().equals(ModItems.asbestos_helmet)
         || stack.getItem().equals(ModItems.asbestos_plate)
         || stack.getItem().equals(ModItems.asbestos_boots)) {
         return "hbm:textures/armor/asbestos_1.png";
      } else {
         return stack.getItem().equals(ModItems.asbestos_legs) ? "hbm:textures/armor/asbestos_2.png" : null;
      }
   }

   public ArmorProperties getProperties(EntityLivingBase player, ItemStack armor, DamageSource source, double damage, int slot) {
      return source.isFireDamage() ? new ArmorProperties(1, 1.0, MathHelper.floor_double(9.99999999E8)) : new ArmorProperties(0, 0.0, 0);
   }

   public int getArmorDisplay(EntityPlayer player, ItemStack armor, int slot) {
      if (slot == 0) {
         return 3;
      } else if (slot == 1) {
         return 8;
      } else if (slot == 2) {
         return 6;
      } else {
         return slot == 3 ? 3 : 0;
      }
   }

   public void damageArmor(EntityLivingBase entity, ItemStack stack, DamageSource source, int damage, int slot) {
      stack.damageItem(damage * 1, entity);
   }

   public void onArmorTick(World world, EntityPlayer player, ItemStack armor) {
      player.extinguish();
   }

   @SideOnly(Side.CLIENT)
   public void renderHelmetOverlay(
      ItemStack stack, EntityPlayer player, ScaledResolution resolution, float partialTicks, boolean hasScreen, int mouseX, int mouseY
   ) {
      if (this == ModItems.asbestos_helmet) {
         GL11.glEnable(3042);
         GL11.glDisable(2929);
         GL11.glDepthMask(false);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glDisable(3008);
         Minecraft.getMinecraft().getTextureManager().bindTexture(this.asbestosBlur);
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
}
