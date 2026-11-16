package com.hbm.tileentity.machine.oil;

import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.container.ContainerMachineOilWell;
import com.hbm.inventory.gui.GUIMachineOilWell;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.tileentity.IConfigurableMachine;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.TilePort;
import com.hbm.util.BobMathUtil;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.oredict.OreDictionary;

public class TileEntityMachinePumpjack extends TileEntityOilDrillBase {
   protected static int maxPower = 250000;
   protected static int consumption = 200;
   protected static int delay = 25;
   protected static int oilPerDepsoit = 750;
   protected static int gasPerDepositMin = 50;
   protected static int gasPerDepositMax = 250;
   protected static double drainChance = 0.025;
   public float rot = 0.0F;
   public float prevRot = 0.0F;
   public float speed = 0.0F;
   AxisAlignedBB bb = null;

   @Override
   public String getName() {
      return "container.pumpjack";
   }

   @Override
   public long getMaxPower() {
      return maxPower;
   }

   @Override
   public int getPowerReq() {
      return consumption;
   }

   @Override
   public int getDelay() {
      return delay;
   }

   @Override
   public void onDrill(int y) {
      Block b = this.worldObj.getBlock(this.xCoord, y, this.zCoord);
      ItemStack stack = new ItemStack(b);
      int[] ids = OreDictionary.getOreIDs(stack);
      int[] var5 = ids;
      int var6 = ids.length;

      for (int var7 = 0; var7 < var6; var7++) {
         Integer i = var5[var7];
         String name = OreDictionary.getOreName(i);
         if ("oreUranium".equals(name)) {
            for (int j = 2; j < 6; j++) {
               ForgeDirection dir = ForgeDirection.getOrientation(j);
               if (this.worldObj
                  .getBlock(this.xCoord + dir.offsetX, this.yCoord, this.zCoord + dir.offsetZ)
                  .isReplaceable(this.worldObj, this.xCoord + dir.offsetX, this.yCoord, this.zCoord + dir.offsetZ)) {
                  this.worldObj.setBlock(this.xCoord + dir.offsetX, this.yCoord, this.zCoord + dir.offsetZ, ModBlocks.gas_radon_dense);
               }
            }
         }

         if ("oreAsbestos".equals(name)) {
            for (int jx = 2; jx < 6; jx++) {
               ForgeDirection dir = ForgeDirection.getOrientation(jx);
               if (this.worldObj
                  .getBlock(this.xCoord + dir.offsetX, this.yCoord, this.zCoord + dir.offsetZ)
                  .isReplaceable(this.worldObj, this.xCoord + dir.offsetX, this.yCoord, this.zCoord + dir.offsetZ)) {
                  this.worldObj.setBlock(this.xCoord + dir.offsetX, this.yCoord, this.zCoord + dir.offsetZ, ModBlocks.gas_asbestos);
               }
            }
         }
      }
   }

   @Override
   public void updateEntity() {
      super.updateEntity();
      if (this.worldObj.isRemote) {
         this.prevRot = this.rot;
         if (this.indicator == 0) {
            this.rot = this.rot + this.speed;
         }

         if (this.rot >= 360.0F) {
            this.prevRot -= 360.0F;
            this.rot -= 360.0F;
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeFloat(this.indicator == 0 ? 5.0F + 2.0F * this.speedLevel + (this.overLevel - 1.0F) * 10.0F : 0.0F);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.speed = buf.readFloat();
   }

   @Override
   public void onSuck(int x, int y, int z) {
      this.tanks[0].setFill(this.tanks[0].getFill() + oilPerDepsoit);
      if (this.tanks[0].getFill() > this.tanks[0].getMaxFill()) {
         this.tanks[0].setFill(this.tanks[0].getMaxFill());
      }

      this.tanks[1].setFill(this.tanks[1].getFill() + gasPerDepositMin + this.worldObj.rand.nextInt(gasPerDepositMax - gasPerDepositMin + 1));
      if (this.tanks[1].getFill() > this.tanks[1].getMaxFill()) {
         this.tanks[1].setFill(this.tanks[1].getMaxFill());
      }

      if (this.worldObj.rand.nextDouble() < drainChance) {
         this.worldObj.setBlock(x, y, z, ModBlocks.ore_oil_empty);
      }
   }

   @Override
   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 7, this.yCoord, this.zCoord - 7, this.xCoord + 8, this.yCoord + 6, this.zCoord + 8);
      }

