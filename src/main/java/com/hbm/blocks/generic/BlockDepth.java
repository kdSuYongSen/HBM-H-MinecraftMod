package com.hbm.blocks.generic;

import api.hbm.item.IDepthRockTool;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.util.i18n.I18nUtil;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class BlockDepth extends Block implements ITooltipProvider {
   public BlockDepth() {
      super(Material.rock);
      this.setBlockUnbreakable();
      this.setResistance(10.0F);
   }

   public float getPlayerRelativeBlockHardness(EntityPlayer player, World world, int x, int y, int z) {
      return player.getHeldItem() != null
            && player.getHeldItem().getItem() instanceof IDepthRockTool
            && ((IDepthRockTool)player.getHeldItem().getItem()).canBreakRock(world, player, player.getHeldItem(), this, x, y, z)
         ? 0.02F
         : super.getPlayerRelativeBlockHardness(player, world, x, y, z);
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      list.add(EnumChatFormatting.YELLOW + I18nUtil.resolveKey("trait.tile.depth"));
   }
}
