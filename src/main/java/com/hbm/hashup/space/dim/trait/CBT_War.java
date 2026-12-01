// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/trait/CBT_War.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.trait;

import com.hbm.hashup.space.dim.CelestialBody;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;

public class CBT_War extends CelestialBodyTrait {
   public int health;
   public int shield;
   public List<CBT_War.Projectile> projectiles;

   public CBT_War() {
      this.health = 100;
      this.shield = 0;
      this.projectiles = new ArrayList<>();
   }

   public CBT_War(int health, int shield) {
      this.health = health;
      this.shield = shield;
      this.projectiles = new ArrayList<>();
   }

   public void launchProjectile(CBT_War.Projectile proj) {
      this.projectiles.add(proj);
   }

   public void launchProjectile(float traveltime, int size, int damage, float x, double y, double z, CBT_War.ProjectileType type, int target) {
      CBT_War.Projectile projectile = new CBT_War.Projectile(traveltime, size, damage, x, y, z, type, target);
      this.projectiles.add(projectile);
   }

   public void split(int amount, CBT_War.Projectile projectile, CBT_War.ProjectileType type) {
      if (projectile.getTravel() <= 0.0F) {
         for (int j = 0; j < amount; j++) {
            Random rand = new Random();
            float randX = rand.nextFloat() * 160.0F - 80.0F;
            float randY = rand.nextFloat() * 90.0F - 80.0F;
            this.launchProjectile(
               Math.abs(20 + j * 10),
               projectile.getSize(),
               projectile.getDamage(),
               (float)projectile.getTranslateX(),
               projectile.getTranslateY() - randY * j,
               projectile.getTranslateZ() + randX * j,
               type,
               projectile.getTarget()
            );
            projectile.GUIangle = projectile.GUIangle;
         }

         this.destroyProjectile(projectile);
      }
   }

   @Override
   public void update(boolean isremote, CelestialBody body) {
      if (!isremote && this != null) {
         for (int i = 0; i < this.getProjectiles().size(); i++) {
            CBT_War.Projectile projectile = this.getProjectiles().get(i);
            projectile.update();
            if (projectile.getTravel() <= 0.0F) {
               projectile.impact();
            }

            if (projectile.getAnimtime() >= 100) {
               this.destroyProjectile(projectile);
               World targetWorld = MinecraftServer.getServer().worldServerForDimension(projectile.getTarget());
               i--;
               if (this.health > 0) {
                  CelestialBody.damage(projectile.getDamage(), targetWorld);
               } else if (this.health <= 0) {
                  CelestialBody target = CelestialBody.getPlanet(targetWorld);
                  target.modifyTraits(new CBT_Destroyed());
                  this.health = 0;
               }
            }

            if (projectile.getType() == CBT_War.ProjectileType.SPLITSHOT && projectile.getTravel() <= 0.0F) {
               this.split(4, projectile, CBT_War.ProjectileType.SMALL);
               this.destroyProjectile(projectile);
               i--;
            }
         }
      }
   }

   public void destroyProjectile(CBT_War.Projectile proj) {
      this.projectiles.remove(proj);
   }

   public List<CBT_War.Projectile> getProjectiles() {
      return this.projectiles;
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      nbt.setInteger("health", this.health);
      nbt.setInteger("shield", this.shield);
      NBTTagCompound projectilesTag = new NBTTagCompound();

      for (int i = 0; i < this.projectiles.size(); i++) {
         NBTTagCompound projTag = new NBTTagCompound();
         this.projectiles.get(i).writeToNBT(projTag);
         projectilesTag.setTag("projectile" + i, projTag);
      }

      nbt.setTag("projectiles", projectilesTag);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      this.shield = nbt.getInteger("shield");
      this.health = nbt.getInteger("health");
      NBTTagCompound projectilesTag = nbt.getCompoundTag("projectiles");
      this.projectiles = new ArrayList<>();

      for (int i = 0; projectilesTag.hasKey("projectile" + i); i++) {
         NBTTagCompound projTag = projectilesTag.getCompoundTag("projectile" + i);
         CBT_War.Projectile projectile = new CBT_War.Projectile();
         projectile.readFromNBT(projTag);
         this.projectiles.add(projectile);
      }
   }

   @Override
   public void writeToBytes(ByteBuf buf) {
      buf.writeInt(this.health);
      buf.writeInt(this.shield);
      buf.writeInt(this.projectiles.size());

      for (CBT_War.Projectile projectile : this.projectiles) {
         projectile.writeToBytes(buf);
      }
   }

   @Override
   public void readFromBytes(ByteBuf buf) {
      this.shield = buf.readInt();
      this.health = buf.readInt();
      int numProjectiles = buf.readInt();
      this.projectiles = new ArrayList<>(numProjectiles);

      for (int i = 0; i < numProjectiles; i++) {
         CBT_War.Projectile projectile = new CBT_War.Projectile();
         projectile.readFromBytes(buf);
         this.projectiles.add(projectile);
      }
   }

