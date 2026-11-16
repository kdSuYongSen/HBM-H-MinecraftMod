package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.render.util.RenderDecoItem;
import com.hbm.tileentity.machine.TileEntityMachineEPress;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class RenderEPress extends TileEntitySpecialRenderer {
   private RenderItem itemRenderer;
   private RenderManager renderManager = RenderManager.instance;

   public void renderTileEntityAt(TileEntity tileentity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      switch (tileentity.getBlockMetadata() - 10) {
         case 2:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      }

      this.bindTexture(ResourceManager.epress_body_tex);
      ResourceManager.epress_body.renderAll();
      GL11.glPopMatrix();
      this.renderTileEntityAt2(tileentity, x, y, z, f);
   }

   public void renderTileEntityAt2(TileEntity tileentity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y + 1.0, z + 0.5);
      GL11.glEnable(2896);
      GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      switch (tileentity.getBlockMetadata() - 10) {
         case 2:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      }

      TileEntityMachineEPress press = (TileEntityMachineEPress)tileentity;
      double p = (press.lastPress + (press.renderPress - press.lastPress) * f) / 200.0;
      GL11.glTranslated(0.0, MathHelper.clamp_double(1.0 - p, 0.0, 1.0) * 0.875, 0.0);
      this.bindTexture(ResourceManager.epress_head_tex);
      ResourceManager.epress_head.renderAll();
      GL11.glPopMatrix();
      this.renderTileEntityAt3(tileentity, x, y, z, f);
   }

   public void renderTileEntityAt3(TileEntity tileentity, double x, double y, double z, float f) {
      this.itemRenderer = new RenderDecoItem(this);
      this.itemRenderer.setRenderManager(this.renderManager);
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y + 1.0, z + 0.5);
      GL11.glEnable(2896);
      GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      switch (tileentity.getBlockMetadata() - 10) {
         case 2:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      }

      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
      GL11.glTranslatef(1.0F, 0.896875F, 0.0F);
      GL11.glTranslatef(-1.0F, -1.15F, 0.0F);
      TileEntityMachineEPress press = (TileEntityMachineEPress)tileentity;
      if (press.syncStack != null) {
         ItemStack stack = press.syncStack.copy();
         EntityItem item = new EntityItem(null, 0.0, 0.0, 0.0, stack);
         item.getEntityItem().stackSize = 1;
         item.hoverStart = 0.0F;
         RenderItem.renderInFrame = true;
         this.itemRenderer.doRender(item, 0.0, 0.0, 0.0, 0.0F, 0.0F);
         RenderItem.renderInFrame = false;
      }

      GL11.glPopMatrix();
   }
}
