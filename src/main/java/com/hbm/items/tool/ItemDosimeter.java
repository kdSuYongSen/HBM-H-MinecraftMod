package com.hbm.items.tool;

import com.hbm.extprop.HbmLivingProps;
import com.hbm.util.ContaminationUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemDosimeter extends Item {
   Random rand = new Random();

   public void onUpdate(ItemStack stack, World world, Entity entity, int i, boolean bool) {
      if (entity instanceof EntityLivingBase && !world.isRemote) {
         float x = HbmLivingProps.getRadBuf((EntityLivingBase)entity);
         if (world.getTotalWorldTime() % 5L == 0L) {
            if (x > 1.0E-5) {
               List<Integer> list = new ArrayList<>();
               if (x < 0.5) {
                  list.add(0);
               }

               if (x < 1.0F) {
                  list.add(1);
               }

               if (x >= 0.5 && x < 2.0F) {
                  list.add(2);
               }

               if (x >= 1.0F && x >= 2.0F) {
                  list.add(3);
               }

               int r = list.get(this.rand.nextInt(list.size()));
               if (r > 0) {
                  world.playSoundAtEntity(entity, "hbm:item.geiger" + r, 1.0F, 1.0F);
               }
            } else if (this.rand.nextInt(100) == 0) {
               world.playSoundAtEntity(entity, "hbm:item.geiger1", 1.0F, 1.0F);
            }
         }
      }
   }

   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      if (!world.isRemote) {
         world.playSoundAtEntity(player, "hbm:item.techBoop", 1.0F, 1.0F);
         ContaminationUtil.printDosimeterData(player);
      }

      return stack;
   }
}
