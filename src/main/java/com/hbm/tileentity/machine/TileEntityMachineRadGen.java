package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyProviderMK2;
import api.hbm.redstoneoverradio.IRORValueProvider;
import api.hbm.tile.IInfoProviderEC;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.container.ContainerMachineRadGen;
import com.hbm.inventory.gui.GUIMachineRadGen;
import com.hbm.items.ModItems;
import com.hbm.items.special.ItemWasteLong;
import com.hbm.items.special.ItemWasteShort;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.BufferUtil;
import com.hbm.util.Tuple;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineRadGen extends TileEntityMachineBase implements IEnergyProviderMK2, IGUIProvider, IInfoProviderEC, IRORValueProvider {
   public int[] progress = new int[12];
   public int[] maxProgress = new int[12];
   public int[] production = new int[12];
   public ItemStack[] processing = new ItemStack[12];
   protected int output;
   public long power;
   public static final long maxPower = 1000000L;
   public boolean isOn = false;
   protected TilePort.PortDef[] cachedPorts;
   public static final HashMap<RecipesCommon.ComparableStack, Tuple.Triplet<Integer, Integer, ItemStack>> fuels = new HashMap<>();

   public TileEntityMachineRadGen() {
      super(24);
   }

   @Override
   public String getName() {
      return "container.radGen";
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord - dir.offsetX * 3, this.yCoord, this.zCoord - dir.offsetZ * 3, dir.getOpposite())
         };
      }

      return this.cachedPorts;
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupPowerPorts(this.getPorts());
         this.updateAllPorts();
         this.providePower();
         this.output = 0;

         for (int i = 0; i < 12; i++) {
            if (this.processing[i] == null
               && this.slots[i] != null
               && this.getDurationFromItem(this.slots[i]) > 0
               && (
                  this.getOutputFromItem(this.slots[i]) == null
                     || this.slots[i + 12] == null
                     || this.getOutputFromItem(this.slots[i]).getItem() == this.slots[i + 12].getItem()
                        && this.getOutputFromItem(this.slots[i]).getItemDamage() == this.slots[i + 12].getItemDamage()
                        && this.getOutputFromItem(this.slots[i]).stackSize + this.slots[i + 12].stackSize <= this.slots[i + 12].getMaxStackSize()
               )) {
               this.progress[i] = 0;
               this.maxProgress[i] = this.getDurationFromItem(this.slots[i]);
               this.production[i] = this.getPowerFromItem(this.slots[i]);
               this.processing[i] = new ItemStack(this.slots[i].getItem(), 1, this.slots[i].getItemDamage());
               this.decrStackSize(i, 1);
               this.markDirty();
            }
         }

         this.isOn = false;

         for (int ix = 0; ix < 12; ix++) {
            if (this.processing[ix] != null) {
               this.isOn = true;
               this.power = this.power + this.production[ix];
               this.output = this.output + this.production[ix];
               this.progress[ix]++;
               if (this.progress[ix] >= this.maxProgress[ix]) {
                  this.progress[ix] = 0;
                  ItemStack out = this.getOutputFromItem(this.processing[ix]);
                  if (out != null) {
                     if (this.slots[ix + 12] == null) {
                        this.slots[ix + 12] = out;
                     } else {
                        this.slots[ix + 12].stackSize = this.slots[ix + 12].stackSize + out.stackSize;
                     }
                  }

                  this.processing[ix] = null;
                  this.markDirty();
               }
            }
         }

         if (this.power > 1000000L) {
            this.power = 1000000L;
         }

         this.networkPackNT(50);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      BufferUtil.writeIntArray(buf, this.progress);
      BufferUtil.writeIntArray(buf, this.maxProgress);
      BufferUtil.writeIntArray(buf, this.production);
      buf.writeLong(this.power);
      buf.writeBoolean(this.isOn);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.progress = BufferUtil.readIntArray(buf);
      this.maxProgress = BufferUtil.readIntArray(buf);
      this.production = BufferUtil.readIntArray(buf);
      this.power = buf.readLong();
      this.isOn = buf.readBoolean();
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.progress = nbt.getIntArray("progress");
      if (this.progress.length != 12) {
         this.progress = new int[12];
      } else {
         this.maxProgress = nbt.getIntArray("maxProgress");
         this.production = nbt.getIntArray("production");
         this.power = nbt.getLong("power");
         this.isOn = nbt.getBoolean("isOn");
         NBTTagList list = nbt.getTagList("progressing", 10);

         for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound nbt1 = list.getCompoundTagAt(i);
            byte b0 = nbt1.getByte("slot");
            if (b0 >= 0 && b0 < this.processing.length) {
               this.processing[b0] = ItemStack.loadItemStackFromNBT(nbt1);
            }
         }

         this.power = nbt.getLong("power");
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setIntArray("progress", this.progress);
      nbt.setIntArray("maxProgress", this.maxProgress);
      nbt.setIntArray("production", this.production);
      nbt.setLong("power", this.power);
      nbt.setBoolean("isOn", this.isOn);
      NBTTagList list = new NBTTagList();

      for (int i = 0; i < this.processing.length; i++) {
         if (this.processing[i] != null) {
            NBTTagCompound nbt1 = new NBTTagCompound();
            nbt1.setByte("slot", (byte)i);
            this.processing[i].writeToNBT(nbt1);
            list.appendTag(nbt1);
         }
      }

      nbt.setTag("progressing", list);
      nbt.setLong("power", this.power);
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack stack) {
      if (i < 12 && this.getDurationFromItem(stack) > 0) {
         if (this.slots[i] == null) {
            return true;
         } else {
            int size = this.slots[i].stackSize;

            for (int j = 0; j < 12; j++) {
               if (this.slots[j] == null) {
                  return false;
               }

               if (this.slots[j].getItem() == stack.getItem() && this.slots[j].getItemDamage() == stack.getItemDamage() && this.slots[j].stackSize < size) {
                  return false;
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int i) {
      return new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23};
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i >= 12;
   }

   private Tuple.Triplet<Integer, Integer, ItemStack> grabResult(ItemStack stack) {
      return fuels.get(new RecipesCommon.ComparableStack(stack).makeSingular());
   }

   private int getPowerFromItem(ItemStack stack) {
      Tuple.Triplet<Integer, Integer, ItemStack> result = this.grabResult(stack);
      return result == null ? 0 : result.getX();
   }

   private int getDurationFromItem(ItemStack stack) {
      Tuple.Triplet<Integer, Integer, ItemStack> result = this.grabResult(stack);
      return result == null ? 0 : result.getY();
   }

   private ItemStack getOutputFromItem(ItemStack stack) {
      Tuple.Triplet<Integer, Integer, ItemStack> result = this.grabResult(stack);
      if (result == null) {
         return null;
      } else {
         return result.getZ() == null ? null : result.getZ().copy();
      }
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public long getMaxPower() {
      return 1000000L;
   }

   @Override
   public void setPower(long i) {
      this.power = i;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineRadGen(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineRadGen(player.inventory, this);
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setDouble("output", this.output);
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{
         "VAL:state",
         "VAL:power",
         "VAL:output",
         "VAL:output1",
         "VAL:output2",
         "VAL:output3",
         "VAL:output4",
         "VAL:output5",
         "VAL:output6",
         "VAL:output7",
         "VAL:output8",
         "VAL:output9",
         "VAL:output10",
         "VAL:output11",
         "VAL:output12",
         "VAL:progress1",
         "VAL:progress2",
         "VAL:progress3",
         "VAL:progress4",
         "VAL:progress5",
         "VAL:progress6",
         "VAL:progress7",
         "VAL:progress8",
         "VAL:progress9",
         "VAL:progress10",
         "VAL:progress11",
         "VAL:progress12"
      };
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:state".equals(name)) {
         return this.isOn ? "1" : "0";
      } else if ("VAL:power".equals(name)) {
         return "" + this.power;
      } else if ("VAL:output".equals(name)) {
         return "" + this.output;
      } else {
         for (int i = 0; i < 12; i++) {
            if (("VAL:output" + (i + 1)).equals(name)) {
               return "" + this.production[i];
            }

            if (("VAL:progress" + (i + 1)).equals(name)) {
               return "" + this.progress[i] * 100 / Math.max(this.maxProgress[i], 1);
            }
         }

         return null;
      }
   }

   static {
      for (int i = 0; i < ItemWasteShort.WasteClass.values().length; i++) {
         fuels.put(
            new RecipesCommon.ComparableStack(ModItems.nuclear_waste_short, 1, i),
            new Tuple.Triplet<>(1500, 36000, new ItemStack(ModItems.nuclear_waste_short_depleted, 1, i))
         );
         fuels.put(
            new RecipesCommon.ComparableStack(ModItems.nuclear_waste_short_tiny, 1, i),
            new Tuple.Triplet<>(150, 3600, new ItemStack(ModItems.nuclear_waste_short_depleted_tiny, 1, i))
         );
      }

      for (int i = 0; i < ItemWasteLong.WasteClass.values().length; i++) {
         fuels.put(
            new RecipesCommon.ComparableStack(ModItems.nuclear_waste_long, 1, i),
            new Tuple.Triplet<>(500, 144000, new ItemStack(ModItems.nuclear_waste_long_depleted, 1, i))
         );
         fuels.put(
            new RecipesCommon.ComparableStack(ModItems.nuclear_waste_long_tiny, 1, i),
            new Tuple.Triplet<>(50, 14400, new ItemStack(ModItems.nuclear_waste_long_depleted_tiny, 1, i))
         );
      }

      fuels.put(new RecipesCommon.ComparableStack(ModItems.scrap_nuclear), new Tuple.Triplet<>(50, 6000, null));
      fuels.put(new RecipesCommon.ComparableStack(ModItems.gem_rad), new Tuple.Triplet<>(25000, 36000, new ItemStack(Items.diamond)));
   }
}
