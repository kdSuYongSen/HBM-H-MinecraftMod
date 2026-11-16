package com.hbm.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntityMachineExcavator;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderExcavator extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public static final ResourceLocation cobble = new ResourceLocation("hbm", "textures/models/machines/cobblestone.png");
   public static final ResourceLocation gravel = new ResourceLocation("hbm", "textures/models/machines/gravel.png");

   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      switch (tile.getBlockMetadata() - 10) {
         case 2:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      }

      GL11.glTranslated(0.0, -((BlockDummyable)ModBlocks.machine_excavator).getHeightOffset(), 0.0);
      TileEntityMachineExcavator drill = (TileEntityMachineExcavator)tile;
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.mining_drill_tex);
      ResourceManager.mining_drill.renderPart("Main");
      float crusher = drill.prevCrusherRotation + (drill.crusherRotation - drill.prevCrusherRotation) * interp;
      GL11.glPushMatrix();
      GL11.glTranslatef(0.0F, 2.0F, 2.8125F);
      GL11.glRotatef(-crusher, 1.0F, 0.0F, 0.0F);
      GL11.glTranslatef(0.0F, -2.0F, -2.8125F);
      ResourceManager.mining_drill.renderPart("Crusher1");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslatef(0.0F, 2.0F, 2.1875F);
      GL11.glRotatef(crusher, 1.0F, 0.0F, 0.0F);
      GL11.glTranslatef(0.0F, -2.0F, -2.1875F);
      ResourceManager.mining_drill.renderPart("Crusher2");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotatef(drill.prevDrillRotation + (drill.drillRotation - drill.prevDrillRotation) * interp, 0.0F, -1.0F, 0.0F);
      float ext = drill.prevDrillExtension + (drill.drillExtension - drill.prevDrillExtension) * interp;
      GL11.glTranslatef(0.0F, -ext, 0.0F);
      ResourceManager.mining_drill.renderPart("Drillbit");

      while (ext >= -1.5) {
         ResourceManager.mining_drill.renderPart("Shaft");
         GL11.glTranslated(0.0, 2.0, 0.0);
         ext -= 2.0F;
      }

      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
      if (drill.chuteTimer > 0) {
         this.bindTexture(cobble);
         double widthX = 0.125;
         double widthZ = 0.125;
         double speed = 250.0;
         double dropU = -System.currentTimeMillis() % speed / speed;
         double dropL = dropU + 4.0;
         Tessellator tess = Tessellator.instance;
         tess.startDrawingQuads();
         tess.setNormal(0.0F, 0.0F, 1.0F);
         tess.addVertexWithUV(widthX, 3.0, 2.5 + widthZ, 0.0, dropU);
         tess.addVertexWithUV(-widthX, 3.0, 2.5 + widthZ, 1.0, dropU);
         tess.addVertexWithUV(-widthX, 2.0, 2.5 + widthZ, 1.0, dropL);
         tess.addVertexWithUV(widthX, 2.0, 2.5 + widthZ, 0.0, dropL);
         tess.setNormal(0.0F, 0.0F, -1.0F);
         tess.addVertexWithUV(-widthX, 3.0, 2.5 - widthZ, 1.0, dropU);
         tess.addVertexWithUV(widthX, 3.0, 2.5 - widthZ, 0.0, dropU);
         tess.addVertexWithUV(widthX, 2.0, 2.5 - widthZ, 0.0, dropL);
         tess.addVertexWithUV(-widthX, 2.0, 2.5 - widthZ, 1.0, dropL);
         tess.setNormal(-1.0F, 0.0F, 0.0F);
         tess.addVertexWithUV(-widthX, 3.0, 2.5 + widthZ, 0.0, dropU);
         tess.addVertexWithUV(-widthX, 3.0, 2.5 - widthZ, 1.0, dropU);
         tess.addVertexWithUV(-widthX, 2.0, 2.5 - widthZ, 1.0, dropL);
         tess.addVertexWithUV(-widthX, 2.0, 2.5 + widthZ, 0.0, dropL);
         tess.setNormal(1.0F, 0.0F, 0.0F);
         tess.addVertexWithUV(widthX, 3.0, 2.5 - widthZ, 1.0, dropU);
         tess.addVertexWithUV(widthX, 3.0, 2.5 + widthZ, 0.0, dropU);
         tess.addVertexWithUV(widthX, 2.0, 2.5 + widthZ, 0.0, dropL);
         tess.addVertexWithUV(widthX, 2.0, 2.5 - widthZ, 1.0, dropL);
         tess.draw();
         boolean smoosh = drill.enableCrusher;
         widthX = smoosh ? 0.5 : 0.25;
         widthZ = 0.0625;
         double uU = smoosh ? 4.0 : 2.0;
         double uL = 0.5;
         this.bindTexture(smoosh ? gravel : cobble);
         tess.startDrawingQuads();
         tess.setNormal(0.0F, 0.0F, 1.0F);
         tess.addVertexWithUV(widthX, 2.0, 2.5 + widthZ, 0.0, dropU);
         tess.addVertexWithUV(-widthX, 2.0, 2.5 + widthZ, uU, dropU);
         tess.addVertexWithUV(-widthX, 1.0, 2.5 + widthZ, uU, dropL);
         tess.addVertexWithUV(widthX, 1.0, 2.5 + widthZ, 0.0, dropL);
         tess.setNormal(0.0F, 0.0F, -1.0F);
         tess.addVertexWithUV(-widthX, 2.0, 2.5 - widthZ, uU, dropU);
         tess.addVertexWithUV(widthX, 2.0, 2.5 - widthZ, 0.0, dropU);
         tess.addVertexWithUV(widthX, 1.0, 2.5 - widthZ, 0.0, dropL);
         tess.addVertexWithUV(-widthX, 1.0, 2.5 - widthZ, uU, dropL);
         tess.setNormal(-1.0F, 0.0F, 0.0F);
         tess.addVertexWithUV(-widthX, 2.0, 2.5 + widthZ, 0.0, dropU);
         tess.addVertexWithUV(-widthX, 2.0, 2.5 - widthZ, uL, dropU);
         tess.addVertexWithUV(-widthX, 1.0, 2.5 - widthZ, uL, dropL);
         tess.addVertexWithUV(-widthX, 1.0, 2.5 + widthZ, 0.0, dropL);
         tess.setNormal(1.0F, 0.0F, 0.0F);
         tess.addVertexWithUV(widthX, 2.0, 2.5 - widthZ, uL, dropU);
         tess.addVertexWithUV(widthX, 2.0, 2.5 + widthZ, 0.0, dropU);
         tess.addVertexWithUV(widthX, 1.0, 2.5 + widthZ, 0.0, dropL);
         tess.addVertexWithUV(widthX, 1.0, 2.5 - widthZ, uL, dropL);
         tess.draw();
      }

      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_excavator);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -2.0, 0.0);
            GL11.glScaled(3.0, 3.0, 3.0);
         }

         @Override
         public void renderCommon() {
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glScaled(0.5, 0.5, 0.5);
            GL11.glShadeModel(7425);
            RenderExcavator.this.bindTexture(ResourceManager.mining_drill_tex);
            ResourceManager.mining_drill.renderAll();
            GL11.glShadeModel(7424);
         }
      };
   }
}
