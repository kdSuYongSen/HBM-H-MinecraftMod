package com.hbm.tileentity.machine;

import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.blocks.ModBlocks;
import com.hbm.entity.projectile.EntityShrapnel;
import com.hbm.handler.CompatHandler;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerWatz;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Heatable;
import com.hbm.inventory.gui.GUIWatz;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemWatzPellet;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.Compat;
import com.hbm.util.EnumUtil;
import com.hbm.util.function.Function;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityWatz
   extends TileEntityMachineBase
   implements IFluidStandardTransceiverMK2,
   IControlReceiver,
   IGUIProvider,
   IFluidCopiable,
   CompatHandler.OCComponent,
   IRORValueProvider {
   public FluidTank[] tanks;
   public FluidTank[] sharedTanks;
   public int heat;
   public double fluxLastBase;
   public double fluxLastReaction;
   public double fluxDisplay;
   public boolean isOn;
   public boolean isLocked = false;
   public ItemStack[] locks;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;
   public static final String[] ROR = new String[]{"VAL:heat", "VAL:flux", "VAL:mud", "VAL:coolant_hot", "VAL:coolant_cold"};

   public TileEntityWatz() {
      super(24);
      this.locks = new ItemStack[this.slots.length];
      this.tanks = new FluidTank[3];
      this.tanks[0] = new FluidTank(Fluids.COOLANT, 64000);
      this.tanks[1] = new FluidTank(Fluids.COOLANT_HOT, 64000);
      this.tanks[2] = new FluidTank(Fluids.WATZ, 64000);
      this.resetSharedTanks();
   }

   @Override
   public String getName() {
      return "container.watz";
   }

   protected void resetSharedTanks() {
      this.sharedTanks = new FluidTank[3];
      this.sharedTanks[0] = new FluidTank(Fluids.COOLANT, 64000);
      this.sharedTanks[1] = new FluidTank(Fluids.COOLANT_HOT, 64000);
      this.sharedTanks[2] = new FluidTank(Fluids.WATZ, 64000);
      this.sharedTanks[0].setFill(this.tanks[0].getFill());
      this.sharedTanks[1].setFill(this.tanks[1].getFill());
      this.sharedTanks[2].setFill(this.tanks[2].getFill());
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + 2, this.yCoord, this.zCoord, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord - 2, this.yCoord, this.zCoord, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord, this.yCoord, this.zCoord + 2, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord, this.yCoord, this.zCoord - 2, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord, this.yCoord, this.zCoord, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord + 2, this.yCoord + 2, this.zCoord, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord - 2, this.yCoord + 2, this.zCoord, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord, this.yCoord + 2, this.zCoord + 2, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord, this.yCoord + 2, this.zCoord - 2, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord, this.yCoord + 2, this.zCoord, Library.POS_Y)
         };
      }

      return this.cachedPorts;
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupFluidPorts(this.getPorts());
         this.updatePortFIFO();
         this.resetSharedTanks();
      }

      if (!this.worldObj.isRemote && !this.updateLock()) {
         boolean turnedOn = this.worldObj.getBlock(this.xCoord, this.yCoord + 3, this.zCoord) == ModBlocks.watz_pump
            && this.worldObj.getIndirectPowerLevelTo(this.xCoord, this.yCoord + 5, this.zCoord, 0) > 0;
         List<TileEntityWatz> segments = new ArrayList<>();
         segments.add(this);

         for (int y = this.yCoord - 3; y >= 0; y -= 3) {
            TileEntity tile = Compat.getTileStandard(this.worldObj, this.xCoord, y, this.zCoord);
            if (!(tile instanceof TileEntityWatz)) {
               break;
            }

            segments.add((TileEntityWatz)tile);
         }

         FluidTank[] sharedTanks = new FluidTank[3];

         for (int i = 0; i < 3; i++) {
            sharedTanks[i] = new FluidTank(this.tanks[i].getTankType(), 0);
         }

         for (TileEntityWatz segment : segments) {
            segment.setupCoolant();

            for (int i = 0; i < 3; i++) {
               sharedTanks[i].changeTankSize(sharedTanks[i].getMaxFill() + segment.tanks[i].getMaxFill());
               sharedTanks[i].setFill(sharedTanks[i].getFill() + segment.tanks[i].getFill());
            }
         }

         for (int i = segments.size() - 1; i >= 0; i--) {
            TileEntityWatz segment = segments.get(i);
            segment.updateCoolant(sharedTanks);
         }

         this.updateReaction(null, sharedTanks, turnedOn);

         for (int i = 1; i < segments.size(); i++) {
            TileEntityWatz segment = segments.get(i);
            TileEntityWatz above = segments.get(i - 1);
            segment.updateReaction(above, sharedTanks, turnedOn);
         }

         for (TileEntityWatz segment : segments) {
            segment.sharedTanks[0] = sharedTanks[0];
            segment.sharedTanks[1] = sharedTanks[1];
            segment.sharedTanks[2] = sharedTanks[2];
            segment.isOn = turnedOn;
            segment.networkPackNT(25);
            segment.heat = (int)(segment.heat * 0.99);
         }

         for (int i = segments.size() - 1; i >= 0; i--) {
            TileEntityWatz segment = segments.get(i);

            for (int j = 0; j < 3; j++) {
               int min = Math.min(segment.tanks[j].getMaxFill(), sharedTanks[j].getFill());
               sharedTanks[j].setFill(sharedTanks[j].getFill() - min);
               segment.tanks[j].setFill(min);
            }
         }

         if (sharedTanks[2].getFill() > 0) {
            for (int x = -3; x <= 3; x++) {
               for (int y = 3; y < 6; y++) {
                  for (int z = -3; z <= 3; z++) {
                     this.worldObj.setBlock(this.xCoord + x, this.yCoord + y, this.zCoord + z, Blocks.air);
                  }
               }
            }

            this.disassemble();
            ChunkRadiationManager.proxy.incrementRad(this.worldObj, this.xCoord, this.yCoord + 1, this.zCoord, 1000.0F);
            this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 2, this.zCoord + 0.5, "hbm:block.rbmk_explosion", 50.0F, 1.0F);
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "rbmkmush");
            data.setFloat("scale", 5.0F);
            PacketDispatcher.wrapper
               .sendToAllAround(
                  new AuxParticlePacketNT(data, this.xCoord + 0.5, this.yCoord + 2, this.zCoord + 0.5),
                  new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 250.0)
               );
            MainRegistry.proxy.effectNT(data);
            return;
         }
      }
   }

   public void setupCoolant() {
      this.tanks[0].setTankType(Fluids.COOLANT);
      this.tanks[1].setTankType(this.tanks[0].getTankType().getTrait(FT_Heatable.class).getFirstStep().typeProduced);
   }

   public void updateCoolant(FluidTank[] tanks) {
      double coolingFactor = 0.2;
      double heatToUse = this.heat * coolingFactor;
      FT_Heatable trait = tanks[0].getTankType().getTrait(FT_Heatable.class);
      FT_Heatable.HeatingStep step = trait.getFirstStep();
      int heatCycles = (int)(heatToUse / step.heatReq);
      int coolCycles = tanks[0].getFill() / step.amountReq;
      int hotCycles = (tanks[1].getMaxFill() - tanks[1].getFill()) / step.amountProduced;
      int cycles = Math.min(heatCycles, Math.min(hotCycles, coolCycles));
      this.heat = this.heat - cycles * step.heatReq;
      tanks[0].setFill(tanks[0].getFill() - cycles * step.amountReq);
      tanks[1].setFill(tanks[1].getFill() + cycles * step.amountProduced);
   }

   public void updateReaction(TileEntityWatz above, FluidTank[] tanks, boolean turnedOn) {
      if (turnedOn) {
         List<ItemStack> pellets = new ArrayList<>();

         for (int i = 0; i < 24; i++) {
            ItemStack stack = this.slots[i];
            if (stack != null && stack.getItem() == ModItems.watz_pellet) {
               pellets.add(stack);
            }
         }

         double baseFlux = 0.0;

         for (ItemStack stack : pellets) {
            ItemWatzPellet.EnumWatzType type = EnumUtil.grabEnumSafely(ItemWatzPellet.EnumWatzType.class, stack.getItemDamage());
            baseFlux += type.passive;
         }

         double inputFlux = baseFlux + this.fluxLastReaction;
         double addedFlux = 0.0;
         double addedHeat = 0.0;

         for (ItemStack stack : pellets) {
            ItemWatzPellet.EnumWatzType type = EnumUtil.grabEnumSafely(ItemWatzPellet.EnumWatzType.class, stack.getItemDamage());
            Function burnFunc = type.burnFunc;
            Function heatDiv = type.heatDiv;
            if (burnFunc != null) {
               double div = heatDiv != null ? heatDiv.effonix(this.heat) : 1.0;
               double burn = burnFunc.effonix(inputFlux) / div;
               ItemWatzPellet.setYield(stack, ItemWatzPellet.getYield(stack) - burn);
               addedFlux += burn;
               addedHeat += type.heatEmission * burn;
               tanks[2].setFill(tanks[2].getFill() + (int)Math.round(type.mudContent * burn));
            }
         }

         for (ItemStack stackx : pellets) {
            ItemWatzPellet.EnumWatzType type = EnumUtil.grabEnumSafely(ItemWatzPellet.EnumWatzType.class, stackx.getItemDamage());
            Function absorbFunc = type.absorbFunc;
            if (absorbFunc != null) {
               double absorb = absorbFunc.effonix(baseFlux + this.fluxLastReaction);
               addedHeat += absorb;
               ItemWatzPellet.setYield(stackx, ItemWatzPellet.getYield(stackx) - absorb);
               tanks[2].setFill(tanks[2].getFill() + (int)Math.round(type.mudContent * absorb));
            }
         }

         this.heat = (int)(this.heat + addedHeat);
         this.fluxLastBase = baseFlux;
         this.fluxLastReaction = addedFlux;
      } else {
         this.fluxLastBase = 0.0;
         this.fluxLastReaction = 0.0;
      }

      for (int ix = 0; ix < 24; ix++) {
         ItemStack stackxx = this.slots[ix];
         if (stackxx != null && stackxx.getItem() == ModItems.watz_pellet && ItemWatzPellet.getEnrichment(stackxx) <= 0.0) {
            this.slots[ix] = new ItemStack(ModItems.watz_pellet_depleted, 1, stackxx.getItemDamage());
         }
      }

      if (above != null) {
         for (int ixx = 0; ixx < 24; ixx++) {
            ItemStack stackBottom = this.slots[ixx];
            ItemStack stackTop = above.slots[ixx];
            if (stackBottom == null && stackTop != null) {
               this.slots[ixx] = stackTop.copy();
               above.decrStackSize(ixx, stackTop.stackSize);
            }

            if (stackBottom != null && stackBottom.getItem() == ModItems.watz_pellet && stackTop != null && stackTop.getItem() == ModItems.watz_pellet_depleted
               )
             {
               ItemStack buf = stackTop.copy();
               above.slots[ixx] = stackBottom.copy();
               this.slots[ixx] = buf;
            }
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeInt(this.heat);
      buf.writeBoolean(this.isOn);
      buf.writeBoolean(this.isLocked);
      buf.writeDouble(this.fluxLastReaction + this.fluxLastBase);

      for (FluidTank tank : this.sharedTanks) {
         tank.serialize(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.heat = buf.readInt();
      this.isOn = buf.readBoolean();
      this.isLocked = buf.readBoolean();
      this.fluxDisplay = buf.readDouble();

      for (FluidTank tank : this.tanks) {
         tank.deserialize(buf);
      }
   }

   public boolean updateLock() {
      return Compat.getTileStandard(this.worldObj, this.xCoord, this.yCoord + 3, this.zCoord) instanceof TileEntityWatz;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      NBTTagList list = nbt.getTagList("locks", 10);

      for (int i = 0; i < list.tagCount(); i++) {
         NBTTagCompound nbt1 = list.getCompoundTagAt(i);
         byte b0 = nbt1.getByte("slot");
         if (b0 >= 0 && b0 < this.slots.length) {
            this.locks[b0] = ItemStack.loadItemStackFromNBT(nbt1);
         }
      }

      for (int ix = 0; ix < this.tanks.length; ix++) {
         this.tanks[ix].readFromNBT(nbt, "t" + ix);
      }

      this.heat = nbt.getInteger("heat");
      this.fluxLastBase = nbt.getDouble("lastFluxB");
      this.fluxLastReaction = nbt.getDouble("lastFluxR");
      this.isLocked = nbt.getBoolean("isLocked");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      NBTTagList list = new NBTTagList();

      for (int i = 0; i < this.locks.length; i++) {
         if (this.locks[i] != null) {
            NBTTagCompound nbt1 = new NBTTagCompound();
            nbt1.setByte("slot", (byte)i);
            this.locks[i].writeToNBT(nbt1);
            list.appendTag(nbt1);
         }
      }

      nbt.setTag("locks", list);

      for (int ix = 0; ix < this.tanks.length; ix++) {
         this.tanks[ix].writeToNBT(nbt, "t" + ix);
      }

      nbt.setInteger("heat", this.heat);
      nbt.setDouble("lastFluxB", this.fluxLastBase);
      nbt.setDouble("lastFluxR", this.fluxLastReaction);
      nbt.setBoolean("isLocked", this.isLocked);
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("lock")) {
         if (this.isLocked) {
            this.locks = new ItemStack[this.slots.length];
         } else {
            for (int i = 0; i < this.slots.length; i++) {
               this.locks[i] = this.slots[i];
            }
         }

         this.isLocked = !this.isLocked;
         this.markChanged();
      }
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack stack) {
      if (stack.getItem() != ModItems.watz_pellet) {
         return false;
      } else {
         return !this.isLocked
            ? true
            : this.locks[i] != null && this.locks[i].getItem() == stack.getItem() && this.locks[i].getItemDamage() == stack.getItemDamage();
      }
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23};
   }

   @Override
   public boolean canExtractItem(int i, ItemStack stack, int j) {
      return stack.getItem() != ModItems.watz_pellet;
   }

   @Override
   public int getInventoryStackLimit() {
      return 1;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 3, this.yCoord, this.zCoord - 3, this.xCoord + 4, this.yCoord + 3, this.zCoord + 4);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   private void disassemble() {
      int count = 20;
      Random rand = this.worldObj.rand;

      for (int i = 0; i < count * 5; i++) {
         EntityShrapnel shrapnel = new EntityShrapnel(this.worldObj);
         shrapnel.posX = this.xCoord + 0.5;
         shrapnel.posY = this.yCoord + 3;
         shrapnel.posZ = this.zCoord + 0.5;
         shrapnel.motionY = (rand.nextFloat() * 0.5 + 0.5) * (1 + count / (15 + rand.nextInt(21))) + rand.nextFloat() / 50.0F * count;
         shrapnel.motionX = rand.nextGaussian() * 1.0 * (1 + count / 100);
         shrapnel.motionZ = rand.nextGaussian() * 1.0 * (1 + count / 100);
         shrapnel.setWatz(true);
         this.worldObj.spawnEntityInWorld(shrapnel);
      }

      this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, ModBlocks.mud_block);
      this.worldObj.setBlock(this.xCoord, this.yCoord + 1, this.zCoord, ModBlocks.mud_block);
      this.worldObj.setBlock(this.xCoord, this.yCoord + 2, this.zCoord, ModBlocks.mud_block);
      this.setBrokenColumn(0, ModBlocks.watz_element, 0, 1, 0);
      this.setBrokenColumn(0, ModBlocks.watz_element, 0, 2, 0);
      this.setBrokenColumn(0, ModBlocks.watz_element, 0, 0, 1);
      this.setBrokenColumn(0, ModBlocks.watz_element, 0, 0, 2);
      this.setBrokenColumn(0, ModBlocks.watz_element, 0, -1, 0);
      this.setBrokenColumn(0, ModBlocks.watz_element, 0, -2, 0);
      this.setBrokenColumn(0, ModBlocks.watz_element, 0, 0, -1);
      this.setBrokenColumn(0, ModBlocks.watz_element, 0, 0, -2);
      this.setBrokenColumn(0, ModBlocks.watz_element, 0, 1, 1);
      this.setBrokenColumn(0, ModBlocks.watz_element, 0, 1, -1);
      this.setBrokenColumn(0, ModBlocks.watz_element, 0, -1, 1);
      this.setBrokenColumn(0, ModBlocks.watz_element, 0, -1, -1);
      this.setBrokenColumn(0, ModBlocks.watz_cooler, 0, 2, 1);
      this.setBrokenColumn(0, ModBlocks.watz_cooler, 0, 2, -1);
      this.setBrokenColumn(0, ModBlocks.watz_cooler, 0, 1, 2);
      this.setBrokenColumn(0, ModBlocks.watz_cooler, 0, -1, 2);
      this.setBrokenColumn(0, ModBlocks.watz_cooler, 0, -2, 1);
      this.setBrokenColumn(0, ModBlocks.watz_cooler, 0, -2, -1);
      this.setBrokenColumn(0, ModBlocks.watz_cooler, 0, 1, -2);
      this.setBrokenColumn(0, ModBlocks.watz_cooler, 0, -1, -2);

      for (int j = -1; j < 2; j++) {
         this.setBrokenColumn(1, ModBlocks.watz_end, 1, 3, j);
         this.setBrokenColumn(1, ModBlocks.watz_end, 1, j, 3);
         this.setBrokenColumn(1, ModBlocks.watz_end, 1, -3, j);
         this.setBrokenColumn(1, ModBlocks.watz_end, 1, j, -3);
      }

      this.setBrokenColumn(1, ModBlocks.watz_end, 1, 2, 2);
      this.setBrokenColumn(1, ModBlocks.watz_end, 1, 2, -2);
      this.setBrokenColumn(1, ModBlocks.watz_end, 1, -2, 2);
      this.setBrokenColumn(1, ModBlocks.watz_end, 1, -2, -2);

      for (EntityPlayer player : this.worldObj
         .getEntitiesWithinAABB(
            EntityPlayer.class,
            AxisAlignedBB.getBoundingBox(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5)
               .expand(50.0, 50.0, 50.0)
         )) {
         player.triggerAchievement(MainRegistry.achWatzBoom);
      }
   }

   private void setBrokenColumn(int minHeight, Block b, int meta, int x, int z) {
      int height = minHeight + this.worldObj.rand.nextInt(3 - minHeight);

      for (int i = 0; i < 3; i++) {
         if (i <= height) {
            this.worldObj.setBlock(this.xCoord + x, this.yCoord + i, this.zCoord + z, b, meta, 3);
         } else {
            this.worldObj.setBlock(this.xCoord + x, this.yCoord + i, this.zCoord + z, ModBlocks.mud_block);
         }
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerWatz(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIWatz(player.inventory, this);
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tanks[1], this.tanks[2]};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0]};
   }

   @Override
   public FluidTank getTankToPaste() {
      return null;
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "watz_reactor";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getHeat(Context context, Arguments args) {
      return new Object[]{this.heat};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getFlux(Context context, Arguments args) {
      return new Object[]{this.fluxLastBase + this.fluxLastReaction};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getCoolantInfo(Context context, Arguments args) {
      return new Object[]{this.tanks[0].getFill(), this.tanks[0].getMaxFill(), this.tanks[1].getFill(), this.tanks[1].getMaxFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getWasteInfo(Context context, Arguments args) {
      return new Object[]{this.tanks[2].getFill(), this.tanks[2].getMaxFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] isOn(Context context, Arguments args) {
      return new Object[]{this.isOn};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInfo(Context context, Arguments args) {
      return new Object[]{
         this.tanks[0].getFill(),
         this.tanks[0].getMaxFill(),
         this.tanks[1].getFill(),
         this.tanks[1].getMaxFill(),
         this.tanks[2].getFill(),
         this.tanks[2].getMaxFill(),
         this.heat,
         this.fluxLastBase + this.fluxLastReaction,
         this.isOn
      };
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String[] methods() {
      return new String[]{"getComponentName", "getHeat", "getFlux", "getCoolantInfo", "getWasteInfo", "isOn", "getInfo"};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public Object[] invoke(String method, Context context, Arguments args) throws Exception {
      switch (method) {
         case "getHeat":
            return this.getHeat(context, args);
         case "getFlux":
            return this.getFlux(context, args);
         case "getCoolantInfo":
            return this.getCoolantInfo(context, args);
         case "getWasteInfo":
            return this.getWasteInfo(context, args);
         case "isOn":
            return this.isOn(context, args);
         case "getInfo":
            return this.getInfo(context, args);
         default:
            throw new NoSuchMethodException();
      }
   }

   @Override
   public String[] getFunctionInfo() {
      return ROR;
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:heat".equals(name)) {
         return "" + this.heat;
      } else if ("VAL:flux".equals(name)) {
         return "" + (int)(this.fluxLastBase + this.fluxLastReaction);
      } else if ("VAL:mud".equals(name)) {
         return "" + this.tanks[2].getFill();
      } else if ("VAL:coolant_hot".equals(name)) {
         return "" + this.tanks[1].getFill();
      } else {
         return "VAL:coolant_cold".equals(name) ? "" + this.tanks[0].getFill() : null;
      }
   }
}
