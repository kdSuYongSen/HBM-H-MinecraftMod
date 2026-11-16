package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntityStirling;
import com.hbm.wiaj.WorldInAJar;
import com.hbm.wiaj.actors.ITileActorRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderStirling extends TileEntitySpecialRenderer implements IItemRendererProvider, ITileActorRenderer {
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

      TileEntityStirling stirling = (TileEntityStirling)tile;
      float rot = stirling.lastSpin + (stirling.spin - stirling.lastSpin) * interp;
      this.renderCommon(rot, stirling.hasCog, stirling.getGeatMeta());
      GL11.glPopMatrix();
   }

   private void renderCommon(float rot, boolean hasCog, int type) {
      if (type == 0) {
         this.bindTexture(ResourceManager.stirling_tex);
      } else if (type == 2) {
         this.bindTexture(ResourceManager.stirling_creative_tex);
      } else {
         this.bindTexture(ResourceManager.stirling_steel_tex);
      }

      ResourceManager.stirling.renderPart("Base");
      if (hasCog) {
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 1.375, 0.0);
         GL11.glRotatef(-rot, 0.0F, 0.0F, 1.0F);
         GL11.glTranslated(0.0, -1.375, 0.0);
         ResourceManager.stirling.renderPart("Cog");
         GL11.glPopMatrix();
      }

      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.375, 0.25);
      GL11.glRotatef(rot * 2.0F + 3.0F, 1.0F, 0.0F, 0.0F);
      GL11.glTranslated(0.0, -1.375, -0.25);
      ResourceManager.stirling.renderPart("CogSmall");
      GL11.glPopMatrix();
      GL11.glTranslated(Math.sin(rot * Math.PI / 90.0) * 0.25 + 0.125, 0.0, 0.0);
      ResourceManager.stirling.renderPart("Piston");
   }

   protected void bindTexture(ResourceLocation tex) {
      Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_stirling);
   }

   @Override
   public Item[] getItemsForRenderer() {
      return new Item[]{
         Item.getItemFromBlock(ModBlocks.machine_stirling),
         Item.getItemFromBlock(ModBlocks.machine_stirling_steel),
         Item.getItemFromBlock(ModBlocks.machine_stirling_creative)
      };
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
         public void renderCommonWithStack(ItemStack item) {
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            boolean cog = item.getItemDamage() != 1;
            RenderStirling.this.renderCommon(
               cog ? (float)(System.currentTimeMillis() % 3600L) * 0.1F : 0.0F,
               cog,
               item.getItem() == Item.getItemFromBlock(ModBlocks.machine_stirling)
                  ? 0
                  : (item.getItem() == Item.getItemFromBlock(ModBlocks.machine_stirling_creative) ? 2 : 1)
            );
         }
      };
   }

   @Override
   public void renderActor(WorldInAJar world, int ticks, float interp, NBTTagCompound data) {
      double x = data.getDouble("x");
      double y = data.getDouble("y");
      double z = data.getDouble("z");
      int rotation = data.getInteger("rotation");
      int type = data.getInteger("type");
      boolean hasCog = data.getBoolean("hasCog");
      float lastSpin = data.getFloat("lastSpin");
      float spin = data.getFloat("spin");
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      switch (rotation) {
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

      this.renderCommon(lastSpin + (spin - lastSpin) * interp, hasCog, type);
      GL11.glPopMatrix();
   }

   @Override
   public void updateActor(int ticks, NBTTagCompound data) {
      float lastSpin = 0.0F;
      float spin = data.getFloat("spin");
      float speed = data.getFloat("speed");
      lastSpin = spin;
      spin += speed;
      if (spin >= 360.0F) {
         lastSpin = spin - 360.0F;
         spin -= 360.0F;
      }

      data.setFloat("lastSpin", lastSpin);
      data.setFloat("spin", spin);
   }
}
