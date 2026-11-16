package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.bomb.BlockCrashedBomb;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.util.EnumUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import java.util.Random;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderCrashedBomb extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public static Random rand = new Random();

   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      rand.setSeed(BlockPos.getIdentity(tile.xCoord, tile.yCoord, tile.zCoord));
      double yaw = rand.nextDouble() * 360.0;
      double pitch = rand.nextDouble() * 45.0 + 45.0;
      double roll = rand.nextDouble() * 360.0;
      double offset = rand.nextDouble() * 2.0 - 1.0;
      GL11.glRotated(yaw, 0.0, 1.0, 0.0);
      GL11.glRotated(pitch, 1.0, 0.0, 0.0);
      GL11.glRotated(roll, 0.0, 0.0, 1.0);
      GL11.glTranslated(0.0, 0.0, -offset);
      BlockCrashedBomb.EnumDudType type = EnumUtil.grabEnumSafely(BlockCrashedBomb.EnumDudType.class, tile.getBlockMetadata());
      GL11.glShadeModel(7425);
      if (type == BlockCrashedBomb.EnumDudType.BALEFIRE) {
         this.bindTexture(ResourceManager.dud_balefire_tex);
         ResourceManager.dud_balefire.renderAll();
      }

      if (type == BlockCrashedBomb.EnumDudType.CONVENTIONAL) {
         this.bindTexture(ResourceManager.dud_conventional_tex);
         ResourceManager.dud_conventional.renderAll();
      }

      if (type == BlockCrashedBomb.EnumDudType.NUKE) {
         GL11.glTranslated(0.0, 0.0, 1.25);
         this.bindTexture(ResourceManager.dud_nuke_tex);
         ResourceManager.dud_nuke.renderAll();
      }

      if (type == BlockCrashedBomb.EnumDudType.SALTED) {
         GL11.glTranslated(0.0, 0.0, 0.5);
         this.bindTexture(ResourceManager.dud_salted_tex);
         ResourceManager.dud_salted.renderAll();
      }

      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.crashed_balefire);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, 3.0, 0.0);
            GL11.glScaled(2.125, 2.125, 2.125);
            GL11.glRotated(90.0, 0.0, 0.0, 1.0);
         }

         @Override
         public void renderCommonWithStack(ItemStack item) {
            BlockCrashedBomb.EnumDudType type = EnumUtil.grabEnumSafely(BlockCrashedBomb.EnumDudType.class, item.getItemDamage());
            GL11.glRotated(90.0, 0.0, 1.0, 0.0);
            GL11.glShadeModel(7425);
            if (type == BlockCrashedBomb.EnumDudType.BALEFIRE) {
               RenderCrashedBomb.this.bindTexture(ResourceManager.dud_balefire_tex);
               ResourceManager.dud_balefire.renderAll();
            }

            if (type == BlockCrashedBomb.EnumDudType.CONVENTIONAL) {
               GL11.glTranslated(0.0, 0.0, -0.5);
               RenderCrashedBomb.this.bindTexture(ResourceManager.dud_conventional_tex);
               ResourceManager.dud_conventional.renderAll();
            }

            if (type == BlockCrashedBomb.EnumDudType.NUKE) {
               GL11.glTranslated(0.0, 0.0, 1.25);
               RenderCrashedBomb.this.bindTexture(ResourceManager.dud_nuke_tex);
               ResourceManager.dud_nuke.renderAll();
            }

            if (type == BlockCrashedBomb.EnumDudType.SALTED) {
               GL11.glTranslated(0.0, 0.0, 0.5);
               RenderCrashedBomb.this.bindTexture(ResourceManager.dud_salted_tex);
               ResourceManager.dud_salted.renderAll();
            }

            GL11.glShadeModel(7424);
         }
      };
   }
}
