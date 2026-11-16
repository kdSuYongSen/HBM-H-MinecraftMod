package com.hbm.render.icon;

import com.hbm.main.MainRegistry;
import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.List;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.data.AnimationMetadataSection;
import net.minecraft.client.resources.data.TextureMetadataSection;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

@SideOnly(Side.CLIENT)
public class TextureAtlasSpriteMutatable extends TextureAtlasSprite {
   private RGBMutator mutator;
   public String basePath = "textures/items";
   private int mipmap = 0;
   private int anisotropic = 0;

   public TextureAtlasSpriteMutatable(String iconName, RGBMutator mutator) {
      super(iconName);
      this.mutator = mutator;
   }

   public TextureAtlasSpriteMutatable setBlockAtlas() {
      this.mipmap = Minecraft.getMinecraft().gameSettings.mipmapLevels;
      this.anisotropic = Minecraft.getMinecraft().gameSettings.anisotropicFiltering;
      this.basePath = "textures/blocks";
      return this;
   }

   public void loadSprite(BufferedImage[] frames, AnimationMetadataSection animMeta, boolean anisotropicFiltering) {
      if (this.mutator != null) {
         for (int i = 0; i < frames.length; i++) {
            BufferedImage frame = frames[i];
            if (frame != null) {
               this.mutator.mutate(frame, i, frames.length);
            }
         }
      }

      super.loadSprite(frames, animMeta, anisotropicFiltering);
   }

   public boolean hasCustomLoader(IResourceManager manager, ResourceLocation location) {
      return true;
   }

   public boolean load(IResourceManager man, ResourceLocation resourcelocation) {
      String pathName = resourcelocation.getResourcePath();
      String tunkatedPath = pathName.substring(0, pathName.indexOf(45));
      resourcelocation = new ResourceLocation(resourcelocation.getResourceDomain(), tunkatedPath);
      ResourceLocation resourcelocation1 = this.completeResourceLocation(resourcelocation, 0);

      try {
         IResource iresource = man.getResource(resourcelocation1);
         BufferedImage[] abufferedimage = new BufferedImage[1 + this.mipmap];
         abufferedimage[0] = ImageIO.read(iresource.getInputStream());
         TextureMetadataSection texturemetadatasection = (TextureMetadataSection)iresource.getMetadata("texture");
         if (texturemetadatasection != null) {
            List list = texturemetadatasection.getListMipmaps();
            if (!list.isEmpty()) {
               int k = abufferedimage[0].getWidth();
               int l = abufferedimage[0].getHeight();
               if (MathHelper.roundUpToPowerOfTwo(k) != k || MathHelper.roundUpToPowerOfTwo(l) != l) {
                  throw new RuntimeException("Unable to load extra miplevels, source-texture is not power of two");
               }
            }

            for (int l : (List<Integer>) list) {
               if (l > 0 && l < abufferedimage.length - 1 && abufferedimage[l] == null) {
                  ResourceLocation resourcelocation2 = this.completeResourceLocation(resourcelocation, l);

                  try {
                     abufferedimage[l] = ImageIO.read(man.getResource(resourcelocation2).getInputStream());
                  } catch (IOException var14) {
                     MainRegistry.logger.error("Unable to load miplevel {} from: {}", new Object[]{l, resourcelocation2, var14});
                  }
               }
            }
         }

         AnimationMetadataSection animationmetadatasection = (AnimationMetadataSection)iresource.getMetadata("animation");
         this.loadSprite(abufferedimage, animationmetadatasection, this.anisotropic > 1.0F);
         return false;
      } catch (RuntimeException var15) {
         FMLClientHandler.instance().trackBrokenTexture(resourcelocation1, var15.getMessage());
         return true;
      } catch (IOException var16) {
         FMLClientHandler.instance().trackMissingTexture(resourcelocation1);
         return true;
      }
   }

   private ResourceLocation completeResourceLocation(ResourceLocation loc, int mipmap) {
      return mipmap == 0
         ? new ResourceLocation(loc.getResourceDomain(), String.format("%s/%s%s", this.basePath, loc.getResourcePath(), ".png"))
         : new ResourceLocation(loc.getResourceDomain(), String.format("%s/mipmaps/%s.%d%s", this.basePath, loc.getResourcePath(), mipmap, ".png"));
   }
}
