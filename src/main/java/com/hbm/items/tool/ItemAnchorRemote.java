package com.hbm.items.tool;

import com.hbm.blocks.ModBlocks;
import com.hbm.items.machine.ItemBattery;
import com.hbm.util.BobMathUtil;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class ItemAnchorRemote extends ItemBattery {
   public ItemAnchorRemote() {
      super(1000000L, 10000L, 0L);
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      long charge = this.maxCharge;
      if (stack.hasTagCompound()) {
         charge = this.getCharge(stack);
      }

      list.add("Energy stored: " + BobMathUtil.getShortNumber(charge) + "/" + BobMathUtil.getShortNumber(this.maxCharge) + "HE");
      list.add("Charge rate: " + BobMathUtil.getShortNumber(this.chargeRate) + "HE/t");
   }

   public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
      if (world.getBlock(x, y, z) == ModBlocks.teleanchor) {
         if (!stack.hasTagCompound()) {
            stack.stackTagCompound = new NBTTagCompound();
         }

         stack.stackTagCompound.setInteger("x", x);
         stack.stackTagCompound.setInteger("y", y);
         stack.stackTagCompound.setInteger("z", z);
         return true;
      } else {
         return false;
      }
   }

   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      if (player.isSneaking() || world.isRemote) {
         return stack;
      } else if (!stack.hasTagCompound()) {
         world.playSoundAtEntity(player, "random.orb", 0.25F, 0.75F);
         return stack;
      } else if (this.getCharge(stack) < 10000L) {
         world.playSoundAtEntity(player, "random.orb", 0.25F, 0.75F);
         return stack;
      } else {
         int x = stack.stackTagCompound.getInteger("x");
         int y = stack.stackTagCompound.getInteger("y");
         int z = stack.stackTagCompound.getInteger("z");
         world.getChunkProvider().loadChunk(x >> 4, z >> 4);
         if (world.getBlock(x, y, z) == ModBlocks.teleanchor) {
            if (player.isRiding()) {
               player.mountEntity(null);
            }

            world.newExplosion(player, x + 0.5, y + 1 + player.height / 2.0F, z + 0.5, 2.0F, false, false);
            world.playSoundEffect(player.posX, player.posY, player.posZ, "mob.endermen.portal", 1.0F, 1.0F);
            player.setPositionAndUpdate(x + 0.5, y + 1, z + 0.5);
            player.fallDistance = 0.0F;

            for (int i = 0; i < 32; i++) {
               world.spawnParticle(
                  "portal",
                  player.posX,
                  player.posY + player.getRNG().nextDouble() * 2.0,
                  player.posZ,
                  player.getRNG().nextGaussian(),
                  0.0,
                  player.getRNG().nextGaussian()
               );
            }

            this.dischargeBattery(stack, 10000L);
         } else {
            world.playSoundAtEntity(player, "random.orb", 0.25F, 0.75F);
         }

         return stack;
      }
   }
}
