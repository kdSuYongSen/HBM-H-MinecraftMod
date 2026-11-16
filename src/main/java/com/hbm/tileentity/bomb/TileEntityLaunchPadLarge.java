package com.hbm.tileentity.bomb;

import com.hbm.entity.missile.EntityMissileBaseNT;
import com.hbm.items.weapon.ItemMissile;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.TilePort;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityLaunchPadLarge extends TileEntityLaunchPadBase {
   public int formFactor = -1;
   public boolean erected = false;
   public boolean readyToLoad = false;
   public boolean scheduleErect = false;
   public float lift = 1.0F;
   public float erector = 90.0F;
   public float prevLift = 1.0F;
   public float prevErector = 90.0F;
   public float syncLift;
   public float syncErector;
   private int sync;
   public int delay = 20;
   private AudioWrapper audioLift;
   private AudioWrapper audioErector;
   protected boolean liftMoving = false;
   protected boolean erectorMoving = false;
   AxisAlignedBB bb = null;

   @Override
   public boolean isReadyForLaunch() {
      return this.erected && this.readyToLoad;
   }

   @Override
   public double getLaunchOffset() {
      return 2.0;
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.prevLift = this.lift;
         this.prevErector = this.erector;
         float erectorSpeed = 1.5F;
         float liftSpeed = 0.025F;
         if (!this.isMissileValid()) {
            this.readyToLoad = false;
            this.erected = false;
            this.delay = 20;
         } else {
            if (this.slots[0].getItem() instanceof ItemMissile) {
               ItemMissile missile = (ItemMissile)this.slots[0].getItem();
               this.formFactor = missile.formFactor.ordinal();
               if (missile.formFactor == ItemMissile.MissileFormFactor.ATLAS || missile.formFactor == ItemMissile.MissileFormFactor.HUGE) {
                  erectorSpeed /= 2.0F;
                  liftSpeed /= 2.0F;
               }
            }

            if (this.erector == 90.0F && this.lift == 1.0F) {
               this.readyToLoad = true;
            }
         }

         if (this.power >= 75000L) {
            if (this.delay > 0) {
               this.delay--;
               if (this.delay < 10 && this.scheduleErect) {
                  this.erected = true;
                  this.scheduleErect = false;
               }

               if (this.slots[0] == null || !this.readyToLoad) {
                  if (this.erector < 90.0F) {
                     this.erector = Math.min(this.erector + erectorSpeed, 90.0F);
                     if (this.erector == 90.0F) {
                        this.delay = 20;
                     }
                  } else if (this.lift < 1.0F) {
                     this.lift = Math.min(this.lift + liftSpeed, 1.0F);
                     if (this.erector == 1.0F) {
                        this.readyToLoad = true;
                        this.delay = 20;
                     }
                  }
               }
            } else if (!this.erected && this.readyToLoad) {
               this.state = 1;
               if (this.erector != 0.0F) {
                  this.erector = Math.max(this.erector - erectorSpeed, 0.0F);
                  if (this.erector == 0.0F) {
                     this.delay = 20;
                  }
               } else if (this.lift > 0.0F) {
                  this.lift = Math.max(this.lift - liftSpeed, 0.0F);
                  if (this.lift == 0.0F) {
                     this.scheduleErect = true;
                     this.delay = 20;
                  }
               }
            } else if (this.erector < 90.0F) {
               this.erector = Math.min(this.erector + erectorSpeed, 90.0F);
               if (this.erector == 90.0F) {
                  this.delay = 20;
               }
            } else if (this.lift < 1.0F) {
               this.lift = Math.min(this.lift + liftSpeed, 1.0F);
               if (this.erector == 1.0F) {
                  this.readyToLoad = true;
                  this.delay = 20;
               }
            }
         }

         if (!this.hasFuel() || !this.isMissileValid()) {
            this.state = 0;
         }

         if (this.erected && this.canLaunch()) {
            this.state = 2;
         }

         boolean prevLiftMoving = this.liftMoving;
         boolean prevErectorMoving = this.erectorMoving;
         this.liftMoving = false;
         this.erectorMoving = false;
         if (this.prevLift != this.lift) {
            this.liftMoving = true;
         }

         if (this.prevErector != this.erector) {
            this.erectorMoving = true;
         }

         if (prevLiftMoving && !this.liftMoving) {
            this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:door.wgh_stop", 2.0F, 1.0F);
         }

         if (prevErectorMoving && !this.erectorMoving) {
            this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:door.garage_stop", 2.0F, 1.0F);
         }
      } else {
         this.prevLift = this.lift;
         this.prevErector = this.erector;
         if (this.sync > 0) {
            this.lift = this.lift + (this.syncLift - this.lift) / this.sync;
            this.erector = this.erector + (this.syncErector - this.erector) / this.sync;
            this.sync--;
         } else {
            this.lift = this.syncLift;
            this.erector = this.syncErector;
         }

         if (!this.liftMoving) {
            if (this.audioLift != null) {
               this.audioLift.stopSound();
               this.audioLift = null;
            }
         } else {
            if (this.audioLift == null || !this.audioLift.isPlaying()) {
               this.audioLift = MainRegistry.proxy.getLoopedSound("hbm:door.wgh_start", this.xCoord, this.yCoord, this.zCoord, 0.75F, 25.0F, 1.0F, 5);
               this.audioLift.startSound();
            }

            this.audioLift.keepAlive();
         }

         if (!this.erectorMoving) {
            if (this.audioErector != null) {
               this.audioErector.stopSound();
               this.audioErector = null;
            }
         } else {
            if (this.audioErector == null || !this.audioErector.isPlaying()) {
               this.audioErector = MainRegistry.proxy.getLoopedSound("hbm:door.garage_move", this.xCoord, this.yCoord, this.zCoord, 1.5F, 25.0F, 1.0F, 5);
               this.audioErector.startSound();
            }

            this.audioErector.keepAlive();
         }

         if (this.erected
            && (this.formFactor == ItemMissile.MissileFormFactor.HUGE.ordinal() || this.formFactor == ItemMissile.MissileFormFactor.ATLAS.ordinal())
            && this.tanks[1].getFill() > 0) {
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "tower");
            data.setFloat("lift", 0.0F);
            data.setFloat("base", 0.5F);
            data.setFloat("max", 2.0F);
            data.setInteger("life", 70 + this.worldObj.rand.nextInt(30));
            data.setDouble("posX", this.xCoord + 0.5 + this.worldObj.rand.nextGaussian() * 0.5);
            data.setDouble("posZ", this.zCoord + 0.5 + this.worldObj.rand.nextGaussian() * 0.5);
            data.setDouble("posY", this.yCoord + 2);
            data.setBoolean("noWind", true);
            data.setFloat("alphaMod", 2.0F);
            data.setFloat("strafe", 0.05F);

            for (int i = 0; i < 3; i++) {
               MainRegistry.proxy.effectNT(data);
            }
         }

         List<EntityMissileBaseNT> entities = this.worldObj
            .getEntitiesWithinAABB(
               EntityMissileBaseNT.class,
               AxisAlignedBB.getBoundingBox(this.xCoord - 0.5, this.yCoord, this.zCoord - 0.5, this.xCoord + 1.5, this.yCoord + 10, this.zCoord + 1.5)
            );
         if (!entities.isEmpty()) {
            for (int i = 0; i < 15; i++) {
               ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
               if (this.worldObj.rand.nextBoolean()) {
                  dir = dir.getOpposite();
               }

               float moX = (float)(this.worldObj.rand.nextGaussian() * 0.15F + 0.75) * dir.offsetX;
               float moZ = (float)(this.worldObj.rand.nextGaussian() * 0.15F + 0.75) * dir.offsetZ;
               NBTTagCompound data = new NBTTagCompound();
               data.setDouble("posX", this.xCoord + 0.5);
               data.setDouble("posY", this.yCoord + 0.25);
               data.setDouble("posZ", this.zCoord + 0.5);
               data.setString("type", "launchSmoke");
               data.setDouble("moX", moX);
               data.setDouble("moY", 0.0);
               data.setDouble("moZ", moZ);
               MainRegistry.proxy.effectNT(data);
            }
         }
      }

      super.updateEntity();
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(this.liftMoving);
      buf.writeBoolean(this.erectorMoving);
      buf.writeBoolean(this.erected);
      buf.writeBoolean(this.readyToLoad);
      buf.writeByte((byte)this.formFactor);
      buf.writeFloat(this.lift);
      buf.writeFloat(this.erector);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.liftMoving = buf.readBoolean();
      this.erectorMoving = buf.readBoolean();
      this.erected = buf.readBoolean();
      this.readyToLoad = buf.readBoolean();
      this.formFactor = buf.readByte();
      this.syncLift = buf.readFloat();
      this.syncErector = buf.readFloat();
      if (this.lift != this.syncLift || this.erector != this.syncErector) {
         this.sync = 3;
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.erected = nbt.getBoolean("erected");
      this.readyToLoad = nbt.getBoolean("readyToLoad");
      this.lift = nbt.getFloat("lift");
      this.erector = nbt.getFloat("erector");
      this.formFactor = nbt.getInteger("formFactor");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("erected", this.erected);
      nbt.setBoolean("readyToLoad", this.readyToLoad);
      nbt.setFloat("lift", this.lift);
      nbt.setFloat("erector", this.erector);
      nbt.setInteger("formFactor", this.formFactor);
   }

   @Override
   public void finalizeLaunch(Entity missile) {
      super.finalizeLaunch(missile);
      this.erected = false;
   }

   @Override
   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + 4, this.yCoord, this.zCoord - 2, Library.POS_X),
            TilePort.PortDef.make(this.xCoord + 4, this.yCoord, this.zCoord + 2, Library.POS_X),
            TilePort.PortDef.make(this.xCoord - 4, this.yCoord, this.zCoord - 2, Library.NEG_X),
            TilePort.PortDef.make(this.xCoord - 4, this.yCoord, this.zCoord + 2, Library.NEG_X),
            TilePort.PortDef.make(this.xCoord - 2, this.yCoord, this.zCoord + 4, Library.POS_Z),
            TilePort.PortDef.make(this.xCoord + 2, this.yCoord, this.zCoord + 4, Library.POS_Z),
            TilePort.PortDef.make(this.xCoord - 2, this.yCoord, this.zCoord - 4, Library.NEG_Z),
            TilePort.PortDef.make(this.xCoord + 2, this.yCoord, this.zCoord - 4, Library.NEG_Z)
         };
      }

      return this.cachedPorts;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 10, this.yCoord, this.zCoord - 10, this.xCoord + 11, this.yCoord + 15, this.zCoord + 11);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
