package com.hbm.tileentity.machine.pile;

import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.CompatHandler;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemPileRodMK2;
import com.hbm.util.Compat;
import com.hbm.util.EnumUtil;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import io.netty.buffer.ByteBuf;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityPileLoader extends TileEntityPileDeviceBase implements ISidedInventory, IRORValueProvider, SimpleComponent, CompatHandler.OCComponent {
   public double syncLevel;
   public double level;
   public double lastLevel;
   public int turnProgress;
   public static final double SPEED = 0.14285714285714285;
   public boolean loading = false;
   public int delay = 0;
   public ItemStack syncStack;
   public ItemStack stack;
   public boolean wasRedstone;
   public ItemStack channelStack;
   public double channelDepletion;
   public double channelTemp;

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         ForgeDirection dir = this.getOrientation();
         TileEntityPileCore.PileChannel fuelChan = null;
         this.channelStack = null;
         this.channelDepletion = 0.0;
         this.channelTemp = 0.0;
         int x = this.xCoord - dir.offsetX;
         int y = this.yCoord;
         int z = this.zCoord - dir.offsetZ;
         if (this.worldObj.getBlock(x, y, z) == ModBlocks.pile_block && this.worldObj.getBlockMetadata(x, y, z) == 3) {
            TileEntity tile = Compat.getTileStandard(this.worldObj, x, y, z);
            if (tile instanceof TileEntityPileBaseMK2) {
               TileEntityPileBaseMK2 pile = (TileEntityPileBaseMK2)tile;
               TileEntityPileCore core = pile.getCore();
               if (core != null) {
                  fuelChan = core.getFuelChannel(x, y, z);
                  if (fuelChan != null) {
                     this.chanNum = core.getFuelChannelNum(fuelChan);
                     this.channelStack = fuelChan.rods[fuelChan.rods.length - 1];
                     this.channelDepletion = ItemPileRodMK2.getDepletionPercent(this.channelStack);
                     this.channelTemp = fuelChan.heat;
                  }
               }
            }
         }

         boolean redstone = this.worldObj
            .getIndirectPowerOutput(this.xCoord + dir.offsetX, this.yCoord, this.zCoord + dir.offsetZ, dir.getOpposite().ordinal());
         if (redstone && !this.wasRedstone && this.delay <= 0 && this.level <= 0.0) {
            this.loading = true;
         }

         this.wasRedstone = redstone;
         if (this.delay > 0) {
            this.delay--;
         } else if (this.loading) {
            if (this.level == 0.0) {
               this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, "hbm:weapon.reload.boltOpen", this.getVolume(1.0F), 1.0F);
            }

            this.level += 0.14285714285714285;
            if (this.level >= 1.0) {
               this.level = 1.0;
               this.loading = false;
               this.delay = 5;
            }
         } else {
            if (this.level == 1.0) {
               this.worldObj
                  .playSoundEffect(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, "hbm:weapon.reload.boltOpen", this.getVolume(1.0F), 0.75F);
               if (fuelChan != null) {
                  fuelChan.loadItem(this.stack);
                  this.setInventorySlotContents(0, null);
               }
            }

            if (this.level > 0.0) {
               this.level -= 0.14285714285714285;
               if (this.level < 0.0) {
                  this.level = 0.0;
               }
            }
         }

         this.networkPackNT(35);
      } else {
         this.lastLevel = this.level;
         if (this.turnProgress > 0) {
            this.level = this.level + (this.syncLevel - this.level) / this.turnProgress;
            this.turnProgress--;
         } else {
            this.level = this.syncLevel;
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeDouble(this.level);
      if (this.stack != null) {
         buf.writeInt(Item.getIdFromItem(this.stack.getItem()));
         buf.writeShort(this.stack.getItemDamage());
      } else {
         buf.writeInt(-1);
      }

      if (this.channelStack != null) {
         buf.writeInt(Item.getIdFromItem(this.channelStack.getItem()));
         buf.writeShort(this.channelStack.getItemDamage());
      } else {
         buf.writeInt(-1);
      }

      buf.writeDouble(this.channelDepletion);
      buf.writeDouble(this.channelTemp);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      double lastSync = this.syncLevel;
      this.syncLevel = buf.readDouble();
      int itemId = buf.readInt();
      if (itemId != -1) {
         this.syncStack = new ItemStack(Item.getItemById(itemId), 1, buf.readShort());
      } else {
         this.syncStack = null;
      }

      int chanId = buf.readInt();
      if (chanId != -1) {
         this.channelStack = new ItemStack(Item.getItemById(chanId), 1, buf.readShort());
      } else {
         this.channelStack = null;
      }

      this.channelDepletion = buf.readDouble();
      this.channelTemp = buf.readDouble();
      if (this.syncLevel != lastSync) {
         this.turnProgress = 2;
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.loading = nbt.getBoolean("loading");
      this.level = nbt.getDouble("level");
      this.delay = nbt.getInteger("delay");
      this.wasRedstone = nbt.getBoolean("redstone");
      if (nbt.hasKey("stack")) {
         this.stack = ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("stack"));
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("loading", this.loading);
      nbt.setDouble("level", this.level);
      nbt.setInteger("delay", this.delay);
      nbt.setBoolean("wasRedstone", this.wasRedstone);
      if (this.stack != null) {
         NBTTagCompound stackTag = new NBTTagCompound();
         this.stack.writeToNBT(stackTag);
         nbt.setTag("stack", stackTag);
      }
   }

   public static boolean isItemLoadable(ItemStack stack) {
      return stack.getItem() == ModItems.pile_rod;
   }

   public ItemStack decrStackSize(int slot, int amount) {
      if (amount == 1 && this.stack != null) {
         ItemStack ret = this.stack.copy();
         this.setInventorySlotContents(0, null);
         return ret;
      } else {
         return null;
      }
   }

   public void setInventorySlotContents(int slot, ItemStack stack) {
      this.stack = stack;
      this.markDirty();
   }

   public int getSizeInventory() {
      return 1;
   }

   public ItemStack getStackInSlot(int slot) {
      return this.stack;
   }

   public ItemStack getStackInSlotOnClosing(int slot) {
      return null;
   }

   public String getInventoryName() {
      return "NULL";
   }

   public boolean hasCustomInventoryName() {
      return false;
   }

   public int getInventoryStackLimit() {
      return 1;
   }

   public boolean isUseableByPlayer(EntityPlayer player) {
      return false;
   }

   public void openInventory() {
   }

   public void closeInventory() {
   }

   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{0};
   }

   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      return isItemLoadable(stack);
   }

   public boolean canInsertItem(int slot, ItemStack stack, int side) {
      return isItemLoadable(stack);
   }

   public boolean canExtractItem(int slot, ItemStack stack, int side) {
      return false;
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:meta", "VAL:depletion", "VAL:deppercent", "VAL:lifetime", "VAL:temp"};
   }

   @Override
   public String provideRORValue(String name) {
      if (name.equals("VAL:meta")) {
         return this.channelStack == null ? "-1" : this.channelStack.getItemDamage() + "";
      } else if (name.equals("VAL:deppercent")) {
         return "" + (int)Math.round(this.channelDepletion);
      } else if (name.equals("VAL:depletion")) {
         return this.channelStack == null ? "0" : "" + (int)Math.round(ItemPileRodMK2.getDepletionPercent(this.channelStack));
      } else if (name.equals("VAL:lifetime")) {
         if (this.channelStack == null) {
            return "0";
         } else {
            ItemPileRodMK2.EnumPileRod rod = EnumUtil.grabEnumSafely(ItemPileRodMK2.EnumPileRod.class, this.channelStack.getItemDamage());
            return "" + (int)Math.round(rod.life);
         }
      } else {
         return name.equals("VAL:temp") ? "" + (int)Math.round(this.channelTemp) : null;
      }
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_pile_loader";
   }

   @Callback(
      direct = true,
      doc = "function():number -- Returns channel temperature"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getTemp(Context context, Arguments args) {
      return new Object[]{this.channelTemp};
   }

   @Callback(
      direct = true,
      doc = "function():number -- Returns fuel depletion"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getDepletion(Context context, Arguments args) {
      return this.channelStack == null ? new Object[]{0} : new Object[]{this.channelDepletion};
   }

   @Callback(
      direct = true,
      doc = "function():number -- Returns fuel lifetime"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getLifetime(Context context, Arguments args) {
      if (this.channelStack == null) {
         return new Object[]{0};
      } else {
         ItemPileRodMK2.EnumPileRod rod = EnumUtil.grabEnumSafely(ItemPileRodMK2.EnumPileRod.class, this.channelStack.getItemDamage());
         return new Object[]{rod.life};
      }
   }

   @Callback(
      direct = true,
      doc = "function():number -- Returns fuel type"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getType(Context context, Arguments args) {
      return this.channelStack == null ? new Object[]{-1} : new Object[]{this.channelStack.getItemDamage()};
   }

   @Callback(
      direct = true,
      doc = "function():number -- Returns fuel type that will be loaded"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getLoadingType(Context context, Arguments args) {
      return this.stack == null ? new Object[]{-1} : new Object[]{this.stack.getItemDamage()};
   }

   @Callback(
      direct = true,
      doc = "function():boolean -- Fuel loading state"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] isLoading(Context context, Arguments args) {
      return new Object[]{this.loading};
   }

   @Callback(
      direct = true,
      limit = 4,
      doc = "function() -- Load fuel"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] load(Context context, Arguments args) {
      if (this.delay <= 0 && this.level <= 0.0) {
         this.loading = true;
      }

      return new Object[0];
   }
}
