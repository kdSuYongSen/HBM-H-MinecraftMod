package com.hbm.tileentity.machine;

import api.hbm.redstoneoverradio.IRORValueProvider;
import api.hbm.tile.IInfoProviderEC;
import com.hbm.handler.CompatHandler;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.util.ContaminationUtil;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityGeiger extends TileEntity implements SimpleComponent, IInfoProviderEC, CompatHandler.OCComponent, IRORValueProvider {
   int timer = 0;
   float ticker = 0.0F;

   public void updateEntity() {
      this.timer++;
      if (this.timer == 10) {
         this.timer = 0;
         this.ticker = this.check();
         this.worldObj.notifyBlocksOfNeighborChange(this.xCoord, this.yCoord, this.zCoord, this.getBlockType());
      }

      if (this.timer % 5 == 0) {
         if (this.ticker > 0.0F) {
            List<Integer> list = new ArrayList<>();
            if (this.ticker < 1.0F) {
               list.add(0);
            }

            if (this.ticker < 5.0F) {
               list.add(0);
            }

            if (this.ticker < 10.0F) {
               list.add(1);
            }

            if (this.ticker > 5.0F && this.ticker < 15.0F) {
               list.add(2);
            }

            if (this.ticker > 10.0F && this.ticker < 20.0F) {
               list.add(3);
            }

            if (this.ticker > 15.0F && this.ticker < 25.0F) {
               list.add(4);
            }

            if (this.ticker > 20.0F && this.ticker < 30.0F) {
               list.add(5);
            }

            if (this.ticker > 25.0F) {
               list.add(6);
            }

            int r = list.get(this.worldObj.rand.nextInt(list.size()));
            if (r > 0) {
               this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:item.geiger" + r, 1.0F, 1.0F);
            }
         } else if (this.worldObj.rand.nextInt(50) == 0) {
            this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:item.geiger" + (1 + this.worldObj.rand.nextInt(1)), 1.0F, 1.0F);
         }
      }
   }

   public float check() {
      return ChunkRadiationManager.proxy.getRadiation(this.worldObj, this.xCoord, this.yCoord, this.zCoord);
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_geiger";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getRads(Context context, Arguments args) {
      return new Object[]{this.check()};
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      int rads = (int)Math.ceil(this.ticker);
      String chunkPrefix = ContaminationUtil.getPreffixFromRad(rads);
      data.setString("chunkRad", chunkPrefix + rads + " RAD/s");
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return AxisAlignedBB.getBoundingBox(this.xCoord, this.yCoord, this.zCoord, this.xCoord + 1, this.yCoord + 1, this.zCoord + 1);
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:rad"};
   }

   @Override
   public String provideRORValue(String name) {
      return "VAL:rad".equals(name) ? "" + (int)Math.ceil(this.ticker) : null;
   }
}
