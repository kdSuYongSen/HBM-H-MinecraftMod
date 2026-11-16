package com.hbm.render.tileentity;

import com.hbm.blocks.generic.BlockPedestal;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderPedestalTile extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y + 1.0, z + 0.5);
      GL11.glEnable(2896);
      RenderHelper.enableStandardItemLighting();
      BlockPedestal.TileEntityPedestal pedestal = (BlockPedestal.TileEntityPedestal)te;
      if (pedestal.item != null) {
         EntityPlayer player = Minecraft.getMinecraft().thePlayer;
         ItemStack stack = pedestal.item.copy();
         GL11.glScaled(1.5, 1.5, 1.5);
         if (stack.getItemSpriteNumber() == 0
            && stack.getItem() instanceof ItemBlock
            && RenderBlocks.renderItemIn3d(Block.getBlockFromItem(stack.getItem()).getRenderType())) {
            GL11.glTranslated(0.0, Math.sin((player.ticksExisted + interp) * 0.1) * 0.0625 + 0.0625, 0.0);
         } else {
            GL11.glTranslated(0.0, 0.125, 0.0);
            GL11.glRotatef(player.prevRotationYaw + (player.rotationYaw - player.prevRotationYaw) * interp + 180.0F, 0.0F, -1.0F, 0.0F);
            GL11.glTranslated(0.0, Math.sin((player.ticksExisted + interp) * 0.1) * 0.0625, 0.0);
         }

         EntityItem dummy = new EntityItem(te.getWorldObj(), 0.0, 0.0, 0.0, stack);
         dummy.hoverStart = 0.0F;
         RenderItem.renderInFrame = true;
         RenderManager.instance.renderEntityWithPosYaw(dummy, 0.0, 0.0, 0.0, 0.0F, 0.0F);
         RenderItem.renderInFrame = false;
      }

      GL11.glPopMatrix();
   }
}
