package com.hbm.inventory.gui;

import com.hbm.blocks.machine.BlockPWR;
import java.io.File;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import net.minecraft.block.Block;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.opengl.GL11;

public class GUIScreenSlicePrinter extends GuiScreen {
   private final int x1;
   private final int y1;
   private final int z1;
   private final int x2;
   private final int y2;
   private final int z2;
   private final int sizeX;
   private final int sizeY;
   private final int sizeZ;
   private final ForgeDirection dir;
   private HashSet<Block> whitelist;
   private int yIndex;
   private RenderBlocks renderer;
   private String dirname;
   private static final DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss");

   public GUIScreenSlicePrinter(int x1, int y1, int z1, int x2, int y2, int z2, ForgeDirection dir) {
      this.x1 = Math.min(x1, x2);
      this.y1 = Math.min(y1, y2);
      this.z1 = Math.min(z1, z2);
      this.x2 = Math.max(x1, x2);
      this.y2 = Math.max(y1, y2);
      this.z2 = Math.max(z1, z2);
      this.dir = dir;
      this.sizeX = this.x2 - this.x1 + 1;
      this.sizeY = this.y2 - this.y1 + 1;
      this.sizeZ = this.z2 - this.z1 + 1;
      this.dirname = dateFormat.format(new Date()).toString();
   }

   public GUIScreenSlicePrinter(int x1, int y1, int z1, int x2, int y2, int z2, ForgeDirection dir, HashSet<Block> whitelist) {
      this(x1, y1, z1, x2, y2, z2, dir);
      this.whitelist = whitelist;
   }

   public void drawScreen(int mouseX, int mouseY, float f) {
      if (this.renderer == null) {
         this.renderer = new RenderBlocks(this.mc.theWorld);
      }

      GuiScreen.drawRect(0, 0, this.width, this.height, -65281);
      if (this.yIndex >= this.sizeY) {
         this.mc.thePlayer.addChatMessage(new ChatComponentText("Slices saved to: .minecraft/printer/" + this.dirname));
         this.mc.thePlayer.closeScreen();
      } else {
         GL11.glPushMatrix();
         this.setupRotation();
         this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
         GL11.glShadeModel(7425);
         Tessellator.instance.startDrawingQuads();

         for (int x = 0; x < this.sizeX; x++) {
            for (int z = 0; z < this.sizeZ; z++) {
               Block block = this.mc.theWorld.getBlock(this.x1 + x, this.y1 + this.yIndex, this.z1 + z);
               if (this.whitelist == null || this.whitelist.contains(block)) {
                  if (block instanceof BlockPWR) {
                     TileEntity tile = this.mc.theWorld.getTileEntity(this.x1 + x, this.y1 + this.yIndex, this.z1 + z);
                     if (tile instanceof BlockPWR.TileEntityBlockPWR) {
                        BlockPWR.TileEntityBlockPWR pwr = (BlockPWR.TileEntityBlockPWR)tile;
                        if (pwr.block != null) {
                           block = pwr.block;
                        }
                     }
                  }

                  int dx = x;
                  int dz = z;
                  if (this.dir == ForgeDirection.WEST) {
                     dx = this.sizeZ - 1 - z;
                     dz = x;
                  } else if (this.dir == ForgeDirection.SOUTH) {
                     dx = this.sizeX - 1 - x;
                     dz = this.sizeZ - 1 - z;
                  } else if (this.dir == ForgeDirection.EAST) {
                     dx = z;
                     dz = this.sizeX - 1 - x;
                  }

                  this.renderer.renderBlockByRenderType(block, dx, 0, dz);
               }
            }
         }

         Tessellator.instance.draw();
         GL11.glShadeModel(7424);
         GL11.glPopMatrix();
         File printerDir = new File(this.mc.mcDataDir, "printer");
         printerDir.mkdir();
         GUIScreenWikiRender.saveScreenshot(
            printerDir, this.dirname, "slice_" + this.yIndex + ".png", 0, 0, this.mc.displayWidth, this.mc.displayHeight, -65281
         );
         this.yIndex++;
      }
   }

   private void setupRotation() {
      double scale = -24.0;
      GL11.glTranslated(this.width / 2, this.height / 2 - 36, 400.0);
      GL11.glScaled(scale, scale, scale);
      GL11.glScaled(1.0, 1.0, 0.5);
      GL11.glRotated(-30.0, 1.0, 0.0, 0.0);
      GL11.glRotated(225.0, 0.0, 1.0, 0.0);
      if (this.dir != ForgeDirection.WEST && this.dir != ForgeDirection.EAST) {
         GL11.glTranslated(this.sizeZ / -2.0, -this.sizeY / 2.0, this.sizeX / -2.0);
      } else {
         GL11.glTranslated(this.sizeX / -2.0, -this.sizeY / 2.0, this.sizeZ / -2.0);
      }
   }
}
