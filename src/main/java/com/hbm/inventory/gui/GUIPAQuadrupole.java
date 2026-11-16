package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerPAQuadrupole;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemPACoil;
import com.hbm.tileentity.machine.albion.TileEntityPAQuadrupole;
import com.hbm.util.EnumUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIPAQuadrupole extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/particleaccelerator/gui_quadrupole.png");
   private TileEntityPAQuadrupole quadrupole;

   public GUIPAQuadrupole(InventoryPlayer player, TileEntityPAQuadrupole slopper) {
      super(new ContainerPAQuadrupole(player, slopper));
      this.quadrupole = slopper;
      this.xSize = 176;
      this.ySize = 204;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.quadrupole.coolantTanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 116, this.guiTop + 36, 16, 52);
      this.quadrupole.coolantTanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 134, this.guiTop + 36, 16, 52);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 26, this.guiTop + 18, 16, 52, this.quadrupole.power, this.quadrupole.getMaxPower());
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.quadrupole.hasCustomInventoryName()
         ? this.quadrupole.getInventoryName()
         : I18n.format(this.quadrupole.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2 - 9, 6, 16777215);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
      this.fontRendererObj.drawString(EnumChatFormatting.AQUA + "/123K", 118, 22, 4210752);
      int heat = (int)Math.ceil(this.quadrupole.temperature);
      String label = (heat > 123 ? EnumChatFormatting.RED : EnumChatFormatting.AQUA) + "" + heat + "K";
      this.fontRendererObj.drawString(label, 148 - this.fontRendererObj.getStringWidth(label), 12, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int j = (int)(this.quadrupole.power * 52L / this.quadrupole.getMaxPower());
      this.drawTexturedModalRect(this.guiLeft + 26, this.guiTop + 70 - j, 184, 52 - j, 16, j);
      int heat = (int)Math.ceil(this.quadrupole.temperature);
      if (heat <= 123) {
         this.drawTexturedModalRect(this.guiLeft + 75, this.guiTop + 64, 176, 8, 8, 8);
      }

      if (this.quadrupole.slots[1] != null && this.quadrupole.slots[1].getItem() == ModItems.pa_coil) {
         this.drawTexturedModalRect(this.guiLeft + 85, this.guiTop + 64, 176, 8, 8, 8);
         ItemPACoil.EnumCoilType type = null;
         type = EnumUtil.grabEnumSafely(ItemPACoil.EnumCoilType.class, this.quadrupole.slots[1].getItemDamage());
         if (type == ItemPACoil.EnumCoilType.GOLD) {
            this.drawTexturedModalRect(this.guiLeft + 65, this.guiTop + 30, 200, 0, 28, 28);
         }

         if (type == ItemPACoil.EnumCoilType.NIOBIUM) {
            this.drawTexturedModalRect(this.guiLeft + 65, this.guiTop + 30, 228, 0, 28, 28);
         }

         if (type == ItemPACoil.EnumCoilType.BSCCO) {
            this.drawTexturedModalRect(this.guiLeft + 65, this.guiTop + 30, 200, 28, 28, 28);
         }

         if (type == ItemPACoil.EnumCoilType.CHLOROPHYTE) {
            this.drawTexturedModalRect(this.guiLeft + 65, this.guiTop + 30, 228, 28, 28, 28);
         }
      }

      if (this.quadrupole.power >= 100000L) {
         this.drawTexturedModalRect(this.guiLeft + 65, this.guiTop + 64, 176, 8, 8, 8);
      }

      this.quadrupole.coolantTanks[0].renderTank(this.guiLeft + 116, this.guiTop + 88, this.zLevel, 16, 52);
      this.quadrupole.coolantTanks[1].renderTank(this.guiLeft + 134, this.guiTop + 88, this.zLevel, 16, 52);
   }
}