   public static class Projectile {
      private float traveltime;
      private int size;
      private int damage;
      private int animtime;
      private float flashtime;
      private double translateX;
      private double translateY;
      private double translateZ;
      private CBT_War.ProjectileType type;
      public int GUIangle;
      private int target;

      public Projectile() {
         this.animtime = 0;
         this.flashtime = 0.0F;
         this.type = CBT_War.ProjectileType.MEDIUM;
      }

      public Projectile(float traveltime, int size, int damage, double posX, double posY, double posZ, CBT_War.ProjectileType type, int target) {
         this.traveltime = traveltime;
         this.size = size;
         this.damage = damage;
         this.animtime = 0;
         this.flashtime = 0.0F;
         this.translateX = posX;
         this.translateY = posY;
         this.translateZ = posZ;
         this.type = type;
         this.target = target;
      }

      public void writeToNBT(NBTTagCompound nbt) {
         nbt.setInteger("damage", this.damage);
         nbt.setFloat("traveltime", this.traveltime);
         nbt.setInteger("size", this.size);
         nbt.setDouble("translateX", this.translateX);
         nbt.setDouble("translateY", this.translateY);
         nbt.setDouble("translateZ", this.translateZ);
         nbt.setInteger("animtime", this.animtime);
         nbt.setString("type", this.type.name());
         nbt.setInteger("target", this.target);
      }

      public void readFromNBT(NBTTagCompound nbt) {
         this.damage = nbt.getInteger("damage");
         this.traveltime = nbt.getFloat("traveltime");
         this.size = nbt.getInteger("size");
         this.translateX = nbt.getDouble("translateX");
         this.translateY = nbt.getDouble("translateY");
         this.translateZ = nbt.getDouble("translateZ");
         this.animtime = nbt.getInteger("animtime");
         this.type = CBT_War.ProjectileType.valueOf(nbt.getString("type"));
         this.target = nbt.getInteger("target");
      }

      public void writeToBytes(ByteBuf buf) {
         buf.writeInt(this.damage);
         buf.writeFloat(this.traveltime);
         buf.writeInt(this.size);
         buf.writeDouble(this.translateX);
         buf.writeDouble(this.translateY);
         buf.writeDouble(this.translateZ);
         buf.writeInt(this.animtime);
         buf.writeByte(this.type.ordinal());
         buf.writeInt(this.GUIangle);
         buf.writeInt(this.target);
      }

      public void readFromBytes(ByteBuf buf) {
         this.damage = buf.readInt();
         this.traveltime = buf.readFloat();
         this.size = buf.readInt();
         this.translateX = buf.readDouble();
         this.translateY = buf.readDouble();
         this.translateZ = buf.readDouble();
         this.animtime = buf.readInt();
         this.type = CBT_War.ProjectileType.values()[buf.readByte()];
         this.GUIangle = buf.readInt();
         this.target = buf.readInt();
      }

      public CBT_War.ProjectileType getType() {
         return this.type;
      }

      public void setType(CBT_War.ProjectileType type) {
         this.type = type;
      }

      public float getFlashtime() {
         return this.flashtime;
      }

      public void update() {
         if (this.traveltime > 0.0F) {
            this.traveltime--;
         } else {
            this.traveltime = 0.0F;
            if (this.getType() != CBT_War.ProjectileType.SPLITSHOT) {
               this.animtime = Math.min(100, this.animtime + 1);
            }
         }
      }

      public void impact() {
         this.flashtime += 0.6F;
         this.flashtime = Math.min(100.0F, this.flashtime + 0.1F * (100.0F - this.flashtime) * 0.15F);
         if (this.flashtime >= 100.0F) {
            this.flashtime = 100.0F;
         }

         if (this.animtime == 0) {
            this.flashtime = 0.0F;
         }
      }

      public int getSize() {
         return this.size;
      }

      public void setSize(int size) {
         this.size = size;
      }

      public int getDamage() {
         return this.damage;
      }

      public float getTravel() {
         return this.traveltime;
      }

      public void setTravel(float travel) {
         this.traveltime = travel;
      }

      public void setDamage(int damage) {
         this.damage = damage;
      }

      public int getAnimtime() {
         return this.animtime;
      }

      public void setAnimtime(int animtime) {
         this.animtime = animtime;
      }

      public void setFlashtime(float flashtime) {
         this.flashtime = flashtime;
      }

      public double getTranslateX() {
         return this.translateX;
      }

      public int getTarget() {
         return this.target;
      }

      public double getTranslateY() {
         return this.translateY;
      }

      public double getTranslateZ() {
         return this.translateZ;
      }
   }

   public static enum ProjectileType {
      SMALL,
      MEDIUM,
      HUGE,
      INCENDIARY,
      NUCLEAR,
      SPLITSHOT;
   }
}
