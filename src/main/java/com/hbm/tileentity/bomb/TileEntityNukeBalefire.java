package com.hbm.tileentity.bomb;

import com.hbm.entity.effect.EntityNukeTorex;
import com.hbm.entity.logic.EntityBalefire;
import com.hbm.inventory.container.ContainerNukeFstbmb;
import com.hbm.inventory.gui.GUINukeFstbmb;
import com.hbm.items.ModItems;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public class TileEntityNukeBalefire extends TileEntityMachineBase implements IGUIProvider {
   public boolean loaded;
   public boolean started;
   public int timer = 18000;

   public TileEntityNukeBalefire() {
      super(2);
   }

   @Override
   public String getName() {
      return "container.nukeFstbmb";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.loaded = this.isLoaded();
         if (!this.loaded) {
            this.started = false;
         }

         if (this.started) {
            this.timer--;
            if (this.timer % 20 == 0) {
               this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:weapon.fstbmbPing", 5.0F, 1.0F);
            }

            if (this.timer <= 0) {
               this.explode();
            }
         }

         this.networkPackNT(250);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeInt(this.timer);
      buf.writeBoolean(this.started);
      buf.writeBoolean(this.loaded);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.timer = buf.readInt();
      this.started = buf.readBoolean();
      this.loaded = buf.readBoolean();
   }

   @Override
   public void handleButtonPacket(int value, int meta) {
      if (meta == 0 && this.isLoaded()) {
         this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:weapon.fstbmbStart", 5.0F, 1.0F);
         this.started = true;
      }

      if (meta == 1 && value >= 1 && value <= 999) {
         this.timer = value * 20;
      }
   }

   @Override
   public boolean isLoaded() {
      return this.hasEgg() && this.hasBattery();
   }

   public boolean hasEgg() {
      return this.slots[0] != null && this.slots[0].getItem() == ModItems.egg_balefire;
   }

   public boolean hasBattery() {
      return this.getBattery() > 0;
   }

   public int getBattery() {
      if (this.slots[1] != null && this.slots[1].getItem() == ModItems.battery_spark) {
         return 1;
      } else {
         return this.slots[1] != null && this.slots[1].getItem() == ModItems.battery_trixite ? 2 : 0;
      }
   }

   public void explode() {
      for (int i = 0; i < this.slots.length; i++) {
         this.slots[i] = null;
      }

      this.worldObj.func_147480_a(this.xCoord, this.yCoord, this.zCoord, false);
      EntityBalefire bf = new EntityBalefire(this.worldObj);
      bf.posX = this.xCoord + 0.5;
      bf.posY = this.yCoord + 0.5;
      bf.posZ = this.zCoord + 0.5;
      bf.destructionRange = 250;
      this.worldObj.spawnEntityInWorld(bf);
      EntityNukeTorex.statFacBale(this.worldObj, this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, 250.0F);
   }

   public String getMinutes() {
      String mins = "" + this.timer / 1200;
      if (mins.length() == 1) {
         mins = "0" + mins;
      }

      return mins;
   }

   public String getSeconds() {
      String mins = "" + this.timer / 20 % 60;
      if (mins.length() == 1) {
         mins = "0" + mins;
      }

      return mins;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.started = nbt.getBoolean("started");
      this.timer = nbt.getInteger("timer");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("started", this.started);
      nbt.setInteger("timer", this.timer);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerNukeFstbmb(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUINukeFstbmb(player.inventory, this);
   }
}
