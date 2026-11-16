package com.hbm.blocks.bomb;

import com.hbm.explosion.ExplosionNT;
import com.hbm.interfaces.IBomb;
import com.hbm.particle.helper.ExplosionSmallCreator;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class BlockChargeMiner extends BlockChargeBase {
   @Override
   public IBomb.BombReturnCode explode(World world, int x, int y, int z) {
      if (!world.isRemote) {
         safe = true;
         world.setBlockToAir(x, y, z);
         safe = false;
         ExplosionNT exp = new ExplosionNT(world, null, x + 0.5, y + 0.5, z + 0.5, 4.0F);
         exp.addAllAttrib(ExplosionNT.ExAttrib.NOHURT, ExplosionNT.ExAttrib.ALLDROP);
         exp.explode();
         ExplosionSmallCreator.composeEffect(world, x + 0.5, y + 0.5, z + 0.5, 15, 3.0F, 1.25F);
         return IBomb.BombReturnCode.DETONATED;
      } else {
         return IBomb.BombReturnCode.UNDEFINED;
      }
   }

   public int getRenderType() {
      return BlockChargeDynamite.renderID;
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      super.addInformation(stack, player, list, ext);
      list.add(EnumChatFormatting.BLUE + "Will drop all blocks.");
      list.add(EnumChatFormatting.BLUE + "Does not do damage.");
   }
}
