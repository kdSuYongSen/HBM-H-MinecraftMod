package com.hbm.inventory.gui;

import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.recipes.PedestalRecipes;
import com.hbm.items.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIScreenClayTablet extends GuiScreen {
   protected int xSize = 142;
   protected int ySize = 84;
   protected int guiLeft;
   protected int guiTop;
   protected int tabletMeta = 0;
   protected static final ResourceLocation texture = new ResourceLocation("hbm:textures/gui/guide_pedestal.png");

   public void initGui() {
      super.initGui();
      this.guiLeft = (this.width - this.xSize) / 2;
      this.guiTop = (this.height - this.ySize) / 2;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      this.drawDefaultBackground();
      this.drawGuiContainerBackgroundLayer(f, mouseX, mouseY);
      GL11.glDisable(2896);
      this.drawGuiContainerForegroundLayer(mouseX, mouseY);
      GL11.glEnable(2896);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
   }

   protected void drawGuiContainerBackgroundLayer(float f, int i, int j) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      EntityPlayer player = Minecraft.getMinecraft().thePlayer;
      if (player.getHeldItem() != null) {
         this.tabletMeta = player.getHeldItem().getItemDamage();
      }

      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      int tabletOffset = this.tabletMeta == 1 ? 84 : 0;
      int iconOffset = this.tabletMeta == 1 ? 16 : 0;
      float revealChance = this.tabletMeta == 1 ? 0.25F : 0.5F;
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, tabletOffset, this.xSize, this.ySize);
      ArrayList<PedestalRecipes.PedestalRecipe> recipeSet = PedestalRecipes.recipeSets[Math.abs(this.tabletMeta) % PedestalRecipes.recipeSets.length];
      if (player.getHeldItem() != null
         && player.getHeldItem().hasTagCompound()
         && player.getHeldItem().stackTagCompound.hasKey("tabletSeed")
         && !recipeSet.isEmpty()) {
         Random rand = new Random(player.getHeldItem().stackTagCompound.getLong("tabletSeed"));
         PedestalRecipes.PedestalRecipe recipe = recipeSet.get(rand.nextInt(recipeSet.size()));
         if (recipe.extra == PedestalRecipes.PedestalExtraCondition.FULL_MOON) {
            this.drawTexturedModalRect(this.guiLeft + 120, this.guiTop + 62, 142 + iconOffset, 32, 16, 16);
         }

         if (recipe.extra == PedestalRecipes.PedestalExtraCondition.NEW_MOON) {
            this.drawTexturedModalRect(this.guiLeft + 120, this.guiTop + 62, 142 + iconOffset, 48, 16, 16);
         }

         if (recipe.extra == PedestalRecipes.PedestalExtraCondition.SUN) {
            this.drawTexturedModalRect(this.guiLeft + 120, this.guiTop + 62, 142 + iconOffset, 64, 16, 16);
         }

         for (int l = 0; l < 3; l++) {
            for (int r = 0; r < 3; r++) {
               if (rand.nextFloat() > revealChance) {
                  this.drawTexturedModalRect(this.guiLeft + 7 + r * 27, this.guiTop + 7 + l * 27, 142 + iconOffset, 16, 16, 16);
               } else {
                  RecipesCommon.AStack ingredient = recipe.input[r + l * 3];
                  if (ingredient == null) {
                     this.drawTexturedModalRect(this.guiLeft + 7 + r * 27, this.guiTop + 7 + l * 27, 142 + iconOffset, 0, 16, 16);
                  } else {
                     List<ItemStack> inputs = ingredient.extractForNEI();
                     ItemStack input = inputs.size() <= 0
                        ? new ItemStack(ModItems.nothing)
                        : inputs.get((int)(Math.abs(System.currentTimeMillis() / 1000L) % inputs.size()));
                     GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                     RenderHelper.enableGUIStandardItemLighting();
                     GL11.glEnable(32826);
                     FontRenderer font = null;
                     if (input != null) {
                        font = input.getItem().getFontRenderer(recipe.output);
                     }

                     if (font == null) {
                        font = this.fontRendererObj;
                     }

                     itemRender.zLevel = 300.0F;
                     itemRender.renderItemAndEffectIntoGUI(font, this.mc.getTextureManager(), input, this.guiLeft + 7 + r * 27, this.guiTop + 7 + l * 27);
                     itemRender.renderItemOverlayIntoGUI(
                        font,
                        this.mc.getTextureManager(),
                        input,
                        this.guiLeft + 7 + r * 27,
                        this.guiTop + 7 + l * 27,
                        input.stackSize > 1 ? input.stackSize + "" : null
                     );
                     itemRender.zLevel = 0.0F;
                     GL11.glDisable(2896);
                     this.mc.getTextureManager().bindTexture(texture);
                     this.zLevel = 300.0F;
                  }
               }
            }
         }

         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         RenderHelper.enableGUIStandardItemLighting();
         GL11.glEnable(32826);
         FontRenderer fontx = null;
         if (recipe.output != null) {
            fontx = recipe.output.getItem().getFontRenderer(recipe.output);
         }

         if (fontx == null) {
            fontx = this.fontRendererObj;
         }

         itemRender.zLevel = 300.0F;
         itemRender.renderItemAndEffectIntoGUI(fontx, this.mc.getTextureManager(), recipe.output, this.guiLeft + this.xSize / 2 - 8, this.guiTop - 20);
         itemRender.renderItemOverlayIntoGUI(
            fontx,
            this.mc.getTextureManager(),
            recipe.output,
            this.guiLeft + this.xSize / 2 - 8,
            this.guiTop - 20,
            recipe.output.stackSize > 1 ? recipe.output.stackSize + "" : null
         );
         itemRender.zLevel = 0.0F;
         GL11.glDisable(2896);
         this.mc.getTextureManager().bindTexture(texture);
         this.zLevel = 300.0F;
         GL11.glDisable(2929);
         String label = recipe.output.getDisplayName();
         fontx.drawString(label, this.guiLeft + (this.xSize - fontx.getStringWidth(label)) / 2, this.guiTop - 30, 16777215);
      } else {
         for (int l = 0; l < 3; l++) {
            for (int rx = 0; rx < 3; rx++) {
               this.drawTexturedModalRect(this.guiLeft + 7 + rx * 27, this.guiTop + 7 + l * 27, 142 + iconOffset, 16, 16, 16);
            }
         }
      }
   }

   protected void keyTyped(char c, int key) {
      if (key == 1 || key == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
         this.mc.thePlayer.closeScreen();
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
