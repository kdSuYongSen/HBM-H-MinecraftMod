package com.hbm.render.loader;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelRenderer;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

public class ModelRendererObj {
   public float rotationPointX;
   public float rotationPointY;
   public float rotationPointZ;
   public float originPointX;
   public float originPointY;
   public float originPointZ;
   public float rotateAngleX;
   public float rotateAngleY;
   public float rotateAngleZ;
   public float offsetX;
   public float offsetY;
   public float offsetZ;
   public boolean doRender = true;
   String[] parts;
   IModelCustom model;

   public ModelRendererObj(IModelCustom model, String... parts) {
      this.model = model;
      this.parts = parts;
   }

   public ModelRendererObj setPosition(float x, float y, float z) {
      this.offsetX = x;
      this.offsetY = y;
      this.offsetZ = z;
      return this;
   }

   public ModelRendererObj setRotationPoint(float x, float y, float z) {
      this.originPointX = this.rotationPointX = x;
      this.originPointY = this.rotationPointY = y;
      this.originPointZ = this.rotationPointZ = z;
      return this;
   }

   public void copyTo(ModelRendererObj obj) {
      obj.offsetX = this.offsetX;
      obj.offsetY = this.offsetY;
      obj.offsetZ = this.offsetZ;
      obj.rotateAngleX = this.rotateAngleX;
      obj.rotateAngleY = this.rotateAngleY;
      obj.rotateAngleZ = this.rotateAngleZ;
      obj.rotationPointX = this.rotationPointX;
      obj.rotationPointY = this.rotationPointY;
      obj.rotationPointZ = this.rotationPointZ;
   }

   public void copyRotationFrom(ModelRenderer model) {
      this.offsetX = model.offsetX;
      this.offsetY = model.offsetY;
      this.offsetZ = model.offsetZ;
      this.rotateAngleX = model.rotateAngleX;
      this.rotateAngleY = model.rotateAngleY;
      this.rotateAngleZ = model.rotateAngleZ;
      this.rotationPointX = model.rotationPointX;
      this.rotationPointY = model.rotationPointY;
      this.rotationPointZ = model.rotationPointZ;
   }

   @SideOnly(Side.CLIENT)
   public void render(float scale) {
      if (this.parts != null) {
         GL11.glPushMatrix();
         GL11.glTranslatef(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);
         if (this.rotateAngleZ != 0.0F) {
            GL11.glRotatef(this.rotateAngleZ * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
         }

         if (this.rotateAngleY != 0.0F) {
            GL11.glRotatef(this.rotateAngleY * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
         }

         if (this.rotateAngleX != 0.0F) {
            GL11.glRotatef(this.rotateAngleX * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
         }

         GL11.glTranslatef(-this.originPointX * scale, -this.originPointY * scale, -this.originPointZ * scale);
         GL11.glTranslatef(-this.offsetX * scale, -this.offsetY * scale, -this.offsetZ * scale);
         GL11.glScalef(scale, scale, scale);
         if (this.doRender) {
            if (this.parts.length > 0) {
               for (String part : this.parts) {
                  this.model.renderPart(part);
               }
            } else {
               this.model.renderAll();
            }
         }

         GL11.glPopMatrix();
      }
   }

   @SideOnly(Side.CLIENT)
   public void postRender(float scale) {
      if (this.rotateAngleX != 0.0F || this.rotateAngleY != 0.0F || this.rotateAngleZ != 0.0F) {
         GL11.glTranslatef(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);
         if (this.rotateAngleZ != 0.0F) {
            GL11.glRotatef(this.rotateAngleZ * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
         }

         if (this.rotateAngleY != 0.0F) {
            GL11.glRotatef(this.rotateAngleY * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
         }

         if (this.rotateAngleX != 0.0F) {
            GL11.glRotatef(this.rotateAngleX * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
         }
      } else if (this.rotationPointX != 0.0F || this.rotationPointY != 0.0F || this.rotationPointZ != 0.0F) {
         GL11.glTranslatef(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);
      }
   }
}
