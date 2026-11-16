package com.hbm.items.block;

import com.hbm.blocks.IBlockMulti;
import com.hbm.blocks.IPersistentInfoProvider;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.blocks.generic.BlockMetalFence;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;

public class ItemBlockBase extends ItemBlock {
   public ItemBlockBase(Block block) {
      super(block);
      if (block instanceof IBlockMulti) {
         this.setMaxDamage(0);
         this.setHasSubtypes(true);
      }
   }

   public int getMetadata(int meta) {
      return this.field_150939_a instanceof IBlockMulti ? meta : super.getMetadata(meta);
   }

   public String getUnlocalizedName(ItemStack stack) {
      if (this.field_150939_a instanceof IBlockMulti) {
         return ((IBlockMulti)this.field_150939_a).getUnlocalizedName(stack);
      } else {
         return this.field_150939_a instanceof BlockMetalFence
            ? ((BlockMetalFence)this.field_150939_a).getUnlocalizedName(stack)
            : super.getUnlocalizedName(stack);
      }
   }

   public String getItemStackDisplayName(ItemStack stack) {
      if (this.field_150939_a instanceof IBlockMulti) {
         String override = ((IBlockMulti)this.field_150939_a).getOverrideDisplayName(stack);
         if (override != null) {
            return override;
         }
      }

      return ("" + StatCollector.translateToLocal(this.getUnlocalizedNameInefficiently(stack) + ".name")).trim();
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      if (this.field_150939_a instanceof ITooltipProvider) {
         ((ITooltipProvider)this.field_150939_a).addInformation(stack, player, list, bool);
      }

      if (this.field_150939_a instanceof IPersistentInfoProvider && stack.hasTagCompound() && stack.getTagCompound().hasKey("persistent")) {
         NBTTagCompound data = stack.getTagCompound().getCompoundTag("persistent");
         ((IPersistentInfoProvider)this.field_150939_a).addInformation(stack, data, player, list, bool);
      }
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamage(int meta) {
      return this.field_150939_a.getIcon(1, meta);
   }

   public EnumRarity getRarity(ItemStack stack) {
      return this.field_150939_a instanceof ITooltipProvider ? ((ITooltipProvider)this.field_150939_a).getRarity(stack) : EnumRarity.common;
   }

   @SideOnly(Side.CLIENT)
   public int getColorFromItemStack(ItemStack stack, int pass) {
      return this.field_150939_a.getRenderColor(stack.getItemDamage());
   }
}
