package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.network.FlowControlPump;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderFlowControlPump extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      switch (tile.getBlockMetadata() - 10) {
         case 2:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
      }

      FlowControlPump.TileEntityFlowControlPump pump = (FlowControlPump.TileEntityFlowControlPump)tile;
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.flow_control_pump_tex);
      ResourceManager.flow_control_pump.renderPart("Pump");
      if (pump.topRail) {
         ResourceManager.flow_control_pump.renderPart("RailTop");
      }

      if (pump.bottomRail) {
         ResourceManager.flow_control_pump.renderPart("RailBottom");
      }

      float rotor = pump.prevRotor + (pump.rotor - pump.prevRotor) * interp;
      GL11.glTranslated(0.0, 0.5, 0.0);
      GL11.glRotatef(rotor, 0.0F, 0.0F, -1.0F);
      GL11.glTranslated(0.0, -0.5, 0.0);
      ResourceManager.flow_control_pump.renderPart("Rotor");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.flow_control_pump);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glScaled(5.0, 5.0, 5.0);
         }

         @Override
         public void renderCommon() {
            GL11.glShadeModel(7425);
            RenderFlowControlPump.this.bindTexture(ResourceManager.flow_control_pump_tex);
            ResourceManager.flow_control_pump.renderPart("Pump");
            ResourceManager.flow_control_pump.renderPart("Rotor");
            ResourceManager.flow_control_pump.renderPart("RailBottom");
            GL11.glShadeModel(7424);
         }
      };
   }
}
