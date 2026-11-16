package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.container.ContainerOreSlopper;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIOreSlopper;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.items.special.ItemBedrockOreBase;
import com.hbm.items.special.ItemBedrockOreNew;
import com.hbm.lib.Library;
import com.hbm.lib.ModDamageSource;
import com.hbm.main.MainRegistry;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineOreSlopper
   extends TileEntityMachineBase
   implements IEnergyReceiverMK2,
   IFluidStandardTransceiverMK2,
   IGUIProvider,
   IUpgradeInfoProvider,
   IFluidCopiable {
   public long power;
   public static final long maxPower = 100000L;
   public static final int waterUsedBase = 1000;
   public int waterUsed = 1000;
   public static final long consumptionBase = 200L;
   public long consumption = 200L;
   public float progress;
   public boolean processing;
   public TileEntityMachineOreSlopper.SlopperAnimation animation = TileEntityMachineOreSlopper.SlopperAnimation.LOWERING;
   public float slider;
   public float prevSlider;
   public float bucket;
   public float prevBucket;
   public float blades;
   public float prevBlades;
   public float fan;
   public float prevFan;
   public int delay;
   public FluidTank[] tanks;
   public double[] ores = new double[ItemBedrockOreNew.BedrockOreType.values().length];
   public UpgradeManagerNT upgradeManager = new UpgradeManagerNT();
   protected TilePort.PortDef[] cachedPorts;
   private static final int[] slot_access = new int[]{2, 3, 4, 5, 6, 7, 8};
   AxisAlignedBB bb = null;

   public TileEntityMachineOreSlopper() {
      super(11);
      this.tanks = new FluidTank[2];
      this.tanks[0] = new FluidTank(Fluids.WATER, 16000);
      this.tanks[1] = new FluidTank(Fluids.SLOP, 16000);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 3, this.yCoord, this.zCoord + dir.offsetZ * 3, dir),
            TilePort.PortDef.make(this.xCoord - dir.offsetX * 3, this.yCoord, this.zCoord - dir.offsetZ * 3, dir.getOpposite()),
            TilePort.PortDef.make(this.xCoord + rot.offsetX, this.yCoord, this.zCoord + rot.offsetZ, rot),
            TilePort.PortDef.make(this.xCoord - rot.offsetX, this.yCoord, this.zCoord - rot.offsetZ, rot.getOpposite()),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 2 + rot.offsetX, this.yCoord, this.zCoord + dir.offsetZ * 2 + rot.offsetZ, rot),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 2 - rot.offsetX, this.yCoord, this.zCoord + dir.offsetZ * 2 - rot.offsetZ, rot.getOpposite()),
            TilePort.PortDef.make(this.xCoord - dir.offsetX * 2 + rot.offsetX, this.yCoord, this.zCoord - dir.offsetZ * 2 + rot.offsetZ, rot),
            TilePort.PortDef.make(this.xCoord - dir.offsetX * 2 - rot.offsetX, this.yCoord, this.zCoord - dir.offsetZ * 2 - rot.offsetZ, rot.getOpposite())
         };
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.machineOreSlopper";
   }

   @Override
   public void updateEntity() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, 100000L);
         this.tanks[0].setType(1, this.slots);
         FluidType conversion = this.getFluidOutput(this.tanks[0].getTankType());
         if (conversion != null) {
            this.tanks[1].setTankType(conversion);
         }

         this.processing = false;
         this.upgradeManager.checkSlots(this, this.slots, 9, 10);
         int speed = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED);
         int efficiency = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.EFFECT);
         this.consumption = 200L + 200L * speed / 2L + 200L * efficiency;
         label122:
         if (!this.canSlop()) {
            this.progress = 0.0F;
         } else {
            this.power = this.power - this.consumption;
            this.progress += 1.0F / (600 - speed * 150);
            this.processing = true;

            boolean markDirty;
            for (markDirty = false; this.progress >= 1.0F && this.canSlop(); markDirty = true) {
               this.progress--;

               for (ItemBedrockOreNew.BedrockOreType type : ItemBedrockOreNew.BedrockOreType.values()) {
                  this.ores[type.ordinal()] += ItemBedrockOreBase.getOreAmount(this.slots[2], type) * (1.0 + efficiency * 0.1);
               }

               this.decrStackSize(2, 1);
               this.tanks[0].setFill(this.tanks[0].getFill() - this.waterUsed);
               this.tanks[1].setFill(this.tanks[1].getFill() + this.waterUsed);
            }

            if (markDirty) {
               this.markDirty();
            }

            for (Entity e : this.worldObj
               .getEntitiesWithinAABB(
                  Entity.class,
                  AxisAlignedBB.getBoundingBox(this.xCoord - 0.5, this.yCoord + 1, this.zCoord - 0.5, this.xCoord + 1.5, this.yCoord + 3, this.zCoord + 1.5)
                     .offset(dir.offsetX, 0.0, dir.offsetZ)
               )) {
               e.attackEntityFrom(ModDamageSource.turbofan, 1000.0F);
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
               }
            }
         }

         for (ItemBedrockOreNew.BedrockOreType type : ItemBedrockOreNew.BedrockOreType.values()) {
            ItemStack output = ItemBedrockOreNew.make(ItemBedrockOreNew.BedrockOreGrade.BASE, type);

            label111:
            while (this.ores[type.ordinal()] >= 1.0) {
               for (int i = 3; i <= 8; i++) {
                  if (this.slots[i] != null
                     && this.slots[i].getItem() == output.getItem()
                     && this.slots[i].getItemDamage() == output.getItemDamage()
                     && this.slots[i].stackSize < output.getMaxStackSize()) {
                     this.slots[i].stackSize++;
                     this.ores[type.ordinal()]--;
                     continue label111;
                  }
               }

               for (int ix = 3; ix <= 8; ix++) {
                  if (this.slots[ix] == null) {
                     this.slots[ix] = output;
                     this.ores[type.ordinal()]--;
                     continue label111;
                  }
               }
               break;
            }
         }

         this.networkPackNT(150);
      } else {
         this.prevSlider = this.slider;
         this.prevBucket = this.bucket;
         this.prevBlades = this.blades;
         this.prevFan = this.fan;
         if (this.processing) {
            this.blades += 15.0F;
            this.fan += 35.0F;
            if (this.blades >= 360.0F) {
               this.blades -= 360.0F;
               this.prevBlades -= 360.0F;
            }

            if (this.fan >= 360.0F) {
               this.fan -= 360.0F;
               this.prevFan -= 360.0F;
            }

            if (this.animation == TileEntityMachineOreSlopper.SlopperAnimation.DUMPING
               && MainRegistry.proxy.me().getDistance(this.xCoord + 0.5, this.yCoord + 4, this.zCoord + 0.5) <= 50.0) {
               NBTTagCompound data = new NBTTagCompound();
               data.setString("type", "vanillaExt");
               data.setString("mode", "blockdust");
               data.setInteger("block", Block.getIdFromBlock(Blocks.iron_block));
               data.setDouble("posX", this.xCoord + 0.5 + dir.offsetX + this.worldObj.rand.nextGaussian() * 0.25);
               data.setDouble("posY", this.yCoord + 4.25);
               data.setDouble("posZ", this.zCoord + 0.5 + dir.offsetZ + this.worldObj.rand.nextGaussian() * 0.25);
               data.setDouble("mY", -0.2);
               MainRegistry.proxy.effectNT(data);
            }

            if (this.delay > 0) {
               this.delay--;
               return;
            }

            switch (this.animation) {
               case LOWERING:
                  this.bucket += 0.025F;
                  if (this.bucket >= 1.0F) {
                     this.bucket = 1.0F;
                     this.animation = TileEntityMachineOreSlopper.SlopperAnimation.LIFTING;
                     this.delay = 20;
                  }
                  break;
               case LIFTING:
                  this.bucket -= 0.025F;
                  if (this.bucket <= 0.0F) {
                     this.bucket = 0.0F;
                     this.animation = TileEntityMachineOreSlopper.SlopperAnimation.MOVE_SHREDDER;
                     this.delay = 10;
                  }
                  break;
               case MOVE_SHREDDER:
                  this.slider += 0.02F;
                  if (this.slider >= 1.0F) {
                     this.slider = 1.0F;
                     this.animation = TileEntityMachineOreSlopper.SlopperAnimation.DUMPING;
                     this.delay = 60;
                  }
                  break;
               case DUMPING:
                  this.animation = TileEntityMachineOreSlopper.SlopperAnimation.MOVE_BUCKET;
                  break;
               case MOVE_BUCKET:
                  this.slider -= 0.02F;
                  if (this.slider <= 0.0F) {
                     this.animation = TileEntityMachineOreSlopper.SlopperAnimation.LOWERING;
                     this.delay = 10;
                  }
            }
         }
      }
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      return slot == 2 && stack.getItem() == ModItems.bedrock_ore_base;
   }

   @Override
   public boolean canExtractItem(int i, ItemStack stack, int j) {
      return i >= 3 && i <= 8;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return slot_access;
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeLong(this.consumption);
      buf.writeFloat(this.progress);
      buf.writeBoolean(this.processing);
      this.tanks[0].serialize(buf);
      this.tanks[1].serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.consumption = buf.readLong();
      this.progress = buf.readFloat();
      this.processing = buf.readBoolean();
      this.tanks[0].deserialize(buf);
      this.tanks[1].deserialize(buf);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.progress = nbt.getFloat("progress");
      this.tanks[0].readFromNBT(nbt, "water");
      this.tanks[1].readFromNBT(nbt, "slop");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setFloat("progress", this.progress);
      this.tanks[0].writeToNBT(nbt, "water");
      this.tanks[1].writeToNBT(nbt, "slop");
   }

   public boolean canSlop() {
      if (this.getFluidOutput(this.tanks[0].getTankType()) == null) {
         return false;
      } else if (this.tanks[0].getFill() < this.waterUsed) {
         return false;
      } else if (this.tanks[1].getFill() + this.waterUsed > this.tanks[1].getMaxFill()) {
         return false;
      } else {
         return this.power < this.consumption ? false : this.slots[2] != null && this.slots[2].getItem() == ModItems.bedrock_ore_base;
      }
   }

   public FluidType getFluidOutput(FluidType input) {
      return input == Fluids.WATER ? Fluids.SLOP : null;
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public void setPower(long power) {
      this.power = power;
   }

   @Override
   public long getMaxPower() {
      return 100000L;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tanks[1]};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0]};
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 3, this.yCoord, this.zCoord - 3, this.xCoord + 4, this.yCoord + 7, this.zCoord + 4);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerOreSlopper(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIOreSlopper(player.inventory, this);
   }

   @Override
   public boolean canProvideInfo(ItemMachineUpgrade.UpgradeType type, int level, boolean extendedInfo) {
      return type == ItemMachineUpgrade.UpgradeType.SPEED || type == ItemMachineUpgrade.UpgradeType.EFFECT;
   }

   @Override
   public void provideInfo(ItemMachineUpgrade.UpgradeType type, int level, List<String> info, boolean extendedInfo) {
      info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.machine_ore_slopper));
      if (type == ItemMachineUpgrade.UpgradeType.SPEED) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.delay", "-" + level * 25 + "%"));
         info.add(EnumChatFormatting.RED + I18nUtil.resolveKey("upgrade.consumption", "+" + level * 50 + "%"));
      }

      if (type == ItemMachineUpgrade.UpgradeType.EFFECT) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.efficiency", "+" + level * 10 + "%"));
         info.add(EnumChatFormatting.RED + I18nUtil.resolveKey("upgrade.consumption", "+" + level * 100 + "%"));
      }
   }

   @Override
   public HashMap<ItemMachineUpgrade.UpgradeType, Integer> getValidUpgrades() {
      HashMap<ItemMachineUpgrade.UpgradeType, Integer> upgrades = new HashMap<>();
      upgrades.put(ItemMachineUpgrade.UpgradeType.SPEED, 3);
      upgrades.put(ItemMachineUpgrade.UpgradeType.EFFECT, 3);
      return upgrades;
   }

   public static enum SlopperAnimation {
      LOWERING,
      LIFTING,
      MOVE_SHREDDER,
      DUMPING,
      MOVE_BUCKET;
   }
}
