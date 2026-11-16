package com.hbm.tileentity.machine;

import com.hbm.blocks.ModBlocks;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.container.ContainerFurnaceIron;
import com.hbm.inventory.gui.GUIFurnaceIron;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.module.ModuleBurnTime;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityFurnaceIron extends TileEntityMachineBase implements IGUIProvider, IUpgradeInfoProvider {
   public int maxBurnTime;
   public int burnTime;
   public boolean wasOn = false;
   public int progress;
   public int processingTime;
   public static final int baseTime = 160;
   public ModuleBurnTime burnModule;
   public UpgradeManagerNT upgradeManager = new UpgradeManagerNT();
   AxisAlignedBB bb = null;

   public TileEntityFurnaceIron() {
      super(5);
      this.burnModule = new ModuleBurnTime()
         .setLigniteTimeMod(1.25)
         .setCoalTimeMod(1.25)
         .setCokeTimeMod(1.5)
         .setSolidTimeMod(2.0)
         .setRocketTimeMod(2.0)
         .setBalefireTimeMod(2.0);
   }

   @Override
   public String getName() {
      return "container.furnaceIron";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.upgradeManager.checkSlots(this, this.slots, 4, 4);
         this.processingTime = 160 - 80 * this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED) / 3;
         this.wasOn = false;
         if (this.burnTime <= 0) {
            for (int i = 1; i < 3; i++) {
               if (this.slots[i] != null) {
                  int fuel = this.burnModule.getBurnTime(this.slots[i]);
                  if (fuel > 0) {
                     this.maxBurnTime = this.burnTime = fuel;
                     this.slots[i].stackSize--;
                     if (this.slots[i].stackSize == 0) {
                        this.slots[i] = this.slots[i].getItem().getContainerItem(this.slots[i]);
                     }
                     break;
                  }
               }
            }
         }

         if (this.canSmelt()) {
            this.wasOn = true;
            this.progress++;
            this.burnTime--;
            if (this.progress % 15 == 0 && !this.muffled) {
               this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "fire.fire", 1.0F, 0.5F + this.worldObj.rand.nextFloat() * 0.5F);
            }

            if (this.progress >= this.processingTime) {
               ItemStack result = FurnaceRecipes.smelting().getSmeltingResult(this.slots[0]);
               if (this.slots[3] == null) {
                  this.slots[3] = result.copy();
               } else {
                  this.slots[3].stackSize = this.slots[3].stackSize + result.stackSize;
               }

               this.decrStackSize(0, 1);
               this.progress = 0;
               this.markDirty();
            }

            if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
               PollutionHandler.incrementPollution(this.worldObj, this.xCoord, this.yCoord, this.zCoord, PollutionHandler.PollutionType.SOOT, 0.04F);
            }
         } else {
            this.progress = 0;
         }

         this.networkPackNT(50);
      } else if (this.progress > 0) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         double offset = this.progress % 2 == 0 ? 1.0 : 0.5;
         this.worldObj
            .spawnParticle(
               "smoke",
               this.xCoord + 0.5 - dir.offsetX * offset - rot.offsetX * 0.1875,
               this.yCoord + 2,
               this.zCoord + 0.5 - dir.offsetZ * offset - rot.offsetZ * 0.1875,
               0.0,
               0.01,
               0.0
            );
         if (this.progress % 5 == 0) {
            double rand = this.worldObj.rand.nextDouble();
            this.worldObj
               .spawnParticle(
                  "flame",
                  this.xCoord + 0.5 + dir.offsetX * 0.25 + rot.offsetX * rand,
                  this.yCoord + 0.25 + this.worldObj.rand.nextDouble() * 0.25,
                  this.zCoord + 0.5 + dir.offsetZ * 0.25 + rot.offsetZ * rand,
                  0.0,
                  0.0,
                  0.0
               );
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeInt(this.maxBurnTime);
      buf.writeInt(this.burnTime);
      buf.writeInt(this.progress);
      buf.writeInt(this.processingTime);
      buf.writeBoolean(this.wasOn);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.maxBurnTime = buf.readInt();
      this.burnTime = buf.readInt();
      this.progress = buf.readInt();
      this.processingTime = buf.readInt();
      this.wasOn = buf.readBoolean();
   }

   public boolean canSmelt() {
      if (this.burnTime <= 0) {
         return false;
      } else if (this.slots[0] == null) {
         return false;
      } else {
         ItemStack result = FurnaceRecipes.smelting().getSmeltingResult(this.slots[0]);
         if (result == null) {
            return false;
         } else if (this.slots[3] == null) {
            return true;
         } else {
            return !result.isItemEqual(this.slots[3]) ? false : result.stackSize + this.slots[3].stackSize <= this.slots[3].getMaxStackSize();
         }
      }
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int meta) {
      return new int[]{0, 1, 2, 3};
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack itemStack) {
      if (i == 0) {
         return FurnaceRecipes.smelting().getSmeltingResult(itemStack) != null;
      } else {
         return i < 3 ? this.burnModule.getBurnTime(itemStack) > 0 : false;
      }
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i == 3;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.maxBurnTime = nbt.getInteger("maxBurnTime");
      this.burnTime = nbt.getInteger("burnTime");
      this.progress = nbt.getInteger("progress");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("maxBurnTime", this.maxBurnTime);
      nbt.setInteger("burnTime", this.burnTime);
      nbt.setInteger("progress", this.progress);
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerFurnaceIron(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIFurnaceIron(player.inventory, this);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 3, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public boolean canProvideInfo(ItemMachineUpgrade.UpgradeType type, int level, boolean extendedInfo) {
      return type == ItemMachineUpgrade.UpgradeType.SPEED;
   }

   @Override
   public void provideInfo(ItemMachineUpgrade.UpgradeType type, int level, List<String> info, boolean extendedInfo) {
      info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.furnace_iron));
      if (type == ItemMachineUpgrade.UpgradeType.SPEED) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.delay", "-" + level * 50 / 3 + "%"));
      }
   }

   @Override
   public HashMap<ItemMachineUpgrade.UpgradeType, Integer> getValidUpgrades() {
      HashMap<ItemMachineUpgrade.UpgradeType, Integer> upgrades = new HashMap<>();
      upgrades.put(ItemMachineUpgrade.UpgradeType.SPEED, 3);
      return upgrades;
   }
}
