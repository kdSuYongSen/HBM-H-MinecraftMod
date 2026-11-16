package com.hbm.blocks.network;

import api.hbm.energymk2.IEnergyProviderMK2;
import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.energymk2.PowerNetMK2;
import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.gui.GUIDiode;
import com.hbm.main.MainRegistry;
import com.hbm.module.portmanager.ModulePortManPower;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.TilePort;
import com.hbm.util.BobMathUtil;
import com.hbm.util.EnumUtil;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockNetworkSeparator extends BlockDummyable implements ILookOverlay, IGUIProvider {
   public BlockNetworkSeparator() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return (TileEntity)(meta >= 12 ? new BlockNetworkSeparator.TileEntityNetworkSeparator() : new TileEntityProxyCombo().power());
   }

   @Override
   public int[] getDimensions() {
      return new int[]{1, 0, 0, 0, 1, 1};
   }

   @Override
   public int getOffset() {
      return 0;
   }

   @Override
   public int[][] getAllPorts(ForgeDirection dir) {
      return this.rotatePorts(new int[][]{{1, 0, 0, ForgeDirection.EAST.ordinal()}, {-1, 0, 0, ForgeDirection.WEST.ordinal()}}, dir);
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float fX, float fY, float fZ) {
      if (!player.isSneaking()) {
         int[] pos = this.findCore(world, x, y, z);
         if (pos == null) {
            return false;
         } else {
            TileEntity tile = world.getTileEntity(pos[0], pos[1], pos[2]);
            if (!(tile instanceof BlockNetworkSeparator.TileEntityNetworkSeparator)) {
               return false;
            } else {
               if (world.isRemote) {
                  FMLNetworkHandler.openGui(player, MainRegistry.instance, 0, world, pos[0], pos[1], pos[2]);
               }

               return true;
            }
         }
      } else {
         return false;
      }
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      int[] pos = this.findCore(world, x, y, z);
      if (pos != null) {
         TileEntity tile = world.getTileEntity(pos[0], pos[1], pos[2]);
         if (tile instanceof BlockNetworkSeparator.TileEntityNetworkSeparator) {
            BlockNetworkSeparator.TileEntityNetworkSeparator separator = (BlockNetworkSeparator.TileEntityNetworkSeparator)tile;
            List<String> text = new ArrayList<>();
            text.add(
               EnumChatFormatting.GREEN
                  + "-> "
                  + EnumChatFormatting.RESET
                  + BobMathUtil.getShortNumber(separator.deltaTick[19])
                  + "HE/t"
                  + EnumChatFormatting.RED
                  + " ->"
            );
            text.add(
               EnumChatFormatting.GREEN
                  + "-> "
                  + EnumChatFormatting.RESET
                  + BobMathUtil.getShortNumber(separator.deltaSecond)
                  + "HE/s"
                  + EnumChatFormatting.RED
                  + " ->"
            );
            text.add("Configured: " + BobMathUtil.getShortNumber(separator.configuredLimit) + "HE/t");
            text.add("Priority: " + EnumChatFormatting.YELLOW + separator.priority.name());
            if (separator.redstone) {
               text.add(EnumChatFormatting.RED + "Disabled by redstone");
            }

            ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
         }
      }
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIDiode((BlockNetworkSeparator.TileEntityNetworkSeparator)world.getTileEntity(x, y, z));
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return null;
   }

   public static class TileEntityNetworkSeparator
      extends TileEntityLoadedBase
      implements IEnergyProviderMK2,
      IEnergyReceiverMK2,
      IControlReceiver,
      IRORValueProvider,
      IRORInteractive {
      protected long deltaTracker = 0L;
      protected long[] deltaTick = new long[20];
      protected long deltaSecond = 0L;
      public static final long MAX_LIMIT = 10000000000L;
      private long power;
      public IEnergyReceiverMK2.ConnectionPriority priority = IEnergyReceiverMK2.ConnectionPriority.NORMAL;
      public boolean redstone = false;
      public long configuredLimit = 1000L;
      public long actualLimit = this.configuredLimit;
      protected ModulePortManPower inPort;
      protected ModulePortManPower outPort;
      protected TilePort.PortDef[] cachedOutPort;
      protected TilePort.PortDef[] cachedInPort;
      protected ForgeDirection cachedDir;
      AxisAlignedBB bb = null;

      public TileEntityNetworkSeparator() {
         this.inPort = new ModulePortManPower(this).onlyInput();
         this.outPort = new ModulePortManPower(this).onlyOutput();
      }

      public ForgeDirection getDir(boolean opposite) {
         if (this.cachedDir == null) {
            this.cachedDir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getRotation(ForgeDirection.DOWN);
         }

         return opposite ? this.cachedDir.getOpposite() : this.cachedDir;
      }

      public TilePort.PortDef[] getOutPort() {
         if (this.cachedOutPort == null) {
            this.cachedOutPort = new TilePort.PortDef[]{
               TilePort.PortDef.make(this.xCoord + this.getDir(false).offsetX, this.yCoord, this.zCoord + this.getDir(false).offsetZ, this.getDir(false))
            };
         }

         return this.cachedOutPort;
      }

      public TilePort.PortDef[] getInPort() {
         if (this.cachedInPort == null) {
            this.cachedInPort = new TilePort.PortDef[]{
               TilePort.PortDef.make(this.xCoord + this.getDir(true).offsetX, this.yCoord, this.zCoord + this.getDir(true).offsetZ, this.getDir(true))
            };
         }

         return this.cachedInPort;
      }

      @Override
      public boolean canConnect(ForgeDirection dir) {
         ForgeDirection rot = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getRotation(ForgeDirection.DOWN);
         return dir == rot || dir == rot.getOpposite();
      }

      public void updateEntity() {
         if (!this.worldObj.isRemote) {
            this.inPort.update(this.getInPort());
            this.outPort.update(this.getOutPort());
            this.actualLimit = this.configuredLimit;
            if (this.outPort.powerPorts[0].getNetwork() instanceof PowerNetMK2) {
               this.surveyOutgoingNetwork((PowerNetMK2)this.outPort.powerPorts[0].getNetwork());
            }

            this.actualLimit = Math.max(this.actualLimit, this.power);
            long total = this.deltaTick[0];

            for (int i = 1; i < this.deltaTick.length; i++) {
               total += this.deltaTick[i];
               this.deltaTick[i - 1] = this.deltaTick[i];
            }

            this.deltaTick[19] = this.deltaTracker;
            this.deltaTracker = 0L;
            this.deltaSecond = total;
            ForgeDirection dir = this.getDir(false);
            this.redstone = this.worldObj.isBlockIndirectlyGettingPowered(this.xCoord, this.yCoord, this.zCoord)
               || this.worldObj.isBlockIndirectlyGettingPowered(this.xCoord + dir.offsetX, this.yCoord, this.zCoord + dir.offsetZ)
               || this.worldObj.isBlockIndirectlyGettingPowered(this.xCoord - dir.offsetX, this.yCoord, this.zCoord - dir.offsetZ);
            this.networkPackNT(15);
         }
      }

      @Override
      public void usePower(long power) {
         this.setPower(this.getPower() - power);
         this.deltaTracker += power;
      }

      protected void surveyOutgoingNetwork(PowerNetMK2 net) {
         long demand = 0L;

         for (IEnergyReceiverMK2 rec : net.receiverEntries) {
            if (rec instanceof BlockNetworkSeparator.TileEntityNetworkSeparator) {
               demand += ((BlockNetworkSeparator.TileEntityNetworkSeparator)rec).actualLimit;
            } else {
               demand += Math.min(rec.getMaxPower() - rec.getPower(), rec.getReceiverSpeed());
            }
         }

         if (demand < this.actualLimit) {
            this.actualLimit = demand;
         }
      }

      @Override
      public void onChunkUnload() {
         super.onChunkUnload();
         this.inPort.destroy();
         this.outPort.destroy();
      }

      @Override
      public void invalidate() {
         super.invalidate();
         this.inPort.destroy();
         this.outPort.destroy();
      }

      @Override
      public long getReceiverSpeed() {
         return !this.redstone && !this.bufferMismatch() ? this.getMaxPower() : 0L;
      }

      @Override
      public long getProviderSpeed() {
         return this.redstone ? 0L : this.getMaxPower();
      }

      @Override
      public long getMaxPower() {
         return this.actualLimit;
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
      public IEnergyReceiverMK2.ConnectionPriority getPriority() {
         return this.priority;
      }

      public boolean bufferMismatch() {
         return this.configuredLimit < this.getMaxPower();
      }

      @Override
      public void readFromNBT(NBTTagCompound nbt) {
         super.readFromNBT(nbt);
         this.power = nbt.getLong("power");
         this.configuredLimit = nbt.getLong("configuredLimit");
         this.actualLimit = nbt.getLong("actualLimit");
         this.priority = IEnergyReceiverMK2.ConnectionPriority.values()[nbt.getByte("p")];
      }

      @Override
      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         nbt.setLong("power", this.power);
         nbt.setLong("configuredLimit", this.configuredLimit);
         nbt.setLong("actualLimit", this.actualLimit);
         nbt.setByte("p", (byte)this.priority.ordinal());
      }

      @Override
      public void serialize(ByteBuf buf) {
         super.serialize(buf);
         buf.writeByte((byte)this.priority.ordinal());
         buf.writeBoolean(this.redstone);
         buf.writeLong(this.configuredLimit);
         buf.writeLong(this.deltaTick[19]);
         buf.writeLong(this.deltaSecond);
      }

      @Override
      public void deserialize(ByteBuf buf) {
         super.deserialize(buf);
         this.priority = EnumUtil.grabEnumSafely(IEnergyReceiverMK2.ConnectionPriority.class, buf.readByte());
         this.redstone = buf.readBoolean();
         this.configuredLimit = buf.readLong();
         this.deltaTick[19] = buf.readLong();
         this.deltaSecond = buf.readLong();
      }

      @Override
      public boolean hasPermission(EntityPlayer player) {
         return player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) <= 128.0;
      }

      @Override
      public void receiveControl(EntityPlayer player, NBTTagCompound data) {
         if (data.hasKey("limit")) {
            this.configuredLimit = data.getLong("limit");
         }

         if (data.hasKey("priority")) {
            this.priority = EnumUtil.grabEnumSafely(IEnergyReceiverMK2.ConnectionPriority.class, data.getByte("priority"));
         }

         if (this.configuredLimit < 0L) {
            this.configuredLimit = 0L;
         }

         if (this.configuredLimit > 10000000000L) {
            this.configuredLimit = 10000000000L;
         }

         this.markDirty();
      }

      @Override
      public String[] getFunctionInfo() {
         return new String[]{"VAL:deltatick", "VAL:deltasecond", "FUN:setpriority!priority (0-2)", "FUN:setlimit!limit"};
      }

      @Override
      public String provideRORValue(String name) {
         if ("VAL:deltatick".equals(name)) {
            return "" + this.deltaTick[19];
         } else {
            return "VAL:deltasecond".equals(name) ? "" + this.deltaSecond : null;
         }
      }

      @Override
      public String runRORFunction(String name, String[] params) {
         if ("FUN:setpriority".equals(name) && params.length > 0) {
            int priority = IRORInteractive.parseInt(params[0], 0, 2) + 1;
            IEnergyReceiverMK2.ConnectionPriority p = EnumUtil.grabEnumSafely(IEnergyReceiverMK2.ConnectionPriority.class, priority);
            this.priority = p;
            this.markChanged();
            return null;
         } else if ("FUN:setlimit".equals(name) && params.length > 0) {
            this.configuredLimit = IRORInteractive.parseLong(params[0], 0L, 10000000000L);
            this.markChanged();
            return null;
         } else {
            return null;
         }
      }

      public AxisAlignedBB getRenderBoundingBox() {
         if (this.bb == null) {
            this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 2, this.zCoord + 2);
         }

         return this.bb;
      }

      @SideOnly(Side.CLIENT)
      public double getMaxRenderDistanceSquared() {
         return 65536.0;
      }
   }
}
