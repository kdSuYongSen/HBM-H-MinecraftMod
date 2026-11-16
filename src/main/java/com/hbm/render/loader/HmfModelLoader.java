package com.hbm.render.loader;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.IModelCustom;
import net.minecraftforge.client.model.IModelCustomLoader;
import net.minecraftforge.client.model.ModelFormatException;

@Deprecated
public class HmfModelLoader implements IModelCustomLoader {
   private static final String[] types = new String[]{"hmf"};

   public String getType() {
      return "HMF model";
   }

   public String[] getSuffixes() {
      return types;
   }

   public IModelCustom loadInstance(ResourceLocation resource) throws ModelFormatException {
      return new HbmModelObject(resource);
   }
}
