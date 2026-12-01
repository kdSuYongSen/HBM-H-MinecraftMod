// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityOrbitalStationLauncher.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import com.hbm.hashup.space.api.fluid.IFluidStandardReceiver;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.SolarSystem;
import com.hbm.hashup.space.entity.missile.EntityRideableRocket;
import com.hbm.hashup.space.handler.RocketStruct;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.hashup.space.inventory.SlotRocket;
import com.hbm.hashup.space.inventory.container.ContainerOrbitalStationLauncher;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.hashup.space.inventory.gui.GUIOrbitalStationLauncher;
import com.hbm.items.ISatChip;
import com.hbm.hashup.space.items.ItemVOTVdrive;
import com.hbm.items.ModItems;
import com.hbm.hashup.space.items.weapon.ItemCustomRocket;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.hashup.space.tileentity.bomb.TileEntityLaunchPadRocket;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.content.SpaceMissileParts;
import com.hbm.hashup.space.api.SpaceFluidCompat;

public class TileEntityOrbitalStationLauncher
   extends TileEntityMachineBase
   implements IGUIProvider,
   IControlReceiver,
   SlotRocket.IStage,
   IFluidStandardReceiver {
   public RocketStruct rocket;
   private EntityRideableRocket docked;
   public FluidTank[] tanks;
   public TileEntityLaunchPadRocket.SolidFuelTank solidFuel = new TileEntityLaunchPadRocket.SolidFuelTank();
   public float rot;
   public float prevRot;
   public int currentStage;
   public boolean isBreaking;
   public boolean hasDocked = false;
   public boolean hasRider = false;

   public TileEntityOrbitalStationLauncher() {
      super(29);
      this.tanks = new FluidTank[10];

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i] = new FluidTank(Fluids.NONE, 64000);
      }
   }

   @Override
   public String getName() {
      return "container.orbitalStationLauncher";
   }

   @Override
   public void updateEntity() {
      if (CelestialBody.inOrbit(this.worldObj)) {
         if (!this.worldObj.isRemote) {
            ItemStack fromStack = this.slots[this.slots.length - (5 - this.currentStage) * 2];
            ItemStack toStack = this.slots[this.slots.length - (5 - this.currentStage) * 2 + 1];
            ItemVOTVdrive.getTarget(this.slots[0], this.worldObj);
            ItemVOTVdrive.getTarget(fromStack, this.worldObj);
            ItemVOTVdrive.getTarget(toStack, this.worldObj);
            this.rocket = new RocketStruct(this.slots[3]);
            if (this.slots[3] != null && this.slots[3].getItem() instanceof ISatChip) {
               this.rocket.satFreq = ISatChip.getFreqS(this.slots[3]);
            }

            for (int i = 4; i < 18; i += 3) {
               if (this.slots[i] == null && this.slots[i + 1] == null && this.slots[i + 2] == null) {
                  if (i + 3 >= 15 || this.slots[i + 3] == null && this.slots[i + 4] == null && this.slots[i + 5] == null) {
                     break;
                  }

                  this.slots[i] = this.slots[i + 3];
                  this.slots[i + 1] = this.slots[i + 4];
                  this.slots[i + 2] = this.slots[i + 5];
                  this.slots[i + 3] = null;
                  this.slots[i + 4] = null;
                  this.slots[i + 5] = null;
               }

               this.rocket.addStage(this.slots[i], this.slots[i + 1], this.slots[i + 2]);
            }

            this.updateTanks();
            if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
               for (DirPos pos : this.getConPos()) {
                  if (this.rocket.validate()) {
                     for (FluidTank tank : this.tanks) {
                        if (tank.getTankType() != Fluids.NONE) {
                           com.hbm.hashup.space.api.SpaceFluidCompat.subscribe(this, tank.getTankType(), this.worldObj, pos);
                        }
                     }
                  }
               }
            }

            for (FluidTank tankx : this.tanks) {
               tankx.loadTank(1, 2, this.slots);
            }

            if (this.slots[1] != null && this.slots[1].getItem() == ModItems.rocket_fuel && this.solidFuel.level < this.solidFuel.max) {
               this.decrStackSize(1, 1);
               this.solidFuel.level += 250;
               if (this.solidFuel.level > this.solidFuel.max) {
                  this.solidFuel.level = this.solidFuel.max;
               }
            }

            if (this.docked != null && (this.docked.isDead || this.docked.getState() == EntityRideableRocket.RocketState.UNDOCKING)) {
               this.undockRocket();
            }

            this.hasDocked = this.docked != null;
            this.hasRider = this.hasDocked && this.docked.riddenByEntity != null;
            this.networkPackNT(250);
         } else {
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

   public void enterCapsule(EntityPlayer player) {
      if (this.docked != null && this.docked.riddenByEntity == null) {
         this.docked.interactFirst(player);
      }
   }

   public void dockRocket(EntityRideableRocket rocket) {
      this.docked = rocket;
   }

   public void undockRocket() {
      this.docked = null;
   }

   private boolean hasDrive() {
      return this.slots[0] != null && this.slots[0].getItem() instanceof ItemVOTVdrive;
   }

   private boolean areTanksFull() {
      for (FluidTank tank : this.tanks) {
         if (tank.getTankType() != Fluids.NONE && tank.getFill() < tank.getMaxFill()) {
            return false;
         }
      }

      return this.solidFuel.level >= this.solidFuel.max;
   }

   private boolean canReachDestination() {
      if (!ItemVOTVdrive.getProcessed(this.slots[0])) {
         return false;
      } else {
         SolarSystem.Body target = ItemVOTVdrive.getDestination(this.slots[0]).body;
         if (target == SolarSystem.Body.ORBIT && this.rocket.capsule.part != SpaceMissileParts.rp_capsule_20 && this.rocket.capsule.part != SpaceMissileParts.rp_station_core_20) {
            return false;
         } else {
            ItemVOTVdrive.Target from = CelestialBody.getTarget(this.worldObj, this.xCoord, this.zCoord);
            ItemVOTVdrive.Target to = ItemVOTVdrive.getTarget(this.slots[0], this.worldObj);
            if (!to.isValid && this.rocket.capsule.part != SpaceMissileParts.rp_station_core_20) {
               return false;
            } else {
               return to.isValid && this.rocket.capsule.part == SpaceMissileParts.rp_station_core_20
                  ? false
                  : this.rocket.hasSufficientFuel(from.body, to.body, from.inOrbit, to.inOrbit);
            }
         }
      }
   }

   public boolean canLaunch() {
      return this.rocket.validate() && this.hasDrive() && this.areTanksFull() && this.canReachDestination();
   }

   public void launch(EntityPlayer player) {
      if (this.canLaunch()) {
         ItemStack stack = ItemCustomRocket.build(this.rocket);
         EntityRideableRocket rocket = new EntityRideableRocket(this.worldObj, this.xCoord + 0.5F, this.yCoord + 1.5F, this.zCoord + 0.5F, stack)
            .withProgram(this.slots[0])
            .launchedBy(player);
         rocket.posY = rocket.posY - rocket.height;
         this.worldObj.spawnEntityInWorld(rocket);

         for (int i = 0; i < this.tanks.length; i++) {
            this.tanks[i] = new FluidTank(Fluids.NONE, 64000);
         }

         this.solidFuel.level = this.solidFuel.max = 0;
         this.slots[0] = null;

         for (int i = 3; i < this.slots.length; i++) {
            this.slots[i] = null;
         }

         this.dockRocket(rocket);
      }
   }

   @Override
   public int getSizeInventory() {
      return this.isBreaking ? super.getSizeInventory() - 10 : super.getSizeInventory();
   }

   @Override
   public boolean isItemValidForSlot(int index, ItemStack stack) {
      if (stack == null) {
         return true;
      } else {
         return index == 0 && !(stack.getItem() instanceof ItemVOTVdrive) ? false : index != 1 || stack.getItem() == ModItems.rocket_fuel;
      }
   }

   private void updateTanks() {
      if (this.rocket.validate()) {
         TileEntityLaunchPadRocket.updateStorageTanks(this.rocket, this.tanks, this.solidFuel, false);
      }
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

   public List<String> findIssues() {
      List<String> issues = new ArrayList<>();
      if (!this.rocket.validate()) {
         return issues;
      } else {
         TileEntityLaunchPadRocket.findTankIssues(issues, this.tanks, this.solidFuel);
         if (TileEntityLaunchPadRocket.findDriveIssues(issues, this.rocket, this.slots[0])) {
            return issues;
         } else {
            ItemVOTVdrive.Target from = CelestialBody.getTarget(this.worldObj, this.xCoord, this.zCoord);
            ItemVOTVdrive.Target to = ItemVOTVdrive.getTarget(this.slots[0], this.worldObj);
            TileEntityLaunchPadRocket.findTravelIssues(issues, this.rocket, from, to);
            return issues;
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      this.rocket.writeToByteBuffer(buf);
      buf.writeBoolean(this.hasDocked);
      buf.writeBoolean(this.hasRider);
      buf.writeInt(this.solidFuel.level);
      buf.writeInt(this.solidFuel.max);

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].serialize(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.rocket = RocketStruct.readFromByteBuffer(buf);
      this.hasDocked = buf.readBoolean();
      this.hasRider = buf.readBoolean();
      this.solidFuel.level = buf.readInt();
      this.solidFuel.max = buf.readInt();

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].deserialize(buf);
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("solid", this.solidFuel.level);
      nbt.setInteger("maxSolid", this.solidFuel.max);

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].writeToNBT(nbt, "t" + i);
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.solidFuel.level = nbt.getInteger("solid");
      this.solidFuel.max = nbt.getInteger("maxSolid");

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].readFromNBT(nbt, "t" + i);
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   public void receiveControl(NBTTagCompound data) {
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.getBoolean("launch")) {
         this.launch(player);
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerOrbitalStationLauncher(player.inventory, this);
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIOrbitalStationLauncher(player.inventory, this);
   }

   @Override
   public void setCurrentStage(int stage) {
      this.currentStage = stage;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return this.tanks;
   }

   @Override
   public int getInventoryStackLimit() {
      return 8;
   }
}
