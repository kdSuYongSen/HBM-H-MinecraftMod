package com.hbm.tileentity.machine;

import api.hbm.conveyor.IConveyorBelt;
import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockBedrockOreTE;
import com.hbm.blocks.generic.BlockDepth;
import com.hbm.blocks.network.CraneInserter;
import com.hbm.entity.item.EntityMovingItem;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.container.ContainerMachineExcavator;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIMachineExcavator;
import com.hbm.inventory.recipes.ShredderRecipes;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemDrillbit;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.items.special.ItemBedrockOreBase;
import com.hbm.lib.Library;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.Compat;
import com.hbm.util.EnumUtil;
import com.hbm.util.InventoryUtil;
import com.hbm.util.ItemStackUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.ReflectionHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineExcavator
   extends TileEntityMachineBase
   implements IEnergyReceiverMK2,
   IFluidStandardReceiverMK2,
   IControlReceiver,
   IGUIProvider,
   IUpgradeInfoProvider,
   IFluidCopiable,
   IRORValueProvider,
   IRORInteractive {
   public static final long maxPower = 1000000L;
   public long power;
   public boolean operational = false;
   public boolean enableDrill = false;
   public boolean enableCrusher = false;
   public boolean enableWalling = false;
   public boolean enableVeinMiner = false;
   public boolean enableSilkTouch = false;
   protected int ticksWorked = 0;
   protected int targetDepth = 0;
   protected boolean bedrockDrilling = false;
   public float drillRotation = 0.0F;
   public float prevDrillRotation = 0.0F;
   public float drillExtension = 0.0F;
   public float prevDrillExtension = 0.0F;
   public float crusherRotation = 0.0F;
   public float prevCrusherRotation = 0.0F;
   public int chuteTimer = 0;
   public double speed = 1.0;
   public final long baseConsumption = 10000L;
   public long consumption = 10000L;
   public FluidTank tank;
   public UpgradeManagerNT upgradeManager = new UpgradeManagerNT();
   protected TilePort.PortDef[] cachedPorts;
   private HashSet<BlockPos> recursionBrake = new HashSet<>();
   private int minX = 0;
   private int minY = 0;
   private int minZ = 0;
   private int maxX = 0;
   private int maxY = 0;
   private int maxZ = 0;
   AxisAlignedBB bb = null;

   public TileEntityMachineExcavator() {
      super(14);
      this.tank = new FluidTank(Fluids.NONE, 16000);
   }

   @Override
   public String getName() {
      return "container.machineExcavator";
   }

   @Override
   public void updateEntity() {
      this.upgradeManager.checkSlots(this, this.slots, 2, 3);
      int speedLevel = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED);
      int powerLevel = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.POWER);
      this.consumption = 10000L * (1 + speedLevel);
      this.consumption /= 1 + powerLevel;
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.tank.setType(1, this.slots);
         if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
            this.tryEjectBuffer();
         }

         if (this.chuteTimer > 0) {
            this.chuteTimer--;
         }

         this.power = Library.chargeTEFromItems(this.slots, 0, this.getPower(), this.getMaxPower());
         this.operational = false;
         int radiusLevel = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.EFFECT);
         ItemDrillbit.EnumDrillType type = this.getInstalledDrill();
         if (this.enableDrill && type != null && this.power >= this.getPowerConsumption()) {
            this.operational = true;
            this.power = this.power - this.getPowerConsumption();
            this.speed = type.speed;
            this.speed *= 1.0 + speedLevel / 2.0;
            int maxDepth = this.yCoord - 4;
            if ((this.bedrockDrilling || this.targetDepth <= maxDepth) && this.tryDrill(1 + radiusLevel * 2)) {
               this.targetDepth++;
               if (this.targetDepth > maxDepth) {
                  this.enableDrill = false;
               }
            }
         } else {
            this.targetDepth = 0;
         }

         this.networkPackNT(150);
      } else {
         this.prevDrillExtension = this.drillExtension;
         if (this.drillExtension != this.targetDepth) {
            float diff = Math.abs(this.drillExtension - this.targetDepth);
            float speed = Math.max(0.15F, diff / 10.0F);
            if (diff <= speed) {
               this.drillExtension = this.targetDepth;
            } else {
               float sig = Math.signum(this.drillExtension - this.targetDepth);
               this.drillExtension -= sig * speed;
            }
         }

         this.prevDrillRotation = this.drillRotation;
         this.prevCrusherRotation = this.crusherRotation;
         if (this.operational) {
            this.drillRotation += 15.0F;
            if (this.enableCrusher) {
               this.crusherRotation += 15.0F;
            }
         }

         if (this.drillRotation >= 360.0F) {
            this.drillRotation -= 360.0F;
            this.prevDrillRotation -= 360.0F;
         }

         if (this.crusherRotation >= 360.0F) {
            this.crusherRotation -= 360.0F;
            this.prevCrusherRotation -= 360.0F;
         }
      }
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 3 + rot.offsetX, this.yCoord + 1, this.zCoord + dir.offsetZ * 3 + rot.offsetZ, dir),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 3 - rot.offsetX, this.yCoord + 1, this.zCoord + dir.offsetZ * 3 - rot.offsetZ, dir),
            TilePort.PortDef.make(this.xCoord + rot.offsetX * 3, this.yCoord + 1, this.zCoord + rot.offsetZ * 3, rot),
            TilePort.PortDef.make(this.xCoord - rot.offsetX * 3, this.yCoord + 1, this.zCoord - rot.offsetZ * 3, rot.getOpposite())
         };
      }

      return this.cachedPorts;
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(this.enableDrill);
      buf.writeBoolean(this.enableCrusher);
      buf.writeBoolean(this.enableWalling);
      buf.writeBoolean(this.enableVeinMiner);
      buf.writeBoolean(this.enableSilkTouch);
      buf.writeBoolean(this.operational);
      buf.writeInt(this.targetDepth);
      buf.writeInt(this.chuteTimer);
      buf.writeLong(this.power);
      this.tank.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.enableDrill = buf.readBoolean();
      this.enableCrusher = buf.readBoolean();
      this.enableWalling = buf.readBoolean();
      this.enableVeinMiner = buf.readBoolean();
      this.enableSilkTouch = buf.readBoolean();
      this.operational = buf.readBoolean();
      this.targetDepth = buf.readInt();
      this.chuteTimer = buf.readInt();
      this.power = buf.readLong();
      this.tank.deserialize(buf);
   }

   protected int getY() {
      return this.yCoord - this.targetDepth - 4;
   }

   protected boolean tryDrill(int radius) {
      int y = this.getY();
      if (this.targetDepth == 0 || y == 0) {
         radius = 1;
      }

      for (int ring = 1; ring <= radius; ring++) {
         boolean ignoreAll = true;
         float combinedHardness = 0.0F;
         BlockPos bedrockOre = null;
         this.bedrockDrilling = false;

         for (int x = this.xCoord - ring; x <= this.xCoord + ring; x++) {
            for (int z = this.zCoord - ring; z <= this.zCoord + ring; z++) {
               if (ring == 1 || x == this.xCoord - ring || x == this.xCoord + ring || z == this.zCoord - ring || z == this.zCoord + ring) {
                  Block b = this.worldObj.getBlock(x, y, z);
                  if (b == ModBlocks.ore_bedrock) {
                     combinedHardness = 6000.0F;
                     bedrockOre = new BlockPos(x, y, z);
                     this.bedrockDrilling = true;
                     this.enableCrusher = false;
                     ignoreAll = false;
                     break;
                  }

                  if (b instanceof BlockDepth) {
                     this.enableDrill = false;
                  }

                  if (!this.shouldIgnoreBlock(b, x, y, z)) {
                     ignoreAll = false;
                     combinedHardness += b.getBlockHardness(this.worldObj, x, y, z);
                  }
               }
            }
         }

         if (!ignoreAll) {
            this.ticksWorked++;
            int ticksToWork = (int)Math.ceil(combinedHardness / this.speed);
            if (this.ticksWorked >= ticksToWork) {
               if (bedrockOre != null) {
                  this.collectBedrock(bedrockOre);
               } else {
                  this.breakBlocks(ring);
                  this.buildWall(ring + 1, ring == radius && this.enableWalling);
                  if (ring == radius) {
                     this.mineOuterOres(ring + 1);
                  }

                  this.tryCollect(radius + 1);
               }

               this.ticksWorked = 0;
            }

            return false;
         }

         this.tryCollect(radius + 1);
      }

      this.buildWall(radius + 1, this.enableWalling);
      this.ticksWorked = 0;
      return true;
   }

   protected void collectBedrock(BlockPos pos) {
      TileEntity oreTile = Compat.getTileStandard(this.worldObj, pos.getX(), pos.getY(), pos.getZ());
      if (oreTile instanceof BlockBedrockOreTE.TileEntityBedrockOre) {
         BlockBedrockOreTE.TileEntityBedrockOre ore = (BlockBedrockOreTE.TileEntityBedrockOre)oreTile;
         if (ore.resource == null) {
            return;
         }

         if (ore.tier > this.getInstalledDrill().tier) {
            return;
         }

         if (ore.acidRequirement != null) {
            if (ore.acidRequirement.type != this.tank.getTankType() || ore.acidRequirement.fill > this.tank.getFill()) {
               return;
            }

            this.tank.setFill(this.tank.getFill() - ore.acidRequirement.fill);
         }

         ItemStack stack = ore.resource.copy();
         List<ItemStack> stacks = new ArrayList<>();
         stacks.add(stack);
         if (stack.getItem() == ModItems.bedrock_ore_base) {
            ItemBedrockOreBase.setOreAmount(stack, pos.getX(), pos.getZ(), 1.0 + this.getInstalledDrill().fortune * 0.1);
         }

         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         int x = this.xCoord + dir.offsetX * 4;
         int y = this.yCoord - 3;
         int z = this.zCoord + dir.offsetZ * 4;
         TileEntity tile = this.worldObj.getTileEntity(x, y, z);
         if (tile instanceof IInventory) {
            this.supplyContainer((IInventory)tile, stacks, dir.getOpposite());
         }

         if (stack.stackSize <= 0) {
            return;
         }

         Block b = this.worldObj.getBlock(x, y, z);
         if (b instanceof IConveyorBelt) {
            this.supplyConveyor((IConveyorBelt)b, stacks, x, y, z);
         }

         if (stack.stackSize <= 0) {
            return;
         }

         for (int i = 5; i < 14; i++) {
            if (this.slots[i] != null
               && this.slots[i].stackSize < this.slots[i].getMaxStackSize()
               && stack.isItemEqual(this.slots[i])
               && ItemStack.areItemStackTagsEqual(stack, this.slots[i])) {
               int toAdd = Math.min(this.slots[i].getMaxStackSize() - this.slots[i].stackSize, stack.stackSize);
               this.slots[i].stackSize += toAdd;
               stack.stackSize -= toAdd;
               this.chuteTimer = 40;
               if (stack.stackSize <= 0) {
                  return;
               }
            }
         }

         for (int ix = 5; ix < 14; ix++) {
            if (this.slots[ix] == null) {
               this.chuteTimer = 40;
               this.slots[ix] = stack.copy();
               return;
            }
         }
      }
   }

   protected void breakBlocks(int ring) {
      int y = this.getY();

      for (int x = this.xCoord - ring; x <= this.xCoord + ring; x++) {
         for (int z = this.zCoord - ring; z <= this.zCoord + ring; z++) {
            if (ring == 1 || x == this.xCoord - ring || x == this.xCoord + ring || z == this.zCoord - ring || z == this.zCoord + ring) {
               Block b = this.worldObj.getBlock(x, y, z);
               if (!this.shouldIgnoreBlock(b, x, y, z)) {
                  this.tryMineAtLocation(x, y, z);
               }
            }
         }
      }
   }

   public void tryMineAtLocation(int x, int y, int z) {
      Block b = this.worldObj.getBlock(x, y, z);
      if (this.enableVeinMiner && this.getInstalledDrill().vein && this.isOre(x, y, z, b)) {
         this.minX = x;
         this.minY = y;
         this.minZ = z;
         this.maxX = x;
         this.maxY = y;
         this.maxZ = z;
         this.breakRecursively(x, y, z, 10);
         this.recursionBrake.clear();

         for (EntityItem item : this.worldObj
            .getEntitiesWithinAABB(EntityItem.class, AxisAlignedBB.getBoundingBox(this.minX, this.minY, this.minZ, this.maxX + 1, this.maxY + 1, this.maxZ + 1))) {
            item.setPosition(x + 0.5, y + 0.5, z + 0.5);
         }
      } else {
         this.breakSingleBlock(b, x, y, z);
      }
   }

   protected boolean isOre(int x, int y, int z, Block b) {
      Item blockItem = Item.getItemFromBlock(b);
      if (blockItem != null) {
         for (String name : ItemStackUtil.getOreDictNames(new ItemStack(blockItem))) {
            if (name.startsWith("ore")) {
               return true;
            }
         }
      }

      return false;
   }

   protected void breakRecursively(int x, int y, int z, int depth) {
      if (depth >= 0) {
         BlockPos pos = new BlockPos(x, y, z);
         if (!this.recursionBrake.contains(pos)) {
            this.recursionBrake.add(pos);
            Block b = this.worldObj.getBlock(x, y, z);

            for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
               int ix = x + dir.offsetX;
               int iy = y + dir.offsetY;
               int iz = z + dir.offsetZ;
               if (this.worldObj.getBlock(ix, iy, iz) == b) {
                  this.breakRecursively(ix, iy, iz, depth - 1);
               }
            }

            this.breakSingleBlock(b, x, y, z);
            if (x < this.minX) {
               this.minX = x;
            }

            if (x > this.maxX) {
               this.maxX = x;
            }

            if (y < this.minY) {
               this.minY = y;
            }

            if (y > this.maxY) {
               this.maxY = y;
            }

            if (z < this.minZ) {
               this.minZ = z;
            }

            if (z > this.maxZ) {
               this.maxZ = z;
            }

            if (this.enableWalling) {
               this.worldObj.setBlock(x, y, z, ModBlocks.barricade);
            }
         }
      }
   }

   protected void breakSingleBlock(Block b, int x, int y, int z) {
      List<ItemStack> items = b.getDrops(this.worldObj, x, y, z, this.worldObj.getBlockMetadata(x, y, z), this.getFortuneLevel());
      if (this.canSilkTouch()) {
         try {
            Method createStackedBlock = ReflectionHelper.findMethod(Block.class, b, new String[]{"createStackedBlock", "func_149644_j"}, new Class[]{int.class});
            ItemStack result = (ItemStack)createStackedBlock.invoke(b, this.worldObj.getBlockMetadata(x, y, z));
            if (result != null) {
               items.clear();
               items.add(result.copy());
            }
         } catch (Exception var10) {
         }
      }

      if (this.enableCrusher) {
         List<ItemStack> list = new ArrayList<>();

         for (ItemStack stack : items) {
            ItemStack crushed = ShredderRecipes.getShredderResult(stack).copy();
            if (crushed.getItem() != ModItems.scrap && crushed.getItem() != ModItems.dust) {
               crushed.stackSize = crushed.stackSize * stack.stackSize;
               list.add(crushed);
            } else {
               list.add(stack);
            }
         }

         items = list;
      }

      if (b == ModBlocks.barricade) {
         items.clear();
      }

      for (ItemStack item : items) {
         this.worldObj.spawnEntityInWorld(new EntityItem(this.worldObj, x + 0.5, y + 0.5, z + 0.5, item));
      }

      this.worldObj.func_147480_a(x, y, z, false);
   }

   protected void buildWall(int ring, boolean wallEverything) {
      int y = this.getY();

      for (int x = this.xCoord - ring; x <= this.xCoord + ring; x++) {
         for (int z = this.zCoord - ring; z <= this.zCoord + ring; z++) {
            Block b = this.worldObj.getBlock(x, y, z);
            if (x != this.xCoord - ring && x != this.xCoord + ring && z != this.zCoord - ring && z != this.zCoord + ring) {
               if (b.getMaterial().isLiquid()) {
                  this.worldObj.setBlockToAir(x, y, z);
               }
            } else if (b.isReplaceable(this.worldObj, x, y, z) && (wallEverything || b.getMaterial().isLiquid())) {
               this.worldObj.setBlock(x, y, z, ModBlocks.barricade);
            }
         }
      }
   }

   protected void mineOuterOres(int ring) {
      int y = this.getY();

      for (int x = this.xCoord - ring; x <= this.xCoord + ring; x++) {
         for (int z = this.zCoord - ring; z <= this.zCoord + ring; z++) {
            if (ring == 1 || x == this.xCoord - ring || x == this.xCoord + ring || z == this.zCoord - ring || z == this.zCoord + ring) {
               Block b = this.worldObj.getBlock(x, y, z);
               if (!this.shouldIgnoreBlock(b, x, y, z) && this.isOre(x, y, z, b)) {
                  this.tryMineAtLocation(x, y, z);
               }
            }
         }
      }
   }

   protected void tryEjectBuffer() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      int x = this.xCoord + dir.offsetX * 4;
      int y = this.yCoord - 3;
      int z = this.zCoord + dir.offsetZ * 4;
      List<ItemStack> items = new ArrayList<>();

      for (int i = 5; i < 14; i++) {
         ItemStack stack = this.slots[i];
         if (stack != null) {
            items.add(stack.copy());
         }
      }

      TileEntity tile = this.worldObj.getTileEntity(x, y, z);
      if (tile instanceof IInventory) {
         this.supplyContainer((IInventory)tile, items, dir.getOpposite());
      }

      Block b = this.worldObj.getBlock(x, y, z);
      if (b instanceof IConveyorBelt) {
         this.supplyConveyor((IConveyorBelt)b, items, x, y, z);
      }

      items.removeIf(ix -> ix == null || ix.stackSize <= 0);

      for (int ix = 5; ix < 14; ix++) {
         int index = ix - 5;
         if (items.size() > index) {
            this.slots[ix] = items.get(index).copy();
         } else {
            this.slots[ix] = null;
         }
      }
   }

   protected void tryCollect(int radius) {
      int yLevel = this.getY();
      List<EntityItem> items = this.worldObj
         .getEntitiesWithinAABB(
            EntityItem.class,
            AxisAlignedBB.getBoundingBox(this.xCoord - radius, yLevel - 1, this.zCoord - radius, this.xCoord + radius + 1, yLevel + 2, this.zCoord + radius + 1)
         );
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      int x = this.xCoord + dir.offsetX * 4;
      int y = this.yCoord - 3;
      int z = this.zCoord + dir.offsetZ * 4;
      List<ItemStack> stacks = new ArrayList<>();
      items.forEach(ix -> {
         if (!ix.isDead) {
            stacks.add(ix.getEntityItem());
         }
      });
      TileEntity tile = this.worldObj.getTileEntity(x, y, z);
      if (tile instanceof IInventory) {
         this.supplyContainer((IInventory)tile, stacks, dir.getOpposite());
      }

      Block b = this.worldObj.getBlock(x, y, z);
      if (b instanceof IConveyorBelt) {
         this.supplyConveyor((IConveyorBelt)b, stacks, x, y, z);
      }

      items.removeIf(ix -> ix.isDead || ix.getEntityItem().stackSize <= 0);

      label57:
      for (EntityItem item : items) {
         if (!item.isDead) {
            ItemStack stack = item.getEntityItem();

            for (int i = 5; i < 14; i++) {
               if (this.slots[i] != null
                  && this.slots[i].stackSize < this.slots[i].getMaxStackSize()
                  && stack.isItemEqual(this.slots[i])
                  && ItemStack.areItemStackTagsEqual(stack, this.slots[i])) {
                  int toAdd = Math.min(this.slots[i].getMaxStackSize() - this.slots[i].stackSize, stack.stackSize);
                  this.slots[i].stackSize += toAdd;
                  stack.stackSize -= toAdd;
                  this.chuteTimer = 40;
                  if (stack.stackSize <= 0) {
                     item.setDead();
                     item.delayBeforeCanPickup = 60;
                     continue label57;
                  }
               }
            }

            for (int ix = 5; ix < 14; ix++) {
               if (this.slots[ix] == null) {
                  this.chuteTimer = 40;
                  this.slots[ix] = stack.copy();
                  item.setDead();
                  item.delayBeforeCanPickup = 60;
                  break;
               }
            }
         }
      }
   }

   protected void supplyContainer(IInventory inv, List<ItemStack> items, ForgeDirection dir) {
      int side = dir.ordinal();
      int[] access = null;
      if (inv instanceof ISidedInventory) {
         ISidedInventory sided = (ISidedInventory)inv;
         access = InventoryUtil.masquerade(sided, dir.ordinal());
      }

      for (ItemStack item : items) {
         if (item.stackSize > 0) {
            CraneInserter.addToInventory(inv, access, item, side);
            this.chuteTimer = 40;
         }
      }
   }

   protected void supplyConveyor(IConveyorBelt belt, List<ItemStack> items, int x, int y, int z) {
      Random rand = this.worldObj.rand;

      for (ItemStack item : items) {
         if (item.stackSize > 0) {
            Vec3 base = Vec3.createVectorHelper(x + rand.nextDouble(), y + 0.5, z + rand.nextDouble());
            Vec3 vec = belt.getClosestSnappingPosition(this.worldObj, x, y, z, base);
            EntityMovingItem moving = new EntityMovingItem(this.worldObj);
            moving.setPosition(base.xCoord, vec.yCoord, base.zCoord);
            moving.setItemStack(item.copy());
            this.worldObj.spawnEntityInWorld(moving);
            item.stackSize = 0;
            this.chuteTimer = 40;
         }
      }
   }

   public long getPowerConsumption() {
      return this.consumption;
   }

   public int getFortuneLevel() {
      ItemDrillbit.EnumDrillType type = this.getInstalledDrill();
      return type != null ? type.fortune : 0;
   }

   public boolean shouldIgnoreBlock(Block block, int x, int y, int z) {
      return block.isAir(this.worldObj, x, y, z)
         || block.getMaterial() == ModBlocks.materialGas
         || block.getBlockHardness(this.worldObj, x, y, z) < 0.0F
         || block.getMaterial().isLiquid()
         || block == Blocks.bedrock;
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("drill")) {
         this.enableDrill = !this.enableDrill;
      }

      if (data.hasKey("crusher")) {
         this.enableCrusher = !this.enableCrusher;
      }

      if (data.hasKey("walling")) {
         this.enableWalling = !this.enableWalling;
      }

      if (data.hasKey("veinminer")) {
         this.enableVeinMiner = !this.enableVeinMiner;
      }

      if (data.hasKey("silktouch")) {
         this.enableSilkTouch = !this.enableSilkTouch;
      }

      this.markChanged();
   }

   public ItemDrillbit.EnumDrillType getInstalledDrill() {
      return this.slots[4] != null && this.slots[4].getItem() instanceof ItemDrillbit
         ? EnumUtil.grabEnumSafely(ItemDrillbit.EnumDrillType.class, this.slots[4].getItemDamage())
         : null;
   }

   public boolean canVeinMine() {
      ItemDrillbit.EnumDrillType type = this.getInstalledDrill();
      return this.enableVeinMiner && type != null && type.vein;
   }

   public boolean canSilkTouch() {
      ItemDrillbit.EnumDrillType type = this.getInstalledDrill();
      return this.enableSilkTouch && type != null && type.silk;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.enableDrill = nbt.getBoolean("d");
      this.enableCrusher = nbt.getBoolean("c");
      this.enableWalling = nbt.getBoolean("w");
      this.enableVeinMiner = nbt.getBoolean("v");
      this.enableSilkTouch = nbt.getBoolean("s");
      this.targetDepth = nbt.getInteger("t");
      this.power = nbt.getLong("p");
      this.tank.readFromNBT(nbt, "tank");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("d", this.enableDrill);
      nbt.setBoolean("c", this.enableCrusher);
      nbt.setBoolean("w", this.enableWalling);
      nbt.setBoolean("v", this.enableVeinMiner);
      nbt.setBoolean("s", this.enableSilkTouch);
      nbt.setInteger("t", this.targetDepth);
      nbt.setLong("p", this.power);
      this.tank.writeToNBT(nbt, "tank");
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineExcavator(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineExcavator(player.inventory, this);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 3, 0.0, this.zCoord - 3, this.xCoord + 4, this.yCoord + 5, this.zCoord + 4);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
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
      return 1000000L;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public boolean canProvideInfo(ItemMachineUpgrade.UpgradeType type, int level, boolean extendedInfo) {
      return type == ItemMachineUpgrade.UpgradeType.SPEED || type == ItemMachineUpgrade.UpgradeType.POWER;
   }

   @Override
   public void provideInfo(ItemMachineUpgrade.UpgradeType type, int level, List<String> info, boolean extendedInfo) {
      info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.machine_excavator));
      if (type == ItemMachineUpgrade.UpgradeType.SPEED) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.delay", "-" + (100 - 200 / (level + 2)) + "%"));
         info.add(EnumChatFormatting.RED + I18nUtil.resolveKey("upgrade.consumption", "+" + level * 100 + "%"));
      }

      if (type == ItemMachineUpgrade.UpgradeType.POWER) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.consumption", "-" + (100 - 100 / (level + 1)) + "%"));
      }
   }

   @Override
   public HashMap<ItemMachineUpgrade.UpgradeType, Integer> getValidUpgrades() {
      HashMap<ItemMachineUpgrade.UpgradeType, Integer> upgrades = new HashMap<>();
      upgrades.put(ItemMachineUpgrade.UpgradeType.SPEED, 3);
      upgrades.put(ItemMachineUpgrade.UpgradeType.POWER, 3);
      upgrades.put(ItemMachineUpgrade.UpgradeType.EFFECT, 3);
      return upgrades;
   }

   @Override
   public FluidTank getTankToPaste() {
      return this.tank;
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:power", "VAL:fluid", "VAL:state", "FUN:setstate!state"};
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:power".equals(name)) {
         return "" + this.power;
      } else if ("VAL:fluid".equals(name)) {
         return "" + this.tank.getFill();
      } else if ("VAL:state".equals(name)) {
         return this.operational ? "1" : "0";
      } else {
         return null;
      }
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:setstate".equals(name) && params.length == 1) {
         this.enableDrill = IRORInteractive.parseBool(params[0]);
         this.markChanged();
         return null;
      } else {
         return null;
      }
   }
}
