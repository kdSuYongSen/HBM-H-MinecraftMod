package com.hbm.inventory.gui;

import codechicken.nei.VisiblityData;
import codechicken.nei.api.INEIGuiHandler;
import codechicken.nei.api.TaggedInventoryArea;
import com.hbm.inventory.SlotPattern;
import com.hbm.inventory.container.ContainerBase;
import com.hbm.inventory.gui.element.GUIElements;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.util.BobMathUtil;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@Interface(
   iface = "codechicken.nei.api.INEIGuiHandler",
   modid = "NotEnoughItems"
)
public abstract class GuiInfoContainer extends GuiContainer implements INEIGuiHandler {
   static final ResourceLocation guiUtil = new ResourceLocation("hbm:textures/gui/gui_utility.png");
   public static final ItemStack TEMPLATE_FOLDER = new ItemStack(ModItems.template_folder);

   public GuiInfoContainer(Container p_i1072_1_) {
      super(p_i1072_1_);
   }

   public void drawElectricityInfo(GuiInfoContainer gui, int mouseX, int mouseY, int x, int y, int width, int height, long power, long maxPower) {
      if (x <= mouseX && x + width > mouseX && y < mouseY && y + height >= mouseY) {
         gui.drawInfo(mouseX, mouseY, BobMathUtil.getShortNumber(power) + "/" + BobMathUtil.getShortNumber(maxPower) + "HE");
      }
   }

   public void drawCustomInfoStat(int mouseX, int mouseY, int x, int y, int width, int height, int tPosX, int tPosY, String... text) {
      if (x <= mouseX && x + width > mouseX && y < mouseY && y + height >= mouseY) {
         this.drawInfo(tPosX, tPosY, text);
      }
   }

   public void drawCustomInfoStat(int mouseX, int mouseY, int x, int y, int width, int height, int tPosX, int tPosY, List text) {
      if (x <= mouseX && x + width > mouseX && y < mouseY && y + height >= mouseY) {
         this.func_146283_a(text, tPosX, tPosY);
      }
   }

   public void drawInfo(int x, int y, String... text) {
      this.func_146283_a(Arrays.asList(text), x, y);
   }

   protected void func_146283_a(List lines, int x, int y) {
      GUIElements.drawHoveringText(lines, x, y, this.fontRendererObj, itemRender, this.width, this.height);
   }

   public List<String> getUpgradeInfo(TileEntity tile) {
      List<String> lines = new ArrayList<>();
      if (tile instanceof IUpgradeInfoProvider) {
         IUpgradeInfoProvider provider = (IUpgradeInfoProvider)tile;
         lines.add(I18nUtil.resolveKey("upgrade.gui.title"));

         for (ItemMachineUpgrade.UpgradeType type : ItemMachineUpgrade.UpgradeType.values()) {
            if (provider.canProvideInfo(type, 0, false)) {
               int maxLevel = provider.getValidUpgrades().get(type);
               switch (type) {
                  case SPEED:
                     lines.add(I18nUtil.resolveKey("upgrade.gui.speed", maxLevel));
                     break;
                  case POWER:
                     lines.add(I18nUtil.resolveKey("upgrade.gui.power", maxLevel));
                     break;
                  case EFFECT:
                     lines.add(I18nUtil.resolveKey("upgrade.gui.effectiveness", maxLevel));
                     break;
                  case AFTERBURN:
                     lines.add(I18nUtil.resolveKey("upgrade.gui.afterburner", maxLevel));
                     break;
                  case OVERDRIVE:
                     lines.add(I18nUtil.resolveKey("upgrade.gui.overdrive", maxLevel));
               }
            }
         }
      }

      return lines;
   }

   @Deprecated
   public void drawCustomInfo(GuiInfoContainer gui, int mouseX, int mouseY, int x, int y, int width, int height, String[] text) {
      if (x <= mouseX && x + width > mouseX && y < mouseY && y + height >= mouseY) {
         this.func_146283_a(Arrays.asList(text), mouseX, mouseY);
      }
   }

   public void drawInfoPanel(int x, int y, int width, int height, int type) {
      Minecraft.getMinecraft().getTextureManager().bindTexture(guiUtil);
      switch (type) {
         case 0:
            this.drawTexturedModalRect(x, y, 0, 0, 8, 8);
            break;
         case 1:
            this.drawTexturedModalRect(x, y, 0, 8, 8, 8);
            break;
         case 2:
            this.drawTexturedModalRect(x, y, 8, 0, 16, 16);
            break;
         case 3:
            this.drawTexturedModalRect(x, y, 24, 0, 16, 16);
            break;
         case 4:
            this.drawTexturedModalRect(x, y, 0, 16, 8, 8);
            break;
         case 5:
            this.drawTexturedModalRect(x, y, 0, 24, 8, 8);
            break;
         case 6:
            this.drawTexturedModalRect(x, y, 8, 16, 16, 16);
            break;
         case 7:
            this.drawTexturedModalRect(x, y, 24, 16, 16, 16);
            break;
         case 8:
            this.drawTexturedModalRect(x, y, 0, 32, 8, 8);
            break;
         case 9:
            this.drawTexturedModalRect(x, y, 0, 40, 8, 8);
            break;
         case 10:
            this.drawTexturedModalRect(x, y, 8, 32, 16, 16);
            break;
         case 11:
            this.drawTexturedModalRect(x, y, 24, 32, 16, 16);
      }
   }

