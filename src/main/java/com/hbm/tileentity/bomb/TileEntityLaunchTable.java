package com.hbm.tileentity.bomb;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import api.hbm.item.IDesignatorItem;
import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.entity.missile.EntityMissileCustom;
import com.hbm.handler.CompatHandler;
import com.hbm.handler.MissileStruct;
import com.hbm.inventory.container.ContainerLaunchTable;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIMachineLaunchTable;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.ItemCustomMissile;
import com.hbm.items.weapon.ItemCustomMissilePart;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.TEMissileMultipartPacket;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IRadarCommandReceiver;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.List;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityLaunchTable
   extends TileEntityLoadedBase
   implements ISidedInventory,
   IEnergyReceiverMK2,
   IFluidStandardReceiverMK2,
   IGUIProvider,
   IBufPacketReceiver,
   IRadarCommandReceiver,
   CompatHandler.OCComponent,
   IRORValueProvider,
   IRORInteractive {
   private ItemStack[] slots = new ItemStack[8];
   public long power;
   public static final long maxPower = 100000L;
   public int solid;
   public static final int maxSolid = 100000;
   public FluidTank[] tanks = new FluidTank[2];
   public ItemCustomMissilePart.PartSize padSize;
   public int height;
   public MissileStruct load;
   private static final int[] access = new int[]{0};
   private String customName;
   protected TilePort.PortDef[] cachedPorts;

   public TileEntityLaunchTable() {
      this.tanks[0] = new FluidTank(Fluids.NONE, 100000);
      this.tanks[1] = new FluidTank(Fluids.NONE, 100000);
      this.padSize = ItemCustomMissilePart.PartSize.SIZE_10;
      this.height = 10;
   }

   public int getSizeInventory() {
      return this.slots.length;
   }

   public ItemStack getStackInSlot(int i) {
      return this.slots[i];
   }

   public ItemStack getStackInSlotOnClosing(int i) {
      if (this.slots[i] != null) {
         ItemStack itemStack = this.slots[i];
         this.slots[i] = null;
         return itemStack;
      } else {
         return null;
      }
   }

   public void setInventorySlotContents(int i, ItemStack itemStack) {
      this.slots[i] = itemStack;
      if (itemStack != null && itemStack.stackSize > this.getInventoryStackLimit()) {
         itemStack.stackSize = this.getInventoryStackLimit();
      }
   }

   public String getInventoryName() {
      return this.hasCustomInventoryName() ? this.customName : "container.launchTable";
   }

   public boolean hasCustomInventoryName() {
      return this.customName != null && this.customName.length() > 0;
   }

   public void setCustomName(String name) {
      this.customName = name;
      this.markDirty();
   }

   public int getInventoryStackLimit() {
      return 64;
   }

   public boolean isUseableByPlayer(EntityPlayer player) {
      return this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord) != this
         ? false
         : player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) <= 64.0;
   }

   public void openInventory() {
   }

   public void closeInventory() {
   }

   public boolean isItemValidForSlot(int i, ItemStack stack) {
      return false;
   }

   public ItemStack decrStackSize(int i, int j) {
      if (this.slots[i] != null) {
         if (this.slots[i].stackSize <= j) {
            ItemStack itemStack = this.slots[i];
            this.slots[i] = null;
            return itemStack;
         } else {
            ItemStack itemStack1 = this.slots[i].splitStack(j);
            if (this.slots[i].stackSize == 0) {
               this.slots[i] = null;
            }

            return itemStack1;
         }
      } else {
         return null;
      }
   }

   public long getPowerScaled(long i) {
      return this.power * i / 100000L;
   }

   public int getSolidScaled(int i) {
      return this.solid * i / 100000;
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.updateTypes();
         this.tanks[0].loadTank(2, 6, this.slots);
         this.tanks[1].loadTank(3, 7, this.slots);
         this.power = Library.chargeTEFromItems(this.slots, 5, this.power, 100000L);
         if (this.slots[4] != null && this.slots[4].getItem() == ModItems.rocket_fuel && this.solid + 250 <= 100000) {
            this.decrStackSize(4, 1);
            this.solid += 250;
         }

         this.networkPackNT(50);
         MissileStruct multipart = getStruct(this.slots[0]);
         if (multipart != null) {
            PacketDispatcher.wrapper
               .sendToAllAround(
                  new TEMissileMultipartPacket(this.xCoord, this.yCoord, this.zCoord, multipart),
                  new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 250.0)
               );
         } else {
            PacketDispatcher.wrapper
               .sendToAllAround(
                  new TEMissileMultipartPacket(this.xCoord, this.yCoord, this.zCoord, new MissileStruct()),
                  new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 250.0)
               );
         }

         for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
               if (this.worldObj.isBlockIndirectlyGettingPowered(this.xCoord + x, this.yCoord, this.zCoord + z) && this.canLaunch()) {
                  this.launchFromDesignator();
                  return;
               }
            }
         }
      } else {
         List<EntityMissileCustom> entities = this.worldObj
            .getEntitiesWithinAABB(
               EntityMissileCustom.class,
               AxisAlignedBB.getBoundingBox(this.xCoord - 0.5, this.yCoord, this.zCoord - 0.5, this.xCoord + 1.5, this.yCoord + 10, this.zCoord + 1.5)
            );
         if (!entities.isEmpty()) {
            for (int i = 0; i < 15; i++) {
               boolean dir = this.worldObj.rand.nextBoolean();
               float moX = (float)(dir ? 0.0 : this.worldObj.rand.nextGaussian() * 0.65F);
               float moZ = (float)(!dir ? 0.0 : this.worldObj.rand.nextGaussian() * 0.65F);
               NBTTagCompound data = new NBTTagCompound();
               data.setDouble("posX", this.xCoord + 0.5);
               data.setDouble("posY", this.yCoord + 0.25);
               data.setDouble("posZ", this.zCoord + 0.5);
               data.setString("type", "launchSmoke");
               data.setDouble("moX", moX);
               data.setDouble("moY", 0.0);
               data.setDouble("moZ", moZ);
               MainRegistry.proxy.effectNT(data);
            }
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeLong(this.power);
      buf.writeInt(this.solid);
      buf.writeByte((byte)this.padSize.ordinal());
      this.tanks[0].serialize(buf);
      this.tanks[1].serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.power = buf.readLong();
      this.solid = buf.readInt();
      this.padSize = ItemCustomMissilePart.PartSize.values()[buf.readByte()];
      this.tanks[0].deserialize(buf);
      this.tanks[1].deserialize(buf);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + 4, this.yCoord, this.zCoord + 4, Library.POS_X, Library.POS_Z),
            TilePort.PortDef.make(this.xCoord + 4, this.yCoord, this.zCoord + 3, Library.POS_X),
            TilePort.PortDef.make(this.xCoord + 4, this.yCoord, this.zCoord + 2, Library.POS_X),
            TilePort.PortDef.make(this.xCoord + 4, this.yCoord, this.zCoord + 1, Library.POS_X),
            TilePort.PortDef.make(this.xCoord + 4, this.yCoord, this.zCoord + 0, Library.POS_X),
            TilePort.PortDef.make(this.xCoord + 4, this.yCoord, this.zCoord - 1, Library.POS_X),
            TilePort.PortDef.make(this.xCoord + 4, this.yCoord, this.zCoord - 2, Library.POS_X),
            TilePort.PortDef.make(this.xCoord + 4, this.yCoord, this.zCoord - 3, Library.POS_X),
            TilePort.PortDef.make(this.xCoord + 4, this.yCoord, this.zCoord - 4, Library.POS_X, Library.NEG_Z),
            TilePort.PortDef.make(this.xCoord + 3, this.yCoord, this.zCoord - 4, Library.NEG_Z),
            TilePort.PortDef.make(this.xCoord + 2, this.yCoord, this.zCoord - 4, Library.NEG_Z),
            TilePort.PortDef.make(this.xCoord + 1, this.yCoord, this.zCoord - 4, Library.NEG_Z),
            TilePort.PortDef.make(this.xCoord + 0, this.yCoord, this.zCoord - 4, Library.NEG_Z),
            TilePort.PortDef.make(this.xCoord - 1, this.yCoord, this.zCoord - 4, Library.NEG_Z),
            TilePort.PortDef.make(this.xCoord - 2, this.yCoord, this.zCoord - 4, Library.NEG_Z),
            TilePort.PortDef.make(this.xCoord - 3, this.yCoord, this.zCoord - 4, Library.NEG_Z),
            TilePort.PortDef.make(this.xCoord - 4, this.yCoord, this.zCoord - 4, Library.NEG_X, Library.NEG_Z),
            TilePort.PortDef.make(this.xCoord - 4, this.yCoord, this.zCoord - 3, Library.NEG_X),
            TilePort.PortDef.make(this.xCoord - 4, this.yCoord, this.zCoord - 2, Library.NEG_X),
            TilePort.PortDef.make(this.xCoord - 4, this.yCoord, this.zCoord - 1, Library.NEG_X),
            TilePort.PortDef.make(this.xCoord - 4, this.yCoord, this.zCoord + 0, Library.NEG_X),
            TilePort.PortDef.make(this.xCoord - 4, this.yCoord, this.zCoord + 1, Library.NEG_X),
            TilePort.PortDef.make(this.xCoord - 4, this.yCoord, this.zCoord + 2, Library.NEG_X),
            TilePort.PortDef.make(this.xCoord - 4, this.yCoord, this.zCoord + 3, Library.NEG_X),
            TilePort.PortDef.make(this.xCoord - 4, this.yCoord, this.zCoord + 4, Library.NEG_X, Library.POS_Z),
            TilePort.PortDef.make(this.xCoord - 3, this.yCoord, this.zCoord + 4, Library.POS_Z),
            TilePort.PortDef.make(this.xCoord - 2, this.yCoord, this.zCoord + 4, Library.POS_Z),
            TilePort.PortDef.make(this.xCoord - 1, this.yCoord, this.zCoord + 4, Library.POS_Z),
            TilePort.PortDef.make(this.xCoord + 0, this.yCoord, this.zCoord + 4, Library.POS_Z),
            TilePort.PortDef.make(this.xCoord + 1, this.yCoord, this.zCoord + 4, Library.POS_Z),
            TilePort.PortDef.make(this.xCoord + 2, this.yCoord, this.zCoord + 4, Library.POS_Z),
            TilePort.PortDef.make(this.xCoord + 3, this.yCoord, this.zCoord + 4, Library.POS_Z)
         };
      }

      return this.cachedPorts;
   }

   public boolean canLaunch() {
      return this.power >= 75000.0 && this.isMissileValid() && this.hasFuel();
   }

   @Override
   public boolean sendCommandEntity(Entity target) {
      return this.sendCommandPosition((int)Math.floor(target.posX), this.yCoord, (int)Math.floor(target.posZ));
   }

   @Override
   public boolean sendCommandPosition(int x, int y, int z) {
      if (!this.canLaunch()) {
         return false;
      } else {
         this.launchTo(x, z);
         return true;
      }
   }

   public void launchFromDesignator() {
      if (this.slots[1] != null && this.slots[1].getItem() instanceof IDesignatorItem) {
         IDesignatorItem designator = (IDesignatorItem)this.slots[1].getItem();
         if (designator.isReady(this.worldObj, this.slots[1], this.xCoord, this.yCoord, this.zCoord)) {
            Vec3 coords = designator.getCoords(this.worldObj, this.slots[1], this.xCoord, this.yCoord, this.zCoord);
            int tX = (int)Math.floor(coords.xCoord);
            int tZ = (int)Math.floor(coords.zCoord);
            this.launchTo(tX, tZ);
         }
      }
   }

   public void launchTo(int tX, int tZ) {
      this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:weapon.missileTakeOff", 10.0F, 1.0F);
      ItemCustomMissilePart chip = (ItemCustomMissilePart)Item.getItemById(ItemCustomMissile.readFromNBT(this.slots[0], "chip"));
      float c = (Float)chip.attributes[0];
      float f = 1.0F;
      if (getStruct(this.slots[0]).fins != null) {
         ItemCustomMissilePart fins = (ItemCustomMissilePart)Item.getItemById(ItemCustomMissile.readFromNBT(this.slots[0], "stability"));
         f = (Float)fins.attributes[0];
      }

      Vec3 target = Vec3.createVectorHelper(this.xCoord - tX, 0.0, this.zCoord - tZ);
      target.xCoord *= c * f;
      target.zCoord *= c * f;
      target.rotateAroundY(this.worldObj.rand.nextFloat() * 360.0F);
      EntityMissileCustom missile = new EntityMissileCustom(
         this.worldObj, this.xCoord + 0.5F, this.yCoord + 2.5F, this.zCoord + 0.5F, tX + (int)target.xCoord, tZ + (int)target.zCoord, getStruct(this.slots[0])
      );
      this.worldObj.spawnEntityInWorld(missile);
      this.subtractFuel();
      this.slots[0] = null;
   }

   private boolean hasFuel() {
      return this.solidState() != 0 && this.liquidState() != 0 && this.oxidizerState() != 0;
   }

   private void subtractFuel() {
      MissileStruct multipart = getStruct(this.slots[0]);
      if (multipart != null && multipart.fuselage != null) {
         ItemCustomMissilePart fuselage = multipart.fuselage;
         float f = (Float)fuselage.attributes[1];
         int fuel = (int)f;
         switch ((ItemCustomMissilePart.FuelType)fuselage.attributes[0]) {
            case KEROSENE:
               this.tanks[0].setFill(this.tanks[0].getFill() - fuel);
               this.tanks[1].setFill(this.tanks[1].getFill() - fuel);
               break;
            case HYDROGEN:
               this.tanks[0].setFill(this.tanks[0].getFill() - fuel);
               this.tanks[1].setFill(this.tanks[1].getFill() - fuel);
               break;
            case XENON:
               this.tanks[0].setFill(this.tanks[0].getFill() - fuel);
               break;
            case BALEFIRE:
               this.tanks[0].setFill(this.tanks[0].getFill() - fuel);
               this.tanks[1].setFill(this.tanks[1].getFill() - fuel);
               break;
            case SOLID:
               this.solid -= fuel;
         }

         this.power = (long)(this.power - 75000.0);
      }
   }

   public static MissileStruct getStruct(ItemStack stack) {
      return ItemCustomMissile.getStruct(stack);
   }

   public boolean isMissileValid() {
      MissileStruct multipart = getStruct(this.slots[0]);
      if (multipart != null && multipart.fuselage != null) {
         ItemCustomMissilePart fuselage = multipart.fuselage;
         return fuselage.top == this.padSize;
      } else {
         return false;
      }
   }

   public boolean hasDesignator() {
      return this.slots[1] != null
         && this.slots[1].getItem() instanceof IDesignatorItem
         && ((IDesignatorItem)this.slots[1].getItem()).isReady(this.worldObj, this.slots[1], this.xCoord, this.yCoord, this.zCoord);
   }

   public int solidState() {
      MissileStruct multipart = getStruct(this.slots[0]);
      if (multipart != null && multipart.fuselage != null) {
         ItemCustomMissilePart fuselage = multipart.fuselage;
         if ((ItemCustomMissilePart.FuelType)fuselage.attributes[0] == ItemCustomMissilePart.FuelType.SOLID) {
            return this.solid >= (Integer)fuselage.attributes[1] ? 1 : 0;
         } else {
            return -1;
         }
      } else {
         return -1;
      }
   }

   public int liquidState() {
      MissileStruct multipart = getStruct(this.slots[0]);
      if (multipart != null && multipart.fuselage != null) {
         ItemCustomMissilePart fuselage = multipart.fuselage;
         switch ((ItemCustomMissilePart.FuelType)fuselage.attributes[0]) {
            case KEROSENE:
            case HYDROGEN:
            case XENON:
            case BALEFIRE:
               if (this.tanks[0].getFill() >= (Float)fuselage.attributes[1]) {
                  return 1;
               }

               return 0;
            default:
               return -1;
         }
      } else {
         return -1;
      }
   }

   public int oxidizerState() {
      MissileStruct multipart = getStruct(this.slots[0]);
      if (multipart != null && multipart.fuselage != null) {
         ItemCustomMissilePart fuselage = multipart.fuselage;
         switch ((ItemCustomMissilePart.FuelType)fuselage.attributes[0]) {
            case KEROSENE:
            case HYDROGEN:
            case BALEFIRE:
               if (this.tanks[1].getFill() >= (Float)fuselage.attributes[1]) {
                  return 1;
               }

               return 0;
            case XENON:
            default:
               return -1;
         }
      } else {
         return -1;
      }
   }

   public void updateTypes() {
      MissileStruct multipart = getStruct(this.slots[0]);
      if (multipart != null && multipart.fuselage != null) {
         ItemCustomMissilePart fuselage = multipart.fuselage;
         switch ((ItemCustomMissilePart.FuelType)fuselage.attributes[0]) {
            case KEROSENE:
               this.tanks[0].setTankType(Fluids.KEROSENE);
               this.tanks[1].setTankType(Fluids.PEROXIDE);
               break;
            case HYDROGEN:
               this.tanks[0].setTankType(Fluids.HYDROGEN);
               this.tanks[1].setTankType(Fluids.OXYGEN);
               break;
            case XENON:
               this.tanks[0].setTankType(Fluids.XENON);
               break;
            case BALEFIRE:
               this.tanks[0].setTankType(Fluids.BALEFIRE);
               this.tanks[1].setTankType(Fluids.PEROXIDE);
         }
      }
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:power", "VAL:solid", "VAL:fuel", "VAL:oxidizer", "VAL:canlaunch", "FUN:launch", "FUN:launch!entity", "FUN:launch!x:z"};
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:power".equals(name)) {
         return "" + this.power;
      } else if ("VAL:solid".equals(name)) {
         return "" + this.solid;
      } else if ("VAL:fuel".equals(name)) {
         return "" + this.tanks[0].getFill();
      } else if ("VAL:oxidizer".equals(name)) {
         return "" + this.tanks[1].getFill();
      } else if ("VAL:canlaunch".equals(name)) {
         return this.canLaunch() ? "1" : "0";
      } else {
         return null;
      }
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:launch".equals(name)) {
         switch (params.length) {
            case 0:
               if (this.canLaunch()) {
                  this.launchFromDesignator();
               }

               return null;
            case 1:
               if (this.canLaunch()) {
                  Entity entity = this.worldObj.getEntityByID(IRORInteractive.parseInt(params[0]));
                  if (entity != null && entity.isEntityAlive()) {
                     this.launchTo((int)Math.floor(entity.posX), (int)Math.floor(entity.posZ));
                  }
               }

               return null;
            case 2:
               if (this.canLaunch()) {
                  this.launchTo(IRORInteractive.parseInt(params[0]), IRORInteractive.parseInt(params[1]));
               }

               return null;
         }
      }

      return null;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      NBTTagList list = nbt.getTagList("items", 10);
      this.tanks[0].readFromNBT(nbt, "fuel");
      this.tanks[1].readFromNBT(nbt, "oxidizer");
      this.solid = nbt.getInteger("solidfuel");
      this.power = nbt.getLong("power");
      this.padSize = ItemCustomMissilePart.PartSize.values()[nbt.getInteger("padSize")];
      this.slots = new ItemStack[this.getSizeInventory()];

      for (int i = 0; i < list.tagCount(); i++) {
         NBTTagCompound nbt1 = list.getCompoundTagAt(i);
         byte b0 = nbt1.getByte("slot");
         if (b0 >= 0 && b0 < this.slots.length) {
            this.slots[b0] = ItemStack.loadItemStackFromNBT(nbt1);
         }
      }

      this.customName = nbt.getString("name");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      NBTTagList list = new NBTTagList();
      this.tanks[0].writeToNBT(nbt, "fuel");
      this.tanks[1].writeToNBT(nbt, "oxidizer");
      nbt.setInteger("solidfuel", this.solid);
      nbt.setLong("power", this.power);
      nbt.setInteger("padSize", this.padSize.ordinal());

      for (int i = 0; i < this.slots.length; i++) {
         if (this.slots[i] != null) {
            NBTTagCompound nbt1 = new NBTTagCompound();
            nbt1.setByte("slot", (byte)i);
            this.slots[i].writeToNBT(nbt1);
            list.appendTag(nbt1);
         }
      }

      nbt.setTag("items", list);
      if (this.customName != null) {
         nbt.setString("name", this.customName);
      }
   }

   public int[] getAccessibleSlotsFromSide(int p_94128_1_) {
      return access;
   }

   public boolean canInsertItem(int i, ItemStack itemStack, int j) {
      return this.isItemValidForSlot(i, itemStack);
   }

   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return false;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public void setPower(long i) {
      this.power = i;
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public long getMaxPower() {
      return 100000L;
   }

   @Override
   public long transferPower(long power) {
      this.power += power;
      if (this.power > this.getMaxPower()) {
         long overshoot = this.power - this.getMaxPower();
         this.power = this.getMaxPower();
         return overshoot;
      } else {
         return 0L;
      }
   }

   @Override
   public boolean canConnect(ForgeDirection dir) {
      return dir != ForgeDirection.UP && dir != ForgeDirection.DOWN && dir != ForgeDirection.UNKNOWN;
   }

   @Override
   public boolean canConnect(FluidType type, ForgeDirection dir) {
      return dir != ForgeDirection.UP && dir != ForgeDirection.DOWN && dir != ForgeDirection.UNKNOWN;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return this.tanks;
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_custom_launch_pad";
   }

   @Callback
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getEnergyInfo(Context context, Arguments args) {
      return new Object[]{this.getPower(), this.getMaxPower()};
   }

   @Callback
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getContents(Context context, Arguments args) {
      return new Object[]{
         this.tanks[0].getFill(),
         this.tanks[0].getMaxFill(),
         this.tanks[0].getTankType().getUnlocalizedName(),
         this.tanks[1].getFill(),
         this.tanks[1].getMaxFill(),
         this.tanks[1].getTankType().getUnlocalizedName(),
         this.solid,
         100000
      };
   }

   @Callback
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getLaunchInfo(Context context, Arguments args) {
      return new Object[]{this.canLaunch(), this.isMissileValid(), this.hasDesignator(), this.hasFuel()};
   }

   @Callback
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getCoords(Context context, Arguments args) {
      if (this.slots[1] == null || !(this.slots[1].getItem() instanceof IDesignatorItem)) {
         return new Object[]{false, "Designator not found"};
      } else if (this.slots[1].stackTagCompound != null) {
         int xCoord2 = this.slots[1].stackTagCompound.getInteger("xCoord");
         int zCoord2 = this.slots[1].stackTagCompound.getInteger("zCoord");
         return new Object[]{xCoord2, zCoord2};
      } else {
         return new Object[]{false};
      }
   }

   @Callback
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setCoords(Context context, Arguments args) {
      if (this.slots[1] != null && this.slots[1].getItem() instanceof IDesignatorItem) {
         this.slots[1].stackTagCompound = new NBTTagCompound();
         this.slots[1].stackTagCompound.setInteger("xCoord", args.checkInteger(0));
         this.slots[1].stackTagCompound.setInteger("zCoord", args.checkInteger(1));
         return new Object[]{true};
      } else {
         return new Object[]{false, "Designator not found"};
      }
   }

   @Callback
   @Method(
      modid = "OpenComputers"
   )
   public Object[] launch(Context context, Arguments args) {
      if (this.canLaunch()) {
         this.launchFromDesignator();
         return new Object[]{true};
      } else {
         return new Object[]{false};
      }
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String[] methods() {
      return new String[]{"getEnergyInfo", "getContents", "getLaunchInfo", "getCoords", "setCoords", "launch"};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public Object[] invoke(String method, Context context, Arguments args) throws Exception {
      switch (method) {
         case "getEnergyInfo":
            return this.getEnergyInfo(context, args);
         case "getContents":
            return this.getContents(context, args);
         case "getLaunchInfo":
            return this.getLaunchInfo(context, args);
         case "getCoords":
            return this.getCoords(context, args);
         case "setCoords":
            return this.setCoords(context, args);
         case "launch":
            return this.launch(context, args);
         default:
            throw new NoSuchMethodException();
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerLaunchTable(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineLaunchTable(player.inventory, this);
   }
}
