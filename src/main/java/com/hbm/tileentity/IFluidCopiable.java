package com.hbm.tileentity;

import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import api.hbm.fluidmk2.IFluidUserMK2;
import com.hbm.interfaces.ICopiable;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.util.BobMathUtil;
import java.util.ArrayList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public interface IFluidCopiable extends ICopiable {
   default int[] getFluidIDToCopy() {
      IFluidUserMK2 tile = (IFluidUserMK2)this;
      ArrayList<Integer> types = new ArrayList<>();

      for (FluidTank tank : tile.getAllTanks()) {
         if (!tank.getTankType().hasNoID()) {
            types.add(tank.getTankType().getID());
         }
      }

      return BobMathUtil.intCollectionToArray(types);
   }

   default FluidTank getTankToPaste() {
      TileEntity te = (TileEntity)this;
      if (te instanceof IFluidStandardTransceiverMK2) {
         IFluidStandardTransceiverMK2 tile = (IFluidStandardTransceiverMK2)this;
         return tile.getReceivingTanks() != null ? tile.getReceivingTanks()[0] : null;
      } else {
         return null;
      }
   }

   @Override
   default NBTTagCompound getSettings(World world, int x, int y, int z) {
      NBTTagCompound tag = new NBTTagCompound();
      if (this.getFluidIDToCopy().length > 0) {
         tag.setIntArray("fluidID", this.getFluidIDToCopy());
      }

      return tag;
   }

   @Override
   default void pasteSettings(NBTTagCompound nbt, int index, World world, EntityPlayer player, int x, int y, int z) {
      if (this.getTankToPaste() != null) {
         int[] ids = nbt.getIntArray("fluidID");
         if (ids.length > 0 && index < ids.length) {
            int id = ids[index];
            this.getTankToPaste().setTankType(Fluids.fromID(id));
         }
      }
   }

   @Override
   default String[] infoForDisplay(World world, int x, int y, int z) {
      int[] ids = this.getFluidIDToCopy();
      String[] names = new String[ids.length];

      for (int i = 0; i < ids.length; i++) {
         names[i] = Fluids.fromID(ids[i]).getUnlocalizedName();
      }

      return names;
   }
}
