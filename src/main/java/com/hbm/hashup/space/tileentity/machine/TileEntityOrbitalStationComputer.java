// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityOrbitalStationComputer.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.orbit.OrbitalStation;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.hashup.space.inventory.container.ContainerOrbitalStationComputer;
import com.hbm.hashup.space.inventory.gui.GUIOrbitalStationComputer;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public class TileEntityOrbitalStationComputer extends TileEntityMachineBase implements IGUIProvider, IControlReceiver {
   public boolean hasDrive;
   AxisAlignedBB bb = null;

   public TileEntityOrbitalStationComputer() {
      super(1);
   }

   public boolean travelTo(CelestialBody body, ItemStack drive) {
      OrbitalStation station = OrbitalStation.getStationFromPosition(this.xCoord, this.zCoord);
      if (station.orbiting == body) {
         return false;
      } else {
         station.travelTo(this.worldObj, body);
         this.slots[0] = drive;
         this.markChanged();
         return true;
      }
   }

   public boolean isTravelling() {
      OrbitalStation station = OrbitalStation.getStationFromPosition(this.xCoord, this.zCoord);
      return station.state != OrbitalStation.StationState.ORBIT;
   }

   @Override
   public String getName() {
      return "container.orbitalStationComputer";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.hasDrive = this.slots[0] != null;
         this.networkPackNT(50);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(this.hasDrive);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.hasDrive = buf.readBoolean();
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerOrbitalStationComputer();
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIOrbitalStationComputer(this);
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return true;
   }

   public void receiveControl(NBTTagCompound data) {
      if (data.hasKey("name")) {
         OrbitalStation station = OrbitalStation.getStationFromPosition(this.xCoord, this.zCoord);
         station.name = data.getString("name");
      }

      if (data.hasKey("gravity")) {
         OrbitalStation station = OrbitalStation.getStationFromPosition(this.xCoord, this.zCoord);
         station.gravityMultiplier = data.getBoolean("gravity") ? 1.0F : 0.0F;
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord, this.yCoord, this.zCoord, this.xCoord + 1, this.yCoord + 2, this.zCoord + 1);
      }

      return this.bb;
   }

    @Override
    public void receiveControl(net.minecraft.entity.player.EntityPlayer player, NBTTagCompound data) {
        this.receiveControl(data);
    }

}
