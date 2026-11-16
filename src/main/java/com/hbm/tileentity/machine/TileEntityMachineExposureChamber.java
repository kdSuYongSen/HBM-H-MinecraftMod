package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.container.ContainerMachineExposureChamber;
import com.hbm.inventory.gui.GUIMachineExposureChamber;
import com.hbm.inventory.recipes.ExposureChamberRecipes;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.lib.Library;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.BobMathUtil;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineExposureChamber extends TileEntityMachineBase implements IGUIProvider, IEnergyReceiverMK2, IUpgradeInfoProvider {
   public long power;
   public static final long maxPower = 1000000L;
   public int progress;
   public static final int processTimeBase = 200;
   public int processTime = 200;
   public static final int consumptionBase = 10000;
   public int consumption = 10000;
   public int savedParticles;
   public static final int maxParticles = 8;
   public boolean isOn = false;
   public float rotation;
   public float prevRotation;
   public UpgradeManagerNT upgradeManager = new UpgradeManagerNT();
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.progress = nbt.getInteger("progress");
      this.power = nbt.getLong("power");
      this.savedParticles = nbt.getInteger("savedParticles");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("progress", this.progress);
      nbt.setLong("power", this.power);
      nbt.setInteger("savedParticles", this.savedParticles);
   }

   public TileEntityMachineExposureChamber() {
      super(8);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.DOWN);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + rot.offsetX * 7 + dir.offsetX, this.yCoord, this.zCoord + rot.offsetZ * 7 + dir.offsetZ, dir),
            TilePort.PortDef.make(this.xCoord + rot.offsetX * 7 - dir.offsetX, this.yCoord, this.zCoord + rot.offsetZ * 7 - dir.offsetZ, dir.getOpposite()),
            TilePort.PortDef.make(this.xCoord + rot.offsetX * 8 + dir.offsetX, this.yCoord, this.zCoord + rot.offsetZ * 8 + dir.offsetZ, dir),
            TilePort.PortDef.make(this.xCoord + rot.offsetX * 8 - dir.offsetX, this.yCoord, this.zCoord + rot.offsetZ * 8 - dir.offsetZ, dir.getOpposite()),
            TilePort.PortDef.make(this.xCoord + rot.offsetX * 8, this.yCoord, this.zCoord + rot.offsetZ * 8, rot)
         };
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.exposureChamber";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupPowerPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.isOn = false;
         this.power = Library.chargeTEFromItems(this.slots, 5, this.power, 1000000L);
         this.upgradeManager.checkSlots(this, this.slots, 6, 7);
         int speedLevel = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED);
         int powerLevel = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.POWER);
         int overdriveLevel = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.OVERDRIVE);
         this.consumption = 10000;
         this.processTime = 200 - 200 / 4 * speedLevel;
         this.consumption *= speedLevel / 2 + 1;
         this.processTime *= powerLevel / 2 + 1;
         this.consumption /= powerLevel + 1;
         this.processTime /= overdriveLevel + 1;
         this.consumption *= overdriveLevel * 2 + 1;
         if (this.slots[1] == null && this.slots[0] != null && this.slots[3] != null && this.savedParticles <= 0) {
            ExposureChamberRecipes.ExposureChamberRecipe recipe = this.getRecipe(this.slots[0], this.slots[3]);
            if (recipe != null) {
               ItemStack container = this.slots[0].getItem().getContainerItem(this.slots[0]);
               boolean canStore = false;
               if (container == null) {
                  canStore = true;
               } else if (this.slots[2] == null) {
                  this.slots[2] = container.copy();
                  canStore = true;
               } else if (this.slots[2].getItem() == container.getItem()
                  && this.slots[2].getItemDamage() == container.getItemDamage()
                  && this.slots[2].stackSize < this.slots[2].getMaxStackSize()) {
                  this.slots[2].stackSize++;
                  canStore = true;
               }

               if (canStore) {
                  this.slots[1] = this.slots[0].copy();
                  this.slots[1].stackSize = 0;
                  this.decrStackSize(0, 1);
                  this.savedParticles = 8;
               }
            }
         }

         if (this.slots[1] != null && this.savedParticles > 0 && this.power >= this.consumption) {
            ExposureChamberRecipes.ExposureChamberRecipe recipe = this.getRecipe(this.slots[1], this.slots[3]);
            if (recipe != null
               && (
                  this.slots[4] == null
                     || this.slots[4].getItem() == recipe.output.getItem()
                        && this.slots[4].getItemDamage() == recipe.output.getItemDamage()
                        && this.slots[4].stackSize + recipe.output.stackSize <= this.slots[4].getMaxStackSize()
               )) {
               this.progress++;
               this.power = this.power - this.consumption;
               this.isOn = true;
               if (this.progress >= this.processTime) {
                  this.progress = 0;
                  this.savedParticles--;
                  this.decrStackSize(3, 1);
                  if (this.slots[4] == null) {
                     this.slots[4] = recipe.output.copy();
                  } else {
                     this.slots[4].stackSize = this.slots[4].stackSize + recipe.output.stackSize;
                  }
               }
            } else {
               this.progress = 0;
            }
         } else {
            this.progress = 0;
         }

         if (this.savedParticles <= 0) {
            this.slots[1] = null;
         }

         this.networkPackNT(50);
      } else {
         this.prevRotation = this.rotation;
         if (this.isOn) {
            this.rotation = (float)(this.rotation + 10.0);
            if (this.rotation >= 720.0) {
               this.rotation = (float)(this.rotation - 720.0);
               this.prevRotation = (float)(this.prevRotation - 720.0);
            }
         }
      }
   }

   public ExposureChamberRecipes.ExposureChamberRecipe getRecipe(ItemStack particle, ItemStack ingredient) {
      return ExposureChamberRecipes.getRecipe(particle, ingredient);
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack stack) {
      if (i == 0 && this.slots[0] != null) {
         return true;
      } else if (i == 3 && this.slots[3] != null) {
         return true;
      } else {
         ItemStack particle = this.slots[1] != null ? this.slots[1] : this.slots[0];
         if (i == 0 && particle == null && this.slots[3] != null) {
            ExposureChamberRecipes.ExposureChamberRecipe recipe = this.getRecipe(stack, this.slots[3]);
            return recipe != null;
         } else if (i == 3 && particle != null && this.slots[3] == null) {
            ExposureChamberRecipes.ExposureChamberRecipe recipe = this.getRecipe(this.slots[0], stack);
            return recipe != null;
         } else {
            if (particle == null && this.slots[3] == null) {
               for (ExposureChamberRecipes.ExposureChamberRecipe recipe : ExposureChamberRecipes.recipes) {
                  if (i == 0 && recipe.particle.matchesRecipe(stack, true)) {
                     return true;
                  }

                  if (i == 3 && recipe.ingredient.matchesRecipe(stack, true)) {
                     return true;
                  }
               }
            }

            return false;
         }
      }
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i == 2 || i == 4;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{0, 2, 3, 4};
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeBoolean(this.isOn);
      buf.writeInt(this.progress);
      buf.writeInt(this.processTime);
      buf.writeInt(this.consumption);
      buf.writeLong(this.power);
      buf.writeByte((byte)this.savedParticles);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.isOn = buf.readBoolean();
      this.progress = buf.readInt();
      this.processTime = buf.readInt();
      this.consumption = buf.readInt();
      this.power = buf.readLong();
      this.savedParticles = buf.readByte();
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

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 8, this.yCoord, this.zCoord - 8, this.xCoord + 9, this.yCoord + 5, this.zCoord + 9);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineExposureChamber(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineExposureChamber(player.inventory, this);
   }

   @Override
   public boolean canProvideInfo(ItemMachineUpgrade.UpgradeType type, int level, boolean extendedInfo) {
      return type == ItemMachineUpgrade.UpgradeType.SPEED || type == ItemMachineUpgrade.UpgradeType.POWER || type == ItemMachineUpgrade.UpgradeType.OVERDRIVE;
   }

   @Override
   public void provideInfo(ItemMachineUpgrade.UpgradeType type, int level, List<String> info, boolean extendedInfo) {
      info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.machine_exposure_chamber));
      if (type == ItemMachineUpgrade.UpgradeType.SPEED) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.delay", "-" + level * 25 + "%"));
         info.add(EnumChatFormatting.RED + I18nUtil.resolveKey("upgrade.consumption", "+" + level * 50 + "%"));
      }

      if (type == ItemMachineUpgrade.UpgradeType.POWER) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.consumption", "-" + (100 - 100 / (level + 1)) + "%"));
         info.add(EnumChatFormatting.RED + I18nUtil.resolveKey("upgrade.delay", "+" + level * 50 + "%"));
      }

      if (type == ItemMachineUpgrade.UpgradeType.OVERDRIVE) {
         info.add((BobMathUtil.getBlink() ? EnumChatFormatting.RED : EnumChatFormatting.DARK_GRAY) + "YES");
      }
   }

   @Override
   public HashMap<ItemMachineUpgrade.UpgradeType, Integer> getValidUpgrades() {
      HashMap<ItemMachineUpgrade.UpgradeType, Integer> upgrades = new HashMap<>();
      upgrades.put(ItemMachineUpgrade.UpgradeType.SPEED, 3);
      upgrades.put(ItemMachineUpgrade.UpgradeType.POWER, 3);
      upgrades.put(ItemMachineUpgrade.UpgradeType.OVERDRIVE, 3);
      return upgrades;
   }
}
