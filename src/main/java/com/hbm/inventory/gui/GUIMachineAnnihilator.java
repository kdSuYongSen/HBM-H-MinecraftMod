package com.hbm.inventory.gui;

import com.hbm.inventory.container.ContainerMachineAnnihilator;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import com.hbm.tileentity.machine.TileEntityMachineAnnihilator;
import java.util.Arrays;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GUIMachineAnnihilator extends GuiInfoContainer {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/processing/gui_annihilator.png");
   private TileEntityMachineAnnihilator annihilator;
   protected GuiTextField pool;

   public GUIMachineAnnihilator(InventoryPlayer invPlayer, TileEntityMachineAnnihilator tedf) {
      super(new ContainerMachineAnnihilator(invPlayer, tedf));
      this.annihilator = tedf;
      this.xSize = 176;
      this.ySize = 208;
   }

   public void initGui() {
      super.initGui();
      Keyboard.enableRepeatEvents(true);
      this.pool = new GuiTextField(this.fontRendererObj, this.guiLeft + 31, this.guiTop + 85, 80, 8);
      this.pool.setTextColor(65280);
      this.pool.setDisabledTextColour(65280);
      this.pool.setEnableBackgroundDrawing(false);
      this.pool.setMaxStringLength(20);
      this.pool.setText("" + this.annihilator.pool);
   }

   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      this.pool.mouseClicked(x, y, i);
   }

   public void drawScreen(int x, int y, float interp) {
      super.drawScreen(x, y, interp);
      if (this.annihilator.slots[8] != null && this.checkClick(x, y, 151, 35, 18, 18)) {
         String name = this.annihilator.slots[8].getDisplayName();
         if (this.annihilator.slots[8].getItem() instanceof IItemFluidIdentifier) {
            IItemFluidIdentifier id = (IItemFluidIdentifier)this.annihilator.slots[8].getItem();
            FluidType type = id.getType(null, 0, 0, 0, this.annihilator.slots[8]);
            name = type.getLocalizedName();
         }

         this.func_146283_a(Arrays.asList(name + ":", String.format(Locale.US, "%,d", this.annihilator.monitorBigInt)), x, y);
      }
   }

   protected void drawGuiContainerForegroundLayer(int i, int j) {
      String name = this.annihilator.hasCustomInventoryName()
         ? this.annihilator.getInventoryName()
         : I18n.format(this.annihilator.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(name, 70 - this.fontRendererObj.getStringWidth(name) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float interp, int x, int y) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      this.pool.drawTextBox();
   }

   protected void keyTyped(char c, int i) {
      if (this.pool.textboxKeyTyped(c, i)) {
         String text = this.pool.getText();
         NBTTagCompound data = new NBTTagCompound();
         data.setString("pool", text);
         PacketDispatcher.wrapper.sendToServer(new NBTControlPacket(data, this.annihilator.xCoord, this.annihilator.yCoord, this.annihilator.zCoord));
      } else {
         super.keyTyped(c, i);
      }
   }

   public void onGuiClosed() {
      super.onGuiClosed();
      Keyboard.enableRepeatEvents(false);
   }
}
