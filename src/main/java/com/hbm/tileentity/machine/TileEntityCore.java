package com.hbm.tileentity.machine;

import api.hbm.tile.IInfoProviderEC;
import com.hbm.config.BombConfig;
import com.hbm.entity.effect.EntityCloudFleijaRainbow;
import com.hbm.entity.logic.EntityNukeExplosionMK3;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.inventory.container.ContainerCore;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUICore;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemCatalyst;
import com.hbm.lib.Library;
import com.hbm.lib.ModDamageSource;
import com.hbm.saveddata.satellites.SatelliteRayScan;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.ArmorUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.Iterator;
import java.util.Map.Entry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class TileEntityCore extends TileEntityMachineBase implements IGUIProvider, IInfoProviderEC {
   public int field;
   public int heat;
   public int color;
   public FluidTank[] tanks;
   private boolean lastTickValid = false;
   public boolean meltdownTick = false;
   protected int consumption;
   protected int prevConsumption;
   AxisAlignedBB bb = null;

   public TileEntityCore() {
      super(3);
      this.tanks = new FluidTank[2];
      this.tanks[0] = new FluidTank(Fluids.DEUTERIUM, 128000);
      this.tanks[1] = new FluidTank(Fluids.TRITIUM, 128000);
   }

   @Override
   public String getName() {
      return "container.dfcCore";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.prevConsumption = this.consumption;
         this.consumption = 0;
         int chunkX = this.xCoord >> 4;
         int chunkZ = this.zCoord >> 4;
         this.meltdownTick = false;
         this.lastTickValid = this.worldObj.getChunkProvider().chunkExists(chunkX, chunkZ)
            && this.worldObj.getChunkProvider().chunkExists(chunkX + 1, chunkZ + 1)
            && this.worldObj.getChunkProvider().chunkExists(chunkX + 1, chunkZ - 1)
            && this.worldObj.getChunkProvider().chunkExists(chunkX - 1, chunkZ + 1)
            && this.worldObj.getChunkProvider().chunkExists(chunkX - 1, chunkZ - 1);
         if (this.lastTickValid && this.heat > 0 && this.heat >= this.field) {
            int fill = this.tanks[0].getFill() + this.tanks[1].getFill();
            int max = this.tanks[0].getMaxFill() + this.tanks[1].getMaxFill();
            int mod = this.heat * 10;
            int size = Math.max(Math.min(fill * mod / max, 1000), 50);
            boolean canExplode = true;
            Iterator<Entry<EntityNukeExplosionMK3.ATEntry, Long>> it = EntityNukeExplosionMK3.at.entrySet().iterator();

            while (it.hasNext()) {
               Entry<EntityNukeExplosionMK3.ATEntry, Long> next = it.next();
               if (next.getValue() < this.worldObj.getTotalWorldTime()) {
                  it.remove();
               } else {
                  EntityNukeExplosionMK3.ATEntry entry = next.getKey();
                  if (entry.dim == this.worldObj.provider.dimensionId) {
                     Vec3 vec = Vec3.createVectorHelper(this.xCoord + 0.5 - entry.x, this.yCoord + 0.5 - entry.y, this.zCoord + 0.5 - entry.z);
                     if (vec.lengthVector() < 300.0) {
                        canExplode = false;
                        break;
                     }
                  }
               }
            }

            if (canExplode) {
               EntityNukeExplosionMK3 ex = new EntityNukeExplosionMK3(this.worldObj);
               ex.posX = this.xCoord + 0.5;
               ex.posY = this.yCoord + 0.5;
               ex.posZ = this.zCoord + 0.5;
               ex.destructionRange = size;
               ex.speed = BombConfig.blastSpeed;
               ex.coefficient = 1.0F;
               ex.waste = false;
               this.worldObj.spawnEntityInWorld(ex);
               this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "random.explode", 100000.0F, 1.0F);
               EntityCloudFleijaRainbow cloud = new EntityCloudFleijaRainbow(this.worldObj, size);
               cloud.posX = this.xCoord;
               cloud.posY = this.yCoord;
               cloud.posZ = this.zCoord;
               this.worldObj.spawnEntityInWorld(cloud);
            } else {
               this.meltdownTick = true;
               ChunkRadiationManager.proxy.incrementRad(this.worldObj, this.xCoord, this.yCoord, this.zCoord, 100.0F);
            }
         }

         if (this.slots[0] != null
            && this.slots[2] != null
            && this.slots[0].getItem() instanceof ItemCatalyst
            && this.slots[2].getItem() instanceof ItemCatalyst) {
            this.color = this.calcAvgHex(((ItemCatalyst)this.slots[0].getItem()).getColor(), ((ItemCatalyst)this.slots[2].getItem()).getColor());
         } else {
            this.color = 0;
         }

         if (this.heat > 0) {
            this.radiation();
            if (this.worldObj.getTotalWorldTime() % 100L == 0L) {
               SatelliteRayScan.reportEvent(this.worldObj, this.xCoord, this.yCoord, this.zCoord, "HIGH_ENERGY_PARTICLES", 200);
            }
         }

         this.networkPackNT(250);
         this.heat = 0;
         if (this.lastTickValid && this.field > 0) {
            this.field--;
         }

         this.markDirty();
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      this.tanks[0].serialize(buf);
      this.tanks[1].serialize(buf);
      buf.writeInt(this.field);
      buf.writeInt(this.heat);
      buf.writeInt(this.color);
      buf.writeBoolean(this.meltdownTick);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.tanks[0].deserialize(buf);
      this.tanks[1].deserialize(buf);
      this.field = buf.readInt();
      this.heat = buf.readInt();
      this.color = buf.readInt();
      this.meltdownTick = buf.readBoolean();
   }

   private void radiation() {
      double scale = this.meltdownTick ? 5.0 : 3.0;
      double range = this.meltdownTick ? 50.0 : 10.0;

      for (Entity e : this.worldObj
         .getEntitiesWithinAABBExcludingEntity(
            null,
            AxisAlignedBB.getBoundingBox(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5)
               .expand(range, range, range)
         )) {
         if ((!(e instanceof EntityPlayer) || !ArmorUtil.checkForHazmat((EntityPlayer)e))
            && !Library.isObstructed(this.worldObj, this.xCoord + 0.5, this.yCoord + 0.5 + 6.0, this.zCoord + 0.5, e.posX, e.posY + e.getEyeHeight(), e.posZ)) {
            e.attackEntityFrom(ModDamageSource.ams, 1000.0F);
            e.setFire(3);
         }
      }

      for (Entity ex : this.worldObj
         .getEntitiesWithinAABBExcludingEntity(
            null,
            AxisAlignedBB.getBoundingBox(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5)
               .expand(scale, scale, scale)
         )) {
         if (!(ex instanceof EntityPlayer) || !ArmorUtil.checkForHaz2((EntityPlayer)ex)) {
            ex.attackEntityFrom(ModDamageSource.amsCore, 10000.0F);
         }
      }
   }

   public int getFieldScaled(int i) {
      return this.field * i / 100;
   }

   public int getHeatScaled(int i) {
      return this.heat * i / 100;
   }

   public boolean isReady() {
      if (!this.lastTickValid) {
         return false;
      } else if (this.getCore() == 0) {
         return false;
      } else {
         return this.color == 0
            ? false
            : !(this.getFuelEfficiency(this.tanks[0].getTankType()) <= 0.0F) && !(this.getFuelEfficiency(this.tanks[1].getTankType()) <= 0.0F);
      }
   }

   public long burn(long joules) {
      if (!this.isReady()) {
         return joules;
      } else {
         int demand = (int)Math.ceil(joules / 1000.0);
         if (this.tanks[0].getFill() >= demand && this.tanks[1].getFill() >= demand) {
            this.consumption += demand;
            this.heat = this.heat + (int)Math.ceil(joules / 10000.0);
            this.tanks[0].setFill(this.tanks[0].getFill() - demand);
            this.tanks[1].setFill(this.tanks[1].getFill() - demand);
            return (long)(
               (float)(joules * this.getCore()) * this.getFuelEfficiency(this.tanks[0].getTankType()) * this.getFuelEfficiency(this.tanks[1].getTankType())
            );
         } else {
            return joules;
         }
      }
   }

   public float getFuelEfficiency(FluidType type) {
      if (type == Fluids.HYDROGEN) {
         return 1.0F;
      } else if (type == Fluids.DEUTERIUM) {
         return 1.5F;
      } else if (type == Fluids.TRITIUM) {
         return 1.7F;
      } else if (type == Fluids.OXYGEN) {
         return 1.2F;
      } else if (type == Fluids.PEROXIDE) {
         return 1.4F;
      } else if (type == Fluids.XENON) {
         return 1.5F;
      } else if (type == Fluids.SAS3) {
         return 2.0F;
      } else if (type == Fluids.BALEFIRE) {
         return 2.5F;
      } else if (type == Fluids.AMAT) {
         return 2.2F;
      } else {
         return type == Fluids.ASCHRAB ? 2.7F : 0.0F;
      }
   }

   public int getCore() {
      if (this.slots[1] == null) {
         return 0;
      } else if (this.slots[1].getItem() == ModItems.ams_core_sing) {
         return 500;
      } else if (this.slots[1].getItem() == ModItems.ams_core_wormhole) {
         return 650;
      } else if (this.slots[1].getItem() == ModItems.ams_core_eyeofharmony) {
         return 800;
      } else {
         return this.slots[1].getItem() == ModItems.ams_core_thingy ? 2500 : 0;
      }
   }

   private int calcAvgHex(int h1, int h2) {
      int r1 = (h1 & 0xFF0000) >> 16;
      int g1 = (h1 & 0xFF00) >> 8;
      int b1 = (h1 & 0xFF) >> 0;
      int r2 = (h2 & 0xFF0000) >> 16;
      int g2 = (h2 & 0xFF00) >> 8;
      int b2 = (h2 & 0xFF) >> 0;
      int r = (r1 + r2) / 2 << 16;
      int g = (g1 + g2) / 2 << 8;
      int b = (b1 + b2) / 2 << 0;
      return r | g | b;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.tanks[0].readFromNBT(nbt, "fuel1");
      this.tanks[1].readFromNBT(nbt, "fuel2");
      this.field = nbt.getInteger("field");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.tanks[0].writeToNBT(nbt, "fuel1");
      this.tanks[1].writeToNBT(nbt, "fuel2");
      nbt.setInteger("field", this.field);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(
            this.xCoord + 0.5 - 4.0,
            this.yCoord + 0.5 - 4.0,
            this.zCoord + 0.5 - 4.0,
            this.xCoord + 0.5 + 5.0,
            this.yCoord + 0.5 + 5.0,
            this.zCoord + 0.5 + 5.0
         );
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerCore(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUICore(player.inventory, this);
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setDouble("consumption", this.prevConsumption);
   }
}
