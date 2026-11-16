package com.hbm.packet.toserver;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.config.MobConfig;
import com.hbm.entity.mob.EntityDuck;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.interfaces.NotableComments;
import com.hbm.items.weapon.ItemCustomMissilePart;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.bomb.TileEntityLaunchTable;
import com.hbm.tileentity.machine.TileEntityCoreEmitter;
import com.hbm.tileentity.machine.TileEntityCoreStabilizer;
import com.hbm.tileentity.machine.TileEntityForceField;
import com.hbm.tileentity.machine.TileEntityMachineMiningLaser;
import com.hbm.tileentity.machine.TileEntityMachineMissileAssembly;
import com.hbm.tileentity.machine.TileEntitySoyuzLauncher;
import com.hbm.tileentity.machine.storage.TileEntityBarrel;
import com.hbm.tileentity.machine.storage.TileEntityMachineBattery;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;

@Deprecated
@NotableComments
public class AuxButtonPacket implements IMessage {
   int x;
   int y;
   int z;
   int value;
   int id;

   public AuxButtonPacket() {
   }

   public AuxButtonPacket(int x, int y, int z, int value, int id) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.value = value;
      this.id = id;
   }

   public void fromBytes(ByteBuf buf) {
      this.x = buf.readInt();
      this.y = buf.readInt();
      this.z = buf.readInt();
      this.value = buf.readInt();
      this.id = buf.readInt();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.x);
      buf.writeInt(this.y);
      buf.writeInt(this.z);
      buf.writeInt(this.value);
      buf.writeInt(this.id);
   }

   public static class Handler implements IMessageHandler<AuxButtonPacket, IMessage> {
      public IMessage onMessage(AuxButtonPacket m, MessageContext ctx) {
         EntityPlayer p = ctx.getServerHandler().playerEntity;
         TileEntity te = p.worldObj.getTileEntity(m.x, m.y, m.z);
         if (te != null && !canControl(p, te)) {
            return null;
         } else {
            if (te instanceof TileEntityForceField) {
               TileEntityForceField field = (TileEntityForceField)te;
               field.isOn = !field.isOn;
            }

            if (te instanceof TileEntityMachineMissileAssembly) {
               TileEntityMachineMissileAssembly assembly = (TileEntityMachineMissileAssembly)te;
               assembly.construct();
            }

            if (te instanceof TileEntityLaunchTable) {
               TileEntityLaunchTable launcher = (TileEntityLaunchTable)te;
               launcher.padSize = ItemCustomMissilePart.PartSize.values()[m.value];
            }

            if (te instanceof TileEntityCoreEmitter) {
               TileEntityCoreEmitter core = (TileEntityCoreEmitter)te;
               if (m.id == 0) {
                  core.watts = m.value;
               }

               if (m.id == 1) {
                  core.isOn = !core.isOn;
               }
            }

            if (te instanceof TileEntityCoreStabilizer) {
               TileEntityCoreStabilizer corex = (TileEntityCoreStabilizer)te;
               if (m.id == 0) {
                  corex.watts = m.value;
               }
            }

            if (te instanceof TileEntityBarrel) {
               TileEntityBarrel barrel = (TileEntityBarrel)te;
               barrel.mode = (short)((barrel.mode + 1) % 4);
               barrel.markDirty();
            }

            if (te instanceof TileEntityMachineBattery) {
               TileEntityMachineBattery bat = (TileEntityMachineBattery)te;
               if (m.id == 0) {
                  bat.redLow = (short)((bat.redLow + 1) % 4);
                  bat.markDirty();
               }

               if (m.id == 1) {
                  bat.redHigh = (short)((bat.redHigh + 1) % 4);
                  bat.markDirty();
               }

               if (m.id == 2) {
                  switch (bat.priority) {
                     case LOW:
                        bat.priority = IEnergyReceiverMK2.ConnectionPriority.NORMAL;
                        break;
                     case NORMAL:
                        bat.priority = IEnergyReceiverMK2.ConnectionPriority.HIGH;
                        break;
                     case HIGH:
                        bat.priority = IEnergyReceiverMK2.ConnectionPriority.LOW;
                  }

                  bat.markDirty();
               }
            }

            if (te instanceof TileEntitySoyuzLauncher) {
               TileEntitySoyuzLauncher launcher = (TileEntitySoyuzLauncher)te;
               if (m.id == 0) {
                  launcher.mode = (byte)m.value;
               }

               if (m.id == 1) {
                  launcher.startCountdown();
               }
            }

            if (te instanceof TileEntityMachineMiningLaser) {
               TileEntityMachineMiningLaser laser = (TileEntityMachineMiningLaser)te;
               laser.isOn = !laser.isOn;
            }

            if (te instanceof TileEntityMachineBase) {
               TileEntityMachineBase base = (TileEntityMachineBase)te;
               base.handleButtonPacket(m.value, m.id);
            }

            if (te == null && m.value == 999) {
               NBTTagCompound perDat = p.getEntityData().getCompoundTag("PlayerPersisted");
               if (MobConfig.enableDucks && !perDat.getBoolean("hasDucked")) {
                  EntityDuck ducc = new EntityDuck(p.worldObj);
                  ducc.setPosition(p.posX, p.posY + p.eyeHeight, p.posZ);
                  Vec3 vec = p.getLookVec();
                  ducc.motionX = vec.xCoord;
                  ducc.motionY = vec.yCoord;
                  ducc.motionZ = vec.zCoord;
                  p.worldObj.spawnEntityInWorld(ducc);
                  p.worldObj.playSoundAtEntity(p, "hbm:entity.ducc", 1.0F, 1.0F);
                  perDat.setBoolean("hasDucked", true);
                  p.getEntityData().setTag("PlayerPersisted", perDat);
               }
            }

            return null;
         }
      }

      protected static boolean canControl(EntityPlayer player, TileEntity te) {
         return te instanceof IControlReceiver
            ? ((IControlReceiver)te).hasPermission(player)
            : te instanceof IInventory && ((IInventory)te).isUseableByPlayer(player);
      }
   }
}
