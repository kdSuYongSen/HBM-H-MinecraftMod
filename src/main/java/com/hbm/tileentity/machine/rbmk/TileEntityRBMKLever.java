package com.hbm.tileentity.machine.rbmk;

import com.hbm.handler.CompatHandler;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.gui.GUIScreenRBMKLever;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.network.RTTYSystem;
import com.hbm.util.BufferUtil;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import io.netty.buffer.ByteBuf;
import java.util.LinkedHashMap;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityRBMKLever extends TileEntityLoadedBase implements IGUIProvider, IControlReceiver, SimpleComponent, CompatHandler.OCComponent {
   public TileEntityRBMKLever.LeverUnit[] levers = new TileEntityRBMKLever.LeverUnit[2];

   public TileEntityRBMKLever() {
      for (int i = 0; i < 2; i++) {
         this.levers[i] = new TileEntityRBMKLever.LeverUnit(i);
      }
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         for (int i = 0; i < 2; i++) {
            this.levers[i].update();
         }

         this.networkPackNT(50);
      } else {
         for (int i = 0; i < 2; i++) {
            this.levers[i].updateClient();
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);

      for (int i = 0; i < 2; i++) {
         this.levers[i].serialize(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);

      for (int i = 0; i < 2; i++) {
         this.levers[i].deserialize(buf);
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);

      for (int i = 0; i < 2; i++) {
         this.levers[i].readFromNBT(nbt, i);
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);

      for (int i = 0; i < 2; i++) {
         this.levers[i].writeToNBT(nbt, i);
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return null;
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIScreenRBMKLever(this);
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) < 225.0;
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      int active = data.getByte("active");
      int polling = data.getByte("polling");

      for (int i = 0; i < 2; i++) {
         this.levers[i].active = (active & 1 << i) != 0;
         this.levers[i].polling = (polling & 1 << i) != 0;
      }

      for (int i = 0; i < 2; i++) {
         TileEntityRBMKLever.LeverUnit lever = this.levers[i];
         lever.label = data.getString("label" + i);
         lever.rtty = data.getString("rtty" + i);
         lever.commandOn = data.getString("cmdOn" + i);
         lever.commandOff = data.getString("cmdOff" + i);
      }

      this.markDirty();
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "rbmk_lever";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getLeverInfo(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 2) {
         LinkedHashMap<String, Object> map = new LinkedHashMap<>();
         map.put("active", this.levers[idx].active);
         map.put("polling", this.levers[idx].polling);
         map.put("state", this.levers[idx].flipProgress >= 1.0);
         map.put("progress", this.levers[idx].flipProgress);
         map.put("label", this.levers[idx].label);
         map.put("channel", this.levers[idx].rtty);
         map.put("commandOn", this.levers[idx].commandOn);
         map.put("commandOff", this.levers[idx].commandOff);
         return new Object[]{map};
      } else {
         return new Object[]{null, "Invalid index (1-2)"};
      }
   }

   @Callback(
      direct = true,
      limit = 2
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setLeverActive(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 2) {
         this.levers[idx].active = args.checkBoolean(1);
         this.markDirty();
         return new Object[]{true};
      } else {
         return new Object[]{false, "Invalid index (1-2)"};
      }
   }

   @Callback(
      direct = true,
      limit = 2
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setLeverLabel(Context context, Arguments args) {
      int idx = args.checkInteger(0) - 1;
      if (idx >= 0 && idx < 2) {
         this.levers[idx].label = args.checkString(1);
         this.markDirty();
         return new Object[]{true};
      } else {
         return new Object[]{false, "Invalid index (1-2)"};
      }
   }

   public class LeverUnit {
      public int index;
      public boolean polling;
      public String label = "";
      public String rtty = "";
      public String commandOn = "";
      public String commandOff = "";
      public boolean active;
      public boolean isTurningOn = false;
      public float flipProgress;
      public float prevFlipProgress;
      public float flipSync;
      public int turnProgress;
      public static final float FLIP_SPEED = 0.1F;

      public LeverUnit(int initialIndex) {
         this.index = initialIndex;
         this.label = "Lever " + (initialIndex + 1);
      }

      public void click() {
         if (this.active) {
            if (this.flipProgress <= 0.0F || this.flipProgress >= 1.0F) {
               TileEntityRBMKLever.this.worldObj
                  .playSoundEffect(
                     TileEntityRBMKLever.this.xCoord + 0.5,
                     TileEntityRBMKLever.this.yCoord + 0.5,
                     TileEntityRBMKLever.this.zCoord + 0.5,
                     "hbm:block.leverStart",
                     1.0F,
                     1.0F
                  );
            }

            this.isTurningOn = !this.isTurningOn;
            TileEntityRBMKLever.this.markDirty();
         }
      }

      public void update() {
         this.prevFlipProgress = this.flipProgress;
         if (this.active) {
            boolean arcFlash = false;
            if (this.polling) {
               if (this.flipProgress >= 1.0F && this.canSend(this.commandOn)) {
                  RTTYSystem.broadcast(TileEntityRBMKLever.this.worldObj, this.rtty, this.commandOn);
               }

               if (this.flipProgress <= 0.0F && this.canSend(this.commandOff)) {
                  RTTYSystem.broadcast(TileEntityRBMKLever.this.worldObj, this.rtty, this.commandOff);
               }
            }

            if (this.isTurningOn && this.flipProgress < 1.0F) {
               this.flipProgress += 0.1F;
               if (this.flipProgress >= 1.0F) {
                  this.flipProgress = 1.0F;
                  if (!this.polling && this.canSend(this.commandOn)) {
                     RTTYSystem.broadcast(TileEntityRBMKLever.this.worldObj, this.rtty, this.commandOn);
                  }

                  TileEntityRBMKLever.this.worldObj
                     .playSoundEffect(
                        TileEntityRBMKLever.this.xCoord + 0.5,
                        TileEntityRBMKLever.this.yCoord + 0.5,
                        TileEntityRBMKLever.this.zCoord + 0.5,
                        "hbm:block.leverStop",
                        0.5F,
                        1.0F
                     );
                  arcFlash = true;
               }
            } else if (!this.isTurningOn && this.flipProgress > 0.0F) {
               if (this.prevFlipProgress >= 1.0F) {
                  arcFlash = true;
               }

               this.flipProgress -= 0.1F;
               if (this.flipProgress <= 0.0F) {
                  this.flipProgress = 0.0F;
                  if (!this.polling && this.canSend(this.commandOff)) {
                     RTTYSystem.broadcast(TileEntityRBMKLever.this.worldObj, this.rtty, this.commandOff);
                  }

                  TileEntityRBMKLever.this.worldObj
                     .playSoundEffect(
                        TileEntityRBMKLever.this.xCoord + 0.5,
                        TileEntityRBMKLever.this.yCoord + 0.5,
                        TileEntityRBMKLever.this.zCoord + 0.5,
                        "hbm:block.leverStop",
                        0.5F,
                        1.0F
                     );
               }
            }

            if (arcFlash) {
               TileEntityRBMKLever.this.worldObj
                  .playSoundEffect(
                     TileEntityRBMKLever.this.xCoord + 0.5,
                     TileEntityRBMKLever.this.yCoord + 0.5,
                     TileEntityRBMKLever.this.zCoord + 0.5,
                     "hbm:block.spark",
                     1.0F,
                     1.0F
                  );
               ForgeDirection dir = ForgeDirection.getOrientation(TileEntityRBMKLever.this.getBlockMetadata());
               ForgeDirection rot = dir.getRotation(ForgeDirection.UP);

               for (int i = 0; i < 2; i++) {
                  double x = TileEntityRBMKLever.this.xCoord + 0.5 + dir.offsetX * 0.4 - rot.offsetX * (this.index - 0.5) * (i == 0 ? 0.375 : 0.625);
                  double y = TileEntityRBMKLever.this.yCoord + 0.4375 - 0.03125;
                  double z = TileEntityRBMKLever.this.zCoord + 0.5 + dir.offsetZ * 0.4 - rot.offsetZ * (this.index - 0.5) * (i == 0 ? 0.375 : 0.625);
                  NBTTagCompound dPart = new NBTTagCompound();
                  dPart.setString("type", "tau");
                  dPart.setByte("count", (byte)5);
                  dPart.setBoolean("small", true);
                  PacketThreading.createAllAroundThreadedPacket(
                     new AuxParticlePacketNT(dPart, x, y, z), new TargetPoint(TileEntityRBMKLever.this.worldObj.provider.dimensionId, x, y, z, 25.0)
                  );
               }
            }
         }
      }

      public void updateClient() {
         this.prevFlipProgress = this.flipProgress;
         if (this.turnProgress > 0) {
            this.flipProgress = this.flipProgress + (this.flipSync - this.flipProgress) / this.turnProgress;
            this.turnProgress--;
         } else {
            this.flipProgress = this.flipSync;
         }
      }

      public boolean canSend(String command) {
         return this.rtty != null && !this.rtty.isEmpty() && command != null && !command.isEmpty();
      }

      public void serialize(ByteBuf buf) {
         buf.writeBoolean(this.active);
         buf.writeBoolean(this.polling);
         buf.writeFloat(this.flipProgress);
         BufferUtil.writeString(buf, this.label);
         BufferUtil.writeString(buf, this.rtty);
         BufferUtil.writeString(buf, this.commandOn);
         BufferUtil.writeString(buf, this.commandOff);
      }

      public void deserialize(ByteBuf buf) {
         this.active = buf.readBoolean();
         this.polling = buf.readBoolean();
         this.flipSync = buf.readFloat();
         this.label = BufferUtil.readString(buf);
         this.rtty = BufferUtil.readString(buf);
         this.commandOn = BufferUtil.readString(buf);
         this.commandOff = BufferUtil.readString(buf);
         this.turnProgress = 3;
      }

      public void readFromNBT(NBTTagCompound nbt, int index) {
         this.active = nbt.getBoolean("active" + index);
         this.polling = nbt.getBoolean("polling" + index);
         this.isTurningOn = nbt.getBoolean("isTurningOn" + index);
         this.flipProgress = nbt.getFloat("flipProgress" + index);
         this.label = nbt.getString("label" + index);
         this.rtty = nbt.getString("rtty" + index);
         this.commandOn = nbt.getString("commandOn" + index);
         this.commandOff = nbt.getString("commandOff" + index);
      }

      public void writeToNBT(NBTTagCompound nbt, int index) {
         nbt.setBoolean("active" + index, this.active);
         nbt.setBoolean("polling" + index, this.polling);
         nbt.setBoolean("isTurningOn" + index, this.isTurningOn);
         nbt.setFloat("flipProgress" + index, this.flipProgress);
         nbt.setString("label" + index, this.label);
         nbt.setString("rtty" + index, this.rtty);
         nbt.setString("commandOn" + index, this.commandOn);
         nbt.setString("commandOff" + index, this.commandOff);
      }
   }
}
