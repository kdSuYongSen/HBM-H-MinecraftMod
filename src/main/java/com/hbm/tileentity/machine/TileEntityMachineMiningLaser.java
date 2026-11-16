package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardSenderMK2;
import com.google.common.collect.Sets;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.container.ContainerMiningLaser;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIMiningLaser;
import com.hbm.inventory.recipes.CentrifugeRecipes;
import com.hbm.inventory.recipes.CrystallizerRecipes;
import com.hbm.inventory.recipes.ShredderRecipes;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.lib.Library;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.BobMathUtil;
import com.hbm.util.InventoryUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineMiningLaser
   extends TileEntityMachineBase
   implements IEnergyReceiverMK2,
   IFluidStandardSenderMK2,
   IGUIProvider,
   IUpgradeInfoProvider {
   public long power;
   public int age = 0;
   public static final long maxPower = 100000000L;
   public static final int consumption = 10000;
   public FluidTank tank;
   public boolean isOn;
   private boolean redstonePowered;
   public int targetX;
   public int targetY;
   public int targetZ;
   public int lastTargetX;
   public int lastTargetY;
   public int lastTargetZ;
   public boolean beam;
   boolean lock = false;
   double breakProgress;
   public UpgradeManagerNT upgradeManager = new UpgradeManagerNT();
   private double clientBreakProgress;
   protected TilePort.PortDef[] cachedSidePorts;
   protected TilePort.PortDef[] cachedTopPorts;
   private static final Set<Item> bad = Sets.newHashSet(
      new Item[]{
         Item.getItemFromBlock(Blocks.dirt),
         Item.getItemFromBlock(Blocks.stone),
         Item.getItemFromBlock(Blocks.cobblestone),
         Item.getItemFromBlock(Blocks.sand),
         Item.getItemFromBlock(Blocks.sandstone),
         Item.getItemFromBlock(Blocks.gravel),
         Item.getItemFromBlock(ModBlocks.basalt),
         Item.getItemFromBlock(ModBlocks.stone_gneiss),
         Items.flint,
         Items.snowball,
         Items.wheat_seeds
      }
   );

   public TileEntityMachineMiningLaser() {
      super(30);
      this.tank = new FluidTank(Fluids.OIL, 64000);
   }

   @Override
   public String getName() {
      return "container.miningLaser";
   }

   private DirPos[] getConPos() {
      return new DirPos[]{
         new DirPos(this.xCoord + 2, this.yCoord, this.zCoord, Library.POS_X),
         new DirPos(this.xCoord - 2, this.yCoord, this.zCoord, Library.NEG_X),
         new DirPos(this.xCoord, this.yCoord, this.zCoord + 2, Library.POS_Z),
         new DirPos(this.xCoord, this.yCoord, this.zCoord - 2, Library.NEG_Z)
      };
   }

   private boolean isMultiblockRedstonePowered() {
      for (DirPos conPos : this.getConPos()) {
         BlockPos pos = conPos.offset(conPos.getDir().getOpposite());
         if (this.worldObj.isBlockIndirectlyGettingPowered(pos.getX(), pos.getY(), pos.getZ())) {
            return true;
         }
      }

      return false;
   }

   public TilePort.PortDef[] getSidePorts() {
      if (this.cachedSidePorts == null) {
         this.cachedSidePorts = TilePortShapes.flare(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedSidePorts;
   }

   public TilePort.PortDef[] getTopPorts() {
      if (this.cachedTopPorts == null) {
         this.cachedTopPorts = new TilePort.PortDef[]{TilePort.PortDef.make(this.xCoord, this.yCoord + 1, this.zCoord, Library.POS_Y)};
      }

      return this.cachedTopPorts;
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupPowerPorts(this.getTopPorts());
         this.setupFluidPorts(this.getSidePorts());
         this.updatePortPIFIFO();
         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, 100000000L);
         if (this.lastTargetX != this.targetX || this.lastTargetY != this.targetY || this.lastTargetZ != this.targetZ) {
            this.breakProgress = 0.0;
         }

         this.lastTargetX = this.targetX;
         this.lastTargetY = this.targetY;
         this.lastTargetZ = this.targetZ;
         boolean prevRedstone = this.redstonePowered;
         this.redstonePowered = this.isMultiblockRedstonePowered();
         if (prevRedstone != this.redstonePowered) {
            this.markDirty();
         }

         boolean shouldRun = this.isOn && !this.redstonePowered;
         if (shouldRun) {
            this.upgradeManager.checkSlots(this, this.slots, 1, 8);
            int cycles = 1 + this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.OVERDRIVE);
            int speed = 1 + this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED);
            int range = 1 + this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.EFFECT) * 2;
            int fortune = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.FORTUNE);
            int consumption = 10000
               - 10000 * this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.POWER) / 16
               + 10000 * this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED) / 16;

            for (int i = 0; i < cycles; i++) {
               if (this.power < consumption) {
                  this.beam = false;
                  break;
               }

               this.power -= consumption;
               if (this.targetY <= 0) {
                  this.targetY = this.yCoord - 2;
               }

               this.scan(range);
               Block block = this.worldObj.getBlock(this.targetX, this.targetY, this.targetZ);
               if (block.getMaterial().isLiquid()) {
                  this.worldObj.setBlockToAir(this.targetX, this.targetY, this.targetZ);
                  this.buildDam();
               } else if (this.beam && this.canBreak(block, this.targetX, this.targetY, this.targetZ)) {
                  this.breakProgress = this.breakProgress + this.getBreakSpeed(speed);
                  this.clientBreakProgress = Math.min(this.breakProgress, 1.0);
                  if (this.breakProgress < 1.0) {
                     this.worldObj.destroyBlockInWorldPartially(-1, this.targetX, this.targetY, this.targetZ, (int)Math.floor(this.breakProgress * 10.0));
                  } else {
                     this.breakBlock(fortune);
                     this.buildDam();
                  }
               }
            }
         } else {
            this.targetY = this.yCoord - 2;
            this.beam = false;
         }

         for (DirPos pos : this.getConPos()) {
            this.tryFillContainer(pos.getX(), pos.getY(), pos.getZ());
         }

         this.networkPackNT(250);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeInt(this.lastTargetX);
      buf.writeInt(this.lastTargetY);
      buf.writeInt(this.lastTargetZ);
      buf.writeInt(this.targetX);
      buf.writeInt(this.targetY);
      buf.writeInt(this.targetZ);
      buf.writeBoolean(this.beam);
      buf.writeBoolean(this.isOn);
      buf.writeDouble(this.clientBreakProgress);
      this.tank.serialize(buf);
      buf.writeBoolean(this.redstonePowered);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.lastTargetX = buf.readInt();
      this.lastTargetY = buf.readInt();
      this.lastTargetZ = buf.readInt();
      this.targetX = buf.readInt();
      this.targetY = buf.readInt();
      this.targetZ = buf.readInt();
      this.beam = buf.readBoolean();
      this.isOn = buf.readBoolean();
      this.breakProgress = buf.readDouble();
      this.tank.deserialize(buf);
      this.redstonePowered = buf.readBoolean();
   }

   private void buildDam() {
      for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
         if (this.worldObj.getBlock(this.targetX + dir.offsetX, this.targetY + dir.offsetY, this.targetZ + dir.offsetZ).getMaterial().isLiquid()) {
            this.worldObj.setBlock(this.targetX + dir.offsetX, this.targetY + dir.offsetY, this.targetZ + dir.offsetZ, ModBlocks.barricade);
         }
      }
   }

   private void tryFillContainer(int x, int y, int z) {
      Block b = this.worldObj.getBlock(x, y, z);
      if (b == Blocks.chest
         || b == Blocks.trapped_chest
         || b == ModBlocks.crate_iron
         || b == ModBlocks.crate_desh
         || b == ModBlocks.crate_steel
         || b == ModBlocks.safe
         || b == Blocks.hopper) {
         IInventory inventory = (IInventory)this.worldObj.getTileEntity(x, y, z);
         if (inventory != null) {
            for (int i = 9; i <= 29; i++) {
               if (this.slots[i] != null) {
                  int prev = this.slots[i].stackSize;
                  this.slots[i] = InventoryUtil.tryAddItemToInventory(inventory, 0, inventory.getSizeInventory() - 1, this.slots[i]);
                  if (this.slots[i] == null || this.slots[i].stackSize < prev) {
                     return;
                  }
               }
            }
         }
      }
   }

   private void breakBlock(int fortune) {
      Block b = this.worldObj.getBlock(this.targetX, this.targetY, this.targetZ);
      int meta = this.worldObj.getBlockMetadata(this.targetX, this.targetY, this.targetZ);
      boolean normal = true;
      boolean doesBreak = true;
      if (b == Blocks.lit_redstone_ore) {
         b = Blocks.redstone_ore;
      }

      ItemStack stack = new ItemStack(b, 1, meta);
      if (stack != null && stack.getItem() != null) {
         if (this.hasCrystallizer()) {
            CrystallizerRecipes.CrystallizerRecipe result = CrystallizerRecipes.getOutput(stack, Fluids.PEROXIDE);
            if (result == null) {
               result = CrystallizerRecipes.getOutput(stack, Fluids.SULFURIC_ACID);
            }

            if (result != null) {
               this.worldObj
                  .spawnEntityInWorld(new EntityItem(this.worldObj, this.targetX + 0.5, this.targetY + 0.5, this.targetZ + 0.5, result.output.copy()));
               normal = false;
            }
         } else if (this.hasCentrifuge()) {
            ItemStack[] resultx = CentrifugeRecipes.getOutput(stack);
            if (resultx != null) {
               for (ItemStack sta : resultx) {
                  if (sta != null) {
                     this.worldObj.spawnEntityInWorld(new EntityItem(this.worldObj, this.targetX + 0.5, this.targetY + 0.5, this.targetZ + 0.5, sta.copy()));
                     normal = false;
                  }
               }
            }
         } else if (this.hasShredder()) {
            ItemStack resultx = ShredderRecipes.getShredderResult(stack);
            if (resultx != null && resultx.getItem() != ModItems.scrap) {
               this.worldObj.spawnEntityInWorld(new EntityItem(this.worldObj, this.targetX + 0.5, this.targetY + 0.5, this.targetZ + 0.5, resultx.copy()));
               normal = false;
            }
         } else if (this.hasSmelter()) {
            ItemStack resultx = FurnaceRecipes.smelting().getSmeltingResult(stack);
            if (resultx != null) {
               this.worldObj.spawnEntityInWorld(new EntityItem(this.worldObj, this.targetX + 0.5, this.targetY + 0.5, this.targetZ + 0.5, resultx.copy()));
               normal = false;
            }
         }
      }

      if (doesBreak) {
         if (normal) {
            b.dropBlockAsItem(this.worldObj, this.targetX, this.targetY, this.targetZ, meta, fortune);
         }

         this.worldObj.func_147480_a(this.targetX, this.targetY, this.targetZ, false);
      }

      this.suckDrops();
      if (this.doesScream()) {
         this.worldObj.playSoundEffect(this.targetX + 0.5, this.targetY + 0.5, this.targetZ + 0.5, "hbm:block.screm", 2000.0F, 1.0F);
      }

      this.breakProgress = 0.0;
   }

   private void suckDrops() {
      int rangeHor = 3;
      int rangeVer = 1;
      boolean nullifier = this.hasNullifier();

      for (EntityItem item : this.worldObj
         .getEntitiesWithinAABB(
            EntityItem.class,
            AxisAlignedBB.getBoundingBox(
               this.targetX + 0.5 - rangeHor,
               this.targetY + 0.5 - rangeVer,
               this.targetZ + 0.5 - rangeHor,
               this.targetX + 0.5 + rangeHor,
               this.targetY + 0.5 + rangeVer,
               this.targetZ + 0.5 + rangeHor
            )
         )) {
         if (!item.isDead) {
            if (nullifier && bad.contains(item.getEntityItem().getItem())) {
               item.setDead();
               item.delayBeforeCanPickup = 60;
            } else if (item.getEntityItem().getItem() == Item.getItemFromBlock(ModBlocks.ore_oil)) {
               this.tank.setTankType(Fluids.OIL);
               this.tank.setFill(this.tank.getFill() + 500);
               if (this.tank.getFill() > this.tank.getMaxFill()) {
                  this.tank.setFill(this.tank.getMaxFill());
               }

               item.setDead();
               item.delayBeforeCanPickup = 60;
            } else {
               ItemStack stack = InventoryUtil.tryAddItemToInventory(this.slots, 9, 29, item.getEntityItem().copy());
               if (stack == null) {
                  item.setDead();
                  item.delayBeforeCanPickup = 60;
               } else {
                  item.setEntityItemStack(stack.copy());
               }
            }
         }
      }

      for (EntityLivingBase mob : this.worldObj
         .getEntitiesWithinAABB(
            EntityLivingBase.class,
            AxisAlignedBB.getBoundingBox(
               this.targetX + 0.5 - 1.0,
               this.targetY + 0.5 - 1.0,
               this.targetZ + 0.5 - 1.0,
               this.targetX + 0.5 + 1.0,
               this.targetY + 0.5 + 1.0,
               this.targetZ + 0.5 + 1.0
            )
         )) {
         mob.setFire(5);
      }
   }

   public double getBreakSpeed(int speed) {
      float hardness = this.worldObj
            .getBlock(this.targetX, this.targetY, this.targetZ)
            .getBlockHardness(this.worldObj, this.targetX, this.targetY, this.targetZ)
         * 15.0F
         / speed;
      return hardness == 0.0F ? 1.0 : 1.0F / hardness;
   }

   public void scan(int range) {
      for (int x = -range; x <= range; x++) {
         for (int z = -range; z <= range; z++) {
            if (!this.worldObj.getBlock(x + this.xCoord, this.targetY, z + this.zCoord).getMaterial().isLiquid()
               && this.canBreak(this.worldObj.getBlock(x + this.xCoord, this.targetY, z + this.zCoord), x + this.xCoord, this.targetY, z + this.zCoord)) {
               this.targetX = x + this.xCoord;
               this.targetZ = z + this.zCoord;
               this.beam = true;
               return;
            }
         }
      }

      this.beam = false;
      this.targetY--;
   }

   private boolean canBreak(Block block, int x, int y, int z) {
      return !block.isAir(this.worldObj, x, y, z)
         && block.getMaterial() != ModBlocks.materialGas
         && block.getBlockHardness(this.worldObj, x, y, z) >= 0.0F
         && !block.getMaterial().isLiquid()
         && block != Blocks.bedrock;
   }

   public int getRange() {
      int range = 1;

      for (int i = 1; i < 9; i++) {
         if (this.slots[i] != null) {
            if (this.slots[i].getItem() == ModItems.upgrade_effect_1) {
               range += 2;
            } else if (this.slots[i].getItem() == ModItems.upgrade_effect_2) {
               range += 4;
            } else if (this.slots[i].getItem() == ModItems.upgrade_effect_3) {
               range += 6;
            }
         }
      }

      return Math.min(range, 25);
   }

   public boolean hasNullifier() {
      for (int i = 1; i < 9; i++) {
         if (this.slots[i] != null && this.slots[i].getItem() == ModItems.upgrade_nullifier) {
            return true;
         }
      }

      return false;
   }

   public boolean hasSmelter() {
      for (int i = 1; i < 9; i++) {
         if (this.slots[i] != null && this.slots[i].getItem() == ModItems.upgrade_smelter) {
            return true;
         }
      }

      return false;
   }

   public boolean hasShredder() {
      for (int i = 1; i < 9; i++) {
         if (this.slots[i] != null && this.slots[i].getItem() == ModItems.upgrade_shredder) {
            return true;
         }
      }

      return false;
   }

   public boolean hasCentrifuge() {
      for (int i = 1; i < 9; i++) {
         if (this.slots[i] != null && this.slots[i].getItem() == ModItems.upgrade_centrifuge) {
            return true;
         }
      }

      return false;
   }

   public boolean hasCrystallizer() {
      for (int i = 1; i < 9; i++) {
         if (this.slots[i] != null && this.slots[i].getItem() == ModItems.upgrade_crystallizer) {
            return true;
         }
      }

      return false;
   }

   public boolean doesScream() {
      for (int i = 1; i < 9; i++) {
         if (this.slots[i] != null && this.slots[i].getItem() == ModItems.upgrade_screm) {
            return true;
         }
      }

      return false;
   }

   public int getConsumption() {
      return 10000;
   }

   public int getWidth() {
      return 1 + this.getRange() * 2;
   }

   public int getPowerScaled(int i) {
      return (int)(this.power * i / 100000000L);
   }

   public int getProgressScaled(int i) {
      return (int)(this.breakProgress * i);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public boolean canInsertItem(int i, ItemStack itemStack, int j) {
      return this.isItemValidForSlot(i, itemStack);
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i >= 9 && i <= 29;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int slot) {
      int[] slots = new int[21];

      for (int i = 0; i < 21; i++) {
         slots[i] = i + 9;
      }

      return slots;
   }

   @Override
   public void setInventorySlotContents(int i, ItemStack stack) {
      super.setInventorySlotContents(i, stack);
      if (stack != null && i >= 1 && i <= 8 && stack.getItem() instanceof ItemMachineUpgrade) {
         this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 1.5, this.zCoord + 0.5, "hbm:item.upgradePlug", 1.0F, 1.0F);
      }
   }

   @Override
   public void setPower(long i) {
      this.power = i;
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public long getMaxPower() {
      return 100000000L;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.tank.readFromNBT(nbt, "oil");
      this.power = nbt.getLong("power");
      this.isOn = nbt.getBoolean("isOn");
      this.redstonePowered = false;
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.tank.writeToNBT(nbt, "oil");
      nbt.setLong("power", this.power);
      nbt.setBoolean("isOn", this.isOn);
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMiningLaser(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMiningLaser(player.inventory, this);
   }

   @Override
   public boolean canProvideInfo(ItemMachineUpgrade.UpgradeType type, int level, boolean extendedInfo) {
      return type == ItemMachineUpgrade.UpgradeType.SPEED
         || type == ItemMachineUpgrade.UpgradeType.POWER
         || type == ItemMachineUpgrade.UpgradeType.OVERDRIVE
         || type == ItemMachineUpgrade.UpgradeType.EFFECT
         || type == ItemMachineUpgrade.UpgradeType.FORTUNE;
   }

   @Override
   public void provideInfo(ItemMachineUpgrade.UpgradeType type, int level, List<String> info, boolean extendedInfo) {
      info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.machine_mining_laser));
      if (type == ItemMachineUpgrade.UpgradeType.SPEED) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.delay", "-" + (100 - 100 / (level + 1)) + "%"));
         info.add(EnumChatFormatting.RED + I18nUtil.resolveKey("upgrade.consumption", "+" + 100 * level / 16 + "%"));
      }

      if (type == ItemMachineUpgrade.UpgradeType.POWER) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.consumption", "-" + 100 * level / 16 + "%"));
      }

      if (type == ItemMachineUpgrade.UpgradeType.EFFECT) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.range", "+" + 2 * level + "m"));
      }

      if (type == ItemMachineUpgrade.UpgradeType.FORTUNE) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.fortune", "+" + level));
      }

      if (type == ItemMachineUpgrade.UpgradeType.OVERDRIVE) {
         info.add((BobMathUtil.getBlink() ? EnumChatFormatting.RED : EnumChatFormatting.DARK_GRAY) + "YES");
      }
   }

   @Override
   public HashMap<ItemMachineUpgrade.UpgradeType, Integer> getValidUpgrades() {
      HashMap<ItemMachineUpgrade.UpgradeType, Integer> upgrades = new HashMap<>();
      upgrades.put(ItemMachineUpgrade.UpgradeType.SPEED, 12);
      upgrades.put(ItemMachineUpgrade.UpgradeType.POWER, 12);
      upgrades.put(ItemMachineUpgrade.UpgradeType.EFFECT, 12);
      upgrades.put(ItemMachineUpgrade.UpgradeType.FORTUNE, 3);
      upgrades.put(ItemMachineUpgrade.UpgradeType.OVERDRIVE, 9);
      return upgrades;
   }
}
