package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import api.hbm.tile.IInfoProviderEC;
import com.hbm.handler.CompatHandler;
import com.hbm.inventory.container.ContainerCoreStabilizer;
import com.hbm.inventory.gui.GUICoreStabilizer;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemLens;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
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
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityCoreStabilizer
   extends TileEntityMachineBase
   implements IEnergyReceiverMK2,
   SimpleComponent,
   IGUIProvider,
   IInfoProviderEC,
   CompatHandler.OCComponent,
   IRORValueProvider,
   IRORInteractive {
   public long power;
   public static final long maxPower = 2500000000L;
   public int watts;
   public int beam;
   public static final int range = 15;
   protected TilePort.PortDef[] cachedPorts;

   public TileEntityCoreStabilizer() {
      super(1);
   }

   @Override
   public String getName() {
      return "container.dfcStabilizer";
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.around(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.watts = MathHelper.clamp_int(this.watts, 1, 100);
         int demand = (int)Math.pow(this.watts, 4.0);
         this.beam = 0;
         if (this.power >= demand
            && this.slots[0] != null
            && this.slots[0].getItem() == ModItems.ams_lens
            && ItemLens.getLensDamage(this.slots[0]) < ((ItemLens)ModItems.ams_lens).maxDamage) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata());

            for (int i = 1; i <= 15; i++) {
               int x = this.xCoord + dir.offsetX * i;
               int y = this.yCoord + dir.offsetY * i;
               int z = this.zCoord + dir.offsetZ * i;
               TileEntity te = this.worldObj.getTileEntity(x, y, z);
               if (te instanceof TileEntityCore) {
                  TileEntityCore core = (TileEntityCore)te;
                  core.field = Math.max(core.field, this.watts);
                  this.power -= demand;
                  this.beam = i;
                  long dmg = ItemLens.getLensDamage(this.slots[0]);
                  dmg += this.watts;
                  if (dmg >= ((ItemLens)ModItems.ams_lens).maxDamage) {
                     this.slots[0] = null;
                  } else {
                     ItemLens.setLensDamage(this.slots[0], dmg);
                  }
                  break;
               }

               if (!this.worldObj.getBlock(x, y, z).isAir(this.worldObj, x, y, z)) {
                  break;
               }
            }
         }

         this.networkPackNT(250);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeInt(this.watts);
      buf.writeInt(this.beam);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.watts = buf.readInt();
      this.beam = buf.readInt();
   }

   public long getPowerScaled(long i) {
      return this.power * i / 2500000000L;
   }

   public int getWattsScaled(int i) {
      return this.watts * i / 100;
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
      return 2500000000L;
   }

   @Override
   public boolean canConnect(ForgeDirection dir) {
      return dir != ForgeDirection.UNKNOWN;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.watts = nbt.getInteger("watts");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setInteger("watts", this.watts);
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "dfc_stabilizer";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getEnergyInfo(Context context, Arguments args) {
      return new Object[]{this.getPower(), this.getMaxPower()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInput(Context context, Arguments args) {
      return new Object[]{this.watts};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getDurability(Context context, Arguments args) {
      return this.slots[0] != null
            && this.slots[0].getItem() == ModItems.ams_lens
            && ItemLens.getLensDamage(this.slots[0]) < ((ItemLens)ModItems.ams_lens).maxDamage
         ? new Object[]{ItemLens.getLensDamage(this.slots[0])}
         : new Object[]{"N/A"};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInfo(Context context, Arguments args) {
      Object lens_damage_buf;
      if (this.slots[0] != null
         && this.slots[0].getItem() == ModItems.ams_lens
         && ItemLens.getLensDamage(this.slots[0]) < ((ItemLens)ModItems.ams_lens).maxDamage) {
         lens_damage_buf = ItemLens.getLensDamage(this.slots[0]);
      } else {
         lens_damage_buf = "N/A";
      }

      return new Object[]{this.power, 2500000000L, this.watts, lens_damage_buf};
   }

   @Callback(
      direct = true,
      limit = 4
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setInput(Context context, Arguments args) {
      int newOutput = args.checkInteger(0);
      this.watts = MathHelper.clamp_int(newOutput, 0, 100);
      return new Object[0];
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerCoreStabilizer(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUICoreStabilizer(player.inventory, this);
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      int demand = (int)Math.pow(this.watts, 4.0);
      long damage = ItemLens.getLensDamage(this.slots[0]);
      ItemLens lens = (ItemLens)ModItems.ams_lens;
      if (this.getPower() >= demand && this.slots[0] != null && this.slots[0].getItem() == lens && damage < 432000000L) {
         data.setDouble("consumptionHE", demand);
      } else {
         data.setDouble("consumptionHE", 0.0);
      }
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:durability", "VAL:durabilitypercent", "FUN:setpower!percent"};
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:durability".equals(name)) {
         return this.slots[0] != null && this.slots[0].getItem() == ModItems.ams_lens
            ? "" + (((ItemLens)this.slots[0].getItem()).maxDamage - ItemLens.getLensDamage(this.slots[0]))
            : "0";
      } else if (!"VAL:durabilitypercent".equals(name)) {
         return null;
      } else {
         return this.slots[0] != null && this.slots[0].getItem() == ModItems.ams_lens
            ? ""
               + (((ItemLens)this.slots[0].getItem()).maxDamage - ItemLens.getLensDamage(this.slots[0])) * 100L / ((ItemLens)this.slots[0].getItem()).maxDamage
            : "0";
      }
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:setpower".equals(name) && params.length > 0) {
         int watts = IRORInteractive.parseInt(params[0], 0, 100);
         this.watts = watts;
         this.markChanged();
         return null;
      } else {
         return null;
      }
   }
}
