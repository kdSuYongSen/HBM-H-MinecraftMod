package com.hbm.handler.ae2;

import appeng.api.networking.security.BaseActionSource;
import appeng.api.storage.IExternalStorageHandler;
import appeng.api.storage.IMEInventory;
import appeng.api.storage.StorageChannel;
import appeng.api.storage.data.IAEItemStack;
import appeng.me.storage.MEMonitorIInventory;
import appeng.util.inv.IMEAdaptor;
import com.hbm.tileentity.machine.storage.TileEntityMassStorage;
import com.hbm.util.ItemStackUtil;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "appeng.api.storage.IExternalStorageHandler",
      modid = "appliedenergistics2"
   )})
public class MSUExternalStorageHandler implements IExternalStorageHandler {
   public boolean canHandle(TileEntity te, ForgeDirection d, StorageChannel channel, BaseActionSource mySrc) {
      return channel == StorageChannel.ITEMS && te instanceof TileEntityMassStorage;
   }

   public IMEInventory getInventory(final TileEntity te, ForgeDirection d, StorageChannel channel, BaseActionSource src) {
      return !this.canHandle(te, d, channel, src)
         ? null
         : new MEMonitorIInventory(new IMEAdaptor(new MassStorageMEInventory((TileEntityMassStorage)te), src)) {
            public boolean isPrioritized(IAEItemStack stack) {
               ItemStack type = ((TileEntityMassStorage)te).getType();
               return type != null && ItemStackUtil.areStacksCompatible(stack.getItemStack(), type);
            }
         };
   }
}
