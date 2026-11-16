package com.hbm.tileentity.machine.storage;

import com.hbm.inventory.container.ContainerBatteryREDD;
import com.hbm.inventory.gui.GUIBatteryREDD;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IPersistentNBT;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.common.Optional.Method;
import io.netty.buffer.ByteBuf;
import java.math.BigInteger;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityBatteryREDD extends TileEntityBatteryBase implements IPersistentNBT {
   public float prevRotation = 0.0F;
   public float rotation = 0.0F;
   public BigInteger[] log = new BigInteger[20];
   public BigInteger delta = BigInteger.valueOf(0L);
   public BigInteger power = BigInteger.valueOf(0L);
   private AudioWrapper audio;
   AxisAlignedBB bb = null;

   public TileEntityBatteryREDD() {
      super(2);
   }

   @Override
   public String getName() {
      return "container.batteryREDD";
   }

   @Override
   public void updateEntity() {
      BigInteger prevPower = new BigInteger(this.power.toByteArray());
      super.updateEntity();
      if (!this.worldObj.isRemote) {
         long toAdd = Library.chargeTEFromItems(this.slots, 0, 0L, this.getMaxPower());
         if (toAdd > 0L) {
            this.power = this.power.add(BigInteger.valueOf(toAdd));
         }

         long toRemove = this.getPower() - Library.chargeItemsFromTE(this.slots, 1, this.getPower(), this.getMaxPower());
         if (toRemove > 0L) {
            this.power = this.power.subtract(BigInteger.valueOf(toRemove));
         }

         BigInteger avg = this.power.add(prevPower).divide(BigInteger.valueOf(2L));
         this.delta = avg.subtract(this.log[0] == null ? BigInteger.ZERO : this.log[0]);

         for (int i = 1; i < this.log.length; i++) {
            this.log[i - 1] = this.log[i];
         }

         this.log[19] = avg;
      } else {
         this.prevRotation = this.rotation;
         this.rotation = this.rotation + this.getSpeed();
         if (this.rotation >= 360.0F) {
            this.rotation -= 360.0F;
            this.prevRotation -= 360.0F;
         }

         float pitch = 0.5F + this.getSpeed() / 15.0F * 1.5F;
         if (this.prevRotation != this.rotation && MainRegistry.proxy.me().getDistanceSq(this.xCoord + 0.5, this.yCoord + 5.5, this.zCoord + 0.5) < 900.0) {
            if (this.audio == null || !this.audio.isPlaying()) {
               this.audio = MainRegistry.proxy
                  .getLoopedSound("hbm:block.fensuHum", this.xCoord, this.yCoord, this.zCoord, this.getVolume(1.5F), 25.0F, pitch, 5);
               this.audio.startSound();
            }

            this.audio.updateVolume(this.getVolume(1.5F));
            this.audio.updatePitch(pitch);
            this.audio.keepAlive();
         } else if (this.audio != null) {
            this.audio.stopSound();
            this.audio = null;
         }
      }
   }

   public float getSpeed() {
      return (float)Math.min(Math.pow(Math.log(this.power.doubleValue() * 0.05 + 1.0) * 0.05F, 5.0), 15.0);
   }

   @Override
   public void onChunkUnload() {
      super.onChunkUnload();
      if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   @Override
   public void invalidate() {
      super.invalidate();
      if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      byte[] array0 = this.power.toByteArray();
      buf.writeInt(array0.length);

      for (byte b : array0) {
         buf.writeByte(b);
      }

      byte[] array1 = this.delta.toByteArray();
      buf.writeInt(array1.length);

      for (byte b : array1) {
         buf.writeByte(b);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      byte[] array0 = new byte[buf.readInt()];

      for (int i = 0; i < array0.length; i++) {
         array0[i] = buf.readByte();
      }

      this.power = new BigInteger(array0);
      byte[] array1 = new byte[buf.readInt()];

      for (int i = 0; i < array1.length; i++) {
         array1[i] = buf.readByte();
      }

      this.delta = new BigInteger(array1);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = new BigInteger(nbt.getByteArray("power"));
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setByteArray("power", this.power.toByteArray());
   }

   @Override
   public BlockPos[] getPortPos() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      return new BlockPos[]{
         new BlockPos(this.xCoord + dir.offsetX * 2 + rot.offsetX * 2, this.yCoord, this.zCoord + dir.offsetZ * 2 + rot.offsetZ * 2),
         new BlockPos(this.xCoord + dir.offsetX * 2 - rot.offsetX * 2, this.yCoord, this.zCoord + dir.offsetZ * 2 - rot.offsetZ * 2),
         new BlockPos(this.xCoord - dir.offsetX * 2 + rot.offsetX * 2, this.yCoord, this.zCoord - dir.offsetZ * 2 + rot.offsetZ * 2),
         new BlockPos(this.xCoord - dir.offsetX * 2 - rot.offsetX * 2, this.yCoord, this.zCoord - dir.offsetZ * 2 - rot.offsetZ * 2),
         new BlockPos(this.xCoord + rot.offsetX * 4, this.yCoord, this.zCoord + rot.offsetZ * 4),
         new BlockPos(this.xCoord - rot.offsetX * 4, this.yCoord, this.zCoord - rot.offsetZ * 4)
      };
   }

   @Override
   public DirPos[] getConPos() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      return new DirPos[]{
         new DirPos(this.xCoord + dir.offsetX * 3 + rot.offsetX * 2, this.yCoord, this.zCoord + dir.offsetZ * 3 + rot.offsetZ * 2, dir),
         new DirPos(this.xCoord + dir.offsetX * 3 - rot.offsetX * 2, this.yCoord, this.zCoord + dir.offsetZ * 3 - rot.offsetZ * 2, dir),
         new DirPos(this.xCoord - dir.offsetX * 3 + rot.offsetX * 2, this.yCoord, this.zCoord - dir.offsetZ * 3 + rot.offsetZ * 2, dir.getOpposite()),
         new DirPos(this.xCoord - dir.offsetX * 3 - rot.offsetX * 2, this.yCoord, this.zCoord - dir.offsetZ * 3 - rot.offsetZ * 2, dir.getOpposite()),
         new DirPos(this.xCoord + rot.offsetX * 5, this.yCoord, this.zCoord + rot.offsetZ * 5, rot),
         new DirPos(this.xCoord - rot.offsetX * 5, this.yCoord, this.zCoord - rot.offsetZ * 5, rot.getOpposite())
      };
   }

   @Override
   public void usePower(long power) {
      this.power = this.power.subtract(BigInteger.valueOf(power));
   }

   @Override
   public long transferPower(long power) {
      this.power = this.power.add(BigInteger.valueOf(power));
      return 0L;
   }

   @Override
   public long getPower() {
      return this.power.min(BigInteger.valueOf(this.getMaxPower() / 2L)).longValue();
   }

   @Override
   public void setPower(long power) {
   }

   @Override
   public long getMaxPower() {
      return 92233720368547758L;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerBatteryREDD(player.inventory, this);
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIBatteryREDD(player.inventory, this);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 4, this.yCoord, this.zCoord - 4, this.xCoord + 5, this.yCoord + 10, this.zCoord + 5);
      }

      return this.bb;
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   @Override
   public Object[] getEnergyInfo(Context context, Arguments args) {
      return new Object[]{this.power.doubleValue(), this.delta.longValue()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   @Override
   public Object[] getInfo(Context context, Arguments args) {
      return new Object[]{this.power.doubleValue(), this.delta.longValue(), this.redLow, this.redHigh, this.getPriority().ordinal() - 1};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String[] methods() {
      return new String[]{"getEnergyInfo", "getModeInfo", "setModeLow", "setModeHigh", "setPriority", "getInfo"};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public Object[] invoke(String method, Context context, Arguments args) throws Exception {
      switch (method) {
         case "getEnergyInfo":
            return this.getEnergyInfo(context, args);
         case "getModeInfo":
            return this.getModeInfo(context, args);
         case "setModeLow":
            return this.setModeLow(context, args);
         case "setModeHigh":
            return this.setModeHigh(context, args);
         case "setPriority":
            return this.setPriority(context, args);
         case "getInfo":
            return this.getInfo(context, args);
         default:
            throw new NoSuchMethodException();
      }
   }

   @Override
   public void writeNBT(NBTTagCompound nbt) {
      NBTTagCompound data = new NBTTagCompound();
      data.setByteArray("power", this.power.toByteArray());
      data.setBoolean("muffled", this.muffled);
      nbt.setTag("persistent", data);
   }

   @Override
   public void readNBT(NBTTagCompound nbt) {
      NBTTagCompound data = nbt.getCompoundTag("persistent");
      this.power = new BigInteger(data.getByteArray("power"));
      this.muffled = data.getBoolean("muffled");
   }
}
