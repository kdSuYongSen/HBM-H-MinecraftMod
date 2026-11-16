package com.hbm.blocks.network;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIPump;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.main.MainRegistry;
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
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.util.ForgeDirection;

public class FlowControlPump extends BlockDummyable implements ILookOverlay, IGUIProvider {
   public FlowControlPump() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return (TileEntity)(meta >= 12 ? new FlowControlPump.TileEntityFlowControlPump() : new TileEntityProxyCombo().fluid());
   }

   @Override
   public int[] getDimensions() {
      return new int[]{0, 0, 0, 0, 1, 1};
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
      int[] pos = this.findCore(world, x, y, z);
      if (pos == null) {
         return false;
      } else {
         TileEntity tile = world.getTileEntity(pos[0], pos[1], pos[2]);
         if (!(tile instanceof FlowControlPump.TileEntityFlowControlPump)) {
            return false;
         } else {
            FlowControlPump.TileEntityFlowControlPump pump = (FlowControlPump.TileEntityFlowControlPump)tile;
            if (player.getHeldItem() != null && player.getHeldItem().getItem() instanceof IItemFluidIdentifier) {
               IItemFluidIdentifier id = (IItemFluidIdentifier)player.getHeldItem().getItem();
               FluidType type = id.getType(world, x, y, z, player.getHeldItem());
               if (!world.isRemote) {
                  pump.tank[0].setTankType(type);
                  pump.markDirty();
                  player.addChatComponentMessage(
                     new ChatComponentText("Changed type to ")
                        .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.YELLOW))
                        .appendSibling(new ChatComponentTranslation(type.getConditionalName(), new Object[0]))
                        .appendSibling(new ChatComponentText("!"))
                  );
               }

               return true;
            } else if (!player.isSneaking()) {
               if (world.isRemote) {
                  FMLNetworkHandler.openGui(player, MainRegistry.instance, 0, world, pos[0], pos[1], pos[2]);
               }

               return true;
            } else {
               return false;
            }
         }
      }
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      int[] pos = this.findCore(world, x, y, z);
      if (pos != null) {
         TileEntity tile = world.getTileEntity(pos[0], pos[1], pos[2]);
         if (tile instanceof FlowControlPump.TileEntityFlowControlPump) {
            FlowControlPump.TileEntityFlowControlPump pump = (FlowControlPump.TileEntityFlowControlPump)tile;
            List<String> text = new ArrayList<>();
            text.add(
               EnumChatFormatting.GREEN
                  + "-> "
                  + EnumChatFormatting.RESET
                  + pump.tank[0].getTankType().getLocalizedName()
                  + " ("
                  + pump.tank[0].getPressure()
                  + " PU): "
                  + BobMathUtil.format(pump.bufferSize)
                  + "mB/t"
                  + EnumChatFormatting.RED
                  + " ->"
            );
            text.add("Priority: " + EnumChatFormatting.YELLOW + pump.priority.name());
            if (pump.redstone) {
               text.add(EnumChatFormatting.RED + "Disabled by redstone");
            }

            if (pump.tank[0].getFill() > 0) {
               text.add(BobMathUtil.format(pump.tank[0].getFill()) + "mB buffered");
            }

            ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16776960, 4210688, text);
         }
      }
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIPump((FlowControlPump.TileEntityFlowControlPump)world.getTileEntity(x, y, z));
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return null;
   }

   public static class TileEntityFlowControlPump extends TileEntityLoadedBase implements IFluidStandardTransceiverMK2, IControlReceiver {
      public int bufferSize = 100;
      public FluidTank[] tank;
      public IEnergyReceiverMK2.ConnectionPriority priority = IEnergyReceiverMK2.ConnectionPriority.NORMAL;
      public boolean redstone = false;
      public boolean topRail = false;
      public boolean bottomRail = true;
      public boolean isWorking = false;
      public float rotor;
      public float prevRotor;
      public float rotorSpeed;
      public static final float ROTOR_ACCELERATION = 1.0F;
      protected TilePort.PortDef cachedOutPort;
      protected TilePort.PortDef cachedInPort;
      AxisAlignedBB bb = null;

      public TileEntityFlowControlPump() {
         this.tank = new FluidTank[1];
         this.tank[0] = new FluidTank(Fluids.NONE, this.bufferSize);
      }

      public TilePort.PortDef getOutPort() {
         if (this.cachedOutPort == null) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getRotation(ForgeDirection.DOWN);
            this.cachedOutPort = TilePort.PortDef.make(this.xCoord + dir.offsetX, this.yCoord, this.zCoord + dir.offsetZ, dir);
         }

         return this.cachedOutPort;
      }

      public TilePort.PortDef getInPort() {
         if (this.cachedInPort == null) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getRotation(ForgeDirection.UP);
            this.cachedInPort = TilePort.PortDef.make(this.xCoord + dir.offsetX, this.yCoord, this.zCoord + dir.offsetZ, dir);
         }

         return this.cachedInPort;
      }

      @Override
      public boolean canConnect(FluidType type, ForgeDirection dir) {
         ForgeDirection rot = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getRotation(ForgeDirection.DOWN);
         return dir == rot || dir == rot.getOpposite();
      }

      public void updateEntity() {
         if (!this.worldObj.isRemote) {
            this.setupFluidOutPorts(this.getSendingTanks(), this.getOutPort());
            this.setupFluidInPorts(this.getReceivingTanks(), this.getInPort());
            this.updatePortFIFO();
            if (this.bufferMismatch()) {
               int nextBuffer = Math.max(this.tank[0].getFill(), this.bufferSize);
               this.tank[0].changeTankSize(nextBuffer);
            }

            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getRotation(ForgeDirection.DOWN);
            this.redstone = this.worldObj.isBlockIndirectlyGettingPowered(this.xCoord, this.yCoord, this.zCoord)
               || this.worldObj.isBlockIndirectlyGettingPowered(this.xCoord + dir.offsetX, this.yCoord, this.zCoord + dir.offsetZ)
               || this.worldObj.isBlockIndirectlyGettingPowered(this.xCoord - dir.offsetX, this.yCoord, this.zCoord - dir.offsetZ);
            this.networkPackNT(50);
            this.isWorking = false;
         } else {
            if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
               this.topRail = !this.worldObj
                  .getBlock(this.xCoord, this.yCoord + 1, this.zCoord)
                  .isAir(this.worldObj, this.xCoord, this.yCoord + 1, this.zCoord);
               this.bottomRail = !this.worldObj
                  .getBlock(this.xCoord, this.yCoord - 1, this.zCoord)
                  .isAir(this.worldObj, this.xCoord, this.yCoord - 1, this.zCoord);
            }

            if (this.isWorking) {
               this.rotorSpeed++;
            } else {
               this.rotorSpeed--;
            }

            this.rotorSpeed = MathHelper.clamp_float(this.rotorSpeed, 0.0F, 30.0F);
            this.prevRotor = this.rotor;
            this.rotor = this.rotor + this.rotorSpeed;
            if (this.rotor >= 360.0F) {
               this.rotor -= 360.0F;
               this.prevRotor -= 360.0F;
            }
         }
      }

      @Override
      public void useUpFluid(FluidType type, int pressure, long amount) {
         if (amount > 0L && this.tank[0].getTankType() == type && this.tank[0].getPressure() == pressure) {
            int toRem = (int)Math.min(amount, (long)this.tank[0].getFill());
            this.tank[0].setFill(this.tank[0].getFill() - toRem);
            amount -= toRem;
            this.isWorking = true;
         }
      }

      public boolean bufferMismatch() {
         return this.bufferSize != this.tank[0].getMaxFill();
      }

      @Override
      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         this.tank[0].writeToNBT(nbt, "t");
         nbt.setByte("p", (byte)this.priority.ordinal());
         nbt.setInteger("buffer", this.bufferSize);
      }

      @Override
      public void readFromNBT(NBTTagCompound nbt) {
         super.readFromNBT(nbt);
         this.tank[0].readFromNBT(nbt, "t");
         this.priority = EnumUtil.grabEnumSafely(IEnergyReceiverMK2.ConnectionPriority.class, nbt.getByte("p"));
         this.bufferSize = nbt.getInteger("buffer");
      }

      @Override
      public void serialize(ByteBuf buf) {
         super.serialize(buf);
         this.tank[0].serialize(buf);
         buf.writeByte((byte)this.priority.ordinal());
         buf.writeInt(this.bufferSize);
         buf.writeBoolean(this.redstone);
         buf.writeBoolean(this.isWorking);
      }

      @Override
      public void deserialize(ByteBuf buf) {
         super.deserialize(buf);
         this.tank[0].deserialize(buf);
         this.priority = EnumUtil.grabEnumSafely(IEnergyReceiverMK2.ConnectionPriority.class, buf.readByte());
         this.bufferSize = buf.readInt();
         this.redstone = buf.readBoolean();
         this.isWorking = buf.readBoolean();
      }

      @Override
      public IEnergyReceiverMK2.ConnectionPriority getFluidPriority() {
         return this.priority;
      }

      @Override
      public FluidTank[] getSendingTanks() {
         return this.tank;
      }

      @Override
      public FluidTank[] getReceivingTanks() {
         return this.tank;
      }

      @Override
      public FluidTank[] getAllTanks() {
         return this.tank;
      }

      @Override
      public long getReceiverSpeed(FluidType type, int pressure) {
         return !this.redstone && !this.bufferMismatch() ? 1000000000L : 0L;
      }

      @Override
      public long getProviderSpeed(FluidType type, int pressure) {
         return this.redstone ? 0L : 1000000000L;
      }

      @Override
      public boolean hasPermission(EntityPlayer player) {
         return player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) <= 128.0;
      }

      @Override
      public void receiveControl(EntityPlayer player, NBTTagCompound data) {
         if (data.hasKey("capacity")) {
            this.bufferSize = MathHelper.clamp_int(data.getInteger("capacity"), 0, 10000);
         }

         if (data.hasKey("pressure")) {
            this.tank[0].withPressure(MathHelper.clamp_int(data.getByte("pressure"), 0, 5));
         }

         if (data.hasKey("priority")) {
            this.priority = EnumUtil.grabEnumSafely(IEnergyReceiverMK2.ConnectionPriority.class, data.getByte("priority"));
         }

         this.markDirty();
      }

      public AxisAlignedBB getRenderBoundingBox() {
         if (this.bb == null) {
            this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 1, this.zCoord + 2);
         }

         return this.bb;
      }

      @SideOnly(Side.CLIENT)
      public double getMaxRenderDistanceSquared() {
         return 65536.0;
      }
   }
}
