package com.hbm.render.loader;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.model.obj.TextureCoordinate;
import net.minecraftforge.client.model.obj.Vertex;

@Deprecated
public class HbmFace {
   public Vertex[] vertices;
   public Vertex[] vertexNormals;
   public Vertex faceNormal;
   public TextureCoordinate[] textureCoordinates;

   @SideOnly(Side.CLIENT)
   public void addFaceForRender(float currentTime, Tessellator tessellator) {
      this.addFaceForRender(currentTime, tessellator, 5.0E-4F);
   }

   @SideOnly(Side.CLIENT)
   public void addFaceForRender(float currentTime, Tessellator tessellator, float textureOffset) {
      if (this.faceNormal == null) {
         this.faceNormal = this.calculateFaceNormal();
      }

      tessellator.setNormal(this.faceNormal.x, this.faceNormal.y, this.faceNormal.z);
      float averageU = 0.0F;
      float averageV = 0.0F;
      float animOffset = 0.0F;
      if (this.textureCoordinates != null && this.textureCoordinates.length > 0) {
         for (int i = 0; i < this.textureCoordinates.length; i++) {
            averageU += this.textureCoordinates[i].u;
            averageV += this.textureCoordinates[i].v;
         }

         averageU /= this.textureCoordinates.length;
         averageV /= this.textureCoordinates.length;
         animOffset = (float)(currentTime % HmfController.modoloMod / HmfController.quotientMod);
      }

      for (int i = 0; i < this.vertices.length; i++) {
         if (this.textureCoordinates != null && this.textureCoordinates.length > 0) {
            float offsetU = textureOffset;
            float offsetV = textureOffset;
            if (this.textureCoordinates[i].u > averageU) {
               offsetU = -textureOffset;
            }

            if (this.textureCoordinates[i].v > averageV) {
               offsetV = -textureOffset;
            }

            tessellator.addVertexWithUV(
               this.vertices[i].x,
               this.vertices[i].y,
               this.vertices[i].z,
               this.textureCoordinates[i].u + offsetU,
               this.textureCoordinates[i].v + offsetV + animOffset
            );
         } else {
            tessellator.addVertex(this.vertices[i].x, this.vertices[i].y, this.vertices[i].z);
         }
      }
   }

   public Vertex calculateFaceNormal() {
      Vec3 v1 = Vec3.createVectorHelper(
         this.vertices[1].x - this.vertices[0].x, this.vertices[1].y - this.vertices[0].y, this.vertices[1].z - this.vertices[0].z
      );
      Vec3 v2 = Vec3.createVectorHelper(
         this.vertices[2].x - this.vertices[0].x, this.vertices[2].y - this.vertices[0].y, this.vertices[2].z - this.vertices[0].z
      );
      Vec3 normalVector = null;
      normalVector = v1.crossProduct(v2).normalize();
      return new Vertex((float)normalVector.xCoord, (float)normalVector.yCoord, (float)normalVector.zCoord);
   }
}
