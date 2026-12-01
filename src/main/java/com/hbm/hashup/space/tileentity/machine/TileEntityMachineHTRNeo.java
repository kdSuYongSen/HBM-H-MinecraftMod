// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityMachineHTRNeo.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import com.hbm.hashup.space.api.tile.IPropulsion;
import com.hbm.hashup.space.dim.SolarSystem;
import com.hbm.hashup.space.handler.atmosphere.IBlockSealable;
import com.hbm.inventory.recipes.FusionRecipe;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.machine.albion.TileEntityCooledBase;
import com.hbm.tileentity.machine.fusion.IFusionPowerReceiver;
import com.hbm.uninos.GenNode;
import com.hbm.uninos.UniNodespace;
import com.hbm.uninos.networkproviders.PlasmaNetworkProvider;
import com.hbm.hashup.space.util.SpaceMath;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.api.SpaceEnergyCompat;
import com.hbm.hashup.space.api.SpaceFluidCompat;

public class TileEntityMachineHTRNeo extends TileEntityCooledBase implements IPropulsion, IFusionPowerReceiver, IBlockSealable {
   protected GenNode plasmaNode;
   public long plasmaEnergy;
   public long plasmaEnergySync;
   public static long maxPower = 200000000L;
   public static final int COOLANT_USE = 50;
   public float rotor;
   public float prevRotor;
   public float rotorSpeed;
   private float soundtime;
   private AudioWrapper audio;
   private boolean hasRegistered;
   public boolean isOn;
   public int fuelCost;
   public float thrustAmount;
   public FusionRecipe recipe;
   public float plasmaR;
   public float plasmaG;
   public float plasmaB;
   AxisAlignedBB bb = null;

   public TileEntityMachineHTRNeo() {
      super(0);
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (!this.hasRegistered) {
            if (this.isFacingPrograde()) {
               this.registerPropulsion();
            }

            this.hasRegistered = true;
            this.isOn = false;
         }

         for (DirPos pos : this.getConPos()) {
            com.hbm.hashup.space.api.SpaceEnergyCompat.trySubscribe(this, this.worldObj, pos);
            com.hbm.hashup.space.api.SpaceFluidCompat.subscribe(this, this.coolantTanks[0].getTankType(), this.worldObj, pos);
            com.hbm.hashup.space.api.SpaceFluidCompat.provideAny(this, this.coolantTanks[1], this.worldObj, pos);
         }

         this.plasmaEnergySync = this.plasmaEnergy;
         this.temperature += 2.5F;
         if (this.temperature > 293.0F) {
            this.temperature = 293.0F;
         }

         if (this.temperature > 123.0F) {
            int cyclesTemp = (int)Math.ceil(Math.min(this.temperature - 123.0F, 7.5F) / 0.5F);
            int cyclesCool = this.coolantTanks[0].getFill();
            int cyclesHot = this.coolantTanks[1].getMaxFill() - this.coolantTanks[1].getFill();
            int cycles = SpaceMath.min(cyclesTemp, cyclesCool, cyclesHot);
            this.coolantTanks[0].setFill(this.coolantTanks[0].getFill() - cycles);
            this.coolantTanks[1].setFill(this.coolantTanks[1].getFill() + cycles);
            this.temperature -= 0.5F * cycles;
         }

         if (this.isOn) {
            this.soundtime++;
            if (this.soundtime == 1.0F) {
               this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbmhashup:misc.htrfstart", 1.5F, 1.0F);
            } else if (this.soundtime > 30.0F) {
               this.soundtime = 30.0F;
            }
         } else {
            this.soundtime--;
            if (this.soundtime == 29.0F) {
               this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbmhashup:misc.htrstop", 2.0F, 1.0F);
            } else if (this.soundtime <= 0.0F) {
               this.soundtime = 0.0F;
            }
         }

         if (this.plasmaNode == null || this.plasmaNode.expired) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getRotation(ForgeDirection.UP);
            this.plasmaNode = UniNodespace.getNode(
               this.worldObj, this.xCoord + dir.offsetX * -10, this.yCoord, this.zCoord + dir.offsetZ * -10, PlasmaNetworkProvider.THE_PROVIDER
            );
            if (this.plasmaNode == null) {
               this.plasmaNode = new GenNode<>(
                     PlasmaNetworkProvider.THE_PROVIDER, new BlockPos(this.xCoord + dir.offsetX * -10, this.yCoord, this.zCoord + dir.offsetZ * -10)
                  )
                  .setConnections(new DirPos(this.xCoord + dir.offsetX * -11, this.yCoord, this.zCoord + dir.offsetZ * -11, dir));
               UniNodespace.createNode(this.worldObj, this.plasmaNode);
            }
         }

         if (this.plasmaNode != null && this.plasmaNode.hasValidNet()) {
            this.plasmaNode.net.addReceiver(this);
         }

