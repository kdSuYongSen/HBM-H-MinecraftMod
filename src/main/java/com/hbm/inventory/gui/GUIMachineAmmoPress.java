package com.hbm.inventory.gui;

import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.container.ContainerMachineAmmoPress;
import com.hbm.inventory.recipes.AmmoPressRecipes;
import com.hbm.items.ModItems;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.TileEntityMachineAmmoPress;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class GUIMachineAmmoPress extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_ammo_press.png");
   private TileEntityMachineAmmoPress press;
   private List<AmmoPressRecipes.AmmoPressRecipe> recipes = new ArrayList<>();
   int index;
   int size;
   int selection;
   private GuiTextField search;

   public GUIMachineAmmoPress(InventoryPlayer invPlayer, TileEntityMachineAmmoPress press) {
      super(new ContainerMachineAmmoPress(invPlayer, press));
      this.press = press;
      this.xSize = 176;
      this.ySize = 200;
      this.selection = press.selectedRecipe;
      this.regenerateRecipes();
   }

   public void initGui() {
      super.initGui();
      Keyboard.enableRepeatEvents(true);
      this.search = new GuiTextField(this.fontRendererObj, this.guiLeft + 10, this.guiTop + 75, 66, 12);
      this.search.setTextColor(-1);
      this.search.setDisabledTextColour(-1);
      this.search.setEnableBackgroundDrawing(false);
      this.search.setMaxStringLength(25);
   }

   private void regenerateRecipes() {
      this.recipes.clear();
      this.recipes.addAll(AmmoPressRecipes.recipes);
      this.resetPaging();
   }

   private void search(String search) {
      search = search.toLowerCase(Locale.US);
      this.recipes.clear();
      if (search.isEmpty()) {
         this.recipes.addAll(AmmoPressRecipes.recipes);
      } else {
         for (AmmoPressRecipes.AmmoPressRecipe recipe : AmmoPressRecipes.recipes) {
            if (recipe.output.getDisplayName().toLowerCase(Locale.US).contains(search)) {
               this.recipes.add(recipe);
            }
         }
      }

      this.resetPaging();
   }

   private void resetPaging() {
      this.index = 0;
      this.size = Math.max(0, (int)Math.ceil((this.recipes.size() - 12) / 3.0));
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

      for (int i = this.index * 3; i < this.index * 3 + 12 && i < this.recipes.size(); i++) {
         int ind = i - this.index * 3;
         int ix = 16 + 18 * (ind / 3);
         int iy = 17 + 18 * (ind % 3);
         if (this.guiLeft + ix <= x && this.guiLeft + ix + 18 > x && this.guiTop + iy < y && this.guiTop + iy + 18 >= y) {
            AmmoPressRecipes.AmmoPressRecipe recipe = this.recipes.get(i);
            this.renderToolTip(recipe.output, x, y);
         }
      }
   }

   protected void mouseClicked(int x, int y, int k) {
      super.mouseClicked(x, y, k);
      this.search.mouseClicked(x, y, k);
      if (this.guiLeft + 7 <= x && this.guiLeft + 7 + 9 > x && this.guiTop + 17 < y && this.guiTop + 17 + 54 >= y) {
         this.click();
         if (this.index > 0) {
            this.index--;
         }
      } else if (this.guiLeft + 88 <= x && this.guiLeft + 88 + 9 > x && this.guiTop + 17 < y && this.guiTop + 17 + 54 >= y) {
         this.click();
         if (this.index < this.size) {
            this.index++;
         }
      } else {
         for (int i = this.index * 3; i < this.index * 3 + 12 && i < this.recipes.size(); i++) {
            int ind = i - this.index * 3;
            int ix = 16 + 18 * (ind / 3);
            int iy = 17 + 18 * (ind % 3);
            if (this.guiLeft + ix <= x && this.guiLeft + ix + 18 > x && this.guiTop + iy < y && this.guiTop + iy + 18 >= y) {
               int newSelection = AmmoPressRecipes.recipes.indexOf(this.recipes.get(i));
               if (this.selection != newSelection) {
                  this.selection = newSelection;
               } else {
                  this.selection = -1;
               }

               NBTTagCompound data = new NBTTagCompound();
               data.setInteger("selection", this.selection);
               PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.press.xCoord, this.press.yCoord, this.press.zCoord));
               this.click();
               return;
            }
         }
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.press.hasCustomInventoryName() ? this.press.getInventoryName() : I18n.format(this.press.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 16777215);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.guiLeft + 7 <= x && this.guiLeft + 7 + 9 > x && this.guiTop + 17 < y && this.guiTop + 17 + 54 >= y) {
         this.drawTexturedModalRect(this.guiLeft + 7, this.guiTop + 17, 176, 0, 9, 54);
      }

      if (this.guiLeft + 88 <= x && this.guiLeft + 88 + 9 > x && this.guiTop + 17 < y && this.guiTop + 17 + 54 >= y) {
         this.drawTexturedModalRect(this.guiLeft + 88, this.guiTop + 17, 185, 0, 9, 54);
      }

      if (this.search.isFocused()) {
         this.drawTexturedModalRect(this.guiLeft + 8, this.guiTop + 72, 176, 54, 70, 16);
      }

      for (int i = this.index * 3; i < this.index * 3 + 12 && i < this.recipes.size(); i++) {
         int ind = i - this.index * 3;
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         RenderHelper.enableGUIStandardItemLighting();
         GL11.glDisable(2896);
         GL11.glEnable(32826);
         AmmoPressRecipes.AmmoPressRecipe recipe = this.recipes.get(i);
         FontRenderer font = null;
         if (recipe.output != null) {
            font = recipe.output.getItem().getFontRenderer(recipe.output);
         }

         if (font == null) {
            font = this.fontRendererObj;
         }

         itemRender.zLevel = 100.0F;
         itemRender.renderItemAndEffectIntoGUI(
            font, this.mc.getTextureManager(), recipe.output, this.guiLeft + 17 + 18 * (ind / 3), this.guiTop + 18 + 18 * (ind % 3)
         );
         itemRender.zLevel = 0.0F;
         GL11.glEnable(3008);
         GL11.glDisable(2896);
         this.mc.getTextureManager().bindTexture(texture);
         this.zLevel = 300.0F;
         if (this.selection == AmmoPressRecipes.recipes.indexOf(this.recipes.get(i))) {
            this.drawTexturedModalRect(this.guiLeft + 16 + 18 * (ind / 3), this.guiTop + 17 + 18 * (ind % 3), 194, 0, 18, 18);
         } else {
            this.drawTexturedModalRect(this.guiLeft + 16 + 18 * (ind / 3), this.guiTop + 17 + 18 * (ind % 3), 212, 0, 18, 18);
         }

         GL11.glPushMatrix();
         GL11.glTranslated(this.guiLeft + 17 + 18 * (ind / 3) + 8, this.guiTop + 18 + 18 * (ind % 3) + 8, 0.0);
         GL11.glScaled(0.5, 0.5, 1.0);
         itemRender.renderItemOverlayIntoGUI(font, this.mc.getTextureManager(), recipe.output, 0, 0, recipe.output.stackSize + "");
         GL11.glPopMatrix();
      }

      if (this.selection >= 0 && this.selection < AmmoPressRecipes.recipes.size()) {
         AmmoPressRecipes.AmmoPressRecipe recipex = AmmoPressRecipes.recipes.get(this.selection);

         for (int i = 0; i < 9; i++) {
            RecipesCommon.AStack stack = recipex.input[i];
            if (stack != null && this.press.slots[i] == null) {
               List<ItemStack> inputs = stack.extractForNEI();
               ItemStack input = inputs.size() <= 0
                  ? new ItemStack(ModItems.nothing)
                  : inputs.get((int)(Math.abs(System.currentTimeMillis() / 1000L) % inputs.size()));
               RenderHelper.enableGUIStandardItemLighting();
               GL11.glDisable(2896);
               GL11.glEnable(32826);
               FontRenderer fontx = input.getItem().getFontRenderer(input);
               if (fontx == null) {
                  fontx = this.fontRendererObj;
               }

               itemRender.zLevel = 10.0F;
               itemRender.renderItemAndEffectIntoGUI(
                  fontx, this.mc.getTextureManager(), input, this.guiLeft + 116 + 18 * (i % 3), this.guiTop + 18 + 18 * (i / 3)
               );
               itemRender.renderItemOverlayIntoGUI(
                  fontx,
                  this.mc.getTextureManager(),
                  input,
                  this.guiLeft + 116 + 18 * (i % 3),
                  this.guiTop + 18 + 18 * (i / 3),
                  input.stackSize > 1 ? input.stackSize + "" : null
               );
               itemRender.zLevel = 0.0F;
               GL11.glEnable(3008);
               GL11.glDisable(2896);
               Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
               this.zLevel = 300.0F;
               OpenGlHelper.glBlendFunc(770, 771, 1, 0);
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.5F);
               GL11.glEnable(3042);
               this.drawTexturedModalRect(this.guiLeft + 116 + 18 * (i % 3), this.guiTop + 18 + 18 * (i / 3), 116 + 18 * (i % 3), 18 + 18 * (i / 3), 18, 18);
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               GL11.glDisable(3042);
            }
         }
      }

      RenderHelper.disableStandardItemLighting();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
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
