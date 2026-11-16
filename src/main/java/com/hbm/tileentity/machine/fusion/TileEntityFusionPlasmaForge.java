package com.hbm.tileentity.machine.fusion;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.container.ContainerMachinePlasmaForge;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIMachinePlasmaForge;
import com.hbm.inventory.recipes.PlasmaForgeRecipe;
import com.hbm.items.ModItems;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.module.machine.ModuleMachinePlasma;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.uninos.GenNode;
import com.hbm.uninos.INetworkProvider;
import com.hbm.uninos.UniNodespace;
import com.hbm.uninos.networkproviders.PlasmaNetworkProvider;
import com.hbm.util.BobMathUtil;
import com.hbm.util.Tuple;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityFusionPlasmaForge
   extends TileEntityMachineBase
   implements IFusionPowerReceiver,
   IEnergyReceiverMK2,
   IFluidStandardReceiverMK2,
   IControlReceiver,
   IGUIProvider,
   IRORValueProvider {
   public FluidTank inputTank;
   public long power;
   public long maxPower = 10000000L;
   public boolean didProcess;
   public float plasmaRed;
   public float plasmaGreen;
   public float plasmaBlue;
   public long plasmaEnergy;
   public long plasmaEnergySync;
   public double neutronEnergy;
   protected GenNode receiverNode;
   protected GenNode providerNode;
   public boolean connected;
   public int booster;
   public int maxBooster;
   public int timeOffset = -1;
   public ModuleMachinePlasma plasmaModule;
   public double prevRing;
   public double ring;
   public double ringSpeed;
   public double ringTarget;
   public int ringDelay;
   public TileEntityFusionPlasmaForge.ForgeArm armStriker;
   public TileEntityFusionPlasmaForge.ForgeArm armJet;
   public static List<Tuple.Pair<RecipesCommon.AStack, Integer>> boosters = new ArrayList<>();
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;
   public static Random rand = new Random();
   public static double[][] strikerPositions = new double[][]{
      {20.0, -30.0, -20.0, 30.0}, {45.0, -80.0, 15.0, 30.0}, {30.0, -45.0, -10.0, 30.0}, {15.0, -20.0, -30.0, 30.0}, {0.0, 10.0, -55.0, 30.0}
   };
   public static double[][] jetPositions = new double[][]{
      {10.0, 45.0, -120.0}, {20.0, 45.0, -140.0}, {0.0, 30.0, -80.0}, {0.0, 40.0, -100.0}, {30.0, 50.0, -160.0}
   };
   public static Consumer<TileEntityFusionPlasmaForge.ForgeArm> STRIKER_STATE_MACHINE = arm -> {
      switch (arm.state) {
         case REPOSITION:
            if (arm.move()) {
               arm.actionDelay = 5;
               arm.state = TileEntityFusionPlasmaForge.ForgeArmState.EXTEND1;
               arm.targetAngles[4] = 0.5;
            }
            break;
         case RETIRE:
            for (int i = 0; i < arm.targetAngles.length; i++) {
               arm.targetAngles[i] = 0.0;
            }

            if (arm.move()) {
               arm.actionDelay = 10;
               arm.state = TileEntityFusionPlasmaForge.ForgeArmState.REPOSITION;
               choosePosition(arm, strikerPositions);
            }
            break;
         case EXTEND1:
            if (arm.move()) {
               arm.actionDelay = 0;
               arm.state = TileEntityFusionPlasmaForge.ForgeArmState.RETRACT1;
               arm.targetAngles[4] = 0.0;
               arm.playStrikerSound();
            }
            break;
         case RETRACT1:
            if (arm.move()) {
               arm.actionDelay = 0;
               arm.state = TileEntityFusionPlasmaForge.ForgeArmState.EXTEND2;
               arm.targetAngles[5] = 0.5;
            }
            break;
         case EXTEND2:
            if (arm.move()) {
               arm.actionDelay = 0;
               arm.state = TileEntityFusionPlasmaForge.ForgeArmState.RETRACT2;
               arm.targetAngles[5] = 0.0;
               arm.playStrikerSound();
            }
            break;
         case RETRACT2:
            if (arm.move()) {
               if (rand.nextInt(3) == 0) {
                  arm.actionDelay = 10;
                  arm.state = TileEntityFusionPlasmaForge.ForgeArmState.REPOSITION;
                  choosePosition(arm, strikerPositions);
               } else {
                  arm.actionDelay = 5;
                  arm.state = TileEntityFusionPlasmaForge.ForgeArmState.EXTEND1;
                  arm.targetAngles[4] = 0.5;
               }
            }
      }
   };
   public static Consumer<TileEntityFusionPlasmaForge.ForgeArm> JET_STATE_MACHINE = arm -> {
      switch (arm.state) {
         case REPOSITION:
            if (arm.move()) {
               arm.actionDelay = 20 + rand.nextInt(3) * 10;
               arm.state = TileEntityFusionPlasmaForge.ForgeArmState.REPOSITION;
               choosePosition(arm, jetPositions);
            }
            break;
         case RETIRE:
            for (int i = 0; i < arm.targetAngles.length; i++) {
               arm.targetAngles[i] = 0.0;
            }

            if (arm.move()) {
               arm.actionDelay = 10;
               arm.state = TileEntityFusionPlasmaForge.ForgeArmState.REPOSITION;
               choosePosition(arm, jetPositions);
            }
      }
   };

   public TileEntityFusionPlasmaForge() {
      super(16);
      this.inputTank = new FluidTank(Fluids.NONE, 16000);
      this.plasmaModule = new ModuleMachinePlasma(0, this, this.slots).itemInput(3).itemOutput(15).fluidInput(this.inputTank);
      this.armStriker = new TileEntityFusionPlasmaForge.ForgeArm(TileEntityFusionPlasmaForge.ForgeArmType.STRIKER);
      this.armJet = new TileEntityFusionPlasmaForge.ForgeArm(TileEntityFusionPlasmaForge.ForgeArmType.JET);
   }

   @Override
   public String getName() {
      return "container.machinePlasmaForge";
   }

   @Override
   public boolean receivesFusionPower() {
      return true;
   }

   @Override
   public void receiveFusionPower(long fusionPower, double neutronPower, float r, float g, float b) {
      this.plasmaEnergy = fusionPower;
      this.neutronEnergy = neutronPower;
      this.plasmaRed = r;
      this.plasmaGreen = g;
      this.plasmaBlue = b;
   }

   @Override
   public void updateEntity() {
      if (this.maxPower <= 0L) {
         this.maxPower = 1000000L;
      }

      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.plasmaEnergySync = this.plasmaEnergy;
         this.plasmaEnergy = 0L;
         if (this.booster <= 0 && this.slots[2] != null) {
            for (Tuple.Pair<RecipesCommon.AStack, Integer> booster : boosters) {
               if (booster.getKey().matchesRecipe(this.slots[2], true)) {
                  this.maxBooster = this.booster = booster.getValue();
                  this.decrStackSize(2, 1);
                  break;
               }
            }
         }

         ForgeDirection rot = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getRotation(ForgeDirection.UP);
         if (this.receiverNode == null || this.receiverNode.expired) {
            this.receiverNode = this.createNode(PlasmaNetworkProvider.THE_PROVIDER, rot);
         }

         if (this.providerNode == null || this.providerNode.expired) {
            this.providerNode = this.createNode(PlasmaNetworkProvider.THE_PROVIDER, rot.getOpposite());
         }

         if (this.receiverNode != null && this.receiverNode.hasValidNet()) {
            this.receiverNode.net.addReceiver(this);
         }

         if (this.providerNode != null && this.providerNode.hasValidNet()) {
            this.providerNode.net.addProvider(this);
         }

         PlasmaForgeRecipe recipe = (PlasmaForgeRecipe)this.plasmaModule.getRecipe();
         if (recipe != null) {
            this.maxPower = recipe.power * 100L;
         }

         this.maxPower = BobMathUtil.max(this.power, this.maxPower, 100000L);
         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, this.maxPower);
         double speed = this.booster > 0 ? 4.0 : 1.0;
         double pow = 1.0;
         boolean ignition = recipe != null ? recipe.ignitionTemp <= this.plasmaEnergySync : true;
         this.plasmaModule.update(speed, pow, ignition, this.slots[1]);
         this.didProcess = this.plasmaModule.didProcess;
         if (this.plasmaModule.markDirty) {
            this.markDirty();
         }

         long powerReceived = (long)Math.ceil(this.plasmaEnergySync * 0.75);
         this.connected = false;
         if (this.providerNode != null && this.providerNode.hasValidNet() && !this.providerNode.net.receiverEntries.isEmpty()) {
            this.connected = true;
         }

         if (this.providerNode != null && this.providerNode.hasValidNet()) {
            for (Object o : this.providerNode.net.receiverEntries) {
               if (o instanceof IFusionPowerReceiver && powerReceived > 0L) {
                  ((IFusionPowerReceiver)o).receiveFusionPower(powerReceived, this.neutronEnergy, this.plasmaRed, this.plasmaGreen, this.plasmaBlue);
               }
            }
         }

         if (this.didProcess && this.booster > 0) {
            this.booster--;
         }

         this.neutronEnergy = 0.0;
         this.networkPackNT(100);
      } else {
         if (this.timeOffset == -1) {
            this.timeOffset = this.worldObj.rand.nextInt(30000);
         }

         this.armStriker.updateArm();
         this.armJet.updateArm();
         this.prevRing = this.ring;
         if (this.didProcess) {
            if (this.ring != this.ringTarget) {
               double ringDelta = Math.abs(this.ringTarget - this.ring);
               if (ringDelta <= this.ringSpeed) {
                  this.ring = this.ringTarget;
               }

               if (this.ringTarget > this.ring) {
                  this.ring = this.ring + this.ringSpeed;
               }

               if (this.ringTarget < this.ring) {
                  this.ring = this.ring - this.ringSpeed;
               }

               if (this.ringTarget == this.ring) {
                  double sub = this.ringTarget >= 360.0 ? -360.0 : 360.0;
                  this.ringTarget += sub;
                  this.ring += sub;
                  this.prevRing += sub;
                  this.ringDelay = 100 + this.worldObj.rand.nextInt(41);
               }
            } else {
               if (this.ringDelay > 0) {
                  this.ringDelay--;
               }

               if (this.ringDelay <= 0) {
                  this.ringTarget = this.ringTarget + (this.worldObj.rand.nextDouble() + 1.0) * 60.0 * (this.worldObj.rand.nextBoolean() ? -1 : 1);
                  this.ringSpeed = 2.5;
               }
            }
         }
      }
   }

   public GenNode createNode(INetworkProvider provider, ForgeDirection dir) {
      GenNode node = UniNodespace.getNode(this.worldObj, this.xCoord + dir.offsetX * 5, this.yCoord + 2, this.zCoord + dir.offsetZ * 5, provider);
      if (node != null) {
         return node;
      } else {
         node = new GenNode(provider, new BlockPos(this.xCoord + dir.offsetX * 5, this.yCoord + 2, this.zCoord + dir.offsetZ * 5))
            .setConnections(new DirPos(this.xCoord + dir.offsetX * 6, this.yCoord + 2, this.zCoord + dir.offsetZ * 6, dir));
         UniNodespace.createNode(this.worldObj, node);
         return node;
      }
   }

   @Override
   public void invalidate() {
      super.invalidate();
      if (!this.worldObj.isRemote) {
         if (this.receiverNode != null) {
            UniNodespace.destroyNode(this.worldObj, this.receiverNode);
         }

         if (this.providerNode != null) {
            UniNodespace.destroyNode(this.worldObj, this.providerNode);
         }
      }
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 5 - rot.offsetX * 2, this.yCoord, this.zCoord + dir.offsetZ * 5 - rot.offsetZ * 2, dir),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 5 - rot.offsetX * 1, this.yCoord, this.zCoord + dir.offsetZ * 5 - rot.offsetZ * 1, dir),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 5 + rot.offsetX * 0, this.yCoord, this.zCoord + dir.offsetZ * 5 + rot.offsetZ * 0, dir),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 5 + rot.offsetX * 1, this.yCoord, this.zCoord + dir.offsetZ * 5 + rot.offsetZ * 1, dir),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 5 + rot.offsetX * 2, this.yCoord, this.zCoord + dir.offsetZ * 5 + rot.offsetZ * 2, dir),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 5 - rot.offsetX * 2, this.yCoord, this.zCoord - dir.offsetZ * 5 - rot.offsetZ * 2, dir.getOpposite()
            ),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 5 - rot.offsetX * 1, this.yCoord, this.zCoord - dir.offsetZ * 5 - rot.offsetZ * 1, dir.getOpposite()
            ),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 5 + rot.offsetX * 0, this.yCoord, this.zCoord - dir.offsetZ * 5 + rot.offsetZ * 0, dir.getOpposite()
            ),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 5 + rot.offsetX * 1, this.yCoord, this.zCoord - dir.offsetZ * 5 + rot.offsetZ * 1, dir.getOpposite()
            ),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 5 + rot.offsetX * 2, this.yCoord, this.zCoord - dir.offsetZ * 5 + rot.offsetZ * 2, dir.getOpposite()
            )
         };
      }

      return this.cachedPorts;
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      this.inputTank.serialize(buf);
      buf.writeFloat(this.plasmaRed);
      buf.writeFloat(this.plasmaGreen);
      buf.writeFloat(this.plasmaBlue);
      buf.writeLong(this.plasmaEnergySync);
      buf.writeLong(this.power);
      buf.writeLong(this.maxPower);
      buf.writeBoolean(this.didProcess);
      buf.writeBoolean(this.connected);
      buf.writeInt(this.booster);
      buf.writeInt(this.maxBooster);
      this.plasmaModule.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.inputTank.deserialize(buf);
      this.plasmaRed = buf.readFloat();
      this.plasmaGreen = buf.readFloat();
      this.plasmaBlue = buf.readFloat();
      this.plasmaEnergySync = buf.readLong();
      this.power = buf.readLong();
      this.maxPower = buf.readLong();
      this.didProcess = buf.readBoolean();
      this.connected = buf.readBoolean();
      this.booster = buf.readInt();
      this.maxBooster = buf.readInt();
      this.plasmaModule.deserialize(buf);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.inputTank.readFromNBT(nbt, "i");
      this.power = nbt.getLong("power");
      this.maxPower = nbt.getLong("maxPower");
      this.booster = nbt.getInteger("booster");
      this.maxBooster = nbt.getInteger("maxBooster");
      this.plasmaModule.readFromNBT(nbt);
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.inputTank.writeToNBT(nbt, "i");
      nbt.setLong("power", this.power);
      nbt.setLong("maxPower", this.maxPower);
      nbt.setInteger("booster", this.booster);
      nbt.setInteger("maxBooster", this.maxBooster);
      this.plasmaModule.writeToNBT(nbt);
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      if (slot == 0) {
         return true;
      } else if (slot == 1 && stack.getItem() == ModItems.blueprints) {
         return true;
      } else if (this.plasmaModule.isItemValid(slot, stack)) {
         return true;
      } else {
         if (slot == 2) {
            for (Tuple.Pair<RecipesCommon.AStack, Integer> booster : boosters) {
               if (booster.getKey().matchesRecipe(stack, true)) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i == 15 || this.plasmaModule.isSlotClogged(i);
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15};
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
      return new FluidTank[]{this.inputTank};
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.inputTank};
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
            this.plasmaModule.setRecipe(selection, false);
            this.markChanged();
         }
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 5, this.yCoord, this.zCoord - 5, this.xCoord + 5, this.yCoord + 6, this.zCoord + 6);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachinePlasmaForge(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachinePlasmaForge(player.inventory, this);
   }

   public static void choosePosition(TileEntityFusionPlasmaForge.ForgeArm arm, double[][] positions) {
      double[] newPos = positions[rand.nextInt(positions.length)];

      for (int i = 0; i < newPos.length; i++) {
         arm.targetAngles[i] = newPos[i];
      }
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:progress", "VAL:recipe", "VAL:active", "VAL:booster", "VAL:plasma"};
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:progress".equals(name)) {
         return "" + (int)Math.round(this.plasmaModule.progress * 100.0);
      } else if ("VAL:recipe".equals(name)) {
         return this.plasmaModule.getRecipeName();
      } else if ("VAL:active".equals(name)) {
         return "" + (this.didProcess ? 1 : 0);
      } else if ("VAL:booster".equals(name)) {
         return "" + this.booster;
      } else {
         return "VAL:plasma".equals(name) ? "" + this.plasmaEnergy : null;
      }
   }

   static {
      boosters.add(new Tuple.Pair<>(new RecipesCommon.OreDictStack(OreDictManager.CO60.nugget()), 20));
      boosters.add(new Tuple.Pair<>(new RecipesCommon.OreDictStack(OreDictManager.CO60.billet()), 120));
      boosters.add(new Tuple.Pair<>(new RecipesCommon.OreDictStack(OreDictManager.CO60.ingot()), 200));
      boosters.add(new Tuple.Pair<>(new RecipesCommon.OreDictStack(OreDictManager.CO60.dust()), 200));
      boosters.add(new Tuple.Pair<>(new RecipesCommon.OreDictStack(OreDictManager.SR90.nugget()), 40));
      boosters.add(new Tuple.Pair<>(new RecipesCommon.OreDictStack(OreDictManager.SR90.dustTiny()), 40));
      boosters.add(new Tuple.Pair<>(new RecipesCommon.OreDictStack(OreDictManager.SR90.billet()), 240));
      boosters.add(new Tuple.Pair<>(new RecipesCommon.OreDictStack(OreDictManager.SR90.ingot()), 400));
      boosters.add(new Tuple.Pair<>(new RecipesCommon.OreDictStack(OreDictManager.SR90.dust()), 400));
      boosters.add(new Tuple.Pair<>(new RecipesCommon.OreDictStack(OreDictManager.AU198.nugget()), 60));
      boosters.add(new Tuple.Pair<>(new RecipesCommon.OreDictStack(OreDictManager.AU198.billet()), 360));
      boosters.add(new Tuple.Pair<>(new RecipesCommon.OreDictStack(OreDictManager.AU198.ingot()), 600));
      boosters.add(new Tuple.Pair<>(new RecipesCommon.OreDictStack(OreDictManager.AU198.dust()), 600));
      boosters.add(new Tuple.Pair<>(new RecipesCommon.OreDictStack(OreDictManager.I131.dustTiny()), 60));
      boosters.add(new Tuple.Pair<>(new RecipesCommon.OreDictStack(OreDictManager.I131.dust()), 600));
      boosters.add(new Tuple.Pair<>(new RecipesCommon.OreDictStack(OreDictManager.XE135.dustTiny()), 60));
      boosters.add(new Tuple.Pair<>(new RecipesCommon.OreDictStack(OreDictManager.XE135.dust()), 600));
      boosters.add(new Tuple.Pair<>(new RecipesCommon.OreDictStack(OreDictManager.CS137.dustTiny()), 50));
      boosters.add(new Tuple.Pair<>(new RecipesCommon.OreDictStack(OreDictManager.CS137.dust()), 500));
      boosters.add(new Tuple.Pair<>(new RecipesCommon.OreDictStack(OreDictManager.AT209.dust()), 1200));
   }

   public class ForgeArm {
      public TileEntityFusionPlasmaForge.ForgeArmType type;
      public TileEntityFusionPlasmaForge.ForgeArmState state = TileEntityFusionPlasmaForge.ForgeArmState.RETIRE;
      public double[] angles;
      public double[] prevAngles;
      public double[] targetAngles;
      public double[] speed;
      public int actionDelay = 0;

      public ForgeArm(TileEntityFusionPlasmaForge.ForgeArmType type) {
         this.type = type;
         this.angles = new double[type.angleCount];
         this.prevAngles = new double[type.angleCount];
         this.targetAngles = new double[type.angleCount];
         this.speed = new double[type.angleCount];

         for (int i = 0; i < this.speed.length; i++) {
            if (i < 3 || i == 4) {
               this.speed[i] = 15.0;
            }

            if (i == 3) {
               this.speed[i] = 15.0;
            }

            if (i > 4) {
               this.speed[i] = 0.5;
            }
         }
      }

      public void updateArm() {
         for (int i = 0; i < this.angles.length; i++) {
            this.prevAngles[i] = this.angles[i];
         }

         if (!this.didProcess()) {
            this.state = TileEntityFusionPlasmaForge.ForgeArmState.RETIRE;
         }

         if (this.state == TileEntityFusionPlasmaForge.ForgeArmState.RETIRE) {
            this.actionDelay = 0;
         }

         if (this.actionDelay > 0) {
            this.actionDelay--;
         } else {
            this.type.stateMachine.accept(this);
         }
      }

      public boolean didProcess() {
         return TileEntityFusionPlasmaForge.this.didProcess;
      }

      public boolean move() {
         boolean didMove = false;

         for (int i = 0; i < this.angles.length; i++) {
            if (this.angles[i] != this.targetAngles[i]) {
               didMove = true;
               double angle = this.angles[i];
               double target = this.targetAngles[i];
               double turn = this.speed[i];
               double delta = Math.abs(angle - target);
               if (delta <= turn) {
                  this.angles[i] = this.targetAngles[i];
               } else if (angle < target) {
                  this.angles[i] = this.angles[i] + turn;
               } else {
                  this.angles[i] = this.angles[i] - turn;
               }
            }
         }

         return !didMove;
      }

      public void playStrikerSound() {
         MainRegistry.proxy
            .playSoundClient(
               TileEntityFusionPlasmaForge.this.xCoord,
               TileEntityFusionPlasmaForge.this.yCoord,
               TileEntityFusionPlasmaForge.this.zCoord,
               "hbm:item.boltgun",
               TileEntityFusionPlasmaForge.this.getVolume(0.25F),
               1.25F
            );
      }

      public double[] getPositions(float interp) {
         double[] pos = new double[this.angles.length];

         for (int i = 0; i < pos.length; i++) {
            pos[i] = BobMathUtil.interp(this.prevAngles[i], this.angles[i], interp);
         }

         return pos;
      }
   }

   public static enum ForgeArmState {
      REPOSITION,
      EXTEND1,
      EXTEND2,
      RETRACT1,
      RETRACT2,
      RETIRE;
   }

   public static enum ForgeArmType {
      STRIKER(TileEntityFusionPlasmaForge.STRIKER_STATE_MACHINE, 6),
      JET(TileEntityFusionPlasmaForge.JET_STATE_MACHINE, 4);

      protected final int angleCount;
      protected final Consumer<TileEntityFusionPlasmaForge.ForgeArm> stateMachine;

      private ForgeArmType(Consumer<TileEntityFusionPlasmaForge.ForgeArm> stateMachine, int angleCount) {
         this.stateMachine = stateMachine;
         this.angleCount = angleCount;
      }
   }
}
