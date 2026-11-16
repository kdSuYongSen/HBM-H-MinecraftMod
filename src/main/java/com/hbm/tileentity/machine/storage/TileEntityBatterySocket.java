package com.hbm.tileentity.machine.storage;

import api.hbm.energymk2.IBatteryItem;
import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import api.hbm.tile.IInfoProviderEC;
import com.hbm.entity.projectile.EntityBulletBeamBase;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.EntityProcessorCrossSmooth;
import com.hbm.explosion.vanillant.standard.ExplosionEffectStandard;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.inventory.container.ContainerBatterySocket;
import com.hbm.inventory.gui.GUIBatterySocket;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemBatterySC;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.util.BobMathUtil;
import com.hbm.util.DamageResistanceHandler;
import com.hbm.util.EnumUtil;
import com.hbm.util.Vec3NT;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.common.Optional.Method;
import io.netty.buffer.ByteBuf;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityBatterySocket extends TileEntityBatteryBase implements IRORValueProvider, IRORInteractive, IInfoProviderEC {
   public boolean frame = false;
   public static BulletConfig discharge = new BulletConfig()
      .setupDamageClass(DamageResistanceHandler.DamageClass.ELECTRIC)
      .setBeam()
      .setSpread(0.0F)
      .setLife(3)
      .setThresholdNegation(20.0F)
      .setArmorPiercing(0.5F)
      .setRenderRotations(false)
      .setDoesPenetrate(true)
      .setOnBeamImpact(TileEntityBatterySocket.BEAM_DISCHARGE_HIT);
   public static BiConsumer<EntityBulletBeamBase, MovingObjectPosition> BEAM_DISCHARGE_HIT = (beam, mop) -> {
      if (mop.typeOfHit == MovingObjectType.BLOCK) {
         beam.worldObj.func_147480_a(mop.blockX, mop.blockY, mop.blockZ, false);
         explodeDischarge(beam.worldObj, mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord);
      }

      if (mop.typeOfHit == MovingObjectType.ENTITY) {
         explodeDischarge(beam.worldObj, mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord);
      }
   };
   public long[] log = new long[20];
   public long delta = 0L;
   public long syncPower = 0L;
   public long syncMaxPower = 0L;
   public ItemStack syncStack;
   public int damageTimer;
   public int damageTarget;
   public double scPowerMult = 1.0;
   AxisAlignedBB bb = null;

   public static void explodeDischarge(World world, double x, double y, double z) {
      ExplosionVNT vnt = new ExplosionVNT(world, x, y, z, 5.0F);
      vnt.setEntityProcessor(new EntityProcessorCrossSmooth(1.0, 20.0F).setDamageClass(DamageResistanceHandler.DamageClass.ELECTRIC));
      vnt.setPlayerProcessor(new PlayerProcessorStandard());
      vnt.setSFX(new ExplosionEffectStandard());
      vnt.explode();
      world.playSoundEffect(x, y, z, "hbm:entity.ufoBlast", 5.0F, 0.9F + world.rand.nextFloat() * 0.2F);
   }

   public TileEntityBatterySocket() {
      super(1);
   }

   @Override
   public String getName() {
      return "container.batterySocket";
   }

   @Override
   public void updateEntity() {
      long prevPower = this.getPower();
      super.updateEntity();
      if (!this.worldObj.isRemote) {
         if (this.hasSCLoaded()) {
            if (this.damageTarget == 0) {
               this.pickNewSCTarget();
            }

            this.damageTimer++;
            if (this.damageTimer >= this.damageTarget) {
               this.discharge();
            }

            this.fluctuate();
         }

         long avg = (this.getPower() + prevPower) / 2L;
         this.delta = avg - this.log[0];

         for (int i = 1; i < this.log.length; i++) {
            this.log[i - 1] = this.log[i];
         }

         this.log[19] = avg;
      } else if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
         this.frame = !this.worldObj.getBlock(this.xCoord, this.yCoord + 2, this.zCoord).isAir(this.worldObj, this.xCoord, this.yCoord + 2, this.zCoord);
      }
   }

   protected boolean hasSCLoaded() {
      return this.slots[0] != null
         && this.slots[0].getItem() == ModItems.battery_sc
         && this.slots[0].getItemDamage() != ItemBatterySC.EnumBatterySC.EMPTY.ordinal();
   }

   protected void pickNewSCTarget() {
      this.damageTimer = 0;
      this.damageTarget = 1200 + this.worldObj.rand.nextInt(2400);
      this.markChanged();
   }

   protected void discharge() {
      this.pickNewSCTarget();
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      double x = this.xCoord + 0.5 - dir.offsetX * 0.5 + rot.offsetX * 0.5;
      double y = this.yCoord + 1;
      double z = this.zCoord + 0.5 - dir.offsetZ * 0.5 + rot.offsetX * 0.5;
      double range = 15.0;
      List<EntityLivingBase> potentialTargets = this.worldObj
         .getEntitiesWithinAABB(EntityLivingBase.class, AxisAlignedBB.getBoundingBox(x, y, z, x, y, z).expand(range, range, range));
      Collections.shuffle(potentialTargets);

      for (EntityLivingBase target : potentialTargets) {
         Vec3NT initialDelta = new Vec3NT(target.posX - x, target.posY + target.height / 2.0F - y, target.posZ - z);
         if (!(initialDelta.lengthVector() > range)) {
            EntityBulletBeamBase sub = new EntityBulletBeamBase(this.worldObj, discharge, 50.0F);
            initialDelta.normalizeSelf();
            double dominantAxis = BobMathUtil.max(Math.abs(initialDelta.xCoord), Math.abs(initialDelta.yCoord), Math.abs(initialDelta.zCoord));
            initialDelta.multiply(1.125 / dominantAxis);
            sub.setPosition(this.xCoord + initialDelta.xCoord, this.yCoord + initialDelta.yCoord, this.zCoord + initialDelta.zCoord);
            Vec3NT actualDelta = new Vec3NT(target.posX - sub.posX, target.posY + target.height / 2.0F - sub.posY, target.posZ - sub.posZ);
            sub.setRotationsFromVector(actualDelta);
            sub.performHitscanExternal(actualDelta.lengthVector());
            this.worldObj.spawnEntityInWorld(sub);
         }
      }

      explodeDischarge(
         this.worldObj, x + this.worldObj.rand.nextGaussian() * 0.5, y + this.worldObj.rand.nextGaussian() * 0.5, z + this.worldObj.rand.nextGaussian() * 0.5
      );
   }

   protected void fluctuate() {
      double steppy = 0.01;
      this.scPowerMult = this.scPowerMult + steppy * (this.worldObj.rand.nextDouble() * 2.0 - 1.0);
      this.scPowerMult = MathHelper.clamp_double(this.scPowerMult, 0.1, 1.0);
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.delta);
      buf.writeLong(this.getPower());
      buf.writeLong(this.getMaxPower());
      if (this.slots[0] != null) {
         buf.writeInt(Item.getIdFromItem(this.slots[0].getItem()));
         buf.writeShort(this.slots[0].getItemDamage());
      } else {
         buf.writeInt(-1);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.delta = buf.readLong();
      this.syncPower = buf.readLong();
      this.syncMaxPower = buf.readLong();
      int itemId = buf.readInt();
      if (itemId != -1) {
         this.syncStack = new ItemStack(Item.getItemById(itemId), 1, buf.readShort());
      } else {
         this.syncStack = null;
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.damageTimer = nbt.getInteger("damageTimer");
      this.damageTarget = nbt.getInteger("damageTarget");
      this.scPowerMult = nbt.getDouble("scPowerMult");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("damageTimer", this.damageTimer);
      nbt.setInteger("damageTarget", this.damageTarget);
      nbt.setDouble("scPowerMult", this.scPowerMult);
   }

   @Override
   public boolean canExtractItem(int slot, ItemStack stack, int side) {
      if (stack.getItem() instanceof IBatteryItem) {
         int mode = this.getRelevantMode(false);
         if (mode == 2 && ((IBatteryItem)stack.getItem()).getCharge(stack) == 0L) {
            return true;
         }

         if (mode == 0 && ((IBatteryItem)stack.getItem()).getCharge(stack) == ((IBatteryItem)stack.getItem()).getMaxCharge(stack)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      return stack.getItem() instanceof IBatteryItem;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{0};
   }

   @Override
   public long getPower() {
      long power = powerFromStack(this.slots[0]);
      if (this.hasSCLoaded()) {
         power = (long)(power * this.scPowerMult);
      }

      return power;
   }

   @Override
   public long getMaxPower() {
      return maxPowerFromStack(this.slots[0]);
   }

   @Override
   public void setPower(long power) {
      if (this.slots[0] != null && this.slots[0].getItem() instanceof IBatteryItem) {
         ((IBatteryItem)this.slots[0].getItem()).setCharge(this.slots[0], power);
      }
   }

   public static long powerFromStack(ItemStack stack) {
      return stack != null && stack.getItem() instanceof IBatteryItem ? ((IBatteryItem)stack.getItem()).getCharge(stack) : 0L;
   }

   public static long maxPowerFromStack(ItemStack stack) {
      return stack != null && stack.getItem() instanceof IBatteryItem ? ((IBatteryItem)stack.getItem()).getMaxCharge(stack) : 0L;
   }

   @Override
   public long getProviderSpeed() {
      if (this.slots[0] != null && this.slots[0].getItem() instanceof IBatteryItem) {
         int mode = this.getRelevantMode(true);
         return mode != 2 && mode != 1 ? 0L : ((IBatteryItem)this.slots[0].getItem()).getDischargeRate(this.slots[0]);
      } else {
         return 0L;
      }
   }

   @Override
   public long getReceiverSpeed() {
      if (this.slots[0] != null && this.slots[0].getItem() instanceof IBatteryItem) {
         int mode = this.getRelevantMode(true);
         return mode != 0 && mode != 1 ? 0L : ((IBatteryItem)this.slots[0].getItem()).getChargeRate(this.slots[0]);
      } else {
         return 0L;
      }
   }

   @Override
   public BlockPos[] getPortPos() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      return new BlockPos[]{
         new BlockPos(this.xCoord, this.yCoord, this.zCoord),
         new BlockPos(this.xCoord - dir.offsetX, this.yCoord, this.zCoord - dir.offsetZ),
         new BlockPos(this.xCoord + rot.offsetX, this.yCoord, this.zCoord + rot.offsetZ),
         new BlockPos(this.xCoord - dir.offsetX + rot.offsetX, this.yCoord, this.zCoord - dir.offsetZ + rot.offsetZ)
      };
   }

   @Override
   public DirPos[] getConPos() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      return new DirPos[]{
         new DirPos(this.xCoord + dir.offsetX, this.yCoord, this.zCoord + dir.offsetZ, dir),
         new DirPos(this.xCoord + dir.offsetX + rot.offsetX, this.yCoord, this.zCoord + dir.offsetZ + rot.offsetZ, dir),
         new DirPos(this.xCoord - dir.offsetX * 2, this.yCoord, this.zCoord - dir.offsetZ * 2, dir.getOpposite()),
         new DirPos(this.xCoord - dir.offsetX * 2 + rot.offsetX, this.yCoord, this.zCoord - dir.offsetZ * 2 + rot.offsetZ, dir.getOpposite()),
         new DirPos(this.xCoord + rot.offsetX * 2, this.yCoord, this.zCoord + rot.offsetZ * 2, rot),
         new DirPos(this.xCoord + rot.offsetX * 2 - dir.offsetX, this.yCoord, this.zCoord + rot.offsetZ * 2 - dir.offsetZ, rot),
         new DirPos(this.xCoord - rot.offsetX, this.yCoord, this.zCoord - rot.offsetZ, rot.getOpposite()),
         new DirPos(this.xCoord - rot.offsetX - dir.offsetX, this.yCoord, this.zCoord - rot.offsetZ - dir.offsetZ, rot.getOpposite())
      };
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerBatterySocket(player.inventory, this);
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIBatterySocket(player.inventory, this);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 2, this.zCoord + 2);
      }

      return this.bb;
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{
         "VAL:fill",
         "VAL:maxfill",
         "VAL:fillpercent",
         "VAL:delta",
         "FUN:setmode!mode (0-3)",
         "FUN:setmode!mode:fallback (0-3)",
         "FUN:setredmode!mode (0-3)",
         "FUN:setredmode!mode:fallback (0-3)",
         "FUN:setpriority!priority (0-2)"
      };
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:fill".equals(name)) {
         return "" + this.getPower();
      } else if ("VAL:maxfill".equals(name)) {
         return "" + this.getMaxPower();
      } else if ("VAL:fillpercent".equals(name)) {
         return "" + this.getPower() * 100L / Math.max(this.getMaxPower(), 1L);
      } else {
         return "VAL:delta".equals(name) ? "" + this.delta : null;
      }
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:setmode".equals(name) && params.length > 0) {
         int mode = IRORInteractive.parseInt(params[0], 0, 3);
         if (mode != this.redLow) {
            this.redLow = (short)mode;
            this.markChanged();
            return null;
         } else if (params.length > 1) {
            int altmode = IRORInteractive.parseInt(params[1], 0, 3);
            this.redLow = (short)altmode;
            this.markChanged();
            return null;
         } else {
            return null;
         }
      } else if ("FUN:setredmode".equals(name) && params.length > 0) {
         int mode = IRORInteractive.parseInt(params[0], 0, 3);
         if (mode != this.redHigh) {
            this.redHigh = (short)mode;
            this.markChanged();
            return null;
         } else if (params.length > 1) {
            int altmode = IRORInteractive.parseInt(params[1], 0, 3);
            this.redHigh = (short)altmode;
            this.markChanged();
            return null;
         } else {
            return null;
         }
      } else if ("FUN:setpriority".equals(name) && params.length > 0) {
         int priority = IRORInteractive.parseInt(params[0], 0, 2) + 1;
         IEnergyReceiverMK2.ConnectionPriority p = EnumUtil.grabEnumSafely(IEnergyReceiverMK2.ConnectionPriority.class, priority);
         this.priority = p;
         this.markChanged();
         return null;
      } else {
         return null;
      }
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setLong("diff", (this.log[0] - this.log[19]) / 20L);
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   @Override
   public Object[] getEnergyInfo(Context context, Arguments args) {
      return new Object[]{this.getPower(), this.getMaxPower(), this.delta};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getPackInfo(Context context, Arguments args) {
      if (this.slots[0] != null && this.slots[0].getItem() instanceof IBatteryItem) {
         IBatteryItem bat = (IBatteryItem)this.slots[0].getItem();
         return new Object[]{this.slots[0].getUnlocalizedName(), bat.getChargeRate(this.slots[0]), bat.getDischargeRate(this.slots[0])};
      } else {
         return new Object[]{"", 0, 0};
      }
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   @Override
   public Object[] getInfo(Context context, Arguments args) {
      Object[] energyInfo = this.getEnergyInfo(context, args);
      Object[] packInfo = this.getPackInfo(context, args);
      Object[] modeInfo = this.getModeInfo(context, args);
      return new Object[]{energyInfo[0], energyInfo[1], energyInfo[2], modeInfo[0], modeInfo[1], modeInfo[2], packInfo[0], packInfo[1], packInfo[2]};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String[] methods() {
      return new String[]{"getEnergyInfo", "getPackInfo", "getModeInfo", "setModeLow", "setModeHigh", "setPriority", "getInfo"};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public Object[] invoke(String method, Context context, Arguments args) throws Exception {
      switch (method) {
         case "getEnergyInfo":
            return this.getEnergyInfo(context, args);
         case "getPackInfo":
            return this.getPackInfo(context, args);
         case "getModeInfo":
            return this.getModeInfo(context, args);
         case "setModeLow":
            return this.setModeLow(context, args);
         case "setModeHigh":
            return this.setModeHigh(context, args);
         case "setPriority":
            return this.setPriority(context, args);
         case "getInfo":
            return this.getInfo(context, args);
         default:
            throw new NoSuchMethodException();
      }
   }
}
