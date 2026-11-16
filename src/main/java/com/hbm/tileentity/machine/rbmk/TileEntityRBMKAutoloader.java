package com.hbm.tileentity.machine.rbmk;

import com.hbm.blocks.machine.rbmk.RBMKBase;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.interfaces.ICopiable;
import com.hbm.inventory.container.ContainerRBMKAutoloader;
import com.hbm.inventory.gui.GUIRBMKAutoloader;
import com.hbm.items.machine.ItemRBMKRod;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class TileEntityRBMKAutoloader extends TileEntityMachineBase implements IGUIProvider, IControlReceiver, ICopiable {
   public double piston;
   public double renderPiston;
   public double lastPiston;
   private double syncPiston;
   private int turnProgress;
   private boolean isRetracting = true;
   private int delay = 0;
   public static double speed = 0.005;
   public int cycle = 50;
   private AudioWrapper audioLift;
   protected AxisAlignedBB aabb;

   public TileEntityRBMKAutoloader() {
      super(18);
   }

   @Override
   public String getName() {
      return "container.rbmkAutoloader";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.delay > 0) {
            this.delay--;
         }

         if (this.delay <= 0 && this.isRetracting && this.piston > 0.0) {
            this.piston = this.piston - speed;
            if (this.piston <= 0.0) {
               this.piston = 0.0;
               this.delay = 40;
            }
         }

         if (this.isRetracting && this.worldObj.getTotalWorldTime() % 20L == 0L && this.hasFuel() && this.hasSpace()) {
            Block below = this.worldObj.getBlock(this.xCoord, this.yCoord - 1, this.zCoord);
            if (below instanceof RBMKBase) {
               int[] pos = ((RBMKBase)below).findCore(this.worldObj, this.xCoord, this.yCoord - 1, this.zCoord);
               TileEntity tile = this.worldObj.getTileEntity(pos[0], pos[1], pos[2]);
               if (tile instanceof TileEntityRBMKRod) {
                  TileEntityRBMKRod rod = (TileEntityRBMKRod)tile;
                  if (rod.coldEnoughForAutoloader()
                     && (
                        rod.slots[0] == null
                           || rod.slots[0] != null
                              && rod.slots[0].getItem() instanceof ItemRBMKRod
                              && ItemRBMKRod.getEnrichment(rod.slots[0]) * 100.0 < this.cycle
                     )) {
                     this.isRetracting = false;
                  }
               }
            }
         }

         if (this.delay <= 0 && !this.isRetracting && this.piston < 1.0) {
            this.piston = this.piston + speed;
            if (this.piston >= 1.0) {
               this.piston = 1.0;
               this.delay = 40;
            }
         }

         if (!this.isRetracting && this.piston >= 1.0) {
            this.piston = 1.0;
            Block below = this.worldObj.getBlock(this.xCoord, this.yCoord - 1, this.zCoord);
            if (below instanceof RBMKBase) {
               int[] pos = ((RBMKBase)below).findCore(this.worldObj, this.xCoord, this.yCoord - 1, this.zCoord);
               TileEntity tile = this.worldObj.getTileEntity(pos[0], pos[1], pos[2]);
               if (tile instanceof TileEntityRBMKRod) {
                  TileEntityRBMKRod rod = (TileEntityRBMKRod)tile;
                  if (rod.slots[0] != null && this.hasSpace()) {
                     for (int i = 9; i < 18; i++) {
                        if (this.slots[i] == null) {
                           this.slots[i] = rod.slots[0].copy();
                           rod.slots[0] = null;
                           break;
                        }
                     }
                  }

                  if (rod.slots[0] == null) {
                     for (int ix = 0; ix < 9; ix++) {
                        ItemStack stack = this.slots[ix];
                        if (stack != null && stack.getItem() instanceof ItemRBMKRod && ItemRBMKRod.getEnrichment(stack) * 100.0 >= this.cycle) {
                           rod.slots[0] = stack.copy();
                           this.slots[ix] = null;
                           break;
                        }
                     }
                  }

                  this.isRetracting = true;
                  this.delay = 40;
               }
            }
         }

         this.networkPackNT(100);
      } else {
         this.lastPiston = this.renderPiston;
         if (this.turnProgress > 0) {
            this.renderPiston = this.renderPiston + (this.syncPiston - this.renderPiston) / this.turnProgress;
            this.turnProgress--;
         } else {
            this.renderPiston = this.syncPiston;
         }

         if (this.renderPiston > 0.01 && this.renderPiston < 0.99) {
            if (this.audioLift == null || !this.audioLift.isPlaying()) {
               this.audioLift = MainRegistry.proxy
                  .getLoopedSound("hbm:door.wgh_start", this.xCoord, this.yCoord, this.zCoord, this.getVolume(0.75F), 25.0F, 1.0F, 5);
               this.audioLift.startSound();
            }

            this.audioLift.updateVolume(this.getVolume(0.75F));
            this.audioLift.keepAlive();
         } else if (this.audioLift != null) {
            this.audioLift.stopSound();
            this.audioLift = null;
            MainRegistry.proxy.playSoundClient(this.xCoord, this.yCoord, this.zCoord, "hbm:door.wgh_stop", this.getVolume(2.0F), 1.0F);
         }

         if (this.renderPiston > 0.99) {
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "tower");
            data.setFloat("lift", 0.0F);
            data.setFloat("base", 0.25F);
            data.setFloat("max", 1.5F);
            data.setInteger("life", 70 + this.worldObj.rand.nextInt(30));
            data.setDouble("posX", this.xCoord + 0.5 + this.worldObj.rand.nextGaussian() * 0.125);
            data.setDouble("posZ", this.zCoord + 0.5 + this.worldObj.rand.nextGaussian() * 0.125);
            data.setDouble("posY", this.yCoord + 0.25);
            data.setBoolean("noWind", true);
            data.setFloat("alphaMod", 2.0F);
            data.setFloat("strafe", 0.05F);

            for (int ixx = 0; ixx < 3; ixx++) {
               MainRegistry.proxy.effectNT(data);
            }
         }
      }
   }

   public boolean hasFuel() {
      for (int i = 0; i < 9; i++) {
         ItemStack stack = this.slots[i];
         if (stack != null && stack.getItem() instanceof ItemRBMKRod && ItemRBMKRod.getEnrichment(stack) * 100.0 >= this.cycle) {
            return true;
         }
      }

      return false;
   }

   public boolean hasSpace() {
      for (int i = 9; i < 18; i++) {
         if (this.slots[i] == null) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeDouble(this.piston);
      buf.writeInt(this.cycle);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.syncPiston = buf.readDouble();
      this.cycle = buf.readInt();
      this.turnProgress = 2;
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack stack) {
      return stack.getItem() instanceof ItemRBMKRod && ItemRBMKRod.getEnrichment(stack) * 100.0 >= this.cycle && i < 9;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return this.piston <= 0.0 ? new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17} : new int[0];
   }

   @Override
   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return i >= 9;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.piston = nbt.getDouble("piston");
      this.isRetracting = nbt.getBoolean("ret");
      this.delay = nbt.getInteger("delay");
      this.cycle = nbt.getInteger("cycle");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setDouble("piston", this.piston);
      nbt.setBoolean("ret", this.isRetracting);
      nbt.setInteger("delay", this.delay);
      nbt.setInteger("cycle", this.cycle);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.aabb != null) {
         return this.aabb;
      } else {
         this.aabb = AxisAlignedBB.getBoundingBox(this.xCoord, this.yCoord, this.zCoord, this.xCoord + 1, this.yCoord + 9, this.zCoord + 1);
         return this.aabb;
      }
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("minus") && this.cycle > 5) {
         this.cycle -= 5;
      }

      if (data.hasKey("plus") && this.cycle < 95) {
         this.cycle += 5;
      }

      this.cycle = MathHelper.clamp_int(this.cycle, 5, 95);
      this.markChanged();
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerRBMKAutoloader(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIRBMKAutoloader(player.inventory, this);
   }

   @Override
   public NBTTagCompound getSettings(World world, int x, int y, int z) {
      NBTTagCompound data = new NBTTagCompound();
      data.setInteger("cycle", this.cycle);
      return data;
   }

   @Override
   public void pasteSettings(NBTTagCompound nbt, int index, World world, EntityPlayer player, int x, int y, int z) {
      if (nbt.hasKey("cycle")) {
         this.cycle = MathHelper.clamp_int(nbt.getInteger("cycle"), 5, 95);
      }
   }
}
