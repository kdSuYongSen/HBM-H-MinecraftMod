package com.hbm.tileentity.machine;

import api.hbm.energymk2.IBatteryItem;
import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerMachineRockMill;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIMachineRockMill;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.ModItems;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.module.machine.ModuleMachineRockMill;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.BobMathUtil;
import com.hbm.util.Vec3NT;
import com.hbm.util.fauxpointtwelve.BlockPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class TileEntityMachineRockMill extends TileEntityMachineBase implements IEnergyReceiverMK2, IFluidStandardTransceiverMK2, IControlReceiver, IGUIProvider {
   public FluidTank[] inputTanks;
   public FluidTank[] outputTanks;
   public long power;
   public long maxPower = 2500L;
   public boolean didProcess = false;
   public float rotation;
   public float prevRotation;
   public float rotationSpeed = 0.0F;
   public static final float ACCELERATION = 0.1F;
   public static final float MAX_SPEED = 15.0F;
   public boolean frame = false;
   public ModuleMachineRockMill rockMillModule;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityMachineRockMill() {
      super(8);
      this.inputTanks = new FluidTank[1];
      this.outputTanks = new FluidTank[1];
      this.inputTanks[0] = new FluidTank(Fluids.NONE, 4000);
      this.outputTanks[0] = new FluidTank(Fluids.NONE, 4000);
      this.rockMillModule = new ModuleMachineRockMill(0, this, this.slots)
         .itemInput(2)
         .itemOutput(5)
         .fluidInput(this.inputTanks[0])
         .fluidOutput(this.outputTanks[0]);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + 2, this.yCoord, this.zCoord + 1, Library.POS_X),
            TilePort.PortDef.make(this.xCoord + 2, this.yCoord, this.zCoord - 1, Library.POS_X),
            TilePort.PortDef.make(this.xCoord - 2, this.yCoord, this.zCoord + 1, Library.NEG_X),
            TilePort.PortDef.make(this.xCoord - 2, this.yCoord, this.zCoord - 1, Library.NEG_X),
            TilePort.PortDef.make(this.xCoord + 1, this.yCoord, this.zCoord + 2, Library.POS_Z),
            TilePort.PortDef.make(this.xCoord - 1, this.yCoord, this.zCoord + 2, Library.POS_Z),
            TilePort.PortDef.make(this.xCoord + 1, this.yCoord, this.zCoord - 2, Library.NEG_Z),
            TilePort.PortDef.make(this.xCoord - 1, this.yCoord, this.zCoord - 2, Library.NEG_Z)
         };
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.machineRockMill";
   }

   @Override
   public void updateEntity() {
      if (this.maxPower <= 0L) {
         this.maxPower = 2500L;
      }

      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         GenericRecipe recipe = this.rockMillModule.getRecipe();
         if (recipe != null) {
            this.maxPower = recipe.power * 100L;
         }

         this.maxPower = BobMathUtil.max(this.power, this.maxPower, 2500L);
         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, this.maxPower);
         this.rockMillModule.update(1.0, 1.0, true, this.slots[1]);
         this.didProcess = this.rockMillModule.didProcess;
         if (this.rockMillModule.markDirty) {
            this.markDirty();
         }

         if (this.didProcess && (this.worldObj.getTotalWorldTime() + BlockPos.getIdentity(this.xCoord, this.yCoord, this.zCoord)) % 3L == 0L) {
            String sound = Blocks.stone.stepSound.getStepResourcePath();
            if (recipe != null && recipe.getIcon().getItem() instanceof ItemBlock && ((ItemBlock)recipe.getIcon().getItem()).field_150939_a != null) {
               sound = ((ItemBlock)recipe.getIcon().getItem()).field_150939_a.stepSound.getStepResourcePath();
            }

            this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 1.5, this.zCoord + 0.5, sound, this.getVolume(1.0F), 0.75F);
         }

         this.networkPackNT(100);
      } else {
         this.prevRotation = this.rotation;
         this.rotationSpeed = this.rotationSpeed + 0.1F * (this.didProcess ? 1 : -1);
         this.rotationSpeed = MathHelper.clamp_float(this.rotationSpeed, 0.0F, 15.0F);
         this.rotation = this.rotation + this.rotationSpeed;
         if (this.rotation >= 360.0F) {
            this.prevRotation -= 360.0F;
            this.rotation -= 360.0F;
         }

         if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
            this.frame = !this.worldObj.getBlock(this.xCoord, this.yCoord + 3, this.zCoord).isAir(this.worldObj, this.xCoord, this.yCoord + 3, this.zCoord);
         }

         if (this.didProcess && MainRegistry.proxy.me().getDistanceSq(this.xCoord + 0.5, this.yCoord + 1.5, this.zCoord + 0.5) < 1225.0) {
            GenericRecipe recipex = this.rockMillModule.getRecipe();
            Block block = Blocks.gravel;
            int meta = 0;
            if (recipex != null && recipex.getIcon().getItem() instanceof ItemBlock) {
               block = Block.getBlockFromItem(recipex.getIcon().getItem());
               meta = recipex.getIcon().getItemDamage();
            }

            Vec3NT vec = new Vec3NT(1.0, 0.0, 0.0);
            vec.rotateAroundYDeg(this.worldObj.rand.nextDouble() * 360.0);
            double speed = 0.125;
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "vanillaExt");
            data.setString("mode", "blockdust");
            data.setInteger("block", Block.getIdFromBlock(block));
            data.setByte("meta", (byte)meta);
            data.setDouble("mX", vec.xCoord * speed);
            data.setDouble("mY", vec.yCoord * speed - 0.1);
            data.setDouble("mZ", vec.zCoord * speed);
            data.setDouble("posX", this.xCoord + 0.5 + vec.xCoord * 2.25);
            data.setDouble("posY", this.yCoord + 1.5);
            data.setDouble("posZ", this.zCoord + 0.5 + vec.zCoord * 2.25);
            MainRegistry.proxy.effectNT(data);
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);

      for (FluidTank tank : this.inputTanks) {
         tank.serialize(buf);
      }

      for (FluidTank tank : this.outputTanks) {
         tank.serialize(buf);
      }

      buf.writeLong(this.power);
      buf.writeLong(this.maxPower);
      buf.writeBoolean(this.didProcess);
      this.rockMillModule.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);

      for (FluidTank tank : this.inputTanks) {
         tank.deserialize(buf);
      }

      for (FluidTank tank : this.outputTanks) {
         tank.deserialize(buf);
      }

      this.power = buf.readLong();
      this.maxPower = buf.readLong();
      this.didProcess = buf.readBoolean();
      this.rockMillModule.deserialize(buf);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.inputTanks[0].readFromNBT(nbt, "i0");
      this.outputTanks[0].readFromNBT(nbt, "o0");
      this.power = nbt.getLong("power");
      this.maxPower = nbt.getLong("maxPower");
      this.rockMillModule.readFromNBT(nbt);
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.inputTanks[0].writeToNBT(nbt, "i0");
      this.outputTanks[0].writeToNBT(nbt, "o0");
      nbt.setLong("power", this.power);
      nbt.setLong("maxPower", this.maxPower);
      this.rockMillModule.writeToNBT(nbt);
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      if (slot == 0) {
         return stack.getItem() instanceof IBatteryItem;
      } else {
         return slot == 1 && stack.getItem() == ModItems.blueprints ? true : this.rockMillModule.isItemValid(slot, stack);
      }
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i >= 5 && i <= 7 || this.rockMillModule.isSlotClogged(i);
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{2, 3, 4, 5, 6, 7};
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
      return this.maxPower;
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return this.inputTanks;
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return this.outputTanks;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.inputTanks[0], this.outputTanks[0]};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineRockMill(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineRockMill(player.inventory, this);
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("index") && data.hasKey("selection")) {
         int index = data.getInteger("index");
         String selection = data.getString("selection");
         if (index == 0) {
            this.rockMillModule.setRecipe(selection, false);
            this.markChanged();
         }
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 2, this.yCoord, this.zCoord - 2, this.xCoord + 3, this.yCoord + 3, this.zCoord + 3);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