   protected boolean isMouseOverSlot(Slot slot, int x, int y) {
      return this.func_146978_c(slot.xDisplayPosition, slot.yDisplayPosition, 16, 16, x, y);
   }

   public Slot getSlotAtPosition(int p_146975_1_, int p_146975_2_) {
      for (int k = 0; k < this.inventorySlots.inventorySlots.size(); k++) {
         Slot slot = (Slot)this.inventorySlots.inventorySlots.get(k);
         if (this.isMouseOverSlot(slot, p_146975_1_, p_146975_2_)) {
            return slot;
         }
      }

      return null;
   }

   protected boolean checkClick(int x, int y, int left, int top, int sizeX, int sizeY) {
      return this.guiLeft + left <= x && this.guiLeft + left + sizeX > x && this.guiTop + top < y && this.guiTop + top + sizeY >= y;
   }

   public int getGuiTop() {
      return this.guiTop;
   }

   public int getGuiLeft() {
      return this.guiLeft;
   }

   public float getZLevel() {
      return this.zLevel;
   }

   public void setZLevel(float level) {
      this.zLevel = level;
   }

   public RenderItem getItemRenderer() {
      return itemRender;
   }

   public FontRenderer getFontRenderer() {
      return this.fontRendererObj;
   }

   protected void drawConstrainedLabel(String label, int x, int y, int color, float maxScale, float divisor) {
      float scale = Math.min(1.0F, 22.0F / this.fontRendererObj.getStringWidth(label));
      GL11.glScalef(scale, scale, 1.0F);
      this.fontRendererObj
         .drawString(
            label, (int)(x / scale - this.fontRendererObj.getStringWidth(label) / 2.0F), (int)(y / scale - this.fontRendererObj.FONT_HEIGHT / 2.0F), color
         );
      GL11.glScalef(1.0F / scale, 1.0F / scale, 1.0F);
   }

   protected void drawItemStack(ItemStack stack, int x, int y, String label) {
      GL11.glTranslatef(0.0F, 0.0F, 32.0F);
      this.zLevel = 200.0F;
      itemRender.zLevel = 200.0F;
      FontRenderer font = null;
      if (stack != null) {
         font = stack.getItem().getFontRenderer(stack);
      }

      if (font == null) {
         font = this.fontRendererObj;
      }

      itemRender.renderItemAndEffectIntoGUI(font, this.mc.getTextureManager(), stack, x, y);
      itemRender.renderItemOverlayIntoGUI(font, this.mc.getTextureManager(), stack, x, y, label);
      this.zLevel = 0.0F;
      itemRender.zLevel = 0.0F;
   }

   public void renderItem(ItemStack stack, int x, int y) {
      this.renderItem(stack, x, y, 100.0F);
   }

