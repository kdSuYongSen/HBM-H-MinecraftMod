package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.material.Mats;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntityCrucible;
import com.hbm.wiaj.WorldInAJar;
import com.hbm.wiaj.actors.ITileActorRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderCrucible extends TileEntitySpecialRenderer implements IItemRendererProvider, ITileActorRenderer {
   public static final ResourceLocation lava = new ResourceLocation("hbm", "textures/models/machines/lava.png");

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

      ITileActorRenderer.bindTexture(ResourceManager.crucible_tex);
      ResourceManager.crucible_heat.renderAll();
      TileEntityCrucible crucible = (TileEntityCrucible)tile;
      if (!crucible.recipeStack.isEmpty() || !crucible.wasteStack.isEmpty()) {
         int totalCap = TileEntityCrucible.recipeZCapacity + TileEntityCrucible.wasteZCapacity;
         int totalMass = 0;

         for (Mats.MaterialStack stack : crucible.recipeStack) {
            totalMass += stack.amount;
         }

         for (Mats.MaterialStack stack : crucible.wasteStack) {
            totalMass += stack.amount;
         }

         double level = (double)totalMass / totalCap * 0.875;
         GL11.glPushMatrix();
         GL11.glPushAttrib(64);
         GL11.glDisable(2896);
         GL11.glDisable(2884);
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
         ITileActorRenderer.bindTexture(lava);
         Tessellator tess = Tessellator.instance;
         tess.setNormal(0.0F, 1.0F, 0.0F);
         tess.startDrawingQuads();
         tess.addVertexWithUV(-1.0, 0.5 + level, -1.0, 0.0, 0.0);
         tess.addVertexWithUV(-1.0, 0.5 + level, 1.0, 0.0, 1.0);
         tess.addVertexWithUV(1.0, 0.5 + level, 1.0, 1.0, 1.0);
         tess.addVertexWithUV(1.0, 0.5 + level, -1.0, 1.0, 0.0);
         tess.draw();
         GL11.glEnable(2896);
         GL11.glPopAttrib();
         GL11.glPopMatrix();
      }

      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_crucible);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -1.5, 0.0);
            GL11.glScaled(3.25, 3.25, 3.25);
         }

         @Override
         public void renderCommon() {
            RenderCrucible.this.bindTexture(ResourceManager.crucible_tex);
            ResourceManager.crucible_heat.renderAll();
         }
      };
   }

   @Override
   public void renderActor(WorldInAJar world, int ticks, float interp, NBTTagCompound data) {
      int x = data.getInteger("x");
      int y = data.getInteger("y");
      int z = data.getInteger("z");
      this.renderTileEntityAt(world.getTileEntity(x, y, z), x, y, z, interp);
   }

   @Override
   public void updateActor(int ticks, NBTTagCompound data) {
   }
}
