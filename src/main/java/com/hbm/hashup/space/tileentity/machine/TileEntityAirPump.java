// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityAirPump.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import com.hbm.hashup.space.api.fluid.IFluidStandardReceiver;
import com.hbm.hashup.space.dim.trait.CBT_Atmosphere;
import com.hbm.handler.CompatHandler;
import com.hbm.hashup.space.handler.SpaceThreeInts;
import com.hbm.hashup.space.handler.atmosphere.AtmosphereBlob;
import com.hbm.hashup.space.handler.atmosphere.ChunkAtmosphereManager;
import com.hbm.hashup.space.handler.atmosphere.IAtmosphereProvider;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.TileEntityMachineBase;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityAirPump extends TileEntityMachineBase implements IFluidStandardReceiver, IAtmosphereProvider, SimpleComponent, CompatHandler.OCComponent {
   private int onTicks = 0;
   private boolean registered = false;
   private int recovering = 0;
   private int registerWait = 10;
   private AtmosphereBlob currentBlob;
   private int airFill = 0;
   private int wasteFill = 0;
   private int bonusFill = 0;
   public FluidTank tank;
   private Random rand = new Random();
   public CBT_Atmosphere currentAtmosphere;
   private TileEntityAirScrubber scrubber;

   public TileEntityAirPump() {
      super(1);
      this.tank = new FluidTank(Fluids.OXYGEN, 16000);
   }

   @Override
   public World getWorld() {
      return this.worldObj;
   }

   public void spawnParticles() {
      if (this.worldObj.getTotalWorldTime() % 2L == 0L) {
         NBTTagCompound data = new NBTTagCompound();
         data.setString("type", "tower");
         data.setFloat("lift", 0.1F);
         data.setFloat("base", 0.3F);
         data.setFloat("max", 1.0F);
         data.setInteger("life", 20 + this.worldObj.rand.nextInt(20));
         data.setInteger("color", this.tank.getTankType().getColor());
         data.setDouble("posX", this.xCoord + 0.5 + this.worldObj.rand.nextDouble() - 0.5);
         data.setDouble("posZ", this.zCoord + 0.5 + this.worldObj.rand.nextDouble() - 0.5);
         data.setDouble("posY", this.yCoord + 1);
         MainRegistry.proxy.effectNT(data);
      }
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.onTicks > 0) {
            this.onTicks--;
         }

         if (this.registerWait > 0) {
            this.registerWait--;
         }

         if (this.tank.getFill() + this.bonusFill >= 20) {
            this.onTicks = 20;
            if (this.registerWait <= 0) {
               if (!this.registered) {
                  ChunkAtmosphereManager.proxy.registerAtmosphere(this);
                  this.registered = true;
                  if (this.airFill > 1) {
                     this.recovering = 100;
                  }
               } else if (this.recovering > 0) {
                  this.recovering--;
                  if (this.currentBlob != null) {
                     this.recovering = 0;
                  }
               } else {
                  if (this.currentBlob != null) {
                     int size = this.currentBlob.getBlobSize();
                     if (size != 0) {
                        if (this.airFill > size) {
                           this.airFill = size;
                        }

                        if (this.wasteFill > size) {
                           this.wasteFill = size;
                        }

                        int toFill = Math.min(size - this.airFill, 20);
                        this.airFill += toFill;
                        if (toFill > 0) {
                           this.consumeFromTank(toFill);
                        } else if (this.rand.nextBoolean()) {
                           this.consumeFromTank(1);
                           this.wasteFill++;
                        }

                        if (this.scrubber != null && this.scrubber.isLoaded && !this.scrubber.isInvalid()) {
                           int toScrub = MathHelper.clamp_int(this.wasteFill, 0, 20);
                           int scrubbed = this.scrubber.scrub(toScrub);
                           this.wasteFill -= scrubbed;
                        }
                     } else {
                        this.currentBlob = null;
                     }
                  }

                  if (this.currentBlob == null) {
                     this.consumeFromTank(20);
                     this.airFill = 0;
                     this.wasteFill = 0;
                  }
               }
            }
         } else if (this.registered) {
            ChunkAtmosphereManager.proxy.unregisterAtmosphere(this);
            this.registered = false;
            this.currentBlob = null;
            this.airFill = 0;
            this.wasteFill = 0;
         }

         if (this.worldObj.getTotalWorldTime() % 5L == 0L) {
            this.currentAtmosphere = ChunkAtmosphereManager.proxy.getAtmosphere(this.worldObj, this.xCoord, this.yCoord, this.zCoord);
         }

         this.subscribeToAllAround(this.tank.getTankType(), this);
         this.networkPackNT(100);
      } else if (this.onTicks > 0) {
         this.spawnParticles();
      }
   }

   private void consumeFromTank(int amount) {
      int bonusConsumption = MathHelper.clamp_int(amount, 0, this.bonusFill);
      this.bonusFill -= bonusConsumption;
      amount -= bonusConsumption;
      this.tank.setFill(this.tank.getFill() - amount);
   }

   public void invalidate() {
      super.invalidate();
      if (this.registered) {
         ChunkAtmosphereManager.proxy.unregisterAtmosphere(this);
         this.registered = false;
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeInt(this.onTicks);
      buf.writeInt(this.airFill);
      buf.writeInt(this.wasteFill);
      buf.writeInt(this.bonusFill);
      this.tank.serialize(buf);
      if (this.currentAtmosphere != null) {
         buf.writeBoolean(true);
         this.currentAtmosphere.writeToBytes(buf);
      } else {
         buf.writeBoolean(false);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.onTicks = buf.readInt();
      this.airFill = buf.readInt();
      this.wasteFill = buf.readInt();
      this.bonusFill = buf.readInt();
      this.tank.deserialize(buf);
      if (buf.readBoolean()) {
         this.currentAtmosphere = new CBT_Atmosphere();
         this.currentAtmosphere.readFromBytes(buf);
      } else {
         this.currentAtmosphere = null;
      }
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_atmospheric_vent";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getAtmosphereDetails(Context context, Arguments args) {
      List<Object[]> fluids = new ArrayList<>();
      if (this.currentAtmosphere != null && this.currentAtmosphere.fluids != null && this.currentAtmosphere.fluids.size() != 0) {
         for (CBT_Atmosphere.FluidEntry fluid : this.currentAtmosphere.fluids) {
            fluids.add(new Object[]{fluid.fluid.getName(), fluid.pressure});
         }

         return fluids.toArray();
      } else {
         return new Object[]{"VACUUM"};
      }
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getFluid(Context context, Arguments args) {
      return new Object[]{this.tank.getFill(), this.tank.getMaxFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] isSealed(Context context, Arguments args) {
      return new Object[]{this.hasSeal()};
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.tank.readFromNBT(nbt, "at");
      this.airFill = nbt.getInteger("fill");
      this.wasteFill = nbt.getInteger("waste");
      this.bonusFill = nbt.getInteger("bonus");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.tank.writeToNBT(nbt, "at");
      nbt.setInteger("fill", this.airFill);
      nbt.setInteger("waste", this.wasteFill);
      nbt.setInteger("bonus", this.bonusFill);
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public String getName() {
      return "container.atmosphereVent";
   }

   @Override
   public int getMaxBlobRadius() {
      return 256;
   }

   @Override
   public SpaceThreeInts getRootPosition() {
      return new SpaceThreeInts(this.xCoord, this.yCoord, this.zCoord);
   }

   @Override
   public FluidType getFluidType() {
      return this.tank.getTankType();
   }

   @Override
   public double getFluidPressure() {
      return this.currentBlob != null && this.currentBlob.getBlobSize() != 0 ? (double)this.airFill / this.currentBlob.getBlobSize() * 0.2 : 0.0;
   }

   public boolean hasSeal() {
      return this.airFill > 1;
   }

   @Override
   public void onBlobCreated(AtmosphereBlob blob) {
      this.currentBlob = blob;
   }

   @Override
   public void consume(int amount) {
      this.airFill -= amount;
      this.wasteFill += amount;
      if (this.airFill < 1) {
         this.airFill = 1;
      }
   }

   @Override
   public void produce(int amount) {
      int produced = MathHelper.clamp_int(amount, 0, this.wasteFill);
      this.bonusFill += produced;
      this.wasteFill -= produced;
   }

   public boolean isRecycling() {
      return this.bonusFill > 0;
   }

   public boolean registerScrubber(TileEntityAirScrubber scrubber) {
      if (this.isLoaded && !this.isInvalid()) {
         if (this.tank.getTankType() != Fluids.OXYGEN) {
            return false;
         } else if (this.scrubber == scrubber) {
            return true;
         } else if (this.scrubber != null && this.scrubber.isLoaded && !this.scrubber.isInvalid() && this.scrubber.canOperate()) {
            return false;
         } else {
            this.scrubber = scrubber;
            return true;
         }
      } else {
         return false;
      }
   }
}
