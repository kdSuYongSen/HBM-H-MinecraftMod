package com.hbm.tileentity.turret;

import api.hbm.redstoneoverradio.IRORInteractive;
import com.hbm.lib.Library;
import com.hbm.tileentity.IRadarCommandReceiver;
import com.hbm.tileentity.TilePort;
import cpw.mods.fml.common.Optional.Method;
import java.util.ArrayList;
import java.util.List;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import net.minecraft.entity.Entity;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;

public abstract class TileEntityTurretBaseArtillery extends TileEntityTurretBaseNT implements IRadarCommandReceiver, IRORInteractive {
   protected List<Vec3> targetQueue = new ArrayList<>();

   @Override
   public boolean sendCommandPosition(int x, int y, int z) {
      this.enqueueTarget(x + 0.5, y, z + 0.5);
      return true;
   }

   @Override
   public boolean sendCommandEntity(Entity target) {
      this.enqueueTarget(target.posX, target.posY, target.posZ);
      return true;
   }

   public void enqueueTarget(double x, double y, double z) {
      Vec3 pos = this.getTurretPos();
      Vec3 delta = Vec3.createVectorHelper(x - pos.xCoord, y - pos.yCoord, z - pos.zCoord);
      if (delta.lengthVector() <= this.getDecetorRange()) {
         this.targetQueue.add(Vec3.createVectorHelper(x, y, z));
      }
   }

   @Override
   public float getBaseDamage() {
      return 0.0F;
   }

   public abstract boolean doLOSCheck();

   @Override
   public boolean entityInLOS(Entity e) {
      if (this.doLOSCheck()) {
         return super.entityInLOS(e);
      } else {
         Vec3 pos = this.getTurretPos();
         Vec3 ent = this.getEntityPos(e);
         Vec3 delta = Vec3.createVectorHelper(ent.xCoord - pos.xCoord, ent.yCoord - pos.yCoord, ent.zCoord - pos.zCoord);
         double length = delta.lengthVector();
         if (!(length < this.getDecetorGrace()) && !(length > this.getDecetorRange() * 1.1)) {
            int height = this.worldObj.getHeightValue((int)Math.floor(e.posX), (int)Math.floor(e.posZ));
            return height < e.posY + e.height;
         } else {
            return false;
         }
      }
   }

   @Override
   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         List<TilePort.PortDef> ports = new ArrayList<>();
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getOpposite();
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);

         for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 4; j++) {
               ports.add(
                  TilePort.PortDef.make(
                     this.xCoord + dir.offsetX * (-1 + j) + rot.offsetX * -3,
                     this.yCoord + i,
                     this.zCoord + dir.offsetZ * (-1 + j) + rot.offsetZ * -3 - 1,
                     Library.POS_Z
                  )
               );
               ports.add(
                  TilePort.PortDef.make(
                     this.xCoord + dir.offsetX * (-1 + j) + rot.offsetX * 2,
                     this.yCoord + i,
                     this.zCoord + dir.offsetZ * (-1 + j) + rot.offsetZ * 2 + 1,
                     Library.NEG_Z
                  )
               );
               ports.add(
                  TilePort.PortDef.make(
                     this.xCoord + dir.offsetX * -2 + rot.offsetX * (1 - j) - 1,
                     this.yCoord + i,
                     this.zCoord + dir.offsetZ * -2 + rot.offsetZ * (1 - j),
                     Library.POS_X
                  )
               );
               ports.add(
                  TilePort.PortDef.make(
                     this.xCoord + dir.offsetX * 3 + rot.offsetX * (1 - j) + 1,
                     this.yCoord + i,
                     this.zCoord + dir.offsetZ * 3 + rot.offsetZ * (1 - j),
                     Library.NEG_X
                  )
               );
            }
         }

         this.cachedPorts = ports.toArray(new TilePort.PortDef[0]);
      }

      return this.cachedPorts;
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_artillery";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getCurrentTarget(Context context, Arguments args) {
      return new Object[]{this.targetQueue.get(0).xCoord, this.targetQueue.get(0).yCoord, this.targetQueue.get(0).zCoord};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getTargetDistance(Context context, Arguments args) {
      return new Object[]{
         Math.sqrt(
            Math.pow(this.xCoord - args.checkDouble(0), 2.0)
               + Math.pow(this.yCoord - args.checkDouble(1), 2.0)
               + Math.pow(this.zCoord - args.checkDouble(2), 2.0)
         )
      };
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{
         "FUN:setactive!active (0 or 1)",
         "FUN:targetplayers!enabled (0 or 1)",
         "FUN:targetanimals!enabled (0 or 1)",
         "FUN:targetmobs!enabled (0 or 1)",
         "FUN:targetmachines!enabled (0 or 1)",
         "FUN:addwhitelist!name",
         "FUN:removewhitelist!name",
         "FUN:enqueue!x:y:z"
      };
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      super.runRORFunction(name, params);
      if ("FUN:enqueue".equals(name) && params.length > 2) {
         try {
            int x = Integer.parseInt(params[0]);
            int y = Integer.parseInt(params[1]);
            int z = Integer.parseInt(params[2]);
            this.sendCommandPosition(x, y, z);
            this.markChanged();
         } catch (NumberFormatException var6) {
         }
      }

      return null;
   }
}
