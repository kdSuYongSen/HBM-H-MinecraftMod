package com.hbm.items.food;

import com.hbm.extprop.HbmPlayerProps;
import com.hbm.items.ItemEnumMulti;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Locale;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class ItemFlask extends ItemEnumMulti {
   public ItemFlask() {
      super(ItemFlask.EnumInfusion.class, true, true);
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

   public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
      if (!player.capabilities.isCreativeMode) {
         stack.stackSize--;
      }

      if (world.isRemote) {
         return stack;
      } else {
         if (stack.getItemDamage() == ItemFlask.EnumInfusion.SHIELD.ordinal()) {
            float infusion = 5.0F;
            HbmPlayerProps props = HbmPlayerProps.getData(player);
            props.maxShield = Math.min(100.0F, props.maxShield + infusion);
            props.shield = Math.min(props.shield + infusion, props.getEffectiveMaxShield());
         }

         return stack;
      }
   }

   public int getMaxItemUseDuration(ItemStack p_77626_1_) {
      return 32;
   }

   public EnumAction getItemUseAction(ItemStack p_77661_1_) {
      return EnumAction.drink;
   }

   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      if (stack.getItemDamage() == ItemFlask.EnumInfusion.SHIELD.ordinal() && HbmPlayerProps.getData(player).maxShield >= 100.0F) {
         return stack;
      } else {
         player.setItemInUse(stack, this.getMaxItemUseDuration(stack));
         return stack;
      }
   }

   public static enum EnumInfusion {
      SHIELD;
   }
}
