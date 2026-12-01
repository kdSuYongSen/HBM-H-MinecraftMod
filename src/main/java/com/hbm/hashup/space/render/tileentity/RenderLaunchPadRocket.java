// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/tileentity/RenderLaunchPadRocket.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.hashup.space.render.util.SpaceMissilePronter;
import com.hbm.hashup.space.tileentity.bomb.TileEntityLaunchPadRocket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import com.hbm.render.tileentity.IItemRendererProvider;
import com.hbm.hashup.space.content.SpaceBlocks;
import com.hbm.hashup.space.content.SpaceResources;

public class RenderLaunchPadRocket extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      GL11.glShadeModel(7425);
      switch (tileEntity.getBlockMetadata() - 10) {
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

      TileEntityLaunchPadRocket pad = (TileEntityLaunchPadRocket)tileEntity;
      this.bindTexture(SpaceResources.rocket_pad_tex);
      SpaceResources.rocket_pad.renderPart("Base");
      GL11.glDisable(2884);
      if (pad.canSeeSky && pad.height >= 8) {
         GL11.glPushMatrix();
         this.bindTexture(SpaceResources.rocket_pad_support_tex);
         SpaceResources.rocket_pad.renderPart("Tower_Base");

         for (int oy = 8; oy < pad.height - 2; oy += 3) {
            SpaceResources.rocket_pad.renderPart("Tower_Segment");
            GL11.glTranslatef(0.0F, 3.0F, 0.0F);
         }

         GL11.glTranslatef(0.0F, -3.0F, 0.0F);

         for (int oy = 0; oy < (pad.height - 2) % 3; oy++) {
            SpaceResources.rocket_pad.renderPart("Tower_Segment_Small");
            GL11.glTranslatef(0.0F, 1.0F, 0.0F);
         }

         GL11.glTranslatef(0.0F, -1.0F, 0.0F);
         SpaceResources.rocket_pad.renderPart("Tower_Cap");
         GL11.glPopMatrix();
      }

      GL11.glEnable(2884);
      GL11.glShadeModel(7424);
      if (pad.rocket != null) {
         GL11.glTranslatef(0.0F, 3.0F, 0.0F);
         SpaceMissilePronter.prontRocket(pad.rocket, Minecraft.getMinecraft().getTextureManager());
      }

      GL11.glPopMatrix();
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -2.0, 0.0);
            GL11.glScaled(1.25, 1.25, 1.25);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(0.55, 0.55, 0.55);
            GL11.glDisable(2884);
            GL11.glShadeModel(7425);
            RenderLaunchPadRocket.this.bindTexture(SpaceResources.rocket_pad_tex);
            SpaceResources.rocket_pad.renderPart("Base");
            RenderLaunchPadRocket.this.bindTexture(SpaceResources.rocket_pad_support_tex);
            SpaceResources.rocket_pad.renderAllExcept(new String[]{"Base"});
            GL11.glShadeModel(7424);
            GL11.glEnable(2884);
         }
      };
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(SpaceBlocks.launch_pad_rocket);
   }
}
