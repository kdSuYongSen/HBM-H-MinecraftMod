package com.hbm.tileentity.network.pneumatic;

import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import com.hbm.inventory.container.ContainerPneumoTube;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIPneumoTube;
import com.hbm.lib.Library;
import com.hbm.module.ModulePatternMatcher;
import com.hbm.tileentity.IControlReceiverFilter;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.uninos.GenNode;
import com.hbm.uninos.UniNodespace;
import com.hbm.uninos.networkproviders.PneumaticNetwork;
import com.hbm.uninos.networkproviders.PneumaticNetworkProvider;
import com.hbm.util.Compat;
import com.hbm.util.EnumUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityPneumoTube extends TileEntityMachineBase implements IGUIProvider, IFluidStandardReceiverMK2, IControlReceiverFilter {
   public ModulePatternMatcher pattern = new ModulePatternMatcher(15);
   public ForgeDirection insertionDir = ForgeDirection.UNKNOWN;
   public ForgeDirection ejectionDir = ForgeDirection.UNKNOWN;
   public boolean whitelist = false;
   public boolean redstone = false;
   public byte sendOrder = 0;
   public byte receiveOrder = 0;
   public int soundDelay = 0;
   public int sendCounter = 0;
   public FluidTank compair = new FluidTank(Fluids.AIR, 4000).withPressure(1);
   protected TileEntityPneumoTube.PneumaticNode node;
   protected TilePort.PortDef[] cachedPorts;

   public TileEntityPneumoTube() {
      super(15);
   }

   @Override
   public String getName() {
      return "container.pneumoTube";
   }

   public boolean matchesFilter(ItemStack stack) {
      for (int i = 0; i < 15; i++) {
         ItemStack filter = this.slots[i];
         if (filter != null && this.pattern.isValidForFilter(filter, i, stack)) {
            return true;
         }
      }

      return false;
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
         if (this.soundDelay > 0) {
            this.soundDelay--;
         }

         if (this.node == null || this.node.expired) {
            this.node = (TileEntityPneumoTube.PneumaticNode)UniNodespace.getNode(
               this.worldObj, this.xCoord, this.yCoord, this.zCoord, PneumaticNetworkProvider.THE_PROVIDER
            );
            if (this.node == null || this.node.expired) {
               this.node = (TileEntityPneumoTube.PneumaticNode)new TileEntityPneumoTube.PneumaticNode(new BlockPos(this.xCoord, this.yCoord, this.zCoord))
                  .setConnections(
                     new DirPos[]{
                        new DirPos(this.xCoord + 1, this.yCoord, this.zCoord, Library.POS_X),
                        new DirPos(this.xCoord - 1, this.yCoord, this.zCoord, Library.NEG_X),
                        new DirPos(this.xCoord, this.yCoord + 1, this.zCoord, Library.POS_Y),
                        new DirPos(this.xCoord, this.yCoord - 1, this.zCoord, Library.NEG_Y),
                        new DirPos(this.xCoord, this.yCoord, this.zCoord + 1, Library.POS_Z),
                        new DirPos(this.xCoord, this.yCoord, this.zCoord - 1, Library.NEG_Z)
                     }
                  );
               UniNodespace.createNode(this.worldObj, this.node);
            }
         }

         if (this.isCompressor()) {
            this.setupFluidPorts(this.getPorts());
            this.updatePortFIFO();
         } else {
            this.destroyAllPorts();
         }

         if (this.isCompressor() && !this.worldObj.isBlockIndirectlyGettingPowered(this.xCoord, this.yCoord, this.zCoord) ^ this.redstone) {
            int randTime = Math.abs((int)(this.worldObj.getTotalWorldTime() + getIdentifier(this.xCoord, this.yCoord, this.zCoord)));
            if (randTime % 5 == 0 && this.node != null && !this.node.expired && this.node.net != null && this.compair.getFill() >= 50) {
               TileEntity sendFrom = Compat.getTileStandard(
                  this.worldObj, this.xCoord + this.insertionDir.offsetX, this.yCoord + this.insertionDir.offsetY, this.zCoord + this.insertionDir.offsetZ
               );
               if (sendFrom instanceof IInventory) {
                  PneumaticNetwork net = this.node.net;
                  if (net.send(
                     (IInventory)sendFrom,
                     this,
                     this.insertionDir.getOpposite(),
                     this.sendOrder,
                     this.receiveOrder,
                     getRangeFromPressure(this.compair.getPressure()),
                     this.sendCounter
                  )) {
                     this.compair.setFill(this.compair.getFill() - 50);
                     if (this.soundDelay <= 0 && !this.muffled) {
                        this.worldObj
                           .playSoundEffect(
                              this.xCoord + 0.5,
                              this.yCoord + 0.5,
                              this.zCoord + 0.5,
                              "hbm:weapon.reload.tubeFwoomp",
                              0.25F,
                              0.9F + this.worldObj.rand.nextFloat() * 0.2F
                           );
                        this.soundDelay = 20;
                     }
                  }

                  this.sendCounter++;
               }
            }
         }

         if (this.isEndpoint() && this.node != null && this.node.net != null && this.worldObj.getTotalWorldTime() % 10L == 0L) {
            TileEntity tile = Compat.getTileStandard(
               this.worldObj, this.xCoord + this.ejectionDir.offsetX, this.yCoord + this.ejectionDir.offsetY, this.zCoord + this.ejectionDir.offsetZ
            );
            if (tile instanceof IInventory) {
               this.node.net.addReceiver((IInventory)tile, this.ejectionDir, this);
            }
         }

         this.networkPackNT(15);
      }
   }

   public static int getRangeFromPressure(int pressure) {
      if (pressure == 0) {
         return 0;
      } else if (pressure == 1) {
         return 10;
      } else if (pressure == 2) {
         return 25;
      } else if (pressure == 3) {
         return 100;
      } else if (pressure == 4) {
         return 250;
      } else {
         return pressure == 5 ? 1000 : 0;
      }
   }

   public static int getIdentifier(int x, int y, int z) {
      return (y + z * 27644437) * 27644437 + x;
   }

   @Override
   public long getReceiverSpeed(FluidType type, int pressure) {
      return MathHelper.clamp_int((this.compair.getMaxFill() - this.compair.getFill()) / 25, 1, 100);
   }

   @Override
   public boolean canConnect(FluidType type, ForgeDirection dir) {
      return dir != this.insertionDir && dir != this.ejectionDir && type == Fluids.AIR && this.isCompressor();
   }

   @Override
   public void invalidate() {
      super.invalidate();
      if (!this.worldObj.isRemote && this.node != null) {
         UniNodespace.destroyNode(this.worldObj, this.xCoord, this.yCoord, this.zCoord, PneumaticNetworkProvider.THE_PROVIDER);
      }
   }

   public boolean isCompressor() {
      return this.insertionDir != ForgeDirection.UNKNOWN;
   }

   public boolean isEndpoint() {
      return this.ejectionDir != ForgeDirection.UNKNOWN;
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(this.redstone);
      buf.writeBoolean(this.whitelist);
      buf.writeByte(this.sendOrder);
      buf.writeByte(this.receiveOrder);
      this.pattern.serialize(buf);
      this.compair.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.redstone = buf.readBoolean();
      this.whitelist = buf.readBoolean();
      this.sendOrder = buf.readByte();
      this.receiveOrder = buf.readByte();
      this.pattern.deserialize(buf);
      this.compair.deserialize(buf);
   }

   @Override
   public void nextMode(int index) {
      this.pattern.nextMode(this.worldObj, this.slots[index], index);
   }

   public void initPattern(ItemStack stack, int index) {
      this.pattern.initPatternSmart(this.worldObj, stack, index);
   }

   public Packet getDescriptionPacket() {
      NBTTagCompound nbt = new NBTTagCompound();
      nbt.setByte("insertionDir", (byte)this.insertionDir.ordinal());
      nbt.setByte("ejectionDir", (byte)this.ejectionDir.ordinal());
      return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 0, nbt);
   }

   public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
      NBTTagCompound nbt = pkt.func_148857_g();
      this.insertionDir = EnumUtil.grabEnumSafely(ForgeDirection.class, nbt.getByte("insertionDir"));
      this.ejectionDir = EnumUtil.grabEnumSafely(ForgeDirection.class, nbt.getByte("ejectionDir"));
      this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.insertionDir = EnumUtil.grabEnumSafely(ForgeDirection.class, nbt.getByte("insertionDir"));
      this.ejectionDir = EnumUtil.grabEnumSafely(ForgeDirection.class, nbt.getByte("ejectionDir"));
      this.compair.readFromNBT(nbt, "tank");
      this.pattern.readFromNBT(nbt);
      this.sendOrder = nbt.getByte("sendOrder");
      this.receiveOrder = nbt.getByte("receiveOrder");
      this.sendCounter = nbt.getInteger("sendCounter");
      this.whitelist = nbt.getBoolean("whitelist");
      this.redstone = nbt.getBoolean("redstone");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setByte("insertionDir", (byte)this.insertionDir.ordinal());
      nbt.setByte("ejectionDir", (byte)this.ejectionDir.ordinal());
      this.compair.writeToNBT(nbt, "tank");
      this.pattern.writeToNBT(nbt);
      nbt.setByte("sendOrder", this.sendOrder);
      nbt.setByte("receiveOrder", this.receiveOrder);
      nbt.setInteger("sendCounter", this.sendCounter);
      nbt.setBoolean("whitelist", this.whitelist);
      nbt.setBoolean("redstone", this.redstone);
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerPneumoTube(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIPneumoTube(player.inventory, this, ID == 1);
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("whitelist")) {
         this.whitelist = !this.whitelist;
      }

      if (data.hasKey("redstone")) {
         this.redstone = !this.redstone;
      }

      if (data.hasKey("pressure")) {
         int pressure = this.compair.getPressure() + 1;
         if (pressure > 5) {
            pressure = 1;
         }

         this.compair.withPressure(pressure);
      }

      if (data.hasKey("send")) {
         this.sendOrder++;
         if (this.sendOrder > 2) {
            this.sendOrder = 0;
         }
      }

      if (data.hasKey("receive")) {
         this.receiveOrder++;
         if (this.receiveOrder > 1) {
            this.receiveOrder = 0;
         }
      }

      if (data.hasKey("slot")) {
         this.setFilterContents(data);
      }

      this.markDirty();
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   @Override
   public int[] getFilterSlots() {
      return new int[]{0, 15};
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.compair};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.compair};
   }

   public static class PneumaticNode extends GenNode<PneumaticNetwork> {
      public PneumaticNode(BlockPos... positions) {
         super(PneumaticNetworkProvider.THE_PROVIDER, positions);
      }
   }
}
