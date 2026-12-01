// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityOrbitalStation.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import com.hbm.hashup.space.api.fluid.IFluidStandardReceiver;
import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.SolarSystem;
import com.hbm.hashup.space.dim.orbit.OrbitalStation;
import com.hbm.hashup.space.entity.missile.EntityRideableRocket;
import com.hbm.hashup.space.handler.RocketStruct;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.hashup.space.inventory.fluid.trait.FT_Rocket;
import com.hbm.hashup.space.items.weapon.ItemCustomRocket;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.Stack;
import java.util.stream.IntStream;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.content.SpaceFluids;
import com.hbm.hashup.space.content.SpaceBlocks;
import com.hbm.hashup.space.api.SpaceFluidCompat;

public class TileEntityOrbitalStation extends TileEntityMachineBase implements IFluidStandardReceiver {
   private OrbitalStation station;
   private EntityRideableRocket docked;
   private FluidTank[] tanks;
   public boolean isReserved = false;
   public boolean hasDocked = false;
   public boolean hasRider = false;
   public boolean needsFuel = false;
   public boolean hasFuel = false;
   public float rot;
   public float prevRot;
   AxisAlignedBB bb = null;

   public TileEntityOrbitalStation() {
      super(16);
      this.tanks = new FluidTank[1];
      this.tanks[0] = new FluidTank(SpaceFluids.HYDRAZINE, 16000);
   }

   @Override
   public String getName() {
      return "container.orbitalStation";
   }

