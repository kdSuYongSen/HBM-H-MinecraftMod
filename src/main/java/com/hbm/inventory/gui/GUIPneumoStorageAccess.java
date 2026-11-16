package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerPneumoStorageAccess;
import com.hbm.inventory.gui.element.GUIElements;
import com.hbm.tileentity.network.pneumatic.TileEntityPneumoStorageAccess;
import com.hbm.util.BobMathUtil;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class GUIPneumoStorageAccess extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/storage/gui_pneumatic_access.png");
   protected TileEntityPneumoStorageAccess access;
   protected ContainerPneumoStorageAccess container;
   protected GuiTextField search;
   protected int scrollIndex = 0;
   protected int scrollBounds = 1;
   protected boolean wasClicking = false;
   protected boolean draggingScroll = false;
   protected boolean wasMouseinGUI = false;
   protected static int sorting = 0;
   protected static boolean startFocussed = false;

   public GUIPneumoStorageAccess(InventoryPlayer invPlayer, TileEntityPneumoStorageAccess access) {
      super(new ContainerPneumoStorageAccess(invPlayer, access));
      this.container = (ContainerPneumoStorageAccess)this.inventorySlots;
      this.access = access;
      this.xSize = 210;
      this.ySize = 251;
   }

   public void initGui() {
      super.initGui();
      Keyboard.enableRepeatEvents(true);
      boolean reinit = this.search != null;
      String text = reinit ? this.search.getText() : "";
      if (reinit) {
         this.mc.playerController.windowClick(this.inventorySlots.windowId, -667, 0, 0, this.mc.thePlayer);
      }

      this.search = new GuiTextField(this.fontRendererObj, this.guiLeft + 45 + 34, this.guiTop + 127, 86, 12);
      this.search.setTextColor(16777215);
      this.search.setDisabledTextColour(10526880);
      this.search.setEnableBackgroundDrawing(false);
      this.search.setMaxStringLength(50);
      this.search.setText(text);
      if (startFocussed) {
         this.search.setFocused(true);
      }
   }

   public void drawScreen(int x, int y, float interp) {
      this.wasMouseinGUI = this.checkClick(x, y, 0, 0, this.xSize, this.ySize);
      this.scrollBounds = (int)Math.ceil(this.container.getStackCount() / 8.0 - 6.0);
      if (this.scrollBounds < 1) {
         this.scrollBounds = 1;
      }

      if (this.scrollIndex < 0) {
         this.setScroll(0);
      }

      if (this.scrollIndex > this.scrollBounds) {
         this.setScroll(this.scrollBounds);
      }

      boolean isClicking = Mouse.isButtonDown(0);
      if (!isClicking) {
         this.draggingScroll = false;
      }

      if (!this.wasClicking
         && isClicking
         && this.guiLeft + 153 + 34 <= x
         && this.guiLeft + 153 + 34 + 14 > x
         && this.guiTop + 16 < y
         && this.guiTop + 16 + 108 >= y) {
         this.draggingScroll = true;
      }

      if (this.draggingScroll) {
         int range = 92;
         int sY = MathHelper.clamp_int(y - this.guiTop - 24, 0, 92);
         double scrollFrac = (double)sY / range;
         int row = (int)Math.round(this.scrollBounds * scrollFrac);
         this.setScroll(row);
      }

      this.wasClicking = isClicking;
      super.drawScreen(x, y, interp);
      this.drawCustomInfoStat(x, y, this.guiLeft + 7, this.guiTop + 7, 18, 18, x, y, new String[]{"Sorting: " + EnumChatFormatting.YELLOW + "Amount"});
      this.drawCustomInfoStat(x, y, this.guiLeft + 7, this.guiTop + 25, 18, 18, x, y, new String[]{"Sorting: " + EnumChatFormatting.YELLOW + "Item ID"});
      this.drawCustomInfoStat(x, y, this.guiLeft + 7, this.guiTop + 43, 18, 18, x, y, new String[]{"Sorting: " + EnumChatFormatting.YELLOW + "Name"});
      this.drawCustomInfoStat(x, y, this.guiLeft + 7, this.guiTop + 61, 18, 18, x, y, new String[]{"Sorting: " + EnumChatFormatting.YELLOW + "Internal Name"});
      this.drawCustomInfoStat(
         x,
         y,
         this.guiLeft + 7,
         this.guiTop + 79,
         18,
         18,
         x,
         y,
         new String[]{"Focus search by default: " + (startFocussed ? EnumChatFormatting.GREEN + "ON" : EnumChatFormatting.RED + "OFF")}
      );
      this.drawCustomInfoStat(
         x,
         y,
         this.guiLeft + 7,
         this.guiTop + 97,
         18,
         18,
         x,
         y,
         new String[]{
            "Inlude tooltips in search: " + (ContainerPneumoStorageAccess.detailedSearch ? EnumChatFormatting.GREEN + "ON" : EnumChatFormatting.RED + "OFF")
         }
      );
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      if (this.checkClick(x, y, 7, 7, 18, 18)) {
         this.click();
         sorting = 0;
         this.scrollIndex = 0;
         this.container.setSorter(ContainerPneumoStorageAccess.SORT_BY_STACK_SIZE);
      }

      if (this.checkClick(x, y, 7, 25, 18, 18)) {
         this.click();
         sorting = 1;
         this.scrollIndex = 0;
         this.container.setSorter(ContainerPneumoStorageAccess.SORT_BY_ID);
      }

      if (this.checkClick(x, y, 7, 43, 18, 18)) {
         this.click();
         sorting = 2;
         this.scrollIndex = 0;
         this.container.setSorter(ContainerPneumoStorageAccess.SORT_BY_LOCALIZED);
      }

      if (this.checkClick(x, y, 7, 61, 18, 18)) {
         this.click();
         sorting = 3;
         this.scrollIndex = 0;
         this.container.setSorter(ContainerPneumoStorageAccess.SORT_BY_INTERNAL);
      }

      if (this.checkClick(x, y, 7, 79, 18, 18)) {
         this.click();
         startFocussed = !startFocussed;
      }

      if (this.checkClick(x, y, 7, 97, 18, 18)) {
         this.click();
         ContainerPneumoStorageAccess.detailedSearch = !ContainerPneumoStorageAccess.detailedSearch;
         this.container.setSearchString(this.search.getText());
      }

      this.search.mouseClicked(x, y, i);
   }

   public void handleMouseInput() {
      int scrollDir = Mouse.getEventDWheel();
      if (scrollDir != 0 && this.wasMouseinGUI) {
         if (scrollDir > 0) {
            scrollDir = 1;
         }

         if (scrollDir < 0) {
            scrollDir = -1;
         }

         this.setScroll(this.getScroll() - scrollDir);
      } else {
         super.handleMouseInput();
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = I18n.format("container.pneumoStorageAccess", new Object[0]);
      this.fontRendererObj.drawString(name, 122 - this.fontRendererObj.getStringWidth(name) / 2, 5, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 42, this.ySize - 96 + 2, 4210752);
      GL11.glPushMatrix();
      RenderHelper.disableStandardItemLighting();
      GL11.glDisable(2929);
      double scale = 0.5;
      GL11.glScaled(scale, scale, 1.0);

      for (Object o : this.inventorySlots.inventorySlots) {
         if (o instanceof ContainerPneumoStorageAccess.SlotPneumo) {
            ContainerPneumoStorageAccess.SlotPneumo pneumoSlot = (ContainerPneumoStorageAccess.SlotPneumo)o;
            if (pneumoSlot.getHasStack()) {
               String label = BobMathUtil.getShortNumber(pneumoSlot.amount);
               int ix = (int)((pneumoSlot.xDisplayPosition + 16) / scale) - this.fontRendererObj.getStringWidth(label);
               int iy = (int)((pneumoSlot.yDisplayPosition + 16) / scale) - this.fontRendererObj.FONT_HEIGHT;
               this.fontRendererObj.drawStringWithShadow(label, ix, iy, -1);
            }
         }
      }

      GL11.glEnable(2929);
      GL11.glPopMatrix();
      RenderHelper.enableGUIStandardItemLighting();
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft + 34, this.guiTop, 0, 0, 176, this.ySize);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 176, 15, 32, 122);
      this.drawTexturedModalRect(this.guiLeft + 7, this.guiTop + 7 + sorting * 18, 208, 0, 18, 18);
      if (startFocussed) {
         this.drawTexturedModalRect(this.guiLeft + 7, this.guiTop + 79, 208, 18, 18, 18);
      }

      if (ContainerPneumoStorageAccess.detailedSearch) {
         this.drawTexturedModalRect(this.guiLeft + 7, this.guiTop + 97, 208, 18, 18, 18);
      }

      this.drawTexturedModalRect(this.guiLeft + 34 + this.getScrollBarXPos(), this.guiTop + this.getScrollBarYPos(), this.draggingScroll ? 188 : 176, 0, 12, 15);
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 2.0, 0.0);
      this.search.drawTextBox();
      GL11.glPopMatrix();
   }

   public int getScrollBarXPos() {
      return 154;
   }

   public int getScrollBarYPos() {
      int scrollArea = 91;
      double scrollProgress = (double)this.container.listingStart / this.scrollBounds;
      if (scrollProgress > 1.0) {
         scrollProgress = 1.0;
         this.setScroll(this.scrollBounds);
         this.refreshContainer();
      }

      return 17 + (int)(scrollProgress * scrollArea);
   }

   public int getScroll() {
      return MathHelper.clamp_int(this.scrollIndex, 0, this.scrollBounds);
   }

   public void setScroll(int scroll) {
      int prevScroll = this.getScroll();
      this.scrollIndex = MathHelper.clamp_int(scroll, 0, this.scrollBounds);
      if (prevScroll != this.scrollIndex) {
         this.refreshContainer();
      }
   }

   public void refreshContainer() {
      this.mc.playerController.windowClick(this.inventorySlots.windowId, -666, 0, this.scrollIndex, this.mc.thePlayer);
   }

   protected void renderToolTip(ItemStack stack, int x, int y) {
      List list = stack.getTooltip(this.mc.thePlayer, this.mc.gameSettings.advancedItemTooltips);

      for (int line = 0; line < list.size(); line++) {
         if (line == 0) {
            list.set(line, stack.getRarity().rarityColor + (String)list.get(line));
         } else {
            list.set(line, EnumChatFormatting.GRAY + (String)list.get(line));
         }
      }

      FontRenderer font = stack.getItem().getFontRenderer(stack);
      if (font == null) {
         font = this.fontRendererObj;
      }

      GUIElements.drawHoveringText(list, x, y, font, itemRender, this.width, this.height, 2, 10, -267386864, -267386864, 13990991, 11223587);
   }

   protected void keyTyped(char c, int b) {
      if (this.search.textboxKeyTyped(c, b)) {
         this.scrollIndex = 0;
         this.container.setSearchString(this.search.getText());
      } else {
         super.keyTyped(c, b);
      }
   }

   public void onGuiClosed() {
      super.onGuiClosed();
      Keyboard.enableRepeatEvents(false);
   }
}