      return this.bb;
   }

   @Override
   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.DOWN);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + rot.offsetX * 2 + dir.offsetX * 1, this.yCoord, this.zCoord + rot.offsetZ * 2 + dir.offsetZ * 1, dir),
            TilePort.PortDef.make(
               this.xCoord + rot.offsetX * 2 - dir.offsetX * 1, this.yCoord, this.zCoord + rot.offsetZ * 2 - dir.offsetZ * 1, dir.getOpposite()
            ),
            TilePort.PortDef.make(this.xCoord + rot.offsetX * 4 + dir.offsetX * 1, this.yCoord, this.zCoord + rot.offsetZ * 4 + dir.offsetZ * 1, dir),
            TilePort.PortDef.make(
               this.xCoord + rot.offsetX * 4 - dir.offsetX * 1, this.yCoord, this.zCoord + rot.offsetZ * 4 - dir.offsetZ * 1, dir.getOpposite()
            )
         };
      }

      return this.cachedPorts;
   }

   @Override
   public String getConfigName() {
      return "pumpjack";
   }

   @Override
   public void readIfPresent(JsonObject obj) {
      maxPower = IConfigurableMachine.grab(obj, "I:powerCap", maxPower);
      consumption = IConfigurableMachine.grab(obj, "I:consumption", consumption);
      delay = IConfigurableMachine.grab(obj, "I:delay", delay);
      oilPerDepsoit = IConfigurableMachine.grab(obj, "I:oilPerDeposit", oilPerDepsoit);
      gasPerDepositMin = IConfigurableMachine.grab(obj, "I:gasPerDepositMin", gasPerDepositMin);
      gasPerDepositMax = IConfigurableMachine.grab(obj, "I:gasPerDepositMax", gasPerDepositMax);
      drainChance = IConfigurableMachine.grab(obj, "D:drainChance", drainChance);
   }

   @Override
   public void writeConfig(JsonWriter writer) throws IOException {
      writer.name("I:powerCap").value(maxPower);
      writer.name("I:consumption").value(consumption);
      writer.name("I:delay").value(delay);
      writer.name("I:oilPerDeposit").value(oilPerDepsoit);
      writer.name("I:gasPerDepositMin").value(gasPerDepositMin);
      writer.name("I:gasPerDepositMax").value(gasPerDepositMax);
      writer.name("D:drainChance").value(drainChance);
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineOilWell(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineOilWell(player.inventory, this);
   }

   @Override
   public void provideInfo(ItemMachineUpgrade.UpgradeType type, int level, List<String> info, boolean extendedInfo) {
      info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.machine_pumpjack));
      if (type == ItemMachineUpgrade.UpgradeType.SPEED) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.delay", "-" + level * 25 + "%"));
         info.add(EnumChatFormatting.RED + I18nUtil.resolveKey("upgrade.consumption", "+" + level * 25 + "%"));
      }

      if (type == ItemMachineUpgrade.UpgradeType.POWER) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.consumption", "-" + level * 25 + "%"));
         info.add(EnumChatFormatting.RED + I18nUtil.resolveKey("upgrade.delay", "+" + level * 10 + "%"));
      }

      if (type == ItemMachineUpgrade.UpgradeType.AFTERBURN) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.burn", level * 10, level * 50));
      }

      if (type == ItemMachineUpgrade.UpgradeType.OVERDRIVE) {
         info.add((BobMathUtil.getBlink() ? EnumChatFormatting.RED : EnumChatFormatting.DARK_GRAY) + "YES");
      }
   }
}
