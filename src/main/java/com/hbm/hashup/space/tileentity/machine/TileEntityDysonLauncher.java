// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityDysonLauncher.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.trait.CBT_Atmosphere;
import com.hbm.hashup.space.dim.trait.CBT_Dyson;
import com.hbm.items.ISatChip;
import com.hbm.items.ModItems;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.content.SpaceMiscItems;
import com.hbm.hashup.space.api.SpaceEnergyCompat;

public class TileEntityDysonLauncher extends TileEntityMachineBase implements IEnergyReceiverMK2 {
   public int swarmId;
   public int swarmCount;
   public long power;
   public static final long MAX_POWER = 20000000L;
   private static final int MEMBERS_PER_LAUNCH = 4;
   boolean sunsetOverdrive = false;
   public boolean isOperating;
   public boolean isSpinningDown;
   public int operatingTime;
   public float rotation;
   public float lastRotation;
   public float speed;
   public int payloadTicks;
   public int satCount;
   AxisAlignedBB bb = null;

   public TileEntityDysonLauncher() {
      super(2);
   }

   @Override
   public String getName() {
      return "container.machineDysonLauncher";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         for (DirPos pos : this.getConPos()) {
            com.hbm.hashup.space.api.SpaceEnergyCompat.trySubscribe(this, this.worldObj, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
         }

         for (DirPos pos : this.getInvPos()) {
            this.tryLoad(pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
         }

         this.swarmId = ISatChip.getFreqS(this.slots[1]);
         this.swarmCount = CBT_Dyson.count(this.worldObj, this.swarmId);
         this.isOperating = !this.isSpinningDown
            && this.power >= this.getPowerPerTick()
            && this.slots[0] != null
            && this.slots[0].getItem() == SpaceMiscItems.swarm_member
            && this.swarmId > 0;
         if (this.isSpinningDown) {
            this.operatingTime++;
            if (this.operatingTime > this.getSpinDownTime()) {
               this.isSpinningDown = false;
               this.operatingTime = 0;
            }
         } else if (this.isOperating) {
            if (this.operatingTime == 0) {
               float pitch = this.sunsetOverdrive ? 1.0F : 0.25F;
               this.worldObj.playSoundEffect(this.xCoord, this.yCoord + 8, this.zCoord, "hbmhashup:misc.spincharge", 1.5F, pitch);
            }

            this.operatingTime++;
            this.power = this.power - this.getPowerPerTick();
            if (this.operatingTime > this.getSpinUpTime()) {
               int toLaunch = Math.min(this.slots[0].stackSize, 4);
               CBT_Dyson.launch(this.worldObj, this.swarmId, toLaunch);
               CBT_Atmosphere atmosphere = CelestialBody.getTrait(this.worldObj, CBT_Atmosphere.class);
               double pressure = atmosphere != null ? atmosphere.getPressure() : 0.0;
               double scaledPressure = 1.0 - Math.pow(1.0 - pressure, 3.0);
               float volume = Math.min((float)scaledPressure * 16.0F, 4.0F);
               ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
               ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
               this.worldObj
                  .playSoundEffect(
                     this.xCoord + rot.offsetX * 6,
                     this.yCoord + 8,
                     this.zCoord + rot.offsetZ * 6,
                     "hbmhashup:misc.spinshot",
                     volume,
                     0.9F + this.worldObj.rand.nextFloat() * 0.3F
                  );
               this.worldObj
                  .playSoundEffect(
                     this.xCoord + rot.offsetX * 6,
                     this.yCoord + 8,
                     this.zCoord + rot.offsetZ * 6,
                     "hbmhashup:misc.spinshot",
                     volume,
                     1.0F + this.worldObj.rand.nextFloat() * 0.3F
                  );
               int count = Math.min(20, (int)(pressure * 80.0));
               double posX = this.xCoord + rot.offsetX * 9;
               double posY = this.yCoord + 12;
               double posZ = this.zCoord + rot.offsetZ * 9;
               NBTTagCompound data = new NBTTagCompound();
               data.setInteger("count", count);
               data.setString("type", "spinlaunch");
               data.setFloat("scale", 3.0F);
               data.setDouble("moX", dir.offsetX * 10);
               data.setDouble("moY", 10.0);
               data.setDouble("moZ", dir.offsetZ * 10);
               data.setInteger("maxAge", 10 + count / 2 + this.worldObj.rand.nextInt(5));
               PacketDispatcher.wrapper
                  .sendToAllAround(
                     new AuxParticlePacketNT(data, posX, posY, posZ),
                     new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 150.0)
                  );
               this.slots[0].stackSize -= toLaunch;
               if (this.slots[0].stackSize <= 0) {
                  this.slots[0] = null;
               }

               this.operatingTime = 0;
               this.isSpinningDown = true;
            }
         } else {
            this.operatingTime = 0;
         }

         this.networkPackNT(250);
      } else {
         float acceleration = this.sunsetOverdrive ? 2.5F : 0.75F;
         float deceleration = this.sunsetOverdrive ? 15.0F : 3.0F;
         float resetSpeed = this.sunsetOverdrive ? 30.0F : 8.0F;
         if (this.isOperating) {
            this.speed += acceleration;
            if (this.speed > 90.0F) {
               this.speed = 90.0F;
            }
         } else if (this.speed > 0.1F) {
            this.speed -= deceleration;
            if (this.speed < resetSpeed) {
               this.speed = resetSpeed;
            }
         }

         this.lastRotation = this.rotation;
         if (!this.isOperating && this.speed <= resetSpeed && this.rotation > 360.0 - resetSpeed * 1.5) {
            this.lastRotation -= 360.0F;
            this.rotation = 0.0F;
            this.speed = 0.0F;
         } else {
            this.rotation = this.rotation + this.speed;
         }

         if (this.rotation >= 360.0F) {
            this.rotation -= 360.0F;
            this.lastRotation -= 360.0F;
         }

         if (this.isSpinningDown) {
            this.payloadTicks++;
         } else {
            this.payloadTicks = 0;
         }
      }
   }

