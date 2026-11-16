package com.hbm.items.machine;

import com.hbm.items.ModItems;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

public class ItemFELCrystal extends Item {
   public ItemFELCrystal.EnumWavelengths wavelength = ItemFELCrystal.EnumWavelengths.NULL;

   public ItemFELCrystal(ItemFELCrystal.EnumWavelengths wavelength) {
      this.wavelength = wavelength;
      this.setMaxStackSize(1);
   }

   @SideOnly(Side.CLIENT)
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      String desc = stack.getItem() == ModItems.laser_crystal_digamma
         ? EnumChatFormatting.OBFUSCATED + "THERADIANCEOFATHOUSANDSUNS"
         : this.getUnlocalizedNameInefficiently(stack) + ".desc";
      list.add(I18nUtil.resolveKey(desc));
      list.add(
         this.wavelength.textColor
            + I18nUtil.resolveKey(this.wavelength.name)
            + " - "
            + this.wavelength.textColor
            + I18nUtil.resolveKey(this.wavelength.wavelengthRange)
      );
   }

   public static enum EnumWavelengths {
      NULL("la creatura", "6 dollar", 65793, 65793, EnumChatFormatting.WHITE),
      IR("wavelengths.name.ir", "wavelengths.waveRange.ir", 12259344, 13385792, EnumChatFormatting.RED),
      VISIBLE("wavelengths.name.visible", "wavelengths.waveRange.visible", 0, 0, EnumChatFormatting.GREEN),
      UV("wavelengths.name.uv", "wavelengths.waveRange.uv", 663492, 61439, EnumChatFormatting.AQUA),
      GAMMA("wavelengths.name.gamma", "wavelengths.waveRange.gamma", 1377632, 15663359, EnumChatFormatting.LIGHT_PURPLE),
      DRX("wavelengths.name.drx", "wavelengths.waveRange.drx", 16711680, 16711680, EnumChatFormatting.DARK_RED);

      public String name = "";
      public String wavelengthRange = "";
      public int renderedBeamColor;
      public int guiColor;
      public EnumChatFormatting textColor;

      private EnumWavelengths(String name, String wavelength, int color, int guiColor, EnumChatFormatting textColor) {
         this.name = name;
         this.wavelengthRange = wavelength;
         this.renderedBeamColor = color;
         this.guiColor = guiColor;
         this.textColor = textColor;
      }
   }
}
