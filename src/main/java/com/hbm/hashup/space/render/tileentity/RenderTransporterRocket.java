// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/tileentity/RenderTransporterRocket.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.hashup.space.tileentity.machine.TileEntityTransporterRocket;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import com.hbm.render.tileentity.IItemRendererProvider;
import com.hbm.hashup.space.content.SpaceResources;
import com.hbm.hashup.space.content.SpaceMachineBlocks;

public class RenderTransporterRocket extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float interp) {
      if (te instanceof TileEntityTransporterRocket) {
         TileEntityTransporterRocket pad = (TileEntityTransporterRocket)te;
         GL11.glPushMatrix();
         GL11.glTranslated(x + 0.5, y, z + 0.5);
         GL11.glEnable(2896);
         GL11.glShadeModel(7425);
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         switch (te.getBlockMetadata() - 10) {
            case 2:
               GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
               break;
            case 3:
               GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
               break;
            case 4:
               GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
               break;
            case 5:
               GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
         }

         this.bindTexture(SpaceResources.transporter_pad_tex);
         SpaceResources.transporter_pad.renderPart("base");
         GL11.glPushMatrix();
         float rot = MathHelper.clamp_float(this.getPipeEngage(pad, interp), 0.0F, 1.0F);
         GL11.glTranslatef(0.0F, 0.75F, -0.75F);
         GL11.glRotatef(rot * -30.0F, 1.0F, 0.0F, 0.0F);
         GL11.glTranslatef(0.0F, -0.75F, 0.75F);
         SpaceResources.transporter_pad.renderPart("pipe");
         GL11.glPopMatrix();
         if (pad.launchTicks < 100) {
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 0.75F + MathHelper.clamp_float(pad.launchTicks + (pad.hasRocket ? -interp : interp), 0.0F, 200.0F), 0.0F);
            GL11.glDisable(2884);
            this.bindTexture(ResourceManager.minerRocket_tex);
            ResourceManager.minerRocket.renderAll();
            GL11.glEnable(2884);
            GL11.glPopMatrix();
         }

         GL11.glShadeModel(7424);
         GL11.glPopMatrix();
      }
   }

   private float getPipeEngage(TileEntityTransporterRocket pad, float interp) {
      if (pad.launchTicks >= 0) {
         return !pad.hasRocket ? (pad.launchTicks + interp) * 0.25F : 1.0F;
      } else {
         return 1.0F - (-pad.launchTicks - 1 + interp) * 0.25F;
      }
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glScaled(3.0, 3.0, 3.0);
         }

         @Override
         public void renderCommon() {
            GL11.glTranslated(0.5, 0.0, 0.0);
            GL11.glShadeModel(7425);
            RenderTransporterRocket.this.bindTexture(SpaceResources.transporter_pad_tex);
            SpaceResources.transporter_pad.renderAll();
            GL11.glShadeModel(7424);
         }
      };
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(SpaceMachineBlocks.transporter_rocket);
   }
}
