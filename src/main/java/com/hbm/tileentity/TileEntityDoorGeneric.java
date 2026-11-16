package com.hbm.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.generic.BlockDoorGeneric;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.render.anim.HbmAnimations;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.machine.TileEntityLockableBase;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.Rotation;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityDoorGeneric extends TileEntityLockableBase {
   public static final byte STATE_CLOSED = 0;
   public static final byte STATE_OPEN = 1;
   public static final byte STATE_CLOSING = 2;
   public static final byte STATE_OPENING = 3;
   public byte state = 0;
   protected DoorDecl doorType;
   public int openTicks = 0;
   public long animStartTime = 0L;
   public int redstonePower;
   public boolean shouldUseBB = false;
   private byte skinIndex = 0;
   public Set<BlockPos> activatedBlocks = new HashSet<>(4);
   private AudioWrapper audio;
   private AudioWrapper audio2;
   public HbmAnimations.Animation currentAnimation;

   public void updateEntity() {
      if (this.getBlockMetadata() >= 12) {
         if (this.getDoorType() == null) {
            this.invalidate();
         } else {
            if (this.getDoorType().onDoorUpdate() != null) {
               this.getDoorType().onDoorUpdate().accept(this);
            }

            if (this.state == 3) {
               this.openTicks++;
               if (this.openTicks >= this.getDoorType().timeToOpen()) {
                  this.openTicks = this.getDoorType().timeToOpen();
               }
            } else if (this.state == 2) {
               this.openTicks--;
               if (this.openTicks <= 0) {
                  this.openTicks = 0;
               }
            }

            if (!this.worldObj.isRemote) {
               BlockPos pos = new BlockPos(this);
               int[][] ranges = this.getDoorType().getDoorOpenRanges();
               ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
               if (this.state == 3) {
                  for (int i = 0; i < ranges.length; i++) {
                     int[] range = ranges[i];
                     BlockPos startPos = new BlockPos(range[0], range[1], range[2]);
                     float time = this.getDoorType().getDoorRangeOpenTime(this.openTicks, i);

                     for (int j = 0; j < Math.abs(range[3]) && !((float)j / Math.abs(range[3] - 1) > time); j++) {
                        for (int k = 0; k < range[4]; k++) {
                           BlockPos add = new BlockPos(0, 0, 0);
                           switch (range[5]) {
                              case 0:
                                 add = new BlockPos(0, k, (int)Math.signum((float)range[3]) * j);
                                 break;
                              case 1:
                                 add = new BlockPos(k, (int)Math.signum((float)range[3]) * j, 0);
                                 break;
                              case 2:
                                 add = new BlockPos((int)Math.signum((float)range[3]) * j, k, 0);
                           }

                           Rotation r = Rotation.getBlockRotation(dir);
                           if (dir == Library.POS_X || dir == Library.NEG_X) {
                              r = r.add(Rotation.CLOCKWISE_180);
                           }

                           BlockPos finalPos = startPos.add(add).rotate(r).add(pos);
                           if (finalPos.equals(pos)) {
                              this.shouldUseBB = false;
                           } else {
                              ((BlockDummyable)this.getBlockType()).makeExtra(this.worldObj, finalPos.getX(), finalPos.getY(), finalPos.getZ());
                           }
                        }
                     }
                  }
               } else if (this.state == 2) {
                  for (int i = 0; i < ranges.length; i++) {
                     int[] range = ranges[i];
                     BlockPos startPos = new BlockPos(range[0], range[1], range[2]);
                     float time = this.getDoorType().getDoorRangeOpenTime(this.openTicks, i);

                     for (int j = Math.abs(range[3]) - 1; j >= 0 && !((float)j / Math.abs(range[3] - 1) < time); j--) {
                        for (int k = 0; k < range[4]; k++) {
                           BlockPos add = new BlockPos(0, 0, 0);
                           switch (range[5]) {
                              case 0:
                                 add = new BlockPos(0, k, (int)Math.signum((float)range[3]) * j);
                                 break;
                              case 1:
                                 add = new BlockPos(k, (int)Math.signum((float)range[3]) * j, 0);
                                 break;
                              case 2:
                                 add = new BlockPos((int)Math.signum((float)range[3]) * j, k, 0);
                           }

                           Rotation rx = Rotation.getBlockRotation(dir);
                           if (dir == Library.POS_X || dir == Library.NEG_X) {
                              rx = rx.add(Rotation.CLOCKWISE_180);
                           }

                           BlockPos finalPos = startPos.add(add).rotate(rx).add(pos);
                           if (finalPos.equals(pos)) {
                              this.shouldUseBB = false;
                           } else {
                              ((BlockDummyable)this.getBlockType()).removeExtra(this.worldObj, finalPos.getX(), finalPos.getY(), finalPos.getZ());
                           }
                        }
                     }
                  }
               }

               if (this.state == 3 && this.openTicks == this.getDoorType().timeToOpen()) {
                  this.state = 1;
               }

               if (this.state == 2 && this.openTicks == 0) {
                  this.state = 0;
               }

               this.networkPackNT(100);
               if (this.redstonePower == -1 && this.state == 1) {
                  this.tryToggle(-1);
               } else if (this.redstonePower > 0 && this.state == 0) {
                  this.tryToggle(-1);
               }

               if (this.redstonePower == -1) {
                  this.redstonePower = 0;
               }
            }
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeByte(this.state);
      buf.writeByte(this.skinIndex);
      buf.writeBoolean(this.shouldUseBB);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.handleNewState(buf.readByte());
      this.skinIndex = buf.readByte();
      this.shouldUseBB = buf.readBoolean();
   }

   @Override
   public void onChunkUnload() {
      if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }

      if (this.audio2 != null) {
         this.audio2.stopSound();
         this.audio2 = null;
      }
   }

   public DoorDecl getDoorType() {
      if (this.doorType == null && this.getBlockType() instanceof BlockDoorGeneric) {
         this.doorType = ((BlockDoorGeneric)this.getBlockType()).type;
      }

      return this.doorType;
   }

   public boolean tryToggle(EntityPlayer player) {
      if (this.isLocked() && player == null) {
         return false;
      } else if (this.state == 0 && this.redstonePower > 0) {
         return false;
      } else if (this.state == 0) {
         if (!this.worldObj.isRemote && this.canAccess(player)) {
            this.state = 3;
         }

         return true;
      } else if (this.state == 1) {
         if (!this.worldObj.isRemote && this.canAccess(player)) {
            this.state = 2;
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean tryToggle(int passcode) {
      if (this.isLocked() && passcode != this.lock) {
         return false;
      } else if (this.state == 0) {
         if (!this.worldObj.isRemote) {
            this.state = 3;
         }

         return true;
      } else if (this.state == 1) {
         if (!this.worldObj.isRemote) {
            this.state = 2;
         }

         return true;
      } else {
         return false;
      }
   }

   @SideOnly(Side.CLIENT)
   public void handleNewState(byte state) {
      if (this.state != state) {
         DoorDecl doorType = this.getDoorType();
         if (this.state == 0 && state == 3) {
            if (this.audio != null) {
               this.audio.stopSound();
               this.audio.setKeepAlive(0);
            }

            if (doorType.getOpenSoundLoop() != null) {
               this.audio = MainRegistry.proxy
                  .getLoopedSound(doorType.getOpenSoundLoop(), this.xCoord, this.yCoord, this.zCoord, this.getVolume(), 10.0F, 1.0F);
               this.audio.startSound();
            }

            if (doorType.getOpenSoundStart() != null) {
               this.worldObj.playSound(this.xCoord, this.yCoord, this.zCoord, doorType.getOpenSoundStart(), this.getVolume(), 1.0F, false);
            }

            if (doorType.getSoundLoop2() != null) {
               if (this.audio2 != null) {
                  this.audio2.stopSound();
               }

               this.audio2 = MainRegistry.proxy.getLoopedSound(doorType.getSoundLoop2(), this.xCoord, this.yCoord, this.zCoord, this.getVolume(), 10.0F, 1.0F);
               this.audio2.startSound();
            }
         }

         if (this.state == 1 && state == 2) {
            if (this.audio != null) {
               this.audio.stopSound();
            }

            if (doorType.getCloseSoundLoop() != null) {
               this.audio = MainRegistry.proxy
                  .getLoopedSound(doorType.getCloseSoundLoop(), this.xCoord, this.yCoord, this.zCoord, this.getVolume(), 10.0F, 1.0F);
               this.audio.startSound();
            }

            if (doorType.getCloseSoundStart() != null) {
               this.worldObj.playSound(this.xCoord, this.yCoord, this.zCoord, doorType.getCloseSoundStart(), this.getVolume(), 1.0F, false);
            }

            if (doorType.getSoundLoop2() != null) {
               if (this.audio2 != null) {
                  this.audio2.stopSound();
               }

               this.audio2 = MainRegistry.proxy.getLoopedSound(doorType.getSoundLoop2(), this.xCoord, this.yCoord, this.zCoord, this.getVolume(), 10.0F, 1.0F);
               this.audio2.startSound();
            }
         }

         if (state == 1 || state == 0) {
            if (this.audio != null) {
               this.audio.stopSound();
               this.audio = null;
            }

            if (this.audio2 != null) {
               this.audio2.stopSound();
               this.audio2 = null;
            }
         }

         if (this.state == 3 && state == 1 && doorType.getOpenSoundEnd() != null) {
            this.worldObj.playSound(this.xCoord, this.yCoord, this.zCoord, doorType.getOpenSoundEnd(), this.getVolume(), 1.0F, false);
         }

         if (this.state == 2 && state == 0 && doorType.getCloseSoundEnd() != null) {
            this.worldObj.playSound(this.xCoord, this.yCoord, this.zCoord, doorType.getCloseSoundEnd(), this.getVolume(), 1.0F, false);
         }

         this.state = state;
         if (state == 3 || state == 2) {
            this.animStartTime = System.currentTimeMillis();
            this.currentAnimation = this.doorType.getSEDNAAnim(state, this.skinIndex);
         }
      }
   }

   public float getVolume() {
      return this.getVolume(this.doorType.getSoundVolume());
   }

   public int getSkinIndex() {
      return this.skinIndex;
   }

   public boolean cycleSkinIndex() {
      if (!this.getDoorType().hasSkins()) {
         return false;
      } else {
         this.skinIndex++;
         this.skinIndex = (byte)(this.skinIndex % this.getDoorType().getSkinCount());
         this.markDirty();
         return true;
      }
   }

   public void open() {
      if (this.state == 0) {
         this.state = 3;
      }
   }

   public void close() {
      if (this.state == 1) {
         this.state = 2;
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return INFINITE_EXTENT_AABB;
   }

   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public void readFromNBT(NBTTagCompound tag) {
      this.state = tag.getByte("state");
      this.openTicks = tag.getInteger("openTicks");
      this.animStartTime = tag.getInteger("animStartTime");
      this.redstonePower = tag.getInteger("redstoned");
      this.shouldUseBB = tag.getBoolean("shouldUseBB");
      this.skinIndex = tag.getByte("skin");
      NBTTagCompound activatedBlocks = tag.getCompoundTag("activatedBlocks");
      this.activatedBlocks.clear();

      for (int i = 0; i < activatedBlocks.func_150296_c().size() / 3; i++) {
         this.activatedBlocks.add(new BlockPos(activatedBlocks.getInteger("x" + i), activatedBlocks.getInteger("y" + i), activatedBlocks.getInteger("z" + i)));
      }

      super.readFromNBT(tag);
   }

   @Override
   public void writeToNBT(NBTTagCompound tag) {
      super.writeToNBT(tag);
      tag.setByte("state", this.state);
      tag.setInteger("openTicks", this.openTicks);
      tag.setLong("animStartTime", this.animStartTime);
      tag.setInteger("redstoned", this.redstonePower);
      tag.setBoolean("shouldUseBB", this.shouldUseBB);
      if (this.getDoorType().hasSkins()) {
         tag.setByte("skin", this.skinIndex);
      }

      NBTTagCompound activatedBlocks = new NBTTagCompound();
      int i = 0;

      for (BlockPos p : this.activatedBlocks) {
         activatedBlocks.setInteger("x" + i, p.getX());
         activatedBlocks.setInteger("y" + i, p.getY());
         activatedBlocks.setInteger("z" + i, p.getZ());
         i++;
      }

      tag.setTag("activatedBlocks", activatedBlocks);
   }

   public void validate() {
      super.validate();
   }

   @Override
   public void invalidate() {
      super.invalidate();
      if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }

      if (this.audio2 != null) {
         this.audio2.stopSound();
         this.audio2 = null;
      }
   }

   public void updateRedstonePower(int x, int y, int z) {
      BlockPos pos = new BlockPos(x, y, z);
      boolean powered = this.worldObj.isBlockIndirectlyGettingPowered(x, y, z);
      boolean contained = this.activatedBlocks.contains(pos);
      if (!contained && powered) {
         this.activatedBlocks.add(pos);
         if (this.redstonePower == -1) {
            this.redstonePower = 0;
         }

         this.redstonePower++;
      } else if (contained && !powered) {
         this.activatedBlocks.remove(pos);
         this.redstonePower--;
         if (this.redstonePower == 0) {
            this.redstonePower = -1;
         }
      }
   }
}
