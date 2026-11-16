package com.hbm.module.portmanager;

import api.hbm.energymk2.IEnergyProviderMK2;
import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.energymk2.Nodespace;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import net.minecraft.world.World;

public class ModulePortManPower {
   protected TileEntityLoadedBase owner;
   protected TilePort.PortDef[] portReference;
   public TilePort[] powerPorts;
   public boolean[] enabled;
   public boolean input = true;
   public boolean output = true;

   public ModulePortManPower(TileEntityLoadedBase owner) {
      this.owner = owner;
   }

   public ModulePortManPower onlyInput() {
      this.input = true;
      this.output = false;
      return this;
   }

   public ModulePortManPower onlyOutput() {
      this.input = false;
      this.output = true;
      return this;
   }

   public void destroy() {
      if (this.powerPorts != null) {
         for (TilePort port : this.powerPorts) {
            port.disableIfPresent(this.owner.getWorldObj());
         }
      }
   }

   public void update(TilePort.PortDef[] ports) {
      World world = this.owner.getWorldObj();
      if (this.portReference != ports) {
         this.portReference = ports;
         if (this.powerPorts != null) {
            for (TilePort port : this.powerPorts) {
               if (port != null) {
                  port.disableIfPresent(world);
               }
            }
         }

         this.powerPorts = TilePort.manyToMany(this.owner, ports);

         for (TilePort portx : this.powerPorts) {
            portx.setupType(Nodespace.THE_POWER_PROVIDER);
         }
      }

      if (this.powerPorts != null) {
         for (TilePort portx : this.powerPorts) {
            if (portx != null) {
               portx.update(world);
               if (this.input && this.owner instanceof IEnergyReceiverMK2) {
                  portx.checkSubscribe(world);
               }

               if (this.output && this.owner instanceof IEnergyProviderMK2) {
                  portx.checkProvide(world);
               }
            }
         }
      }
   }
}
