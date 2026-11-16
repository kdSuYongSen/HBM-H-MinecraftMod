package com.hbm.render.tileentity;

import com.hbm.items.weapon.ItemCustomMissilePart;
import com.hbm.main.ResourceManager;
import com.hbm.render.util.MissileMultipart;
import com.hbm.render.util.MissilePronter;
import com.hbm.tileentity.bomb.TileEntityLaunchTable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

public class RenderLaunchTable extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity tileentity, double x, double y, double z, float p_147500_8_) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x + 0.5F, (float)y, (float)z + 0.5F);
      GL11.glEnable(2884);
      switch (tileentity.getBlockMetadata()) {
         case 0:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 1:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 2:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      }

      TileEntityLaunchTable launcher = (TileEntityLaunchTable)tileentity;
      this.bindTexture(ResourceManager.launch_table_base_tex);
      ResourceManager.launch_table_base.renderAll();
      if (launcher.padSize == ItemCustomMissilePart.PartSize.SIZE_10 || launcher.padSize == ItemCustomMissilePart.PartSize.SIZE_15) {
         this.bindTexture(ResourceManager.launch_table_small_pad_tex);
         ResourceManager.launch_table_small_pad.renderAll();
      }

      if (launcher.padSize == ItemCustomMissilePart.PartSize.SIZE_20) {
         this.bindTexture(ResourceManager.launch_table_large_pad_tex);
         ResourceManager.launch_table_large_pad.renderAll();
      }

      GL11.glPushMatrix();
      if (launcher.load != null) {
         MissileMultipart mp = MissileMultipart.loadFromStruct(launcher.load);
         if (mp != null && mp.fuselage != null) {
            launcher.height = (int)mp.getHeight();
         }
      }

      int height = (int)(launcher.height * 0.75);
      ResourceLocation base = ResourceManager.launch_table_large_scaffold_base_tex;
      ResourceLocation connector = ResourceManager.launch_table_large_scaffold_connector_tex;
      IModelCustom baseM = ResourceManager.launch_table_large_scaffold_base;
      IModelCustom connectorM = ResourceManager.launch_table_large_scaffold_connector;
      IModelCustom emptyM = ResourceManager.launch_table_large_scaffold_empty;
      if (launcher.padSize == ItemCustomMissilePart.PartSize.SIZE_10) {
         base = ResourceManager.launch_table_small_scaffold_base_tex;
         connector = ResourceManager.launch_table_small_scaffold_connector_tex;
         baseM = ResourceManager.launch_table_small_scaffold_base;
         connectorM = ResourceManager.launch_table_small_scaffold_connector;
         emptyM = ResourceManager.launch_table_small_scaffold_empty;
         GL11.glTranslatef(0.0F, 0.0F, -1.0F);
      }

      GL11.glTranslatef(0.0F, 1.0F, 3.5F);

      for (int i = 0; i < launcher.height + 1; i++) {
         if (i < height) {
            this.bindTexture(base);
            baseM.renderAll();
         } else if (i > height) {
            this.bindTexture(base);
            emptyM.renderAll();
         } else if (launcher.load != null && launcher.load.fuselage != null && launcher.load.fuselage.top == launcher.padSize) {
            this.bindTexture(connector);
            connectorM.renderAll();
         } else {
            this.bindTexture(base);
            baseM.renderAll();
         }

         GL11.glTranslatef(0.0F, 1.0F, 0.0F);
      }

      GL11.glPopMatrix();
      GL11.glTranslatef(0.0F, 2.0625F, 0.0F);
      GL11.glPushMatrix();
      if (launcher.load != null && launcher.load.fuselage != null && launcher.load.fuselage.top == launcher.padSize) {
         MissilePronter.prontMissile(MissileMultipart.loadFromStruct(launcher.load), Minecraft.getMinecraft().getTextureManager());
      }

      GL11.glPopMatrix();
      GL11.glPopMatrix();
   }
}