         this.networkPackNT(200);
         this.plasmaEnergy = 0L;
      } else {
         if (this.power < maxPower && !this.isOn) {
            this.rotorSpeed -= 0.125F;
         } else {
            this.rotorSpeed += 0.125F;
         }

         this.rotorSpeed = MathHelper.clamp_float(this.rotorSpeed, 0.0F, 15.0F);
         this.prevRotor = this.rotor;
         this.rotor = this.rotor + this.rotorSpeed;
         if (this.rotor >= 360.0F) {
            this.rotor -= 360.0F;
            this.prevRotor -= 360.0F;
         }

         if (this.isOn) {
            if (this.soundtime > 28.0F) {
               if (this.audio == null) {
                  this.audio = this.createAudioLoop();
                  this.audio.startSound();
               } else if (!this.audio.isPlaying()) {
                  this.audio = this.rebootAudio(this.audio);
               }

               this.audio.updateVolume(this.getVolume(1.0F));
               this.audio.keepAlive();
            }

            this.thrustAmount = (float)(this.thrustAmount + 0.01);
            if (this.thrustAmount > 1.0F) {
               this.thrustAmount = 1.0F;
            }
         } else {
            if (this.audio != null) {
               this.audio.stopSound();
               this.audio = null;
            }

            this.thrustAmount = (float)(this.thrustAmount - 0.01);
            if (this.thrustAmount < 0.0F) {
               this.thrustAmount = 0.0F;
            }
         }
      }
   }

   @Override
   public AudioWrapper createAudioLoop() {
      return MainRegistry.proxy.getLoopedSound("hbmhashup:misc.htrloop", this.xCoord, this.yCoord, this.zCoord, 0.25F, 27.5F, 1.0F, 20);
   }

   @Override
   public void onChunkUnload() {
      super.onChunkUnload();
      if (this.hasRegistered) {
         this.unregisterPropulsion();
         this.hasRegistered = false;
      }
   }

   public void invalidate() {
      super.invalidate();
      if (this.hasRegistered) {
         this.unregisterPropulsion();
         this.hasRegistered = false;
      }

      if (!this.worldObj.isRemote && this.plasmaNode != null) {
         UniNodespace.destroyNode(this.worldObj, this.plasmaNode);
      }
   }

   @Override
   public boolean receivesFusionPower() {
      return true;
   }

   @Override
   public void receiveFusionPower(long fusionPower, double neutronPower, float f1, float f2, float f3) {
      this.plasmaEnergy = fusionPower;
   }

   public DirPos[] getConPos() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      return new DirPos[]{
         new DirPos(this.xCoord - rot.offsetX * 5 - dir.offsetX * 3, this.yCoord - 2, this.zCoord - rot.offsetZ * 5 - dir.offsetZ * 3, dir.getOpposite()),
         new DirPos(this.xCoord - rot.offsetX * -1 - dir.offsetX * 3, this.yCoord - 2, this.zCoord - rot.offsetZ * -1 - dir.offsetZ * 3, dir.getOpposite()),
         new DirPos(this.xCoord - rot.offsetX * 5 - dir.offsetX * -3, this.yCoord - 2, this.zCoord - rot.offsetZ * 5 - dir.offsetZ * -3, dir),
         new DirPos(this.xCoord - rot.offsetX * -1 - dir.offsetX * -3, this.yCoord - 2, this.zCoord - rot.offsetZ * -1 - dir.offsetZ * -3, dir)
      };
   }

   @Override
   public boolean canPerformBurn(int shipMass, double deltaV) {
      this.fuelCost = SolarSystem.getFuelCost(deltaV, shipMass, 250);
      if (this.plasmaEnergySync < this.fuelCost) {
         return false;
      } else {
         return this.power < maxPower ? false : this.isCool();
      }
   }

   @Override
   public void addErrors(List<String> errors) {
      if (this.plasmaEnergySync < this.fuelCost) {
         errors.add(EnumChatFormatting.RED + "Insufficient plasma energy: needs " + SpaceMath.getShortNumber(this.fuelCost) + " TU");
      }

      if (this.power < maxPower) {
         errors.add(EnumChatFormatting.RED + "Insufficient power");
      }

      if (!this.isCool()) {
         errors.add(EnumChatFormatting.RED + "Coolant loop not operational!");
      }
   }

   @Override
   public float getThrust() {
      return 1.6E9F;
   }

   @Override
   public int startBurn() {
      this.isOn = true;
      this.power = 0L;
      return 180;
   }

   @Override
   public int endBurn() {
      this.isOn = false;
      return 180;
   }

   @Override
   public long getMaxPower() {
      return maxPower;
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.plasmaEnergySync);
      buf.writeBoolean(this.isOn);
      buf.writeInt(this.fuelCost);
      buf.writeFloat(this.soundtime);
      if (this.recipe != null) {
         buf.writeBoolean(true);
         buf.writeFloat(this.recipe.r);
         buf.writeFloat(this.recipe.g);
         buf.writeFloat(this.recipe.b);
      } else {
         buf.writeBoolean(false);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.plasmaEnergy = buf.readLong();
      this.isOn = buf.readBoolean();
      this.fuelCost = buf.readInt();
      this.soundtime = buf.readFloat();
      if (buf.readBoolean()) {
         this.plasmaR = buf.readFloat();
         this.plasmaG = buf.readFloat();
         this.plasmaB = buf.readFloat();
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("plasma", this.plasmaEnergy);
      nbt.setBoolean("on", this.isOn);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.plasmaEnergy = nbt.getLong("plasma");
      this.isOn = nbt.getBoolean("on");
   }

   @Override
   public TileEntity getTileEntity() {
      return this;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 11, this.yCoord - 2, this.zCoord - 11, this.xCoord + 12, this.yCoord + 3, this.zCoord + 12);
      }

      return this.bb;
   }

   @Override
   public String getName() {
      return "container.htrfneo";
   }

   public boolean isFacingPrograde() {
      return ForgeDirection.getOrientation(this.getBlockMetadata() - 10) == ForgeDirection.SOUTH;
   }

   @Override
   public boolean isSealed(World world, int x, int y, int z) {
      return true;
   }
}
