package com.hbm.tileentity.machine;

import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.container.ContainerBlastFurnace;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FluidTrait;
import com.hbm.inventory.gui.GUIBlastFurnace;
import com.hbm.inventory.recipes.BlastFurnaceRecipesNT;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipes;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.module.ModuleBurnTime;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.fauxpointtwelve.BlockPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.Random;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineBlastFurnace extends TileEntityMachineBase implements IFluidStandardTransceiverMK2, IGUIProvider, IFluidCopiable {
   public FluidTank[] tanks;
   public boolean isProgressing;
   public float progress;
   public float speed;
   public int fuel;
   public static final int FUEL_COAL = 1600;
   public static final int FUEL_RATE = 800;
   public static final int MAX_FUEL = 38400;
   public static final int FLUE_GAS = 8;
   public ModuleBurnTime burnModule = new ModuleBurnTime().setWoodHeatMod(0.0);
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityMachineBlastFurnace() {
      super(5);
      this.tanks = new FluidTank[2];
      this.tanks[0] = new FluidTank(Fluids.AIRBLAST, 4000);
      this.tanks[1] = new FluidTank(Fluids.FLUE, 1000);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + 1, this.yCoord, this.zCoord, Library.POS_X),
            TilePort.PortDef.make(this.xCoord - 1, this.yCoord, this.zCoord, Library.NEG_X),
            TilePort.PortDef.make(this.xCoord, this.yCoord, this.zCoord + 1, Library.POS_Z),
            TilePort.PortDef.make(this.xCoord, this.yCoord, this.zCoord - 1, Library.NEG_Z),
            TilePort.PortDef.make(this.xCoord + dir.offsetX, this.yCoord + 3, this.zCoord + dir.offsetZ, dir),
            TilePort.PortDef.make(this.xCoord + dir.offsetX, this.yCoord + 5, this.zCoord + dir.offsetZ, dir),
            TilePort.PortDef.make(this.xCoord, this.yCoord + 6, this.zCoord, Library.POS_Y)
         };
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.blastFurnace";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupFluidPorts(this.getPorts());
         this.updatePortFIFO();
         this.checkTilt(TileEntityLoadedBase.TiltType.CONFIG, false);
         if (this.slots[0] != null) {
            int capacity = 38400 - this.fuel;
            int burnValue = this.getBurnTime(this.slots[0]);
            if (burnValue > 0 && burnValue <= capacity) {
               this.fuel += burnValue;
               this.decrStackSize(0, 1);
            }
         }

         this.speed = 0.0F;
         GenericRecipe recipe = BlastFurnaceRecipesNT.INSTANCE.getRecipe(this.slots[1], this.slots[2]);
         if (!this.tilted && recipe != null && this.fuel >= 800 && this.hasQuantities(recipe) && this.canOutput(recipe)) {
            this.speed = MathHelper.clamp_float(1.0F + this.tanks[0].getFill() * 8.0F / this.tanks[0].getMaxFill(), 1.0F, 5.0F);
            this.isProgressing = true;
            this.progress = this.progress + this.speed / recipe.duration;
            if (this.progress >= 1.0F) {
               this.process(recipe);
               this.progress = 0.0F;
               this.fuel -= 800;
               this.tanks[1].setFill((int)(this.tanks[1].getFill() + 8.0F * (recipe.duration / this.speed)));
               if (this.tanks[1].getFill() > this.tanks[1].getMaxFill()) {
                  int spill = this.tanks[1].getFill() - this.tanks[1].getMaxFill();
                  this.tanks[1].getTankType().onFluidRelease(this.worldObj, this.xCoord, this.yCoord + 7, this.zCoord, this.tanks[1], spill);
                  FluidTrait.onRelease(
                     this.worldObj, this.xCoord, this.yCoord, this.zCoord, this.tanks[1].getTankType(), this.tanks[1], FluidTrait.FluidReleaseType.SPILL, spill
                  );
                  this.tanks[1].setFill(this.tanks[1].getMaxFill());
               }
            }

            if (this.worldObj.rand.nextInt(10) == 0 && !this.muffled) {
               this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "fire.fire", 1.0F, 0.5F + this.worldObj.rand.nextFloat() * 0.25F);
            }
         } else {
            this.isProgressing = false;
            this.progress = 0.0F;
         }

         if (this.tanks[0].getFill() > 0) {
            this.tanks[0].setFill((int)(this.tanks[0].getFill() * 0.95));
         }

         this.networkPackNT(100);
      } else if (this.worldObj.getBlock(this.xCoord, this.yCoord + 7, this.zCoord).isAir(this.worldObj, this.xCoord, this.yCoord + 7, this.zCoord)
         && this.isProgressing
         && this.worldObj.getTotalWorldTime() % 2L == 0L) {
         Random rand = this.worldObj.rand;
         this.worldObj
            .spawnParticle(
               "lava", this.xCoord + 0.25 + rand.nextDouble() * 0.5, this.yCoord + 7.25, this.zCoord + 0.25 + rand.nextDouble() * 0.5, 0.0, 0.0, 0.0
            );
         if (this.tanks[1].getFill() >= 1000
            && MainRegistry.proxy.me().getDistanceSq(this.xCoord + 0.5, this.yCoord + 7, this.zCoord + 0.5) < 10000.0
            && this.worldObj.getTotalWorldTime() % 2L == 0L) {
            NBTTagCompound fx = new NBTTagCompound();
            fx.setString("type", "tower");
            fx.setFloat("lift", 10.0F);
            fx.setFloat("base", 0.25F);
            fx.setFloat("max", 2.5F);
            fx.setInteger("life", 100 + this.worldObj.rand.nextInt(20));
            fx.setInteger("color", 2105376);
            fx.setDouble("posX", this.xCoord + 0.5);
            fx.setDouble("posY", this.yCoord + 7);
            fx.setDouble("posZ", this.zCoord + 0.5);
            MainRegistry.proxy.effectNT(fx);
         }
      }
   }

   public boolean hasQuantities(GenericRecipe recipe) {
      return recipe.inputItem[0].matchesRecipe(this.slots[1], false) && recipe.inputItem[1].matchesRecipe(this.slots[2], false)
         ? true
         : recipe.inputItem[0].matchesRecipe(this.slots[2], false) && recipe.inputItem[1].matchesRecipe(this.slots[1], false);
   }

   public boolean canOutput(GenericRecipe recipe) {
      for (int i = 0; i < recipe.outputItem.length; i++) {
         ItemStack slot = this.slots[3 + i];
         if (slot != null) {
            GenericRecipes.IOutput out = recipe.outputItem[i];
            if (out.possibleMultiOutput()) {
               return false;
            }

            ItemStack stack = out.collapse();
            if (stack.getItem() != slot.getItem()) {
               return false;
            }

            if (stack.getItemDamage() != slot.getItemDamage()) {
               return false;
            }

            if (stack.stackSize + slot.stackSize > stack.getMaxStackSize()) {
               return false;
            }
         }
      }

      return true;
   }

   public void process(GenericRecipe recipe) {
      for (int i = 0; i < recipe.outputItem.length; i++) {
         GenericRecipes.IOutput out = recipe.outputItem[i];
         ItemStack stack = out.collapse();
         if (this.slots[3 + i] != null) {
            this.slots[3 + i].stackSize = this.slots[3 + i].stackSize + stack.stackSize;
         } else {
            this.slots[3 + i] = stack;
         }
      }

      if (recipe.inputItem.length == 1) {
         if (recipe.inputItem[0].matchesRecipe(this.slots[1], false)) {
            this.decrStackSize(1, recipe.inputItem[0].stacksize);
         } else if (recipe.inputItem[0].matchesRecipe(this.slots[2], false)) {
            this.decrStackSize(2, recipe.inputItem[0].stacksize);
         }
      } else if (recipe.inputItem.length == 2) {
         if (recipe.inputItem[0].matchesRecipe(this.slots[1], false) && recipe.inputItem[1].matchesRecipe(this.slots[2], false)) {
            this.decrStackSize(1, recipe.inputItem[0].stacksize);
            this.decrStackSize(2, recipe.inputItem[1].stacksize);
         } else if (recipe.inputItem[0].matchesRecipe(this.slots[2], false) && recipe.inputItem[1].matchesRecipe(this.slots[1], false)) {
            this.decrStackSize(2, recipe.inputItem[0].stacksize);
            this.decrStackSize(1, recipe.inputItem[1].stacksize);
         }
      }
   }

   public int getBurnTime(ItemStack stack) {
      return stack.getItem().hasContainerItem(stack) ? 0 : this.burnModule.getBurnHeat(this.burnModule.getBurnTime(stack, 0.0), stack, 0.0);
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      return slot == 0 && this.getBurnTime(stack) > 0 ? true : slot == 1 || slot == 2;
   }

   @Override
   public boolean canInsertItem(int slot, ItemStack stack, int side) {
      if (slot != 1 && slot != 2) {
         return this.isItemValidForSlot(slot, stack);
      } else if (slot == 1 && this.slots[2] != null && stack.isItemEqual(this.slots[2])) {
         return false;
      } else if (slot == 2 && this.slots[1] != null && stack.isItemEqual(this.slots[1])) {
         return false;
      } else {
         for (GenericRecipe recipe : BlastFurnaceRecipesNT.INSTANCE.recipeOrderedList) {
            for (RecipesCommon.AStack input : recipe.inputItem) {
               if (input.matchesRecipe(stack, true)) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   @Override
   public boolean canExtractItem(int slot, ItemStack itemStack, int side) {
      return slot >= 3;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{1, 2, 0, 3, 4};
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(this.isProgressing);
      buf.writeFloat(this.progress);
      buf.writeFloat(this.speed);
      buf.writeInt(this.fuel);
      this.tanks[0].serialize(buf);
      this.tanks[1].serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.isProgressing = buf.readBoolean();
      this.progress = buf.readFloat();
      this.speed = buf.readFloat();
      this.fuel = buf.readInt();
      this.tanks[0].deserialize(buf);
      this.tanks[1].deserialize(buf);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.progress = nbt.getFloat("progress");
      this.fuel = nbt.getInteger("fuel");
      this.tanks[0].readFromNBT(nbt, "t0");
      this.tanks[1].readFromNBT(nbt, "t1");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setFloat("progress", this.progress);
      nbt.setInteger("fuel", this.fuel);
      this.tanks[0].writeToNBT(nbt, "t0");
      this.tanks[1].writeToNBT(nbt, "t1");
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 7, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerBlastFurnace(player.inventory, this);
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIBlastFurnace(player.inventory, this);
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0]};
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tanks[1]};
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public long getProviderSpeed(FluidType type, int pressure) {
      return Math.max(this.tanks[1].getFill() * 50 / this.tanks[1].getMaxFill(), 8);
   }

   @Override
   public FluidTank getTankToPaste() {
      return null;
   }

   @Override
   public int getFloorCount() {
      return 4;
   }

   @Override
   public BlockPos getFloorPosFromIndex(int index) {
      return this.standardFloor3x3(index);
   }
}
