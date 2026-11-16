package com.hbm.tileentity.machine;

import api.hbm.fluidmk2.IFluidStandardSenderMK2;
import com.hbm.config.VersatileConfig;
import com.hbm.hazard.HazardRegistry;
import com.hbm.hazard.HazardSystem;
import com.hbm.inventory.container.ContainerStorageDrum;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIStorageDrum;
import com.hbm.items.ModItems;
import com.hbm.items.special.ItemWasteLong;
import com.hbm.items.special.ItemWasteShort;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.ContaminationUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class TileEntityStorageDrum extends TileEntityMachineBase implements IFluidStandardSenderMK2, IBufPacketReceiver, IGUIProvider, IFluidCopiable {
   public FluidTank[] tanks = new FluidTank[2];
   private static final int[] slots_arr = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23};
   protected TilePort.PortDef[] cachedPorts;

   public TileEntityStorageDrum() {
      super(24);
      this.tanks[0] = new FluidTank(Fluids.WASTEFLUID, 16000);
      this.tanks[1] = new FluidTank(Fluids.WASTEGAS, 16000);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.around(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.storageDrum";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupFluidPorts(this.getPorts());
         this.updatePortFIFO();
         float rad = 0.0F;
         int liquid = 0;
         int gas = 0;

         for (int i = 0; i < 24; i++) {
            if (this.slots[i] != null) {
               Item item = this.slots[i].getItem();
               if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
                  rad += HazardSystem.getHazardLevelFromStack(this.slots[i], HazardRegistry.RADIATION);
               }

               int meta = this.slots[i].getItemDamage();
               if (item == ModItems.nuclear_waste_long && this.worldObj.rand.nextInt(VersatileConfig.getLongDecayChance()) == 0) {
                  ItemWasteLong.WasteClass wasteClass = ItemWasteLong.WasteClass.values()[ItemWasteLong.rectify(meta)];
                  liquid += wasteClass.liquid;
                  gas += wasteClass.gas;
                  this.slots[i] = new ItemStack(ModItems.nuclear_waste_long_depleted, 1, meta);
               }

               if (item == ModItems.nuclear_waste_long_tiny && this.worldObj.rand.nextInt(VersatileConfig.getLongDecayChance() / 10) == 0) {
                  ItemWasteLong.WasteClass wasteClass = ItemWasteLong.WasteClass.values()[ItemWasteLong.rectify(meta)];
                  liquid += wasteClass.liquid / 10;
                  gas += wasteClass.gas / 10;
                  this.slots[i] = new ItemStack(ModItems.nuclear_waste_long_depleted_tiny, 1, meta);
               }

               if (item == ModItems.nuclear_waste_short && this.worldObj.rand.nextInt(VersatileConfig.getShortDecayChance()) == 0) {
                  ItemWasteShort.WasteClass wasteClass = ItemWasteShort.WasteClass.values()[ItemWasteLong.rectify(meta)];
                  liquid += wasteClass.liquid;
                  gas += wasteClass.gas;
                  this.slots[i] = new ItemStack(ModItems.nuclear_waste_short_depleted, 1, meta);
               }

               if (item == ModItems.nuclear_waste_short_tiny && this.worldObj.rand.nextInt(VersatileConfig.getShortDecayChance() / 10) == 0) {
                  ItemWasteShort.WasteClass wasteClass = ItemWasteShort.WasteClass.values()[ItemWasteLong.rectify(meta)];
                  liquid += wasteClass.liquid / 10;
                  gas += wasteClass.gas / 10;
                  this.slots[i] = new ItemStack(ModItems.nuclear_waste_short_depleted_tiny, 1, meta);
               }

               if (item == ModItems.ingot_au198 && this.worldObj.rand.nextInt(VersatileConfig.getShortDecayChance() / 20) == 0) {
                  this.slots[i] = new ItemStack(ModItems.ingot_mercury, 1, meta);
               }

               if (item == ModItems.nugget_au198 && this.worldObj.rand.nextInt(VersatileConfig.getShortDecayChance() / 100) == 0) {
                  this.slots[i] = new ItemStack(ModItems.nugget_mercury, 1, meta);
               }

               if (item == ModItems.ingot_pb209 && this.worldObj.rand.nextInt(VersatileConfig.getShortDecayChance() / 10) == 0) {
                  this.slots[i] = new ItemStack(ModItems.ingot_bismuth, 1, meta);
               }

               if (item == ModItems.nugget_pb209 && this.worldObj.rand.nextInt(VersatileConfig.getShortDecayChance() / 50) == 0) {
                  this.slots[i] = new ItemStack(ModItems.nugget_bismuth, 1, meta);
               }

               if (item == ModItems.powder_sr90 && this.worldObj.rand.nextInt(VersatileConfig.getShortDecayChance() / 10) == 0) {
                  this.slots[i] = new ItemStack(ModItems.powder_zirconium, 1, meta);
               }

               if (item == ModItems.nugget_sr90 && this.worldObj.rand.nextInt(VersatileConfig.getShortDecayChance() / 50) == 0) {
                  this.slots[i] = new ItemStack(ModItems.nugget_zirconium, 1, meta);
               }
            }
         }

         this.tanks[0].setFill(this.tanks[0].getFill() + liquid);
         this.tanks[1].setFill(this.tanks[1].getFill() + gas);

         for (int ix = 0; ix < 2; ix++) {
            int overflow = Math.max(this.tanks[ix].getFill() - this.tanks[ix].getMaxFill(), 0);
            if (overflow > 0) {
               this.tanks[ix].setFill(this.tanks[ix].getFill() - overflow);
               this.tanks[ix].getTankType().onFluidRelease(this, this.tanks[ix], overflow);
            }
         }

         this.networkPackNT(25);
         if (rad > 0.0F) {
            this.radiate(this.worldObj, this.xCoord, this.yCoord, this.zCoord, rad);
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      this.tanks[0].serialize(buf);
      this.tanks[1].serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.tanks[0].deserialize(buf);
      this.tanks[1].deserialize(buf);
   }

   private void radiate(World world, int x, int y, int z, float rads) {
      double range = 32.0;

      for (EntityLivingBase e : world.getEntitiesWithinAABB(
         EntityLivingBase.class, AxisAlignedBB.getBoundingBox(x + 0.5, y + 0.5, z + 0.5, x + 0.5, y + 0.5, z + 0.5).expand(range, range, range)
      )) {
         Vec3 vec = Vec3.createVectorHelper(e.posX - (x + 0.5), e.posY + e.getEyeHeight() - (y + 0.5), e.posZ - (z + 0.5));
         double len = vec.lengthVector();
         vec = vec.normalize();
         float res = 0.0F;

         for (int i = 1; i < len; i++) {
            int ix = (int)Math.floor(x + 0.5 + vec.xCoord * i);
            int iy = (int)Math.floor(y + 0.5 + vec.yCoord * i);
            int iz = (int)Math.floor(z + 0.5 + vec.zCoord * i);
            res += world.getBlock(ix, iy, iz).getExplosionResistance(null);
         }

         if (res < 1.0F) {
            res = 1.0F;
         }

         float var20 = rads / res;
         var20 /= (float)(len * len);
         ContaminationUtil.contaminate(e, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.CREATIVE, var20);
      }
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack itemStack) {
      Item item = itemStack.getItem();
      return item == ModItems.nuclear_waste_long
         || item == ModItems.nuclear_waste_long_tiny
         || item == ModItems.nuclear_waste_short
         || item == ModItems.nuclear_waste_short_tiny
         || item == ModItems.ingot_au198;
   }

   @Override
   public boolean canInsertItem(int i, ItemStack itemStack, int j) {
      return this.isItemValidForSlot(i, itemStack);
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      Item item = itemStack.getItem();
      return item == ModItems.nuclear_waste_long_depleted
         || item == ModItems.nuclear_waste_long_depleted_tiny
         || item == ModItems.nuclear_waste_short_depleted
         || item == ModItems.nuclear_waste_short_depleted_tiny
         || item == ModItems.ingot_mercury;
   }

   @Override
   public int getInventoryStackLimit() {
      return 1;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return slots_arr;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.tanks[0].readFromNBT(nbt, "liquid");
      this.tanks[1].readFromNBT(nbt, "gas");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.tanks[0].writeToNBT(nbt, "liquid");
      this.tanks[1].writeToNBT(nbt, "gas");
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tanks[0], this.tanks[1]};
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerStorageDrum(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIStorageDrum(player.inventory, this);
   }

   @Override
   public FluidTank getTankToPaste() {
      return null;
   }
}
