package com.hbm.items.tool;

import com.hbm.main.MainRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.renderer.texture.TextureCompass;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class ItemColtanCompass extends Item {
   public int lastX = 0;
   public int lastZ = 0;
   public long lease = 0L;

   @SideOnly(Side.CLIENT)
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      list.add("Points towards the coltan deposit.");
      list.add("The deposit is a large area where coltan ore spawns like standard ore,");
      list.add("it's not one large blob of ore on that exact location.");
   }

   public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean inhand) {
      if (world.isRemote) {
         if (stack.hasTagCompound()) {
            this.lastX = stack.stackTagCompound.getInteger("colX");
            this.lastZ = stack.stackTagCompound.getInteger("colZ");
            this.lease = System.currentTimeMillis() + 1000L;
            Vec3 vec = Vec3.createVectorHelper(entity.posX - this.lastX, 0.0, entity.posZ - this.lastZ);
            MainRegistry.proxy.displayTooltip((int)vec.lengthVector() + "m", 2);
         }

         if (this.lease < System.currentTimeMillis()) {
            this.lastX = 0;
            this.lastZ = 0;
         }
      } else if (!stack.hasTagCompound()) {
         stack.stackTagCompound = new NBTTagCompound();
         Random colRand = new Random(world.getSeed() + 5L);
         int colX = (int)(colRand.nextGaussian() * 1500.0);
         int colZ = (int)(colRand.nextGaussian() * 1500.0);
         stack.stackTagCompound.setInteger("colX", colX);
         stack.stackTagCompound.setInteger("colZ", colZ);
      }
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister register) {
      if (register instanceof TextureMap) {
         TextureMap map = (TextureMap)register;
         ItemColtanCompass.TextureColtass cumpiss = new ItemColtanCompass.TextureColtass(this.getIconString());
         map.setTextureEntry(this.getIconString(), cumpiss);
         this.itemIcon = cumpiss;
      } else {
         this.itemIcon = register.registerIcon(this.getIconString());
      }
   }

   @SideOnly(Side.CLIENT)
   public class TextureColtass extends TextureCompass {
      public TextureColtass(String texture) {
         super(texture);
      }

      public void updateAnimation() {
         Minecraft minecraft = Minecraft.getMinecraft();
         if (minecraft.theWorld == null || minecraft.thePlayer == null || ItemColtanCompass.this.lastX == 0 && ItemColtanCompass.this.lastZ == 0) {
            this.updateCompass((World)null, 0.0, 0.0, 0.0, true, false);
         } else {
            this.updateCompass(minecraft.theWorld, minecraft.thePlayer.posX, minecraft.thePlayer.posZ, minecraft.thePlayer.rotationYaw, false, false);
         }
      }

      public void updateCompass(World world, double x, double z, double yaw, boolean ignoreDestination, boolean instantSnap) {
         if (!this.framesTextureData.isEmpty()) {
            double angle = 0.0;
            if (world != null && !ignoreDestination && world.provider.isSurfaceWorld() && ItemColtanCompass.this.lease > System.currentTimeMillis()) {
               double d4 = ItemColtanCompass.this.lastX - x;
               double d5 = ItemColtanCompass.this.lastZ - z;
               yaw %= 360.0;
               angle = -((yaw - 90.0) * Math.PI / 180.0 - Math.atan2(d5, d4));
            } else {
               angle = Math.random() * Math.PI * 2.0;
            }

            if (instantSnap) {
               this.currentAngle = angle;
            } else {
               double d6 = angle - this.currentAngle;

               while (d6 < -Math.PI) {
                  d6 += Math.PI * 2;
               }

               while (d6 >= Math.PI) {
                  d6 -= Math.PI * 2;
               }

               if (d6 < -1.0) {
                  d6 = -1.0;
               }

               if (d6 > 1.0) {
                  d6 = 1.0;
               }

               this.angleDelta += d6 * 0.1;
               this.angleDelta *= 0.8;
               this.currentAngle = this.currentAngle + this.angleDelta;
            }

            int i = (int)((this.currentAngle / (Math.PI * 2) + 1.0) * this.framesTextureData.size()) % this.framesTextureData.size();

            while (i < 0) {
               i = (i + this.framesTextureData.size()) % this.framesTextureData.size();
            }

            if (i != this.frameCounter) {
               this.frameCounter = i;
               TextureUtil.uploadTextureMipmap(
                  (int[][])this.framesTextureData.get(this.frameCounter), this.width, this.height, this.originX, this.originY, false, false
               );
            }
         }
      }
   }
}
