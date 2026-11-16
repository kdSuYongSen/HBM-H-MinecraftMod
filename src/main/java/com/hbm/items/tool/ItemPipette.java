package com.hbm.items.tool;

import api.hbm.fluidmk2.IFillableItem;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.ModItems;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class ItemPipette extends Item implements IFillableItem {
   @SideOnly(Side.CLIENT)
   protected IIcon overlayIcon;
   @SideOnly(Side.CLIENT)
   protected IIcon emptyIcon;

   public ItemPipette() {
      this.canRepair = false;
      this.setMaxDamage(1);
   }

   public short getMaxFill() {
      return (short)(this == ModItems.pipette_laboratory ? 50 : 1000);
   }

   public void initNBT(ItemStack stack) {
      stack.stackTagCompound = new NBTTagCompound();
      this.setFill(stack, Fluids.NONE, (short)0);
      stack.stackTagCompound.setShort("capacity", this.getMaxFill());
   }

   public FluidType getType(ItemStack stack) {
      if (!stack.hasTagCompound()) {
         this.initNBT(stack);
      }

      return Fluids.fromID(stack.stackTagCompound.getShort("type"));
   }

   public short getCapacity(ItemStack stack) {
      if (!stack.hasTagCompound()) {
         this.initNBT(stack);
      }

      return stack.stackTagCompound.getShort("capacity");
   }

   public void setFill(ItemStack stack, FluidType type, short fill) {
      if (!stack.hasTagCompound()) {
         this.initNBT(stack);
      }

      stack.stackTagCompound.setShort("type", (short)type.getID());
      stack.stackTagCompound.setShort("fill", fill);
   }

   @Override
   public int getFill(ItemStack stack) {
      if (!stack.hasTagCompound()) {
         this.initNBT(stack);
      }

      return stack.stackTagCompound.getShort("fill");
   }

   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      if (!stack.hasTagCompound()) {
         this.initNBT(stack);
      }

      if (!world.isRemote) {
         if (this.getFill(stack) == 0) {
            int a;
            if (this == ModItems.pipette_laboratory) {
               a = !player.isSneaking() ? Math.min(this.getCapacity(stack) + 1, 50) : Math.max(this.getCapacity(stack) - 1, 1);
            } else {
               a = !player.isSneaking() ? Math.min(this.getCapacity(stack) + 50, 1000) : Math.max(this.getCapacity(stack) - 50, 50);
            }

            stack.stackTagCompound.setShort("capacity", (short)a);
            player.addChatMessage(new ChatComponentText(a + "/" + this.getMaxFill() + "mB"));
         } else {
            player.addChatMessage(new ChatComponentTranslation("desc.item.pipette.noEmpty", new Object[0]));
         }
      }

      return stack;
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      if (this == ModItems.pipette_laboratory) {
         list.add(I18nUtil.resolveKey("desc.item.pipette.corrosive"));
         list.add(I18nUtil.resolveKey("desc.item.pipette.laboratory"));
      }

      if (this == ModItems.pipette_boron) {
         list.add(I18nUtil.resolveKey("desc.item.pipette.corrosive"));
      }

      if (this == ModItems.pipette) {
         list.add(I18nUtil.resolveKey("desc.item.pipette.noCorrosive"));
      }

      list.add("Fluid: " + this.getType(stack).getLocalizedName());
      list.add("Amount: " + this.getFill(stack) + "/" + this.getCapacity(stack) + "mB (" + this.getMaxFill() + "mB)");
   }

   @Override
   public boolean acceptsFluid(FluidType type, ItemStack stack) {
      return (type == this.getType(stack) || this.getFill(stack) == 0) && !type.isAntimatter();
   }

   @Override
   public int tryFill(FluidType type, int amount, ItemStack stack) {
      if (!this.acceptsFluid(type, stack)) {
         return amount;
      } else {
         if (this.getFill(stack) == 0) {
            this.setFill(stack, type, (short)0);
         }

         int req = this.getCapacity(stack) - this.getFill(stack);
         int toFill = Math.min(req, amount);
         this.setFill(stack, type, (short)(this.getFill(stack) + toFill));
         if (this.getFill(stack) > 0 && this.willFizzle(type)) {
            stack.stackSize = 0;
         }

         return amount - toFill;
      }
   }

   public boolean willFizzle(FluidType type) {
      return this != ModItems.pipette ? false : type.isCorrosive() && type != Fluids.PEROXIDE;
   }

   @Override
   public boolean providesFluid(FluidType type, ItemStack stack) {
      return this.getType(stack) == type;
   }

   @Override
   public int tryEmpty(FluidType type, int amount, ItemStack stack) {
      if (this.providesFluid(type, stack)) {
         int toUnload = Math.min(amount, this.getFill(stack));
         this.setFill(stack, type, (short)(this.getFill(stack) - toUnload));
         if (this.getFill(stack) == 0) {
            this.setFill(stack, Fluids.NONE, (short)0);
         }

         return toUnload;
      } else {
         return amount;
      }
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister icon) {
      super.registerIcons(icon);
      if (this == ModItems.pipette_laboratory) {
         this.overlayIcon = icon.registerIcon("hbm:pipette_laboratory_overlay");
      } else {
         this.overlayIcon = icon.registerIcon("hbm:pipette_overlay");
      }

      this.emptyIcon = icon.registerIcon("hbm:pipette_empty");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(ItemStack stack, int pass) {
      if (this.getFill(stack) == 0 && pass == 1) {
         return this.emptyIcon;
      } else {
         return pass == 1 ? this.overlayIcon : this.getIconFromDamageForRenderPass(stack.getItemDamage(), pass);
      }
   }

   @SideOnly(Side.CLIENT)
   public boolean requiresMultipleRenderPasses() {
      return true;
   }

   @SideOnly(Side.CLIENT)
   public int getColorFromItemStack(ItemStack stack, int pass) {
      if (pass == 0) {
         return 16777215;
      } else {
         int j = this.getType(stack).getColor();
         if (j < 0) {
            j = 16777215;
         }

         return j;
      }
   }

   @Override
   public FluidType getFirstFluidType(ItemStack stack) {
      return this.getType(stack);
   }
}
