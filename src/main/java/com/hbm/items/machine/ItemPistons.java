package com.hbm.items.machine;

import com.hbm.inventory.fluid.trait.FT_Combustible;
import com.hbm.items.ItemEnumMulti;
import com.hbm.util.EnumUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;

public class ItemPistons extends ItemEnumMulti {
   public ItemPistons() {
      super(ItemPistons.EnumPistonType.class, true, true);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void registerIcons(IIconRegister reg) {
      Enum[] enums = this.theEnum.getEnumConstants();
      this.icons = new IIcon[enums.length];

      for (int i = 0; i < this.icons.length; i++) {
         Enum num = enums[i];
         this.icons[i] = reg.registerIcon(this.getIconString() + "_" + num.name().toLowerCase(Locale.US));
      }
   }

   @Override
   public String getUnlocalizedName(ItemStack stack) {
      Enum num = EnumUtil.grabEnumSafely(this.theEnum, stack.getItemDamage());
      return super.getUnlocalizedName() + "_" + num.name().toLowerCase(Locale.US);
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      ItemPistons.EnumPistonType type = EnumUtil.grabEnumSafely(this.theEnum, stack.getItemDamage());
      list.add(EnumChatFormatting.YELLOW + "Fuel efficiency:");

      for (int i = 0; i < type.eff.length; i++) {
         list.add(
            EnumChatFormatting.YELLOW
               + "-"
               + FT_Combustible.FuelGrade.values()[i].getLocalizedName()
               + ": "
               + EnumChatFormatting.RED
               + ""
               + (int)(type.eff[i] * 100.0)
               + "%"
         );
      }
   }

   public static enum EnumPistonType {
      STEEL(1.0, 0.75, 0.25, 0.0, 0.0),
      DURA(0.5, 1.0, 0.9, 0.5, 0.0),
      DESH(0.0, 0.5, 1.0, 0.75, 0.0),
      STARMETAL(0.5, 0.75, 1.0, 0.9, 0.5);

      public double[] eff;

      private EnumPistonType(double... eff) {
         this.eff = new double[Math.min(FT_Combustible.FuelGrade.values().length, eff.length)];

         for (int i = 0; i < eff.length; i++) {
            this.eff[i] = eff[i];
         }
      }
   }
}
