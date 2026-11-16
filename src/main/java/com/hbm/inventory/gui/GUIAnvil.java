package com.hbm.inventory.gui;

import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.container.ContainerAnvil;
import com.hbm.inventory.recipes.anvil.AnvilRecipes;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.AnvilCraftPacket;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.oredict.OreDictionary;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class GUIAnvil extends GuiInfoContainer {
   public static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_anvil.png");
   private int tier;
   private List<AnvilRecipes.AnvilConstructionRecipe> originList = new ArrayList<>();
   private List<AnvilRecipes.AnvilConstructionRecipe> recipes = new ArrayList<>();
   int index;
   int size;
   int selection;
   private GuiTextField search;
   private InventoryPlayer playerInventory;
   private AnvilRecipes.OverlayType state = AnvilRecipes.OverlayType.NONE;
   int lastSize = 1;

   public GUIAnvil(InventoryPlayer player, int tier) {
      super(new ContainerAnvil(player, tier));
      this.tier = tier;
      this.xSize = 176;
      this.ySize = 222;
      this.playerInventory = player;

      for (AnvilRecipes.AnvilConstructionRecipe recipe : AnvilRecipes.getConstruction()) {
         if (recipe.isTierValid(this.tier)) {
            this.originList.add(recipe);
         }
      }

      this.regenerateRecipes();
      this.guiLeft = (this.width - this.xSize) / 2;
      this.guiTop = (this.height - this.ySize) / 2;
   }

   public void initGui() {
      super.initGui();
      Keyboard.enableRepeatEvents(true);
      this.search = new GuiTextField(this.fontRendererObj, this.guiLeft + 10, this.guiTop + 111, 84, 12);
      this.search.setTextColor(-1);
      this.search.setDisabledTextColour(-1);
      this.search.setEnableBackgroundDrawing(false);
      this.search.setMaxStringLength(25);
   }

   public void focusRecipe(AnvilRecipes.AnvilConstructionRecipe target) {
      if (target != null) {
         if (this.originList.contains(target)) {
            this.search.setText("");
            this.regenerateRecipes();
            int pos = this.recipes.indexOf(target);
            if (pos >= 0) {
               this.selection = pos;
               this.index = MathHelper.clamp_int(pos / 2, 0, this.size);
            }
         }
      }
   }

   private boolean matchState(AnvilRecipes.AnvilConstructionRecipe recipe) {
      return this.state == AnvilRecipes.OverlayType.NONE || recipe.getOverlay() == this.state;
   }

   private void regenerateRecipes() {
      this.recipes.clear();

      for (AnvilRecipes.AnvilConstructionRecipe recipe : this.originList) {
         if (this.matchState(recipe)) {
            this.recipes.add(recipe);
         }
      }

      this.resetPaging();
   }

   private void search(String search) {
      search = search.toLowerCase(Locale.US);
      this.recipes.clear();
      if (search.isEmpty()) {
         for (AnvilRecipes.AnvilConstructionRecipe recipe : this.originList) {
            if (this.matchState(recipe)) {
               this.recipes.add(recipe);
            }
         }
      } else {
         for (AnvilRecipes.AnvilConstructionRecipe recipex : this.originList) {
            for (String s : this.recipeToSearchList(recipex)) {
               if (s.contains(search)) {
                  this.recipes.add(recipex);
                  break;
               }
            }
         }
      }

      this.resetPaging();
   }

   private void resetPaging() {
      this.index = 0;
      this.selection = -1;
      this.size = Math.max(0, (int)Math.ceil((this.recipes.size() - 10) / 2.0));
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);

      for (Object obj : this.inventorySlots.inventorySlots) {
         Slot slot = (Slot)obj;
         if (this.func_146978_c(slot.xDisplayPosition, slot.yDisplayPosition, 16, 16, x, y) && slot.getHasStack()) {
            return;
         }
      }

      if (this.guiLeft <= x
         && this.guiLeft + this.xSize > x
         && this.guiTop < y
         && this.guiTop + this.ySize >= y
         && this.getSlotAtPosition(x, y) == null
         && !Mouse.isButtonDown(0)
         && !Mouse.isButtonDown(1)
         && Mouse.next()) {
         int scroll = Mouse.getEventDWheel();
         if (scroll > 0 && this.index > 0) {
            this.index--;
         }

         if (scroll < 0 && this.index < this.size) {
            this.index++;
         }
      }
   }

   protected void mouseClicked(int x, int y, int k) {
      super.mouseClicked(x, y, k);
      this.search.mouseClicked(x, y, k);
      if (this.guiLeft + 7 <= x && this.guiLeft + 7 + 9 > x && this.guiTop + 71 < y && this.guiTop + 71 + 36 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         if (this.index > 0) {
            this.index--;
         }
      } else if (this.guiLeft + 106 <= x && this.guiLeft + 106 + 9 > x && this.guiTop + 71 < y && this.guiTop + 71 + 36 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         if (this.index < this.size) {
            this.index++;
         }
      } else if (this.guiLeft + 52 <= x && this.guiLeft + 52 + 18 > x && this.guiTop + 53 < y && this.guiTop + 53 + 18 >= y) {
         if (this.selection != -1) {
            this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
            PacketDispatcher.wrapper.sendToServer(new AnvilCraftPacket(this.recipes.get(this.selection), Keyboard.isKeyDown(42) ? 1 : 0));
         }
      } else if (this.guiLeft + 88 <= x && this.guiLeft + 88 + 18 > x && this.guiTop + 53 < y && this.guiTop + 53 + 18 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         AnvilRecipes.OverlayType[] values = AnvilRecipes.OverlayType.values();
         this.state = values[(this.state.ordinal() + 1) % values.length];
         this.regenerateRecipes();
      } else {
         for (int i = this.index * 2; i < this.index * 2 + 10 && i < this.recipes.size(); i++) {
            int ind = i - this.index * 2;
            int ix = 16 + 18 * (ind / 2);
            int iy = 71 + 18 * (ind % 2);
            if (this.guiLeft + ix <= x && this.guiLeft + ix + 18 > x && this.guiTop + iy < y && this.guiTop + iy + 18 >= y) {
               if (this.selection != i) {
                  this.selection = i;
               } else {
                  this.selection = -1;
               }

               this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
               return;
            }
         }
      }
   }

   protected void drawGuiContainerForegroundLayer(int mX, int mY) {
      String name = I18n.format("container.anvil", new Object[]{this.tier});
      this.fontRendererObj.drawString(name, 61 - this.fontRendererObj.getStringWidth(name) / 2, 8, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
      if (this.selection >= 0) {
         AnvilRecipes.AnvilConstructionRecipe recipe = this.recipes.get(this.selection);
         List<String> list = this.recipeToList(recipe, this.playerInventory);
         int longest = 0;

         for (String s : list) {
            int length = this.fontRendererObj.getStringWidth(s);
            if (length > longest) {
               longest = length;
            }
         }

         double scale = 0.5;
         GL11.glScaled(scale, scale, scale);
         int offset = 0;

         for (String sx : list) {
            this.fontRendererObj.drawString(sx, 260, 50 + offset, 16777215);
            offset += 9;
         }

         this.lastSize = (int)(longest * scale);
         GL11.glScaled(1.0 / scale, 1.0 / scale, 1.0 / scale);
      } else {
         this.lastSize = 0;
      }

      this.drawCustomInfoStat(
         mX,
         mY,
         this.guiLeft + 88,
         this.guiTop + 53,
         18,
         18,
         mX - this.guiLeft,
         mY - this.guiTop,
         new String[]{
            this.state == AnvilRecipes.OverlayType.NONE
               ? "All recipes"
               : (
                  this.state == AnvilRecipes.OverlayType.SMITHING
                     ? "Smithing"
                     : (this.state == AnvilRecipes.OverlayType.CONSTRUCTION ? "Construction" : "Recycling")
               )
         }
      );
   }

   public List<String> recipeToList(AnvilRecipes.AnvilConstructionRecipe recipe, InventoryPlayer inventory) {
      List<String> list = new ArrayList<>();
      list.add(EnumChatFormatting.YELLOW + "Inputs:");

      for (RecipesCommon.AStack stack : recipe.input) {
         if (stack instanceof RecipesCommon.ComparableStack) {
            RecipesCommon.ComparableStack input = (RecipesCommon.ComparableStack)stack;
            boolean hasItem = false;
            int amount = 0;

            for (int i = 0; i < inventory.mainInventory.length; i++) {
               ItemStack stackItem = inventory.mainInventory[i];
               if (stackItem != null && input.matchesRecipe(stackItem, true)) {
                  hasItem = true;
                  amount += stackItem.stackSize;
               }
            }

            if (hasItem && amount >= stack.stacksize) {
               list.add(">" + input.stacksize + "x " + input.toStack().getDisplayName());
            } else {
               list.add(EnumChatFormatting.RED + ">" + input.stacksize + "x " + input.toStack().getDisplayName());
            }
         } else if (stack instanceof RecipesCommon.OreDictStack) {
            RecipesCommon.OreDictStack input = (RecipesCommon.OreDictStack)stack;
            ArrayList<ItemStack> ores = OreDictionary.getOres(input.name);
            if (ores.size() <= 0) {
               list.add("I AM ERROR");
            } else {
               boolean hasItem = false;
               int amount = 0;

               for (int ix = 0; ix < inventory.mainInventory.length; ix++) {
                  ItemStack stackItem = inventory.mainInventory[ix];
                  if (stackItem != null && input.matchesRecipe(stackItem, true)) {
                     hasItem = true;
                     amount += stackItem.stackSize;
                  }
               }

               ItemStack inStack = ores.get((int)(Math.abs(System.currentTimeMillis() / 1000L) % ores.size()));
               if (hasItem && amount >= stack.stacksize) {
                  list.add(">" + input.stacksize + "x " + inStack.getDisplayName());
               } else {
                  list.add(EnumChatFormatting.RED + ">" + input.stacksize + "x " + inStack.getDisplayName());
               }
            }
         }
      }

      list.add("");
      list.add(EnumChatFormatting.YELLOW + "Outputs:");

      for (AnvilRecipes.AnvilOutput stackx : recipe.output) {
         list.add(">" + stackx.stack.stackSize + "x " + stackx.stack.getDisplayName() + (stackx.chance != 1.0F ? " (" + stackx.chance * 100.0F + "%)" : ""));
      }

      return list;
   }

   public List<String> recipeToSearchList(AnvilRecipes.AnvilConstructionRecipe recipe) {
      List<String> list = new ArrayList<>();

      for (RecipesCommon.AStack stack : recipe.input) {
         if (stack instanceof RecipesCommon.ComparableStack) {
            ItemStack input = ((RecipesCommon.ComparableStack)stack).toStack();

            try {
               list.add(input.getDisplayName().toLowerCase(Locale.US));
            } catch (Exception var11) {
               list.add("I AM ERROR");
            }
         } else if (stack instanceof RecipesCommon.OreDictStack) {
            RecipesCommon.OreDictStack input = (RecipesCommon.OreDictStack)stack;
            ArrayList<ItemStack> ores = OreDictionary.getOres(input.name);
            if (ores.size() > 0) {
               for (ItemStack ore : ores) {
                  try {
                     list.add(ore.getDisplayName().toLowerCase(Locale.US));
                  } catch (Exception var10) {
                     list.add("I AM ERROR");
                  }
               }
            }
         }
      }

      for (AnvilRecipes.AnvilOutput stackx : recipe.output) {
         list.add(stackx.stack.getDisplayName().toLowerCase(Locale.US));
      }

      return list;
   }

   protected void drawGuiContainerBackgroundLayer(float inter, int mX, int mY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int slide = MathHelper.clamp_int(this.lastSize - 42, 0, 1000);

      for (int mul = 1; slide >= 51 * mul; mul++) {
         this.drawTexturedModalRect(this.guiLeft + 125 + 51 * mul, this.guiTop + 17, 125, 17, 54, 108);
      }

      this.drawTexturedModalRect(this.guiLeft + 125 + slide, this.guiTop + 17, 125, 17, 54, 108);
      if (this.search.isFocused()) {
         this.drawTexturedModalRect(this.guiLeft + 8, this.guiTop + 108, 168, 222, 88, 16);
      }

      if (this.guiLeft + 7 <= mX && this.guiLeft + 7 + 9 > mX && this.guiTop + 71 < mY && this.guiTop + 71 + 36 >= mY) {
         this.drawTexturedModalRect(this.guiLeft + 7, this.guiTop + 71, 176, 186, 9, 36);
      }

      if (this.guiLeft + 106 <= mX && this.guiLeft + 106 + 9 > mX && this.guiTop + 71 < mY && this.guiTop + 71 + 36 >= mY) {
         this.drawTexturedModalRect(this.guiLeft + 106, this.guiTop + 71, 185, 186, 9, 36);
      }

      if (this.guiLeft + 52 <= mX && this.guiLeft + 52 + 18 > mX && this.guiTop + 53 < mY && this.guiTop + 53 + 18 >= mY) {
         this.drawTexturedModalRect(this.guiLeft + 52, this.guiTop + 53, 176, 150, 18, 18);
      }

      if (this.state == AnvilRecipes.OverlayType.SMITHING) {
         this.drawTexturedModalRect(this.guiLeft + 88, this.guiTop + 53, 200, 0, 18, 18);
         if (this.guiLeft + 88 <= mX && this.guiLeft + 88 + 18 > mX && this.guiTop + 53 < mY && this.guiTop + 53 + 18 >= mY) {
            this.drawTexturedModalRect(this.guiLeft + 88, this.guiTop + 53, 200, 18, 18, 18);
         }
      } else if (this.state == AnvilRecipes.OverlayType.CONSTRUCTION) {
         this.drawTexturedModalRect(this.guiLeft + 88, this.guiTop + 53, 218, 0, 18, 18);
         if (this.guiLeft + 88 <= mX && this.guiLeft + 88 + 18 > mX && this.guiTop + 53 < mY && this.guiTop + 53 + 18 >= mY) {
            this.drawTexturedModalRect(this.guiLeft + 88, this.guiTop + 53, 218, 18, 18, 18);
         }
      } else if (this.state == AnvilRecipes.OverlayType.RECYCLING) {
         this.drawTexturedModalRect(this.guiLeft + 88, this.guiTop + 53, 236, 0, 18, 18);
         if (this.guiLeft + 88 <= mX && this.guiLeft + 88 + 18 > mX && this.guiTop + 53 < mY && this.guiTop + 53 + 18 >= mY) {
            this.drawTexturedModalRect(this.guiLeft + 88, this.guiTop + 53, 236, 18, 18, 18);
         }
      }

      for (int i = this.index * 2; i < this.index * 2 + 10 && i < this.recipes.size(); i++) {
         int ind = i - this.index * 2;
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         RenderHelper.enableGUIStandardItemLighting();
         GL11.glDisable(2896);
         GL11.glEnable(32826);
         AnvilRecipes.AnvilConstructionRecipe recipe = this.recipes.get(i);
         ItemStack display = recipe.getDisplay();
         FontRenderer font = null;
         if (display != null) {
            font = display.getItem().getFontRenderer(display);
         }

         if (font == null) {
            font = this.fontRendererObj;
         }

         itemRender.zLevel = 100.0F;
         itemRender.renderItemAndEffectIntoGUI(
            font, this.mc.getTextureManager(), recipe.getDisplay(), this.guiLeft + 17 + 18 * (ind / 2), this.guiTop + 72 + 18 * (ind % 2)
         );
         itemRender.zLevel = 0.0F;
         GL11.glEnable(3008);
         GL11.glDisable(2896);
         this.mc.getTextureManager().bindTexture(texture);
         this.zLevel = 300.0F;
         this.drawTexturedModalRect(this.guiLeft + 16 + 18 * (ind / 2), this.guiTop + 71 + 18 * (ind % 2), 18 + 18 * recipe.getOverlay().ordinal(), 222, 18, 18);
         if (this.selection == i) {
            this.drawTexturedModalRect(this.guiLeft + 16 + 18 * (ind / 2), this.guiTop + 71 + 18 * (ind % 2), 0, 222, 18, 18);
         }
      }

      this.search.drawTextBox();
   }

   protected void keyTyped(char c, int key) {
      if (this.search.textboxKeyTyped(c, key)) {
         this.search(this.search.getText());
      } else {
         super.keyTyped(c, key);
      }
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }
}
