package com.hbm.render.tileentity;

import com.hbm.tileentity.machine.IRenderFoundry;
import com.hbm.wiaj.WorldInAJar;
import com.hbm.wiaj.actors.ITileActorRenderer;
import java.awt.Color;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.ForgeHooksClient;
import org.lwjgl.opengl.GL11;

public class RenderFoundry extends TileEntitySpecialRenderer implements ITileActorRenderer {
   public static final ResourceLocation lava = new ResourceLocation("hbm", "textures/models/machines/lava_gray.png");

   private void drawItem(ItemStack stack, double height) {
      GL11.glPushMatrix();
      RenderItem render = new RenderItem();
      GL11.glTranslated(0.125, height, 0.125);
      double scale = 0.046875;
      GL11.glScaled(scale, scale, scale);
      GL11.glRotated(90.0, 1.0, 0.0, 0.0);
      RenderHelper.enableGUIStandardItemLighting();
      if (!ForgeHooksClient.renderInventoryItem(RenderBlocks.getInstance(), Minecraft.getMinecraft().getTextureManager(), stack, true, 0.0F, 1.0F, 0.0F)) {
         render.renderItemIntoGUI(Minecraft.getMinecraft().fontRenderer, Minecraft.getMinecraft().getTextureManager(), stack, 0, 0);
      }

      GL11.glPopMatrix();
      RenderHelper.enableStandardItemLighting();
      GL11.glEnable(3008);
   }

   private void drawBlock(ItemStack stack, IRenderFoundry foundry) {
      Tessellator tess = Tessellator.instance;
      Block b = ((ItemBlock)stack.getItem()).field_150939_a;
      IIcon icon = b.getIcon(1, stack.getItemDamage());
      ITileActorRenderer.bindTexture(TextureMap.locationBlocksTexture);
      tess.startDrawingQuads();
      tess.setNormal(0.0F, 1.0F, 0.0F);
      tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.3F);
      double h = foundry.outHeight();
      tess.addVertexWithUV(foundry.minX(), h, foundry.minZ(), icon.getMinU(), icon.getMaxV());
      tess.addVertexWithUV(foundry.minX(), h, foundry.maxZ(), icon.getMaxU(), icon.getMaxV());
      tess.addVertexWithUV(foundry.maxX(), h, foundry.maxZ(), icon.getMaxU(), icon.getMinV());
      tess.addVertexWithUV(foundry.maxX(), h, foundry.minZ(), icon.getMinU(), icon.getMinV());
      tess.draw();
   }

   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      IRenderFoundry foundry = (IRenderFoundry)tile;
      Tessellator tess = Tessellator.instance;
      GL11.glPushMatrix();
      GL11.glTranslated(x, y, z);
      if (foundry instanceof IInventory) {
         IInventory inv = (IInventory)foundry;
         ItemStack mold = inv.getStackInSlot(0);
         if (mold != null) {
            this.drawItem(mold, foundry.moldHeight());
         }

         ItemStack out = inv.getStackInSlot(1);
         if (out != null) {
            if (out.getItem() instanceof ItemBlock) {
               this.drawBlock(out, foundry);
            } else {
               this.drawItem(out, foundry.outHeight());
            }
         }
      }

      if (foundry.shouldRender()) {
         ITileActorRenderer.bindTexture(lava);
         int hex = foundry.getMat().moltenColor;
         Color color = new Color(hex);
         GL11.glPushMatrix();
         GL11.glPushAttrib(64);
         GL11.glDisable(2896);
         GL11.glDisable(2884);
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
         tess.startDrawingQuads();
         tess.setNormal(0.0F, 1.0F, 0.0F);
         tess.setColorRGBA_F(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, 1.0F);
         tess.addVertexWithUV(foundry.minX(), foundry.getLevel(), foundry.minZ(), foundry.minZ(), foundry.maxX());
         tess.addVertexWithUV(foundry.minX(), foundry.getLevel(), foundry.maxZ(), foundry.maxZ(), foundry.maxX());
         tess.addVertexWithUV(foundry.maxX(), foundry.getLevel(), foundry.maxZ(), foundry.maxZ(), foundry.minX());
         tess.addVertexWithUV(foundry.maxX(), foundry.getLevel(), foundry.minZ(), foundry.minZ(), foundry.minX());
         tess.draw();
         GL11.glDepthMask(false);
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 1);
         tess.startDrawingQuads();
         tess.setNormal(0.0F, 1.0F, 0.0F);
         tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.3F);
         tess.addVertexWithUV(foundry.minX(), foundry.getLevel(), foundry.minZ(), foundry.minZ(), foundry.maxX());
         tess.addVertexWithUV(foundry.minX(), foundry.getLevel(), foundry.maxZ(), foundry.maxZ(), foundry.maxX());
         tess.addVertexWithUV(foundry.maxX(), foundry.getLevel(), foundry.maxZ(), foundry.maxZ(), foundry.minX());
         tess.addVertexWithUV(foundry.maxX(), foundry.getLevel(), foundry.minZ(), foundry.minZ(), foundry.minX());
         tess.draw();
         GL11.glDisable(3042);
         GL11.glEnable(2896);
         GL11.glPopAttrib();
         GL11.glPopMatrix();
         GL11.glDepthMask(true);
      }

      GL11.glPopMatrix();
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
