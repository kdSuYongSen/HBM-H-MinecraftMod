package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.blocks.ModBlocks;
import com.hbm.tileentity.IConfigurableMachine;
import com.hbm.tileentity.TileEntityTickingBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.fauxpointtwelve.BlockPos;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityICFController extends TileEntityTickingBase implements IEnergyReceiverMK2, IConfigurableMachine {
   public long power;
   public int laserLength;
   public int cellCount;
   public int emitterCount;
   public int capacitorCount;
   public int turbochargerCount;
   public static int capacitorPower = 2500000;
   public static int turboPower = 5000000;
   public TilePort.PortDef[] ports = new TilePort.PortDef[0];
   public boolean assembled;
   AxisAlignedBB bb = null;

   @Override
   public String getConfigName() {
      return "icfLaser";
   }

   @Override
   public void readIfPresent(JsonObject obj) {
      capacitorPower = IConfigurableMachine.grab(obj, "I:capacitorPower", capacitorPower);
      turboPower = IConfigurableMachine.grab(obj, "I:turboPower", turboPower);
   }

   @Override
   public void writeConfig(JsonWriter writer) throws IOException {
      writer.name("I:capacitorPower").value(capacitorPower);
      writer.name("I:turboPower").value(turboPower);
   }

   public void setup(
      HashSet<BlockPos> ports, HashSet<BlockPos> cells, HashSet<BlockPos> emitters, HashSet<BlockPos> capacitors, HashSet<BlockPos> turbochargers
   ) {
      this.cellCount = 0;
      this.emitterCount = 0;
      this.capacitorCount = 0;
      this.turbochargerCount = 0;
      List<TilePort.PortDef> portList = new ArrayList<>();
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata()).getOpposite();
      BlockPos pos = new BlockPos(0, 0, 0);
      HashSet<BlockPos> validCells = new HashSet<>();
      HashSet<BlockPos> validEmitters = new HashSet<>();
      HashSet<BlockPos> validCapacitors = new HashSet<>();

      for (int i = 0; i < cells.size(); i++) {
         int j = i + 1;
         if (!cells.contains(pos.mutate(this.xCoord + dir.offsetX * j, this.yCoord, this.zCoord + dir.offsetZ * j))) {
            break;
         }

         this.cellCount++;
         validCells.add(pos.clone());
      }

      for (BlockPos emitter : emitters) {
         for (ForgeDirection offset : ForgeDirection.VALID_DIRECTIONS) {
            pos.mutate(emitter.getX() + offset.offsetX, emitter.getY() + offset.offsetY, emitter.getZ() + offset.offsetZ);
            if (validCells.contains(pos)) {
               this.emitterCount++;
               validEmitters.add(emitter.clone());
               break;
            }
         }
      }

      for (BlockPos capacitor : capacitors) {
         for (ForgeDirection offsetx : ForgeDirection.VALID_DIRECTIONS) {
            pos.mutate(capacitor.getX() + offsetx.offsetX, capacitor.getY() + offsetx.offsetY, capacitor.getZ() + offsetx.offsetZ);
            if (validEmitters.contains(pos)) {
               this.capacitorCount++;
               validCapacitors.add(capacitor.clone());
               break;
            }
         }
      }

      for (BlockPos turbo : turbochargers) {
         for (ForgeDirection offsetxx : ForgeDirection.VALID_DIRECTIONS) {
            pos.mutate(turbo.getX() + offsetxx.offsetX, turbo.getY() + offsetxx.offsetY, turbo.getZ() + offsetxx.offsetZ);
            if (validCapacitors.contains(pos)) {
               this.turbochargerCount++;
               break;
            }
         }
      }

      for (BlockPos port : ports) {
         portList.add(TilePort.PortDef.make(port.getX(), port.getY(), port.getZ(), ForgeDirection.VALID_DIRECTIONS));
      }

      this.ports = portList.toArray(new TilePort.PortDef[0]);
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.networkPackNT(50);
         if (this.assembled) {
            this.setupAllPorts(this.ports);
            this.updatePortPIFIFO();
            if (this.power > 0L) {
               ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata());

               for (int i = 1; i < 50; i++) {
                  this.laserLength = i;
                  Block b = this.worldObj.getBlock(this.xCoord + dir.offsetX * i, this.yCoord, this.zCoord + dir.offsetZ * i);
                  if (b == ModBlocks.icf) {
                     TileEntity tile = this.worldObj.getTileEntity(this.xCoord + dir.offsetX * (i + 8), this.yCoord - 3, this.zCoord + dir.offsetZ * (i + 8));
                     if (tile instanceof TileEntityICF) {
                        TileEntityICF icf = (TileEntityICF)tile;
                        icf.laser = icf.laser + this.getPower();
                        icf.maxLaser = icf.maxLaser + this.getMaxPower();
                        break;
                     }
                  }

                  if (!b.isAir(this.worldObj, this.xCoord + dir.offsetX * i, this.yCoord, this.zCoord + dir.offsetZ * i)) {
                     float hardness = b.getExplosionResistance(null);
                     if (hardness < 6000.0F) {
                        this.worldObj.func_147480_a(this.xCoord + dir.offsetX * i, this.yCoord, this.zCoord + dir.offsetZ * i, false);
                     }
                     break;
                  }
               }

               double blx = Math.min(this.xCoord, this.xCoord + dir.offsetX * this.laserLength) + 0.2;
               double bux = Math.max(this.xCoord, this.xCoord + dir.offsetX * this.laserLength) + 0.8;
               double bly = Math.min(this.yCoord, this.yCoord + dir.offsetY * this.laserLength) + 0.2;
               double buy = Math.max(this.yCoord, this.yCoord + dir.offsetY * this.laserLength) + 0.8;
               double blz = Math.min(this.zCoord, this.zCoord + dir.offsetZ * this.laserLength) + 0.2;
               double buz = Math.max(this.zCoord, this.zCoord + dir.offsetZ * this.laserLength) + 0.8;

               for (Entity e : this.worldObj.getEntitiesWithinAABB(Entity.class, AxisAlignedBB.getBoundingBox(blx, bly, blz, bux, buy, buz))) {
                  e.attackEntityFrom(DamageSource.inFire, 50.0F);
                  e.setFire(5);
               }

               this.setPower(0L);
            } else {
               this.laserLength = 0;
            }
         } else {
            this.destroyAllPorts();
            this.laserLength = 0;
         }
      } else if (this.laserLength > 0 && this.worldObj.rand.nextInt(5) == 0) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata());
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         double offXZ = this.worldObj.rand.nextDouble() * 0.25 - 0.125;
         double offY = this.worldObj.rand.nextDouble() * 0.25 - 0.125;
         double dist = 0.55;
         this.worldObj
            .spawnParticle(
               "reddust",
               this.xCoord + 0.5 + dir.offsetX * dist + rot.offsetX * offXZ,
               this.yCoord + 0.5 + offY,
               this.zCoord + 0.5 + dir.offsetZ * dist + rot.offsetZ * offXZ,
               0.0,
               0.0,
               0.0
            );
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeInt(this.capacitorCount);
      buf.writeInt(this.turbochargerCount);
      buf.writeInt(this.laserLength);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.capacitorCount = buf.readInt();
      this.turbochargerCount = buf.readInt();
      this.laserLength = buf.readInt();
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.assembled = nbt.getBoolean("assembled");
      this.cellCount = nbt.getInteger("cellCount");
      this.emitterCount = nbt.getInteger("emitterCount");
      this.capacitorCount = nbt.getInteger("capacitorCount");
      this.turbochargerCount = nbt.getInteger("turbochargerCount");
      int portCount = nbt.getInteger("portCount");
      this.ports = new TilePort.PortDef[portCount];

      for (int i = 0; i < portCount; i++) {
         int[] port = nbt.getIntArray("p" + i);
         this.ports[i] = TilePort.PortDef.make(port[0], port[1], port[2], ForgeDirection.VALID_DIRECTIONS);
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setBoolean("assembled", this.assembled);
      nbt.setInteger("cellCount", this.cellCount);
      nbt.setInteger("emitterCount", this.emitterCount);
      nbt.setInteger("capacitorCount", this.capacitorCount);
      nbt.setInteger("turbochargerCount", this.turbochargerCount);
      nbt.setInteger("portCount", this.ports.length);

      for (int i = 0; i < this.ports.length; i++) {
         TilePort.PortDef port = this.ports[i];
         nbt.setIntArray("p" + i, new int[]{port.portPositions[0].getX(), port.portPositions[0].getY(), port.portPositions[0].getZ()});
      }
   }

   @Override
   public long getPower() {
      return Math.min(this.power, this.getMaxPower());
   }

   @Override
   public void setPower(long power) {
      this.power = power;
   }

   @Override
   public long getMaxPower() {
      return (long)(Math.sqrt(this.capacitorCount) * capacitorPower + Math.sqrt(Math.min(this.turbochargerCount, this.capacitorCount)) * turboPower);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(
            this.xCoord + 0.5 - 50.0, this.yCoord, this.zCoord + 0.5 - 50.0, this.xCoord + 0.5 + 50.0, this.yCoord + 1, this.zCoord + 0.5 + 50.0
         );
      }

      return this.bb;
   }
}
