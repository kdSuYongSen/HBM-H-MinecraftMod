package com.hbm.entity.item;

import com.hbm.inventory.RecipesCommon;
import com.hbm.items.ModItems;
import com.hbm.items.tool.ItemDrone;
import com.hbm.tileentity.network.TileEntityDroneDock;
import com.hbm.tileentity.network.TileEntityDroneProvider;
import com.hbm.tileentity.network.TileEntityDroneRequester;
import com.hbm.util.fauxpointtwelve.BlockPos;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;

public class EntityRequestDrone extends EntityDroneBase {
   public ItemStack heldItem;
   public List program = new ArrayList();
   int nextActionTimer = 0;

   @Override
   public void setTarget(double x, double y, double z) {
      this.targetX = x;
      this.targetY = y + 1.0;
      this.targetZ = z;
   }

   @Override
   public boolean hitByEntity(Entity attacker) {
      if (this.isDead) {
         return false;
      } else {
         if (attacker instanceof EntityPlayer && !this.worldObj.isRemote) {
            this.setDead();
            if (this.heldItem != null) {
               this.entityDropItem(this.heldItem, 1.0F);
            }

            this.entityDropItem(new ItemStack(ModItems.drone, 1, ItemDrone.EnumDroneType.REQUEST.ordinal()), 1.0F);
         }

         return false;
      }
   }

   public EntityRequestDrone(World world) {
      super(world);
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      if (!this.worldObj.isRemote && Vec3.createVectorHelper(this.motionX, this.motionY, this.motionZ).lengthVector() < 0.01) {
         if (this.nextActionTimer > 0) {
            this.nextActionTimer--;
         } else {
            if (this.program.isEmpty()) {
               this.setDead();
               this.entityDropItem(new ItemStack(ModItems.drone, 1, ItemDrone.EnumDroneType.REQUEST.ordinal()), 1.0F);
               return;
            }

            Object next = this.program.get(0);
            this.program.remove(0);
            if (next instanceof BlockPos) {
               BlockPos pos = (BlockPos)next;
               this.setTarget(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            } else if (next instanceof RecipesCommon.AStack && this.heldItem == null) {
               RecipesCommon.AStack aStack = (RecipesCommon.AStack)next;
               Vec3 pos = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
               Vec3 nextPos = Vec3.createVectorHelper(this.posX, this.posY - 4.0, this.posZ);
               MovingObjectPosition mop = this.worldObj.rayTraceBlocks(pos, nextPos);
               if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK) {
                  TileEntity tile = this.worldObj.getTileEntity(mop.blockX, mop.blockY, mop.blockZ);
                  if (tile instanceof TileEntityDroneProvider) {
                     TileEntityDroneProvider provider = (TileEntityDroneProvider)tile;

                     for (int i = 0; i < provider.slots.length; i++) {
                        ItemStack stack = provider.slots[i];
                        if (stack != null && aStack.matchesRecipe(stack, true)) {
                           this.heldItem = stack.copy();
                           this.setAppearance(1);
                           this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "hbm:item.unpack", 0.5F, 0.75F);
                           provider.slots[i] = null;
                           provider.markDirty();
                           break;
                        }
                     }
                  }
               }

               this.nextActionTimer = 5;
            } else if (next == EntityRequestDrone.DroneProgram.UNLOAD && this.heldItem != null) {
               Vec3 pos = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
               Vec3 nextPos = Vec3.createVectorHelper(this.posX, this.posY - 4.0, this.posZ);
               MovingObjectPosition mop = this.worldObj.rayTraceBlocks(pos, nextPos);
               if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK) {
                  TileEntity tile = this.worldObj.getTileEntity(mop.blockX, mop.blockY, mop.blockZ);
                  if (tile instanceof TileEntityDroneRequester) {
                     TileEntityDroneRequester requester = (TileEntityDroneRequester)tile;

                     for (int ix = 9; ix < 18; ix++) {
                        ItemStack stack = requester.slots[ix];
                        if (stack != null && stack.getItem() == this.heldItem.getItem() && stack.getItemDamage() == this.heldItem.getItemDamage()) {
                           int toTransfer = Math.min(stack.getMaxStackSize() - stack.stackSize, this.heldItem.stackSize);
                           requester.slots[ix].stackSize += toTransfer;
                           this.heldItem.stackSize -= toTransfer;
                        }
                     }

                     if (this.heldItem.stackSize <= 0) {
                        this.heldItem = null;
                     }

                     if (this.heldItem != null) {
                        for (int ixx = 9; ixx < 18; ixx++) {
                           if (requester.slots[ixx] == null) {
                              requester.slots[ixx] = this.heldItem.copy();
                              this.heldItem = null;
                              break;
                           }
                        }
                     }

                     if (this.heldItem == null) {
                        this.setAppearance(0);
                        this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "hbm:item.unpack", 0.5F, 0.75F);
                     }

                     requester.markDirty();
                  }
               }

               this.nextActionTimer = 5;
            } else if (next == EntityRequestDrone.DroneProgram.DOCK) {
               Vec3 pos = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
               Vec3 nextPos = Vec3.createVectorHelper(this.posX, this.posY - 4.0, this.posZ);
               MovingObjectPosition mop = this.worldObj.rayTraceBlocks(pos, nextPos);
               if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK) {
                  TileEntity tile = this.worldObj.getTileEntity(mop.blockX, mop.blockY, mop.blockZ);
                  if (tile instanceof TileEntityDroneDock) {
                     TileEntityDroneDock dock = (TileEntityDroneDock)tile;
                     ItemStack drone = new ItemStack(ModItems.drone, 1, ItemDrone.EnumDroneType.REQUEST.ordinal());

                     for (int ixxx = 0; ixxx < dock.slots.length; ixxx++) {
                        if (dock.slots[ixxx] == null) {
                           this.setDead();
                           if (this.heldItem != null && ixxx != 9 && dock.slots[ixxx + 1] == null) {
                              dock.slots[ixxx + 1] = this.heldItem.copy();
                           }

                           dock.slots[ixxx] = drone.copy();
                           this.worldObj.playSoundEffect(dock.xCoord + 0.5, dock.yCoord + 0.5, dock.zCoord + 0.5, "hbm:block.storageClose", 2.0F, 1.0F);
                           break;
                        }

                        if (dock.slots[ixxx].isItemEqual(drone) && dock.slots[ixxx].stackSize < 64) {
                           this.setDead();
                           if (this.heldItem != null && ixxx != 9 && dock.slots[ixxx + 1] == null) {
                              dock.slots[ixxx + 1] = this.heldItem.copy();
                           }

                           dock.slots[ixxx].stackSize++;
                           this.worldObj.playSoundEffect(dock.xCoord + 0.5, dock.yCoord + 0.5, dock.zCoord + 0.5, "hbm:block.storageClose", 2.0F, 1.0F);
                           break;
                        }
                     }
                  }
               }

