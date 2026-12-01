// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/bomb/TileEntityLaunchPadRocket.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.bomb;

import api.hbm.energymk2.IBatteryItem;
import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.hashup.space.api.fluid.IFluidStandardReceiver;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.SolarSystem;
import com.hbm.hashup.space.entity.missile.EntityRideableRocket;
import com.hbm.extprop.HbmPlayerProps;
import com.hbm.handler.CompatHandler;
import com.hbm.hashup.space.handler.RocketStruct;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.hashup.space.inventory.container.ContainerLaunchPadRocket;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.hashup.space.inventory.gui.GUILaunchPadRocket;
import com.hbm.hashup.space.items.ItemVOTVdrive;
import com.hbm.items.ModItems;
import com.hbm.hashup.space.items.weapon.ItemCustomRocket;
import com.hbm.lib.Library;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.content.SpaceBlocks;
import com.hbm.hashup.space.content.SpaceMissileParts;
import com.hbm.hashup.space.api.SpaceEnergyCompat;
import com.hbm.hashup.space.api.SpaceFluidCompat;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityLaunchPadRocket
   extends TileEntityMachineBase
   implements IControlReceiver,
   IEnergyReceiverMK2,
   IFluidStandardReceiver,
   IGUIProvider,
   SimpleComponent,
   CompatHandler.OCComponent {
   public long power;
   public final long maxPower = 100000L;
   public TileEntityLaunchPadRocket.SolidFuelTank solidFuel = new TileEntityLaunchPadRocket.SolidFuelTank();
   public FluidTank[] tanks;
   public boolean canSeeSky = true;
   public RocketStruct rocket;
   public int height;
   private DirPos[] conPos;

   public TileEntityLaunchPadRocket() {
      super(5);
      this.tanks = new FluidTank[10];

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i] = new FluidTank(Fluids.NONE, 64000);
      }
   }

   @Override
   public String getName() {
      return "container.launchPadRocket";
   }

   @Override
   public void updateEntity() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      if (!this.worldObj.isRemote) {
         ItemVOTVdrive.getTarget(this.slots[1], this.worldObj);
         this.updateTanks();
         if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
            for (DirPos pos : this.getConPos()) {
               com.hbm.hashup.space.api.SpaceEnergyCompat.trySubscribe(this, this.worldObj, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
               if (this.hasRocket()) {
                  for (FluidTank tank : this.tanks) {
                     if (tank.getTankType() != Fluids.NONE) {
                        com.hbm.hashup.space.api.SpaceFluidCompat.subscribe(this, tank.getTankType(), this.worldObj, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
                     }
                  }
               }
            }
         }

         this.power = Library.chargeTEFromItems(this.slots, 2, this.power, 100000L);

         for (FluidTank tankx : this.tanks) {
            tankx.loadTank(3, 4, this.slots);
         }

         if (this.slots[3] != null && this.slots[3].getItem() == ModItems.rocket_fuel && this.solidFuel.level < this.solidFuel.max) {
            this.decrStackSize(3, 1);
            this.solidFuel.level += 250;
            if (this.solidFuel.level > this.solidFuel.max) {
               this.solidFuel.level = this.solidFuel.max;
            }
         }

         this.rocket = ItemCustomRocket.get(this.slots[0]);
         if (this.rocket != null) {
            int newHeight = MathHelper.floor_double(this.rocket.getHeight() - this.rocket.capsule.height + 1.0);
            if (newHeight <= 8) {
               newHeight = 0;
            }

            if (newHeight != this.height) {
               this.canSeeSky = !this.isPadObstructed();
               if (this.canSeeSky) {
                  BlockDummyable.safeRem = true;
                  int meta = ForgeDirection.UP.ordinal();
                  if (newHeight > this.height) {
                     for (int oy = this.height + 3; oy < newHeight + 3 && this.yCoord + oy <= 255; oy++) {
                        this.worldObj
                           .setBlock(
                              this.xCoord - rot.offsetX * 2 - dir.offsetX * 4,
                              this.yCoord + oy,
                              this.zCoord - rot.offsetZ * 2 - dir.offsetZ * 4,
                              SpaceBlocks.launch_pad_rocket,
                              meta,
                              3
                           );
                        this.worldObj
                           .setBlock(
                              this.xCoord - rot.offsetX * 2 - dir.offsetX * 5,
                              this.yCoord + oy,
                              this.zCoord - rot.offsetZ * 2 - dir.offsetZ * 5,
                              SpaceBlocks.launch_pad_rocket,
                              meta,
                              3
                           );
                        this.worldObj
                           .setBlock(
                              this.xCoord - rot.offsetX * 2 - dir.offsetX * 6,
                              this.yCoord + oy,
                              this.zCoord - rot.offsetZ * 2 - dir.offsetZ * 6,
                              SpaceBlocks.launch_pad_rocket,
                              meta,
                              3
                           );
                        this.worldObj
                           .setBlock(
                              this.xCoord - rot.offsetX * 3 - dir.offsetX * 4,
                              this.yCoord + oy,
                              this.zCoord - rot.offsetZ * 3 - dir.offsetZ * 4,
                              SpaceBlocks.launch_pad_rocket,
                              meta,
                              3
                           );
                        this.worldObj
                           .setBlock(
                              this.xCoord - rot.offsetX * 4 - dir.offsetX * 4,
                              this.yCoord + oy,
                              this.zCoord - rot.offsetZ * 4 - dir.offsetZ * 4,
                              SpaceBlocks.launch_pad_rocket,
                              meta,
                              3
                           );
                        this.worldObj
                           .setBlock(
                              this.xCoord - rot.offsetX * 3 - dir.offsetX * 6,
                              this.yCoord + oy,
                              this.zCoord - rot.offsetZ * 3 - dir.offsetZ * 6,
                              SpaceBlocks.launch_pad_rocket,
                              meta,
                              3
                           );
                        this.worldObj
                           .setBlock(
                              this.xCoord - rot.offsetX * 4 - dir.offsetX * 6,
                              this.yCoord + oy,
                              this.zCoord - rot.offsetZ * 4 - dir.offsetZ * 6,
                              SpaceBlocks.launch_pad_rocket,
                              meta,
                              3
                           );
                     }
                  } else {
                     for (int oy = this.height + 3; oy >= newHeight + 3; oy--) {
                        if (this.yCoord + oy <= 255) {
                           this.worldObj
                              .setBlockToAir(this.xCoord - rot.offsetX * 2 - dir.offsetX * 4, this.yCoord + oy, this.zCoord - rot.offsetZ * 2 - dir.offsetZ * 4);
                           this.worldObj
                              .setBlockToAir(this.xCoord - rot.offsetX * 2 - dir.offsetX * 5, this.yCoord + oy, this.zCoord - rot.offsetZ * 2 - dir.offsetZ * 5);
                           this.worldObj
                              .setBlockToAir(this.xCoord - rot.offsetX * 2 - dir.offsetX * 6, this.yCoord + oy, this.zCoord - rot.offsetZ * 2 - dir.offsetZ * 6);
                           this.worldObj
                              .setBlockToAir(this.xCoord - rot.offsetX * 3 - dir.offsetX * 4, this.yCoord + oy, this.zCoord - rot.offsetZ * 3 - dir.offsetZ * 4);
                           this.worldObj
                              .setBlockToAir(this.xCoord - rot.offsetX * 4 - dir.offsetX * 4, this.yCoord + oy, this.zCoord - rot.offsetZ * 4 - dir.offsetZ * 4);
                           this.worldObj
                              .setBlockToAir(this.xCoord - rot.offsetX * 3 - dir.offsetX * 6, this.yCoord + oy, this.zCoord - rot.offsetZ * 3 - dir.offsetZ * 6);
                           this.worldObj
                              .setBlockToAir(this.xCoord - rot.offsetX * 4 - dir.offsetX * 6, this.yCoord + oy, this.zCoord - rot.offsetZ * 4 - dir.offsetZ * 6);
                        }
                     }
                  }

                  if (this.height >= 8) {
                     this.worldObj
                        .setBlockToAir(
                           this.xCoord - rot.offsetX * 2 - dir.offsetX * 3, this.yCoord + this.height + 2, this.zCoord - rot.offsetZ * 2 - dir.offsetZ * 3
                        );
                     this.worldObj
                        .setBlockToAir(
                           this.xCoord - rot.offsetX * 1 - dir.offsetX * 1, this.yCoord + this.height + 2, this.zCoord - rot.offsetZ * 1 - dir.offsetZ * 1
                        );
                     this.worldObj
                        .setBlockToAir(
                           this.xCoord - rot.offsetX * 1 - dir.offsetX * 2, this.yCoord + this.height + 2, this.zCoord - rot.offsetZ * 1 - dir.offsetZ * 2
                        );
                     this.worldObj
                        .setBlockToAir(
                           this.xCoord - rot.offsetX * 1 - dir.offsetX * 3, this.yCoord + this.height + 2, this.zCoord - rot.offsetZ * 1 - dir.offsetZ * 3
                        );
                     this.worldObj
                        .setBlockToAir(
                           this.xCoord - rot.offsetX * 1 - dir.offsetX * 4, this.yCoord + this.height + 2, this.zCoord - rot.offsetZ * 1 - dir.offsetZ * 4
                        );
                     this.worldObj
                        .setBlockToAir(
                           this.xCoord - rot.offsetX * 1 - dir.offsetX * 5, this.yCoord + this.height + 2, this.zCoord - rot.offsetZ * 1 - dir.offsetZ * 5
                        );
                     this.worldObj
                        .setBlockToAir(
                           this.xCoord - rot.offsetX * 1 - dir.offsetX * 6, this.yCoord + this.height + 2, this.zCoord - rot.offsetZ * 1 - dir.offsetZ * 6
                        );
                     this.worldObj.setBlockToAir(this.xCoord - dir.offsetX * 1, this.yCoord + this.height + 2, this.zCoord - dir.offsetZ * 1);
                     this.worldObj.setBlockToAir(this.xCoord - dir.offsetX * 2, this.yCoord + this.height + 2, this.zCoord - dir.offsetZ * 2);
                     this.worldObj.setBlockToAir(this.xCoord - dir.offsetX * 3, this.yCoord + this.height + 2, this.zCoord - dir.offsetZ * 3);
                     this.worldObj.setBlockToAir(this.xCoord - dir.offsetX * 4, this.yCoord + this.height + 2, this.zCoord - dir.offsetZ * 4);
                     this.worldObj.setBlockToAir(this.xCoord - dir.offsetX * 5, this.yCoord + this.height + 2, this.zCoord - dir.offsetZ * 5);
                     this.worldObj.setBlockToAir(this.xCoord - dir.offsetX * 6, this.yCoord + this.height + 2, this.zCoord - dir.offsetZ * 6);
                     this.worldObj
                        .setBlockToAir(
                           this.xCoord + rot.offsetX * 1 - dir.offsetX * 1, this.yCoord + this.height + 2, this.zCoord + rot.offsetZ * 1 - dir.offsetZ * 1
                        );
                     this.worldObj
                        .setBlockToAir(
                           this.xCoord + rot.offsetX * 1 - dir.offsetX * 2, this.yCoord + this.height + 2, this.zCoord + rot.offsetZ * 1 - dir.offsetZ * 2
                        );
                     this.worldObj
                        .setBlockToAir(
                           this.xCoord + rot.offsetX * 1 - dir.offsetX * 3, this.yCoord + this.height + 2, this.zCoord + rot.offsetZ * 1 - dir.offsetZ * 3
                        );
                     this.worldObj
                        .setBlockToAir(
                           this.xCoord + rot.offsetX * 1 - dir.offsetX * 4, this.yCoord + this.height + 2, this.zCoord + rot.offsetZ * 1 - dir.offsetZ * 4
                        );
                     this.worldObj
                        .setBlockToAir(
                           this.xCoord + rot.offsetX * 1 - dir.offsetX * 5, this.yCoord + this.height + 2, this.zCoord + rot.offsetZ * 1 - dir.offsetZ * 5
                        );
                     this.worldObj
                        .setBlockToAir(
                           this.xCoord + rot.offsetX * 1 - dir.offsetX * 6, this.yCoord + this.height + 2, this.zCoord + rot.offsetZ * 1 - dir.offsetZ * 6
                        );
                  }

                  if (newHeight >= 8) {
                     this.worldObj
                        .setBlock(
                           this.xCoord - rot.offsetX * 2 - dir.offsetX * 3,
                           this.yCoord + newHeight + 2,
                           this.zCoord - rot.offsetZ * 2 - dir.offsetZ * 3,
                           SpaceBlocks.launch_pad_rocket,
                           dir.ordinal(),
                           3
                        );
                     this.worldObj
                        .setBlock(
                           this.xCoord - rot.offsetX * 1 - dir.offsetX * 1,
                           this.yCoord + newHeight + 2,
                           this.zCoord - rot.offsetZ * 1 - dir.offsetZ * 1,
                           SpaceBlocks.launch_pad_rocket,
                           dir.ordinal(),
                           3
                        );
                     this.worldObj
                        .setBlock(
                           this.xCoord - rot.offsetX * 1 - dir.offsetX * 2,
                           this.yCoord + newHeight + 2,
                           this.zCoord - rot.offsetZ * 1 - dir.offsetZ * 2,
                           SpaceBlocks.launch_pad_rocket,
                           dir.ordinal(),
                           3
                        );
                     this.worldObj
                        .setBlock(
                           this.xCoord - rot.offsetX * 1 - dir.offsetX * 3,
                           this.yCoord + newHeight + 2,
                           this.zCoord - rot.offsetZ * 1 - dir.offsetZ * 3,
                           SpaceBlocks.launch_pad_rocket,
                           dir.ordinal(),
                           3
                        );
                     this.worldObj
                        .setBlock(
                           this.xCoord - rot.offsetX * 1 - dir.offsetX * 4,
                           this.yCoord + newHeight + 2,
                           this.zCoord - rot.offsetZ * 1 - dir.offsetZ * 4,
                           SpaceBlocks.launch_pad_rocket,
                           rot.ordinal(),
                           3
                        );
                     this.worldObj
                        .setBlock(
                           this.xCoord - rot.offsetX * 1 - dir.offsetX * 5,
                           this.yCoord + newHeight + 2,
                           this.zCoord - rot.offsetZ * 1 - dir.offsetZ * 5,
                           SpaceBlocks.launch_pad_rocket,
                           rot.ordinal(),
                           3
                        );
                     this.worldObj
                        .setBlock(
                           this.xCoord - rot.offsetX * 1 - dir.offsetX * 6,
                           this.yCoord + newHeight + 2,
                           this.zCoord - rot.offsetZ * 1 - dir.offsetZ * 6,
                           SpaceBlocks.launch_pad_rocket,
                           rot.ordinal(),
                           3
                        );
                     this.worldObj
                        .setBlock(
                           this.xCoord - dir.offsetX * 1,
                           this.yCoord + newHeight + 2,
                           this.zCoord - dir.offsetZ * 1,
                           SpaceBlocks.launch_pad_rocket,
                           dir.ordinal(),
                           3
                        );
                     this.worldObj
                        .setBlock(
                           this.xCoord - dir.offsetX * 2,
                           this.yCoord + newHeight + 2,
                           this.zCoord - dir.offsetZ * 2,
                           SpaceBlocks.launch_pad_rocket,
                           dir.ordinal(),
                           3
                        );
                     this.worldObj
                        .setBlock(
                           this.xCoord - dir.offsetX * 3,
                           this.yCoord + newHeight + 2,
                           this.zCoord - dir.offsetZ * 3,
                           SpaceBlocks.launch_pad_rocket,
                           dir.ordinal(),
                           3
                        );
                     this.worldObj
                        .setBlock(
                           this.xCoord - dir.offsetX * 4,
                           this.yCoord + newHeight + 2,
                           this.zCoord - dir.offsetZ * 4,
                           SpaceBlocks.launch_pad_rocket,
                           rot.ordinal(),
                           3
                        );
                     this.worldObj
                        .setBlock(
                           this.xCoord - dir.offsetX * 5,
                           this.yCoord + newHeight + 2,
                           this.zCoord - dir.offsetZ * 5,
                           SpaceBlocks.launch_pad_rocket,
                           rot.ordinal(),
                           3
                        );
                     this.worldObj
                        .setBlock(
                           this.xCoord - dir.offsetX * 6,
                           this.yCoord + newHeight + 2,
                           this.zCoord - dir.offsetZ * 6,
                           SpaceBlocks.launch_pad_rocket,
                           rot.ordinal(),
                           3
                        );
                     this.worldObj
                        .setBlock(
                           this.xCoord + rot.offsetX * 1 - dir.offsetX * 1,
                           this.yCoord + newHeight + 2,
                           this.zCoord + rot.offsetZ * 1 - dir.offsetZ * 1,
                           SpaceBlocks.launch_pad_rocket,
                           dir.ordinal(),
                           3
                        );
                     this.worldObj
                        .setBlock(
                           this.xCoord + rot.offsetX * 1 - dir.offsetX * 2,
                           this.yCoord + newHeight + 2,
                           this.zCoord + rot.offsetZ * 1 - dir.offsetZ * 2,
                           SpaceBlocks.launch_pad_rocket,
                           dir.ordinal(),
                           3
                        );
                     this.worldObj
                        .setBlock(
                           this.xCoord + rot.offsetX * 1 - dir.offsetX * 3,
                           this.yCoord + newHeight + 2,
                           this.zCoord + rot.offsetZ * 1 - dir.offsetZ * 3,
                           SpaceBlocks.launch_pad_rocket,
                           dir.ordinal(),
                           3
                        );
                     this.worldObj
                        .setBlock(
                           this.xCoord + rot.offsetX * 1 - dir.offsetX * 4,
                           this.yCoord + newHeight + 2,
                           this.zCoord + rot.offsetZ * 1 - dir.offsetZ * 4,
                           SpaceBlocks.launch_pad_rocket,
                           rot.ordinal(),
                           3
                        );
                     this.worldObj
                        .setBlock(
                           this.xCoord + rot.offsetX * 1 - dir.offsetX * 5,
                           this.yCoord + newHeight + 2,
                           this.zCoord + rot.offsetZ * 1 - dir.offsetZ * 5,
                           SpaceBlocks.launch_pad_rocket,
                           rot.ordinal(),
                           3
                        );
                     this.worldObj
                        .setBlock(
                           this.xCoord + rot.offsetX * 1 - dir.offsetX * 6,
                           this.yCoord + newHeight + 2,
                           this.zCoord + rot.offsetZ * 1 - dir.offsetZ * 6,
                           SpaceBlocks.launch_pad_rocket,
                           rot.ordinal(),
                           3
                        );
                  }

                  BlockDummyable.safeRem = false;
               }

               this.height = newHeight;
            }
         }

         this.networkPackNT(250);
      }

      for (EntityPlayer player : this.worldObj
         .getEntitiesWithinAABB(
            EntityPlayer.class,
            AxisAlignedBB.getBoundingBox(this.xCoord + 0.25, this.yCoord, this.zCoord + 0.25, this.xCoord + 0.75, this.yCoord + 3, this.zCoord + 0.75)
               .offset(-rot.offsetX * 6.5 - dir.offsetX * 5, 0.0, -rot.offsetZ * 6.5 - dir.offsetZ * 5)
         )) {
         HbmPlayerProps.getData(player).isOnLadder = true;
      }

      if (this.height >= 8) {
         for (EntityPlayer player : this.worldObj
            .getEntitiesWithinAABB(
               EntityPlayer.class,
               AxisAlignedBB.getBoundingBox(
                     this.xCoord + 0.25, this.yCoord + 3, this.zCoord + 0.25, this.xCoord + 0.75, this.yCoord + 3 + this.height, this.zCoord + 0.75
                  )
                  .offset(-rot.offsetX * 2.5 - dir.offsetX * 5, 0.0, -rot.offsetZ * 2.5 - dir.offsetZ * 5)
            )) {
            HbmPlayerProps.getData(player).isOnLadder = true;
         }
      }
   }

   private boolean isPadObstructed() {
      for (int ox = 0; ox <= 0; ox++) {
         for (int oz = 0; oz <= 0; oz++) {
            if (!this.worldObj.canBlockSeeTheSky(this.xCoord + ox, this.yCoord + 2, this.zCoord + oz)) {
               return true;
            }
         }
      }

      return false;
   }

   public DirPos[] getConPos() {
      if (this.conPos == null) {
         this.conPos = new DirPos[13];
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         int i = 0;

         for (int or = 1; or < 5; or++) {
            for (int oy = 0; oy < 3; oy++) {
               this.conPos[i++] = new DirPos(
                  this.xCoord - rot.offsetX * or - dir.offsetX * 8, this.yCoord + oy, this.zCoord - rot.offsetZ * or - dir.offsetZ * 8, dir.getOpposite()
               );
            }
         }

         this.conPos[i++] = new DirPos(
            this.xCoord + rot.offsetX * 3 - dir.offsetX * 8, this.yCoord, this.zCoord + rot.offsetZ * 3 - dir.offsetZ * 8, dir.getOpposite()
         );
      }

      return this.conPos;
   }

   public void launch(EntityPlayer player) {
      if (this.canLaunch()) {
         EntityRideableRocket rocket = new EntityRideableRocket(this.worldObj, this.xCoord + 0.5F, this.yCoord + 3.0F, this.zCoord + 0.5F, this.slots[0])
            .withProgram(this.slots[1])
            .launchedBy(player);
         this.worldObj.spawnEntityInWorld(rocket);

         for (int i = 0; i < this.tanks.length; i++) {
            this.tanks[i] = new FluidTank(Fluids.NONE, 64000);
         }

         this.solidFuel.level = this.solidFuel.max = 0;
         this.power = (long)(this.power - 75000.0);
         this.slots[0] = null;
         this.slots[1] = null;
      }
   }

   private boolean hasRocket() {
      return ItemCustomRocket.get(this.slots[0]) != null;
   }

   private boolean hasDrive() {
      return this.slots[1] != null && this.slots[1].getItem() instanceof ItemVOTVdrive;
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
      if (!ItemVOTVdrive.getProcessed(this.slots[1])) {
         return false;
      } else {
         SolarSystem.Body target = ItemVOTVdrive.getDestination(this.slots[1]).body;
         if (target == SolarSystem.Body.ORBIT && this.rocket.capsule.part != SpaceMissileParts.rp_capsule_20 && this.rocket.capsule.part != SpaceMissileParts.rp_station_core_20) {
            return false;
         } else {
            ItemVOTVdrive.Target from = CelestialBody.getTarget(this.worldObj, this.xCoord, this.zCoord);
            ItemVOTVdrive.Target to = ItemVOTVdrive.getTarget(this.slots[1], this.worldObj);
            RocketStruct rocket = ItemCustomRocket.get(this.slots[0]);
            if (!to.isValid && rocket.capsule.part != SpaceMissileParts.rp_station_core_20) {
               return false;
            } else {
               return to.isValid && rocket.capsule.part == SpaceMissileParts.rp_station_core_20
                  ? false
                  : rocket.hasSufficientFuel(from.body, to.body, from.inOrbit, to.inOrbit);
            }
         }
      }
   }

   public boolean canLaunch() {
      return this.hasRocket() && this.hasDrive() && this.power >= 75000.0 && this.areTanksFull() && this.canReachDestination();
   }

   private void updateTanks() {
      if (this.hasRocket()) {
         RocketStruct rocket = ItemCustomRocket.get(this.slots[0]);
         boolean hasFuel = ItemCustomRocket.hasFuel(this.slots[0]);
         if (hasFuel) {
            ItemCustomRocket.setFuel(this.slots[0], false);
         }

         updateStorageTanks(rocket, this.tanks, this.solidFuel, hasFuel);
      }
   }

   public static void updateStorageTanks(RocketStruct rocket, FluidTank[] tanks, TileEntityLaunchPadRocket.SolidFuelTank solidFuel, boolean hasFuel) {
      Map<FluidType, Integer> fuels = rocket.getFillRequirement();
      if (fuels.containsKey(Fluids.NONE)) {
         solidFuel.max = fuels.get(Fluids.NONE);
         if (hasFuel) {
            solidFuel.level = solidFuel.max;
         }

         fuels.remove(Fluids.NONE);
      } else {
         solidFuel.max = 0;
      }

      List<FluidTank> keepTanks = new ArrayList<>();

      for (FluidTank tank : tanks) {
         if (fuels.containsKey(tank.getTankType())) {
            tank.changeTankSize(fuels.get(tank.getTankType()));
            keepTanks.add(tank);
            fuels.remove(tank.getTankType());
         }
      }

      for (Entry<FluidType, Integer> entry : fuels.entrySet()) {
         keepTanks.add(new FluidTank(entry.getKey(), entry.getValue()));
      }

      if (hasFuel) {
         for (FluidTank tankx : keepTanks) {
            tankx.setFill(tankx.getMaxFill());
         }
      }

      keepTanks.sort((a, b) -> b.getTankType().getID() - a.getTankType().getID());

      while (keepTanks.size() < 10) {
         keepTanks.add(new FluidTank(Fluids.NONE, 64000));
      }

      FluidTank[] newTankArray = keepTanks.toArray(new FluidTank[10]);

      for (int i = 0; i < tanks.length; i++) {
         tanks[i] = newTankArray[i];
      }
   }

   public static void findTankIssues(List<String> issues, FluidTank[] tanks, TileEntityLaunchPadRocket.SolidFuelTank solidFuel) {
      for (FluidTank tank : tanks) {
         if (tank.getTankType() != Fluids.NONE) {
            int fill = tank.getFill();
            int maxFill = tank.getMaxFill();
            String tankName = tank.getTankType().getLocalizedName();
            if (tankName.contains(" ")) {
               String[] split = tankName.split(" ");
               tankName = split[split.length - 1];
            }

            if (fill < maxFill) {
               issues.add(EnumChatFormatting.YELLOW + "" + fill + "/" + maxFill + "mB " + tankName);
            } else {
               issues.add(EnumChatFormatting.GREEN + "" + fill + "/" + maxFill + "mB " + tankName);
            }
         }
      }

      if (solidFuel.max > 0) {
         if (solidFuel.level < solidFuel.max) {
            issues.add(EnumChatFormatting.YELLOW + "" + solidFuel.level + "/" + solidFuel.max + "kg Solid Fuel");
         } else {
            issues.add(EnumChatFormatting.GREEN + "" + solidFuel.level + "/" + solidFuel.max + "kg Solid Fuel");
         }
      }
   }

   public static boolean findDriveIssues(List<String> issues, RocketStruct rocket, ItemStack drive) {
      if (drive == null || !(drive.getItem() instanceof ItemVOTVdrive)) {
         issues.add(EnumChatFormatting.YELLOW + "No destination drive installed");
         return true;
      } else if (!ItemVOTVdrive.getProcessed(drive)) {
         issues.add(EnumChatFormatting.RED + "Destination drive needs processing");
         return true;
      } else {
         SolarSystem.Body target = ItemVOTVdrive.getDestination(drive).body;
         if (target == SolarSystem.Body.ORBIT && rocket.capsule.part != SpaceMissileParts.rp_capsule_20 && rocket.capsule.part != SpaceMissileParts.rp_station_core_20) {
            issues.add(EnumChatFormatting.RED + "Satellite target must be a planet");
            return true;
         } else {
            return false;
         }
      }
   }

   public static void findTravelIssues(List<String> issues, RocketStruct rocket, ItemVOTVdrive.Target from, ItemVOTVdrive.Target to) {
      if (to.inOrbit && !to.isValid && rocket.capsule.part != SpaceMissileParts.rp_station_core_20) {
         issues.add(EnumChatFormatting.RED + "Station not yet launched");
      }

      if (to.inOrbit && to.isValid && rocket.capsule.part == SpaceMissileParts.rp_station_core_20) {
         issues.add(EnumChatFormatting.RED + "Station already launched");
      }

      if (!rocket.hasSufficientFuel(from.body, to.body, from.inOrbit, to.inOrbit)) {
         issues.add(EnumChatFormatting.RED + "Rocket can't reach destination");
      }
   }

   public List<String> findIssues() {
      List<String> issues = new ArrayList<>();
      if (!this.hasRocket()) {
         return issues;
      } else {
         RocketStruct rocket = ItemCustomRocket.get(this.slots[0]);
         if (!this.canSeeSky) {
            issues.add(EnumChatFormatting.RED + "Pad is obstructed");
         }

         if (this.power < 75000.0) {
            issues.add(EnumChatFormatting.RED + "Insufficient power");
         }

         findTankIssues(issues, this.tanks, this.solidFuel);
         if (findDriveIssues(issues, rocket, this.slots[1])) {
            return issues;
         } else {
            ItemVOTVdrive.Target from = CelestialBody.getTarget(this.worldObj, this.xCoord, this.zCoord);
            ItemVOTVdrive.Target to = ItemVOTVdrive.getTarget(this.slots[1], this.worldObj);
            findTravelIssues(issues, rocket, from, to);
            return issues;
         }
      }
   }

   @Override
   public boolean isItemValidForSlot(int index, ItemStack stack) {
      if (stack == null) {
         return true;
      } else if (index == 0 && !(stack.getItem() instanceof ItemCustomRocket)) {
         return false;
      } else if (index == 1 && !(stack.getItem() instanceof ItemVOTVdrive)) {
         return false;
      } else {
         return index == 2 && !(stack.getItem() instanceof IBatteryItem) && stack.getItem() != ModItems.battery_creative
            ? false
            : index != 3 || stack.getItem() == ModItems.rocket_fuel;
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeInt(this.solidFuel.level);
      buf.writeInt(this.solidFuel.max);
      buf.writeInt(this.height);
      buf.writeBoolean(this.canSeeSky);
      if (this.rocket != null) {
         buf.writeBoolean(true);
         this.rocket.writeToByteBuffer(buf);
      } else {
         buf.writeBoolean(false);
      }

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].serialize(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.solidFuel.level = buf.readInt();
      this.solidFuel.max = buf.readInt();
      this.height = buf.readInt();
      this.canSeeSky = buf.readBoolean();
      if (buf.readBoolean()) {
         this.rocket = RocketStruct.readFromByteBuffer(buf);
      } else {
         this.rocket = null;
      }

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].deserialize(buf);
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setInteger("solid", this.solidFuel.level);
      nbt.setInteger("maxSolid", this.solidFuel.max);
      nbt.setInteger("height", this.height);
      nbt.setBoolean("sky", this.canSeeSky);

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].writeToNBT(nbt, "t" + i);
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.solidFuel.level = nbt.getInteger("solid");
      this.solidFuel.max = nbt.getInteger("maxSolid");
      this.height = nbt.getInteger("height");
      this.canSeeSky = nbt.getBoolean("sky");

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].readFromNBT(nbt, "t" + i);
      }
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

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_rocket_pad";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getEnergyInfo(Context context, Arguments args) {
      return new Object[]{this.getPower(), this.getMaxPower()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getFuel(Context context, Arguments args) {
      List<Object[]> returnValues = new ArrayList<>();

      for (FluidTank tank : this.tanks) {
         if (tank.getTankType() != Fluids.NONE) {
            returnValues.add(new Object[]{tank.getFill(), tank.getMaxFill(), tank.getTankType().getName()});
         }
      }

      return returnValues.toArray();
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getSolidFuel(Context context, Arguments args) {
      return new Object[]{this.solidFuel.level, this.solidFuel.max};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] canLaunch(Context context, Arguments args) {
      return new Object[]{this.canLaunch()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getRocketStats(Context context, Arguments args) {
      return this.hasRocket() ? new Object[]{this.rocket.stages.size(), this.rocket.getLaunchMass(), this.rocket.getHeight()} : new Object[]{null, ""};
   }

   @Callback(
      direct = true,
      limit = 4
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] launch(Context context, Arguments args) {
      this.launch(null);
      return new Object[0];
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getDestination(Context context, Arguments args) {
      if (this.hasDrive()) {
         return new Object[]{null, "No destination drive."};
      } else {
         ItemVOTVdrive.Target target = ItemVOTVdrive.getTarget(this.slots[1], null);
         return target.body != null ? new Object[]{target.body.name.toLowerCase()} : new Object[]{null, "Drive has no destination."};
      }
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public boolean canConnectNode(ForgeDirection side) {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      return side == dir;
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String[] methods() {
      return new String[]{"getEnergyInfo", "getFuel", "getSolidFuel", "canLaunch", "getRocketStats", "getDestination", "launch"};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public Object[] invoke(String method, Context context, Arguments args) throws Exception {
      switch (method) {
         case "getEnergyInfo":
            return this.getEnergyInfo(context, args);
         case "getFuel":
            return this.getFuel(context, args);
         case "getSolidFuel":
            return this.getSolidFuel(context, args);
         case "canLaunch":
            return this.canLaunch(context, args);
         case "getRocketStats":
            return this.getRocketStats(context, args);
         case "getDestination":
            return this.getDestination(context, args);
         case "launch":
            return this.launch(context, args);
         default:
            throw new NoSuchMethodException();
      }
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public void setPower(long power) {
      this.power = power;
   }

   @Override
   public long getMaxPower() {
      return 100000L;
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
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerLaunchPadRocket(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUILaunchPadRocket(player.inventory, this);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return INFINITE_EXTENT_AABB;
   }

   @Override
   public boolean isUseableByPlayer(EntityPlayer player) {
      return this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord) != this
         ? false
         : player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) <= 1024.0;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   public static class SolidFuelTank {
      public int level = 0;
      public int max = 0;
   }
}
