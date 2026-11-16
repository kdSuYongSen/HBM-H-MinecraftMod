package com.hbm.items.special;

import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.NTMMaterial;
import com.hbm.render.icon.RGBMutatorInterpolatedComponentRemap;
import com.hbm.render.icon.TextureAtlasSpriteMutatable;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;

public class ItemAutogen extends Item {
   MaterialShapes shape;
   private HashMap<NTMMaterial, String> textureOverrides = new HashMap<>();
   private HashMap<NTMMaterial, IIcon> iconMap = new HashMap<>();
   private String overrideUnlocalizedName = null;

   public ItemAutogen(MaterialShapes shape) {
      this.setHasSubtypes(true);
      this.shape = shape;
   }

   public ItemAutogen aot(NTMMaterial mat, String tex) {
      this.textureOverrides.put(mat, tex);
      return this;
   }

   public ItemAutogen oun(String overrideUnlocalizedName) {
      this.overrideUnlocalizedName = overrideUnlocalizedName;
      return this;
   }

   public MaterialShapes getShape() {
      return this.shape;
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister reg) {
      super.registerIcons(reg);
      if (reg instanceof TextureMap) {
         TextureMap map = (TextureMap)reg;

         for (NTMMaterial mat : Mats.orderedList) {
            if (!this.textureOverrides.containsKey(mat)
               && mat.solidColorLight != mat.solidColorDark
               && (this.shape == null || mat.autogen.contains(this.shape))) {
               String placeholderName = this.getIconString() + "-" + mat.names[0];
               TextureAtlasSpriteMutatable mutableIcon = new TextureAtlasSpriteMutatable(
                  placeholderName, new RGBMutatorInterpolatedComponentRemap(16777215, 5263440, mat.solidColorLight, mat.solidColorDark)
               );
               map.setTextureEntry(placeholderName, mutableIcon);
               this.iconMap.put(mat, mutableIcon);
            }
         }
      }

      for (Entry<NTMMaterial, String> tex : this.textureOverrides.entrySet()) {
         this.iconMap.put(tex.getKey(), reg.registerIcon("hbm:" + tex.getValue()));
      }
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeTabs tab, List list) {
      for (NTMMaterial mat : Mats.orderedList) {
         if (mat.autogen.contains(this.shape)) {
            list.add(new ItemStack(item, 1, mat.id));
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamage(int meta) {
      NTMMaterial mat = Mats.matById.get(meta);
      if (mat != null) {
         IIcon override = this.iconMap.get(mat);
         if (override != null) {
            return override;
         }
      }

      return this.itemIcon;
   }

   @SideOnly(Side.CLIENT)
   public int getColorFromItemStack(ItemStack stack, int layer) {
      if (this.getIconFromDamage(stack.getItemDamage()) != this.itemIcon) {
         return 16777215;
      } else {
         NTMMaterial mat = Mats.matById.get(stack.getItemDamage());
         return mat != null ? mat.moltenColor : 16777215;
      }
   }

   public String getItemStackDisplayName(ItemStack stack) {
      NTMMaterial mat = Mats.matById.get(stack.getItemDamage());
      if (mat == null) {
         return "UNDEFINED";
      } else {
         String matName = StatCollector.translateToLocal(mat.getUnlocalizedName());
         return StatCollector.translateToLocalFormatted(this.getUnlocalizedNameInefficiently(stack) + ".name", new Object[]{matName});
      }
   }

   public String getUnlocalizedName(ItemStack stack) {
      return this.overrideUnlocalizedName != null ? "item." + this.overrideUnlocalizedName : super.getUnlocalizedName(stack);
   }
}
