// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/gui/GuiInfoContainerLayered.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.gui;

import com.hbm.hashup.space.inventory.SlotLayer;
import com.hbm.hashup.space.packet.GuiLayerPacket;
import com.hbm.packet.PacketDispatcher;
import net.minecraft.inventory.Container;
import com.hbm.inventory.gui.GuiInfoContainer;

public abstract class GuiInfoContainerLayered extends GuiInfoContainer {
   protected int currentLayer = 0;

   public GuiInfoContainerLayered(Container container) {
      super(container);
   }

   public void setLayer(int layer) {
      this.currentLayer = layer;

      for (Object o : this.inventorySlots.inventorySlots) {
         if (o instanceof SlotLayer) {
            SlotLayer slot = (SlotLayer)o;
            slot.setLayer(layer);
         }
      }

      PacketDispatcher.wrapper.sendToServer(new GuiLayerPacket(layer));
   }

   public int getLayer() {
      return this.currentLayer;
   }

    public void pushScissor(int x, int y, int width, int height) {
        net.minecraft.client.gui.ScaledResolution res =
            new net.minecraft.client.gui.ScaledResolution(this.mc, this.mc.displayWidth, this.mc.displayHeight);
        int scale = res.getScaleFactor();
        org.lwjgl.opengl.GL11.glEnable(3089);
        org.lwjgl.opengl.GL11.glScissor((this.guiLeft + x) * scale, (this.guiTop + this.ySize - y - height) * scale, width * scale, height * scale);
    }

    public void popScissor() {
        org.lwjgl.opengl.GL11.glDisable(3089);
    }

}