               if (!this.isDead) {
                  this.setDead();
                  if (this.heldItem != null) {
                     this.entityDropItem(this.heldItem, 1.0F);
                  }

                  this.entityDropItem(new ItemStack(ModItems.drone, 1, ItemDrone.EnumDroneType.REQUEST.ordinal()), 1.0F);
               }
            }
         }
      }
   }

   @Override
   public double getSpeed() {
      return 0.625;
   }

   @Override
   protected void readEntityFromNBT(NBTTagCompound nbt) {
      super.readEntityFromNBT(nbt);
      if (nbt.hasKey("held")) {
         NBTTagCompound stack = nbt.getCompoundTag("held");
         this.heldItem = ItemStack.loadItemStackFromNBT(stack);
      }

      this.nextActionTimer = 5;
      this.dataWatcher.updateObject(10, nbt.getByte("app"));
      int size = nbt.getInteger("programSize");

      for (int i = 0; i < size; i++) {
         NBTTagCompound data = nbt.getCompoundTag("program" + i);
         String pType = data.getString("type");
         if ("pos".equals(pType)) {
            int[] pos = data.getIntArray("pos");
            this.program.add(new BlockPos(pos[0], pos[1], pos[2]));
         } else if ("unload".equals(pType)) {
            this.program.add(EntityRequestDrone.DroneProgram.UNLOAD);
         } else if ("dock".equals(pType)) {
            this.program.add(EntityRequestDrone.DroneProgram.DOCK);
         } else if ("comp".equals(pType)) {
            RecipesCommon.ComparableStack comp = new RecipesCommon.ComparableStack(Item.getItemById(nbt.getInteger("id")), 1, nbt.getInteger("meta"));
            this.program.add(comp);
         } else if ("dict".equals(pType)) {
            RecipesCommon.OreDictStack dict = new RecipesCommon.OreDictStack(nbt.getString("dict"));
            this.program.add(dict);
         }
      }
   }

   @Override
   protected void writeEntityToNBT(NBTTagCompound nbt) {
      super.writeEntityToNBT(nbt);
      if (this.heldItem != null) {
         NBTTagCompound stack = new NBTTagCompound();
         this.heldItem.writeToNBT(stack);
         nbt.setTag("held", stack);
      }

      nbt.setByte("app", this.dataWatcher.getWatchableObjectByte(10));
      int size = this.program.size();
      nbt.setInteger("programSize", size);

      for (int i = 0; i < size; i++) {
         NBTTagCompound data = new NBTTagCompound();
         Object p = this.program.get(i);
         if (p instanceof BlockPos) {
            BlockPos pos = (BlockPos)p;
            data.setString("type", "pos");
            data.setIntArray("pos", new int[]{pos.getX(), pos.getY(), pos.getZ()});
         } else if (p instanceof RecipesCommon.AStack) {
            if (p instanceof RecipesCommon.ComparableStack) {
               RecipesCommon.ComparableStack comp = (RecipesCommon.ComparableStack)p;
               data.setString("type", "comp");
               data.setInteger("id", Item.getIdFromItem(comp.item));
               data.setInteger("meta", comp.meta);
            } else {
               RecipesCommon.OreDictStack dict = (RecipesCommon.OreDictStack)p;
               data.setString("type", "dict");
               data.setString("dict", dict.name);
            }
         } else if (p == EntityRequestDrone.DroneProgram.UNLOAD) {
            data.setString("type", "unload");
         } else if (p == EntityRequestDrone.DroneProgram.DOCK) {
            data.setString("type", "dock");
         }

         nbt.setTag("program" + i, data);
      }
   }

   public static enum DroneProgram {
      UNLOAD,
      DOCK;
   }
}
