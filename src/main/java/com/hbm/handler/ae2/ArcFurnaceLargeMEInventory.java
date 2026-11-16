package com.hbm.handler.ae2;

import appeng.api.AEApi;
import appeng.api.config.Actionable;
import appeng.api.networking.security.BaseActionSource;
import appeng.api.storage.IMEInventory;
import appeng.api.storage.StorageChannel;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.storage.data.IItemList;
import com.hbm.tileentity.machine.TileEntityMachineArcFurnaceLarge;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import net.minecraft.item.ItemStack;

@InterfaceList({@Interface(
      iface = "appeng.api.storage.IMEInventory",
      modid = "appliedenergistics2"
   )})
public class ArcFurnaceLargeMEInventory implements IMEInventory<IAEItemStack> {
   private TileEntityMachineArcFurnaceLarge afl;

   public ArcFurnaceLargeMEInventory(TileEntityMachineArcFurnaceLarge afl) {
      this.afl = afl;
   }

   public IAEItemStack injectItems(IAEItemStack input, Actionable type, BaseActionSource src) {
      ItemStack is = input.getItemStack();
      is = this.afl.distributeInput(is, type == Actionable.MODULATE);
      return is == null ? null : AEApi.instance().storage().createItemStack(is);
   }

   public IAEItemStack extractItems(IAEItemStack request, Actionable mode, BaseActionSource src) {
      ItemStack is = request.getItemStack();
      is = this.afl.collectRequested(is, mode == Actionable.MODULATE);
      return is == null ? null : AEApi.instance().storage().createItemStack(is);
   }

   public IItemList<IAEItemStack> getAvailableItems(IItemList<IAEItemStack> out) {
      for (int i = 0; i < 25; i++) {
         ItemStack is = this.afl.getAvailableItemFromSlot(i);
         if (is != null) {
            out.add(AEApi.instance().storage().createItemStack(is));
         }
      }

      return out;
   }

   public StorageChannel getChannel() {
      return StorageChannel.ITEMS;
   }
}
