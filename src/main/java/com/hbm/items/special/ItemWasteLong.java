package com.hbm.items.special;

import com.hbm.main.MainRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

public class ItemWasteLong extends ItemNuclearWaste {
   public ItemWasteLong() {
      this.setHasSubtypes(true);
      this.setMaxDamage(0);
      this.setCreativeTab(MainRegistry.controlTab);
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeTabs tabs, List list) {
      for (int i = 0; i < ItemWasteLong.WasteClass.values().length; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      list.add(EnumChatFormatting.ITALIC + ItemWasteLong.WasteClass.values()[rectify(stack.getItemDamage())].name);
      super.addInformation(stack, player, list, bool);
   }

   public static int rectify(int meta) {
      return Math.abs(meta) % ItemWasteLong.WasteClass.values().length;
   }

   public static enum WasteClass {
      URANIUM235("Uranium-235", 0, 0),
      URANIUM233("Uranium-233", 0, 50),
      NEPTUNIUM("Neptunium-237", 0, 100),
      THORIUM("Thorium-232", 0, 0),
      SCHRABIDIUM("Schrabidium-326", 0, 250);

      public String name;
      public int liquid;
      public int gas;

      private WasteClass(String name, int liquid, int gas) {
         this.name = name;
         this.liquid = liquid;
         this.gas = gas;
      }
   }
}
