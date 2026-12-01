// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/bomb/NukeAntimatter.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks.bomb;

import com.hbm.blocks.machine.BlockMachineBase;
import com.hbm.config.GeneralConfig;
import com.hbm.interfaces.IBomb;
import com.hbm.main.MainRegistry;
import com.hbm.hashup.space.tileentity.bomb.TileEntityAntimatter;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import org.apache.logging.log4j.Level;

public class NukeAntimatter extends BlockMachineBase implements IBomb {
   public NukeAntimatter(Material mat) {
      super(mat, 0);
      this.rotatable = true;
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new TileEntityAntimatter();
   }

   public int getRenderType() {
      return -1;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public void onNeighborBlockChange(World world, int x, int y, int z, Block b) {
      if (world.isBlockIndirectlyGettingPowered(x, y, z)) {
         this.explode(world, x, y, z);
      }
   }

   @Override
   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack itemStack) {
      if (!world.isRemote && GeneralConfig.enableExtendedLogging) {
         MainRegistry.logger
            .log(Level.INFO, "[BOMBPL]" + this.getLocalizedName() + " placed at " + x + " / " + y + " / " + z + "! by " + player.getCommandSenderName());
      }
   }

   @Override
   public IBomb.BombReturnCode explode(World world, int x, int y, int z) {
      if (!world.isRemote) {
         TileEntityAntimatter bomb = (TileEntityAntimatter)world.getTileEntity(x, y, z);
         if (bomb.isLoaded()) {
            bomb.explode();
            return IBomb.BombReturnCode.DETONATED;
         } else {
            return IBomb.BombReturnCode.ERROR_MISSING_COMPONENT;
         }
      } else {
         return IBomb.BombReturnCode.UNDEFINED;
      }
   }
}
