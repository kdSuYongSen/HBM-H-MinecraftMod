package com.hbm.items.tool;

import com.hbm.inventory.gui.GUIScreenGuide;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class ItemGuideBook extends Item implements IGUIProvider {
   public ItemGuideBook() {
      this.setMaxStackSize(1);
      this.setHasSubtypes(true);
   }

   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      if (world.isRemote) {
         player.openGui(MainRegistry.instance, 0, world, 0, 0, 0);
      }

      return stack;
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeTabs tab, List list) {
      for (int i = 1; i < ItemGuideBook.BookType.values().length; i++) {
         if (i != 2) {
            list.add(new ItemStack(item, 1, i));
         }
      }
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      list.add(String.join(" ", I18nUtil.resolveKeyArray(ItemGuideBook.BookType.getType(stack.getItemDamage()).title)));
   }

   public static List<ItemGuideBook.GuidePage> statFacTest() {
      List<ItemGuideBook.GuidePage> pages = new ArrayList<>();
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("Title LMAO", 8388608, 1.0F)
            .addText("book.test.page1", 2.0F)
            .addImage(new ResourceLocation("hbm:textures/gui/book/smileman.png"), 100, 40, 40)
      );
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("LA SEXO", 8388608, 0.5F)
            .addText("book.test.page1", 1.75F)
            .addImage(new ResourceLocation("hbm:textures/gui/book/smileman.png"), 100, 40, 40)
      );
      pages.add(new ItemGuideBook.GuidePage().addText("test test"));
      pages.add(new ItemGuideBook.GuidePage().addText("test test test"));
      pages.add(new ItemGuideBook.GuidePage().addText("test test"));
      pages.add(new ItemGuideBook.GuidePage().addText("test test test"));
      pages.add(new ItemGuideBook.GuidePage().addText("test test"));
      return pages;
   }

   public static List<ItemGuideBook.GuidePage> statFacRBMK() {
      List<ItemGuideBook.GuidePage> pages = new ArrayList<>();
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("book.rbmk.title1", 8388608, 1.0F)
            .addText("book.rbmk.page1", 2.0F)
            .addImage(new ResourceLocation("hbm:textures/gui/book/rbmk1.png"), 90, 80, 60)
      );
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("book.rbmk.title2", 8388608, 1.0F)
            .addText("book.rbmk.page2", 2.0F)
            .addImage(new ResourceLocation("hbm:textures/gui/book/rbmk2.png"), 95, 52, 52)
      );
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("book.rbmk.title3", 8388608, 1.0F)
            .addText("book.rbmk.page3", 2.0F)
            .addImage(new ResourceLocation("hbm:textures/gui/book/rbmk3.png"), 95, 88, 52)
      );
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("book.rbmk.title4", 8388608, 1.0F)
            .addText("book.rbmk.page4", 2.0F)
            .addImage(new ResourceLocation("hbm:textures/gui/book/rbmk4.png"), 95, 88, 52)
      );
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("book.rbmk.title5", 8388608, 1.0F)
            .addText("book.rbmk.page5", 2.0F)
            .addImage(new ResourceLocation("hbm:textures/gui/book/rbmk5.png"), 95, 80, 42)
      );
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("book.rbmk.title6", 8388608, 1.0F)
            .addText("book.rbmk.page6", 2.0F)
            .addImage(new ResourceLocation("hbm:textures/gui/book/rbmk6.png"), 90, 100, 60)
      );
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("book.rbmk.title7", 8388608, 1.0F)
            .addText("book.rbmk.page7", 2.0F)
            .addImage(new ResourceLocation("hbm:textures/gui/book/rbmk7.png"), 95, 52, 52)
      );
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("book.rbmk.title8", 8388608, 1.0F)
            .addText("book.rbmk.page8", 2.0F)
            .addImage(new ResourceLocation("hbm:textures/gui/book/rbmk8.png"), 95, 88, 52)
      );
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("book.rbmk.title9", 8388608, 1.0F)
            .addText("book.rbmk.page9", 2.0F)
            .addImage(new ResourceLocation("hbm:textures/gui/book/rbmk9.png"), 95, 88, 52)
      );
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("book.rbmk.title10", 8388608, 1.0F)
            .addText("book.rbmk.page10", 2.0F)
            .addImage(new ResourceLocation("hbm:textures/gui/book/rbmk10.png"), 95, 88, 52)
      );
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("book.rbmk.title11", 8388608, 1.0F)
            .addText("book.rbmk.page11", 2.0F)
            .addImage(new ResourceLocation("hbm:textures/gui/book/rbmk11.png"), 75, 85, 72)
      );
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("book.rbmk.title12", 8388608, 1.0F)
            .addText("book.rbmk.page12", 2.0F)
            .addImage(new ResourceLocation("hbm:textures/gui/book/rbmk12.png"), 90, 80, 60)
      );
      pages.add(new ItemGuideBook.GuidePage().addTitle("book.rbmk.title13", 8388608, 1.0F).addText("book.rbmk.page13", 2.0F));
      pages.add(new ItemGuideBook.GuidePage().addText("book.rbmk.page14", 2.0F).addImage(new ResourceLocation("hbm:textures/gui/book/rbmk13.png"), 70, 103, 78));
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("book.rbmk.title15", 8388608, 1.0F)
            .addText("book.rbmk.page15", 2.0F)
            .addImage(new ResourceLocation("hbm:textures/gui/book/rbmk15.png"), 100, 48, 48)
      );
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("book.rbmk.title16", 8388608, 1.0F)
            .addText("book.rbmk.page16", 2.0F)
            .addImage(new ResourceLocation("hbm:textures/gui/book/rbmk16.png"), 50, 70, 100)
      );
      return pages;
   }

   public static List<ItemGuideBook.GuidePage> statFacHadron() {
      List<ItemGuideBook.GuidePage> pages = new ArrayList<>();

      for (int i = 1; i <= 9; i++) {
         pages.add(new ItemGuideBook.GuidePage().addTitle("book.error.title" + i, 8388608, 1.0F).addText("book.error.page" + i, 2.0F));
      }

      return pages;
   }

   public static List<ItemGuideBook.GuidePage> statFacStarter() {
      List<ItemGuideBook.GuidePage> pages = new ArrayList<>();
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("book.starter.title1", 8388608, 1.0F)
            .addText("book.starter.page1", 2.0F)
            .addImage(new ResourceLocation("hbm:textures/gui/book/starter1.png"), 96, 101, 56)
      );
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("book.starter.title2", 8388608, 1.0F)
            .addText("book.starter.page2", 2.0F)
            .addImage(new ResourceLocation("hbm:textures/items/mask_piss.png"), 85, 64, 64)
      );
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("book.starter.title3", 8388608, 1.0F)
            .addText("book.starter.page3", 2.0F)
            .addImage(new ResourceLocation("hbm:textures/gui/book/starter3.png"), 89, 100, 64)
      );
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("book.starter.title4", 8388608, 1.0F)
            .addText("book.starter.page4", 1.4F, 0, 6, 72)
            .addImage(new ResourceLocation("hbm:textures/items/template_folder.png"), 72, 30, 24, 24)
            .addImage(new ResourceLocation("hbm:textures/items/stamp_iron_flat.png"), 72, 60, 24, 24)
            .addImage(new ResourceLocation("hbm:textures/items/assembly_template.png"), 72, 90, 24, 24)
            .addImage(new ResourceLocation("hbm:textures/items/chemistry_template.png"), 72, 120, 24, 24)
      );
      pages.add(new ItemGuideBook.GuidePage().addTitle("book.starter.title5", 8388608, 1.0F).addText("book.starter.page5", 2.0F));
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("book.starter.title6", 8388608, 1.0F)
            .addText("book.starter.page6a", 2.0F)
            .addText("book.starter.page6b", 2.0F, 0, 96, 100)
            .addImage(new ResourceLocation("hbm:textures/gui/book/starter6.png"), 9, 89, 84, 36)
      );
      pages.add(
         new ItemGuideBook.GuidePage()
            .addText("book.starter.page7a", 2.0F)
            .addText("book.starter.page7b", 2.0F, 0, 95, 100)
            .addImage(new ResourceLocation("hbm:textures/gui/book/starter7.png"), 9, 67, 84, 58)
      );
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("book.starter.title8", 8388608, 1.0F)
            .addText("book.starter.page8a", 2.0F, 0, -1, 50)
            .addText("book.starter.page8b", 2.0F, 50, 70, 50)
            .addImage(new ResourceLocation("hbm:textures/gui/book/starter8a.png"), 53, 36, 47, 61)
            .addImage(new ResourceLocation("hbm:textures/gui/book/starter8b.png"), 0, 102, 47, 61)
      );
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("book.starter.title9", 8388608, 1.0F)
            .addText("book.starter.page9", 2.0F)
            .addImage(new ResourceLocation("hbm:textures/items/ingot_polymer.png"), 4, 106, 24, 24)
            .addImage(new ResourceLocation("hbm:textures/items/ingot_desh.png"), 28, 130, 24, 24)
            .addImage(new ResourceLocation("hbm:textures/items/solid_fuel_presto_triplet.png"), 52, 106, 24, 24)
            .addImage(new ResourceLocation("hbm:textures/items/canister_gasoline.png"), 76, 130, 24, 24)
      );
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("book.starter.title10", 8388608, 1.0F)
            .addText("book.starter.page10", 2.0F)
            .addImage(new ResourceLocation("hbm:textures/gui/book/starter10.png"), 0, 115, 100, 39)
      );
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("book.starter.title11", 8388608, 1.0F)
            .addText("book.starter.page11", 2.0F, 0, -1, 60)
            .addImage(new ResourceLocation("hbm:textures/gui/book/starter11a.png"), 61, 36, 45, 57)
            .addImage(new ResourceLocation("hbm:textures/gui/book/starter11b.png"), 61, 97, 45, 57)
      );
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("book.starter.title12", 16698880, 1.0F)
            .addText("book.starter.page12a", 3.0F)
            .addText("book.starter.page12b", 2.0F, 0, 20, 100)
      );
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("book.starter.title13", 8388608, 1.0F)
            .addText("book.starter.page13", 2.0F)
            .addImage(new ResourceLocation("hbm:textures/gui/book/starter13.png"), 110, 84, 42)
      );
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("book.starter.title14", 8388608, 1.0F)
            .addText("book.starter.page14", 2.0F, 0, 54, 100)
            .addImage(new ResourceLocation("hbm:textures/gui/book/starter14.png"), 34, 100, 46)
      );
      pages.add(new ItemGuideBook.GuidePage().addTitle("book.starter.title15", 8388608, 1.0F).addText("book.starter.page15", 2.0F));
      pages.add(new ItemGuideBook.GuidePage().addTitle("book.starter.title16", 8388608, 1.0F).addText("book.starter.page16", 2.0F));
      pages.add(new ItemGuideBook.GuidePage());
      pages.add(
         new ItemGuideBook.GuidePage()
            .addTitle("book.starter.title18", 8388608, 1.0F)
            .addText("book.starter.page18", 2.0F)
            .addImage(new ResourceLocation("hbm:textures/gui/book/starter18.png"), 10, 69, 100, 100)
      );
      return pages;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return null;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIScreenGuide(player);
   }

   public static enum BookType {
      TEST("book.test.cover", 2.0F, ItemGuideBook.statFacTest()),
      RBMK("book.rbmk.cover", 1.5F, ItemGuideBook.statFacRBMK()),
      HADRON("book.error.cover", 1.5F, ItemGuideBook.statFacHadron()),
      STARTER("book.starter.cover", 1.5F, ItemGuideBook.statFacStarter());

      public List<ItemGuideBook.GuidePage> pages;
      public float titleScale;
      public String title;

      private BookType(String title, float titleScale, List<ItemGuideBook.GuidePage> pages) {
         this.title = title;
         this.titleScale = titleScale;
         this.pages = pages;
      }

      public static ItemGuideBook.BookType getType(int i) {
         return values()[Math.abs(i) % values().length];
      }
   }

   public static class GuideImage {
      public ResourceLocation image;
      public int x;
      public int y;
      public int sizeX;
      public int sizeY;

      public GuideImage(ResourceLocation image, int x, int y, int sizeX, int sizeY) {
         this.image = image;
         this.x = x;
         this.y = y;
         this.sizeX = sizeX;
         this.sizeY = sizeY;
      }
   }

   public static class GuidePage {
      public String title;
      public int titleColor;
      public float titleScale;
      public List<ItemGuideBook.GuideText> texts = new ArrayList<>();
      public List<ItemGuideBook.GuideImage> images = new ArrayList<>();

      public ItemGuideBook.GuidePage addTitle(String title, int color, float scale) {
         this.title = title;
         this.titleColor = color;
         this.titleScale = scale;
         return this;
      }

      public ItemGuideBook.GuidePage addText(String text) {
         this.texts.add(new ItemGuideBook.GuideText(text));
         return this;
      }

      public ItemGuideBook.GuidePage addText(String text, float scale) {
         this.texts.add(new ItemGuideBook.GuideText(text).setScale(scale));
         return this;
      }

      public ItemGuideBook.GuidePage addText(String text, int xOffset, int yOffset, int width) {
         this.texts.add(new ItemGuideBook.GuideText(text).setSize(xOffset, yOffset, width));
         return this;
      }

      public ItemGuideBook.GuidePage addText(String text, float scale, int xOffset, int yOffset, int width) {
         this.texts.add(new ItemGuideBook.GuideText(text).setSize(xOffset, yOffset, width).setScale(scale));
         return this;
      }

      public ItemGuideBook.GuidePage addImage(ResourceLocation image, int xOffset, int yOffset, int sizeX, int sizeY) {
         this.images.add(new ItemGuideBook.GuideImage(image, xOffset, yOffset, sizeX, sizeY));
         return this;
      }

      public ItemGuideBook.GuidePage addImage(ResourceLocation image, int yOffset, int sizeX, int sizeY) {
         this.images.add(new ItemGuideBook.GuideImage(image, -1, yOffset, sizeX, sizeY));
         return this;
      }
   }

   public static class GuideText {
      public String text;
      public float scale = 1.0F;
      public int xOffset = 0;
      public int yOffset = -1;
      public int width = 100;

      public GuideText(String text) {
         this.text = text;
      }

      public ItemGuideBook.GuideText setScale(float scale) {
         this.scale = scale;
         return this;
      }

      public ItemGuideBook.GuideText setSize(int xOffset, int yOffset, int width) {
         this.xOffset = xOffset;
         this.yOffset = yOffset;
         this.width = width;
         return this;
      }
   }
}
