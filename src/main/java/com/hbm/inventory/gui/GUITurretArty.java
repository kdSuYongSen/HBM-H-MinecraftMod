package com.hbm.inventory.gui;

import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.AuxButtonPacket;
import com.hbm.tileentity.turret.TileEntityTurretArty;
import com.hbm.tileentity.turret.TileEntityTurretBaseNT;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;

public class GUITurretArty extends GUITurretBase {
   private static ResourceLocation texture = new ResourceLocation("hbm:textures/gui/weapon/gui_turret_arty.png");

   public GUITurretArty(InventoryPlayer invPlayer, TileEntityTurretBaseNT tedf) {
      super(invPlayer, tedf);
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      TileEntityTurretArty arty = (TileEntityTurretArty)this.turret;
      String mode = arty.mode == 0 ? "artillery" : (arty.mode == 1 ? "cannon" : "manual");
      this.drawCustomInfoStat(mouseX, mouseY, this.guiLeft + 151, this.guiTop + 16, 18, 18, mouseX, mouseY, I18nUtil.resolveKeyArray("turret.arty." + mode));
   }

   @Override
   protected void mouseClicked(int x, int y, int i) {
      super.mouseClicked(x, y, i);
      if (this.guiLeft + 151 <= x && this.guiLeft + 151 + 18 > x && this.guiTop + 16 < y && this.guiTop + 16 + 18 >= y) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         PacketDispatcher.wrapper.sendToServer(new AuxButtonPacket(this.turret.xCoord, this.turret.yCoord, this.turret.zCoord, 0, 5));
      }
   }

   @Override
   protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int mX, int mY) {
      super.drawGuiContainerBackgroundLayer(p_146976_1_, mX, mY);
      short mode = ((TileEntityTurretArty)this.turret).mode;
      if (mode == 1) {
         this.drawTexturedModalRect(this.guiLeft + 151, this.guiTop + 16, 210, 0, 18, 18);
      }

      if (mode == 2) {
         this.drawTexturedModalRect(this.guiLeft + 151, this.guiTop + 16, 210, 18, 18, 18);
      }
   }

   @Override
   protected ResourceLocation getTexture() {
      return texture;
   }
}
