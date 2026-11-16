package com.hbm.tileentity.machine.storage;

import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.extprop.HbmPlayerProps;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.trait.FT_Corrosive;
import com.hbm.inventory.fluid.trait.FT_Flammable;
import com.hbm.inventory.fluid.trait.FluidTrait;
import com.hbm.inventory.fluid.trait.FluidTraitSimple;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IOverpressurable;
import com.hbm.tileentity.IPersistentNBT;
import com.hbm.tileentity.IRepairable;
import com.hbm.tileentity.TilePort;
import com.hbm.util.ParticleUtil;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineFluidTank
   extends TileEntityBarrel
   implements IFluidStandardTransceiverMK2,
   IPersistentNBT,
   IOverpressurable,
   IRepairable,
   IFluidCopiable,
   IRORValueProvider,
   IRORInteractive {
   public boolean hasExploded = false;
   public boolean onFire = false;
   public Explosion lastExplosion = null;
   AxisAlignedBB bb = null;
   List<RecipesCommon.AStack> repair = new ArrayList<>();

   public TileEntityMachineFluidTank() {
      super(256000);
   }

   @Override
   public long getReceiverSpeed(FluidType type, int pressure) {
      return this.hasExploded ? 0L : (this.mode != 0 && this.mode != 1 ? 0L : Math.max(500, (this.tank.getMaxFill() - this.tank.getFill()) / 100));
   }

   @Override
   public long getProviderSpeed(FluidType type, int pressure) {
      return this.hasExploded ? 0L : (this.mode != 1 && this.mode != 2 ? 0L : Math.max(500, this.tank.getFill() / 100));
   }

   @Override
   public String getName() {
      return "container.fluidtank";
   }

   @Override
   public byte getComparatorPower() {
      if (this.tank.getFill() == 0) {
         return 0;
      } else {
         double frac = (double)this.tank.getFill() / this.tank.getMaxFill() * 15.0;
         return (byte)MathHelper.clamp_int((int)frac + 1, 0, 15);
      }
   }

   @Override
   public void updateEntity() {
      super.updateEntity();
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);

      for (EntityPlayer player : this.worldObj
         .getEntitiesWithinAABB(
            EntityPlayer.class,
            AxisAlignedBB.getBoundingBox(this.xCoord, this.yCoord, this.zCoord, this.xCoord + 1, this.yCoord + 2.875, this.zCoord + 1)
               .offset(dir.offsetX * 0.5 - rot.offsetX * 2.25, 0.0, dir.offsetZ * 0.5 - rot.offsetZ * 2.25)
         )) {
         HbmPlayerProps props = HbmPlayerProps.getData(player);
         props.isOnLadder = true;
      }
   }

   @Override
   public int trackingRange() {
      return 150;
   }

   @Override
   public void checkFluidInteraction() {
      if (this.tank.getTankType().isAntimatter()) {
         new ExplosionVNT(this.worldObj, this.xCoord + 0.5, this.yCoord + 1.5, this.zCoord + 0.5, 5.0F)
            .makeAmat()
            .setBlockAllocator(null)
            .setBlockProcessor(null)
            .explode();
         this.explode();
         this.tank.setFill(0);
      }

      if (this.tank.getTankType().hasTrait(FT_Corrosive.class) && this.tank.getTankType().getTrait(FT_Corrosive.class).isHighlyCorrosive()) {
         this.explode();
      }

      if (this.hasExploded) {
         int leaking = 0;
         if (this.tank.getTankType().isAntimatter()) {
            leaking = this.tank.getFill();
         } else if (!this.tank.getTankType().hasTrait(FluidTraitSimple.FT_Gaseous.class)
            && !this.tank.getTankType().hasTrait(FluidTraitSimple.FT_Gaseous_ART.class)) {
            leaking = Math.min(this.tank.getFill(), this.tank.getMaxFill() / 10000);
         } else {
            leaking = Math.min(this.tank.getFill(), this.tank.getMaxFill() / 100);
         }

         this.updateLeak(leaking);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(this.hasExploded);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.hasExploded = buf.readBoolean();
   }

   public void explode() {
      this.hasExploded = true;
      this.onFire = this.tank.getTankType().hasTrait(FT_Flammable.class);
      this.markChanged();
   }

   public void updateLeak(int amount) {
      if (this.hasExploded) {
         if (amount > 0) {
            this.tank.getTankType().onFluidRelease(this, this.tank, amount);
            this.tank.setFill(Math.max(0, this.tank.getFill() - amount));
            FluidType type = this.tank.getTankType();
            if (type.hasTrait(FluidTraitSimple.FT_Amat.class)) {
               new ExplosionVNT(this.worldObj, this.xCoord + 0.5, this.yCoord + 1.5, this.zCoord + 0.5, 5.0F)
                  .makeAmat()
                  .setBlockAllocator(null)
                  .setBlockProcessor(null)
                  .explode();
            } else if (type.hasTrait(FT_Flammable.class) && this.onFire) {
               for (Entity e : this.worldObj
                  .getEntitiesWithinAABB(
                     Entity.class,
                     AxisAlignedBB.getBoundingBox(this.xCoord - 1.5, this.yCoord, this.zCoord - 1.5, this.xCoord + 2.5, this.yCoord + 5, this.zCoord + 2.5)
                  )) {
                  e.setFire(5);
               }

               Random rand = this.worldObj.rand;
               ParticleUtil.spawnGasFlame(
                  this.worldObj,
                  this.xCoord + rand.nextDouble(),
                  this.yCoord + 0.5 + rand.nextDouble(),
                  this.zCoord + rand.nextDouble(),
                  rand.nextGaussian() * 0.2,
                  0.1,
                  rand.nextGaussian() * 0.2
               );
               if (this.worldObj.getTotalWorldTime() % 5L == 0L) {
                  FluidTrait.onRelease(
                     this.worldObj, this.xCoord, this.yCoord, this.zCoord, this.tank.getTankType(), this.tank, FluidTrait.FluidReleaseType.BURN, amount * 5
                  );
               }
            } else if (type.hasTrait(FluidTraitSimple.FT_Gaseous.class) || type.hasTrait(FluidTraitSimple.FT_Gaseous_ART.class)) {
               if (this.worldObj.getTotalWorldTime() % 5L == 0L) {
                  NBTTagCompound data = new NBTTagCompound();
                  data.setString("type", "tower");
                  data.setFloat("lift", 1.0F);
                  data.setFloat("base", 1.0F);
                  data.setFloat("max", 5.0F);
                  data.setInteger("life", 100 + this.worldObj.rand.nextInt(20));
                  data.setInteger("color", this.tank.getTankType().getColor());
                  PacketDispatcher.wrapper
                     .sendToAllAround(
                        new AuxParticlePacketNT(data, this.xCoord + 0.5, this.yCoord + 1, this.zCoord + 0.5),
                        new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 150.0)
                     );
               }

               if (this.worldObj.getTotalWorldTime() % 5L == 0L) {
                  FluidTrait.onRelease(
                     this.worldObj, this.xCoord, this.yCoord, this.zCoord, this.tank.getTankType(), this.tank, FluidTrait.FluidReleaseType.SPILL, amount * 5
                  );
               }
            }
         }
      }
   }

   @Override
   public void explode(World world, int x, int y, int z) {
      if (!this.hasExploded) {
         this.onFire = this.tank.getTankType().hasTrait(FT_Flammable.class);
         this.hasExploded = true;
         this.markChanged();
      }
   }

   @Override
   public void tryExtinguish(World world, int x, int y, int z, IRepairable.EnumExtinguishType type) {
      if (this.hasExploded && this.onFire) {
         if (type == IRepairable.EnumExtinguishType.WATER) {
            if (!this.tank.getTankType().hasTrait(FluidTraitSimple.FT_Liquid.class)) {
               this.onFire = false;
               this.markChanged();
               return;
            }

            this.worldObj.newExplosion(null, this.xCoord + 0.5, this.yCoord + 1.5, this.zCoord + 0.5, 5.0F, true, true);
         }

         if (type == IRepairable.EnumExtinguishType.FOAM || type == IRepairable.EnumExtinguishType.CO2) {
            this.onFire = false;
            this.markChanged();
         }
      }
   }

   @Override
   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + dir.offsetX + rot.offsetX, this.yCoord, this.zCoord + dir.offsetZ + rot.offsetZ, dir),
            TilePort.PortDef.make(this.xCoord + dir.offsetX - rot.offsetX, this.yCoord, this.zCoord + dir.offsetZ - rot.offsetZ, dir),
            TilePort.PortDef.make(this.xCoord - dir.offsetX - rot.offsetX, this.yCoord, this.zCoord - dir.offsetZ - rot.offsetZ, dir.getOpposite()),
            TilePort.PortDef.make(this.xCoord - dir.offsetX + rot.offsetX, this.yCoord, this.zCoord - dir.offsetZ + rot.offsetZ, dir.getOpposite())
         };
      }

      return this.cachedPorts;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 2, this.yCoord, this.zCoord - 2, this.xCoord + 3, this.yCoord + 3, this.zCoord + 3);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.hasExploded = nbt.getBoolean("exploded");
      this.onFire = nbt.getBoolean("onFire");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("exploded", this.hasExploded);
      nbt.setBoolean("onFire", this.onFire);
   }

   @Override
   public void writeNBT(NBTTagCompound nbt) {
      if (this.tank.getFill() != 0 || this.hasExploded) {
         NBTTagCompound data = new NBTTagCompound();
         this.tank.writeToNBT(data, "tank");
         data.setShort("mode", this.mode);
         data.setBoolean("hasExploded", this.hasExploded);
         data.setBoolean("onFire", this.onFire);
         nbt.setTag("persistent", data);
      }
   }

   @Override
   public void readNBT(NBTTagCompound nbt) {
      NBTTagCompound data = nbt.getCompoundTag("persistent");
      this.tank.readFromNBT(data, "tank");
      this.mode = data.getShort("mode");
      this.hasExploded = data.getBoolean("hasExploded");
      this.onFire = data.getBoolean("onFire");
   }

   @Override
   public boolean canConnect(FluidType fluid, ForgeDirection dir) {
      return true;
   }

   @Override
   public boolean isDamaged() {
      return this.hasExploded;
   }

   @Override
   public List<RecipesCommon.AStack> getRepairMaterials() {
      if (!this.repair.isEmpty()) {
         return this.repair;
      } else {
         this.repair.add(new RecipesCommon.OreDictStack(OreDictManager.STEEL.plate(), 6));
         return this.repair;
      }
   }

   @Override
   public void repair(EntityPlayer player) {
      this.hasExploded = false;
      this.markChanged();
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:type", "VAL:fill", "VAL:fillpercent", "FUN:setmode!mode (0-3)", "FUN:setmode!mode:fallback (0-3)"};
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:type".equals(name)) {
         return this.tank.getTankType().getName();
      } else if ("VAL:fill".equals(name)) {
         return "" + this.tank.getFill();
      } else {
         return "VAL:fillpercent".equals(name) ? "" + this.tank.getFill() * 100 / this.tank.getMaxFill() : null;
      }
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:setmode".equals(name) && params.length > 0) {
         int mode = IRORInteractive.parseInt(params[0], 0, 3);
         if (mode != this.mode) {
            this.mode = (short)mode;
            this.markChanged();
            return null;
         } else if (params.length > 1) {
            int altmode = IRORInteractive.parseInt(params[1], 0, 3);
            this.mode = (short)altmode;
            this.markChanged();
            return null;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }
}
