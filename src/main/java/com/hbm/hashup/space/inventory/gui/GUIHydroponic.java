// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/gui/GUIHydroponic.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.gui;

import com.hbm.hashup.space.inventory.container.ContainerHydroponic;
import com.hbm.hashup.space.tileentity.machine.TileEntityHydroponic;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import com.hbm.inventory.gui.GuiInfoContainer;

public class GUIHydroponic extends GuiInfoContainer {
   private static final ResourceLocation texture = new ResourceLocation("hbmhashup:textures/gui/machine/gui_hydrobay.png");
   TileEntityHydroponic hydro;

   public GUIHydroponic(InventoryPlayer invPlayer, TileEntityHydroponic hydro) {
      super(new ContainerHydroponic(invPlayer, hydro));
      this.hydro = hydro;
      this.xSize = 176;
      this.ySize = 186;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.hydro.tanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 13, this.guiTop + 70 - 52, 16, 52);
      this.hydro.tanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 31, this.guiTop + 70 - 52, 16, 52);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 147, this.guiTop + 52 - 34, 16, 34, this.hydro.power, TileEntityHydroponic.maxPower);
      if (this.mc.thePlayer.inventory.getItemStack() == null
         && this.isMouseOverSlot(this.inventorySlots.getSlot(1), mouseX, mouseY)
         && !this.inventorySlots.getSlot(1).getHasStack()) {
         ItemStack[] validItems = this.hydro.getValidFertilizers();
         int cycle = (int)(System.currentTimeMillis() % (1000 * validItems.length) / 1000L);
         ItemStack selected = validItems[cycle];
         selected.stackSize = 0;
         List<Object[]> lines = new ArrayList<>();
         lines.add(validItems);
         lines.add(new Object[]{I18nUtil.resolveKey(selected.getDisplayName())});
         this.drawStackText(lines, mouseX, mouseY, this.fontRendererObj);
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.hydro.hasCustomInventoryName() ? this.hydro.getInventoryName() : I18n.format(this.hydro.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, 97 - this.fontRendererObj.getStringWidth(name) / 2, 5, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int power = (int)(this.hydro.power * 34L / TileEntityHydroponic.maxPower);
      this.drawTexturedModalRect(this.guiLeft + 147, this.guiTop + 52 - power, this.xSize, 34 - power, 16, power);
      int fertilizer = this.hydro.fertilizer * 32 / TileEntityHydroponic.maxFertilizer;
      this.drawTexturedModalRect(this.guiLeft + 102, this.guiTop + 69 - fertilizer, this.xSize + 16, 32 - fertilizer, 6, fertilizer);
      if (this.hydro.power >= 200L) {
         this.drawTexturedModalRect(this.guiLeft + 151, this.guiTop + 4, this.xSize, 34, 9, 12);
      }

      this.hydro.tanks[0].renderTank(this.guiLeft + 13, this.guiTop + 70, this.zLevel, 16, 52);
      this.hydro.tanks[1].renderTank(this.guiLeft + 31, this.guiTop + 70, this.zLevel, 16, 52);
   }
}
