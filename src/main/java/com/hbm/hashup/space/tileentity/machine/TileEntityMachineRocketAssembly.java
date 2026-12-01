// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityMachineRocketAssembly.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.handler.RocketStruct;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.hashup.space.inventory.SlotRocket;
import com.hbm.hashup.space.inventory.container.ContainerMachineRocketAssembly;
import com.hbm.hashup.space.inventory.gui.GUIMachineRocketAssembly;
import com.hbm.items.ISatChip;
import com.hbm.hashup.space.items.ItemVOTVdrive;
import com.hbm.hashup.space.items.weapon.ItemCustomRocket;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.hashup.space.util.SpaceMath;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.content.SpaceMachineBlocks;

public class TileEntityMachineRocketAssembly extends TileEntityMachineBase implements IGUIProvider, IControlReceiver, SlotRocket.IStage {
   public RocketStruct rocket;
   private int previousHeight = 0;
   private List<Integer> platforms = new ArrayList<>();
   private boolean platformFailed = false;
   public int currentStage;
   public boolean isBreaking;

   public TileEntityMachineRocketAssembly() {
      super(27);
   }

   @Override
   public String getName() {
      return "container.machineRocketAssembly";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         ItemStack fromStack = this.slots[this.slots.length - (5 - this.currentStage) * 2];
         ItemStack toStack = this.slots[this.slots.length - (5 - this.currentStage) * 2 + 1];
         ItemVOTVdrive.getTarget(fromStack, this.worldObj);
         ItemVOTVdrive.getTarget(toStack, this.worldObj);
         this.rocket = new RocketStruct(this.slots[0]);
         if (this.slots[0] != null && this.slots[0].getItem() instanceof ISatChip) {
            this.rocket.satFreq = ISatChip.getFreqS(this.slots[0]);
         }

         for (int i = 1; i < 15; i += 3) {
            if (this.slots[i] == null && this.slots[i + 1] == null && this.slots[i + 2] == null) {
               if (i + 3 >= 15 || this.slots[i + 3] == null && this.slots[i + 4] == null && this.slots[i + 5] == null) {
                  break;
               }

               this.slots[i] = this.slots[i + 3];
               this.slots[i + 1] = this.slots[i + 4];
               this.slots[i + 2] = this.slots[i + 5];
               this.slots[i + 3] = null;
               this.slots[i + 4] = null;
               this.slots[i + 5] = null;
            }

            this.rocket.addStage(this.slots[i], this.slots[i + 1], this.slots[i + 2]);
         }

         int height = (int)this.rocket.getHeight();
         if (height != this.previousHeight) {
            BlockDummyable.safeRem = true;

            for (int platform : this.platforms) {
               this.deletePlatform(platform);
            }

            this.platforms = new ArrayList<>();
            int maxHeight = Integer.MAX_VALUE;

            for (int h = 1; h < 256; h++) {
               Block block = this.worldObj.getBlock(this.xCoord, this.yCoord + h, this.zCoord);
               if (!block.isReplaceable(this.worldObj, this.xCoord, this.yCoord + h, this.zCoord) && block != SpaceMachineBlocks.machine_rocket_assembly) {
                  maxHeight = h;
                  break;
               }
            }

            double checkHeight = this.rocket.getHeight();
            if (this.rocket.capsule != null) {
               checkHeight -= this.rocket.capsule.height;
            }

            if (this.rocket.stages.size() > 0 && this.rocket.stages.get(0).thruster != null) {
               checkHeight -= this.rocket.stages.get(0).thruster.height;
            }

            if (checkHeight < maxHeight) {
               int targetHeight = 0;

               for (int i = 0; i < this.rocket.stages.size(); i++) {
                  RocketStruct.RocketStage stage = this.rocket.stages.get(i);
                  RocketStruct.RocketStage nextStage = i < this.rocket.stages.size() - 1 ? this.rocket.stages.get(i + 1) : null;
                  if (stage.fuselage != null) {
                     targetHeight = (int)(targetHeight + stage.fuselage.height * stage.getStack());
                  }

                  if (nextStage != null && nextStage.thruster != null) {
                     targetHeight = (int)(targetHeight + nextStage.thruster.height);
                  }

                  int platform = Math.round((float)targetHeight);
                  if (platform > 0) {
                     this.addPlatform(platform);
                     this.platforms.add(platform);
                  }
               }

               int meta = ForgeDirection.UP.ordinal();

               for (int i = 1; i < targetHeight + 1 && this.yCoord + i <= 255; i++) {
                  this.worldObj.setBlock(this.xCoord, this.yCoord + i, this.zCoord, SpaceMachineBlocks.machine_rocket_assembly, meta, 3);
                  this.worldObj.setBlock(this.xCoord - 4, this.yCoord + i, this.zCoord - 4, SpaceMachineBlocks.machine_rocket_assembly, meta, 3);
                  this.worldObj.setBlock(this.xCoord + 4, this.yCoord + i, this.zCoord - 4, SpaceMachineBlocks.machine_rocket_assembly, meta, 3);
                  this.worldObj.setBlock(this.xCoord - 4, this.yCoord + i, this.zCoord + 4, SpaceMachineBlocks.machine_rocket_assembly, meta, 3);
                  this.worldObj.setBlock(this.xCoord + 4, this.yCoord + i, this.zCoord + 4, SpaceMachineBlocks.machine_rocket_assembly, meta, 3);
               }

               for (int i = targetHeight + 1;
                  i < 256 && this.worldObj.getBlock(this.xCoord, this.yCoord + i, this.zCoord) == SpaceMachineBlocks.machine_rocket_assembly;
                  i++
               ) {
                  this.worldObj.setBlockToAir(this.xCoord, this.yCoord + i, this.zCoord);
               }

               for (int i = targetHeight + 1;
                  i < 256 && this.worldObj.getBlock(this.xCoord - 4, this.yCoord + i, this.zCoord - 4) == SpaceMachineBlocks.machine_rocket_assembly;
                  i++
               ) {
                  this.worldObj.setBlockToAir(this.xCoord - 4, this.yCoord + i, this.zCoord - 4);
               }

               for (int i = targetHeight + 1;
                  i < 256 && this.worldObj.getBlock(this.xCoord + 4, this.yCoord + i, this.zCoord - 4) == SpaceMachineBlocks.machine_rocket_assembly;
                  i++
               ) {
                  this.worldObj.setBlockToAir(this.xCoord + 4, this.yCoord + i, this.zCoord - 4);
               }

               for (int i = targetHeight + 1;
                  i < 256 && this.worldObj.getBlock(this.xCoord - 4, this.yCoord + i, this.zCoord + 4) == SpaceMachineBlocks.machine_rocket_assembly;
                  i++
               ) {
                  this.worldObj.setBlockToAir(this.xCoord - 4, this.yCoord + i, this.zCoord + 4);
               }

               for (int i = targetHeight + 1;
                  i < 256 && this.worldObj.getBlock(this.xCoord + 4, this.yCoord + i, this.zCoord + 4) == SpaceMachineBlocks.machine_rocket_assembly;
                  i++
               ) {
                  this.worldObj.setBlockToAir(this.xCoord + 4, this.yCoord + i, this.zCoord + 4);
               }

               this.platformFailed = false;
            } else {
               this.platformFailed = true;
            }

            BlockDummyable.safeRem = false;
            this.previousHeight = height;
         }

         if (this.platformFailed) {
            this.rocket.addIssue(EnumChatFormatting.RED + "VAB ceiling too low ");
         }

         this.networkPackNT(250);
      }
   }

   public void addPlatform(int height) {
      for (int x = -4; x <= 4; x++) {
         for (int z = -4; z <= 4; z++) {
            int meta = 0;
            if (x != -4 && x != 4 || z != -4 && z != 4) {
               if (x < 0) {
                  meta = ForgeDirection.WEST.ordinal();
               } else if (x > 0) {
                  meta = ForgeDirection.EAST.ordinal();
               } else if (z < 0) {
                  meta = ForgeDirection.NORTH.ordinal();
               } else {
                  if (z <= 0) {
                     continue;
                  }

                  meta = ForgeDirection.SOUTH.ordinal();
               }

               this.worldObj.setBlock(this.xCoord + x, this.yCoord + height, this.zCoord + z, SpaceMachineBlocks.machine_rocket_assembly, meta, 3);
            }
         }
      }
   }

   public void deletePlatform(int height) {
      for (int x = -4; x <= 4; x++) {
         for (int z = -4; z <= 4; z++) {
            if ((x != 0 || z != 0) && (x != -4 && x != 4 || z != -4 && z != 4)) {
               this.worldObj.setBlockToAir(this.xCoord + x, this.yCoord + height, this.zCoord + z);
            }
         }
      }
   }

   @Override
   public int getSizeInventory() {
      return this.isBreaking ? super.getSizeInventory() - 10 : super.getSizeInventory();
   }

   @Override
   public void serialize(ByteBuf buf) {
      this.rocket.writeToByteBuffer(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.rocket = RocketStruct.readFromByteBuffer(buf);
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setIntArray("platforms", SpaceMath.intCollectionToArray(this.platforms));
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.platforms = new ArrayList<>();

      for (int i : nbt.getIntArray("platforms")) {
         this.platforms.add(i);
      }
   }

   public void construct() {
      if (this.rocket.validate()) {
         this.slots[this.slots.length - 10 - 1] = ItemCustomRocket.build(this.rocket);

         for (int i = 0; i < this.slots.length - 10 - 1; i++) {
            this.slots[i] = null;
         }
      }
   }

   public boolean canDeconstruct() {
      RocketStruct rocket = ItemCustomRocket.get(this.slots[this.slots.length - 10 - 1]);
      if (rocket == null) {
         return false;
      } else {
         for (int i = 0; i < this.slots.length - 10 - 1; i++) {
            if (this.slots[i] != null) {
               return false;
            }
         }

         return true;
      }
   }

   public void deconstruct() {
      if (this.canDeconstruct()) {
         int satFreq = ISatChip.getFreqS(this.slots[this.slots.length - 10 - 1]);
         RocketStruct rocket = ItemCustomRocket.get(this.slots[this.slots.length - 10 - 1]);
         this.slots[0] = new ItemStack(rocket.capsule.part);
         if (this.slots[0].getItem() instanceof ISatChip) {
            ISatChip.setFreqS(this.slots[0], satFreq);
         }

         for (int i = 0; i < rocket.stages.size(); i++) {
            int o = i * 3;
            RocketStruct.RocketStage stage = rocket.stages.get(rocket.stages.size() - 1 - i);
            this.slots[o + 1] = new ItemStack(stage.fuselage.part, stage.fuselageCount);
            if (stage.fins != null) {
               this.slots[o + 2] = new ItemStack(stage.fins.part);
            }

            this.slots[o + 3] = new ItemStack(stage.thruster.part, stage.thrusterCount);
         }

         this.slots[this.slots.length - 10 - 1] = null;
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineRocketAssembly(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineRocketAssembly(player.inventory, this);
   }

   @Override
   public boolean isUseableByPlayer(EntityPlayer player) {
      return this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord) == this;
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   public void receiveControl(NBTTagCompound data) {
      if (data.getBoolean("construct")) {
         this.construct();
      }

      if (data.getBoolean("deconstruct")) {
         this.deconstruct();
      }
   }

   @Override
   public int getInventoryStackLimit() {
      return 8;
   }

   @Override
   public void setCurrentStage(int stage) {
      this.currentStage = stage;
   }

    @Override
    public void receiveControl(net.minecraft.entity.player.EntityPlayer player, NBTTagCompound data) {
        this.receiveControl(data);
    }

}
