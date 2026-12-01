// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/trait/CBT_Atmosphere.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.trait;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.trait.FluidTrait;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

public class CBT_Atmosphere extends CelestialBodyTrait {
   public ArrayList<CBT_Atmosphere.FluidEntry> fluids = new ArrayList<>();

   public CBT_Atmosphere() {
   }

   public CBT_Atmosphere(FluidType fluid, double pressure) {
      this.fluids.add(new CBT_Atmosphere.FluidEntry(fluid, pressure));
   }

   public CBT_Atmosphere and(FluidType fluid, double pressure) {
      this.fluids.add(new CBT_Atmosphere.FluidEntry(fluid, pressure));
      return this;
   }

   public CBT_Atmosphere clone() {
      CBT_Atmosphere clone = new CBT_Atmosphere();

      for (CBT_Atmosphere.FluidEntry entry : this.fluids) {
         clone.fluids.add(new CBT_Atmosphere.FluidEntry(entry.fluid, entry.pressure));
      }

      return clone;
   }

   public void add(FluidType fluid, double pressure) {
      for (CBT_Atmosphere.FluidEntry entry : this.fluids) {
         if (entry.fluid == fluid) {
            entry.pressure += pressure;
            return;
         }
      }

      this.fluids.add(new CBT_Atmosphere.FluidEntry(fluid, pressure));
   }

   public void reduce(double pressure) {
      double totalPressure = this.getPressure();
      if (pressure >= totalPressure) {
         this.fluids = new ArrayList<>();
      } else {
         double pressureRatio = pressure / totalPressure;

         for (CBT_Atmosphere.FluidEntry entry : this.fluids) {
            entry.pressure *= pressureRatio;
         }
      }
   }

   public boolean hasFluid(FluidType fluid) {
      return this.hasFluid(fluid, 1.0E-4);
   }

   public boolean hasFluid(FluidType fluid, double abovePressure) {
      for (CBT_Atmosphere.FluidEntry entry : this.fluids) {
         if (entry.fluid == fluid) {
            return entry.pressure >= abovePressure;
         }
      }

      return false;
   }

   public boolean hasTrait(Class<? extends FluidTrait> trait) {
      return this.hasTrait(trait, 1.0E-4);
   }

   public boolean hasTrait(Class<? extends FluidTrait> trait, double abovePressure) {
      for (CBT_Atmosphere.FluidEntry entry : this.fluids) {
         if (entry.pressure >= abovePressure && entry.fluid.hasTrait(trait)) {
            return true;
         }
      }

      return false;
   }

   public FluidType getMainFluid() {
      this.sortDescending();
      CBT_Atmosphere.FluidEntry first = this.fluids.get(0);
      return first != null ? first.fluid : Fluids.NONE;
   }

   public void sortDescending() {
      this.fluids.sort((a, b) -> Double.compare(b.pressure, a.pressure));
   }

   public double getPressure() {
      double pressure = 0.0;

      for (int i = 0; i < this.fluids.size(); i++) {
         pressure += this.fluids.get(i).pressure;
      }

      return pressure;
   }

   public double getPressure(FluidType fluid) {
      for (CBT_Atmosphere.FluidEntry entry : this.fluids) {
         if (entry.fluid == fluid) {
            return entry.pressure;
         }
      }

      return 0.0;
   }

   public List<Integer> getFluidColors() {
      List<Integer> colors = new ArrayList<>();

      for (CBT_Atmosphere.FluidEntry entry : this.fluids) {
         colors.add(entry.fluid.getColor());
      }

      return colors;
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      NBTTagList fluidList = new NBTTagList();

      for (CBT_Atmosphere.FluidEntry entry : this.fluids) {
         NBTTagCompound fluidTag = new NBTTagCompound();
         fluidTag.setInteger("type", entry.fluid.getID());
         fluidTag.setDouble("percentage", entry.pressure);
         fluidList.appendTag(fluidTag);
      }

      nbt.setTag("fluids", fluidList);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      this.fluids = new ArrayList<>();
      NBTTagList fluidList = nbt.getTagList("fluids", 10);

      for (int i = 0; i < fluidList.tagCount(); i++) {
         NBTTagCompound fluidTag = fluidList.getCompoundTagAt(i);
         FluidType fluid = Fluids.fromID(fluidTag.getInteger("type"));
         double percentage = fluidTag.getDouble("percentage");
         this.fluids.add(new CBT_Atmosphere.FluidEntry(fluid, percentage));
      }
   }

   @Override
   public void writeToBytes(ByteBuf buf) {
      buf.writeInt(this.fluids.size());

      for (CBT_Atmosphere.FluidEntry entry : this.fluids) {
         buf.writeInt(entry.fluid.getID());
         buf.writeFloat((float)entry.pressure);
      }
   }

   @Override
   public void readFromBytes(ByteBuf buf) {
      int size = buf.readInt();
      this.fluids = new ArrayList<>();

      for (int i = 0; i < size; i++) {
         FluidType fluid = Fluids.fromID(buf.readInt());
         double percentage = buf.readFloat();
         this.fluids.add(new CBT_Atmosphere.FluidEntry(fluid, percentage));
      }
   }

   public static class FluidEntry {
      public FluidType fluid;
      public double pressure;

      public FluidEntry(FluidType fluid, double percentage) {
         this.fluid = fluid;
         this.pressure = percentage;
      }
   }
}
