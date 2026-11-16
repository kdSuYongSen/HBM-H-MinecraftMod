package com.hbm.render.model;

import com.hbm.util.ArmorUtil;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.opengl.GL11;

public class ModelM65 extends ModelBiped {
   public ModelRenderer mask;
   public ModelRenderer filter;

   public ModelM65() {
      this.textureWidth = 32;
      this.textureHeight = 32;
      float yOffset = 0.5F;
      this.mask = new ModelRenderer(this, 0, 0);
      this.filter = new ModelRenderer(this, 0, 0);
      ModelRenderer maskHead = new ModelRenderer(this, 0, 0);
      maskHead.addBox(0.0F, 0.0F, 0.0F, 8, 8, 8);
      maskHead.setRotationPoint(-4.0F, -8.0F + yOffset, -4.0F);
      maskHead.setTextureSize(32, 32);
      maskHead.mirror = true;
      setRotation(maskHead, 0.0F, 0.0F, 0.0F);
      convertToChild(this.mask, maskHead);
      ModelRenderer nose = new ModelRenderer(this, 0, 16);
      nose.addBox(0.0F, 0.0F, 0.0F, 3, 3, 1);
      nose.setRotationPoint(-1.5F, -3.5F + yOffset, -5.0F);
      nose.setTextureSize(32, 32);
      nose.mirror = true;
      setRotation(nose, 0.0F, 0.0F, 0.0F);
      convertToChild(this.mask, nose);
      ModelRenderer outlet = new ModelRenderer(this, 0, 20);
      outlet.addBox(0.0F, -2.0F, 0.0F, 2, 2, 1);
      outlet.setRotationPoint(-1.0F, -3.5F + yOffset, -5.0F);
      outlet.setTextureSize(32, 32);
      outlet.mirror = true;
      setRotation(outlet, -0.4799655F, 0.0F, 0.0F);
      convertToChild(this.mask, outlet);
      ModelRenderer noseSlope = new ModelRenderer(this, 8, 16);
      noseSlope.addBox(0.0F, 0.0F, -2.0F, 3, 2, 2);
      noseSlope.setRotationPoint(-1.5F, -2.0F + yOffset, -4.0F);
      noseSlope.setTextureSize(32, 32);
      noseSlope.mirror = true;
      setRotation(noseSlope, 0.6108652F, 0.0F, 0.0F);
      convertToChild(this.mask, noseSlope);
      ModelRenderer eye1 = new ModelRenderer(this, 0, 23);
      eye1.addBox(0.0F, 0.0F, 0.0F, 3, 3, 0);
      eye1.setRotationPoint(-3.5F, -6.0F + yOffset, -4.2F);
      eye1.setTextureSize(32, 32);
      eye1.mirror = true;
      setRotation(eye1, 0.0F, 0.0F, 0.0F);
      convertToChild(this.mask, eye1);
      ModelRenderer eye2 = new ModelRenderer(this, 0, 26);
      eye2.addBox(0.0F, 0.0F, 0.0F, 3, 3, 0);
      eye2.setRotationPoint(0.5F, -6.0F + yOffset, -4.2F);
      eye2.setTextureSize(32, 32);
      eye2.mirror = true;
      setRotation(eye2, 0.0F, 0.0F, 0.0F);
      convertToChild(this.mask, eye2);
      ModelRenderer iForgot = new ModelRenderer(this, 6, 20);
      iForgot.addBox(0.0F, 0.0F, 0.0F, 2, 2, 1);
      iForgot.setRotationPoint(-1.0F, -3.2F + yOffset, -6.0F);
      iForgot.setTextureSize(32, 32);
      iForgot.mirror = true;
      setRotation(iForgot, 0.0F, 0.0F, 0.0F);
      convertToChild(this.mask, iForgot);
      ModelRenderer filterConnector = new ModelRenderer(this, 6, 23);
      filterConnector.addBox(0.0F, 0.0F, -3.0F, 2, 2, 1);
      filterConnector.setRotationPoint(-1.0F, -2.0F + yOffset, -4.0F);
      filterConnector.setTextureSize(32, 32);
      filterConnector.mirror = true;
      setRotation(filterConnector, 0.6108652F, 0.0F, 0.0F);
      convertToChild(this.filter, filterConnector);
      ModelRenderer filter1 = new ModelRenderer(this, 18, 21);
      filter1.addBox(0.0F, -1.0F, -5.0F, 3, 4, 2);
      filter1.setRotationPoint(-1.5F, -2.0F + yOffset, -4.0F);
      filter1.setTextureSize(32, 32);
      filter1.mirror = true;
      setRotation(filter1, 0.6108652F, 0.0F, 0.0F);
      convertToChild(this.filter, filter1);
      ModelRenderer filter2 = new ModelRenderer(this, 18, 16);
      filter2.addBox(0.0F, -0.5F, -5.0F, 4, 3, 2);
      filter2.setRotationPoint(-2.0F, -2.0F + yOffset, -4.0F);
      filter2.setTextureSize(32, 32);
      filter2.mirror = true;
      setRotation(filter2, 0.6108652F, 0.0F, 0.0F);
      convertToChild(this.filter, filter2);
   }

   public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entity) {
      if (entity instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)entity;
         this.isSneak = player.isSneaking();
      }

      super.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor, entity);
      this.mask.rotationPointX = this.bipedHead.rotationPointX;
      this.mask.rotationPointY = this.bipedHead.rotationPointY;
      this.mask.rotateAngleY = this.bipedHead.rotateAngleY;
      this.mask.rotateAngleX = this.bipedHead.rotateAngleX;
      this.filter.rotationPointX = this.bipedHead.rotationPointX;
      this.filter.rotationPointY = this.bipedHead.rotationPointY;
      this.filter.rotateAngleY = this.bipedHead.rotateAngleY;
      this.filter.rotateAngleX = this.bipedHead.rotateAngleX;
   }

   public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor) {
      this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor, entity);
      GL11.glPushMatrix();
      if (this.isChild) {
         float f6 = 2.0F;
         GL11.glScalef(1.5F / f6, 1.5F / f6, 1.5F / f6);
         GL11.glTranslatef(0.0F, 16.0F * scaleFactor, 0.0F);
         double d = 1.125;
         GL11.glScaled(d, d, d);
      } else {
         double d = 1.125;
         GL11.glScaled(d, d, d);
      }

      GL11.glScaled(1.01, 1.01, 1.01);
      this.mask.render(scaleFactor);
      if (!(entity instanceof EntityLivingBase)
         || ArmorUtil.getGasMaskFilterRecursively(((EntityLivingBase)entity).getEquipmentInSlot(4), (EntityLivingBase)entity) != null) {
         this.filter.render(scaleFactor);
      }

      GL11.glPopMatrix();
   }

   protected static void convertToChild(ModelRenderer parent, ModelRenderer child) {
      child.rotationPointX = child.rotationPointX - parent.rotationPointX;
      child.rotationPointY = child.rotationPointY - parent.rotationPointY;
      child.rotationPointZ = child.rotationPointZ - parent.rotationPointZ;
      child.rotateAngleX = child.rotateAngleX - parent.rotateAngleX;
      child.rotateAngleY = child.rotateAngleY - parent.rotateAngleY;
      child.rotateAngleZ = child.rotateAngleZ - parent.rotateAngleZ;
      parent.addChild(child);
   }

   private static void setRotation(ModelRenderer model, float x, float y, float z) {
      model.rotateAngleX = x;
      model.rotateAngleY = y;
      model.rotateAngleZ = z;
   }
}
