package com.hbm.items;

import com.hbm.main.MainRegistry;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

public class ItemCustomLore extends Item {
   protected EnumRarity rarity;
   protected boolean hasEffect = false;
   static int setSize = 0;
   public static String[] names = new String[]{"THE DEFAULT", "NEXT ONE", "ANOTHER ONE", "NON-STANDARD NAME", "AMBIGUOUS TITLE", "SHORT"};
   public static Random rand = new Random();
   public static int currentIndex = 0;
   public static ItemCustomLore.ScramblingName name = new ItemCustomLore.ScramblingName(names[0]);

   public void addInformation(ItemStack itemstack, EntityPlayer player, List list, boolean bool) {
      boolean p11 = !I18nUtil.resolveKey(this.getUnlocalizedName() + ".desc.P11").equals(this.getUnlocalizedName() + ".desc.P11");
      if (MainRegistry.polaroidID == 11 && p11) {
         String unlocP11 = this.getUnlocalizedName() + ".desc.P11";
         String locP11 = I18nUtil.resolveKey(unlocP11);
         if (!unlocP11.equals(locP11)) {
            String[] locsP11 = locP11.split("\\$");

            for (String s : locsP11) {
               list.add(s);
            }
         }
      } else {
         String unloc = this.getUnlocalizedName() + ".desc";
         String loc = I18nUtil.resolveKey(unloc);
         if (!unloc.equals(loc)) {
            String[] locs = loc.split("\\$");

            for (String s : locs) {
               list.add(s);
            }
         }
      }

      if (this == ModItems.undefined) {
         try {
            if (player.worldObj.rand.nextInt(10) == 0) {
               list.add(EnumChatFormatting.DARK_RED + "UNDEFINED");
            } else {
               Random rand = new Random(System.currentTimeMillis() / 500L);
               if (setSize == 0) {
                  setSize = Item.itemRegistry.getKeys().size();
               }

               int r = rand.nextInt(setSize);
               Item item = Item.getItemById(r);
               if (item != null) {
                  list.add(new ItemStack(item).getDisplayName());
               } else {
                  list.add(EnumChatFormatting.RED + "ERROR #" + r);
               }
            }
         } catch (Exception var13) {
            list.add(EnumChatFormatting.DARK_RED + "UNDEFINED");
         }
      }
   }

   public EnumRarity getRarity(ItemStack stack) {
      return this.rarity != null ? this.rarity : super.getRarity(stack);
   }

   @SideOnly(Side.CLIENT)
   public boolean hasEffect(ItemStack stack) {
      return this.hasEffect;
   }

   public ItemCustomLore setRarity(EnumRarity rarity) {
      this.rarity = rarity;
      return this;
   }

   public ItemCustomLore setEffect() {
      this.hasEffect = true;
      return this;
   }

   public Item setUnlocalizedName(String uloc) {
      this.setTextureName("hbm:" + uloc);
      return super.setUnlocalizedName(uloc);
   }

   public String getItemStackDisplayName(ItemStack stack) {
      return stack.getItem() == ModItems.undefined && stack.getItemDamage() == 99
         ? name.getResult()
         : ("" + StatCollector.translateToLocal(this.getUnlocalizedNameInefficiently(stack) + ".name")).trim();
   }

   public static void updateSystem() {
      name.updateTick(names);
   }

   public static class ScramblingName {
      public String previous;
      public String next;
      public String[] previousFrags;
      public String[] nextFrags;
      public String[] frags;
      public int[] mask;
      public int age = 0;

      public ScramblingName(String init) {
         this.previous = this.next = init;
         this.frags = init.split("");
         this.mask = new int[this.frags.length];
         this.previousFrags = this.chop(this.previous, this.frags.length);
         this.nextFrags = this.chop(this.next, this.frags.length);
      }

      public String getResult() {
         return String.join("", this.frags);
      }

      public void updateTick(String[] nextNames) {
         this.age++;

         try {
            if (this.age % 200 == 0) {
               this.nextName(nextNames);
            }

            if (this.age % 5 == 0) {
               this.scramble();
            }
         } catch (Exception var3) {
         }
      }

      public void nextName(String[] nextNames) {
         if (nextNames.length >= 2) {
            this.previous = this.next;
            String initial = this.next;

            while (initial.equals(this.next)) {
               this.next = nextNames[ItemCustomLore.rand.nextInt(nextNames.length)];
            }

            int length = Math.min(this.previous.length(), this.next.length());
            this.previousFrags = this.chop(this.previous, length);
            this.frags = this.chop(this.previous, length);
            this.nextFrags = this.chop(this.next, length);
            this.mask = new int[length];
         }
      }

      public void scramble() {
         List<Integer> indices = new ArrayList<>();

         for (int i = 0; i < this.mask.length; i++) {
            int m = this.mask[i];
            if (m == 0) {
               indices.add(i);
            }

            if (m > 0 && m <= 5) {
               this.mask[i]++;
            }

            if (m > 5) {
               this.frags[i] = this.nextFrags[i];
            }
         }

         if (!indices.isEmpty()) {
            int toSwitch = indices.get(ItemCustomLore.rand.nextInt(indices.size()));
            this.mask[toSwitch] = 1;
            this.frags[toSwitch] = EnumChatFormatting.OBFUSCATED + this.previousFrags[toSwitch] + EnumChatFormatting.RESET;
         }
      }

      public String[] chop(String name, int parts) {
         if (parts == name.length()) {
            return name.split("");
         } else {
            double index = 0.0;
            double incrementPerStep = (double)name.length() / parts;
            List<String> slices = new ArrayList<>();

            for (int i = 0; i < parts; i++) {
               int end = i == parts - 1 ? name.length() : (int)(index + incrementPerStep);
               slices.add(name.substring((int)index, end));
               index += incrementPerStep;
            }

            return slices.toArray(new String[parts]);
         }
      }
   }
}
