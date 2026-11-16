package com.hbm.tileentity.network;

import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.RORFunctionException;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.EntityProcessorCrossSmooth;
import com.hbm.explosion.vanillant.standard.ExplosionEffectWeapon;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.handler.CompatHandler;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.util.BufferUtil;
import com.hbm.util.Compat;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import io.netty.buffer.ByteBuf;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityRadioTorchController extends TileEntityLoadedBase implements IControlReceiver, SimpleComponent, CompatHandler.OCComponent {
   public String channel = "";
   public String prev;
   public boolean polling = true;
   private boolean receiving;
   private boolean firstTick = true;

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         boolean receiving = false;
         if (this.channel != null && !this.channel.isEmpty()) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata()).getOpposite();
            TileEntity tile = Compat.getTileStandard(this.worldObj, this.xCoord + dir.offsetX, this.yCoord + dir.offsetY, this.zCoord + dir.offsetZ);
            if (tile instanceof IRORInteractive) {
               IRORInteractive ror = (IRORInteractive)tile;
               RTTYSystem.RTTYChannel chan = RTTYSystem.listen(this.worldObj, this.channel);
               if (chan != null) {
                  String rec = "" + chan.signal;
                  if ("selfdestruct".equals(rec)) {
                     this.worldObj.func_147480_a(this.xCoord, this.yCoord, this.zCoord, false);
                     ExplosionVNT vnt = new ExplosionVNT(this.worldObj, this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, 5.0F, null);
                     vnt.setEntityProcessor(new EntityProcessorCrossSmooth(1.0, 50.0F).setupPiercing(5.0F, 0.5F));
                     vnt.setPlayerProcessor(new PlayerProcessorStandard());
                     vnt.setSFX(new ExplosionEffectWeapon(10, 2.5F, 1.0F));
                     vnt.explode();
                     return;
                  }

                  if (chan.timeStamp >= this.worldObj.getTotalWorldTime() - 1L && chan.timeStamp != -1L) {
                     receiving = true;
                     boolean changed = !rec.equals(this.prev);
                     if (this.polling || !this.receiving || changed) {
                        try {
                           if (rec != null && !rec.isEmpty()) {
                              ror.runRORFunction("FUN:" + IRORInteractive.getCommand(rec), IRORInteractive.getParams(rec));
                           }
                        } catch (RORFunctionException var9) {
                        }
                     }

                     if (changed) {
                        this.prev = rec;
                        this.markDirty();
                     }
                  }
               }
            }
         }

         if ((!this.firstTick || receiving) && this.receiving != receiving) {
            this.receiving = receiving;
            this.markDirty();
         }

         this.firstTick = false;
         this.networkPackNT(50);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeBoolean(this.polling);
      BufferUtil.writeString(buf, this.channel);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.polling = buf.readBoolean();
      this.channel = BufferUtil.readString(buf);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.polling = nbt.getBoolean("p");
      this.channel = nbt.getString("c");
      this.prev = nbt.getString("prev");
      this.receiving = nbt.hasKey("r") ? nbt.getBoolean("r") : !this.prev.isEmpty();
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("p", this.polling);
      nbt.setString("c", this.channel);
      if (this.prev != null) {
         nbt.setString("prev", this.prev);
      }

      nbt.setBoolean("r", this.receiving);
   }

   private void setChannelName(String channel) {
      if (!channel.equals(this.channel)) {
         this.channel = channel;
         this.prev = null;
         this.receiving = false;
         this.markDirty();
      }
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("p")) {
         this.polling = data.getBoolean("p");
      }

      if (data.hasKey("c")) {
         this.setChannelName(data.getString("c"));
      }

      this.markDirty();
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return player.getDistance(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) < 16.0;
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "radio_controller";
   }

   @Callback(
      direct = true,
      limit = 4,
      doc = "function(channel: string) -- Set the channel the torch is broadcasting to"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setChannel(Context context, Arguments args) {
      this.setChannelName(args.checkString(0));
      return new Object[0];
   }

   @Callback(
      direct = true,
      doc = "function():string -- Gets current channel the torch is broadcasting to"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getChannel(Context context, Arguments args) {
      return new Object[]{this.channel};
   }

   @Callback(
      direct = true,
      limit = 4,
      doc = "function(value: boolean) -- Switches state change mode to tick-based polling"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setPolling(Context context, Arguments args) {
      this.polling = args.checkBoolean(0);
      return new Object[0];
   }

   @Callback(
      direct = true,
      doc = "function():boolean -- Whenever the torch is set to tick-based polling"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getPolling(Context context, Arguments args) {
      return new Object[]{this.polling};
   }

   @Callback(
      direct = true,
      limit = 4,
      doc = "function(command: string) -- Sends a command"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] send(Context context, Arguments args) {
      String cmd = args.checkString(0);
      if (this.channel != null && !this.channel.isEmpty() && cmd != null && !cmd.isEmpty()) {
         RTTYSystem.broadcast(this.worldObj, this.channel, cmd);
      }

      return new Object[0];
   }
}
