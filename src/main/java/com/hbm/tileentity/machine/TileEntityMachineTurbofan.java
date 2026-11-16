package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyProviderMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import api.hbm.redstoneoverradio.IRORValueProvider;
import api.hbm.tile.IInfoProviderEC;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.MultiblockHandlerXR;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.container.ContainerMachineTurbofan;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Combustible;
import com.hbm.inventory.fluid.trait.FluidTrait;
import com.hbm.inventory.gui.GUIMachineTurbofan;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.lib.Library;
import com.hbm.lib.ModDamageSource;
import com.hbm.main.MainRegistry;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.TileEntityMachinePolluting;
import com.hbm.tileentity.TilePort;
import com.hbm.util.Compat;
import com.hbm.util.fauxpointtwelve.DirPos;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineTurbofan
   extends TileEntityMachinePolluting
   implements IEnergyProviderMK2,
   IFluidStandardTransceiverMK2,
   IGUIProvider,
   IUpgradeInfoProvider,
   IInfoProviderEC,
   IFluidCopiable,
   IRORValueProvider {
   public long power;
   public static final long maxPower = 1000000L;
   public FluidTank tank;
   public FluidTank blood;
   public int afterburner;
   public boolean wasOn;
   public boolean showBlood = false;
   protected int output;
   protected int consumption;
   public float spin;
   public float lastSpin;
   public int momentum = 0;
   private AudioWrapper audio;
   public UpgradeManagerNT upgradeManager = new UpgradeManagerNT();
   protected TilePort.PortDef[] cachedPorts;

   public TileEntityMachineTurbofan() {
      super(5, 150);
      this.tank = new FluidTank(Fluids.KEROSENE, 24000);
      this.blood = new FluidTank(Fluids.BLOOD, 24000);
   }

   @Override
   public String getName() {
      return "container.machineTurbofan";
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("powerTime");
      this.tank.readFromNBT(nbt, "fuel");
      this.blood.readFromNBT(nbt, "blood");
      this.showBlood = nbt.getBoolean("showBlood");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("powerTime", this.power);
      this.tank.writeToNBT(nbt, "fuel");
      this.blood.writeToNBT(nbt, "blood");
      nbt.setBoolean("showBlood", this.showBlood);
   }

   public long getPowerScaled(long i) {
      return this.power * i / 1000000L;
   }

   protected DirPos[] getConPos() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getRotation(ForgeDirection.UP);
      ForgeDirection rot = dir.getRotation(ForgeDirection.DOWN);
      return new DirPos[]{
         new DirPos(this.xCoord + rot.offsetX, this.yCoord, this.zCoord + rot.offsetZ, rot),
         new DirPos(this.xCoord + rot.offsetX - dir.offsetX, this.yCoord, this.zCoord + rot.offsetZ - dir.offsetZ, rot),
         new DirPos(this.xCoord - rot.offsetX, this.yCoord, this.zCoord - rot.offsetZ, rot.getOpposite()),
         new DirPos(this.xCoord - rot.offsetX - dir.offsetX, this.yCoord, this.zCoord - rot.offsetZ - dir.offsetZ, rot.getOpposite())
      };
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getRotation(ForgeDirection.UP);
         ForgeDirection rot = dir.getRotation(ForgeDirection.DOWN);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + rot.offsetX, this.yCoord, this.zCoord + rot.offsetZ, rot),
            TilePort.PortDef.make(this.xCoord + rot.offsetX - dir.offsetX, this.yCoord, this.zCoord + rot.offsetZ - dir.offsetZ, rot),
            TilePort.PortDef.make(this.xCoord - rot.offsetX, this.yCoord, this.zCoord - rot.offsetZ, rot.getOpposite()),
            TilePort.PortDef.make(this.xCoord - rot.offsetX - dir.offsetX, this.yCoord, this.zCoord - rot.offsetZ - dir.offsetZ, rot.getOpposite())
         };
      }

      return this.cachedPorts;
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPOFIFO();
         this.output = 0;
         this.consumption = 0;
         if (this.getBlockMetadata() < 12) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata());
            this.worldObj.removeTileEntity(this.xCoord, this.yCoord, this.zCoord);
            this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, ModBlocks.machine_turbofan, dir.ordinal() + 10, 3);
            MultiblockHandlerXR.fillSpace(
               this.worldObj,
               this.xCoord,
               this.yCoord,
               this.zCoord,
               ((BlockDummyable)ModBlocks.machine_turbofan).getDimensions(),
               ModBlocks.machine_turbofan,
               dir
            );
            ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
            ((BlockDummyable)ModBlocks.machine_turbofan).makeExtra(this.worldObj, this.xCoord + dir.offsetX, this.yCoord, this.zCoord + dir.offsetZ);
            ((BlockDummyable)ModBlocks.machine_turbofan)
               .makeExtra(this.worldObj, this.xCoord + dir.offsetX - rot.offsetX, this.yCoord, this.zCoord + dir.offsetZ - rot.offsetZ);
            ((BlockDummyable)ModBlocks.machine_turbofan).makeExtra(this.worldObj, this.xCoord - dir.offsetX, this.yCoord, this.zCoord - dir.offsetZ);
            ((BlockDummyable)ModBlocks.machine_turbofan)
               .makeExtra(this.worldObj, this.xCoord - dir.offsetX - rot.offsetX, this.yCoord, this.zCoord - dir.offsetZ - rot.offsetZ);
            NBTTagCompound data = new NBTTagCompound();
            this.writeToNBT(data);
            this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord).readFromNBT(data);
            return;
         }

         this.tank.setType(4, this.slots);
         this.tank.loadTank(0, 1, this.slots);
         this.blood.setTankType(Fluids.BLOOD);
         this.wasOn = false;
         this.upgradeManager.checkSlots(this, this.slots, 2, 2);
         this.afterburner = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.AFTERBURN);
         if (this.slots[2] != null && this.slots[2].getItem() == ModItems.flame_pony) {
            this.afterburner = 100;
         }

         long burnValue = 0L;
         int amount = 1 + this.afterburner;
         int amountToBurn = Math.min(amount, this.tank.getFill());
         boolean redstone = false;

         for (DirPos pos : this.getConPos()) {
            if (Compat.isPositionLoaded(this.worldObj, pos.getX(), pos.getZ())
               && this.worldObj.isBlockIndirectlyGettingPowered(pos.getX(), pos.getY(), pos.getZ())) {
               redstone = true;
               break;
            }
         }

         if (!redstone) {
            if (this.tank.getTankType().hasTrait(FT_Combustible.class)
               && this.tank.getTankType().getTrait(FT_Combustible.class).getGrade() == FT_Combustible.FuelGrade.AERO) {
               burnValue = this.tank.getTankType().getTrait(FT_Combustible.class).getCombustionEnergy() / 1000L;
            }

            if (amountToBurn > 0) {
               this.wasOn = true;
               this.tank.setFill(this.tank.getFill() - amountToBurn);
               this.output = (int)(burnValue * amountToBurn * (1.0 + Math.min(this.afterburner / 3.0, 4.0)));
               this.power = this.power + this.output;
               this.consumption = amountToBurn;
               if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
                  super.pollute(this.tank.getTankType(), FluidTrait.FluidReleaseType.BURN, amountToBurn * 5);
               }
            }
         }

         this.power = Library.chargeItemsFromTE(this.slots, 3, this.power, this.power);
         if (burnValue > 0L && amountToBurn > 0) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getRotation(ForgeDirection.UP);
            ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
            if (this.afterburner > 0) {
               for (int i = 0; i < 2; i++) {
                  double speed = 2.0 + this.worldObj.rand.nextDouble() * 3.0;
                  double deviation = this.worldObj.rand.nextGaussian() * 0.2;
                  NBTTagCompound data = new NBTTagCompound();
                  data.setString("type", "gasfire");
                  data.setDouble("mX", -dir.offsetX * speed + deviation);
                  data.setDouble("mZ", -dir.offsetZ * speed + deviation);
                  data.setFloat("scale", 8.0F);
                  PacketThreading.createAllAroundThreadedPacket(
                     new AuxParticlePacketNT(data, this.xCoord + 0.5F - dir.offsetX * (3 - i), this.yCoord + 1.5F, this.zCoord + 0.5F - dir.offsetZ * (3 - i)),
                     new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 150.0)
                  );
               }

               if (this.afterburner > 90 && this.worldObj.rand.nextInt(30) == 0) {
                  this.worldObj
                     .playSoundEffect(
                        this.xCoord + 0.5, this.yCoord + 1.5, this.zCoord + 0.5, "hbm:block.damage", 3.0F, 0.95F + this.worldObj.rand.nextFloat() * 0.2F
                     );
               }

               if (this.afterburner > 90) {
                  NBTTagCompound data = new NBTTagCompound();
                  data.setString("type", "gasfire");
                  data.setDouble("mY", 0.1 * this.worldObj.rand.nextDouble());
                  data.setFloat("scale", 4.0F);
                  PacketThreading.createAllAroundThreadedPacket(
                     new AuxParticlePacketNT(
                        data,
                        this.xCoord + 0.5F
                           + dir.offsetX * (this.worldObj.rand.nextDouble() * 4.0 - 2.0)
                           + rot.offsetX * (this.worldObj.rand.nextDouble() * 2.0 - 1.0),
                        this.yCoord + 1.0F + this.worldObj.rand.nextDouble() * 2.0,
                        this.zCoord + 0.5F
                           - dir.offsetZ * (this.worldObj.rand.nextDouble() * 4.0 - 2.0)
                           + rot.offsetZ * (this.worldObj.rand.nextDouble() * 2.0 - 1.0)
                     ),
                     new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 150.0)
                  );
               }
            }

            double minX = this.xCoord + 0.5 - dir.offsetX * 3.5 - rot.offsetX * 1.5;
            double maxX = this.xCoord + 0.5 - dir.offsetX * 19.5 + rot.offsetX * 1.5;
            double minZ = this.zCoord + 0.5 - dir.offsetZ * 3.5 - rot.offsetZ * 1.5;
            double maxZ = this.zCoord + 0.5 - dir.offsetZ * 19.5 + rot.offsetZ * 1.5;

            for (Entity e : this.worldObj
               .getEntitiesWithinAABB(
                  Entity.class,
                  AxisAlignedBB.getBoundingBox(
                     Math.min(minX, maxX), this.yCoord, Math.min(minZ, maxZ), Math.max(minX, maxX), this.yCoord + 3, Math.max(minZ, maxZ)
                  )
               )) {
               if (this.afterburner > 0) {
                  e.setFire(5);
                  e.attackEntityFrom(DamageSource.onFire, 5.0F);
               }

               e.motionX = e.motionX - dir.offsetX * 0.2;
               e.motionZ = e.motionZ - dir.offsetZ * 0.2;
            }

            minX = this.xCoord + 0.5 + dir.offsetX * 3.5 - rot.offsetX * 1.5;
            maxX = this.xCoord + 0.5 + dir.offsetX * 8.5 + rot.offsetX * 1.5;
            minZ = this.zCoord + 0.5 + dir.offsetZ * 3.5 - rot.offsetZ * 1.5;
            maxZ = this.zCoord + 0.5 + dir.offsetZ * 8.5 + rot.offsetZ * 1.5;

            for (Entity e : this.worldObj
               .getEntitiesWithinAABB(
                  Entity.class,
                  AxisAlignedBB.getBoundingBox(
                     Math.min(minX, maxX), this.yCoord, Math.min(minZ, maxZ), Math.max(minX, maxX), this.yCoord + 3, Math.max(minZ, maxZ)
                  )
               )) {
               e.motionX = e.motionX - dir.offsetX * 0.2;
               e.motionZ = e.motionZ - dir.offsetZ * 0.2;
            }

            minX = this.xCoord + 0.5 + dir.offsetX * 3.5 - rot.offsetX * 1.5;
            maxX = this.xCoord + 0.5 + dir.offsetX * 3.75 + rot.offsetX * 1.5;
            minZ = this.zCoord + 0.5 + dir.offsetZ * 3.5 - rot.offsetZ * 1.5;
            maxZ = this.zCoord + 0.5 + dir.offsetZ * 3.75 + rot.offsetZ * 1.5;

            for (Entity e : this.worldObj
               .getEntitiesWithinAABB(
                  Entity.class,
                  AxisAlignedBB.getBoundingBox(
                     Math.min(minX, maxX), this.yCoord, Math.min(minZ, maxZ), Math.max(minX, maxX), this.yCoord + 3, Math.max(minZ, maxZ)
                  )
               )) {
               e.attackEntityFrom(ModDamageSource.turbofan, 1000.0F);
               e.setInWeb();
               if (!e.isEntityAlive() && e instanceof EntityLivingBase) {
                  NBTTagCompound vdat = new NBTTagCompound();
                  vdat.setString("type", "giblets");
                  vdat.setInteger("ent", e.getEntityId());
                  vdat.setInteger("cDiv", 5);
                  PacketThreading.createAllAroundThreadedPacket(
                     new AuxParticlePacketNT(vdat, e.posX, e.posY + e.height * 0.5, e.posZ),
                     new TargetPoint(e.dimension, e.posX, e.posY + e.height * 0.5, e.posZ, 150.0)
                  );
                  this.worldObj.playSoundEffect(e.posX, e.posY, e.posZ, "mob.zombie.woodbreak", 2.0F, 0.95F + this.worldObj.rand.nextFloat() * 0.2F);
                  this.blood.setFill(this.blood.getFill() + 50);
                  if (this.blood.getFill() > this.blood.getMaxFill()) {
                     this.blood.setFill(this.blood.getMaxFill());
                  }

                  this.showBlood = true;
               }
            }
         }

         if (this.power > 1000000L) {
            this.power = 1000000L;
         }

         this.networkPackNT(150);
      } else {
         this.lastSpin = this.spin;
         if (this.wasOn) {
            if (this.momentum < 100.0F) {
               this.momentum++;
            }
         } else if (this.momentum > 0) {
            this.momentum--;
         }

         this.spin = this.spin + this.momentum / 2;
         if (this.spin >= 360.0F) {
            this.spin -= 360.0F;
            this.lastSpin -= 360.0F;
         }

         if (this.momentum > 0) {
            if (this.audio == null) {
               this.audio = this.createAudioLoop();
               this.audio.startSound();
            } else if (!this.audio.isPlaying()) {
               this.audio = this.rebootAudio(this.audio);
            }

            this.audio.keepAlive();
            this.audio.updateVolume(this.getVolume(this.momentum / 50.0F));
            this.audio.updatePitch(this.momentum / 200.0F + 0.5F + this.afterburner * 0.16F);
         } else if (this.audio != null) {
            this.audio.stopSound();
            this.audio = null;
         }

         if (this.wasOn && !MainRegistry.proxy.me().capabilities.isCreativeMode) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getRotation(ForgeDirection.UP);
            ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
            double minX = this.xCoord + 0.5 - dir.offsetX * 3.5 - rot.offsetX * 1.5;
            double maxX = this.xCoord + 0.5 - dir.offsetX * 19.5 + rot.offsetX * 1.5;
            double minZ = this.zCoord + 0.5 - dir.offsetZ * 3.5 - rot.offsetZ * 1.5;
            double maxZ = this.zCoord + 0.5 - dir.offsetZ * 19.5 + rot.offsetZ * 1.5;

            for (Entity ex : this.worldObj
               .getEntitiesWithinAABB(
                  Entity.class,
                  AxisAlignedBB.getBoundingBox(
                     Math.min(minX, maxX), this.yCoord, Math.min(minZ, maxZ), Math.max(minX, maxX), this.yCoord + 3, Math.max(minZ, maxZ)
                  )
               )) {
               if (ex == MainRegistry.proxy.me()) {
                  ex.motionX = ex.motionX - dir.offsetX * 0.2;
                  ex.motionZ = ex.motionZ - dir.offsetZ * 0.2;
               }
            }

            minX = this.xCoord + 0.5 + dir.offsetX * 3.5 - rot.offsetX * 1.5;
            maxX = this.xCoord + 0.5 + dir.offsetX * 8.5 + rot.offsetX * 1.5;
            minZ = this.zCoord + 0.5 + dir.offsetZ * 3.5 - rot.offsetZ * 1.5;
            maxZ = this.zCoord + 0.5 + dir.offsetZ * 8.5 + rot.offsetZ * 1.5;

            for (Entity exx : this.worldObj
               .getEntitiesWithinAABB(
                  Entity.class,
                  AxisAlignedBB.getBoundingBox(
                     Math.min(minX, maxX), this.yCoord, Math.min(minZ, maxZ), Math.max(minX, maxX), this.yCoord + 3, Math.max(minZ, maxZ)
                  )
               )) {
               if (exx == MainRegistry.proxy.me()) {
                  exx.motionX = exx.motionX - dir.offsetX * 0.2;
                  exx.motionZ = exx.motionZ - dir.offsetZ * 0.2;
               }
            }

            minX = this.xCoord + 0.5 + dir.offsetX * 3.5 - rot.offsetX * 1.5;
            maxX = this.xCoord + 0.5 + dir.offsetX * 3.75 + rot.offsetX * 1.5;
            minZ = this.zCoord + 0.5 + dir.offsetZ * 3.5 - rot.offsetZ * 1.5;
            maxZ = this.zCoord + 0.5 + dir.offsetZ * 3.75 + rot.offsetZ * 1.5;

            for (Entity exxx : this.worldObj
               .getEntitiesWithinAABB(
                  Entity.class,
                  AxisAlignedBB.getBoundingBox(
                     Math.min(minX, maxX), this.yCoord, Math.min(minZ, maxZ), Math.max(minX, maxX), this.yCoord + 3, Math.max(minZ, maxZ)
                  )
               )) {
               if (exxx == MainRegistry.proxy.me()) {
                  exxx.setInWeb();
               }
            }
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeByte((byte)this.afterburner);
      buf.writeBoolean(this.wasOn);
      buf.writeBoolean(this.showBlood);
      this.tank.serialize(buf);
      this.blood.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.afterburner = buf.readByte();
      this.wasOn = buf.readBoolean();
      this.showBlood = buf.readBoolean();
      this.tank.deserialize(buf);
      this.blood.deserialize(buf);
   }

   @Override
   public AudioWrapper createAudioLoop() {
      return MainRegistry.proxy.getLoopedSound("hbm:block.turbofanOperate", this.xCoord, this.yCoord, this.zCoord, 1.0F, 50.0F, 1.0F, 20);
   }

   @Override
   public void onChunkUnload() {
      super.onChunkUnload();
      if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   @Override
   public void invalidate() {
      super.invalidate();
      if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public long getMaxPower() {
      return 1000000L;
   }

   @Override
   public void setPower(long i) {
      this.power = i;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.blood, this.smoke, this.smoke_leaded, this.smoke_poison};
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.tank, this.blood, this.smoke, this.smoke_leaded, this.smoke_poison};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineTurbofan(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineTurbofan(player.inventory, this);
   }

   @Override
   public boolean canProvideInfo(ItemMachineUpgrade.UpgradeType type, int level, boolean extendedInfo) {
      return type == ItemMachineUpgrade.UpgradeType.AFTERBURN;
   }

   @Override
   public void provideInfo(ItemMachineUpgrade.UpgradeType type, int level, List<String> info, boolean extendedInfo) {
      info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.machine_turbofan));
      if (type == ItemMachineUpgrade.UpgradeType.AFTERBURN) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.efficiency", "+" + (int)(level * 100 * (1.0 + Math.min(level / 3.0, 4.0))) + "%"));
         info.add(EnumChatFormatting.RED + I18nUtil.resolveKey("upgrade.consumption", "+" + level * 100 + "%"));
      }
   }

   @Override
   public HashMap<ItemMachineUpgrade.UpgradeType, Integer> getValidUpgrades() {
      HashMap<ItemMachineUpgrade.UpgradeType, Integer> upgrades = new HashMap<>();
      upgrades.put(ItemMachineUpgrade.UpgradeType.AFTERBURN, 3);
      return upgrades;
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setBoolean("active", this.output > 0);
      data.setDouble("consumption", this.consumption);
      data.setDouble("output", this.output);
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:state", "VAL:output", "VAL:power", "VAL:fuel", "VAL:blood", "VAL:afterburner"};
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:state".equals(name)) {
         return this.wasOn ? "1" : "0";
      } else if ("VAL:output".equals(name)) {
         return "" + this.output;
      } else if ("VAL:power".equals(name)) {
         return "" + this.power;
      } else if ("VAL:fuel".equals(name)) {
         return "" + this.tank.getFill();
      } else if ("VAL:blood".equals(name)) {
         return "" + this.blood.getFill();
      } else {
         return "VAL:afterburner".equals(name) ? "" + this.afterburner : null;
      }
   }
}
