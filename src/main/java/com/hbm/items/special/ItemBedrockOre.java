package com.hbm.items.special;

import com.hbm.items.ItemEnumMulti;
import com.hbm.util.EnumUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Locale;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;

public class ItemBedrockOre extends ItemEnumMulti {
   protected IIcon overlayIcon;

   public ItemBedrockOre() {
      super(ItemBedrockOre.EnumBedrockOre.class, false, false);
   }

   @SideOnly(Side.CLIENT)
   public boolean requiresMultipleRenderPasses() {
      return true;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void registerIcons(IIconRegister p_94581_1_) {
      super.registerIcons(p_94581_1_);
      this.overlayIcon = p_94581_1_.registerIcon("hbm:ore_overlay");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamageForRenderPass(int meta, int pass) {
      return pass == 1 ? this.overlayIcon : super.getIconFromDamageForRenderPass(meta, pass);
   }

   @SideOnly(Side.CLIENT)
   public int getColorFromItemStack(ItemStack stack, int pass) {
      if (pass == 1) {
         ItemBedrockOre.EnumBedrockOre ore = EnumUtil.grabEnumSafely(ItemBedrockOre.EnumBedrockOre.class, stack.getItemDamage());
         return ore.color;
      } else {
         return 16777215;
      }
   }

   public String getItemStackDisplayName(ItemStack stack) {
      ItemBedrockOre.EnumBedrockOre ore = EnumUtil.grabEnumSafely(ItemBedrockOre.EnumBedrockOre.class, stack.getItemDamage());
      String oreName = StatCollector.translateToLocal("item.ore." + ore.oreName.toLowerCase(Locale.US));
      return StatCollector.translateToLocalFormatted(this.getUnlocalizedNameInefficiently(stack) + ".name", new Object[]{oreName});
   }

   public static enum EnumBedrockOre {
      IRON("Iron", 14860458, ItemByproduct.EnumByproduct.B_SULFUR, ItemByproduct.EnumByproduct.B_TITANIUM, ItemByproduct.EnumByproduct.B_TITANIUM),
      COPPER("Copper", 15506019, ItemByproduct.EnumByproduct.B_SULFUR, ItemByproduct.EnumByproduct.B_SULFUR, ItemByproduct.EnumByproduct.B_SULFUR),
      BORAX("Borax", 14990964, ItemByproduct.EnumByproduct.B_LITHIUM, ItemByproduct.EnumByproduct.B_CALCIUM, ItemByproduct.EnumByproduct.B_CALCIUM),
      ASBESTOS("Asbestos", 12566457, ItemByproduct.EnumByproduct.B_SILICON, ItemByproduct.EnumByproduct.B_SILICON, ItemByproduct.EnumByproduct.B_SILICON),
      NIOBIUM("Niobium", 11491544, ItemByproduct.EnumByproduct.B_IRON, ItemByproduct.EnumByproduct.B_IRON, ItemByproduct.EnumByproduct.B_IRON),
      TITANIUM("Titanium", 15921122, ItemByproduct.EnumByproduct.B_SILICON, ItemByproduct.EnumByproduct.B_CALCIUM, ItemByproduct.EnumByproduct.B_ALUMINIUM),
      TUNGSTEN("Tungsten", 2894140, ItemByproduct.EnumByproduct.B_LEAD, ItemByproduct.EnumByproduct.B_IRON, ItemByproduct.EnumByproduct.B_BISMUTH),
      GOLD("Gold", 16373560, ItemByproduct.EnumByproduct.B_LEAD, ItemByproduct.EnumByproduct.B_COPPER, ItemByproduct.EnumByproduct.B_BISMUTH),
      URANIUM("Uranium", 8818050, ItemByproduct.EnumByproduct.B_LEAD, ItemByproduct.EnumByproduct.B_RADIUM, ItemByproduct.EnumByproduct.B_POLONIUM),
      THORIUM("Thorium232", 8208413, ItemByproduct.EnumByproduct.B_SILICON, ItemByproduct.EnumByproduct.B_URANIUM, ItemByproduct.EnumByproduct.B_TECHNETIUM),
      CHLOROCALCITE(
         "Chlorocalcite", 13492278, ItemByproduct.EnumByproduct.B_LITHIUM, ItemByproduct.EnumByproduct.B_SILICON, ItemByproduct.EnumByproduct.B_SILICON
      ),
      FLUORITE("Fluorite", 16184295, ItemByproduct.EnumByproduct.B_SILICON, ItemByproduct.EnumByproduct.B_LITHIUM, ItemByproduct.EnumByproduct.B_ALUMINIUM),
      HEMATITE("Hematite", 10713970, ItemByproduct.EnumByproduct.B_SULFUR, ItemByproduct.EnumByproduct.B_TITANIUM, ItemByproduct.EnumByproduct.B_TITANIUM),
      MALACHITE("Malachite", 6730892, ItemByproduct.EnumByproduct.B_SULFUR, ItemByproduct.EnumByproduct.B_SULFUR, ItemByproduct.EnumByproduct.B_SULFUR),
      NEODYMIUM("Neodymium", 9408351, ItemByproduct.EnumByproduct.B_LITHIUM, ItemByproduct.EnumByproduct.B_SILICON, ItemByproduct.EnumByproduct.B_BISMUTH);

      public String oreName;
      public int color;
      public ItemByproduct.EnumByproduct[] byproducts;

      private EnumBedrockOre(String name, int color, ItemByproduct.EnumByproduct... by) {
         this.oreName = name;
         this.color = color;
         this.byproducts = by;
      }
   }
}