   public void renderItem(ItemStack stack, int x, int y, float layer) {
      FontRenderer font = stack.getItem().getFontRenderer(stack);
      if (font == null) {
         font = this.fontRendererObj;
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      RenderHelper.enableGUIStandardItemLighting();
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
      GL11.glEnable(32826);
      itemRender.zLevel = layer;
      itemRender.renderItemAndEffectIntoGUI(font, this.mc.getTextureManager(), stack, this.guiLeft + x, this.guiTop + y);
      itemRender.zLevel = 0.0F;
      GL11.glEnable(3008);
      GL11.glDisable(2896);
   }

   protected void drawStackText(List lines, int x, int y, FontRenderer font) {
      if (!lines.isEmpty()) {
         GL11.glDisable(32826);
         RenderHelper.disableStandardItemLighting();
         GL11.glDisable(2896);
         GL11.glDisable(2929);
         int height = 0;
         int longestline = 0;

         for (Object[] line : (List<Object[]>) lines) {
            int lineWidth = 0;
            boolean hasStack = false;

            for (Object o : line) {
               if (o instanceof String) {
                  lineWidth += font.getStringWidth((String)o);
               } else {
                  lineWidth += 18;
                  hasStack = true;
               }
            }

            if (hasStack) {
               height += 18;
            } else {
               height += 10;
            }

            if (lineWidth > longestline) {
               longestline = lineWidth;
            }
         }

         int minX = x + 12;
         int minY = y - 12;
         if (minX + longestline > this.width) {
            minX -= 28 + longestline;
         }

         if (minY + height + 6 > this.height) {
            minY = this.height - height - 6;
         }

         this.zLevel = 400.0F;
         itemRender.zLevel = 400.0F;
         int colorBg = -267386864;
         this.drawGradientRect(minX - 3, minY - 4, minX + longestline + 3, minY - 3, colorBg, colorBg);
         this.drawGradientRect(minX - 3, minY + height + 3, minX + longestline + 3, minY + height + 4, colorBg, colorBg);
         this.drawGradientRect(minX - 3, minY - 3, minX + longestline + 3, minY + height + 3, colorBg, colorBg);
         this.drawGradientRect(minX - 4, minY - 3, minX - 3, minY + height + 3, colorBg, colorBg);
         this.drawGradientRect(minX + longestline + 3, minY - 3, minX + longestline + 4, minY + height + 3, colorBg, colorBg);
         int color0 = 1347420415;
         int color1 = (color0 & 16711422) >> 1 | color0 & 0xFF000000;
         this.drawGradientRect(minX - 3, minY - 3 + 1, minX - 3 + 1, minY + height + 3 - 1, color0, color1);
         this.drawGradientRect(minX + longestline + 2, minY - 3 + 1, minX + longestline + 3, minY + height + 3 - 1, color0, color1);
         this.drawGradientRect(minX - 3, minY - 3, minX + longestline + 3, minY - 3 + 1, color0, color0);
         this.drawGradientRect(minX - 3, minY + height + 2, minX + longestline + 3, minY + height + 3, color1, color1);

         for (int index = 0; index < lines.size(); index++) {
            Object[] line = (Object[])lines.get(index);
            int indent = 0;
            boolean hasStack = false;

            for (Object ox : line) {
               if (!(ox instanceof String)) {
                  hasStack = true;
               }
            }

            for (Object oxx : line) {
               if (oxx instanceof String) {
                  font.drawStringWithShadow((String)oxx, minX + indent, minY + (hasStack ? 4 : 0), -1);
                  indent += font.getStringWidth((String)oxx) + 2;
               } else {
                  ItemStack stack = (ItemStack)oxx;
                  GL11.glColor3f(1.0F, 1.0F, 1.0F);
                  if (stack.stackSize == 0) {
                     this.drawGradientRect(minX + indent - 1, minY - 1, minX + indent + 17, minY + 17, -65536, -65536);
                     this.drawGradientRect(minX + indent, minY, minX + indent + 16, minY + 16, -5197648, -5197648);
                  }

                  GL11.glEnable(2929);
                  RenderHelper.enableGUIStandardItemLighting();
                  GL11.glEnable(32826);
                  itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), stack, minX + indent, minY);
                  itemRender.renderItemOverlayIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), stack, minX + indent, minY, null);
                  RenderHelper.disableStandardItemLighting();
                  GL11.glDisable(2929);
                  indent += 18;
               }
            }

            if (index == 0) {
               minY += 2;
            }

            minY += hasStack ? 18 : 10;
         }

         this.zLevel = 0.0F;
         itemRender.zLevel = 0.0F;
         GL11.glEnable(2896);
         GL11.glEnable(2929);
         RenderHelper.enableStandardItemLighting();
         GL11.glEnable(32826);
      }
   }

   public void click() {
      this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
   }

   public void clickSendFlag(TileEntity tile, int x, int y, int left, int top, int sizeX, int sizeY, String name) {
      if (this.checkClick(x, y, left, top, sizeX, sizeY)) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean(name, true);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, tile.xCoord, tile.yCoord, tile.zCoord));
      }
   }

   @Method(
      modid = "NotEnoughItems"
   )
   public boolean handleDragNDrop(GuiContainer gui, int x, int y, ItemStack stack, int button) {
      if (gui instanceof GuiInfoContainer && stack != null) {
         Slot slot = this.getSlotAtPosition(x, y);
         if (slot instanceof SlotPattern && this.inventorySlots instanceof ContainerBase) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setInteger("slot", slot.slotNumber);
            NBTTagCompound item = new NBTTagCompound();
            stack.writeToNBT(item);
            tag.setTag("stack", item);
            TileEntity te = (TileEntity)((ContainerBase)this.inventorySlots).tile;
            PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(tag, te.xCoord, te.yCoord, te.zCoord));
            return true;
         }
      }

      return false;
   }

   @Method(
      modid = "NotEnoughItems"
   )
   public boolean hideItemPanelSlot(GuiContainer gc, int x, int y, int w, int h) {
      return false;
   }

   @Method(
      modid = "NotEnoughItems"
   )
   public VisiblityData modifyVisiblity(GuiContainer gc, VisiblityData vd) {
      return vd;
   }

   @Method(
      modid = "NotEnoughItems"
   )
   public Iterable<Integer> getItemSpawnSlots(GuiContainer gc, ItemStack is) {
      return null;
   }

   @Method(
      modid = "NotEnoughItems"
   )
   public List<TaggedInventoryArea> getInventoryAreas(GuiContainer gc) {
      return Collections.emptyList();
   }
}
