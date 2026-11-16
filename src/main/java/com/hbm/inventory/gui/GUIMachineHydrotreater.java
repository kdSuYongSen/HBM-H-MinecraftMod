package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineHydrotreater;
import com.hbm.items.ModItems;
import com.hbm.tileentity.machine.oil.TileEntityMachineHydrotreater;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachineHydrotreater extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_hydrotreater.png");
   private TileEntityMachineHydrotreater hydrotreater;

   public GUIMachineHydrotreater(InventoryPlayer invPlayer, TileEntityMachineHydrotreater tedf) {
      super(new ContainerMachineHydrotreater(invPlayer, tedf));
      this.hydrotreater = tedf;
      this.xSize = 176;
      this.ySize = 238;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.hydrotreater.tanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 35, this.guiTop + 70 - 52, 16, 52);
      this.hydrotreater.tanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 53, this.guiTop + 70 - 52, 16, 52);
      this.hydrotreater.tanks[2].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 125, this.guiTop + 70 - 52, 16, 52);
      this.hydrotreater.tanks[3].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 143, this.guiTop + 70 - 52, 16, 52);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 17, this.guiTop + 70 - 52, 16, 52, this.hydrotreater.power, 1000000L);
      if (this.mc.thePlayer.inventory.getItemStack() == null
         && this.isMouseOverSlot(this.inventorySlots.getSlot(10), mouseX, mouseY)
         && !this.inventorySlots.getSlot(10).getHasStack()) {
         List<Object[]> lines = new ArrayList<>();
         ItemStack converter = new ItemStack(ModItems.catalytic_converter);
         lines.add(new Object[]{converter});
         lines.add(new Object[]{converter.getDisplayName()});
         this.drawStackText(lines, mouseX, mouseY, this.fontRendererObj);
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.hydrotreater.hasCustomInventoryName()
         ? this.hydrotreater.getInventoryName()
         : I18n.format(this.hydrotreater.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 5, 16777215);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int j = (int)(this.hydrotreater.power * 54L / 1000000L);
      this.drawTexturedModalRect(this.guiLeft + 17, this.guiTop + 70 - j, 176, 52 - j, 16, j);
      this.hydrotreater.tanks[0].renderTank(this.guiLeft + 35, this.guiTop + 70, this.zLevel, 16, 52);
      this.hydrotreater.tanks[1].renderTank(this.guiLeft + 53, this.guiTop + 70, this.zLevel, 16, 52);
      this.hydrotreater.tanks[2].renderTank(this.guiLeft + 125, this.guiTop + 70, this.zLevel, 16, 52);
      this.hydrotreater.tanks[3].renderTank(this.guiLeft + 143, this.guiTop + 70, this.zLevel, 16, 52);
   }
}
