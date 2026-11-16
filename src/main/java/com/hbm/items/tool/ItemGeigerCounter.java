package com.hbm.items.tool;

import com.hbm.extprop.HbmLivingProps;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.util.ContaminationUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class ItemGeigerCounter extends Item {
   Random rand = new Random();

   public void onUpdate(ItemStack stack, World world, Entity entity, int i, boolean bool) {
      if (entity instanceof EntityLivingBase && !world.isRemote) {
         float x = HbmLivingProps.getRadBuf((EntityLivingBase)entity);
         if (world.getTotalWorldTime() % 5L == 0L) {
            if (x > 1.0E-5) {
               List<Integer> list = new ArrayList<>();
               if (x < 1.0F) {
                  list.add(0);
               }

               if (x < 5.0F) {
                  list.add(0);
               }

               if (x < 10.0F) {
                  list.add(1);
               }

               if (x > 5.0F && x < 15.0F) {
                  list.add(2);
               }

               if (x > 10.0F && x < 20.0F) {
                  list.add(3);
               }

               if (x > 15.0F && x < 25.0F) {
                  list.add(4);
               }

               if (x > 20.0F && x < 30.0F) {
                  list.add(5);
               }

               if (x > 25.0F) {
                  list.add(6);
               }

               int r = list.get(this.rand.nextInt(list.size()));
               if (r > 0) {
                  world.playSoundAtEntity(entity, "hbm:item.geiger" + r, 1.0F, 1.0F);
               }
            } else if (this.rand.nextInt(50) == 0) {
               world.playSoundAtEntity(entity, "hbm:item.geiger1", 1.0F, 1.0F);
            }
         }
      }
   }

   static void setFloat(ItemStack stack, float i, String name) {
      if (!stack.hasTagCompound()) {
         stack.stackTagCompound = new NBTTagCompound();
      }

      stack.stackTagCompound.setFloat(name, i);
   }

   public static float getFloat(ItemStack stack, String name) {
      return stack.hasTagCompound() ? stack.stackTagCompound.getFloat(name) : 0.0F;
   }

   public static int check(World world, int x, int y, int z) {
      return (int)Math.ceil(ChunkRadiationManager.proxy.getRadiation(world, x, y, z));
   }

   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      if (!world.isRemote) {
         world.playSoundAtEntity(player, "hbm:item.techBoop", 1.0F, 1.0F);
         ContaminationUtil.printGeigerData(player);
      }

      return stack;
   }
}
