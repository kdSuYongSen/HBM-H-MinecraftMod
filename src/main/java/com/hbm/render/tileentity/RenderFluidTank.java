package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Corrosive;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.util.DiamondPronter;
import com.hbm.tileentity.machine.storage.TileEntityMachineFluidTank;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderFluidTank extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      switch (tileEntity.getBlockMetadata() - 10) {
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

      TileEntityMachineFluidTank tank = (TileEntityMachineFluidTank)tileEntity;
      FluidType type = tank.tank.getTankType();
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.tank_tex);
      if (!tank.hasExploded) {
         ResourceManager.fluidtank.renderPart("Frame");
         this.bindTexture(new ResourceLocation("hbm", this.getTextureFromType(tank.tank.getTankType())));
         ResourceManager.fluidtank.renderPart("Tank");
      } else {
         ResourceManager.fluidtank_exploded.renderPart("Frame");
         this.bindTexture(ResourceManager.tank_inner_tex);
         ResourceManager.fluidtank_exploded.renderPart("TankInner");
         this.bindTexture(new ResourceLocation("hbm", this.getTextureFromType(tank.tank.getTankType())));
         ResourceManager.fluidtank_exploded.renderPart("Tank");
      }

      GL11.glColor3d(1.0, 1.0, 1.0);
      GL11.glShadeModel(7424);
      if (type != null && type != Fluids.NONE) {
         RenderHelper.disableStandardItemLighting();
         GL11.glPushMatrix();
         GL11.glTranslated(-0.25, 0.5, -1.501);
         GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         GL11.glScalef(1.0F, 0.375F, 0.375F);
         DiamondPronter.pront(type.poison, type.flammability, type.reactivity, type.symbol);
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslated(0.25, 0.5, 1.501);
         GL11.glRotated(-90.0, 0.0, 1.0, 0.0);
         GL11.glScalef(1.0F, 0.375F, 0.375F);
         DiamondPronter.pront(type.poison, type.flammability, type.reactivity, type.symbol);
         GL11.glPopMatrix();
      }

      GL11.glEnable(2884);
      GL11.glPopMatrix();
      RenderHelper.enableStandardItemLighting();
   }

   public String getTextureFromType(FluidType type) {
      if (type.renderWithTint) {
         int color = type.getTint();
         double r = ((color & 0xFF0000) >> 16) / 255.0;
         double g = ((color & 0xFF00) >> 8) / 255.0;
         double b = ((color & 0xFF) >> 0) / 255.0;
         GL11.glColor3d(r, g, b);
         return "textures/models/tank/tank_NONE.png";
      } else {
         String s = type.getName();
         if (type.isAntimatter() || type.hasTrait(FT_Corrosive.class) && type.getTrait(FT_Corrosive.class).isHighlyCorrosive()) {
            s = "DANGER";
         }

         return "textures/models/tank/tank_" + s + ".png";
      }
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_fluidtank);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -2.0, 0.0);
            GL11.glScaled(3.5, 3.5, 3.5);
         }

         @Override
         public void renderCommonWithStack(ItemStack item) {
            GL11.glRotated(90.0, 0.0, 1.0, 0.0);
            GL11.glScaled(0.75, 0.75, 0.75);
            GL11.glShadeModel(7425);
            GL11.glDisable(2884);
            FluidTank tank = new FluidTank(Fluids.NONE, 0);
            boolean exploded = false;
            if (item.hasTagCompound() && item.getTagCompound().hasKey("persistent")) {
               tank.readFromNBT(item.getTagCompound().getCompoundTag("persistent"), "tank");
               exploded = item.getTagCompound().getCompoundTag("persistent").getBoolean("hasExploded");
            }

            if (!exploded) {
               RenderFluidTank.this.bindTexture(ResourceManager.tank_tex);
               ResourceManager.fluidtank.renderPart("Frame");
               RenderFluidTank.this.bindTexture(new ResourceLocation("hbm", RenderFluidTank.this.getTextureFromType(tank.getTankType())));
               ResourceManager.fluidtank.renderPart("Tank");
            } else {
               RenderFluidTank.this.bindTexture(ResourceManager.tank_tex);
               ResourceManager.fluidtank_exploded.renderPart("Frame");
               RenderFluidTank.this.bindTexture(ResourceManager.tank_inner_tex);
               ResourceManager.fluidtank_exploded.renderPart("TankInner");
               RenderFluidTank.this.bindTexture(new ResourceLocation("hbm", RenderFluidTank.this.getTextureFromType(tank.getTankType())));
               ResourceManager.fluidtank_exploded.renderPart("Tank");
            }

            GL11.glEnable(2884);
            GL11.glShadeModel(7424);
         }
      };
   }
}
