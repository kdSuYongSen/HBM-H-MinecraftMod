package com.hbm.tileentity.machine;

import api.hbm.energymk2.IBatteryItem;
import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityCharger extends TileEntityLoadedBase implements IEnergyReceiverMK2, IBufPacketReceiver {
   private List<EntityPlayer> players = new ArrayList<>();
   private long charge = 0L;
   private int lastOp = 0;
   boolean particles = false;
   public int usingTicks;
   public int lastUsingTicks;
   public static final int delay = 20;
   protected TilePort.PortDef[] cachedPorts;

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata()).getOpposite();
         this.cachedPorts = new TilePort.PortDef[]{TilePort.PortDef.make(this.xCoord, this.yCoord, this.zCoord, dir)};
      }

      return this.cachedPorts;
   }

   public void updateEntity() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata()).getOpposite();
      if (!this.worldObj.isRemote) {
         this.setupPowerPorts(this.getPorts());
         this.updateAllPorts();
         this.receivePower();
         this.players = this.worldObj
            .getEntitiesWithinAABB(
               EntityPlayer.class,
               AxisAlignedBB.getBoundingBox(this.xCoord + 0.5, this.yCoord, this.zCoord + 0.5, this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5)
                  .expand(0.5, 0.0, 0.5)
            );
         this.charge = 0L;

         for (EntityPlayer player : this.players) {
            for (int i = 0; i < 5; i++) {
               ItemStack stack = player.getEquipmentInSlot(i);
               if (stack != null && stack.getItem() instanceof IBatteryItem) {
                  IBatteryItem battery = (IBatteryItem)stack.getItem();
                  this.charge = this.charge + Math.min(battery.getMaxCharge(stack) - battery.getCharge(stack), battery.getChargeRate(stack));
               }
            }
         }

         this.particles = this.lastOp > 0;
         if (this.particles) {
            this.lastOp--;
            if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
               this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, "random.fizz", 0.2F, 0.5F);
            }
         }

         this.networkPackNT(50);
      }

      this.lastUsingTicks = this.usingTicks;
      if ((this.charge > 0L || this.particles) && this.usingTicks < 20) {
         this.usingTicks++;
         if (this.usingTicks == 2) {
            this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, "tile.piston.out", 0.5F, 0.5F);
         }
      }

      if (this.charge <= 0L && !this.particles && this.usingTicks > 0) {
         this.usingTicks--;
         if (this.usingTicks == 4) {
            this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, "tile.piston.in", 0.5F, 0.5F);
         }
      }

      if (this.particles) {
         Random rand = this.worldObj.rand;
         this.worldObj
            .spawnParticle(
               "magicCrit",
               this.xCoord + 0.5 + rand.nextDouble() * 0.0625 + dir.offsetX * 0.75,
               this.yCoord + 0.1,
               this.zCoord + 0.5 + rand.nextDouble() * 0.0625 + dir.offsetZ * 0.75,
               -dir.offsetX + rand.nextGaussian() * 0.1,
               0.0,
               -dir.offsetZ + rand.nextGaussian() * 0.1
            );
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeLong(this.charge);
      buf.writeBoolean(this.particles);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.charge = buf.readLong();
      this.particles = buf.readBoolean();
   }

   @Override
   public long getPower() {
      return 0L;
   }

   @Override
   public long getMaxPower() {
      return this.charge;
   }

   @Override
   public void setPower(long power) {
   }

   @Override
   public long transferPower(long power) {
      if (this.usingTicks >= 20 && power != 0L) {
         for (EntityPlayer player : this.players) {
            for (int i = 0; i < 5; i++) {
               ItemStack stack = player.getEquipmentInSlot(i);
               if (stack != null && stack.getItem() instanceof IBatteryItem) {
                  IBatteryItem battery = (IBatteryItem)stack.getItem();
                  long toCharge = Math.min(battery.getMaxCharge(stack) - battery.getCharge(stack), battery.getChargeRate(stack));
                  toCharge = Math.min(toCharge, Math.max(power / 5L, 1L));
                  battery.chargeBattery(stack, toCharge);
                  power -= toCharge;
                  this.lastOp = 4;
               }
            }
         }

         return power;
      } else {
         return power;
      }
   }
}
