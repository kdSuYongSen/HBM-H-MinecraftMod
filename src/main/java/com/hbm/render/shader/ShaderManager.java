package com.hbm.render.shader;

import com.hbm.main.MainRegistry;
import java.io.IOException;
import java.io.InputStream;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL20;

public class ShaderManager {
   public static boolean enableShaders = true;
   public static final Uniform LIGHTMAP = shader -> GL20.glUniform1i(GL20.glGetUniformLocation(shader, "lightmap"), 1);

   public static Shader loadShader(ResourceLocation file) {
      if (!enableShaders) {
         return new Shader(0);
      } else {
         int vertexShader = 0;
         int fragmentShader = 0;

         try {
            int program = GL20.glCreateProgram();
            vertexShader = GL20.glCreateShader(35633);
            GL20.glShaderSource(vertexShader, readFileToBuf(new ResourceLocation(file.getResourceDomain(), file.getResourcePath() + ".vert")));
            GL20.glCompileShader(vertexShader);
            if (GL20.glGetShaderi(vertexShader, 35713) == 0) {
               MainRegistry.logger.error(GL20.glGetShaderInfoLog(vertexShader, 35716));
               throw new RuntimeException("Error creating vertex shader: " + file);
            } else {
               fragmentShader = GL20.glCreateShader(35632);
               GL20.glShaderSource(fragmentShader, readFileToBuf(new ResourceLocation(file.getResourceDomain(), file.getResourcePath() + ".frag")));
               GL20.glCompileShader(fragmentShader);
               if (GL20.glGetShaderi(fragmentShader, 35713) == 0) {
                  MainRegistry.logger.error(GL20.glGetShaderInfoLog(fragmentShader, 35716));
                  throw new RuntimeException("Error creating fragment shader: " + file);
               } else {
                  GL20.glAttachShader(program, vertexShader);
                  GL20.glAttachShader(program, fragmentShader);
                  GL20.glLinkProgram(program);
                  if (GL20.glGetProgrami(program, 35714) == 0) {
                     MainRegistry.logger.error(GL20.glGetProgramInfoLog(program, 35716));
                     throw new RuntimeException("Error creating fragment shader: " + file);
                  } else {
                     GL20.glDeleteShader(vertexShader);
                     GL20.glDeleteShader(fragmentShader);
                     return new Shader(program);
                  }
               }
            }
         } catch (Exception var4) {
            GL20.glDeleteShader(vertexShader);
            GL20.glDeleteShader(fragmentShader);
            var4.printStackTrace();
            return new Shader(0);
         }
      }
   }

   private static ByteBuffer readFileToBuf(ResourceLocation file) throws IOException {
      InputStream in = Minecraft.getMinecraft().getResourceManager().getResource(file).getInputStream();
      byte[] bytes = IOUtils.toByteArray(in);
      IOUtils.closeQuietly(in);
      ByteBuffer buf = BufferUtils.createByteBuffer(bytes.length);
      buf.put(bytes);
      ((Buffer)buf).rewind();
      return buf;
   }
}
