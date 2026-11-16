package com.hbm.render.loader;

import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;
import net.minecraftforge.client.model.obj.TextureCoordinate;
import net.minecraftforge.client.model.obj.Vertex;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;

public class HFRWavefrontObjectVBO implements IModelCustomNamed {
   List<HFRWavefrontObjectVBO.VBOBufferData> groups = new ArrayList<>();
   static int VERTEX_SIZE = 3;
   static int UV_SIZE = 3;

   public HFRWavefrontObjectVBO(HFRWavefrontObject obj) {
      this.load(obj);
   }

   public void load(HFRWavefrontObject obj) {
      for (S_GroupObject g : obj.groupObjects) {
         HFRWavefrontObjectVBO.VBOBufferData data = new HFRWavefrontObjectVBO.VBOBufferData();
         data.name = g.name;
         FloatBuffer vertexData = BufferUtils.createFloatBuffer(g.faces.size() * 3 * VERTEX_SIZE);
         FloatBuffer uvData = BufferUtils.createFloatBuffer(g.faces.size() * 3 * UV_SIZE);
         FloatBuffer normalData = BufferUtils.createFloatBuffer(g.faces.size() * 3 * VERTEX_SIZE);

         for (S_Face face : g.faces) {
            for (int i = 0; i < face.vertices.length; i++) {
               Vertex vert = face.vertices[i];
               TextureCoordinate tex = new TextureCoordinate(0.0F, 0.0F);
               Vertex normal = face.vertexNormals[i];
               if (face.textureCoordinates != null && face.textureCoordinates.length > 0) {
                  tex = face.textureCoordinates[i];
               }

               data.vertices++;
               vertexData.put(new float[]{vert.x, vert.y, vert.z});
               uvData.put(new float[]{tex.u, tex.v, tex.w});
               normalData.put(new float[]{normal.x, normal.y, normal.z});
            }
         }

         ((Buffer)vertexData).flip();
         ((Buffer)uvData).flip();
         ((Buffer)normalData).flip();
         data.vertexHandle = GL15.glGenBuffers();
         GL15.glBindBuffer(34962, data.vertexHandle);
         GL15.glBufferData(34962, vertexData, 35044);
         GL15.glBindBuffer(34962, 0);
         data.uvHandle = GL15.glGenBuffers();
         GL15.glBindBuffer(34962, data.uvHandle);
         GL15.glBufferData(34962, uvData, 35044);
         GL15.glBindBuffer(34962, 0);
         data.normalHandle = GL15.glGenBuffers();
         GL15.glBindBuffer(34962, data.normalHandle);
         GL15.glBufferData(34962, normalData, 35044);
         GL15.glBindBuffer(34962, 0);
         this.groups.add(data);
      }
   }

   public void destroy() {
      for (HFRWavefrontObjectVBO.VBOBufferData data : this.groups) {
         GL15.glDeleteBuffers(data.vertexHandle);
         GL15.glDeleteBuffers(data.uvHandle);
         GL15.glDeleteBuffers(data.normalHandle);
      }

      this.groups.clear();
   }

   public String getType() {
      return "obj_vbo";
   }

   private void renderVBO(HFRWavefrontObjectVBO.VBOBufferData data) {
      GL15.glBindBuffer(34962, data.vertexHandle);
      GL11.glVertexPointer(VERTEX_SIZE, 5126, 0, 0L);
      GL15.glBindBuffer(34962, data.uvHandle);
      GL11.glTexCoordPointer(UV_SIZE, 5126, 0, 0L);
      GL15.glBindBuffer(34962, data.normalHandle);
      GL11.glNormalPointer(5126, 0, 0L);
      GL11.glEnableClientState(32884);
      GL11.glEnableClientState(32888);
      GL11.glEnableClientState(32885);
      GL11.glDrawArrays(4, 0, data.vertices);
      GL11.glDisableClientState(32884);
      GL11.glDisableClientState(32888);
      GL11.glDisableClientState(32885);
      GL15.glBindBuffer(34962, 0);
   }

   public void renderAll() {
      for (HFRWavefrontObjectVBO.VBOBufferData data : this.groups) {
         this.renderVBO(data);
      }
   }

   public void renderOnly(String... groupNames) {
      for (HFRWavefrontObjectVBO.VBOBufferData data : this.groups) {
         for (String name : groupNames) {
            if (data.name.equalsIgnoreCase(name)) {
               this.renderVBO(data);
            }
         }
      }
   }

   public void renderPart(String partName) {
      for (HFRWavefrontObjectVBO.VBOBufferData data : this.groups) {
         if (data.name.equalsIgnoreCase(partName)) {
            this.renderVBO(data);
         }
      }
   }

   public void renderAllExcept(String... excludedGroupNames) {
      for (HFRWavefrontObjectVBO.VBOBufferData data : this.groups) {
         boolean skip = false;

         for (String name : excludedGroupNames) {
            if (data.name.equalsIgnoreCase(name)) {
               skip = true;
               break;
            }
         }

         if (!skip) {
            this.renderVBO(data);
         }
      }
   }

   @Override
   public List<String> getPartNames() {
      List<String> names = new ArrayList<>();

      for (HFRWavefrontObjectVBO.VBOBufferData data : this.groups) {
         names.add(data.name);
      }

      return names;
   }

   class VBOBufferData {
      String name;
      int vertices = 0;
      int vertexHandle;
      int uvHandle;
      int normalHandle;
   }
}
