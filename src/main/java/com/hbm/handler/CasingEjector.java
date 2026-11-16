package com.hbm.handler;

import com.hbm.particle.ParticleSpentCasing;
import com.hbm.particle.SpentCasing;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.HashMap;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector3f;
import org.lwjgl.util.vector.Vector4f;

public class CasingEjector implements Cloneable {
   public static HashMap<Integer, CasingEjector> mappings = new HashMap<>();
   public static final Random rand = new Random();
   private int id;
   private static int nextId = 0;
   private Vec3 posOffset = Vec3.createVectorHelper(0.0, 0.0, 0.0);
   private Vec3 initialMotion = Vec3.createVectorHelper(0.0, 0.0, 0.0);
   @Deprecated
   private int casingAmount = 1;
   @Deprecated
   private boolean afterReload = false;
   @Deprecated
   private int delay = 0;
   private float randomYaw = 0.0F;
   private float randomPitch = 0.0F;

   public CasingEjector() {
      this.id = nextId++;
      mappings.put(this.id, this);
   }

   public CasingEjector setOffset(double x, double y, double z) {
      return this.setOffset(Vec3.createVectorHelper(x, y, z));
   }

   public CasingEjector setOffset(Vec3 vec) {
      this.posOffset = vec;
      return this;
   }

   public CasingEjector setMotion(double x, double y, double z) {
      return this.setMotion(Vec3.createVectorHelper(x, y, z));
   }

   public CasingEjector setMotion(Vec3 vec) {
      this.initialMotion = vec;
      return this;
   }

   @Deprecated
   public CasingEjector setAmount(int am) {
      this.casingAmount = am;
      return this;
   }

   @Deprecated
   public CasingEjector setAfterReload() {
      this.afterReload = true;
      return this;
   }

   @Deprecated
   public CasingEjector setDelay(int delay) {
      this.delay = delay;
      return this;
   }

   public CasingEjector setAngleRange(float yaw, float pitch) {
      this.randomYaw = yaw;
      this.randomPitch = pitch;
      return this;
   }

   public int getId() {
      return this.id;
   }

   public Vec3 getOffset() {
      return this.posOffset;
   }

   public Vec3 getMotion() {
      return this.initialMotion;
   }

   public int getAmount() {
      return this.casingAmount;
   }

   public boolean getAfterReload() {
      return this.afterReload;
   }

   public int getDelay() {
      return this.delay;
   }

   public float getYawFactor() {
      return this.randomYaw;
   }

   public float getPitchFactor() {
      return this.randomPitch;
   }

   @SideOnly(Side.CLIENT)
   public void spawnCasing(
      TextureManager textureManager, SpentCasing config, World world, double x, double y, double z, float pitch, float yaw, boolean crouched
   ) {
      Vec3 rotatedMotionVec = rotateVector(
         this.getMotion(),
         pitch + (float)rand.nextGaussian() * this.getPitchFactor(),
         yaw + (float)rand.nextGaussian() * this.getPitchFactor(),
         this.getPitchFactor(),
         this.getPitchFactor()
      );
      ParticleSpentCasing casing = new ParticleSpentCasing(
         textureManager,
         world,
         x,
         y,
         z,
         rotatedMotionVec.xCoord,
         rotatedMotionVec.yCoord,
         rotatedMotionVec.zCoord,
         (float)(world.rand.nextGaussian() * 5.0),
         (float)(world.rand.nextGaussian() * 10.0),
         config,
         false,
         0,
         0.0,
         0
      );
      offsetCasing(casing, this.getOffset(), pitch, yaw, crouched);
      casing.rotationPitch = (float)Math.toDegrees(pitch);
      casing.rotationYaw = (float)Math.toDegrees(yaw);
      Minecraft.getMinecraft().effectRenderer.addEffect(casing);
   }

   @SideOnly(Side.CLIENT)
   private static void offsetCasing(ParticleSpentCasing casing, Vec3 offset, float pitch, float yaw, boolean crouched) {
      float oX = (float)(crouched ? 0.0 : offset.xCoord);
      Matrix4f pitchMatrix = new Matrix4f();
      Matrix4f yawMatrix = new Matrix4f();
      pitchMatrix.rotate(pitch, new Vector3f(1.0F, 0.0F, 0.0F));
      yawMatrix.rotate(-yaw, new Vector3f(0.0F, 1.0F, 0.0F));
      Matrix4f rotMatrix = Matrix4f.mul(yawMatrix, pitchMatrix, null);
      Vector4f offsetVector = new Vector4f(oX, (float)offset.yCoord, (float)offset.zCoord, 1.0F);
      Matrix4f.transform(rotMatrix, offsetVector, offsetVector);
      Vector3f result = new Vector3f();
      result.set(offsetVector.x, offsetVector.y, offsetVector.z);
      casing.setPosition(casing.posX + result.x, casing.posY + result.y, casing.posZ + result.z);
   }

   private static Vec3 rotateVector(Vec3 vector, float pitch, float yaw, float pitchFactor, float yawFactor) {
      Matrix4f pitchMatrix = new Matrix4f();
      Matrix4f yawMatrix = new Matrix4f();
      pitchMatrix.setIdentity();
      pitchMatrix.rotate(pitch, new Vector3f(1.0F, 0.0F, 0.0F));
      yawMatrix.setIdentity();
      yawMatrix.rotate(-yaw, new Vector3f(0.0F, 1.0F, 0.0F));
      Vector4f vector4f = new Vector4f(
         (float)(vector.xCoord + rand.nextGaussian() * yawFactor),
         (float)(vector.yCoord + rand.nextGaussian() * pitchFactor),
         (float)(vector.zCoord + rand.nextGaussian() * yawFactor),
         1.0F
      );
      Matrix4f.transform(pitchMatrix, vector4f, vector4f);
      Matrix4f.transform(yawMatrix, vector4f, vector4f);
      return Vec3.createVectorHelper(vector4f.x, vector4f.y, vector4f.z);
   }

   public static CasingEjector fromId(int id) {
      return mappings.get(id);
   }

   public CasingEjector clone() {
      try {
         return (CasingEjector)super.clone();
      } catch (CloneNotSupportedException var2) {
         return new CasingEjector();
      }
   }
}
