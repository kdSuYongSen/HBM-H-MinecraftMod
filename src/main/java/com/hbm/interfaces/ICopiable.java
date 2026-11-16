package com.hbm.interfaces;

import com.hbm.util.Either;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public interface ICopiable {
   NBTTagCompound getSettings(World var1, int var2, int var3, int var4);

   void pasteSettings(NBTTagCompound var1, int var2, World var3, EntityPlayer var4, int var5, int var6, int var7);

   default String getSettingsSourceID(Either<TileEntity, Block> self) {
      Block block = self.isLeft() ? self.left().getBlockType() : self.right();
      return block.getUnlocalizedName();
   }

   default String getSettingsSourceDisplay(Either<TileEntity, Block> self) {
      Block block = self.isLeft() ? self.left().getBlockType() : self.right();
      return block.getLocalizedName();
   }

   default String[] infoForDisplay(World world, int x, int y, int z) {
      return null;
   }
}
