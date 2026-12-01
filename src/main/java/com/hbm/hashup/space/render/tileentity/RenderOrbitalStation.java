// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/tileentity/RenderOrbitalStation.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.hashup.space.render.util.SpaceMissilePronter;
import com.hbm.hashup.space.tileentity.machine.TileEntityOrbitalStation;
import com.hbm.hashup.space.tileentity.machine.TileEntityOrbitalStationLauncher;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import com.hbm.render.tileentity.IItemRendererProvider;
import com.hbm.hashup.space.content.SpaceBlocks;
import com.hbm.hashup.space.content.SpaceResources;

public class RenderOrbitalStation extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float interp) {
      float armRotation;
      if (te instanceof TileEntityOrbitalStation) {
         TileEntityOrbitalStation station = (TileEntityOrbitalStation)te;
         armRotation = station.prevRot + (station.rot - station.prevRot) * interp;
         this.bindTexture(SpaceResources.docking_port_tex);
      } else {
         if (!(te instanceof TileEntityOrbitalStationLauncher)) {
            return;
         }

         TileEntityOrbitalStationLauncher station = (TileEntityOrbitalStationLauncher)te;
         armRotation = station.prevRot + (station.rot - station.prevRot) * interp;
         this.bindTexture(SpaceResources.docking_port_launcher_tex);
      }

      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y + 1.0, z + 0.5);
      GL11.glEnable(2896);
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

      GL11.glShadeModel(7425);
      SpaceResources.docking_port.renderPart("Port");

      for (int i = 0; i < 4; i++) {
         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, -1.75F, -2.0F);
         GL11.glRotatef(-armRotation, 1.0F, 0.0F, 0.0F);
         GL11.glTranslatef(0.0F, 1.75F, 2.0F);
         SpaceResources.docking_port.renderPart("ArmZP");
         GL11.glPopMatrix();
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      }

      if (te instanceof TileEntityOrbitalStationLauncher) {
         TileEntityOrbitalStationLauncher launcher = (TileEntityOrbitalStationLauncher)te;
         if (launcher.rocket != null && launcher.rocket.extraIssues.size() == 0) {
            GL11.glPushMatrix();
            GL11.glTranslated(0.0, -launcher.rocket.getHeight() - 0.5, 0.0);
            SpaceMissilePronter.prontRocket(launcher.rocket, Minecraft.getMinecraft().getTextureManager(), false);
            GL11.glPopMatrix();
         }
      }

      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, 2.0, 0.0);
            GL11.glScaled(2.0, 2.0, 2.0);
         }

         @Override
         public void renderCommonWithStack(ItemStack stack) {
            GL11.glDisable(2884);
            GL11.glShadeModel(7425);
            ItemBlock itemBlock = (ItemBlock)stack.getItem();
            if (itemBlock.field_150939_a == SpaceBlocks.orbital_station_launcher) {
               RenderOrbitalStation.this.bindTexture(SpaceResources.docking_port_launcher_tex);
            } else {
               RenderOrbitalStation.this.bindTexture(SpaceResources.docking_port_tex);
            }

            SpaceResources.docking_port.renderAll();
            GL11.glShadeModel(7424);
            GL11.glEnable(2884);
         }
      };
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(SpaceBlocks.orbital_station_port);
   }

   @Override
   public Item[] getItemsForRenderer() {
      return new Item[]{
         Item.getItemFromBlock(SpaceBlocks.orbital_station),
         Item.getItemFromBlock(SpaceBlocks.orbital_station_port),
         Item.getItemFromBlock(SpaceBlocks.orbital_station_launcher)
      };
   }
}
