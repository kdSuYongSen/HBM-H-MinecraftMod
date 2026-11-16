package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerPADipole;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemPACoil;
import com.hbm.main.MainRegistry;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.albion.TileEntityPADipole;
import com.hbm.util.EnumUtil;
import com.hbm.util.Vec3NT;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.lang3.math.NumberUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GUIPADipole extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/particleaccelerator/gui_dipole.png");
   private TileEntityPADipole dipole;
   protected GuiTextField threshold;

   public GUIPADipole(InventoryPlayer player, TileEntityPADipole dipole) {
      super(new ContainerPADipole(player, dipole));
      this.dipole = dipole;
      this.xSize = 176;
      this.ySize = 204;
   }

   public void initGui() {
      super.initGui();
      Keyboard.enableRepeatEvents(true);
      this.threshold = new GuiTextField(this.fontRendererObj, this.guiLeft + 47, this.guiTop + 77, 66, 8);
      this.threshold.setTextColor(65280);
      this.threshold.setDisabledTextColour(65280);
      this.threshold.setEnableBackgroundDrawing(false);
      this.threshold.setMaxStringLength(9);
      this.threshold.setText("" + this.dipole.threshold);
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.dipole.coolantTanks[0].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 134, this.guiTop + 36, 16, 52);
      this.dipole.coolantTanks[1].renderTankInfo(this, mouseX, mouseY, this.guiLeft + 152, this.guiTop + 36, 16, 52);
      this.drawElectricityInfo(this, mouseX, mouseY, this.guiLeft + 8, this.guiTop + 18, 16, 52, this.dipole.power, this.dipole.getMaxPower());
      this.drawCustomInfoStat(
         mouseX,
         mouseY,
         this.guiLeft + 62,
         this.guiTop + 29,
         12,
         12,
         mouseX,
         mouseY,
         new String[]{
            EnumChatFormatting.BLUE + "Player orientation",
            EnumChatFormatting.RED + "Output orientation:",
            TileEntityPADipole.ditToForgeDir(this.dipole.dirLower).name()
         }
      );
      this.drawCustomInfoStat(
         mouseX,
         mouseY,
         this.guiLeft + 62,
         this.guiTop + 43,
         12,
         12,
         mouseX,
         mouseY,
         new String[]{
            EnumChatFormatting.BLUE + "Player orientation",
            EnumChatFormatting.RED + "Output orientation:",
            TileEntityPADipole.ditToForgeDir(this.dipole.dirUpper).name()
         }
      );
      this.drawCustomInfoStat(
         mouseX,
         mouseY,
         this.guiLeft + 62,
         this.guiTop + 57,
         12,
         12,
         mouseX,
         mouseY,
         new String[]{
            EnumChatFormatting.BLUE + "Player orientation",
            EnumChatFormatting.RED + "Output orientation:",
            TileEntityPADipole.ditToForgeDir(this.dipole.dirRedstone).name()
         }
      );
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      this.threshold.mouseClicked(x, y, i);
      if (this.guiLeft + 62 <= x && this.guiLeft + 62 + 12 > x && this.guiTop + 29 < y && this.guiTop + 29 + 12 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("lower", true);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.dipole.xCoord, this.dipole.yCoord, this.dipole.zCoord));
      }

      if (this.guiLeft + 62 <= x && this.guiLeft + 62 + 12 > x && this.guiTop + 43 < y && this.guiTop + 43 + 12 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("upper", true);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.dipole.xCoord, this.dipole.yCoord, this.dipole.zCoord));
      }

      if (this.guiLeft + 62 <= x && this.guiLeft + 62 + 12 > x && this.guiTop + 57 < y && this.guiTop + 57 + 12 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         NBTTagCompound data = new NBTTagCompound();
         data.setBoolean("redstone", true);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.dipole.xCoord, this.dipole.yCoord, this.dipole.zCoord));
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.dipole.hasCustomInventoryName() ? this.dipole.getInventoryName() : I18n.format(this.dipole.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, this.xSize / 2 - this.fontRendererObj.getStringWidth(name) / 2 - 9, 6, 16777215);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
      this.fontRendererObj.drawString(EnumChatFormatting.AQUA + "/123K", 136, 22, 4210752);
      int heat = (int)Math.ceil(this.dipole.temperature);
      String label = (heat > 123 ? EnumChatFormatting.RED : EnumChatFormatting.AQUA) + "" + heat + "K";
      this.fontRendererObj.drawString(label, 166 - this.fontRendererObj.getStringWidth(label), 12, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      int j = (int)(this.dipole.power * 52L / this.dipole.getMaxPower());
      this.drawTexturedModalRect(this.guiLeft + 8, this.guiTop + 70 - j, 184, 52 - j, 16, j);
      int heat = (int)Math.ceil(this.dipole.temperature);
      if (heat <= 123) {
         this.drawTexturedModalRect(this.guiLeft + 93, this.guiTop + 54, 176, 8, 8, 8);
      }

      if (this.dipole.slots[1] != null && this.dipole.slots[1].getItem() == ModItems.pa_coil) {
         this.drawTexturedModalRect(this.guiLeft + 103, this.guiTop + 54, 176, 8, 8, 8);
         ItemPACoil.EnumCoilType type = null;
         type = EnumUtil.grabEnumSafely(ItemPACoil.EnumCoilType.class, this.dipole.slots[1].getItemDamage());
         if (type == ItemPACoil.EnumCoilType.GOLD) {
            this.drawTexturedModalRect(this.guiLeft + 83, this.guiTop + 20, 200, 96, 28, 28);
         }

         if (type == ItemPACoil.EnumCoilType.NIOBIUM) {
            this.drawTexturedModalRect(this.guiLeft + 83, this.guiTop + 20, 228, 96, 28, 28);
         }

         if (type == ItemPACoil.EnumCoilType.BSCCO) {
            this.drawTexturedModalRect(this.guiLeft + 83, this.guiTop + 20, 200, 124, 28, 28);
         }

         if (type == ItemPACoil.EnumCoilType.CHLOROPHYTE) {
            this.drawTexturedModalRect(this.guiLeft + 83, this.guiTop + 20, 228, 124, 28, 28);
         }
      }

      if (this.dipole.power >= 100000L) {
         this.drawTexturedModalRect(this.guiLeft + 83, this.guiTop + 54, 176, 8, 8, 8);
      }

      GL11.glPushMatrix();
      GL11.glDisable(3553);
      GL11.glDisable(2896);
      GL11.glLineWidth(3.0F);
      Vec3NT vec = new Vec3NT(0.0, 0.0, 0.0);
      vec.rotateAroundZDeg(MainRegistry.proxy.me().rotationYaw);
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawing(1);
      this.addLine(tessellator, 68, 35, 8421631, vec, 180.0F);
      this.addLine(tessellator, 68, 35, 16711680, vec, MainRegistry.proxy.me().rotationYaw - this.dipole.dirLower * 90);
      this.addLine(tessellator, 68, 49, 8421631, vec, 180.0F);
      this.addLine(tessellator, 68, 49, 16711680, vec, MainRegistry.proxy.me().rotationYaw - this.dipole.dirUpper * 90);
      this.addLine(tessellator, 68, 63, 8421631, vec, 180.0F);
      this.addLine(tessellator, 68, 63, 16711680, vec, MainRegistry.proxy.me().rotationYaw - this.dipole.dirRedstone * 90);
      tessellator.draw();
      GL11.glEnable(3553);
      GL11.glPopMatrix();
      this.threshold.drawTextBox();
      this.dipole.coolantTanks[0].renderTank(this.guiLeft + 134, this.guiTop + 88, this.zLevel, 16, 52);
      this.dipole.coolantTanks[1].renderTank(this.guiLeft + 152, this.guiTop + 88, this.zLevel, 16, 52);
   }

   public void addLine(Tessellator tess, int x, int y, int color, Vec3NT vec, float yaw) {
      vec.setComponents(0.0, 6.0, 0.0);
      vec.rotateAroundZDeg(yaw);
      tess.setColorOpaque_I(color);
      tess.addVertex(this.guiLeft + x, this.guiTop + y, this.zLevel);
      tess.addVertex(this.guiLeft + x + vec.xCoord, this.guiTop + y + vec.yCoord, this.zLevel);
   }

   protected void keyTyped(char c, int i) {
      if (this.threshold.textboxKeyTyped(c, i)) {
         String text = this.threshold.getText();
         if (text.startsWith("0")) {
            this.threshold.setText(text.substring(1));
         }

         if (this.threshold.getText().isEmpty()) {
            this.threshold.setText("0");
         }

         if (NumberUtils.isDigits(this.threshold.getText())) {
            int num = NumberUtils.toInt(this.threshold.getText());
            NBTTagCompound data = new NBTTagCompound();
            data.setInteger("threshold", num);
            PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.dipole.xCoord, this.dipole.yCoord, this.dipole.zCoord));
         }
      } else {
         super.keyTyped(c, i);
      }
   }

   public void onGuiClosed() {
      super.onGuiClosed();
      Keyboard.enableRepeatEvents(false);
   }
}
