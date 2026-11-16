package com.hbm.tileentity.machine;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockDoorGeneric;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityVaultDoorMigration extends TileEntity {
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         int meta = this.getBlockMetadata();
         if (meta <= 5) {
            this.getWorldObj().setBlock(this.xCoord, this.yCoord, this.zCoord, ModBlocks.vault_door, meta + 10, 3);
            ((BlockDoorGeneric)ModBlocks.vault_door)
               .fillSpace(this.getWorldObj(), this.xCoord, this.yCoord, this.zCoord, ForgeDirection.getOrientation(meta), 0);
         }
      }
   }
}
