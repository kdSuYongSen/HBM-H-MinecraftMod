package com.hbm.tileentity.machine;

import api.hbm.tile.IInfoProviderEC;
import com.hbm.blocks.ModBlocks;
import com.hbm.config.MobConfig;
import com.hbm.handler.CompatHandler;
import com.hbm.handler.radiation.ChunkRadiationManager;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.container.ContainerReactorResearch;
import com.hbm.inventory.gui.GUIReactorResearch;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemPlateFuel;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.BufferUtil;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@Deprecated
@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityReactorResearch
   extends TileEntityMachineBase
   implements IControlReceiver,
   SimpleComponent,
   IGUIProvider,
   IInfoProviderEC,
   CompatHandler.OCComponent {
   @SideOnly(Side.CLIENT)
   public double lastLevel;
   public double level;
   public double speed = 0.04;
   public double targetLevel;
   public int heat;
   public byte water;
   public final int maxHeat = 50000;
   public int[] slotFlux = new int[12];
   public int totalFlux = 0;
   private static final int[] slot_io = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11};
   private static final HashMap<RecipesCommon.ComparableStack, ItemStack> fuelMap = new HashMap<>();

   public TileEntityReactorResearch() {
      super(12);
   }

   @Override
   public String getName() {
      return "container.reactorResearch";
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack itemStack) {
      return i < 12 && i <= 0 && itemStack.getItem().getClass() == ItemPlateFuel.class;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.heat = nbt.getInteger("heat");
      this.water = nbt.getByte("water");
      this.level = nbt.getDouble("level");
      this.targetLevel = nbt.getDouble("targetLevel");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("heat", this.heat);
      nbt.setByte("water", this.water);
      nbt.setDouble("level", this.level);
      nbt.setDouble("targetLevel", this.targetLevel);
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return slot_io;
   }

   @Override
   public boolean canExtractItem(int i, ItemStack stack, int j) {
      return i < 12 && i >= 0 && fuelMap.containsValue(stack);
   }

   @Override
   public void updateEntity() {
      this.rodControl();
      if (!this.worldObj.isRemote) {
         this.totalFlux = 0;
         if (this.level > 0.0) {
            this.reaction();
         }

         if (this.heat > 0) {
            this.water = this.getWater();
            if (this.water > 0) {
               this.heat = (int)(this.heat - this.heat * 0.07F * this.water / 12.0F);
            } else if (this.water == 0) {
               this.heat--;
            }

            if (this.heat < 0) {
               this.heat = 0;
            }
         }

         if (this.heat > 50000) {
            this.explode();
         }

         if (this.level > 0.0
            && this.heat > 0
            && (
               !this.blocksRad(this.xCoord + 1, this.yCoord + 1, this.zCoord)
                  || !this.blocksRad(this.xCoord - 1, this.yCoord + 1, this.zCoord)
                  || !this.blocksRad(this.xCoord, this.yCoord + 1, this.zCoord + 1)
                  || !this.blocksRad(this.xCoord, this.yCoord + 1, this.zCoord - 1)
            )) {
            float rad = this.heat / 50000.0F * 50.0F;
            ChunkRadiationManager.proxy.incrementRad(this.worldObj, this.xCoord, this.yCoord, this.zCoord, rad);
         }

         this.networkPackNT(150);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeInt(this.heat);
      buf.writeByte(this.water);
      buf.writeDouble(this.level);
      buf.writeDouble(this.targetLevel);
      BufferUtil.writeIntArray(buf, this.slotFlux);
      buf.writeInt(this.totalFlux);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.heat = buf.readInt();
      this.water = buf.readByte();
      this.level = buf.readDouble();
      this.targetLevel = buf.readDouble();
      this.slotFlux = BufferUtil.readIntArray(buf);
      this.totalFlux = buf.readInt();
   }

   public byte getWater() {
      byte water = 0;

      for (byte d = 0; d < 6; d++) {
         ForgeDirection dir = ForgeDirection.getOrientation(d);
         if (d < 2) {
            if (this.worldObj.getBlock(this.xCoord, this.yCoord + 1 + dir.offsetY * 2, this.zCoord).getMaterial() == Material.water) {
               water++;
            }
         } else {
            for (byte i = 0; i < 3; i++) {
               if (this.worldObj.getBlock(this.xCoord + dir.offsetX, this.yCoord + i, this.zCoord + dir.offsetZ).getMaterial() == Material.water) {
                  water++;
               }
            }
         }
      }

      return water;
   }

   public boolean isSubmerged() {
      return this.worldObj.getBlock(this.xCoord + 1, this.yCoord + 1, this.zCoord).getMaterial() == Material.water
         || this.worldObj.getBlock(this.xCoord, this.yCoord + 1, this.zCoord + 1).getMaterial() == Material.water
         || this.worldObj.getBlock(this.xCoord - 1, this.yCoord + 1, this.zCoord).getMaterial() == Material.water
         || this.worldObj.getBlock(this.xCoord, this.yCoord + 1, this.zCoord - 1).getMaterial() == Material.water;
   }

   private boolean blocksRad(int x, int y, int z) {
      Block b = this.worldObj.getBlock(x, y, z);
      if ((b == Blocks.water || b == Blocks.flowing_water) && this.worldObj.getBlockMetadata(x, y, z) == 0) {
         return true;
      } else {
         return b != ModBlocks.block_lead && b != ModBlocks.block_desh && b != ModBlocks.reactor_research && b != ModBlocks.machine_reactor_breeding
            ? b.getExplosionResistance(null) >= 100.0F
            : true;
      }
   }

   private int[] getNeighboringSlots(int id) {
      switch (id) {
         case 0:
            return new int[]{1, 5};
         case 1:
            return new int[]{0, 6};
         case 2:
            return new int[]{3, 7};
         case 3:
            return new int[]{2, 4, 8};
         case 4:
            return new int[]{3, 9};
         case 5:
            return new int[]{0, 6, 10};
         case 6:
            return new int[]{1, 5, 11};
         case 7:
            return new int[]{2, 8};
         case 8:
            return new int[]{3, 7, 9};
         case 9:
            return new int[]{4, 8};
         case 10:
            return new int[]{5, 11};
         case 11:
            return new int[]{6, 10};
         default:
            return null;
      }
   }

   private void reaction() {
      for (byte i = 0; i < 12; i++) {
         if (this.slots[i] == null) {
            this.slotFlux[i] = 0;
         } else if (this.slots[i].getItem() instanceof ItemPlateFuel) {
            ItemPlateFuel rod = (ItemPlateFuel)this.slots[i].getItem();
            int outFlux = rod.react(this.worldObj, this.slots[i], this.slotFlux[i]);
            this.heat += outFlux * 2;
            this.slotFlux[i] = 0;
            this.totalFlux += outFlux;
            int[] neighborSlots = this.getNeighboringSlots(i);
            if (ItemPlateFuel.getLifeTime(this.slots[i]) > rod.lifeTime) {
               this.slots[i] = fuelMap.get(new RecipesCommon.ComparableStack(this.slots[i])).copy();
            }

            for (byte j = 0; j < neighborSlots.length; j++) {
               this.slotFlux[neighborSlots[j]] = this.slotFlux[neighborSlots[j]] + (int)(outFlux * this.level);
            }
         } else {
            if (this.slots[i].getItem() == ModItems.meteorite_sword_bred) {
               this.slots[i] = new ItemStack(ModItems.meteorite_sword_irradiated);
            }

            this.slotFlux[i] = 0;
         }
      }
   }

   private void explode() {
      for (int i = 0; i < this.slots.length; i++) {
         this.slots[i] = null;
      }

      this.worldObj.setBlockToAir(this.xCoord, this.yCoord, this.zCoord);

      for (byte d = 0; d < 6; d++) {
         ForgeDirection dir = ForgeDirection.getOrientation(d);
         if (d < 2) {
            if (this.worldObj.getBlock(this.xCoord, this.yCoord + 1 + dir.offsetY * 2, this.zCoord).getMaterial() == Material.water) {
               this.worldObj.setBlockToAir(this.xCoord, this.yCoord + 1 + dir.offsetY * 2, this.zCoord);
            }
         } else {
            for (byte i = 0; i < 3; i++) {
               if (this.worldObj.getBlock(this.xCoord + dir.offsetX, this.yCoord + i, this.zCoord + dir.offsetZ).getMaterial() == Material.water) {
                  this.worldObj.setBlockToAir(this.xCoord + dir.offsetX, this.yCoord + i, this.zCoord + dir.offsetZ);
               }
            }
         }
      }

      this.worldObj.createExplosion(null, this.xCoord, this.yCoord, this.zCoord, 18.0F, true);
      this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, ModBlocks.deco_steel);
      this.worldObj.setBlock(this.xCoord, this.yCoord + 1, this.zCoord, ModBlocks.corium_block);
      this.worldObj.setBlock(this.xCoord, this.yCoord + 2, this.zCoord, ModBlocks.deco_steel);
      ChunkRadiationManager.proxy.incrementRad(this.worldObj, this.xCoord, this.yCoord, this.zCoord, 50.0F);
      if (MobConfig.enableElementals) {
         for (EntityPlayer player : this.worldObj
            .getEntitiesWithinAABB(
               EntityPlayer.class,
               AxisAlignedBB.getBoundingBox(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5)
                  .expand(100.0, 100.0, 100.0)
            )) {
            player.getEntityData().getCompoundTag("PlayerPersisted").setBoolean("radMark", true);
         }
      }
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return Vec3.createVectorHelper(this.xCoord - player.posX, this.yCoord - player.posY, this.zCoord - player.posZ).lengthVector() < 20.0;
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("level")) {
         this.setTarget(data.getDouble("level"));
      }

      this.markDirty();
   }

   public void setTarget(double target) {
      this.targetLevel = target;
   }

   public void rodControl() {
      if (this.worldObj.isRemote) {
         this.lastLevel = this.level;
      } else {
         if (this.level < this.targetLevel) {
            this.level = this.level + this.speed;
            if (this.level >= this.targetLevel) {
               this.level = this.targetLevel;
            }
         }

         if (this.level > this.targetLevel) {
            this.level = this.level - this.speed;
            if (this.level <= this.targetLevel) {
               this.level = this.targetLevel;
            }
         }
      }
   }

   public int[] getDisplayData() {
      return new int[]{this.totalFlux, (int)Math.round(this.heat * 2.0E-5 * 980.0 + 20.0)};
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "research_reactor";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getTemp(Context context, Arguments args) {
      return new Object[]{this.heat};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getLevel(Context context, Arguments args) {
      return new Object[]{this.level * 100.0};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getTargetLevel(Context context, Arguments args) {
      return new Object[]{this.targetLevel};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getFlux(Context context, Arguments args) {
      return new Object[]{this.totalFlux};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInfo(Context context, Arguments args) {
      return new Object[]{this.heat, this.level, this.targetLevel, this.totalFlux};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String[] methods() {
      return new String[]{"getTemp", "getLevel", "getTargetLevel", "getFlux", "getInfo"};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public Object[] invoke(String method, Context context, Arguments args) throws Exception {
      switch (method) {
         case "getTemp":
            return this.getTemp(context, args);
         case "getLevel":
            return this.getLevel(context, args);
         case "getTargetLevel":
            return this.getTargetLevel(context, args);
         case "getFlux":
            return this.getFlux(context, args);
         case "getInfo":
            return this.getInfo(context, args);
         default:
            throw new NoSuchMethodException();
      }
   }

   @Callback(
      direct = true,
      limit = 4
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setLevel(Context context, Arguments args) {
      double newLevel = args.checkDouble(0) / 100.0;
      this.targetLevel = MathHelper.clamp_double(newLevel, 0.0, 1.0);
      return new Object[0];
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerReactorResearch(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIReactorResearch(player.inventory, this);
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setDouble("heat", Math.round(this.heat * 2.0E-5 * 980.0 + 20.0));
      data.setInteger("flux", this.totalFlux);
      data.setInteger("water", this.water);
   }

   static {
      fuelMap.put(new RecipesCommon.ComparableStack(ModItems.plate_fuel_u233), new ItemStack(ModItems.waste_plate_u233, 1, 1));
      fuelMap.put(new RecipesCommon.ComparableStack(ModItems.plate_fuel_u235), new ItemStack(ModItems.waste_plate_u235, 1, 1));
      fuelMap.put(new RecipesCommon.ComparableStack(ModItems.plate_fuel_mox), new ItemStack(ModItems.waste_plate_mox, 1, 1));
      fuelMap.put(new RecipesCommon.ComparableStack(ModItems.plate_fuel_pu239), new ItemStack(ModItems.waste_plate_pu239, 1, 1));
      fuelMap.put(new RecipesCommon.ComparableStack(ModItems.plate_fuel_sa326), new ItemStack(ModItems.waste_plate_sa326, 1, 1));
      fuelMap.put(new RecipesCommon.ComparableStack(ModItems.plate_fuel_ra226be), new ItemStack(ModItems.waste_plate_ra226be, 1, 1));
      fuelMap.put(new RecipesCommon.ComparableStack(ModItems.plate_fuel_pu238be), new ItemStack(ModItems.waste_plate_pu238be, 1, 1));
   }
}
