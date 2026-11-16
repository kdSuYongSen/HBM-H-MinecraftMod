package com.hbm.blocks.bomb;

import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.BlockAllocatorStandard;
import com.hbm.explosion.vanillant.standard.BlockProcessorStandard;
import com.hbm.explosion.vanillant.standard.EntityProcessorStandard;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.interfaces.IBomb;
import com.hbm.particle.helper.ExplosionCreator;
import cpw.mods.fml.client.registry.RenderingRegistry;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class BlockChargeC4 extends BlockChargeBase {
   public static int renderID = RenderingRegistry.getNextAvailableRenderId();

   @Override
   public IBomb.BombReturnCode explode(World world, int x, int y, int z) {
      if (!world.isRemote) {
         safe = true;
         world.setBlockToAir(x, y, z);
         safe = false;
         ExplosionVNT xnt = new ExplosionVNT(world, x + 0.5, y + 0.5, z + 0.5, 15.0F);
         xnt.setBlockAllocator(new BlockAllocatorStandard(32));
         xnt.setBlockProcessor(new BlockProcessorStandard().setNoDrop());
         xnt.setEntityProcessor(new EntityProcessorStandard());
         xnt.setPlayerProcessor(new PlayerProcessorStandard());
         xnt.explode();
         ExplosionCreator.composeEffectSmall(world, x + 0.5, y + 1, z + 0.5);
         return IBomb.BombReturnCode.DETONATED;
      } else {
         return IBomb.BombReturnCode.UNDEFINED;
      }
   }

   public int getRenderType() {
      return renderID;
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      super.addInformation(stack, player, list, ext);
      list.add(EnumChatFormatting.BLUE + "Does not drop blocks.");
   }
}
