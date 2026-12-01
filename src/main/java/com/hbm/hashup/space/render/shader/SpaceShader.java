// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/shader/Shader.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.shader;

import com.hbm.main.MainRegistry;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResource;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

public class SpaceShader {
   private boolean hasLoaded = false;
   private int shaderProgram;
   private int vertexShader;
   private int fragmentShader;
   private int previousProgram;
   private HashMap<String, Integer> uniforms = new HashMap<>();

   public SpaceShader(ResourceLocation fragment) {
      this(new ResourceLocation("hbmhashup", "shaders/default.vert"), fragment);
   }

   public SpaceShader(ResourceLocation vertex, ResourceLocation fragment) {
      try {
         this.vertexShader = this.loadShader(vertex, 35633);
         this.fragmentShader = this.loadShader(fragment, 35632);
         this.shaderProgram = GL20.glCreateProgram();
         GL20.glAttachShader(this.shaderProgram, this.vertexShader);
         GL20.glAttachShader(this.shaderProgram, this.fragmentShader);
         GL20.glLinkProgram(this.shaderProgram);
         if (GL20.glGetProgrami(this.shaderProgram, 35714) == 0) {
            throw new RuntimeException("Failed to link shader program: " + GL20.glGetProgramInfoLog(this.shaderProgram, 1024));
         }

         this.hasLoaded = true;
      } catch (RuntimeException var4) {
         MainRegistry.logger.error("Shaders failed to load, falling back to default pipeline");
         MainRegistry.logger.catching(var4);
         this.hasLoaded = false;
      }
   }

   private int loadShader(ResourceLocation location, int type) {
      int shader = GL20.glCreateShader(type);
      GL20.glShaderSource(shader, this.loadResource(location));
      GL20.glCompileShader(shader);
      if (GL20.glGetShaderi(shader, 35713) == 0) {
         throw new RuntimeException("Failed to compile shader: " + GL20.glGetShaderInfoLog(shader, 1024));
      } else {
         return shader;
      }
   }

   private String loadResource(ResourceLocation location) {
      try {
         IResource res = Minecraft.getMinecraft().getResourceManager().getResource(location);
         return this.loadResource(res.getInputStream());
      } catch (IOException var3) {
         throw new RuntimeException("IO Exception reading model format", var3);
      }
   }

   private String loadResource(InputStream in) {
      try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
         return reader.lines().collect(Collectors.joining("\n"));
      } catch (Exception var16) {
         throw new RuntimeException("Error reading shader file", var16);
      }
   }

   public void use() {
      if (this.hasLoaded) {
         this.previousProgram = GL11.glGetInteger(35725);
         GL20.glUseProgram(this.shaderProgram);
      }
   }

   public void stop() {
      if (this.hasLoaded) {
         GL20.glUseProgram(this.previousProgram);
      }
   }

   public void cleanup() {
      GL20.glDetachShader(this.shaderProgram, this.vertexShader);
      GL20.glDetachShader(this.shaderProgram, this.fragmentShader);
      GL20.glDeleteShader(this.vertexShader);
      GL20.glDeleteShader(this.fragmentShader);
      GL20.glDeleteProgram(this.shaderProgram);
   }

   public int getUniformLocation(String name) {
      return !this.hasLoaded ? 0 : this.uniforms.computeIfAbsent(name, n -> GL20.glGetUniformLocation(this.shaderProgram, n));
   }

   public void setUniform1f(String name, float value) {
      if (this.hasLoaded) {
         int location = this.uniforms.computeIfAbsent(name, n -> GL20.glGetUniformLocation(this.shaderProgram, n));
         GL20.glUniform1f(location, value);
      }
   }

   public void setUniform1f(int location, float value) {
      if (this.hasLoaded) {
         GL20.glUniform1f(location, value);
      }
   }

   public void setUniform1i(String name, int value) {
      if (this.hasLoaded) {
         int location = this.uniforms.computeIfAbsent(name, n -> GL20.glGetUniformLocation(this.shaderProgram, n));
         GL20.glUniform1i(location, value);
      }
   }

   public void setUniform1i(int location, int value) {
      if (this.hasLoaded) {
         GL20.glUniform1i(location, value);
      }
   }
}
