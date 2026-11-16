package com.hbm.inventory.gui;

import com.hbm.handler.ArmorModHandler;
import com.hbm.inventory.container.ContainerArmorTable;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIArmorTable extends GuiInfoContainer {
   public static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/machine/gui_armor_modifier.png");
   public int left;
   public int top;

   public GUIArmorTable(InventoryPlayer player) {
      super(new ContainerArmorTable(player));
      this.xSize = 198;
      this.ySize = 222;
      this.guiLeft = (this.width - this.xSize) / 2;
      this.guiTop = (this.height - this.ySize) / 2;
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
      if (this.mc.thePlayer.inventory.getItemStack() == null) {
         String[] unloc = new String[]{
            "armorMod.type.helmet",
            "armorMod.type.chestplate",
            "armorMod.type.leggings",
            "armorMod.type.boots",
            "armorMod.type.servo",
            "armorMod.type.cladding",
            "armorMod.type.insert",
            "armorMod.type.special",
            "armorMod.type.battery",
            "armorMod.insertHere"
         };

         for (int i = 0; i < 10; i++) {
            Slot slot = (Slot)this.inventorySlots.inventorySlots.get(i);
            if (this.isMouseOverSlot(slot, x, y) && !slot.getHasStack()) {
               this.drawCreativeTabHoveringText((i < 9 ? EnumChatFormatting.LIGHT_PURPLE : EnumChatFormatting.YELLOW) + I18nUtil.resolveKey(unloc[i]), x, y);
            }
         }
      }
   }

   protected void drawGuiContainerForegroundLayer(int mX, int mY) {
      String name = I18n.format("container.armorTable", new Object[0]);
      this.fontRendererObj.drawString(name, (this.xSize - 22) / 2 - this.fontRendererObj.getStringWidth(name) / 2 + 22, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 30, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float inter, int mX, int mY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft + 22, this.guiTop, 0, 0, this.xSize - 22, this.ySize);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop + 31, 176, 96, 22, 100);
      ItemStack armor = this.inventorySlots.getSlot(9).getStack();
      if (armor != null) {
         if (armor.getItem() instanceof ItemArmor) {
            this.drawTexturedModalRect(this.guiLeft + 41 + 22, this.guiTop + 60, 176, 74, 22, 22);
         } else {
            this.drawTexturedModalRect(this.guiLeft + 41 + 22, this.guiTop + 60, 176, 52, 22, 22);
         }
      } else if (System.currentTimeMillis() % 1000L < 500L) {
         this.drawTexturedModalRect(this.guiLeft + 41 + 22, this.guiTop + 60, 176, 52, 22, 22);
      }

      for (int i = 0; i < 9; i++) {
         Slot slot = this.inventorySlots.getSlot(i);
         this.drawIndicator(i, slot.xDisplayPosition - 1, slot.yDisplayPosition - 1);
      }
   }

   private void drawIndicator(int index, int x, int y) {
      ItemStack mod = this.inventorySlots.getSlot(index).getStack();
      ItemStack armor = this.inventorySlots.getSlot(9).getStack();
      if (mod != null) {
         if (ArmorModHandler.isApplicable(armor, mod)) {
            this.drawTexturedModalRect(this.guiLeft + x, this.guiTop + y, 176, 34, 18, 18);
         } else {
            this.drawTexturedModalRect(this.guiLeft + x, this.guiTop + y, 176, 16, 18, 18);
         }
      }
   }
}
