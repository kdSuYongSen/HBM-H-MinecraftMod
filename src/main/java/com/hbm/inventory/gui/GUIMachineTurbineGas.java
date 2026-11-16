package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineTurbineGas;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.trait.FT_Combustible;
import com.hbm.inventory.gui.element.GUIElements;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.TileEntityMachineTurbineGas;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIMachineTurbineGas extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/generators/gui_turbinegas.png");
   private TileEntityMachineTurbineGas turbinegas;
   int yStart;
   int slidStart;
   int numberToDisplay = 0;
   int digitNumber = 0;
   int exponent = 0;

   public GUIMachineTurbineGas(InventoryPlayer invPlayer, TileEntityMachineTurbineGas te) {
      super(new ContainerMachineTurbineGas(invPlayer, te));
      this.turbinegas = te;
      this.xSize = 176;
      this.ySize = 223;
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      this.slidStart = this.turbinegas.powerSliderPos;
      this.yStart = y;
      if (Math.sqrt(Math.pow(x - this.guiLeft - 88, 2.0) + Math.pow(y - this.guiTop - 40, 2.0)) <= 8.0) {
         if (this.turbinegas.counter != 0 && this.turbinegas.counter != 579) {
            return;
         }

         int state = this.turbinegas.state - 1;
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setInteger("state", state);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.turbinegas.xCoord, this.turbinegas.yCoord, this.turbinegas.zCoord));
      }

      if (this.turbinegas.state == 1 && x > this.guiLeft + 74 && x <= this.guiLeft + 74 + 29 && y >= this.guiTop + 86 && y < this.guiTop + 86 + 13) {
         boolean automode = !this.turbinegas.autoMode;
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("autoMode", automode);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.turbinegas.xCoord, this.turbinegas.yCoord, this.turbinegas.zCoord));
      }

      if (this.turbinegas.state == 1
         && this.guiTop + 97 - this.slidStart <= this.yStart
         && this.guiTop + 103 - this.slidStart > this.yStart
         && this.guiLeft + 36 < x
         && this.guiLeft + 52 >= x) {
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("autoMode", false);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.turbinegas.xCoord, this.turbinegas.yCoord, this.turbinegas.zCoord));
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
      }
   }

   protected void mouseClickMove(int x, int y, int p_146273_3_, long p_146273_4_) {
      super.mouseClickMove(x, y, p_146273_3_, p_146273_4_);
      int slidPos = this.turbinegas.powerSliderPos;
      if (!this.turbinegas.autoMode
         && this.turbinegas.state == 1
         && this.guiLeft + 36 < x
         && this.guiLeft + 52 >= x
         && this.guiTop + 37 < y
         && this.guiTop + 103 >= y
         && this.guiTop + 97 - this.slidStart <= this.yStart
         && this.guiTop + 103 - this.slidStart > this.yStart) {
         slidPos = this.guiTop + 100 - y;
         if (slidPos > 60) {
            slidPos = 60;
         } else if (slidPos < 0) {
            slidPos = 0;
         }

         NBTTagCompound data = new NBTTagCompound();
         data.setDouble("slidPos", slidPos);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.turbinegas.xCoord, this.turbinegas.yCoord, this.turbinegas.zCoord));
      }
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 26, this.guiTop + 108, 142, 16, this.turbinegas.power, this.turbinegas.getMaxPower());
      if (this.turbinegas.state == 1) {
         double consumption = TileEntityMachineTurbineGas.fuelMaxCons.containsKey(this.turbinegas.tanks[0].getTankType())
            ? TileEntityMachineTurbineGas.fuelMaxCons.get(this.turbinegas.tanks[0].getTankType())
            : 5.0;
         this.drawCustomInfoStat(
            mouseX,
            mouseY,
            this.guiLeft + 36,
            this.guiTop + 36,
            16,
            66,
            mouseX,
            mouseY,
            new String[]{"Fuel consumption: " + 20.0 * (consumption * 0.05 + consumption * this.turbinegas.throttle / 100.0) + " mb/s"}
         );
      } else {
         this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 36, this.guiTop + 36, 16, 66, mouseX, mouseY, new String[]{"Generator offline"});
      }

      if (this.turbinegas.temp >= 20) {
         this.drawCustomInfoStat(
            mouseX, mouseY, this.guiLeft + 133, this.guiTop + 23, 8, 72, mouseX, mouseY, new String[]{"Temperature: " + this.turbinegas.temp + "\u00b0C"}
         );
      } else {
         this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 133, this.guiTop + 23, 8, 72, mouseX, mouseY, new String[]{"Temperature: 20\u00b0C"});
      }

      this.turbinegas.tanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 8, this.guiTop + 16, 16, 48);
      this.turbinegas.tanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 8, this.guiTop + 70, 16, 32);
      this.turbinegas.tanks[2].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 147, this.guiTop + 61, 16, 36);
      this.turbinegas.tanks[3].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 147, this.guiTop + 21, 16, 36);
      String[] info = I18nUtil.resolveKeyArray("desc.gui.turbinegas.automode");
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft - 16, this.guiTop + 34, 16, 16, this.guiLeft - 8, this.guiTop + 44 + 16, info);
      List<String> fuels = new ArrayList<>();
      fuels.add(I18nUtil.resolveKey("desc.gui.turbinegas.fuels"));

      for (FluidType type : Fluids.getInNiceOrder()) {
         if (type.hasTrait(FT_Combustible.class) && type.getTrait(FT_Combustible.class).getGrade() == FT_Combustible.FuelGrade.GAS) {
            fuels.add("  " + type.getLocalizedName());
         }
      }

      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft - 16, this.guiTop + 34 + 16, 16, 16, this.guiLeft - 8, this.guiTop + 44 + 16, fuels);
      String[] warning = I18nUtil.resolveKeyArray("desc.gui.turbinegas.warning");
      if (this.turbinegas.tanks[0].getFill() < 5000 || this.turbinegas.tanks[1].getFill() < 1000) {
         this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft - 16, this.guiTop + 34 + 32, 16, 16, this.guiLeft - 8, this.guiTop + 44 + 16, warning);
      }
   }

   protected void drawGuiContainerBackgroundLayer(float iinterpolation, int x, int y) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.turbinegas.autoMode) {
         this.drawTexturedModalRect(this.guiLeft + 74, this.guiTop + 86, 194, 11, 29, 13);
      } else {
         this.drawTexturedModalRect(this.guiLeft + 74, this.guiTop + 86, 194, 24, 29, 13);
      }

      switch (this.turbinegas.state) {
         case -1:
            this.drawTexturedModalRect(this.guiLeft + 80, this.guiTop + 32, 194, 38, 16, 16);
            this.displayStartup();
            break;
         case 0:
            this.drawTexturedModalRect(this.guiLeft + 80, this.guiTop + 32, 178, 38, 16, 16);
            break;
         case 1:
            this.drawTexturedModalRect(this.guiLeft + 80, this.guiTop + 32, 210, 38, 16, 16);
            this.drawPowerMeterDisplay(20 * this.turbinegas.instantPowerOutput);
      }

      this.drawTexturedModalRect(this.guiLeft + 36, this.guiTop + 97 - this.turbinegas.powerSliderPos, 178, 0, 16, 6);
      int power = (int)(this.turbinegas.power * 142L / 1000000L);
      this.drawTexturedModalRect(this.guiLeft + 26, this.guiTop + 109, 0, 223, power, 16);
      GUIElements.drawSmoothTextureModalCircle(this.guiLeft + 64, this.guiTop + 16, this.zLevel, 176, 64, 48, 48, this.turbinegas.rpm / 100.0);
      this.drawThermometer(this.turbinegas.temp);
      this.drawInfoPanel(this.guiLeft - 16, this.guiTop + 34, 16, 16, 3);
      this.drawInfoPanel(this.guiLeft - 16, this.guiTop + 34 + 16, 16, 16, 2);
      if (this.turbinegas.tanks[0].getFill() < 5000 || this.turbinegas.tanks[1].getFill() < 1000) {
         this.drawInfoPanel(this.guiLeft - 16, this.guiTop + 34 + 32, 16, 16, 7);
      }

      if (this.turbinegas.tanks[0].getFill() == 0 || this.turbinegas.tanks[1].getFill() == 0) {
         this.drawInfoPanel(this.guiLeft - 16, this.guiTop + 34 + 32, 16, 16, 6);
      }

      this.turbinegas.tanks[0].renderTank(this.guiLeft + 8, this.guiTop + 65, this.zLevel, 16, 48);
      this.turbinegas.tanks[1].renderTank(this.guiLeft + 8, this.guiTop + 103, this.zLevel, 16, 32);
      this.turbinegas.tanks[2].renderTank(this.guiLeft + 147, this.guiTop + 98, this.zLevel, 16, 36);
      this.turbinegas.tanks[3].renderTank(this.guiLeft + 147, this.guiTop + 58, this.zLevel, 16, 36);
   }

   public void displayStartup() {
      if (this.numberToDisplay < 8888888 && this.turbinegas.counter < 60) {
         this.digitNumber++;
         if (this.digitNumber == 9) {
            this.digitNumber = 1;
            this.exponent++;
         }

         this.numberToDisplay = (int)(this.numberToDisplay + Math.pow(10.0, this.exponent));
      }

      if (this.turbinegas.counter > 50) {
         this.numberToDisplay = 0;
      }

      this.drawPowerMeterDisplay(this.numberToDisplay);
   }

   protected void drawPowerMeterDisplay(int number) {
      int firstDigitX = 65;
      int firstDigitY = 62;
      int[] digit = new int[7];

      for (int i = 6; i >= 0; i--) {
         digit[i] = number % 10;
         number /= 10;
         this.drawTexturedModalRect(this.guiLeft + firstDigitX + i * 7, this.guiTop + 9 + firstDigitY, 194 + digit[i] * 5, 0, 5, 11);
      }

      int uselessZeros = 0;

      for (int i = 0; i < 6 && digit[i] == 0; i++) {
         uselessZeros++;
      }

      for (int i = 0; i < uselessZeros; i++) {
         this.drawTexturedModalRect(this.guiLeft + firstDigitX + i * 7, this.guiTop + 9 + firstDigitY, 244, 0, 5, 11);
      }
   }

   protected void drawThermometer(int temp) {
      int xPos = this.guiLeft + 136;
      int yPos = this.guiTop + 28;
      int width = 2;
      int height = 64;
      int maxTemp = 800;
      double uMin = 0.6875;
      double uMax = 0.6953125;
      double vMin = (64.0 - 64 * temp / maxTemp) / 256.0;
      double vMax = 0.25;
      GL11.glEnable(3042);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();
      tessellator.addVertexWithUV(xPos, yPos + height, this.zLevel, uMin, vMax);
      tessellator.addVertexWithUV(xPos + width, yPos + height, this.zLevel, uMax, vMax);
      tessellator.addVertexWithUV(xPos + width, yPos + 64 - 64 * temp / maxTemp, this.zLevel, uMax, vMin);
      tessellator.addVertexWithUV(xPos, yPos + 64 - 64 * temp / maxTemp, this.zLevel, uMin, vMin);
      tessellator.draw();
      GL11.glDisable(3042);
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.turbinegas.hasCustomInventoryName()
         ? this.turbinegas.getInventoryName()
         : I18n.format(this.turbinegas.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 94, 4210752);
   }
}
