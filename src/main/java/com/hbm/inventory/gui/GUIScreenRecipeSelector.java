package com.hbm.inventory.gui;

import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.gui.element.GUIElements;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipes;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import cpw.mods.fml.common.FMLCommonHandler;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class GUIScreenRecipeSelector extends GuiScreen {
   protected static final ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_recipe_selector.png");
   protected int xSize = 176;
   protected int ySize = 132;
   protected int guiLeft;
   protected int guiTop;
   protected GenericRecipes recipeSet;
   protected List<GenericRecipe> recipes = new ArrayList<>();
   protected GuiTextField search;
   protected int pageIndex;
   protected int size;
   protected String selection;
   public static final String NULL_SELECTION = "null";
   protected int index;
   protected IControlReceiver tile;
   protected GuiScreen previousScreen;
   protected String installedPool;

   public static void openSelector(GenericRecipes recipeSet, IControlReceiver tile, String selection, int index, String installedPool, GuiScreen previousScreen) {
      FMLCommonHandler.instance().showGuiScreen(new GUIScreenRecipeSelector(recipeSet, tile, selection, index, installedPool, previousScreen));
   }

   public GUIScreenRecipeSelector(GenericRecipes recipeSet, IControlReceiver tile, String selection, int index, String installedPool, GuiScreen previousScreen) {
      this.recipeSet = recipeSet;
      this.tile = tile;
      this.selection = selection;
      this.index = index;
      this.installedPool = installedPool;
      this.previousScreen = previousScreen;
      if (this.selection == null) {
         this.selection = "null";
      }

      this.regenerateRecipes();
   }

   public void initGui() {
      super.initGui();
      this.guiLeft = (this.width - this.xSize) / 2;
      this.guiTop = (this.height - this.ySize) / 2;
      Keyboard.enableRepeatEvents(true);
      this.search = new GuiTextField(this.fontRendererObj, this.guiLeft + 28, this.guiTop + 111, 102, 12);
      this.search.setTextColor(-1);
      this.search.setDisabledTextColour(-1);
      this.search.setEnableBackgroundDrawing(false);
      this.search.setMaxStringLength(32);
   }

   private void regenerateRecipes() {
      this.recipes.clear();

      for (Object o : this.recipeSet.recipeOrderedList) {
         GenericRecipe recipe = (GenericRecipe)o;
         if (!recipe.isPooled() || this.installedPool != null && recipe.isPartOfPool(this.installedPool)) {
            this.recipes.add(recipe);
         }
      }

      this.resetPaging();
   }

   private void search(String search) {
      this.recipes.clear();
      if (search.isEmpty()) {
         this.regenerateRecipes();
      } else {
         for (Object o : this.recipeSet.recipeOrderedList) {
            GenericRecipe recipe = (GenericRecipe)o;
            if (recipe.matchesSearch(search) && (!recipe.isPooled() || this.installedPool != null && recipe.isPartOfPool(this.installedPool))) {
               this.recipes.add(recipe);
            }
         }

         this.resetPaging();
      }
   }

   private void resetPaging() {
      this.pageIndex = 0;
      this.size = Math.max(0, (int)Math.ceil((this.recipes.size() - 40) / 8.0));
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      this.drawDefaultBackground();
      this.drawGuiContainerBackgroundLayer(f, mouseX, mouseY);
      GL11.glDisable(2896);
      this.drawGuiContainerForegroundLayer(mouseX, mouseY);
      GL11.glEnable(2896);
      this.handleScroll();
      if (this.guiLeft + 7 <= mouseX && this.guiLeft + 7 + 144 > mouseX && this.guiTop + 17 < mouseY && this.guiTop + 17 + 90 >= mouseY) {
         for (int i = this.pageIndex * 8; i < this.pageIndex * 8 + 40 && i < this.recipes.size(); i++) {
            int ind = i - this.pageIndex * 8;
            int ix = 7 + 18 * (ind % 8);
            int iy = 17 + 18 * (ind / 8);
            if (this.guiLeft + ix <= mouseX && this.guiLeft + ix + 18 > mouseX && this.guiTop + iy < mouseY && this.guiTop + iy + 18 >= mouseY) {
               GenericRecipe recipe = this.recipes.get(i);
               GUIElements.drawHoveringTextRecipe(recipe.print(), mouseX, mouseY, this.fontRendererObj, itemRender, this.width, this.height);
            }
         }
      }

      if (this.guiLeft + 151 <= mouseX
         && this.guiLeft + 151 + 18 > mouseX
         && this.guiTop + 71 < mouseY
         && this.guiTop + 71 + 18 >= mouseY
         && this.selection != null
         && this.recipeSet.recipeNameMap.containsKey(this.selection)) {
         GenericRecipe recipe = (GenericRecipe)this.recipeSet.recipeNameMap.get(this.selection);
         GUIElements.drawHoveringTextRecipe(recipe.print(), mouseX, mouseY, this.fontRendererObj, itemRender, this.width, this.height);
      }

      if (this.guiLeft + 152 <= mouseX && this.guiLeft + 152 + 16 > mouseX && this.guiTop + 90 < mouseY && this.guiTop + 90 + 16 >= mouseY) {
         this.drawCreativeTabHoveringText(EnumChatFormatting.YELLOW + "Close", mouseX, mouseY);
      }

      if (this.guiLeft + 134 <= mouseX && this.guiLeft + 134 + 16 > mouseX && this.guiTop + 108 < mouseY && this.guiTop + 108 + 16 >= mouseY) {
         this.drawCreativeTabHoveringText(EnumChatFormatting.YELLOW + "Clear search", mouseX, mouseY);
      }

      if (this.guiLeft + 8 <= mouseX && this.guiLeft + 8 + 16 > mouseX && this.guiTop + 108 < mouseY && this.guiTop + 108 + 16 >= mouseY) {
         this.drawCreativeTabHoveringText(EnumChatFormatting.ITALIC + "Press ENTER to toggle focus", mouseX, mouseY);
      }
   }

   protected void handleScroll() {
      if (!Mouse.isButtonDown(0) && !Mouse.isButtonDown(1) && Mouse.next()) {
         int scroll = Mouse.getEventDWheel();
         if (scroll > 0 && this.pageIndex > 0) {
            this.pageIndex--;
         }

         if (scroll < 0 && this.pageIndex < this.size) {
            this.pageIndex++;
         }
      }
   }

   private void drawGuiContainerForegroundLayer(int x, int y) {
      this.search.drawTextBox();
   }

   private void drawGuiContainerBackgroundLayer(float f, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.search.isFocused()) {
         this.drawTexturedModalRect(this.guiLeft + 26, this.guiTop + 108, 0, 132, 106, 16);
      }

      if (this.guiLeft + 152 <= mouseX && this.guiLeft + 152 + 16 > mouseX && this.guiTop + 18 < mouseY && this.guiTop + 18 + 16 >= mouseY) {
         this.drawTexturedModalRect(this.guiLeft + 152, this.guiTop + 18, 176, 0, 16, 16);
      }

      if (this.guiLeft + 152 <= mouseX && this.guiLeft + 152 + 16 > mouseX && this.guiTop + 36 < mouseY && this.guiTop + 36 + 16 >= mouseY) {
         this.drawTexturedModalRect(this.guiLeft + 152, this.guiTop + 36, 176, 16, 16, 16);
      }

      if (this.guiLeft + 152 <= mouseX && this.guiLeft + 152 + 16 > mouseX && this.guiTop + 90 < mouseY && this.guiTop + 90 + 16 >= mouseY) {
         this.drawTexturedModalRect(this.guiLeft + 152, this.guiTop + 90, 176, 32, 16, 16);
      }

      if (this.guiLeft + 134 <= mouseX && this.guiLeft + 134 + 16 > mouseX && this.guiTop + 108 < mouseY && this.guiTop + 108 + 16 >= mouseY) {
         this.drawTexturedModalRect(this.guiLeft + 134, this.guiTop + 108, 176, 48, 16, 16);
      }

      if (this.guiLeft + 8 <= mouseX && this.guiLeft + 8 + 16 > mouseX && this.guiTop + 108 < mouseY && this.guiTop + 108 + 16 >= mouseY) {
         this.drawTexturedModalRect(this.guiLeft + 8, this.guiTop + 108, 176, 64, 16, 16);
      }

      for (int i = this.pageIndex * 8; i < this.pageIndex * 8 + 40 && i < this.recipes.size(); i++) {
         int ind = i - this.pageIndex * 8;
         GenericRecipe recipe = this.recipes.get(i);
         if (recipe.getInternalName().equals(this.selection)) {
            this.drawTexturedModalRect(this.guiLeft + 7 + 18 * (ind % 8), this.guiTop + 17 + 18 * (ind / 8), 192, 0, 18, 18);
         }
      }

      for (int ix = this.pageIndex * 8; ix < this.pageIndex * 8 + 40 && ix < this.recipes.size(); ix++) {
         int ind = ix - this.pageIndex * 8;
         GenericRecipe recipe = this.recipes.get(ix);
         this.renderItem(recipe.getIcon(), 8 + 18 * (ind % 8), 18 + 18 * (ind / 8));
         this.mc.getTextureManager().bindTexture(texture);
      }

      if (this.selection != null && this.recipeSet.recipeNameMap.containsKey(this.selection)) {
         GenericRecipe recipe = (GenericRecipe)this.recipeSet.recipeNameMap.get(this.selection);
         this.renderItem(recipe.getIcon(), 152, 72);
      }
   }

   public void renderItem(ItemStack stack, int x, int y) {
      FontRenderer font = stack.getItem().getFontRenderer(stack);
      if (font == null) {
         font = this.fontRendererObj;
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      RenderHelper.enableGUIStandardItemLighting();
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
      GL11.glEnable(32826);
      itemRender.zLevel = 100.0F;
      itemRender.renderItemAndEffectIntoGUI(font, this.mc.getTextureManager(), stack, this.guiLeft + x, this.guiTop + y);
      itemRender.zLevel = 0.0F;
      GL11.glEnable(3008);
      GL11.glDisable(2896);
   }

   protected void mouseClicked(int x, int y, int k) {
      super.mouseClicked(x, y, k);
      this.search.mouseClicked(x, y, k);
      if (this.guiLeft + 152 <= x && this.guiLeft + 152 + 16 > x && this.guiTop + 18 < y && this.guiTop + 18 + 16 >= y) {
         this.click();
         if (this.pageIndex > 0) {
            this.pageIndex--;
         }
      } else if (this.guiLeft + 152 <= x && this.guiLeft + 152 + 16 > x && this.guiTop + 36 < y && this.guiTop + 36 + 16 >= y) {
         this.click();
         if (this.pageIndex < this.size) {
            this.pageIndex++;
         }
      } else if (this.guiLeft + 134 <= x && this.guiLeft + 134 + 16 > x && this.guiTop + 108 < y && this.guiTop + 108 + 16 >= y) {
         this.search.setText("");
         this.search("");
         this.search.setFocused(true);
      } else {
         for (int i = this.pageIndex * 8; i < this.pageIndex * 8 + 40 && i < this.recipes.size(); i++) {
            int ind = i - this.pageIndex * 8;
            int ix = 7 + 18 * (ind % 8);
            int iy = 17 + 18 * (ind / 8);
            if (this.guiLeft + ix <= x && this.guiLeft + ix + 18 > x && this.guiTop + iy < y && this.guiTop + iy + 18 >= y) {
               String newSelection = this.recipes.get(i).getInternalName();
               if (!newSelection.equals(this.selection)) {
                  this.selection = newSelection;
               } else {
                  this.selection = "null";
               }

               this.click();
               return;
            }
         }

         if (this.guiLeft + 151 <= x && this.guiLeft + 151 + 18 > x && this.guiTop + 71 < y && this.guiTop + 71 + 18 >= y && !"null".equals(this.selection)) {
            this.selection = "null";
            this.click();
         } else {
            if (this.guiLeft + 152 <= x && this.guiLeft + 152 + 16 > x && this.guiTop + 90 < y && this.guiTop + 90 + 16 >= y) {
               FMLCommonHandler.instance().showGuiScreen(this.previousScreen);
            }
         }
      }
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
      NBTTagCompound data = new NBTTagCompound();
      data.setInteger("index", this.index);
      data.setString("selection", this.selection);
      TileEntity te = (TileEntity)this.tile;
      PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, te.xCoord, te.yCoord, te.zCoord));
      this.click();
   }

   protected void keyTyped(char typedChar, int keyCode) {
      if (keyCode == 28) {
         this.search.setFocused(!this.search.isFocused());
      } else if (this.search.textboxKeyTyped(typedChar, keyCode)) {
         this.search(this.search.getText());
      } else {
         if (keyCode == 200) {
            this.pageIndex--;
         }

         if (keyCode == 208) {
            this.pageIndex++;
         }

         if (keyCode == 201) {
            this.pageIndex -= 5;
         }

         if (keyCode == 209) {
            this.pageIndex += 5;
         }

         if (keyCode == 199) {
            this.pageIndex = 0;
         }

         if (keyCode == 207) {
            this.pageIndex = this.size;
         }

         this.pageIndex = MathHelper.clamp_int(this.pageIndex, 0, this.size);
         if (keyCode == 1 || keyCode == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
            FMLCommonHandler.instance().showGuiScreen(this.previousScreen);
         }
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   public void click() {
      this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
   }
}
