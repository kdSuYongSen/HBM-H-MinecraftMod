package com.hbm.tileentity.machine;

import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import com.hbm.blocks.generic.BlockTallPlant;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.items.ModItems;
import com.hbm.lib.ModDamageSource;
import com.hbm.main.MainRegistry;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.TrackerUtil;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStem;
import net.minecraft.block.IGrowable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityTrackerEntry;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.IMob;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineThresher extends TileEntityLoadedBase implements IBufPacketReceiver, IFluidStandardReceiverMK2, IFluidCopiable {
   public FluidTank tank;
   public boolean isOn;
   public boolean isSuspended;
   public int delay;
   private int turnProgress;
   public float syncAngle;
   public float angle;
   public float prevAngle;
   private int state = 0;
   public float spin;
   public float lastSpin;
   private AudioWrapper audio;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityMachineThresher() {
      this.tank = new FluidTank(Fluids.WOODOIL, 100);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata()).getOpposite();
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{TilePort.PortDef.make(this.xCoord, this.yCoord, this.zCoord, rot, rot.getOpposite())};
      }

      return this.cachedPorts;
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupFluidPorts(this.getPorts());
         this.updatePortFIFO();
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata()).getOpposite();
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         if (!this.isSuspended && this.worldObj.getTotalWorldTime() % 20L == 0L) {
            if (this.tank.getFill() > 0) {
               this.tank.setFill(this.tank.getFill() - 1);
               this.isOn = true;
            } else {
               this.isOn = false;
            }
         }

         if (this.isOn && !this.isSuspended) {
            if (this.state == 0) {
               this.delay--;
               if (this.delay <= 0) {
                  this.state = 1;
               }
            }

            if (this.state == 1) {
               this.angle++;
               if (this.angle >= 82.5F) {
                  this.angle = 82.5F;
                  this.state = 2;
               }
            } else if (this.state == 2) {
               this.angle--;
               if (this.angle <= 0.0F) {
                  this.angle = 0.0F;
                  this.state = 0;
                  this.delay = 200 + this.worldObj.rand.nextInt(100);
               }
            }

            if (this.angle != 0.0F) {
               Vec3 pivot = Vec3.createVectorHelper(this.xCoord + 0.5 - dir.offsetX, this.yCoord + 0.5, this.zCoord + 0.5 - dir.offsetZ);
               Vec3 upperArm = Vec3.createVectorHelper(-dir.offsetX * 4, 0.0, -dir.offsetZ * 4);
               Vec3 lowerArm = Vec3.createVectorHelper(-dir.offsetX * 4, 0.0, -dir.offsetZ * 4);
               if (dir.offsetZ != 0) {
                  upperArm.rotateAroundX((float)Math.toRadians(82.5 - this.angle));
                  lowerArm.rotateAroundX((float)(-Math.toRadians(82.5 - this.angle)));
               }

               if (dir.offsetX != 0) {
                  upperArm.rotateAroundZ((float)Math.toRadians(82.5 - this.angle));
                  lowerArm.rotateAroundZ((float)(-Math.toRadians(82.5 - this.angle)));
               }

               Vec3 armTip = Vec3.createVectorHelper(-dir.offsetX * 2, 0.0, -dir.offsetZ * 2);
               double endX = pivot.xCoord + upperArm.xCoord + lowerArm.xCoord + armTip.xCoord;
               double endZ = pivot.zCoord + upperArm.zCoord + lowerArm.zCoord + armTip.zCoord;

               for (int i = -3; i <= 3; i++) {
                  int hitX = (int)Math.floor(endX + rot.offsetX * i);
                  int hitZ = (int)Math.floor(endZ + rot.offsetZ * i);
                  Block b = this.worldObj.getBlock(hitX, this.yCoord, hitZ);
                  int meta = this.worldObj.getBlockMetadata(hitX, this.yCoord, hitZ);
                  if (b.isNormalCube() && !canCut(b)) {
                     this.state = 2;
                     break;
                  }

                  if (b == Blocks.double_plant) {
                     if ((meta & 7) == 0 && this.worldObj.rand.nextInt(250) == 0) {
                        this.worldObj.playAuxSFX(2001, hitX, this.yCoord, hitZ, Block.getIdFromBlock(b) + (meta << 12));
                        this.dropItem(new ItemStack(Blocks.double_plant, 1, 0));
                     }

                     if ((meta & 7) == 2 && this.worldObj.rand.nextInt(100) == 0) {
                        this.worldObj.playAuxSFX(2001, hitX, this.yCoord, hitZ, Block.getIdFromBlock(b) + (meta << 12));
                        this.dropItem(new ItemStack(Items.wheat_seeds, 1, 0));
                     }
                  } else if (b instanceof BlockTallPlant) {
                     this.cutTallPlant(b, meta, hitX, this.yCoord, hitZ);
                  } else if (b == Blocks.reeds || b == Blocks.cactus) {
                     this.cutCane(b, hitX, this.yCoord, hitZ);
                  } else if (canCut(b) && !shouldIgnore(this.worldObj, hitX, this.yCoord, hitZ, b, meta)) {
                     this.cutCrop(b, meta, hitX, this.yCoord, hitZ);
                  }
               }

               for (EntityLivingBase e : this.worldObj
                  .getEntitiesWithinAABB(
                     EntityLivingBase.class,
                     AxisAlignedBB.getBoundingBox(endX, this.yCoord + 0.5, endZ, endX, this.yCoord + 0.5, endZ)
                        .expand(Math.abs(dir.offsetX * 0.5) + Math.abs(rot.offsetX * 4.5), 0.5, Math.abs(dir.offsetZ * 0.5) + Math.abs(rot.offsetZ * 4.5))
                  )) {
                  if (e.isEntityAlive() && e.attackEntityFrom(ModDamageSource.turbofan, 100.0F)) {
                     if (e instanceof IMob && !e.isEntityAlive()) {
                        this.dropItem(new ItemStack(ModItems.nitra_small));
                     }

                     this.worldObj.playSoundEffect(e.posX, e.posY, e.posZ, "mob.zombie.woodbreak", 2.0F, 0.95F + this.worldObj.rand.nextFloat() * 0.2F);
                     int count = Math.min((int)Math.ceil(e.getMaxHealth() / 4.0F), 250);
                     NBTTagCompound data = new NBTTagCompound();
                     data.setString("type", "vanillaburst");
                     data.setInteger("count", count * 4);
                     data.setDouble("motion", 0.1);
                     data.setString("mode", "blockdust");
                     data.setInteger("block", Block.getIdFromBlock(Blocks.redstone_block));
                     PacketThreading.createAllAroundThreadedPacket(
                        new AuxParticlePacketNT(data, e.posX, e.posY + e.height * 0.5, e.posZ), new TargetPoint(e.dimension, e.posX, e.posY, e.posZ, 50.0)
                     );
                  }
               }
            }
         }

         this.networkPackNT(100);
      } else {
         this.lastSpin = this.spin;
         if (this.isOn && !this.isSuspended) {
            if (this.angle > 0.0F) {
               this.spin += 15.0F;
            }

            ForgeDirection dirx = ForgeDirection.getOrientation(this.getBlockMetadata()).getOpposite();
            ForgeDirection rotx = dirx.getRotation(ForgeDirection.UP);
            this.worldObj
               .spawnParticle(
                  "smoke",
                  this.xCoord + 0.5 + dirx.offsetX * 0.8125 + rotx.offsetX * 0.375,
                  this.yCoord + 1.5625,
                  this.zCoord + 0.5 + dirx.offsetZ * 0.8125 + rotx.offsetZ * 0.375,
                  0.0,
                  0.0,
                  0.0
               );
         }

         if (this.isOn && !this.isSuspended && MainRegistry.proxy.me().getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) < 225.0) {
            if (this.audio == null) {
               this.audio = this.createAudioLoop();
               this.audio.startSound();
            } else if (!this.audio.isPlaying()) {
               this.audio = this.rebootAudio(this.audio);
            }

            this.audio.keepAlive();
            this.audio.updateVolume(this.getVolume(1.0F));
         } else if (this.audio != null) {
            this.audio.stopSound();
            this.audio = null;
         }

         if (this.spin >= 360.0F) {
            this.spin -= 360.0F;
            this.lastSpin -= 360.0F;
         }

         this.prevAngle = this.angle;
         if (this.turnProgress > 0) {
            double d0 = MathHelper.wrapAngleTo180_double((double)this.syncAngle - this.angle);
            this.angle = (float)(this.angle + d0 / this.turnProgress);
            this.turnProgress--;
         } else {
            this.angle = this.syncAngle;
         }
      }
   }

   @Override
   public AudioWrapper createAudioLoop() {
      return MainRegistry.proxy
         .getLoopedSound("hbm:block.engine", this.xCoord, this.yCoord, this.zCoord, 1.0F, 10.0F, 1.0F + this.worldObj.rand.nextFloat() * 0.1F, 10);
   }

   @Override
   public void onChunkUnload() {
      if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   @Override
   public void invalidate() {
      super.invalidate();
      if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   public static boolean canCut(Block b) {
      if (b instanceof IGrowable) {
         return true;
      } else {
         return b == Blocks.nether_wart ? true : b == Blocks.melon_block || b == Blocks.pumpkin;
      }
   }

   public static boolean shouldIgnore(World world, int x, int y, int z, Block b, int meta) {
      if (b instanceof BlockStem) {
         return true;
      } else if (b == Blocks.nether_wart) {
         return meta < 3;
      } else {
         return b instanceof IGrowable ? ((IGrowable)b).func_149851_a(world, x, y, z, world.isRemote) : false;
      }
   }

   protected void cutTallPlant(Block b, int meta, int x, int y, int z) {
      if (meta <= 7) {
         if (this.worldObj.getBlock(x, ++y, z) != b) {
            return;
         }

         meta = this.worldObj.getBlockMetadata(x, y, z);
      }

      if (meta != BlockTallPlant.EnumTallFlower.CD2.ordinal() + 8 && meta != BlockTallPlant.EnumTallFlower.CD3.ordinal() + 8) {
         this.worldObj.playAuxSFX(2001, x, y, z, Block.getIdFromBlock(b) + (meta << 12));

         for (ItemStack drop : b.getDrops(this.worldObj, x, y, z, meta, 0)) {
            this.dropItem(drop);
         }

         this.worldObj.setBlock(x, y, z, Blocks.air);
      }
   }

   protected void cutCane(Block target, int x, int y, int z) {
      int offset = this.worldObj.getBlock(x, y - 1, z) == target ? -1 : 0;

      for (int i = 2 + offset; i > 0 + offset; i--) {
         Block b = this.worldObj.getBlock(x, y + i, z);
         int meta = this.worldObj.getBlockMetadata(x, y + i, z);
         this.worldObj.playAuxSFX(2001, x, y + i, z, Block.getIdFromBlock(b) + (meta << 12));

         for (ItemStack drop : b.getDrops(this.worldObj, x, y + i, z, meta, 0)) {
            this.dropItem(drop);
         }

         this.worldObj.setBlock(x, y + i, z, Blocks.air);
      }
   }

   protected void cutCrop(Block b, int meta, int x, int y, int z) {
      Block soil = this.worldObj.getBlock(x, y - 1, z);
      this.worldObj.playAuxSFX(2001, x, y, z, Block.getIdFromBlock(b) + (meta << 12));
      Block replacementBlock = Blocks.air;
      int replacementMeta = 0;
      if (!this.worldObj.isRemote && !this.worldObj.restoringBlockSnapshots) {
         ArrayList<ItemStack> drops = b.getDrops(this.worldObj, x, y, z, meta, 0);
         boolean replanted = false;

         for (ItemStack drop : drops) {
            if (!replanted && drop.getItem() instanceof IPlantable) {
               IPlantable seed = (IPlantable)drop.getItem();
               if (soil.canSustainPlant(this.worldObj, x, y - 1, z, ForgeDirection.UP, seed)) {
                  replacementBlock = seed.getPlant(this.worldObj, x, y, z);
                  replacementMeta = seed.getPlantMetadata(this.worldObj, x, y, z);
                  replanted = true;
                  drop.stackSize--;
               }
            }

            this.dropItem(drop);
         }

         if (b == Blocks.wheat && !replanted) {
            replacementBlock = b;
            replacementMeta = 0;
            replanted = true;
         }
      }

      this.worldObj.setBlock(x, y, z, replacementBlock, replacementMeta, 3);
   }

   protected void dropItem(ItemStack drop) {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata());
      double spawnX = this.xCoord + 0.5 - dir.offsetX * 0.75;
      double spawnZ = this.zCoord + 0.5 - dir.offsetZ * 0.75;
      EntityItem entityItem = new EntityItem(this.worldObj, spawnX, this.yCoord, spawnZ, drop);
      entityItem.delayBeforeCanPickup = 10;
      this.worldObj.spawnEntityInWorld(entityItem);
      entityItem.motionX = dir.offsetX * -0.2 + 0.2;
      entityItem.motionZ = dir.offsetZ * -0.2;
      EntityTrackerEntry entry = TrackerUtil.getTrackerEntry((WorldServer)this.worldObj, entityItem.getEntityId());
      entry.func_151259_a(new S12PacketEntityVelocity(entityItem.getEntityId(), entityItem.motionX, entityItem.motionY, entityItem.motionZ));
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeBoolean(this.isOn);
      buf.writeBoolean(this.isSuspended);
      buf.writeFloat(this.angle);
      this.tank.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.isOn = buf.readBoolean();
      this.isSuspended = buf.readBoolean();
      this.syncAngle = buf.readFloat();
      this.turnProgress = 3;
      this.tank.deserialize(buf);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.isOn = nbt.getBoolean("isOn");
      this.isSuspended = nbt.getBoolean("isSuspended");
      this.angle = nbt.getFloat("angle");
      this.state = nbt.getInteger("state");
      this.tank.readFromNBT(nbt, "t");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("isOn", this.isOn);
      nbt.setBoolean("isSuspended", this.isSuspended);
      nbt.setFloat("angle", this.angle);
      nbt.setInteger("state", this.state);
      this.tank.writeToNBT(nbt, "t");
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tank};
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 10, this.yCoord, this.zCoord - 10, this.xCoord + 11, this.yCoord + 7, this.zCoord + 11);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public FluidTank getTankToPaste() {
      return this.tank;
   }
}
