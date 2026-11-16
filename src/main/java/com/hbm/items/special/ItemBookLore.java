package com.hbm.items.special;

import com.hbm.inventory.gui.GUIBookLore;
import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class ItemBookLore extends Item implements IGUIProvider {
   @SideOnly(Side.CLIENT)
   protected IIcon[] overlays;

   public ItemBookLore() {
      this.setMaxStackSize(1);
   }

   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      if (world.isRemote) {
         player.openGui(MainRegistry.instance, 0, world, 0, 0, 0);
      }

      return stack;
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      if (stack.hasTagCompound()) {
         String key = stack.stackTagCompound.getString("k");
         if (!key.isEmpty()) {
            key = "book_lore." + key + ".author";
            String loc = I18nUtil.resolveKey(key);
            if (!loc.equals(key)) {
               list.add(I18nUtil.resolveKey("book_lore.author", loc));
            }
         }
      }
   }

   public String getUnlocalizedName(ItemStack stack) {
      if (!stack.hasTagCompound()) {
         return "book_lore.test";
      } else {
         String key = stack.stackTagCompound.getString("k");
         return "book_lore." + (key.isEmpty() ? "test" : key);
      }
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister reg) {
      super.registerIcons(reg);
      this.overlays = new IIcon[2];
      this.overlays[0] = reg.registerIcon("hbm:book_cover");
      this.overlays[1] = reg.registerIcon("hbm:book_title");
   }

   @SideOnly(Side.CLIENT)
   public boolean requiresMultipleRenderPasses() {
      return true;
   }

   public int getRenderPasses(int metadata) {
      return 3;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamageForRenderPass(int meta, int pass) {
      return pass == 0 ? this.itemIcon : this.overlays[pass - 1];
   }

   @SideOnly(Side.CLIENT)
   public int getColorFromItemStack(ItemStack stack, int pass) {
      switch (pass) {
         case 1:
            if (stack.hasTagCompound()) {
               int color = stack.stackTagCompound.getInteger("cov_col");
               if (color > 0) {
                  return color;
               }
            }

            return 3158064;
         case 2:
            if (stack.hasTagCompound()) {
               int color = stack.stackTagCompound.getInteger("tit_col");
               if (color > 0) {
                  return color;
               }
            }

            return 16777215;
         default:
            return 16777215;
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return null;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIBookLore(player);
   }

   public static ItemStack createBook(String key, int pages, int colorCov, int colorTit) {
      ItemStack book = new ItemStack(ModItems.book_lore);
      NBTTagCompound tag = new NBTTagCompound();
      tag.setString("k", key);
      tag.setShort("p", (short)pages);
      tag.setInteger("cov_col", colorCov);
      tag.setInteger("tit_col", colorTit);
      book.stackTagCompound = tag;
      return book;
   }

   public static void addArgs(ItemStack book, int page, String... args) {
      if (book.hasTagCompound()) {
         NBTTagCompound data = new NBTTagCompound();

         for (int i = 0; i < args.length; i++) {
            data.setString("a" + (i + 1), args[i]);
         }

         book.stackTagCompound.setTag("p" + page, data);
      }
   }
}