   @Override
   public void updateEntity() {
      if (CelestialBody.inOrbit(this.worldObj)) {
         if (!this.worldObj.isRemote) {
            this.station = OrbitalStation.getStationFromPosition(this.xCoord, this.zCoord);
            if (this.isCore()) {
               this.station.update(this.worldObj);
            }

            this.station.addPort(this);
            if (this.docked != null && this.docked.isReusable()) {
               int fillRequirement = this.getFillRequirement(false);

               for (FluidTank tank : this.tanks) {
                  tank.changeTankSize(Math.max(fillRequirement, tank.getFill()));
               }

               for (DirPos pos : this.getConPos()) {
                  for (FluidTank tank : this.tanks) {
                     if (tank.getTankType() != Fluids.NONE) {
                        com.hbm.hashup.space.api.SpaceFluidCompat.subscribe(this, tank.getTankType(), this.worldObj, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
                     }
                  }
               }
            }

            if (this.docked != null && (this.docked.isDead || this.docked.getState() == EntityRideableRocket.RocketState.UNDOCKING)) {
               if (!this.docked.isDead && this.docked.isReusable()) {
                  boolean toOrbit = this.docked.getTarget().inOrbit;

                  for (FluidTank tankx : this.tanks) {
                     tankx.changeTankSize(Math.max(0, tankx.getFill() - this.getFillRequirement(toOrbit)));
                  }
               }

               this.undockRocket();
            }

            if (this.docked != null && this.docked.isReusable()) {
               boolean hasFuel = this.hasSufficientFuel(this.docked.getTarget().inOrbit);
               if (hasFuel && this.docked.getState() == EntityRideableRocket.RocketState.NEEDSFUEL) {
                  this.docked.setState(this.docked.navDrive != null ? EntityRideableRocket.RocketState.AWAITING : EntityRideableRocket.RocketState.LANDED);
               } else if (!hasFuel && this.docked.getState() != EntityRideableRocket.RocketState.NEEDSFUEL) {
                  this.docked.setState(EntityRideableRocket.RocketState.NEEDSFUEL);
               }
            }

            this.hasDocked = this.docked != null;
            this.hasRider = this.hasDocked && this.docked.riddenByEntity != null;
            this.needsFuel = this.hasDocked && this.docked.isReusable();
            this.hasFuel = this.needsFuel && this.hasSufficientFuel(this.docked.getTarget().inOrbit);
            if (this.hasDocked) {
               this.isReserved = false;
            }

            this.networkPackNT(512);
         } else {
            if (this.isCore() && this.station != null) {
               this.station.update(this.worldObj);
            }

            this.prevRot = this.rot;
            if (this.hasDocked) {
               this.rot += 2.25F;
               if (this.rot > 90.0F) {
                  this.rot = 90.0F;
               }
            } else {
               this.rot -= 2.25F;
               if (this.rot < 0.0F) {
                  this.rot = 0.0F;
               }
            }
         }
      }
   }

   public void invalidate() {
      super.invalidate();
      if (!this.worldObj.isRemote && this.station != null) {
         if (!this.isCore()) {
            this.station.removePort(this);
         }

         if (this.docked != null) {
            this.docked.dropNDie(null);
         }
      }
   }

   public boolean isCore() {
      return this.getBlockType() == SpaceBlocks.orbital_station;
   }

   public DirPos[] getConPos() {
      return new DirPos[]{
         new DirPos(this.xCoord - 1, this.yCoord + 1, this.zCoord + 3, ForgeDirection.NORTH),
         new DirPos(this.xCoord + 0, this.yCoord + 1, this.zCoord + 3, ForgeDirection.NORTH),
         new DirPos(this.xCoord + 1, this.yCoord + 1, this.zCoord + 3, ForgeDirection.NORTH),
         new DirPos(this.xCoord - 1, this.yCoord + 1, this.zCoord - 3, ForgeDirection.SOUTH),
         new DirPos(this.xCoord + 0, this.yCoord + 1, this.zCoord - 3, ForgeDirection.SOUTH),
         new DirPos(this.xCoord + 1, this.yCoord + 1, this.zCoord - 3, ForgeDirection.SOUTH),
         new DirPos(this.xCoord + 3, this.yCoord + 1, this.zCoord - 1, ForgeDirection.EAST),
         new DirPos(this.xCoord + 3, this.yCoord + 1, this.zCoord + 0, ForgeDirection.EAST),
         new DirPos(this.xCoord + 3, this.yCoord + 1, this.zCoord + 1, ForgeDirection.EAST),
         new DirPos(this.xCoord - 3, this.yCoord + 1, this.zCoord - 1, ForgeDirection.WEST),
         new DirPos(this.xCoord - 3, this.yCoord + 1, this.zCoord + 0, ForgeDirection.WEST),
         new DirPos(this.xCoord - 3, this.yCoord + 1, this.zCoord + 1, ForgeDirection.WEST)
      };
   }

   public void enterCapsule(EntityPlayer player) {
      if (this.docked != null && this.docked.riddenByEntity == null) {
         this.docked.interactFirst(player);
      }
   }

   public void dockRocket(EntityRideableRocket rocket) {
      this.despawnRocket();
      this.docked = rocket;
   }

   public void undockRocket() {
      this.docked = null;
   }

   public void despawnRocket() {
      if (this.docked != null) {
         Stack<ItemStack> itemsToStuff = new Stack<>();
         RocketStruct rocket = this.docked.getRocket();
         if (rocket.stages.size() > 0) {
            itemsToStuff.push(ItemCustomRocket.build(this.docked.getRocket(), true));
         } else {
            itemsToStuff.push(new ItemStack(rocket.capsule.part));
         }

         if (this.docked.navDrive != null) {
            itemsToStuff.push(this.docked.navDrive.copy());
         }

         for (int i = 0; i < this.slots.length; i++) {
            if (this.slots[i] == null) {
               this.slots[i] = itemsToStuff.pop();
               if (itemsToStuff.empty()) {
                  break;
               }
            }
         }

         this.docked.setDead();
         this.docked = null;
      }
   }

   public void reservePort() {
      this.isReserved = true;
   }

   public void spawnRocket(ItemStack stack) {
      EntityRideableRocket rocket = new EntityRideableRocket(this.worldObj, this.xCoord + 0.5F, this.yCoord + 1.5F, this.zCoord + 0.5F, stack);
      rocket.posY = rocket.posY - rocket.height;
      rocket.setState(rocket.isReusable() ? EntityRideableRocket.RocketState.NEEDSFUEL : EntityRideableRocket.RocketState.LANDED);
      this.worldObj.spawnEntityInWorld(rocket);
      this.dockRocket(rocket);
   }

   public EntityRideableRocket getDocked() {
      return this.docked;
   }

   public boolean hasStoredItems() {
      for (ItemStack stack : this.slots) {
         if (stack != null) {
            return true;
         }
      }

      return false;
   }

   public void giveStoredItems(EntityPlayer player) {
      for (int i = 0; i < this.slots.length; i++) {
         if (this.slots[i] != null) {
            if (!player.inventory.addItemStackToInventory(this.slots[i].copy())) {
               player.dropPlayerItemWithRandomChoice(this.slots[i].copy(), false);
            }

            this.slots[i] = null;
         }
      }

      player.inventoryContainer.detectAndSendChanges();
      this.markDirty();
   }

   public boolean hasSufficientFuel(boolean toOrbit) {
      int fillRequirement = this.getFillRequirement(toOrbit);

      for (FluidTank tank : this.tanks) {
         if (tank.getFill() < fillRequirement) {
            return false;
         }
      }

      return true;
   }

   public int getFillRequirement(boolean toOrbit) {
      if (toOrbit) {
         return 500;
      } else {
         int mass = this.docked != null ? this.docked.getRocket().getLaunchMass() : 4000;
         FT_Rocket fuelTrait = this.tanks[0].getTankType().getTrait(FT_Rocket.class);
         int thrust = fuelTrait != null ? (int)fuelTrait.getThrust() : 600000;
         int isp = fuelTrait != null ? fuelTrait.getISP() : 300;
         return SolarSystem.getCostBetween(this.station.orbiting, this.station.orbiting, mass, thrust, isp, false, true);
      }
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return true;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return IntStream.range(0, this.slots.length).toArray();
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      if (this.isCore()) {
         this.station.serialize(buf);
      }

      buf.writeBoolean(this.hasDocked);
      buf.writeBoolean(this.hasRider);
      buf.writeBoolean(this.needsFuel);
      buf.writeBoolean(this.hasFuel);

      for (int i = 0; i < this.slots.length; i++) {
         if (this.slots[i] != null) {
            buf.writeShort(Item.getIdFromItem(this.slots[i].getItem()));
         } else {
            buf.writeShort(-1);
         }
      }

      for (int ix = 0; ix < this.tanks.length; ix++) {
         this.tanks[ix].serialize(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      if (this.isCore()) {
         OrbitalStation.clientStation = this.station = OrbitalStation.deserialize(buf);
      }

      this.hasDocked = buf.readBoolean();
      this.hasRider = buf.readBoolean();
      this.needsFuel = buf.readBoolean();
      this.hasFuel = buf.readBoolean();

      for (int i = 0; i < this.slots.length; i++) {
         short id = buf.readShort();
         if (id > 0) {
            this.slots[i] = new ItemStack(Item.getItemById(id));
         } else {
            this.slots[i] = null;
         }
      }

      for (int ix = 0; ix < this.tanks.length; ix++) {
         this.tanks[ix].deserialize(buf);
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].writeToNBT(nbt, "t" + i);
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].readFromNBT(nbt, "t" + i);
      }

      this.tanks[0].setTankType(SpaceFluids.HYDRAZINE);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 2, this.yCoord - 2, this.zCoord - 2, this.xCoord + 3, this.yCoord + 2, this.zCoord + 3);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return this.tanks;
   }
}
