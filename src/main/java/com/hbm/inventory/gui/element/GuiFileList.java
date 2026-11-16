package com.hbm.inventory.gui.element;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiListExtended;
import net.minecraft.client.gui.GuiListExtended.IGuiListEntry;
import net.minecraft.client.renderer.Tessellator;

@SideOnly(Side.CLIENT)
public class GuiFileList extends GuiListExtended {
   private List<GuiFileList.Row> rows = new ArrayList<>();
   private int selectedId = -1;

   public GuiFileList(Minecraft mc, File[] files, Consumer<File> onSelect, String nameFilter, int width, int height, int top, int bottom, int slotHeight) {
      super(mc, width, height, top, bottom, slotHeight);

      for (File file : files) {
         if (file.getName().equals(nameFilter + ".nbt")) {
            this.selectedId = this.rows.size();
         }

         this.rows.add(new GuiFileList.Row(file, onSelect, width, slotHeight));
      }
   }

   public IGuiListEntry getListEntry(int id) {
      return this.rows.get(id);
   }

   protected int getSize() {
      return this.rows.size();
   }

   protected boolean isSelected(int id) {
      return id == this.selectedId;
   }

   public void select(String nameFilter) {
      for (int i = 0; i < this.rows.size(); i++) {
         GuiFileList.Row row = this.rows.get(i);
         if (row.file.getName().equals(nameFilter + ".nbt")) {
            this.selectedId = i;
            return;
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public static class Row implements IGuiListEntry {
      private final Minecraft mc = Minecraft.getMinecraft();
      private final File file;
      private final int width;
      private final int height;
      private final Consumer<File> onSelect;

      public Row(File file, Consumer<File> onSelect, int width, int height) {
         this.file = file;
         this.width = width;
         this.height = height;
         this.onSelect = onSelect;
      }

      public void drawEntry(int id, int x, int y, int width, int height, Tessellator tess, int mouseX, int mouseY, boolean isVisible) {
         this.mc.fontRenderer.drawString(this.file.getName(), x + 20, y + 1, 16777215);
      }

      public boolean mousePressed(int id, int mouseX, int mouseY, int button, int hoverX, int hoverY) {
         if (hoverX < 0 || hoverX > this.width) {
            return false;
         } else if (hoverY >= 0 && hoverY <= this.height) {
            this.onSelect.accept(this.file);
            return true;
         } else {
            return false;
         }
      }

      public void mouseReleased(int id, int mouseX, int mouseY, int button, int hoverX, int hoverY) {
      }
   }
}
