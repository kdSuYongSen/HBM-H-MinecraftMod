package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerFusionKlystron;
import com.hbm.inventory.gui.element.GUIElements;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.fusion.TileEntityFusionKlystron;
import com.hbm.tileentity.machine.fusion.TileEntityFusionTorus;
import com.hbm.util.BobMathUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.lang3.math.NumberUtils;
import org.lwjgl.input.Keyboard;

public class GUIFusionKlystron extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/reactors/gui_fusion_klystron.png");
   public TileEntityFusionKlystron klystron;
   private GuiTextField field;

   public GUIFusionKlystron(InventoryPlayer invPlayer, TileEntityFusionKlystron klystron) {
      super(new ContainerFusionKlystron(invPlayer, klystron));
      this.klystron = klystron;
      this.xSize = 194;
      this.ySize = 200;
   }

   public void initGui() {
      super.initGui();
      Keyboard.enableRepeatEvents(true);
      this.field = new GuiTextField(this.fontRendererObj, this.guiLeft + 84, this.guiTop + 22, 102, 12);
      this.field.setTextColor(65280);
      this.field.setDisabledTextColour(65280);
      this.field.setEnableBackgroundDrawing(false);
      this.field.setText(this.klystron.outputTarget + "");
   }

   public void drawScreen(int mouseX, int mouseY, float interp) {
      super.drawScreen(mouseX, mouseY, interp);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 8, this.guiTop + 18, 16, 52, this.klystron.power, this.klystron.getMaxPower());
      this.drawCustomInfoStat(
         mouseX,
         mouseY,
         this.guiLeft + 43,
         this.guiTop + 71,
         18,
         18,
         mouseX,
         mouseY,
         new String[]{
            EnumChatFormatting.RED
               + "<- "
               + EnumChatFormatting.RESET
               + BobMathUtil.getShortNumber(this.klystron.output)
               + "KyU / "
               + BobMathUtil.getShortNumber(this.klystron.outputTarget)
               + "KyU"
         }
      );
      this.klystron.compair.renderTankInfo(this, mouseX, mouseY, this.guiLeft + 76, this.guiTop + 71, 18, 18);
      this.drawCustomInfoStat(
         mouseX,
         mouseY,
         this.guiLeft + 115,
         this.guiTop + 71,
         18,
         18,
         mouseX,
         mouseY,
         new String[]{
            EnumChatFormatting.GREEN
               + "-> "
               + EnumChatFormatting.RESET
               + BobMathUtil.getShortNumber(this.klystron.output)
               + "HE / "
               + BobMathUtil.getShortNumber(this.klystron.outputTarget)
               + "HE"
         }
      );
   }

   protected void mouseClicked(int i, int j, int button) {
      super.mouseClicked(i, j, button);
      this.field.mouseClicked(i, j, button);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.klystron.hasCustomInventoryName() ? this.klystron.getInventoryName() : I18n.format(this.klystron.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, 115 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 35, this.ySize - 93, 4210752);
      String result = "= " + BobMathUtil.getShortNumber(this.klystron.outputTarget) + "KyU";
      if (this.klystron.outputTarget == 1000000L) {
         result = result + " (max)";
      }

      this.fontRendererObj.drawString(result, 183 - this.fontRendererObj.getStringWidth(result), 40, 65280);
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int p = (int)(this.klystron.power * 52L / this.klystron.getMaxPower());
      this.drawTexturedModalRect(this.guiLeft + 8, this.guiTop + 70 - p, 194, 52 - p, 16, p);
      double outputGauge = this.klystron.outputTarget <= 0L ? 0.0 : (double)this.klystron.output / this.klystron.outputTarget;
      double airGauge = (double)this.klystron.compair.getFill() / this.klystron.compair.getMaxFill();
      double powerGauge = TileEntityFusionTorus.getSpeedScaled(this.klystron.maxPower, this.klystron.power);
      if (powerGauge >= 0.5 && this.klystron.output > 0L) {
         this.drawTexturedModalRect(this.guiLeft + 160, this.guiTop + 71, 210, 8, 8, 8);
      } else if (powerGauge > 0.0) {
         this.drawTexturedModalRect(this.guiLeft + 160, this.guiTop + 71, 210, 0, 8, 8);
      }

      if (airGauge >= 0.5 && this.klystron.output > 0L) {
         this.drawTexturedModalRect(this.guiLeft + 170, this.guiTop + 71, 210, 8, 8, 8);
      } else if (airGauge > 0.0) {
         this.drawTexturedModalRect(this.guiLeft + 170, this.guiTop + 71, 210, 0, 8, 8);
      }

      if (this.klystron.output >= this.klystron.outputTarget && this.klystron.output > 0L) {
         this.drawTexturedModalRect(this.guiLeft + 180, this.guiTop + 71, 210, 8, 8, 8);
      } else if (this.klystron.output > 0L) {
         this.drawTexturedModalRect(this.guiLeft + 180, this.guiTop + 71, 210, 0, 8, 8);
      }

      GUIElements.drawSmoothGauge(this.guiLeft + 52, this.guiTop + 80, this.zLevel, outputGauge, 5.0, 2.0, 1.0, 10485760);
      GUIElements.drawSmoothGauge(this.guiLeft + 88, this.guiTop + 80, this.zLevel, airGauge, 5.0, 2.0, 1.0, 10485760);
      GUIElements.drawSmoothGauge(this.guiLeft + 124, this.guiTop + 80, this.zLevel, powerGauge, 5.0, 2.0, 1.0, 10485760);
      this.field.drawTextBox();
   }

   protected void keyTyped(char c, int key) {
      if (this.field.textboxKeyTyped(c, key)) {
         String text = this.field.getText();
         if (text.startsWith("0")) {
            this.field.setText(text.substring(1));
         }

         if (this.field.getText().isEmpty()) {
            this.field.setText("0");
         }

         if (NumberUtils.isDigits(this.field.getText())) {
            long num = NumberUtils.toLong(this.field.getText());
            NBTTagCompound data = new NBTTagCompound();
            data.setLong("amount", num);
            PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.klystron.xCoord, this.klystron.yCoord, this.klystron.zCoord));
         }
      } else {
         super.keyTyped(c, key);
      }
   }

   public void onGuiClosed() {
      super.onGuiClosed();
      Keyboard.enableRepeatEvents(false);
   }
}
