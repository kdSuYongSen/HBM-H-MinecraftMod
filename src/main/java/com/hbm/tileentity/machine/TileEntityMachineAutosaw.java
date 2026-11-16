package com.hbm.tileentity.machine;

import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockTallPlant;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.lib.ModDamageSource;
import com.hbm.main.MainRegistry;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.fauxpointtwelve.BlockPos;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineAutosaw extends TileEntityLoadedBase implements IBufPacketReceiver, IFluidStandardReceiverMK2, IFluidCopiable {
   private static final int MIN_DIST = 2;
   private static final int MAX_DIST = 9;
   private static final int FELL_HORIZONTAL_RANGE = 10;
   private static final int FELL_BFS_RADIUS = 19;
   private static final int FELL_VERTICAL_RANGE = 32;
   private static final int FELL_MAX_BASE_DEPTH = 16;
   private static final int[][] EIGHTEEN_DIRS = new int[][]{
      {1, 0, 0},
      {-1, 0, 0},
      {0, 1, 0},
      {0, -1, 0},
      {0, 0, 1},
      {0, 0, -1},
      {1, 1, 0},
      {1, -1, 0},
      {-1, 1, 0},
      {-1, -1, 0},
      {1, 0, 1},
      {1, 0, -1},
      {-1, 0, 1},
      {-1, 0, -1},
      {0, 1, 1},
      {0, 1, -1},
      {0, -1, 1},
      {0, -1, -1}
   };
   public static final HashSet<FluidType> acceptedFuels = new HashSet<>();
   public FluidTank tank;
   public boolean isOn;
   public boolean isSuspended;
   private int forceSkip;
   public float syncYaw;
   public float rotationYaw;
   public float prevRotationYaw;
   public float syncPitch;
   public float rotationPitch;
   public float prevRotationPitch;
   private int state = 0;
   private int turnProgress;
   public float spin;
   public float lastSpin;
   private AudioWrapper audio;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityMachineAutosaw() {
      this.tank = new FluidTank(Fluids.WOODOIL, 100);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.around(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupFluidPorts(this.getPorts());
         this.updatePortFIFO();
         if (!this.isSuspended && this.worldObj.getTotalWorldTime() % 20L == 0L) {
            if (this.tank.getFill() > 0) {
               this.tank.setFill(this.tank.getFill() - 1);
               this.isOn = true;
            } else {
               this.isOn = false;
            }
         }

         if (this.isOn && !this.isSuspended) {
            Vec3 pivot = Vec3.createVectorHelper(this.xCoord + 0.5, this.yCoord + 1.75, this.zCoord + 0.5);
            Vec3 upperArm = Vec3.createVectorHelper(0.0, 0.0, -4.0);
            upperArm.rotateAroundX((float)Math.toRadians(80.0F - this.rotationPitch));
            upperArm.rotateAroundY(-((float)Math.toRadians(this.rotationYaw)));
            Vec3 lowerArm = Vec3.createVectorHelper(0.0, 0.0, -4.0);
            lowerArm.rotateAroundX((float)(-Math.toRadians(80.0F - this.rotationPitch)));
            lowerArm.rotateAroundY(-((float)Math.toRadians(this.rotationYaw)));
            Vec3 armTip = Vec3.createVectorHelper(0.0, 0.0, -2.0);
            armTip.rotateAroundY(-((float)Math.toRadians(this.rotationYaw)));
            double cX = pivot.xCoord + upperArm.xCoord + lowerArm.xCoord + armTip.xCoord;
            double cY = pivot.yCoord;
            double cZ = pivot.zCoord + upperArm.zCoord + lowerArm.zCoord + armTip.zCoord;

            for (EntityLivingBase e : this.worldObj
               .getEntitiesWithinAABB(EntityLivingBase.class, AxisAlignedBB.getBoundingBox(cX - 1.0, cY - 0.25, cZ - 1.0, cX + 1.0, cY + 0.25, cZ + 1.0))) {
               if (e.isEntityAlive() && e.attackEntityFrom(ModDamageSource.turbofan, 100.0F)) {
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

            if (this.state == 0) {
               this.rotationYaw++;
               if (this.rotationYaw >= 360.0F) {
                  this.rotationYaw -= 360.0F;
               }

               if (this.forceSkip > 0) {
                  this.forceSkip--;
               } else {
                  double CUT_ANGLE = Math.toRadians(5.0);
                  double rotationYawRads = Math.toRadians((this.rotationYaw + 270.0F) % 360.0F);

                  label119:
                  for (int dx = -9; dx <= 9; dx++) {
                     for (int dz = -9; dz <= 9; dz++) {
                        int sqrDst = dx * dx + dz * dz;
                        if (sqrDst > 4 && sqrDst <= 81) {
                           double angle = Math.atan2(dz, dx);
                           double relAngle = Math.abs(angle - rotationYawRads);
                           relAngle = Math.abs((relAngle + Math.PI) % (Math.PI * 2) - Math.PI);
                           if (!(relAngle > CUT_ANGLE)) {
                              int x = this.xCoord + dx;
                              int y = this.yCoord + 1;
                              int z = this.zCoord + dz;
                              Block b = this.worldObj.getBlock(x, y, z);
                              if (b.getMaterial() == Material.wood || b.getMaterial() == Material.leaves || b.getMaterial() == Material.plants) {
                                 int meta = this.worldObj.getBlockMetadata(x, y, z);
                                 if (!shouldIgnore(this.worldObj, x, y, z, b, meta)) {
                                    this.state = 1;
                                    break label119;
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }

            int hitY = (int)Math.floor(cY);
            int hitX0 = (int)Math.floor(cX - 0.5);
            int hitZ0 = (int)Math.floor(cZ - 0.5);
            int hitX1 = (int)Math.floor(cX + 0.5);
            int hitZ1 = (int)Math.floor(cZ + 0.5);
            this.tryInteract(hitX0, hitY, hitZ0);
            this.tryInteract(hitX1, hitY, hitZ0);
            this.tryInteract(hitX0, hitY, hitZ1);
            this.tryInteract(hitX1, hitY, hitZ1);
            if (this.state == 1) {
               this.rotationPitch += 2.0F;
               if (this.rotationPitch > 80.0F) {
                  this.rotationPitch = 80.0F;
                  this.state = 2;
               }
            }

            if (this.state == 2) {
               this.rotationPitch -= 2.0F;
               if (this.rotationPitch <= 0.0F) {
                  this.rotationPitch = 0.0F;
                  this.state = 0;
               }
            }
         }

         this.networkPackNT(100);
      } else {
         this.lastSpin = this.spin;
         if (this.isOn && !this.isSuspended) {
            this.spin += 15.0F;
            Vec3 vec = Vec3.createVectorHelper(0.625, 0.0, 1.625);
            vec.rotateAroundY(-((float)Math.toRadians(this.rotationYaw)));
            this.worldObj.spawnParticle("smoke", this.xCoord + 0.5 + vec.xCoord, this.yCoord + 2.0625, this.zCoord + 0.5 + vec.zCoord, 0.0, 0.0, 0.0);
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

         this.prevRotationYaw = this.rotationYaw;
         this.prevRotationPitch = this.rotationPitch;
         if (this.turnProgress > 0) {
            double d0 = MathHelper.wrapAngleTo180_double((double)this.syncYaw - this.rotationYaw);
            double d1 = MathHelper.wrapAngleTo180_double((double)this.syncPitch - this.rotationPitch);
            this.rotationYaw = (float)(this.rotationYaw + d0 / this.turnProgress);
            this.rotationPitch = (float)(this.rotationPitch + d1 / this.turnProgress);
            this.turnProgress--;
         } else {
            this.rotationYaw = this.syncYaw;
            this.rotationPitch = this.syncPitch;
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

   public static boolean shouldIgnore(World world, int x, int y, int z, Block b, int meta) {
      return b != ModBlocks.plant_tall
         ? false
         : meta == BlockTallPlant.EnumTallFlower.CD2.ordinal() + 8 || meta == BlockTallPlant.EnumTallFlower.CD3.ordinal() + 8;
   }

   protected void tryInteract(int x, int y, int z) {
      Block b = this.worldObj.getBlock(x, y, z);
      int meta = this.worldObj.getBlockMetadata(x, y, z);
      if (!shouldIgnore(this.worldObj, x, y, z, b, meta)) {
         if (b.getMaterial() == Material.leaves || b.getMaterial() == Material.plants) {
            this.cutCrop(x, y, z);
         } else if (b.getMaterial() == Material.wood) {
            this.fellTree(x, y, z);
            if (this.state == 1) {
               this.state = 2;
            }
         }
      }

      if (this.state == 1 && this.worldObj.getBlock(x, y, z).isNormalCube(this.worldObj, x, y, z)) {
         this.state = 2;
         this.forceSkip = 5;
      }
   }

   protected void cutCrop(int x, int y, int z) {
      Block b = this.worldObj.getBlock(x, y, z);
      int meta = this.worldObj.getBlockMetadata(x, y, z);
      this.worldObj.playAuxSFX(2001, x, y, z, Block.getIdFromBlock(b) + (meta << 12));
      Block replacementBlock = Blocks.air;
      int replacementMeta = 0;
      if (!this.worldObj.isRemote && !this.worldObj.restoringBlockSnapshots) {
         for (ItemStack drop : b.getDrops(this.worldObj, x, y, z, meta, 0)) {
            float delta = 0.7F;
            double dx = this.worldObj.rand.nextFloat() * delta + (1.0F - delta) * 0.5;
            double dy = this.worldObj.rand.nextFloat() * delta + (1.0F - delta) * 0.5;
            double dz = this.worldObj.rand.nextFloat() * delta + (1.0F - delta) * 0.5;
            EntityItem entityItem = new EntityItem(this.worldObj, x + dx, y + dy, z + dz, drop);
            entityItem.delayBeforeCanPickup = 10;
            this.worldObj.spawnEntityInWorld(entityItem);
         }
      }

      this.worldObj.setBlock(x, y, z, replacementBlock, replacementMeta, 3);
   }

   protected void fellTree(int hitX, int hitY, int hitZ) {
      int sawY = hitY;
      BlockPos hitCol = new BlockPos(hitX, -1, hitZ);
      HashMap<BlockPos, BlockPos> trunks = new HashMap<>();

      for (int dx = -9; dx <= 9; dx++) {
         for (int dz = -9; dz <= 9; dz++) {
            if (dx * dx + dz * dz <= 81) {
               int colX = this.xCoord + dx;
               int colZ = this.zCoord + dz;
               if (this.worldObj.getBlock(colX, sawY, colZ).getMaterial() == Material.wood) {
                  int baseY = sawY;

                  while (sawY - baseY < 16 && this.worldObj.getBlock(colX, baseY - 1, colZ).getMaterial() == Material.wood) {
                     baseY--;
                  }

                  if (canSupportSapling(this.worldObj, colX, baseY - 1, colZ)) {
                     trunks.put(new BlockPos(colX, -1, colZ), new BlockPos(colX, baseY, colZ));
                  }
               }
            }
         }
      }

      if (!trunks.containsKey(hitCol)) {
         int baseY = hitY;

         while (sawY - baseY < 16 && this.worldObj.getBlock(hitX, baseY - 1, hitZ).getMaterial() == Material.wood) {
            baseY--;
         }

         trunks.put(hitCol, new BlockPos(hitX, baseY, hitZ));
      }

      HashMap<BlockPos, BlockPos> blockOwner = new HashMap<>();
      ArrayDeque<BlockPos[]> deque = new ArrayDeque<>();
      int hitColCount = 1;
      int minY = Math.max(0, sawY - 16);
      int maxY = Math.min(255, sawY + 32);

      for (Entry<BlockPos, BlockPos> trunk : trunks.entrySet()) {
         deque.addFirst(new BlockPos[]{trunk.getValue(), trunk.getKey()});
      }

      while (!deque.isEmpty()) {
         BlockPos[] pair = deque.pollFirst();
         BlockPos current = pair[0];
         BlockPos currentCol = pair[1];
         if (blockOwner.containsKey(current)) {
            if (currentCol.equals(hitCol)) {
               if (--hitColCount == 0) {
                  break;
               }
            }
         } else {
            blockOwner.put(current, currentCol);

            for (int[] dir : EIGHTEEN_DIRS) {
               int neighborX = current.getX() + dir[0];
               int neighborY = current.getY() + dir[1];
               int neighborZ = current.getZ() + dir[2];
               int neighborDx = neighborX - this.xCoord;
               int neighborDz = neighborZ - this.zCoord;
               if (neighborDx * neighborDx + neighborDz * neighborDz <= 361 && neighborY >= minY && neighborY <= maxY) {
                  BlockPos neighborPos = new BlockPos(neighborX, neighborY, neighborZ);
                  if (!blockOwner.containsKey(neighborPos)) {
                     Block b = this.worldObj.getBlock(neighborX, neighborY, neighborZ);
                     Material mat = b.getMaterial();
                     if (mat == Material.wood || mat == Material.leaves || b instanceof BlockLeaves) {
                        boolean hasHorizontal = dir[0] != 0 || dir[2] != 0;
                        BlockPos[] entry = new BlockPos[]{neighborPos, currentCol};
                        if (!hasHorizontal) {
                           deque.addFirst(entry);
                        } else {
                           deque.addLast(entry);
                        }

                        if (currentCol.equals(hitCol)) {
                           hitColCount++;
                        }
                     }
                  }
               }
            }

            if (currentCol.equals(hitCol)) {
               if (--hitColCount == 0) {
                  break;
               }
            }
         }
      }

      for (Entry<BlockPos, BlockPos> entryx : blockOwner.entrySet()) {
         if (entryx.getValue().equals(hitCol)) {
            BlockPos pos = entryx.getKey();
            int bx = pos.getX();
            int by = pos.getY();
            int bz = pos.getZ();
            Block b = this.worldObj.getBlock(bx, by, bz);
            if (b.getMaterial() == Material.wood && this.isWithinWorkingArea(bx, bz) && canSupportSapling(this.worldObj, bx, by - 1, bz)) {
               int bmeta = this.worldObj.getBlockMetadata(bx, by, bz);
               int sapMeta = 0;
               if (b == Blocks.log) {
                  sapMeta = bmeta & 3;
               } else if (b == Blocks.log2) {
                  sapMeta = (bmeta & 3) + 4;
               }

               this.worldObj.func_147480_a(bx, by, bz, true);
               this.worldObj.setBlock(bx, by, bz, Blocks.sapling, sapMeta, 3);
            } else {
               this.worldObj.func_147480_a(bx, by, bz, true);
            }
         }
      }
   }

   private boolean isWithinWorkingArea(int x, int z) {
      int dx = x - this.xCoord;
      int dz = z - this.zCoord;
      int distSq = dx * dx + dz * dz;
      return distSq > 4 && distSq <= 81;
   }

   private static boolean canSupportSapling(World world, int x, int y, int z) {
      Block block = world.getBlock(x, y, z);
      return block.canSustainPlant(world, x, y, z, ForgeDirection.UP, (IPlantable)Blocks.sapling);
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeBoolean(this.isOn);
      buf.writeBoolean(this.isSuspended);
      buf.writeFloat(this.rotationYaw);
      buf.writeFloat(this.rotationPitch);
      this.tank.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.isOn = buf.readBoolean();
      this.isSuspended = buf.readBoolean();
      this.syncYaw = buf.readFloat();
      this.syncPitch = buf.readFloat();
      this.turnProgress = 3;
      this.tank.deserialize(buf);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.isOn = nbt.getBoolean("isOn");
      this.isSuspended = nbt.getBoolean("isSuspended");
      this.forceSkip = nbt.getInteger("skip");
      this.rotationYaw = nbt.getFloat("yaw");
      this.rotationPitch = nbt.getFloat("pitch");
      this.state = nbt.getInteger("state");
      this.tank.readFromNBT(nbt, "t");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("isOn", this.isOn);
      nbt.setBoolean("isSuspended", this.isSuspended);
      nbt.setInteger("skip", this.forceSkip);
      nbt.setFloat("yaw", this.rotationYaw);
      nbt.setFloat("pitch", this.rotationPitch);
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
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 12, this.yCoord, this.zCoord - 12, this.xCoord + 13, this.yCoord + 10, this.zCoord + 13);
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

   static {
      acceptedFuels.add(Fluids.WOODOIL);
      acceptedFuels.add(Fluids.ETHANOL);
      acceptedFuels.add(Fluids.FISHOIL);
      acceptedFuels.add(Fluids.HEAVYOIL);
      acceptedFuels.add(Fluids.COALCREOSOTE);
   }
}
