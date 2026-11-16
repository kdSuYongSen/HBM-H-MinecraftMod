package com.hbm.tileentity.machine.pile;

import api.hbm.redstoneoverradio.IRORInteractive;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.CompatHandler;
import com.hbm.util.Compat;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import io.netty.buffer.ByteBuf;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityPileControl extends TileEntityPileDeviceBase implements IRORInteractive, SimpleComponent, CompatHandler.OCComponent {
   public double syncLevel;
   public double level;
   public double lastLevel;
   public int turnProgress;
   public double targetLevel;
   public static final double SPEED = 0.016666666666666666;
   public boolean wasRedstone;

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         boolean canMove = false;
         if (this.worldObj.getBlock(this.xCoord, this.yCoord - 1, this.zCoord) == ModBlocks.pile_block
            && this.worldObj.getBlockMetadata(this.xCoord, this.yCoord - 1, this.zCoord) == 7) {
            TileEntity tile = Compat.getTileStandard(this.worldObj, this.xCoord, this.yCoord - 1, this.zCoord);
            if (tile instanceof TileEntityPileBaseMK2) {
               TileEntityPileBaseMK2 pile = (TileEntityPileBaseMK2)tile;
               TileEntityPileCore core = pile.getCore();
               if (core != null) {
                  TileEntityPileCore.PileChannel controlChan = core.getControlChannel(this.xCoord, this.yCoord - 1, this.zCoord);
                  if (controlChan != null) {
                     canMove = true;
                     this.chanNum = core.getControlChannelNum(controlChan);
                     controlChan.control = this.level;
                  }
               }
            }
         }

         if (canMove && this.level != this.targetLevel) {
            if (Math.abs(this.level - this.targetLevel) <= 0.016666666666666666) {
               this.level = this.targetLevel;
            } else if (this.level < this.targetLevel) {
               this.level += 0.016666666666666666;
            } else if (this.level > this.targetLevel) {
               this.level -= 0.016666666666666666;
            }
         }

         ForgeDirection dir = this.getOrientation();
         boolean redstone = this.worldObj
            .getIndirectPowerOutput(this.xCoord + dir.offsetX, this.yCoord, this.zCoord + dir.offsetZ, dir.getOpposite().ordinal());
         if (redstone && !this.wasRedstone) {
            this.setTarget(1.0);
         }

         if (!redstone && this.wasRedstone) {
            this.setTarget(0.0);
         }

         this.wasRedstone = redstone;
         this.networkPackNT(100);
      } else {
         this.lastLevel = this.level;
         if (this.turnProgress > 0) {
            this.level = this.level + (this.syncLevel - this.level) / this.turnProgress;
            this.turnProgress--;
         } else {
            this.level = this.syncLevel;
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeDouble(this.level);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      double lastSync = this.syncLevel;
      this.syncLevel = buf.readDouble();
      if (this.syncLevel != lastSync) {
         this.turnProgress = 2;
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.level = nbt.getDouble("level");
      this.targetLevel = nbt.getDouble("targetLevel");
      this.wasRedstone = nbt.getBoolean("redstone");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setDouble("level", this.level);
      nbt.setDouble("targetLevel", this.targetLevel);
      nbt.setBoolean("wasRedstone", this.wasRedstone);
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"FUN:setrods!percent", "FUN:extendrods!percent"};
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:setrods".equals(name) && params.length > 0) {
         int percent = IRORInteractive.parseInt(params[0], 0, 100);
         this.setTarget(percent / 100.0);
         this.markChanged();
         return null;
      } else if ("FUN:extendrods".equals(name) && params.length > 0) {
         int percent = IRORInteractive.parseInt(params[0], -100, 100);
         this.setTarget(MathHelper.clamp_double(this.targetLevel + percent / 100.0, 0.0, 1.0));
         this.markChanged();
         return null;
      } else {
         return null;
      }
   }

   public void setTarget(double target) {
      this.targetLevel = target;
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_pile_control";
   }

   @Callback(
      direct = true,
      doc = "function():number -- Returns current level"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getLevel(Context context, Arguments args) {
      return new Object[]{this.level};
   }

   @Callback(
      direct = true,
      limit = 4,
      doc = "function(targ: number) -- Sets target level (0-100)"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setLevel(Context context, Arguments args) {
      this.setTarget(MathHelper.clamp_double(args.checkDouble(0) / 100.0, 0.0, 1.0));
      return new Object[0];
   }
}
