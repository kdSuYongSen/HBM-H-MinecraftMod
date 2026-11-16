package com.hbm.tileentity.machine.albion;

import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.blocks.BlockDummyable;
import com.hbm.handler.CompatHandler;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerPASource;
import com.hbm.inventory.gui.GUIPASource;
import com.hbm.lib.Library;
import com.hbm.tileentity.IConditionalInvAccess;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TilePort;
import com.hbm.util.EnumUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityPASource
   extends TileEntityCooledBase
   implements IGUIProvider,
   IConditionalInvAccess,
   IControlReceiver,
   SimpleComponent,
   CompatHandler.OCComponent,
   IRORValueProvider,
   IRORInteractive {
   public static final long usage = 100000L;
   public TileEntityPASource.Particle particle;
   public TileEntityPASource.PAState state = TileEntityPASource.PAState.IDLE;
   public int lastSpeed;
   public int debugSpeed;
   protected TilePort.PortDef[] cachedPorts;
   public static final BlockPos cheapAss = new BlockPos(0, 0, 0);
   public static final int[] slotsRed = new int[]{1, 3, 4};
   public static final int[] slotsYellow = new int[]{2, 3, 4};
   AxisAlignedBB bb = null;

   public void updateState(TileEntityPASource.PAState state) {
      this.state = state;
   }

   public TileEntityPASource() {
      super(5);
   }

   @Override
   public String getName() {
      return "container.paSource";
   }

   @Override
   public int getInventoryStackLimit() {
      return 1;
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, this.getMaxPower());
         int steps = 1;
         if (this.particle != null) {
            steps = 1 + MathHelper.clamp_int(this.particle.momentum / 1000, 0, 9);
         }

         for (int i = 0; i < steps; i++) {
            if (this.particle != null) {
               this.state = TileEntityPASource.PAState.RUNNING;
               this.steppy();
               this.debugSpeed = this.particle.momentum;
               if (this.particle.invalid) {
                  this.particle = null;
               }
            } else if (this.power >= 100000L && this.slots[1] != null && this.slots[2] != null) {
               this.tryRun();
               break;
            }
         }
      }

      super.updateEntity();
   }

   public void steppy() {
      if (!this.worldObj.getChunkProvider().chunkExists(this.particle.x >> 4, this.particle.z >> 4)) {
         this.state = TileEntityPASource.PAState.PAUSE_UNLOADED;
      } else {
         Block b = this.worldObj.getBlock(this.particle.x, this.particle.y, this.particle.z);
         if (b instanceof BlockDummyable) {
            int[] pos = ((BlockDummyable)b).findCore(this.worldObj, this.particle.x, this.particle.y, this.particle.z);
            if (pos == null) {
               this.particle.crash(TileEntityPASource.PAState.CRASH_DERAIL);
               return;
            }

            TileEntity tile = this.worldObj.getTileEntity(pos[0], pos[1], pos[2]);
            if (!(tile instanceof IParticleUser)) {
               this.particle.crash(TileEntityPASource.PAState.CRASH_DERAIL);
               return;
            }

            IParticleUser pa = (IParticleUser)tile;
            if (!pa.canParticleEnter(this.particle, this.particle.dir, this.particle.x, this.particle.y, this.particle.z)) {
               this.particle.crash(TileEntityPASource.PAState.CRASH_CANNOT_ENTER);
               return;
            }

            pa.onEnter(this.particle, this.particle.dir);
            BlockPos exit = pa.getExitPos(this.particle);
            if (exit != null) {
               this.particle.move(exit);
            }
         } else {
            this.particle.crash(TileEntityPASource.PAState.CRASH_DERAIL);
         }
      }
   }

   public void tryRun() {
      if (this.isCool()) {
         if (!this.slots[1].getItem().hasContainerItem(this.slots[1]) || this.slots[3] == null) {
            if (!this.slots[2].getItem().hasContainerItem(this.slots[2]) || this.slots[4] == null) {
               if (this.slots[1].getItem().hasContainerItem(this.slots[1])) {
                  this.slots[3] = this.slots[1].getItem().getContainerItem(this.slots[1]).copy();
               }

               if (this.slots[2].getItem().hasContainerItem(this.slots[2])) {
                  this.slots[4] = this.slots[2].getItem().getContainerItem(this.slots[2]).copy();
               }

               this.power -= 100000L;
               ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
               ForgeDirection rot = dir.getRotation(ForgeDirection.DOWN);
               this.particle = new TileEntityPASource.Particle(
                  this, this.xCoord + rot.offsetX * 5, this.yCoord, this.zCoord + rot.offsetZ * 5, rot, this.slots[1], this.slots[2]
               );
               this.slots[1] = null;
               this.slots[2] = null;
               this.markDirty();
            }
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeInt(this.debugSpeed);
      buf.writeByte((byte)this.state.ordinal());
      buf.writeInt(this.lastSpeed);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.debugSpeed = buf.readInt();
      this.state = EnumUtil.grabEnumSafely(TileEntityPASource.PAState.class, buf.readByte());
      this.lastSpeed = buf.readInt();
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 1, this.yCoord, this.zCoord + dir.offsetZ * 1, dir),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 1 + rot.offsetX * 2, this.yCoord, this.zCoord + dir.offsetZ * 1 + rot.offsetZ * 2, dir),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 1 - rot.offsetX * 2, this.yCoord, this.zCoord + dir.offsetZ * 1 - rot.offsetZ * 2, dir),
            TilePort.PortDef.make(this.xCoord - dir.offsetX * 1, this.yCoord, this.zCoord - dir.offsetZ * 1, dir.getOpposite()),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 1 + rot.offsetX * 2, this.yCoord, this.zCoord - dir.offsetZ * 1 + rot.offsetZ * 2, dir.getOpposite()
            ),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 1 - rot.offsetX * 2, this.yCoord, this.zCoord - dir.offsetZ * 1 - rot.offsetZ * 2, dir.getOpposite()
            ),
            TilePort.PortDef.make(this.xCoord + rot.offsetX * 4, this.yCoord, this.zCoord + rot.offsetZ * 4, rot),
            TilePort.PortDef.make(this.xCoord, this.yCoord - 1, this.zCoord, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord + rot.offsetX * 2, this.yCoord - 1, this.zCoord + rot.offsetZ * 2, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord - rot.offsetX * 2, this.yCoord - 1, this.zCoord - rot.offsetZ * 2, Library.NEG_Y)
         };
      }

      return this.cachedPorts;
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      return slot == 1 || slot == 2;
   }

   @Override
   public boolean canExtractItem(int slot, ItemStack stack, int side) {
      return slot == 3 || slot == 4;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{3, 4};
   }

   @Override
   public boolean isItemValidForSlot(int x, int y, int z, int slot, ItemStack stack) {
      return this.isItemValidForSlot(slot, stack);
   }

   @Override
   public boolean canExtractItem(int x, int y, int z, int slot, ItemStack stack, int side) {
      return this.canExtractItem(slot, stack, side);
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int x, int y, int z, int side) {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      cheapAss.mutate(x, y, z);
      if (cheapAss.compare(this.xCoord + dir.offsetX - rot.offsetX * 2, this.yCoord, this.zCoord + dir.offsetZ - rot.offsetZ * 2)
         || cheapAss.compare(this.xCoord - dir.offsetX + rot.offsetX * 2, this.yCoord, this.zCoord - dir.offsetZ + rot.offsetZ * 2)) {
         return slotsYellow;
      } else {
         return !cheapAss.compare(this.xCoord - dir.offsetX - rot.offsetX * 2, this.yCoord, this.zCoord - dir.offsetZ - rot.offsetZ * 2)
               && !cheapAss.compare(this.xCoord + dir.offsetX + rot.offsetX * 2, this.yCoord, this.zCoord + dir.offsetZ + rot.offsetZ * 2)
            ? this.getAccessibleSlotsFromSide(side)
            : slotsRed;
      }
   }

   @Override
   public long getMaxPower() {
      return 10000000L;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 4, this.yCoord - 1, this.zCoord - 4, this.xCoord + 5, this.yCoord + 2, this.zCoord + 6);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerPASource(player.inventory, this);
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIPASource(player.inventory, this);
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("cancel")) {
         this.particle = null;
         this.state = TileEntityPASource.PAState.IDLE;
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      if (this.particle != null) {
         NBTTagCompound particleTag = new NBTTagCompound();
         particleTag.setInteger("x", this.particle.x);
         particleTag.setInteger("y", this.particle.y);
         particleTag.setInteger("z", this.particle.z);
         particleTag.setByte("dir", (byte)this.particle.dir.ordinal());
         particleTag.setInteger("momentum", this.particle.momentum);
         particleTag.setInteger("defocus", this.particle.defocus);
         particleTag.setInteger("dist", this.particle.distanceTraveled);
         NBTTagCompound inputTag1 = new NBTTagCompound();
         NBTTagCompound inputTag2 = new NBTTagCompound();
         this.particle.input1.writeToNBT(inputTag1);
         this.particle.input2.writeToNBT(inputTag2);
         particleTag.setTag("input1", inputTag1);
         particleTag.setTag("input2", inputTag2);
         nbt.setTag("particle", particleTag);
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      if (nbt.hasKey("particle")) {
         NBTTagCompound particleTag = nbt.getCompoundTag("particle");
         int x = particleTag.getInteger("x");
         int y = particleTag.getInteger("y");
         int z = particleTag.getInteger("z");
         ForgeDirection dir = EnumUtil.grabEnumSafely(ForgeDirection.class, particleTag.getInteger("dir"));
         ItemStack input1 = ItemStack.loadItemStackFromNBT(particleTag.getCompoundTag("input1"));
         ItemStack input2 = ItemStack.loadItemStackFromNBT(particleTag.getCompoundTag("input2"));
         this.particle = new TileEntityPASource.Particle(this, x, y, z, dir, input1, input2);
         this.particle.momentum = particleTag.getInteger("momentum");
         this.particle.defocus = particleTag.getInteger("defocus");
         this.particle.distanceTraveled = particleTag.getInteger("dist");
      }
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_pa_source";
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
   public Object[] getCoolant(Context context, Arguments args) {
      return new Object[]{this.coolantTanks[0].getFill(), this.coolantTanks[0].getMaxFill(), this.coolantTanks[1].getFill(), this.coolantTanks[1].getMaxFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getMomentum(Context context, Arguments args) {
      return new Object[]{this.lastSpeed};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getState(Context context, Arguments args) {
      return new Object[]{this.state.name()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getCrafting(Context context, Arguments args) {
      Object[] items = new Object[]{"", 0, "", 0, "", 0, "", 0};

      for (int i = 0; i < 4; i++) {
         ItemStack slot = this.slots[i + 1];
         if (slot != null) {
            items[i * 2] = slot.getUnlocalizedName();
            items[i * 2 + 1] = slot.stackSize;
         }
      }

      return items;
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] cancelOperation(Context context, Arguments args) {
      this.particle = null;
      this.state = TileEntityPASource.PAState.IDLE;
      return new Object[0];
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInfo(Context context, Arguments args) {
      Object[] items = new Object[]{"", 0, "", 0, "", 0, "", 0};

      for (int i = 0; i < 4; i++) {
         ItemStack slot = this.slots[i + 1];
         if (slot != null) {
            items[i * 2] = slot.getUnlocalizedName();
            items[i * 2 + 1] = slot.stackSize;
         }
      }

      return new Object[]{
         this.getPower(),
         this.getMaxPower(),
         this.coolantTanks[0].getFill(),
         this.coolantTanks[0].getMaxFill(),
         this.coolantTanks[1].getFill(),
         this.coolantTanks[1].getMaxFill(),
         items[0],
         items[1],
         items[2],
         items[3],
         items[4],
         items[5],
         items[6],
         items[7],
         this.lastSpeed,
         this.state.name()
      };
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String[] methods() {
      return new String[]{"getEnergyInfo", "getCoolant", "getMomentum", "getState", "getCrafting", "cancelOperation", "getInfo"};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public Object[] invoke(String method, Context context, Arguments args) throws Exception {
      switch (method) {
         case "getEnergyInfo":
            return this.getEnergyInfo(context, args);
         case "getCoolant":
            return this.getCoolant(context, args);
         case "getMomentum":
            return this.getMomentum(context, args);
         case "getState":
            return this.getState(context, args);
         case "getCrafting":
            return this.getCrafting(context, args);
         case "cancelOperation":
            return this.cancelOperation(context, args);
         case "getInfo":
            return this.getInfo(context, args);
         default:
            throw new NoSuchMethodException();
      }
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:status", "VAL:momentum", "VAL:defocus", "VAL:temperature", "VAL:pfmcold", "VAL:pfm", "FUN:cancel"};
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:status".equals(name)) {
         return "" + this.state;
      } else if ("VAL:momentum".equals(name)) {
         return "" + this.lastSpeed;
      } else if ("VAL:defocus".equals(name)) {
         return this.particle != null ? "" + this.particle.defocus : "0";
      } else if ("VAL:temperature".equals(name)) {
         return "" + (int)this.temperature;
      } else if ("VAL:pfmcold".equals(name)) {
         return "" + this.coolantTanks[0].getFill();
      } else {
         return "VAL:pfm".equals(name) ? "" + this.coolantTanks[1].getFill() : null;
      }
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:cancel".equals(name)) {
         this.particle = null;
         this.state = TileEntityPASource.PAState.IDLE;
         return null;
      } else {
         return null;
      }
   }

   public static enum PAState {
      IDLE(8421631),
      RUNNING(16776960),
      SUCCESS(65280),
      PAUSE_UNLOADED(8421504),
      CRASH_DEFOCUS(16711680),
      CRASH_DERAIL(16711680),
      CRASH_CANNOT_ENTER(16711680),
      CRASH_NOCOOL(16711680),
      CRASH_NOPOWER(16711680),
      CRASH_NOCOIL(16711680),
      CRASH_OVERSPEED(16711680),
      CRASH_UNDERSPEED(16711680),
      CRASH_NORECIPE(16711680);

      public final int color;

      private PAState(int color) {
         this.color = color;
      }
   }

   public static class Particle {
      private TileEntityPASource source;
      public int x;
      public int y;
      public int z;
      public ForgeDirection dir;
      public int momentum;
      public int defocus;
      public int distanceTraveled;
      public static final int maxDefocus = 1000;
      public boolean invalid = false;
      public ItemStack input1;
      public ItemStack input2;

      public Particle(TileEntityPASource source, int x, int y, int z, ForgeDirection dir, ItemStack input1, ItemStack input2) {
         this.source = source;
         this.x = x;
         this.y = y;
         this.z = z;
         this.dir = dir;
         this.input1 = input1;
         this.input2 = input2;
      }

      public void crash(TileEntityPASource.PAState state) {
         this.invalid = true;
         this.source.updateState(state);
      }

      public void move(BlockPos pos) {
         this.x = pos.getX();
         this.y = pos.getY();
         this.z = pos.getZ();
         this.source.lastSpeed = this.momentum;
      }

      public void addDistance(int dist) {
         this.distanceTraveled += dist;
      }

      public void resetDistance() {
         this.distanceTraveled = 0;
      }

      public void defocus(int amount) {
         this.defocus += amount;
         if (this.defocus > 1000) {
            this.crash(TileEntityPASource.PAState.CRASH_DEFOCUS);
         }
      }

      public void focus(int amount) {
         this.defocus -= amount;
         if (this.defocus < 0) {
            this.defocus = 0;
         }
      }
   }
}
