package com.hbm.items.machine;

import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.NTMMaterial;
import com.hbm.items.ModItems;
import com.hbm.items.special.ItemAutogen;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import org.lwjgl.input.Keyboard;

public class ItemScraps extends ItemAutogen {
   @SideOnly(Side.CLIENT)
   public IIcon liquidIcon;
   @SideOnly(Side.CLIENT)
   public IIcon addiviceIcon;

   public ItemScraps() {
      super(null);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void registerIcons(IIconRegister reg) {
      super.registerIcons(reg);
      this.liquidIcon = reg.registerIcon("hbm:scraps_liquid");
      this.addiviceIcon = reg.registerIcon("hbm:scraps_additive");
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void getSubItems(Item item, CreativeTabs tab, List list) {
      for (NTMMaterial mat : Mats.orderedList) {
         if (mat.smeltable == NTMMaterial.SmeltingBehavior.SMELTABLE || mat.smeltable == NTMMaterial.SmeltingBehavior.ADDITIVE) {
            list.add(new ItemStack(item, 1, mat.id));
         }
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public int getColorFromItemStack(ItemStack stack, int layer) {
      if (stack.hasTagCompound() && stack.stackTagCompound.getBoolean("liquid")) {
         NTMMaterial mat = Mats.matById.get(stack.getItemDamage());
         if (mat != null) {
            return mat.moltenColor;
         }
      }

      return super.getColorFromItemStack(stack, layer);
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconIndex(ItemStack stack) {
      if (stack.hasTagCompound() && stack.stackTagCompound.getBoolean("liquid")) {
         NTMMaterial mat = Mats.matById.get(stack.getItemDamage());
         if (mat != null) {
            if (mat.smeltable == NTMMaterial.SmeltingBehavior.SMELTABLE) {
               return this.liquidIcon;
            }

            if (mat.smeltable == NTMMaterial.SmeltingBehavior.ADDITIVE) {
               return this.addiviceIcon;
            }
         }
      }

      return this.getIconFromDamage(stack.getItemDamage());
   }

   @Override
   public String getItemStackDisplayName(ItemStack stack) {
      Mats.MaterialStack contents = getMats(stack);
      if (contents != null) {
         String matName = contents.material.getUnlocalizedName();
         return stack.hasTagCompound() && stack.stackTagCompound.getBoolean("liquid")
            ? I18nUtil.resolveKey(matName)
            : (""
                  + StatCollector.translateToLocalFormatted(
                     this.getUnlocalizedNameInefficiently(stack) + ".name", new Object[]{StatCollector.translateToLocal(matName)}
                  ))
               .trim();
      } else {
         return "Foundry Scraps";
      }
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      Mats.MaterialStack contents = getMats(stack);
      if (contents != null) {
         list.add(Mats.formatAmount(contents.amount, Keyboard.isKeyDown(42)));
         if (stack.hasTagCompound() && stack.stackTagCompound.getBoolean("liquid") && contents.material.smeltable == NTMMaterial.SmeltingBehavior.ADDITIVE) {
            list.add(EnumChatFormatting.DARK_RED + "Additive, not castable!");
         }
      }
   }

   public static Mats.MaterialStack getMats(ItemStack stack) {
      if (stack.getItem() != ModItems.scraps) {
         return null;
      } else {
         NTMMaterial mat = Mats.matById.get(stack.getItemDamage());
         if (mat == null) {
            return null;
         } else {
            int amount = MaterialShapes.INGOT.q(1);
            if (stack.hasTagCompound()) {
               amount = stack.getTagCompound().getInteger("amount");
            }

            return new Mats.MaterialStack(mat, amount);
         }
      }
   }

   public static ItemStack create(Mats.MaterialStack stack) {
      return create(stack, false);
   }

   public static ItemStack create(Mats.MaterialStack stack, boolean liquid) {
      if (stack.material == null) {
         return new ItemStack(ModItems.nothing);
      } else {
         ItemStack scrap = new ItemStack(ModItems.scraps, 1, stack.material.id);
         scrap.stackTagCompound = new NBTTagCompound();
         scrap.stackTagCompound.setInteger("amount", stack.amount);
         if (liquid) {
            scrap.stackTagCompound.setBoolean("liquid", true);
         }

         return scrap;
      }
   }
}
