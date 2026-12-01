// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityMachineHTR3.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import com.hbm.hashup.space.api.fluid.IFluidStandardReceiver;
import com.hbm.hashup.space.api.tile.IPropulsion;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.SolarSystem;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.hashup.space.inventory.fluid.trait.FT_Rocket;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.fauxpointtwelve.DirPos;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.content.SpaceFluids;
import com.hbm.hashup.space.api.SpaceFluidCompat;

public class TileEntityMachineHTR3 extends TileEntityMachineBase implements IPropulsion, IFluidStandardReceiver {
   public FluidTank[] tanks;
   private boolean isOn;
   private float speed;
   public double lastTime;
   public double time;
   private float soundtime;
   private AudioWrapper audio;
   private boolean hasRegistered;
   private int fuelCost;
   AxisAlignedBB bb = null;

   public TileEntityMachineHTR3() {
      super(0);
      this.tanks = new FluidTank[1];
      this.tanks[0] = new FluidTank(SpaceFluids.SUPERHEATED_HYDROGEN, 1280000);
   }

   @Override
   public void updateEntity() {
      if (CelestialBody.inOrbit(this.worldObj)) {
         if (!this.worldObj.isRemote) {
            if (!this.hasRegistered) {
               if (this.isFacingPrograde()) {
                  this.registerPropulsion();
               }

               this.hasRegistered = true;
               this.isOn = false;
            }

            for (DirPos pos : this.getConPos()) {
               for (FluidTank tank : this.tanks) {
                  com.hbm.hashup.space.api.SpaceFluidCompat.subscribe(this, tank.getTankType(), this.worldObj, pos);
               }
            }

            if (this.isOn) {
               this.soundtime++;
               if (this.soundtime == 1.0F) {
                  this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbmhashup:misc.htrstart", 1.5F, 1.0F);
               } else if (this.soundtime > 20.0F) {
                  this.soundtime = 20.0F;
               }
            } else {
               this.soundtime--;
               if (this.soundtime == 19.0F) {
                  this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbmhashup:misc.htrstop", 2.0F, 1.0F);
               } else if (this.soundtime <= 0.0F) {
                  this.soundtime = 0.0F;
               }
            }

            this.networkPackNT(250);
         } else if (this.isOn) {
            this.speed = (float)(this.speed + 0.05);
            if (this.speed > 1.0F) {
               this.speed = 1.0F;
            }

            if (this.soundtime > 18.0F) {
               if (this.audio == null) {
                  this.audio = this.createAudioLoop();
                  this.audio.startSound();
               } else if (!this.audio.isPlaying()) {
                  this.audio = this.rebootAudio(this.audio);
               }

               this.audio.updateVolume(this.getVolume(1.0F));
               this.audio.keepAlive();
               ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getRotation(ForgeDirection.UP);
               NBTTagCompound data = new NBTTagCompound();
               data.setDouble("posX", this.xCoord + dir.offsetX * 7);
               data.setDouble("posY", this.yCoord + 1);
               data.setDouble("posZ", this.zCoord + dir.offsetZ * 7);
               data.setString("type", this.getContrailType(this.tanks[0].getTankType()));
               data.setFloat("scale", 3.0F);
               data.setDouble("moX", dir.offsetX * 10);
               data.setDouble("moY", 0.0);
               data.setDouble("moZ", dir.offsetZ * 10);
               data.setInteger("maxAge", 40 + this.worldObj.rand.nextInt(40));
               MainRegistry.proxy.effectNT(data);
            }
         } else {
            this.speed = (float)(this.speed - 0.05);
            if (this.speed < 0.0F) {
               this.speed = 0.0F;
            }

            if (this.audio != null) {
               this.audio.stopSound();
               this.audio = null;
            }
         }

         this.lastTime = this.time;
         this.time = this.time + this.speed;
      }
   }

   private String getContrailType(FluidType type) {
      if (type == SpaceFluids.GAS_WATZ || type == Fluids.WASTEGAS || type == SpaceFluids.GASEOUS_THORIUM_BROMIDE) {
         return "missileContrailMUD";
      } else if (type == SpaceFluids.GASEOUS_SCHRABIDIUM_BROMIDE) {
         return "missileContrailSCH";
      } else {
         return type != SpaceFluids.GASEOUS_URANIUM_BROMIDE && type != SpaceFluids.GASEOUS_PLUTONIUM_BROMIDE ? "missileContrail" : "missileContrailUP";
      }
   }

   private DirPos[] getConPos() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getRotation(ForgeDirection.UP);
      return new DirPos[]{new DirPos(this.xCoord - dir.offsetX * 6, this.yCoord, this.zCoord - dir.offsetZ * 6, dir)};
   }

   @Override
   public AudioWrapper createAudioLoop() {
      return MainRegistry.proxy.getLoopedSound("hbmhashup:misc.htrloop", this.xCoord, this.yCoord, this.zCoord, 0.25F, 27.5F, 1.0F, 20);
   }

   public void invalidate() {
      super.invalidate();
      if (this.hasRegistered) {
         this.unregisterPropulsion();
         this.hasRegistered = false;
      }

      if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   @Override
   public void onChunkUnload() {
      super.onChunkUnload();
      if (this.hasRegistered) {
         this.unregisterPropulsion();
         this.hasRegistered = false;
      }

      if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(this.isOn);
      buf.writeFloat(this.soundtime);
      buf.writeInt(this.fuelCost);

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].serialize(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.isOn = buf.readBoolean();
      this.soundtime = buf.readFloat();
      this.fuelCost = buf.readInt();

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].deserialize(buf);
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("on", this.isOn);

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].writeToNBT(nbt, "t" + i);
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.isOn = nbt.getBoolean("on");

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].readFromNBT(nbt, "t" + i);
      }
   }

   public boolean isFacingPrograde() {
      return ForgeDirection.getOrientation(this.getBlockMetadata() - 10) == ForgeDirection.SOUTH;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 10, this.yCoord - 3, this.zCoord - 10, this.xCoord + 11, this.yCoord + 4, this.zCoord + 11);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public TileEntity getTileEntity() {
      return this;
   }

   @Override
   public boolean canPerformBurn(int shipMass, double deltaV) {
      FT_Rocket trait = this.tanks[0].getTankType().getTrait(FT_Rocket.class);
      int isp = trait != null ? trait.getISP() : 300;
      this.fuelCost = SolarSystem.getFuelCost(deltaV, shipMass, isp);

      for (FluidTank tank : this.tanks) {
         if (tank.getFill() < this.fuelCost) {
            return false;
         }
      }

      return true;
   }

   @Override
   public void addErrors(List<String> errors) {
      for (FluidTank tank : this.tanks) {
         if (tank.getFill() < this.fuelCost) {
            errors.add(
               EnumChatFormatting.RED
                  + I18nUtil.resolveKey(this.getBlockType().getUnlocalizedName() + ".name")
                  + " - Insufficient fuel: needs "
                  + this.fuelCost
                  + "mB"
            );
         }
      }
   }

   @Override
   public float getThrust() {
      return 8.0E8F;
   }

   @Override
   public int startBurn() {
      this.isOn = true;

      for (FluidTank tank : this.tanks) {
         tank.setFill(tank.getFill() - this.fuelCost);
      }

      return 80;
   }

   @Override
   public int endBurn() {
      this.isOn = false;
      return 80;
   }

   @Override
   public String getName() {
      return "container.htr";
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return this.tanks;
   }
}
