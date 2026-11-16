package com.hbm.tileentity.machine.rbmk;

import api.hbm.redstoneoverradio.IRORValueProvider;
import api.hbm.tile.IInfoProviderEC;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.rbmk.RBMKBase;
import com.hbm.blocks.machine.rbmk.RBMKRod;
import com.hbm.entity.projectile.EntityRBMKDebris;
import com.hbm.handler.CompatHandler;
import com.hbm.handler.neutron.NeutronNodeWorld;
import com.hbm.handler.neutron.NeutronStream;
import com.hbm.handler.neutron.RBMKNeutronHandler;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.inventory.container.ContainerRBMKRod;
import com.hbm.inventory.gui.GUIRBMKRod;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemRBMKRod;
import com.hbm.saveddata.satellites.SatelliteRayScan;
import com.hbm.util.BufferUtil;
import com.hbm.util.ParticleUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityRBMKRod
   extends TileEntityRBMKSlottedBase
   implements IRBMKFluxReceiver,
   IRBMKLoadable,
   IInfoProviderEC,
   SimpleComponent,
   CompatHandler.OCComponent,
   IRORValueProvider {
   public double fluxFastRatio;
   public double fluxQuantity;
   public double lastFluxQuantity;
   public double lastFluxRatio;
   public boolean hasRod;
   public int rodColor = 0;
   private String fuelYield;
   private String fuelXenon;
   private String fuelHeat;
   public static final ForgeDirection[] fluxDirs = new ForgeDirection[]{ForgeDirection.NORTH, ForgeDirection.EAST, ForgeDirection.SOUTH, ForgeDirection.WEST};
   private BlockPos pos;

   public TileEntityRBMKRod() {
      super(1);
   }

   @Override
   public String getName() {
      return "container.rbmkRod";
   }

   @Override
   public boolean isModerated() {
      return ((RBMKRod)this.getBlockType()).moderated;
   }

   @Override
   public int trackingRange() {
      return 25;
   }

   @Override
   public void receiveFlux(NeutronStream stream) {
      double fastFlux = this.fluxQuantity * this.fluxFastRatio;
      double fastFluxIn = stream.fluxQuantity * stream.fluxRatio;
      this.fluxQuantity = this.fluxQuantity + stream.fluxQuantity;
      this.fluxFastRatio = (fastFlux + fastFluxIn) / this.fluxQuantity;
   }

   public boolean coldEnoughForAutoloader() {
      return this.slots[0] != null && this.slots[0].getItem() instanceof ItemRBMKRod ? ItemRBMKRod.getHullHeat(this.slots[0]) <= 1000.0 : true;
   }

   public boolean coldEnoughForManual() {
      return this.slots[0] != null && this.slots[0].getItem() instanceof ItemRBMKRod ? ItemRBMKRod.getHullHeat(this.slots[0]) <= 200.0 : true;
   }

   @Override
   public void invalidate() {
      super.invalidate();
      if (this.slots[0] != null
         && this.slots[0].getItem() instanceof ItemRBMKRod
         && ItemRBMKRod.getHullHeat(this.slots[0]) >= 1500.0
         && !RBMKDials.getMeltdownsDisabled(this.worldObj)) {
         this.meltdown();
      }
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.slots[0] != null && this.slots[0].getItem() instanceof ItemRBMKRod) {
            if (this.fluxQuantity > 0.0 && this.worldObj.getTotalWorldTime() % 200L == 0L) {
               SatelliteRayScan.reportEvent(this.worldObj, this.xCoord, this.yCoord, this.zCoord, "NEUTRON_EMISSION", 300);
            }

            ItemRBMKRod rod = (ItemRBMKRod)this.slots[0].getItem();
            this.rodColor = rod.colorTint;
            double fluxRatioOut;
            double fluxQuantityOut;
            if (rod.specialFluxCurve) {
               fluxRatioOut = rod.fluxRatioOut(this.fluxFastRatio, ItemRBMKRod.getEnrichment(this.slots[0]));
               double fluxIn = rod.fluxFromRatio(this.fluxQuantity, this.fluxFastRatio);
               fluxQuantityOut = rod.burn(this.worldObj, this.slots[0], fluxIn);
            } else {
               IRBMKFluxReceiver.NType rType = rod.rType;
               if (rType == IRBMKFluxReceiver.NType.SLOW) {
                  fluxRatioOut = 0.0;
               } else {
                  fluxRatioOut = 1.0;
               }

               double fluxIn = this.fluxFromType(rod.nType);
               fluxQuantityOut = rod.burn(this.worldObj, this.slots[0], fluxIn);
            }

            rod.updateHeat(this.worldObj, this.slots[0], 1.0);
            this.heat = this.heat + rod.provideHeat(this.worldObj, this.slots[0], this.heat, 1.0);
            if (!this.hasLid()) {
               ChunkRadiationManager.proxy.incrementRad(this.worldObj, this.xCoord, this.yCoord, this.zCoord, (float)(this.fluxQuantity * 0.05F));
            }

            super.updateEntity();
            if (this.heat > this.maxHeat()) {
               if (RBMKDials.getMeltdownsDisabled(this.worldObj)) {
                  ParticleUtil.spawnGasFlame(
                     this.worldObj, this.xCoord + 0.5, this.yCoord + RBMKDials.getColumnHeight(this.worldObj) + 0.5, this.zCoord + 0.5, 0.0, 0.2, 0.0
                  );
               } else {
                  this.meltdown();
               }

               this.lastFluxRatio = 0.0;
               this.lastFluxQuantity = 0.0;
               this.fluxQuantity = 0.0;
               return;
            }

            if (this.heat > 10000.0) {
               this.heat = 10000.0;
            }

            this.lastFluxQuantity = this.fluxQuantity;
            this.lastFluxRatio = this.fluxFastRatio;
            this.fluxQuantity = 0.0;
            this.fluxFastRatio = 0.0;
            this.spreadFlux(fluxQuantityOut, fluxRatioOut);
            this.hasRod = true;
         } else {
            this.lastFluxRatio = 0.0;
            this.lastFluxQuantity = 0.0;
            this.fluxQuantity = 0.0;
            this.fluxFastRatio = 0.0;
            this.hasRod = false;
            super.updateEntity();
         }
      }
   }

   private double fluxFromType(IRBMKFluxReceiver.NType type) {
      double fastFlux = this.fluxQuantity * this.fluxFastRatio;
      double slowFlux = this.fluxQuantity * (1.0 - this.fluxFastRatio);
      switch (type) {
         case SLOW:
            return slowFlux + fastFlux * 0.5;
         case FAST:
            return fastFlux + slowFlux * 0.3;
         case ANY:
            return this.fluxQuantity;
         default:
            return 0.0;
      }
   }

   public void spreadFlux(double flux, double ratio) {
      if (this.pos == null) {
         this.pos = new BlockPos(this);
      }

      if (flux == 0.0) {
         NeutronNodeWorld.removeNode(this.worldObj, this.pos);
      } else {
         NeutronNodeWorld.StreamWorld streamWorld = NeutronNodeWorld.getOrAddWorld(this.worldObj);
         RBMKNeutronHandler.RBMKNeutronNode node = (RBMKNeutronHandler.RBMKNeutronNode)streamWorld.getNode(this.pos);
         if (node == null) {
            node = RBMKNeutronHandler.makeNode(streamWorld, this);
            streamWorld.addNode(node);
         }

         for (ForgeDirection dir : fluxDirs) {
            Vec3 neutronVector = Vec3.createVectorHelper(dir.offsetX, dir.offsetY, dir.offsetZ);
            new RBMKNeutronHandler.RBMKNeutronStream(node, neutronVector, flux, ratio);
         }
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      if (!nbt.hasKey("fluxFast") && !nbt.hasKey("fluxSlow")) {
         this.fluxQuantity = nbt.getDouble("fluxQuantity");
         this.fluxFastRatio = nbt.getDouble("fluxMod");
      } else {
         this.fluxQuantity = nbt.getDouble("fluxFast") + nbt.getDouble("fluxSlow");
         if (this.fluxQuantity > 0.0) {
            this.fluxFastRatio = nbt.getDouble("fluxFast") / this.fluxQuantity;
         } else {
            this.fluxFastRatio = 0.0;
         }
      }

      this.hasRod = nbt.getBoolean("hasRod");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      if (!diag) {
         nbt.setDouble("fluxQuantity", this.lastFluxQuantity);
         nbt.setDouble("fluxMod", this.lastFluxRatio);
      } else {
         nbt.setDouble("fluxSlow", this.fluxQuantity * (1.0 - this.fluxFastRatio));
         nbt.setDouble("fluxFast", this.fluxQuantity * this.fluxFastRatio);
      }

      nbt.setBoolean("hasRod", this.hasRod);
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeDouble(this.lastFluxQuantity);
      buf.writeDouble(this.lastFluxRatio);
      buf.writeBoolean(this.hasRod);
      buf.writeInt(this.rodColor);
      if (this.hasRod) {
         ItemRBMKRod rod = (ItemRBMKRod)this.slots[0].getItem();
         BufferUtil.writeString(buf, ItemRBMKRod.getYield(this.slots[0]) + " / " + rod.yield + " (" + ItemRBMKRod.getEnrichment(this.slots[0]) * 100.0 + "%)");
         BufferUtil.writeString(buf, ItemRBMKRod.getPoison(this.slots[0]) + "%");
         BufferUtil.writeString(
            buf,
            String.format("%.6f", ItemRBMKRod.getCoreHeat(this.slots[0]))
               + " / "
               + String.format("%.6f", ItemRBMKRod.getHullHeat(this.slots[0]))
               + " / "
               + String.format("%.2f", rod.meltingPoint)
         );
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.fluxQuantity = buf.readDouble();
      this.fluxFastRatio = buf.readDouble();
      this.hasRod = buf.readBoolean();
      this.rodColor = buf.readInt();
      if (this.hasRod) {
         this.fuelYield = BufferUtil.readString(buf);
         this.fuelXenon = BufferUtil.readString(buf);
         this.fuelHeat = BufferUtil.readString(buf);
      } else {
         this.fuelYield = this.fuelXenon = this.fuelHeat = null;
      }
   }

   @Override
   public void getDiagData(NBTTagCompound nbt) {
      diag = true;
      this.writeToNBT(nbt);
      diag = false;
      if (this.fuelYield != null && this.fuelXenon != null && this.fuelHeat != null) {
         nbt.setString("f_yield", this.fuelYield);
         nbt.setString("f_xenon", this.fuelXenon);
         nbt.setString("f_heat", this.fuelHeat);
      }
   }

   @Override
   public void onMelt(int reduce) {
      boolean moderated = this.isModerated();
      int h = RBMKDials.getColumnHeight(this.worldObj);
      reduce = MathHelper.clamp_int(reduce, 1, h);
      if (this.worldObj.rand.nextInt(3) == 0) {
         reduce++;
      }

      boolean corium = this.slots[0] != null && this.slots[0].getItem() instanceof ItemRBMKRod;
      if (corium && this.slots[0].getItem() == ModItems.rbmk_fuel_drx) {
         RBMKBase.digamma = true;
      }

      this.slots[0] = null;
      if (corium) {
         for (int i = h; i >= 0; i--) {
            this.worldObj.setBlock(this.xCoord, this.yCoord + i, this.zCoord, ModBlocks.corium_block, 5, 3);
            this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord + i, this.zCoord);
         }

         int count = 1 + this.worldObj.rand.nextInt(RBMKDials.getColumnHeight(this.worldObj));

         for (int i = 0; i < count; i++) {
            this.spawnDebris(EntityRBMKDebris.DebrisType.FUEL);
         }
      } else {
         this.standardMelt(reduce);
      }

      if (moderated) {
         int count = 2 + this.worldObj.rand.nextInt(2);

         for (int i = 0; i < count; i++) {
            this.spawnDebris(EntityRBMKDebris.DebrisType.GRAPHITE);
         }
      }

      this.spawnDebris(EntityRBMKDebris.DebrisType.ELEMENT);
      if (this.getBlockMetadata() == RBMKBase.DIR_NORMAL_LID.ordinal() + 10) {
         this.spawnDebris(EntityRBMKDebris.DebrisType.LID);
      }
   }

   @Override
   public RBMKNeutronHandler.RBMKType getRBMKType() {
      return RBMKNeutronHandler.RBMKType.ROD;
   }

   @Override
   public TileEntityRBMKConsole.ColumnType getConsoleType() {
      return TileEntityRBMKConsole.ColumnType.FUEL;
   }

   @Override
   public NBTTagCompound getNBTForConsole() {
      NBTTagCompound data = new NBTTagCompound();
      if (this.slots[0] != null && this.slots[0].getItem() instanceof ItemRBMKRod) {
         ItemRBMKRod rod = (ItemRBMKRod)this.slots[0].getItem();
         data.setDouble("enrichment", ItemRBMKRod.getEnrichment(this.slots[0]));
         data.setDouble("xenon", ItemRBMKRod.getPoison(this.slots[0]));
         data.setDouble("c_heat", ItemRBMKRod.getHullHeat(this.slots[0]));
         data.setDouble("c_coreHeat", ItemRBMKRod.getCoreHeat(this.slots[0]));
         data.setDouble("c_maxHeat", rod.meltingPoint);
      }

      return data;
   }

   @Override
   public boolean canLoad(ItemStack toLoad) {
      return toLoad != null && this.slots[0] == null;
   }

   @Override
   public void load(ItemStack toLoad) {
      this.slots[0] = toLoad.copy();
      this.markDirty();
   }

   @Override
   public boolean canUnload() {
      return this.slots[0] != null;
   }

   @Override
   public ItemStack provideNext() {
      return this.slots[0];
   }

   @Override
   public void unload() {
      this.slots[0] = null;
      this.markDirty();
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "rbmk_fuel_rod";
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
   public Object[] getFluxQuantity(Context context, Arguments args) {
      return new Object[]{this.lastFluxQuantity};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getFluxRatio(Context context, Arguments args) {
      return new Object[]{this.lastFluxRatio};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getDepletion(Context context, Arguments args) {
      return this.slots[0] != null && this.slots[0].getItem() instanceof ItemRBMKRod
         ? new Object[]{ItemRBMKRod.getEnrichment(this.slots[0])}
         : new Object[]{"N/A"};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getXenonPoison(Context context, Arguments args) {
      return this.slots[0] != null && this.slots[0].getItem() instanceof ItemRBMKRod ? new Object[]{ItemRBMKRod.getPoison(this.slots[0])} : new Object[]{"N/A"};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getCoreHeat(Context context, Arguments args) {
      return this.slots[0] != null && this.slots[0].getItem() instanceof ItemRBMKRod
         ? new Object[]{ItemRBMKRod.getCoreHeat(this.slots[0])}
         : new Object[]{"N/A"};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getSkinHeat(Context context, Arguments args) {
      return this.slots[0] != null && this.slots[0].getItem() instanceof ItemRBMKRod
         ? new Object[]{ItemRBMKRod.getHullHeat(this.slots[0])}
         : new Object[]{"N/A"};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getType(Context context, Arguments args) {
      return this.slots[0] != null && this.slots[0].getItem() instanceof ItemRBMKRod
         ? new Object[]{this.slots[0].getItem().getUnlocalizedName()}
         : new Object[]{"N/A"};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInfo(Context context, Arguments args) {
      List<Object> returnValues = new ArrayList<>();
      if (this.slots[0] != null && this.slots[0].getItem() instanceof ItemRBMKRod) {
         returnValues.add(ItemRBMKRod.getHullHeat(this.slots[0]));
         returnValues.add(ItemRBMKRod.getCoreHeat(this.slots[0]));
         returnValues.add(ItemRBMKRod.getEnrichment(this.slots[0]));
         returnValues.add(ItemRBMKRod.getPoison(this.slots[0]));
         returnValues.add(this.slots[0].getItem().getUnlocalizedName());
      } else {
         for (int i = 0; i < 5; i++) {
            returnValues.add("N/A");
         }
      }

      return new Object[]{
         this.heat,
         returnValues.get(0),
         returnValues.get(1),
         this.lastFluxQuantity,
         this.lastFluxRatio,
         returnValues.get(2),
         returnValues.get(3),
         returnValues.get(4),
         ((RBMKRod)this.getBlockType()).moderated,
         this.xCoord,
         this.yCoord,
         this.zCoord
      };
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getModerated(Context context, Arguments args) {
      return new Object[]{((RBMKRod)this.getBlockType()).moderated};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getCoordinates(Context context, Arguments args) {
      return new Object[]{this.xCoord, this.yCoord, this.zCoord};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerRBMKRod(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIRBMKRod(player.inventory, this);
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      if (this.slots[0] != null && this.slots[0].getItem() instanceof ItemRBMKRod) {
         data.setDouble("depletion", (1.0 - ItemRBMKRod.getEnrichment(this.slots[0])) * 100000.0 / 1000.0);
         data.setDouble("xenon", ItemRBMKRod.getPoison(this.slots[0]));
         data.setDouble("skin", ItemRBMKRod.getHullHeat(this.slots[0]));
         data.setDouble("c_heat", ItemRBMKRod.getCoreHeat(this.slots[0]));
         data.setDouble("melt", ((ItemRBMKRod)this.slots[0].getItem()).meltingPoint);
      }
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:columnheat", "VAL:rodheat", "VAL:depletion", "VAL:xenon", "VAL:fastflux", "VAL:slowflux", "VAL:flux"};
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:columnheat".equals(name)) {
         return "" + (int)this.heat;
      } else {
         if (this.slots[0] != null && this.slots[0].getItem() instanceof ItemRBMKRod) {
            if ("VAL:rodheat".equals(name)) {
               return "" + (int)ItemRBMKRod.getHullHeat(this.slots[0]);
            }

            if ("VAL:depletion".equals(name)) {
               return "" + (int)(100.0 - ItemRBMKRod.getEnrichment(this.slots[0]) * 100.0);
            }

            if ("VAL:xenon".equals(name)) {
               return "" + (int)ItemRBMKRod.getPoison(this.slots[0]);
            }
         }

         if ("VAL:fastflux".equals(name)) {
            return "" + (int)(this.lastFluxQuantity * this.lastFluxRatio);
         } else if ("VAL:slowflux".equals(name)) {
            return "" + (int)(this.lastFluxQuantity * (1.0 - this.lastFluxRatio));
         } else {
            return "VAL:flux".equals(name)
               ? "" + ((int)(this.lastFluxQuantity * this.lastFluxRatio) + (int)(this.lastFluxQuantity * (1.0 - this.lastFluxRatio)))
               : null;
         }
      }
   }
}