   private int getSpinUpTime() {
      return this.sunsetOverdrive ? 38 : 132;
   }

   private int getSpinDownTime() {
      return this.sunsetOverdrive ? 12 : 68;
   }

   private long getPowerPerTick() {
      return 20000000L / this.getSpinUpTime();
   }

   public DirPos[] getConPos() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      return new DirPos[]{
         new DirPos(this.xCoord - dir.offsetX * 0 - rot.offsetX * 3, this.yCoord, this.zCoord - dir.offsetZ * 0 - rot.offsetZ * 3, rot.getOpposite()),
         new DirPos(this.xCoord - dir.offsetX * 1 - rot.offsetX * 3, this.yCoord, this.zCoord - dir.offsetZ * 1 - rot.offsetZ * 3, rot.getOpposite()),
         new DirPos(this.xCoord - dir.offsetX * 2 - rot.offsetX * 3, this.yCoord, this.zCoord - dir.offsetZ * 2 - rot.offsetZ * 3, rot.getOpposite()),
         new DirPos(this.xCoord - dir.offsetX * 3 - rot.offsetX * 3, this.yCoord, this.zCoord - dir.offsetZ * 3 - rot.offsetZ * 3, rot.getOpposite()),
         new DirPos(this.xCoord - dir.offsetX * 4 - rot.offsetX * 3, this.yCoord, this.zCoord - dir.offsetZ * 4 - rot.offsetZ * 3, rot.getOpposite())
      };
   }

   public DirPos[] getInvPos() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      return new DirPos[]{new DirPos(this.xCoord - dir.offsetX * 9, this.yCoord, this.zCoord - dir.offsetZ * 9, dir.getOpposite())};
   }

   private void tryLoad(int x, int y, int z, ForgeDirection dir) {
      if (this.slots[0] == null || this.slots[0].stackSize < 4) {
         TileEntity te = this.worldObj.getTileEntity(x, y, z);
         if (te instanceof IInventory) {
            IInventory inv = (IInventory)te;
            ISidedInventory sided = inv instanceof ISidedInventory ? (ISidedInventory)inv : null;
            int[] access = sided != null ? sided.getAccessibleSlotsFromSide(dir.ordinal()) : null;

            for (int i = 0; i < (access != null ? access.length : inv.getSizeInventory()); i++) {
               int slot = access != null ? access[i] : i;
               ItemStack stack = inv.getStackInSlot(slot);
               if (stack != null && stack.getItem() == SpaceMiscItems.swarm_member && (sided == null || sided.canExtractItem(slot, stack, dir.ordinal()))) {
                  ItemStack removed = inv.decrStackSize(slot, 1);
                  if (this.slots[0] == null) {
                     this.slots[0] = removed;
                  } else {
                     this.slots[0].stackSize++;
                  }
                  break;
               }
            }
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeInt(this.swarmId);
      buf.writeLong(this.power);
      buf.writeBoolean(this.isOperating);
      buf.writeBoolean(this.isSpinningDown);
      buf.writeInt(this.swarmCount);
      buf.writeBoolean(this.sunsetOverdrive);
      buf.writeInt(this.slots[0] != null ? this.slots[0].stackSize : 0);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.swarmId = buf.readInt();
      this.power = buf.readLong();
      this.isOperating = buf.readBoolean();
      this.isSpinningDown = buf.readBoolean();
      this.swarmCount = buf.readInt();
      this.sunsetOverdrive = buf.readBoolean();
      this.satCount = buf.readInt();
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setBoolean("spinDown", this.isSpinningDown);
      nbt.setInteger("time", this.operatingTime);
      nbt.setBoolean("overdrive", this.sunsetOverdrive);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.isSpinningDown = nbt.getBoolean("spinDown");
      this.operatingTime = nbt.getInteger("time");
      this.sunsetOverdrive = nbt.getBoolean("overdrive");
   }

   @Override
   public int getInventoryStackLimit() {
      return 4;
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack itemStack) {
      return slot == 0 ? itemStack.getItem() == SpaceMiscItems.swarm_member : false;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{0};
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
      return 20000000L;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 100, this.yCoord, this.zCoord - 100, this.xCoord + 100, this.yCoord + 100, this.zCoord + 100);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
