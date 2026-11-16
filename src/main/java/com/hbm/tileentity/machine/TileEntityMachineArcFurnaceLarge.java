package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.UpgradeManagerNT;
import com.hbm.inventory.container.ContainerMachineArcFurnaceLarge;
import com.hbm.inventory.gui.GUIMachineArcFurnaceLarge;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.recipes.ArcFurnaceRecipes;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemArcElectrode;
import com.hbm.items.machine.ItemMachineUpgrade;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IUpgradeInfoProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.BobMathUtil;
import com.hbm.util.CrucibleUtil;
import com.hbm.util.ItemStackUtil;
import com.hbm.util.i18n.I18nUtil;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineArcFurnaceLarge extends TileEntityMachineBase implements IEnergyReceiverMK2, IControlReceiver, IGUIProvider, IUpgradeInfoProvider {
   public long power;
   public static final long maxPower = 2500000L;
   public boolean liquidMode = false;
   public float progress;
   public boolean isProgressing;
   public boolean hasMaterial;
   public int delay;
   public int upgrade;
   public float lid;
   public float prevLid;
   public int approachNum;
   public float syncLid;
   private AudioWrapper audioLid;
   private AudioWrapper audioProgress;
   public UpgradeManagerNT upgradeManager = new UpgradeManagerNT();
   public byte[] electrodes = new byte[3];
   public static final byte ELECTRODE_NONE = 0;
   public static final byte ELECTRODE_FRESH = 1;
   public static final byte ELECTRODE_USED = 2;
   public static final byte ELECTRODE_DEPLETED = 3;
   public static final int maxLiquid = MaterialShapes.BLOCK.q(128);
   public List<Mats.MaterialStack> liquids = new ArrayList<>();
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public int getMaxInputSize() {
      return this.upgrade == 0 ? 1 : (this.upgrade == 1 ? 4 : (this.upgrade == 2 ? 8 : 16));
   }

   public TileEntityMachineArcFurnaceLarge() {
      super(30);
   }

   @Override
   public String getName() {
      return "container.machineArcFurnaceLarge";
   }

   @Override
   public void setInventorySlotContents(int i, ItemStack stack) {
      super.setInventorySlotContents(i, stack);
      if (stack != null && stack.getItem() instanceof ItemMachineUpgrade && i == 4) {
         this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, "hbm:item.upgradePlug", 1.0F, 1.0F);
      }
   }

   @Override
   public void updateEntity() {
      this.upgradeManager.checkSlots(this, this.slots, 4, 4);
      this.upgrade = this.upgradeManager.getLevel(ItemMachineUpgrade.UpgradeType.SPEED);
      if (!this.worldObj.isRemote) {
         this.setupPowerPorts(this.getPorts());
         this.updateAllPorts();
         this.receivePower();
         this.power = Library.chargeTEFromItems(this.slots, 3, this.power, 2500000L);
         this.isProgressing = false;
         if (this.lid > 0.0F) {
            this.loadIngredients();
         }

         if (this.power > 0L) {
            boolean ingredients = this.hasIngredients();
            boolean electrodes = this.hasElectrodes();
            int consumption = (int)(1000.0 * Math.pow(5.0, this.upgrade));
            if (ingredients && electrodes && this.delay <= 0 && this.liquids.isEmpty()) {
               if (this.lid > 0.0F) {
                  this.lid = (float)(this.lid - 1.0 / (60.0 / (this.upgrade * 0.5 + 1.0)));
                  if (this.lid < 0.0F) {
                     this.lid = 0.0F;
                  }

                  this.progress = 0.0F;
               } else if (this.power >= consumption) {
                  int duration = 400 / (this.upgrade * 2 + 1);
                  this.progress += 1.0F / duration;
                  this.isProgressing = true;
                  this.power -= consumption;
                  if (this.progress >= 1.0F) {
                     this.process();
                     this.progress = 0.0F;
                     this.markDirty();
                     this.delay = (int)(120.0 / (this.upgrade * 0.5 + 1.0));
                     PollutionHandler.incrementPollution(this.worldObj, this.xCoord, this.yCoord, this.zCoord, PollutionHandler.PollutionType.SOOT, 10.0F);
                  }
               }
            } else {
               if (this.delay > 0) {
                  this.delay--;
               }

               this.progress = 0.0F;
               if (this.lid < 1.0F) {
                  this.lid = (float)(this.lid + 1.0 / (60.0 / (this.upgrade * 0.5 + 1.0)));
                  if (this.lid > 1.0F) {
                     this.lid = 1.0F;
                  }
               }
            }

            this.hasMaterial = ingredients;
         }

         this.decideElectrodeState();
         if (!this.hasMaterial) {
            this.hasMaterial = this.hasIngredients();
         }

         if (!this.liquids.isEmpty() && this.lid > 0.0F) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
            Vec3 impact = Vec3.createVectorHelper(0.0, 0.0, 0.0);
            Mats.MaterialStack didPour = CrucibleUtil.pourFullStack(
               this.worldObj,
               this.xCoord + 0.5 + dir.offsetX * 2.875,
               this.yCoord + 1.25,
               this.zCoord + 0.5 + dir.offsetZ * 2.875,
               6.0,
               true,
               this.liquids,
               MaterialShapes.INGOT.q(1),
               impact
            );
            if (didPour != null) {
               NBTTagCompound data = new NBTTagCompound();
               data.setString("type", "foundry");
               data.setInteger("color", didPour.material.moltenColor);
               data.setByte("dir", (byte)dir.ordinal());
               data.setFloat("off", 0.625F);
               data.setFloat("base", 0.625F);
               data.setFloat("len", Math.max(1.0F, this.yCoord + 1 - (float)(Math.ceil(impact.yCoord) - 0.875)));
               PacketThreading.createAllAroundThreadedPacket(
                  new AuxParticlePacketNT(data, this.xCoord + 0.5 + dir.offsetX * 2.875, this.yCoord + 1, this.zCoord + 0.5 + dir.offsetZ * 2.875),
                  new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord + 0.5, this.yCoord + 1, this.zCoord + 0.5, 50.0)
               );
            }
         }

         this.liquids.removeIf(o -> o.amount <= 0);
         this.networkPackNT(150);
      } else {
         this.prevLid = this.lid;
         if (this.approachNum > 0) {
            this.lid = this.lid + (this.syncLid - this.lid) / this.approachNum;
            this.approachNum--;
         } else {
            this.lid = this.syncLid;
         }

         if (this.lid == this.prevLid) {
            if (this.audioLid != null) {
               this.audioLid.stopSound();
               this.audioLid = null;
            }
         } else {
            if (this.audioLid == null || !this.audioLid.isPlaying()) {
               this.audioLid = MainRegistry.proxy
                  .getLoopedSound("hbm:door.wgh_start", this.xCoord, this.yCoord, this.zCoord, this.getVolume(0.75F), 15.0F, 1.0F, 5);
               this.audioLid.startSound();
            }

            this.audioLid.keepAlive();
         }

         if ((this.lid == 1.0F || this.lid == 0.0F) && this.lid != this.prevLid && (this.prevLid != 0.0F || this.lid != 1.0F)) {
            MainRegistry.proxy.playSoundClient(this.xCoord, this.yCoord, this.zCoord, "hbm:door.wgh_stop", this.getVolume(1.0F), 1.0F);
         }

         if (!this.isProgressing) {
            if (this.audioProgress != null) {
               this.audioProgress.stopSound();
               this.audioProgress = null;
            }
         } else {
            if (this.audioProgress == null || !this.audioProgress.isPlaying()) {
               this.audioProgress = MainRegistry.proxy
                  .getLoopedSound("hbm:block.electricHum", this.xCoord, this.yCoord, this.zCoord, this.getVolume(1.5F), 15.0F, 0.75F, 5);
               this.audioProgress.startSound();
            }

            this.audioProgress.updatePitch(0.75F);
            this.audioProgress.keepAlive();
         }

         if (this.lid != this.prevLid
            && this.lid > this.prevLid
            && (this.prevLid != 0.0F || this.lid != 1.0F)
            && MainRegistry.proxy.me().getDistance(this.xCoord + 0.5, this.yCoord + 4, this.zCoord + 0.5) < 50.0) {
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "tower");
            data.setFloat("lift", 0.01F);
            data.setFloat("base", 0.5F);
            data.setFloat("max", 2.0F);
            data.setInteger("life", 70 + this.worldObj.rand.nextInt(30));
            data.setDouble("posX", this.xCoord + 0.5 + this.worldObj.rand.nextGaussian() * 0.5);
            data.setDouble("posZ", this.zCoord + 0.5 + this.worldObj.rand.nextGaussian() * 0.5);
            data.setDouble("posY", this.yCoord + 4);
            data.setBoolean("noWind", true);
            data.setFloat("alphaMod", this.prevLid / this.lid);
            data.setInteger("color", 0);
            data.setFloat("strafe", 0.05F);

            for (int i = 0; i < 3; i++) {
               MainRegistry.proxy.effectNT(data);
            }
         }

         if (this.lid != this.prevLid
            && this.lid < this.prevLid
            && this.lid > 0.5F
            && this.hasMaterial
            && MainRegistry.proxy.me().getDistance(this.xCoord + 0.5, this.yCoord + 4, this.zCoord + 0.5) < 50.0
            && this.worldObj.rand.nextInt(5) == 0) {
            NBTTagCompound flame = new NBTTagCompound();
            flame.setString("type", "rbmkflame");
            flame.setDouble("posX", this.xCoord + 0.5 + this.worldObj.rand.nextGaussian() * 0.5);
            flame.setDouble("posZ", this.zCoord + 0.5 + this.worldObj.rand.nextGaussian() * 0.5);
            flame.setDouble("posY", this.yCoord + 2.75);
            flame.setInteger("maxAge", 50);

            for (int i = 0; i < 2; i++) {
               MainRegistry.proxy.effectNT(flame);
            }
         }
      }
   }

   public void loadIngredients() {
      boolean markDirty = false;

      for (int q = 25; q < 30; q++) {
         if (this.slots[q] != null) {
            ArcFurnaceRecipes.ArcFurnaceRecipe recipe = ArcFurnaceRecipes.getOutput(this.slots[q], this.liquidMode);
            if (recipe != null) {
               int max = this.getMaxInputSize();
               int recipeMax = this.liquidMode ? max : this.slots[q].getMaxStackSize() / recipe.solidOutput.stackSize;
               max = Math.min(max, recipeMax);

               for (int i = 5; i < 25; i++) {
                  if (this.slots[i] != null && this.slots[q].isItemEqual(this.slots[i]) && ItemStack.areItemStackTagsEqual(this.slots[q], this.slots[i])) {
                     int toMove = BobMathUtil.min(
                        this.slots[i].getMaxStackSize() - this.slots[i].stackSize, this.slots[q].stackSize, max - this.slots[i].stackSize
                     );
                     if (toMove > 0) {
                        this.decrStackSize(q, toMove);
                        this.slots[i].stackSize += toMove;
                        markDirty = true;
                     }

                     if (this.slots[q] == null) {
                        break;
                     }
                  }
               }

               if (this.slots[q] != null) {
                  for (int ix = 5; ix < 25; ix++) {
                     if (this.slots[ix] == null) {
                        int toMovex = Math.min(max, this.slots[q].stackSize);
                        this.slots[ix] = this.slots[q].copy();
                        this.slots[ix].stackSize = toMovex;
                        this.decrStackSize(q, toMovex);
                        markDirty = true;
                        if (this.slots[q] == null) {
                           break;
                        }
                     }
                  }
               }
            }
         }
      }

      if (markDirty) {
         this.markDirty();
      }
   }

   public void decideElectrodeState() {
      for (int i = 0; i < 3; i++) {
         if (this.slots[i] != null) {
            if (this.slots[i].getItem() == ModItems.arc_electrode_burnt) {
               this.electrodes[i] = 3;
               continue;
            }

            if (this.slots[i].getItem() == ModItems.arc_electrode) {
               if (!this.isProgressing && ItemArcElectrode.getDurability(this.slots[i]) <= 0) {
                  this.electrodes[i] = 1;
               } else {
                  this.electrodes[i] = 2;
               }
               continue;
            }
         }

         this.electrodes[i] = 0;
      }
   }

   public void process() {
      for (int i = 5; i < 25; i++) {
         if (this.slots[i] != null) {
            ArcFurnaceRecipes.ArcFurnaceRecipe recipe = ArcFurnaceRecipes.getOutput(this.slots[i], this.liquidMode);
            if (recipe != null) {
               if (!this.liquidMode && recipe.solidOutput != null) {
                  int amount = this.slots[i].stackSize;
                  this.slots[i] = recipe.solidOutput.copy();
                  this.slots[i].stackSize *= amount;
               }

               if (this.liquidMode && recipe.fluidOutput != null) {
                  while (this.slots[i] != null && this.slots[i].stackSize > 0) {
                     int liquid = getStackAmount(this.liquids);
                     int toAdd = getStackAmount(recipe.fluidOutput);
                     if (liquid + toAdd > maxLiquid) {
                        break;
                     }

                     this.decrStackSize(i, 1);

                     for (Mats.MaterialStack stack : recipe.fluidOutput) {
                        this.addToStack(stack);
                     }
                  }
               }
            }
         }
      }

      for (int ix = 0; ix < 3; ix++) {
         if (ItemArcElectrode.damage(this.slots[ix])) {
            this.slots[ix] = new ItemStack(ModItems.arc_electrode_burnt, 1, this.slots[ix].getItemDamage());
         }
      }
   }

   public boolean hasIngredients() {
      for (int i = 5; i < 25; i++) {
         if (this.slots[i] != null) {
            ArcFurnaceRecipes.ArcFurnaceRecipe recipe = ArcFurnaceRecipes.getOutput(this.slots[i], this.liquidMode);
            if (recipe != null) {
               if (this.liquidMode && recipe.fluidOutput != null) {
                  return true;
               }

               if (!this.liquidMode && recipe.solidOutput != null) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public boolean hasElectrodes() {
      for (int i = 0; i < 3; i++) {
         if (this.slots[i] == null || this.slots[i].getItem() != ModItems.arc_electrode) {
            return false;
         }
      }

      return true;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{0, 1, 2, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29};
   }

   @Override
   public boolean canInsertItem(int slot, ItemStack stack, int side) {
      if (slot < 3) {
         return stack.getItem() == ModItems.arc_electrode;
      } else if (slot >= 25) {
         ArcFurnaceRecipes.ArcFurnaceRecipe recipe = ArcFurnaceRecipes.getOutput(stack, this.liquidMode);
         return recipe != null;
      } else {
         return false;
      }
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      if (slot < 3) {
         return stack.getItem() == ModItems.arc_electrode;
      } else if (slot > 4) {
         ArcFurnaceRecipes.ArcFurnaceRecipe recipe = ArcFurnaceRecipes.getOutput(stack, this.liquidMode);
         if (recipe == null) {
            return false;
         } else {
            return this.liquidMode ? recipe.fluidOutput != null : recipe.solidOutput != null;
         }
      } else {
         return false;
      }
   }

   @Override
   public boolean canExtractItem(int slot, ItemStack stack, int side) {
      if (slot < 3) {
         return this.lid >= 1.0F && stack.getItem() != ModItems.arc_electrode;
      } else if (slot > 4 && slot < 25) {
         return this.lid > 0.0F && ArcFurnaceRecipes.getOutput(stack, this.liquidMode) == null;
      } else {
         return slot >= 25 ? ArcFurnaceRecipes.getOutput(stack, this.liquidMode) == null : false;
      }
   }

   public void addToStack(Mats.MaterialStack matStack) {
      for (Mats.MaterialStack mat : this.liquids) {
         if (mat.material == matStack.material) {
            mat.amount = mat.amount + matStack.amount;
            return;
         }
      }

      this.liquids.add(matStack.copy());
   }

   public ItemStack distributeInput(ItemStack is, boolean modulate) {
      if (is.stackSize == 0) {
         return null;
      } else if (is.getItem() == ModItems.arc_electrode) {
         for (int i = 0; i < 3; i++) {
            if (this.slots[i] == null) {
               ItemStack split = is.splitStack(1);
               if (modulate) {
                  this.setInventorySlotContents(i, split);
               }
            }

            if (is.stackSize == 0) {
               return null;
            }
         }

         return is;
      } else {
         ArcFurnaceRecipes.ArcFurnaceRecipe recipe = ArcFurnaceRecipes.getOutput(is, this.liquidMode);
         if (recipe != null) {
            int maxStackSize = this.liquidMode ? 64 : recipe.solidOutput.getMaxStackSize() / recipe.solidOutput.stackSize;
            maxStackSize = Math.min(maxStackSize, Math.min(is.getMaxStackSize(), this.getMaxInputSize()));

            for (int i = 5; i < 25; i++) {
               if (this.slots[i] == null) {
                  if (is.stackSize <= maxStackSize) {
                     if (modulate) {
                        this.slots[i] = is;
                     }

                     return null;
                  }

                  ItemStack split = is.splitStack(maxStackSize);
                  if (modulate) {
                     this.slots[i] = split;
                  }
               } else if (ItemStackUtil.areStacksCompatible(is, this.slots[i]) && this.slots[i].stackSize < maxStackSize) {
                  if (is.stackSize <= maxStackSize - this.slots[i].stackSize) {
                     if (modulate) {
                        this.slots[i].stackSize = this.slots[i].stackSize + is.stackSize;
                     }

                     return null;
                  }

                  is.splitStack(maxStackSize - this.slots[i].stackSize);
                  if (modulate) {
                     this.slots[i].stackSize = maxStackSize;
                  }
               }
            }
         }

         return is;
      }
   }

   public ItemStack collectRequested(ItemStack is, boolean modulate) {
      int req = is.stackSize;
      if (req == 0) {
         return null;
      } else {
         if (is.getItem() != ModItems.arc_electrode) {
            for (int i = 0; i < 3; i++) {
               if (this.slots[i] != null && ItemStackUtil.areStacksCompatible(is, this.slots[i])) {
                  if (req <= this.slots[i].stackSize) {
                     if (req < this.slots[i].stackSize) {
                        if (modulate) {
                           this.slots[i].stackSize -= req;
                        }

                        return is;
                     }

                     if (modulate) {
                        this.slots[i] = null;
                     }

                     return is;
                  }

                  req -= this.slots[i].stackSize;
                  if (modulate) {
                     this.slots[i] = null;
                  }
               }
            }
         }

         if (ArcFurnaceRecipes.getOutput(is, this.liquidMode) == null) {
            for (int ix = 5; ix < 25; ix++) {
               if (this.slots[ix] != null && ItemStackUtil.areStacksCompatible(is, this.slots[ix])) {
                  if (req <= this.slots[ix].stackSize) {
                     if (req < this.slots[ix].stackSize) {
                        if (modulate) {
                           this.slots[ix].stackSize -= req;
                        }

                        return is;
                     }

                     if (modulate) {
                        this.slots[ix] = null;
                     }

                     return is;
                  }

                  req -= this.slots[ix].stackSize;
                  if (modulate) {
                     this.slots[ix] = null;
                  }
               }
            }
         }

         is.stackSize -= req;
         return is.stackSize == 0 ? null : is;
      }
   }

   public ItemStack getAvailableItemFromSlot(int slot) {
      if (this.slots[slot] == null) {
         return null;
      } else if (slot < 3 && this.slots[slot].getItem() == ModItems.arc_electrode) {
         return null;
      } else if (slot > 4 && ArcFurnaceRecipes.getOutput(this.slots[slot], this.liquidMode) != null) {
         return null;
      } else {
         return slot != 3 && slot != 4 ? this.slots[slot] : null;
      }
   }

   public static int getStackAmount(List<Mats.MaterialStack> stack) {
      int amount = 0;

      for (Mats.MaterialStack mat : stack) {
         amount += mat.amount;
      }

      return amount;
   }

   public static int getStackAmount(Mats.MaterialStack[] stack) {
      int amount = 0;

      for (Mats.MaterialStack mat : stack) {
         amount += mat.amount;
      }

      return amount;
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 2 + rot.offsetX, this.yCoord, this.zCoord + dir.offsetZ * 2 + rot.offsetZ, dir),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 2 - rot.offsetX, this.yCoord, this.zCoord + dir.offsetZ * 2 - rot.offsetZ, dir),
            TilePort.PortDef.make(this.xCoord + rot.offsetX * 2 + dir.offsetX, this.yCoord, this.zCoord + rot.offsetZ * 2 + dir.offsetZ, rot),
            TilePort.PortDef.make(this.xCoord + rot.offsetX * 2 - dir.offsetX, this.yCoord, this.zCoord + rot.offsetZ * 2 - dir.offsetZ, rot),
            TilePort.PortDef.make(this.xCoord - rot.offsetX * 2 + dir.offsetX, this.yCoord, this.zCoord - rot.offsetZ * 2 + dir.offsetZ, rot.getOpposite()),
            TilePort.PortDef.make(this.xCoord - rot.offsetX * 2 - dir.offsetX, this.yCoord, this.zCoord - rot.offsetZ * 2 - dir.offsetZ, rot.getOpposite())
         };
      }

      return this.cachedPorts;
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeFloat(this.progress);
      buf.writeFloat(this.lid);
      buf.writeBoolean(this.isProgressing);
      buf.writeBoolean(this.liquidMode);
      buf.writeBoolean(this.hasMaterial);

      for (int i = 0; i < 3; i++) {
         buf.writeByte(this.electrodes[i]);
      }

      buf.writeShort(this.liquids.size());

      for (Mats.MaterialStack mat : this.liquids) {
         buf.writeInt(mat.material.id);
         buf.writeInt(mat.amount);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.progress = buf.readFloat();
      this.syncLid = buf.readFloat();
      this.isProgressing = buf.readBoolean();
      this.liquidMode = buf.readBoolean();
      this.hasMaterial = buf.readBoolean();

      for (int i = 0; i < 3; i++) {
         this.electrodes[i] = buf.readByte();
      }

      int mats = buf.readShort();
      this.liquids.clear();

      for (int i = 0; i < mats; i++) {
         this.liquids.add(new Mats.MaterialStack(Mats.matById.get(buf.readInt()), buf.readInt()));
      }

      if (this.syncLid != 0.0F && this.syncLid != 1.0F) {
         this.approachNum = 2;
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.liquidMode = nbt.getBoolean("liquidMode");
      this.progress = nbt.getFloat("progress");
      this.lid = nbt.getFloat("lid");
      this.delay = nbt.getInteger("delay");
      int count = nbt.getShort("count");
      this.liquids.clear();

      for (int i = 0; i < count; i++) {
         this.liquids.add(new Mats.MaterialStack(Mats.matById.get(nbt.getInteger("m" + i)), nbt.getInteger("a" + i)));
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setBoolean("liquidMode", this.liquidMode);
      nbt.setFloat("progress", this.progress);
      nbt.setFloat("lid", this.lid);
      nbt.setInteger("delay", this.delay);
      int count = this.liquids.size();
      nbt.setShort("count", (short)count);

      for (int i = 0; i < count; i++) {
         Mats.MaterialStack mat = this.liquids.get(i);
         nbt.setInteger("m" + i, mat.material.id);
         nbt.setInteger("a" + i, mat.amount);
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
      return 2500000L;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 3, this.yCoord, this.zCoord - 3, this.xCoord + 4, this.yCoord + 6, this.zCoord + 4);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineArcFurnaceLarge(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineArcFurnaceLarge(player.inventory, this);
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return this.isUseableByPlayer(player);
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.getBoolean("liquid")) {
         this.liquidMode = !this.liquidMode;
         this.markDirty();
      }
   }

   @Override
   public boolean canProvideInfo(ItemMachineUpgrade.UpgradeType type, int level, boolean extendedInfo) {
      return type == ItemMachineUpgrade.UpgradeType.SPEED;
   }

   @Override
   public void provideInfo(ItemMachineUpgrade.UpgradeType type, int level, List<String> info, boolean extendedInfo) {
      info.add(IUpgradeInfoProvider.getStandardLabel(ModBlocks.machine_arc_furnace));
      if (type == ItemMachineUpgrade.UpgradeType.SPEED) {
         info.add(EnumChatFormatting.GREEN + I18nUtil.resolveKey("upgrade.delay", "-" + (100 - 100 / (level * 2 + 1)) + "%"));
         info.add(EnumChatFormatting.RED + I18nUtil.resolveKey("upgrade.consumption", "+" + ((int)Math.pow(5.0, level) * 100 - 100) + "%"));
      }
   }

   @Override
   public HashMap<ItemMachineUpgrade.UpgradeType, Integer> getValidUpgrades() {
      HashMap<ItemMachineUpgrade.UpgradeType, Integer> upgrades = new HashMap<>();
      upgrades.put(ItemMachineUpgrade.UpgradeType.SPEED, 3);
      return upgrades;
   }
}
