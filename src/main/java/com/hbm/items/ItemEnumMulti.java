package com.hbm.items;

import com.hbm.interfaces.IOrderedEnum;
import com.hbm.util.EnumUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

public class ItemEnumMulti extends Item {
   protected Class<? extends Enum> theEnum;
   protected boolean multiName;
   protected boolean multiTexture;
   protected IIcon[] icons;

   public ItemEnumMulti(Class<? extends Enum> theEnum, boolean multiName, boolean multiTexture) {
      this.setHasSubtypes(true);
      this.theEnum = theEnum;
      this.multiName = multiName;
      this.multiTexture = multiTexture;
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeTabs tab, List list) {
      Enum[] order = this.theEnum.getEnumConstants();
      if (order[0] instanceof IOrderedEnum) {
         order = ((IOrderedEnum)order[0]).getOrder();
      }

      for (int i = 0; i < order.length; i++) {
         list.add(new ItemStack(item, 1, order[i].ordinal()));
      }
   }

   public Item setUnlocalizedName(String unlocalizedName) {
      super.setUnlocalizedName(unlocalizedName);
      this.setTextureName("hbm:" + unlocalizedName);
      return this;
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister reg) {
      if (this.multiTexture) {
         Enum[] enums = this.theEnum.getEnumConstants();
         this.icons = new IIcon[enums.length];

         for (int i = 0; i < this.icons.length; i++) {
            Enum num = enums[i];
            this.icons[i] = reg.registerIcon(this.getIconString() + "." + num.name().toLowerCase(Locale.US));
         }
      } else {
         this.itemIcon = reg.registerIcon(this.getIconString());
      }
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamage(int meta) {
      if (this.multiTexture) {
         Enum num = EnumUtil.grabEnumSafely(this.theEnum, meta);
         return this.icons[num.ordinal()];
      } else {
         return this.itemIcon;
      }
   }

   public ItemStack stackFromEnum(int count, Enum num) {
      return num.getClass() != this.theEnum ? null : new ItemStack(this, count, num.ordinal());
   }

   public ItemStack stackFromEnum(Enum num) {
      return this.stackFromEnum(1, num);
   }

   public String getUnlocalizedName(ItemStack stack) {
      if (this.multiName) {
         Enum num = EnumUtil.grabEnumSafely(this.theEnum, stack.getItemDamage());
         return super.getUnlocalizedName() + "." + num.name().toLowerCase(Locale.US);
      } else {
         return super.getUnlocalizedName(stack);
      }
   }
}
