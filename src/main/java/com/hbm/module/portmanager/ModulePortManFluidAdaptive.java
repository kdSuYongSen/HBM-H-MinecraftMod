package com.hbm.module.portmanager;

import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import net.minecraft.world.World;

public class ModulePortManFluidAdaptive {
   protected TileEntityLoadedBase owner;
   protected TilePort.PortDef[] portReference;
   public TilePort[] inPorts;
   public FluidTank[] inTanks;
   public boolean[] inEnabled;
   public TilePort[] outPorts;
   public FluidTank[] outTanks;
   public boolean[] outEnabled;

   public ModulePortManFluidAdaptive(TileEntityLoadedBase owner) {
      this.owner = owner;
   }

   public void destroy() {
      if (this.inPorts != null) {
         for (TilePort port : this.inPorts) {
            if (port != null) {
               port.disableIfPresent(this.owner.getWorldObj());
            }
         }
      }

      if (this.outPorts != null) {
         for (TilePort portx : this.outPorts) {
            if (portx != null) {
               portx.disableIfPresent(this.owner.getWorldObj());
            }
         }
      }
   }

   public ModulePortManFluidAdaptive setInputTanks(FluidTank... tanks) {
      this.inPorts = new TilePort[tanks.length];
      this.inTanks = tanks;
      this.inEnabled = new boolean[tanks.length];

      for (int i = 0; i < this.inEnabled.length; i++) {
         this.inEnabled[i] = true;
      }

      return this;
   }

   public void toggleInput(FluidTank input, boolean enabled) {
      for (int i = 0; i < this.inEnabled.length; i++) {
         if (this.inTanks[i] == input) {
            this.inEnabled[i] = enabled;
            return;
         }
      }
   }

   public ModulePortManFluidAdaptive setOutputTanks(FluidTank... tanks) {
      this.outPorts = new TilePort[tanks.length];
      this.outTanks = tanks;
      this.outEnabled = new boolean[tanks.length];

      for (int i = 0; i < this.outEnabled.length; i++) {
         this.outEnabled[i] = true;
      }

      return this;
   }

   public void toggleOutput(FluidTank output, boolean enabled) {
      for (int i = 0; i < this.outEnabled.length; i++) {
         if (this.outTanks[i] == output) {
            this.outEnabled[i] = enabled;
            return;
         }
      }
   }

   public void update(TilePort.PortDef[] ports) {
      World world = this.owner.getWorldObj();
      if (this.portReference != ports) {
         this.portReference = ports;
         TilePort.PortDef unified = TilePort.PortDef.combine(ports);
         if (this.inPorts != null) {
            for (int i = 0; i < this.inPorts.length; i++) {
               TilePort port = this.inPorts[i];
               if (port != null) {
                  port.disableIfPresent(this.owner.getWorldObj());
               }

               this.inPorts[i] = new TilePort()
                  .setupOwner(this.owner)
                  .setupType(this.inTanks[i].getTankType().getNetworkProvider())
                  .setupPositions(unified.portPositions)
                  .setupConnections(unified.portConnections);
            }
         }

         if (this.outPorts != null) {
            for (int i = 0; i < this.outPorts.length; i++) {
               TilePort port = this.outPorts[i];
               if (port != null) {
                  port.disableIfPresent(this.owner.getWorldObj());
               }

               this.outPorts[i] = new TilePort()
                  .setupOwner(this.owner)
                  .setupType(this.outTanks[i].getTankType().getNetworkProvider())
                  .setupPositions(unified.portPositions)
                  .setupConnections(unified.portConnections);
            }
         }
      }

      if (this.inPorts != null) {
         for (int i = 0; i < this.inPorts.length; i++) {
            TilePort port = this.inPorts[i];
            if (port != null) {
               port.setupType(this.inTanks[i].getTankType().getNetworkProvider());
               if (this.inEnabled[i]) {
                  port.enable();
               } else {
                  port.disable();
               }

               port.update(world);
               port.checkSubscribe(world);
            }
         }
      }

      if (this.outPorts != null) {
         for (int ix = 0; ix < this.outPorts.length; ix++) {
            TilePort port = this.outPorts[ix];
            if (port != null) {
               port.setupType(this.outTanks[ix].getTankType().getNetworkProvider());
               if (this.outEnabled[ix]) {
                  port.enable();
               } else {
                  port.disable();
               }

               port.update(world);
               port.checkProvide(world);
            }
         }
      }
   }
}
