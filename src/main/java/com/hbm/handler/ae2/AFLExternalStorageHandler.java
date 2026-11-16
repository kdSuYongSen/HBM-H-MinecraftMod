package com.hbm.handler.ae2;

import appeng.api.networking.security.BaseActionSource;
import appeng.api.storage.IExternalStorageHandler;
import appeng.api.storage.IMEInventory;
import appeng.api.storage.StorageChannel;
import appeng.me.storage.MEMonitorIInventory;
import appeng.util.inv.IMEAdaptor;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityMachineArcFurnaceLarge;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "appeng.api.storage.IExternalStorageHandler",
      modid = "appliedenergistics2"
   )})
public class AFLExternalStorageHandler implements IExternalStorageHandler {
   public boolean canHandle(TileEntity te, ForgeDirection d, StorageChannel channel, BaseActionSource mySrc) {
      boolean coreProxy = te instanceof TileEntityProxyCombo && ((TileEntityProxyCombo)te).getTile() instanceof TileEntityMachineArcFurnaceLarge;
      return channel == StorageChannel.ITEMS && (te instanceof TileEntityMachineArcFurnaceLarge || coreProxy);
   }

   public IMEInventory getInventory(TileEntity te, ForgeDirection d, StorageChannel channel, BaseActionSource src) {
      if (!this.canHandle(te, d, channel, src)) {
         return null;
      } else {
         return te instanceof TileEntityProxyCombo
            ? new MEMonitorIInventory(
               new IMEAdaptor(new ArcFurnaceLargeMEInventory((TileEntityMachineArcFurnaceLarge)((TileEntityProxyCombo)te).getTile()), src)
            ) {}
            : new MEMonitorIInventory(new IMEAdaptor(new ArcFurnaceLargeMEInventory((TileEntityMachineArcFurnaceLarge)te), src)) {};
      }
   }
}
