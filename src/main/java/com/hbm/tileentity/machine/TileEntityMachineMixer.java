package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.hbm.blocks.ModBlocks;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.container.ContainerMixer;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIMixer;
import com.hbm.inventory.recipes.MixerRecipes;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.lib.Library;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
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

public class TileEntityMachineMixer
   extends TileEntityMachineBase
   implements IControlReceiver,
   IGUIProvider,
   IEnergyReceiverMK2,
   IFluidStandardTransceiverMK2,
   IUpgradeInfoProvider,
   IFluidCopiable {
   public long power;
   public static final long maxPower = 10000L;
   public int progress;
   public int processTime;
   public int recipeIndex;
   public float rotation;
   public float prevRotation;
   public boolean wasOn = false;
   private int consumption = 50;
   public FluidTank[] tanks;
   public UpgradeManagerNT upgradeManager = new UpgradeManagerNT();
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB aabb;

   public TileEntityMachineMixer() {
      super(5);
      this.tanks = new FluidTank[3];
      this.tanks[0] = new FluidTank(Fluids.NONE, 16000);
      this.tanks[1] = new FluidTank(Fluids.NONE, 16000);
      this.tanks[2] = new FluidTank(Fluids.NONE, 24000);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.mixer(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.machineMixer";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, 10000L);
         this.tanks[2].setType(2, this.slots);
         this.upgradeManager.checkSlots(this, this.slots, 3, 4);
         int speedLevel = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED);
         int powerLevel = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.POWER);
         int overLevel = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.OVERDRIVE);
         this.consumption = 50;
         this.consumption += speedLevel * 150;
         this.consumption = (int)(this.consumption - this.consumption * powerLevel * 0.25);
         this.consumption *= overLevel * 3 + 1;
         this.wasOn = this.canProcess();
         if (this.wasOn) {
            this.progress++;
            this.power = this.power - this.getConsumption();
            this.processTime = this.processTime - this.processTime * speedLevel / 4;
            this.processTime /= overLevel + 1;
            if (this.processTime <= 0) {
               this.processTime = 1;
            }

            if (this.progress >= this.processTime) {
               this.process();
               this.progress = 0;
            }
         } else {
            this.progress = 0;
         }

         NBTTagCompound data = new NBTTagCompound();
         data.setLong("power", this.power);
         data.setInteger("processTime", this.processTime);
         data.setInteger("progress", this.progress);
         data.setInteger("recipe", this.recipeIndex);
         data.setBoolean("wasOn", this.wasOn);

         for (int i = 0; i < 3; i++) {
            this.tanks[i].writeToNBT(data, i + "");
         }

         this.networkPackNT(50);
      } else {
         this.prevRotation = this.rotation;
         if (this.wasOn) {
            this.rotation += 20.0F;
         }

         if (this.rotation >= 360.0F) {
            this.rotation -= 360.0F;
            this.prevRotation -= 360.0F;
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeInt(this.processTime);
      buf.writeInt(this.progress);
      buf.writeInt(this.recipeIndex);
      buf.writeBoolean(this.wasOn);

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].serialize(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.processTime = buf.readInt();
      this.progress = buf.readInt();
      this.recipeIndex = buf.readInt();
      this.wasOn = buf.readBoolean();

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].deserialize(buf);
      }
   }

   public boolean canProcess() {
      MixerRecipes.MixerRecipe[] recipes = MixerRecipes.getOutput(this.tanks[2].getTankType());
      if (recipes != null && recipes.length > 0) {
         this.recipeIndex %= recipes.length;
         MixerRecipes.MixerRecipe recipe = recipes[this.recipeIndex];
         if (recipe == null) {
            this.recipeIndex = 0;
            return false;
         } else {
            this.tanks[0].setTankType(recipe.input1 != null ? recipe.input1.type : Fluids.NONE);
            this.tanks[1].setTankType(recipe.input2 != null ? recipe.input2.type : Fluids.NONE);
            if (recipe.input1 != null && this.tanks[0].getFill() < recipe.input1.fill) {
               return false;
            } else if (recipe.input2 != null && this.tanks[1].getFill() < recipe.input2.fill) {
               return false;
            } else if (this.power < this.getConsumption()) {
               return false;
            } else if (recipe.output + this.tanks[2].getFill() > this.tanks[2].getMaxFill()) {
               return false;
            } else {
               if (recipe.solidInput != null) {
                  if (this.slots[1] == null) {
                     return false;
                  }

                  if (!recipe.solidInput.matchesRecipe(this.slots[1], true) || recipe.solidInput.stacksize > this.slots[1].stackSize) {
                     return false;
                  }
               }

               this.processTime = recipe.processTime;
               return true;
            }
         }
      } else {
         this.recipeIndex = 0;
         return false;
      }
   }

   protected void process() {
      MixerRecipes.MixerRecipe[] recipes = MixerRecipes.getOutput(this.tanks[2].getTankType());
      MixerRecipes.MixerRecipe recipe = recipes[this.recipeIndex % recipes.length];
      if (recipe.input1 != null) {
         this.tanks[0].setFill(this.tanks[0].getFill() - recipe.input1.fill);
      }

      if (recipe.input2 != null) {
         this.tanks[1].setFill(this.tanks[1].getFill() - recipe.input2.fill);
      }

      if (recipe.solidInput != null) {
         this.decrStackSize(1, recipe.solidInput.stacksize);
      }

      this.tanks[2].setFill(this.tanks[2].getFill() + recipe.output);
   }

   public int getConsumption() {
      return this.consumption;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int meta) {
      return new int[]{1};
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack itemStack) {
      MixerRecipes.MixerRecipe[] recipes = MixerRecipes.getOutput(this.tanks[2].getTankType());
      if (recipes != null && recipes.length > 0) {
         MixerRecipes.MixerRecipe recipe = recipes[this.recipeIndex % recipes.length];
         return recipe != null && recipe.solidInput != null ? recipe.solidInput.matchesRecipe(itemStack, true) : false;
      } else {
         return false;
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.progress = nbt.getInteger("progress");
      this.processTime = nbt.getInteger("processTime");
      this.recipeIndex = nbt.getInteger("recipe");

      for (int i = 0; i < 3; i++) {
         this.tanks[i].readFromNBT(nbt, i + "");
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setInteger("progress", this.progress);
      nbt.setInteger("processTime", this.processTime);
      nbt.setInteger("recipe", this.recipeIndex);

      for (int i = 0; i < 3; i++) {
         this.tanks[i].writeToNBT(nbt, i + "");
      }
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
      return 10000L;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tanks[2]};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0], this.tanks[1]};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMixer(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMixer(player.inventory, this);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.aabb != null) {
         return this.aabb;
      } else {
         this.aabb = AxisAlignedBB.getBoundingBox(this.xCoord, this.yCoord, this.zCoord, this.xCoord + 1, this.yCoord + 3, this.zCoord + 1);
         return this.aabb;
      }
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return player.getDistance(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) <= 16.0;
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("toggle")) {
         this.recipeIndex++;
      }
   }

   @Override
   public boolean canProvideInfo(ItemMachineUpgrade.UpgradeType type, int level, boolean extendedInfo) {
      return type == ItemMachineUpgrade.UpgradeType.SPEED || type == ItemMachineUpgrade.UpgradeType.POWER || type == ItemMachineUpgrade.UpgradeType.OVERDRIVE;
   }

   @Override
   public void provideInfo(ItemMachineUpgrade.UpgradeType type, int level, List<String> info, boolean extendedInfo) {
      info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.machine_mixer));
      if (type == ItemMachineUpgrade.UpgradeType.SPEED) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.delay", "-" + level * 25 + "%"));
         info.add(EnumChatFormatting.RED + I18nUtil.resolveKey("upgrade.consumption", "+" + level * 300 + "%"));
      }

      if (type == ItemMachineUpgrade.UpgradeType.POWER) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.consumption", "-" + level * 25 + "%"));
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
      upgrades.put(ItemMachineUpgrade.UpgradeType.OVERDRIVE, 6);
      return upgrades;
   }

   @Override
   public FluidTank getTankToPaste() {
      return this.tanks[2];
   }
}
