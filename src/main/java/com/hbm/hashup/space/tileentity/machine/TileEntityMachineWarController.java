// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityMachineWarController.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.SolarSystem;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.hashup.space.inventory.container.ContainerMachineWarController;
import com.hbm.hashup.space.inventory.gui.GUIWarController;
import com.hbm.items.ISatChip;
import com.hbm.hashup.space.items.ItemVOTVdrive;
import com.hbm.items.ModItems;
import com.hbm.hashup.space.saveddata.SpaceSatelliteSavedData;
import com.hbm.hashup.space.saveddata.satellites.Satellite;
import com.hbm.hashup.space.saveddata.satellites.SatelliteWar;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import com.hbm.hashup.space.content.SpaceMiscItems;

public class TileEntityMachineWarController extends TileEntityMachineBase implements IEnergyReceiverMK2, IGUIProvider, IControlReceiver {
   public int id;

   public TileEntityMachineWarController() {
      super(4);
   }

   @Override
   public String getName() {
      return "container.warController";
   }

   @Override
   public long getPower() {
      return 0L;
   }

   @Override
   public void setPower(long power) {
   }

   @Override
   public long getMaxPower() {
      return 0L;
   }

   @Override
   public boolean isLoaded() {
      return false;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineWarController(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIWarController(player.inventory, this);
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.id = ISatChip.getFreqS(this.slots[2]);
         if (this.slots[1] == null || this.slots[1].getItem() != SpaceMiscItems.full_drive) {
            return;
         }

         SpaceSatelliteSavedData data = SpaceSatelliteSavedData.getData(this.worldObj, this.xCoord, this.zCoord);
         SolarSystem.Body target = ItemVOTVdrive.getDestination(this.slots[1]).body;
         CelestialBody body = target.getBody();
         Satellite sat = data.getSatFromFreq(this.id);
         if (sat instanceof SatelliteWar) {
            SatelliteWar satelliteWar = (SatelliteWar)sat;
            satelliteWar.setTarget(body);
         }
      }
   }

   public void receiveControl(NBTTagCompound data) {
      if (data.hasKey("xcoord") && data.hasKey("zcoord")) {
         this.updateDriveCoords(data.getInteger("xcoord"), data.getInteger("zcoord"));
      }
   }

   private void updateDriveCoords(int x, int z) {
      if (this.slots[1] != null && this.slots[1].getItem() == SpaceMiscItems.full_drive) {
         ItemVOTVdrive.setCoordinates(this.slots[1], x, z);
         this.markDirty();
      }
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

    @Override
    public void receiveControl(net.minecraft.entity.player.EntityPlayer player, NBTTagCompound data) {
        this.receiveControl(data);
    }

}
