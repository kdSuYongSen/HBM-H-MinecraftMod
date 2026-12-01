// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/bomb/TileEntityAntimatter.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.bomb;

import com.hbm.entity.effect.EntityNukeTorex;
import com.hbm.hashup.space.entity.logic.SpaceEntityBalefire;
import com.hbm.hashup.space.inventory.container.ContainerNukeAntimatter;
import com.hbm.hashup.space.inventory.gui.GUINukeAntimatter;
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
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import com.hbm.hashup.space.content.SpaceItems;

public class TileEntityAntimatter extends TileEntityMachineBase implements IGUIProvider {
   public boolean loaded;
   public boolean started;
   public int timer = 18000;

   public TileEntityAntimatter() {
      super(8);
   }

   @Override
   public String getName() {
      return "container.nukeAntimatter";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (!this.isLoaded()) {
            this.started = false;
         }

         if (this.started) {
            this.timer--;
            if (this.timer % 20 == 0) {
               this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:weapon.fstbmbPing", 5.0F, 1.0F);
            }
         }

         if (this.timer <= 0) {
            this.explode();
         }

         this.networkPackNT(250);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeInt(this.timer);
      buf.writeBoolean(this.isLoaded());
      buf.writeBoolean(this.started);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.timer = buf.readInt();
      this.loaded = buf.readBoolean();
      this.started = buf.readBoolean();
   }

   @Override
   public void handleButtonPacket(int value, int meta) {
      if (meta == 0 && this.isLoaded()) {
         this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:weapon.fstbmbStart", 5.0F, 1.0F);
         this.started = true;
      }

      if (meta == 1) {
         this.timer = value * 20;
      }
   }

   @Override
   public boolean isLoaded() {
      return this.hasAmatCore() && this.hasRest();
   }

   public boolean hasAmatCore() {
      return this.slots[2] != null && this.slots[2].getItem() == ModItems.pellet_antimatter;
   }

   public boolean hasRest() {
      return this.getRest() > 0;
   }

   public int getRest() {
      return this.slots[0] != null
            && this.slots[1] != null
            && this.slots[3] != null
            && this.slots[4] != null
            && this.slots[1].getItem() == ModItems.particle_lead
            && this.slots[0].getItem() == ModItems.particle_lead
            && this.slots[3].getItem() == SpaceItems.ingot_hafnium
            && this.slots[4].getItem() == SpaceItems.ingot_hafnium
         ? 1
         : 0;
   }

   public void explode() {
      for (int i = 0; i < this.slots.length; i++) {
         this.slots[i] = null;
      }

      this.worldObj.func_147480_a(this.xCoord, this.yCoord, this.zCoord, false);
      SpaceEntityBalefire bf = new SpaceEntityBalefire(this.worldObj);
      bf.antimatter();
      bf.posX = this.xCoord + 0.5;
      bf.posY = this.yCoord + 0.5;
      bf.posZ = this.zCoord + 0.5;
      bf.destructionRange = 150;
      this.worldObj.spawnEntityInWorld(bf);
      // 上游这里调 EntityNukeTorex.startFacAnti(...)，但那是 Space 版核爆云的静态工厂，
      // 本分支的 EntityNukeTorex 只有实例方法。这里按同样的参数就地展开（缩放 0.5~5、type=2）。
      EntityNukeTorex torex = new EntityNukeTorex(this.worldObj)
         .setScale(MathHelper.clamp_float(1000.0F * 0.01F, 0.5F, 5.0F)).setType(2);
      torex.setPosition(this.xCoord + 0.5, this.yCoord + 5, this.zCoord + 0.5);
      this.worldObj.spawnEntityInWorld(torex);
      com.hbm.util.TrackerUtil.setTrackingRange(this.worldObj, torex, 1000);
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
      return new ContainerNukeAntimatter(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUINukeAntimatter(player.inventory, this);
   }
}
