package com.hbm.blocks.generic;

import com.hbm.blocks.IStepTickReceiver;
import com.hbm.blocks.ITooltipProvider;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class BlockSpeedy extends Block implements IStepTickReceiver, ITooltipProvider {
   double speed;

   public BlockSpeedy(Material mat, double speed) {
      super(mat);
      this.speed = speed;
   }

   @Override
   public void onPlayerStep(World world, int x, int y, int z, EntityPlayer player) {
      if (world.isRemote) {
         if (player.moveForward != 0.0F || player.moveStrafing != 0.0F) {
            player.motionX = player.motionX * this.speed;
            player.motionZ = player.motionZ * this.speed;
         }
      }
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      list.add(EnumChatFormatting.BLUE + "Increases speed by " + MathHelper.floor_double((this.speed - 1.0) * 100.0) + "%");
   }
}
