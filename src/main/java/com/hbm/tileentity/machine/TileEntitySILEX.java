package com.hbm.tileentity.machine;

import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import api.hbm.tile.IInfoProviderEC;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.container.ContainerSILEX;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUISILEX;
import com.hbm.inventory.recipes.SILEXRecipes;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemFELCrystal;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.BufferUtil;
import com.hbm.util.InventoryUtil;
import com.hbm.util.WeightedRandomObject;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntitySILEX extends TileEntityMachineBase implements IFluidStandardReceiverMK2, IGUIProvider, IInfoProviderEC {
   public ItemFELCrystal.EnumWavelengths mode = ItemFELCrystal.EnumWavelengths.NULL;
   public boolean hasLaser;
   public FluidTank tank;
   public RecipesCommon.ComparableStack current;
   public int currentFill;
   public static final int maxFill = 16000;
   public int progress;
   public final int processTime = 100;
   protected TilePort.PortDef[] cachedPorts;
   public static final HashMap<FluidType, RecipesCommon.ComparableStack> fluidConversion = new HashMap<>();
   int loadDelay;
   public static final int PRIME = 137;
   public int recipeIndex = 0;

   public TileEntitySILEX() {
      super(11);
      this.tank = new FluidTank(Fluids.PEROXIDE, 16000);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + dir.offsetX, this.yCoord + 1, this.zCoord + dir.offsetZ, dir),
            TilePort.PortDef.make(this.xCoord - dir.offsetX, this.yCoord + 1, this.zCoord - dir.offsetZ, dir.getOpposite())
         };
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.machineSILEX";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupFluidPorts(this.getPorts());
         this.updatePortFIFO();
         this.tank.setType(1, 1, this.slots);
         this.tank.loadTank(2, 3, this.slots);
         this.loadFluid();
         if (!this.process()) {
            this.progress = 0;
         }

         this.dequeue();
         if (this.currentFill <= 0) {
            this.current = null;
         }

         this.networkPackNT(50);
         this.mode = ItemFELCrystal.EnumWavelengths.NULL;
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeInt(this.currentFill);
      buf.writeInt(this.progress);
      BufferUtil.writeString(buf, this.mode.toString());
      this.tank.serialize(buf);
      if (this.current != null) {
         buf.writeInt(Item.getIdFromItem(this.current.item));
         buf.writeInt(this.current.meta);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.currentFill = buf.readInt();
      this.progress = buf.readInt();
      this.mode = ItemFELCrystal.EnumWavelengths.valueOf(BufferUtil.readString(buf));
      this.tank.deserialize(buf);
      if (this.currentFill > 0) {
         this.current = new RecipesCommon.ComparableStack(Item.getItemById(buf.readInt()), 1, buf.readInt());
      } else {
         this.current = null;
      }
   }

   @Override
   public void handleButtonPacket(int value, int meta) {
      this.currentFill = 0;
      this.current = null;
   }

   public int getProgressScaled(int i) {
      return this.progress * i / 100;
   }

   public int getFluidScaled(int i) {
      return this.tank.getFill() * i / this.tank.getMaxFill();
   }

   public int getFillScaled(int i) {
      return this.currentFill * i / 16000;
   }

   private static void putFluid(FluidType fluid) {
      fluidConversion.put(fluid, new RecipesCommon.ComparableStack(ModItems.fluid_icon, 1, fluid.getID()));
   }

   public void loadFluid() {
      RecipesCommon.ComparableStack conv = fluidConversion.get(this.tank.getTankType());
      if (conv != null) {
         if (this.currentFill == 0) {
            this.current = conv.copy();
         }

         if (this.current != null && this.current.equals(conv)) {
            int toFill = Math.min(50, Math.min(16000 - this.currentFill, this.tank.getFill()));
            this.currentFill += toFill;
            this.tank.setFill(this.tank.getFill() - toFill);
         }
      } else {
         RecipesCommon.ComparableStack direct = new RecipesCommon.ComparableStack(ModItems.fluid_icon, 1, this.tank.getTankType().getID());
         if (SILEXRecipes.getOutput(direct.toStack()) != null) {
            if (this.currentFill == 0) {
               this.current = direct.copy();
            }

            if (this.current != null && this.current.equals(direct)) {
               int toFill = Math.min(50, Math.min(16000 - this.currentFill, this.tank.getFill()));
               this.currentFill += toFill;
               this.tank.setFill(this.tank.getFill() - toFill);
            }
         }
      }

      this.loadDelay++;
      if (this.loadDelay > 20) {
         this.loadDelay = 0;
      }

      if (this.loadDelay == 0
         && this.slots[0] != null
         && this.tank.getTankType() == Fluids.PEROXIDE
         && (this.current == null || this.current.equals(new RecipesCommon.ComparableStack(this.slots[0]).makeSingular()))) {
         SILEXRecipes.SILEXRecipe recipe = SILEXRecipes.getOutput(this.slots[0]);
         if (recipe == null) {
            return;
         }

         int load = recipe.fluidProduced;
         if (load <= 16000 - this.currentFill && load <= this.tank.getFill()) {
            this.currentFill += load;
            this.current = new RecipesCommon.ComparableStack(this.slots[0]).makeSingular();
            this.tank.setFill(this.tank.getFill() - load);
            this.decrStackSize(0, 1);
         }
      }
   }

   private boolean process() {
      if (this.current != null && this.currentFill > 0) {
         SILEXRecipes.SILEXRecipe recipe = SILEXRecipes.getOutput(this.current.toStack());
         if (recipe == null) {
            return false;
         } else if (recipe.laserStrength.ordinal() > this.mode.ordinal()) {
            return false;
         } else if (this.currentFill < recipe.fluidConsumed) {
            return false;
         } else if (this.slots[4] != null) {
            return false;
         } else {
            int progressSpeed = (int)Math.pow(2.0, this.mode.ordinal() - recipe.laserStrength.ordinal() + 1) / 2;
            this.progress += progressSpeed;
            if (this.progress >= 100) {
               this.currentFill = this.currentFill - recipe.fluidConsumed;
               int totalWeight = 0;

               for (WeightedRandomObject weighted : recipe.outputs) {
                  totalWeight += weighted.itemWeight;
               }

               this.recipeIndex = this.recipeIndex % Math.max(totalWeight, 1);
               int weight = 0;

               for (WeightedRandomObject weighted : recipe.outputs) {
                  weight += weighted.itemWeight;
                  if (this.recipeIndex < weight) {
                     this.slots[4] = weighted.asStack().copy();
                     break;
                  }
               }

               this.progress = 0;
               this.markDirty();
               this.recipeIndex += 137;
            }

            return true;
         }
      } else {
         return false;
      }
   }

   private void dequeue() {
      if (this.slots[4] != null) {
         for (int i = 5; i < 11; i++) {
            if (this.slots[i] != null
               && this.slots[i].stackSize < this.slots[i].getMaxStackSize()
               && InventoryUtil.doesStackDataMatch(this.slots[4], this.slots[i])) {
               this.slots[i].stackSize++;
               this.decrStackSize(4, 1);
               return;
            }
         }

         for (int ix = 5; ix < 11; ix++) {
            if (this.slots[ix] == null) {
               this.slots[ix] = this.slots[4].copy();
               this.slots[4] = null;
               return;
            }
         }
      }
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int p_94128_1_) {
      return new int[]{0, 5, 6, 7, 8, 9, 10};
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack itemStack) {
      return i == 0 ? SILEXRecipes.getOutput(itemStack) != null : false;
   }

   @Override
   public boolean canExtractItem(int slot, ItemStack itemStack, int side) {
      return slot >= 5;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.tank.readFromNBT(nbt, "tank");
      this.currentFill = nbt.getInteger("fill");
      this.recipeIndex = nbt.getInteger("recipeIndex");
      this.mode = ItemFELCrystal.EnumWavelengths.valueOf(nbt.getString("mode"));
      if (this.currentFill > 0) {
         this.current = new RecipesCommon.ComparableStack(Item.getItemById(nbt.getInteger("item")), 1, nbt.getInteger("meta"));
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.tank.writeToNBT(nbt, "tank");
      nbt.setInteger("fill", this.currentFill);
      nbt.setInteger("recipeIndex", this.recipeIndex);
      nbt.setString("mode", this.mode.toString());
      if (this.current != null) {
         nbt.setInteger("item", Item.getIdFromItem(this.current.item));
         nbt.setInteger("meta", this.current.meta);
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 3, this.zCoord + 2);
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerSILEX(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUISILEX(player.inventory, this);
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setBoolean("active", this.progress > 0);
      if (this.current == null) {
         data.setString("tank2", "N/A");
      } else {
         data.setString("tank2", String.format("%s: %s mB", this.current.toStack().getDisplayName(), this.currentFill));
      }
   }

   static {
      putFluid(Fluids.UF6);
      putFluid(Fluids.PUF6);
      putFluid(Fluids.DEATH);
   }
}
