package com.hbm.tileentity.machine;

import api.hbm.tile.IInfoProviderEC;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.ReactorResearch;
import com.hbm.handler.CompatHandler;
import com.hbm.inventory.container.ContainerMachineReactorBreeding;
import com.hbm.inventory.gui.GUIMachineReactorBreeding;
import com.hbm.inventory.recipes.BreederRecipes;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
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
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityMachineReactorBreeding
   extends TileEntityMachineBase
   implements SimpleComponent,
   IGUIProvider,
   IInfoProviderEC,
   CompatHandler.OCComponent {
   public int flux;
   public float progress;
   private static final int[] slots_io = new int[]{0, 1};
   AxisAlignedBB bb = null;

   public TileEntityMachineReactorBreeding() {
      super(2);
   }

   @Override
   public String getName() {
      return "container.reactorBreeding";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.flux = 0;
         this.getInteractions();
         if (this.canProcess()) {
            this.progress = this.progress + 0.0025F * (this.flux / BreederRecipes.getOutput(this.slots[0]).flux);
            if (this.progress >= 1.0F) {
               this.progress = 0.0F;
               this.processItem();
               this.markDirty();
            }
         } else {
            this.progress = 0.0F;
         }

         this.networkPackNT(20);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeInt(this.flux);
      buf.writeFloat(this.progress);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.flux = buf.readInt();
      this.progress = buf.readFloat();
   }

   public void getInteractions() {
      for (byte d = 2; d < 6; d++) {
         ForgeDirection dir = ForgeDirection.getOrientation(d);
         Block b = this.worldObj.getBlock(this.xCoord + dir.offsetX, this.yCoord, this.zCoord + dir.offsetZ);
         if (b == ModBlocks.reactor_research) {
            int[] pos = ((ReactorResearch)ModBlocks.reactor_research)
               .findCore(this.worldObj, this.xCoord + dir.offsetX, this.yCoord, this.zCoord + dir.offsetZ);
            if (pos != null) {
               TileEntity tile = this.worldObj.getTileEntity(pos[0], pos[1], pos[2]);
               if (tile instanceof TileEntityReactorResearch) {
                  TileEntityReactorResearch reactor = (TileEntityReactorResearch)tile;
                  this.flux = this.flux + reactor.totalFlux;
               }
            }
         }
      }
   }

   public boolean canProcess() {
      if (this.slots[0] == null) {
         return false;
      } else {
         BreederRecipes.BreederRecipe recipe = BreederRecipes.getOutput(this.slots[0]);
         if (recipe == null) {
            return false;
         } else if (this.flux < recipe.flux) {
            return false;
         } else if (this.slots[1] == null) {
            return true;
         } else {
            return !this.slots[1].isItemEqual(recipe.output) ? false : this.slots[1].stackSize < this.slots[1].getMaxStackSize();
         }
      }
   }

   private void processItem() {
      if (this.canProcess()) {
         BreederRecipes.BreederRecipe rec = BreederRecipes.getOutput(this.slots[0]);
         if (rec == null) {
            return;
         }

         ItemStack itemStack = rec.output;
         if (this.slots[1] == null) {
            this.slots[1] = itemStack.copy();
         } else if (this.slots[1].isItemEqual(itemStack)) {
            this.slots[1].stackSize = this.slots[1].stackSize + itemStack.stackSize;
         }

         this.slots[0].stackSize--;
         if (this.slots[0].stackSize <= 0) {
            this.slots[0] = null;
         }
      }
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return slots_io;
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack itemStack) {
      return i == 0;
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i == 1;
   }

   public int getProgressScaled(int i) {
      return (int)(this.progress * i);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.flux = nbt.getInteger("flux");
      this.progress = nbt.getFloat("progress");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("flux", this.flux);
      nbt.setFloat("progress", this.progress);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord, this.yCoord, this.zCoord, this.xCoord + 1, this.yCoord + 3, this.zCoord + 1);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "breeding_reactor";
   }

   @Callback
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getFlux(Context context, Arguments args) {
      return new Object[]{this.flux};
   }

   @Callback
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getProgress(Context context, Arguments args) {
      return new Object[]{this.progress};
   }

   @Callback
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInfo(Context context, Arguments args) {
      return new Object[]{this.flux, this.progress};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineReactorBreeding(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineReactorBreeding(player.inventory, this);
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setInteger("flux", this.flux);
   }
}
