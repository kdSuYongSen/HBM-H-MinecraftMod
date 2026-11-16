package com.hbm.items.armor;

import com.hbm.interfaces.Spaghetti;
import com.hbm.items.ModItems;
import com.hbm.render.model.ModelGoggles;
import com.hbm.render.model.ModelHat;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.stream.IntStream;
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
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@Spaghetti("more ctor stuff, less if/else bullshittery")
public class ArmorModel extends ItemArmor {
   @SideOnly(Side.CLIENT)
   private ModelGoggles modelGoggles;
   @SideOnly(Side.CLIENT)
   private ModelHat modelHat;
   @SideOnly(Side.CLIENT)
   private ResourceLocation[] gogglesBlurs;

   public ArmorModel(ArmorMaterial armorMaterial, int armorType) {
      super(armorMaterial, 0, armorType);
   }

   @SideOnly(Side.CLIENT)
   public ModelBiped getArmorModel(EntityLivingBase entityLiving, ItemStack itemStack, int armorSlot) {
      if (this == ModItems.goggles && armorSlot == 0) {
         if (this.modelGoggles == null) {
            this.modelGoggles = new ModelGoggles();
         }

         return this.modelGoggles;
      } else if (this == ModItems.hat && armorSlot == 0) {
         if (this.modelHat == null) {
            this.modelHat = new ModelHat(0);
         }

         return this.modelHat;
      } else {
         return null;
      }
   }

   public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
      return stack.getItem() == ModItems.goggles ? "hbm:textures/models/Goggles.png" : "hbm:textures/models/capes/CapeUnknown.png";
   }

   @SideOnly(Side.CLIENT)
   public void renderHelmetOverlay(
      ItemStack stack, EntityPlayer player, ScaledResolution resolution, float partialTicks, boolean hasScreen, int mouseX, int mouseY
   ) {
      if (this == ModItems.goggles || this == ModItems.hazmat_helmet_red || this == ModItems.hazmat_helmet_grey) {
         if (this.gogglesBlurs == null) {
            this.gogglesBlurs = IntStream.range(0, 6)
               .mapToObj(i -> new ResourceLocation("hbm:textures/misc/overlay_goggles_" + i + ".png"))
               .toArray(ResourceLocation[]::new);
         }

         GL11.glEnable(3042);
         GL11.glDisable(2929);
         GL11.glDisable(3008);
         GL11.glDepthMask(false);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         int blurTextureIndex = (int)((double)stack.getItemDamage() / stack.getMaxDamage() * 6.0);
         if (blurTextureIndex < 0 || blurTextureIndex > 5) {
            blurTextureIndex = 5;
         }

         Minecraft.getMinecraft().getTextureManager().bindTexture(this.gogglesBlurs[blurTextureIndex]);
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
         GL11.glDisable(3042);
      }
   }
}
