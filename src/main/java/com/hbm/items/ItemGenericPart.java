package com.hbm.items;

import com.hbm.interfaces.IOrderedEnum;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

public class ItemGenericPart extends ItemEnumMulti {
   public ItemGenericPart() {
      super(ItemGenericPart.EnumPartType.class, true, true);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void registerIcons(IIconRegister reg) {
      Enum[] enums = this.theEnum.getEnumConstants();
      this.icons = new IIcon[enums.length];

      for (int i = 0; i < this.icons.length; i++) {
         ItemGenericPart.EnumPartType num = (ItemGenericPart.EnumPartType)enums[i];
         this.icons[i] = reg.registerIcon("hbm:" + num.texName);
      }
   }

   public static enum EnumPartType implements IOrderedEnum {
      PISTON_PNEUMATIC("piston_pneumatic"),
      PISTON_HYDRAULIC("piston_hydraulic"),
      PISTON_ELECTRIC("piston_electric"),
      LDE("low_density_element"),
      HDE("heavy_duty_element"),
      GLASS_POLARIZED("glass_polarized"),
      ALCLAD("plate_alclad_generic");

      private String texName;

      private EnumPartType(String texName) {
         this.texName = texName;
      }

      @Override
      public Enum[] getOrder() {
         return new Enum[]{PISTON_PNEUMATIC, PISTON_HYDRAULIC, PISTON_ELECTRIC, LDE, HDE, ALCLAD, GLASS_POLARIZED};
      }
   }
}
