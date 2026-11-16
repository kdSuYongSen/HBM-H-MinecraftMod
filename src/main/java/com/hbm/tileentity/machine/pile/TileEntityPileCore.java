package com.hbm.tileentity.machine.pile;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.MachinePWRController;
import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.interfaces.NotableComments;
import com.hbm.items.machine.ItemPileRodMK2;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.main.MainRegistry;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.particle.helper.FlameCreator;
import com.hbm.tileentity.TileEntityTickingBase;
import com.hbm.util.EnumUtil;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.common.util.ForgeDirection;

@NotableComments
public class TileEntityPileCore extends TileEntityTickingBase {
   public TileEntityPileCore.PileOrientation orientation = TileEntityPileCore.PileOrientation.NEITHER;
   public int height;
   public int width;
   public int depth;
   public List<TileEntityPileCore.PileChannel> fuelChannels = new ArrayList<>();
   public List<TileEntityPileCore.PileChannel> ventilationChannels = new ArrayList<>();
   public List<TileEntityPileCore.PileChannel> controlChannels = new ArrayList<>();
   public int left;
   public int right;
   public int up;
   public TileEntityPileCore.PileSegment[] segments = new TileEntityPileCore.PileSegment[0];
   public double highestHeat;
   public static final int MAX_HEAT = 800;
   public static boolean meltingDown = false;
   public static BulletConfig pile_debris = new BulletConfig()
      .setLife(200)
      .setVel(1.0F)
      .setGrav(0.1)
      .setOnUpdate(TileEntityPileCore.LAMBDA_FIRE)
      .setOnImpact(TileEntityPileCore.LAMBDA_STANDARD_EXPLODE);
   public static BiConsumer<EntityBulletBaseMK4, MovingObjectPosition> LAMBDA_STANDARD_EXPLODE = (bullet, mop) -> {
      bullet.worldObj.newExplosion(bullet, bullet.posX, bullet.posY, bullet.posZ, 5.0F, true, false);
      bullet.setDead();
   };
   public static Consumer<Entity> LAMBDA_FIRE = bullet -> {
      if (bullet.worldObj.isRemote && MainRegistry.proxy.me().getDistanceToEntity(bullet) < 100.0F) {
         FlameCreator.composeEffectClient(bullet.worldObj, bullet.posX, bullet.posY - 0.125, bullet.posZ, FlameCreator.META_FIRE);
      }
   };

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.height = nbt.getInteger("height");
      this.width = nbt.getInteger("width");
      this.depth = nbt.getInteger("depth");
      this.left = nbt.getInteger("left");
      this.right = nbt.getInteger("right");
      this.up = nbt.getInteger("up");
      this.orientation = EnumUtil.grabEnumSafely(TileEntityPileCore.PileOrientation.class, nbt.getInteger("orientation"));
      this.segments = new TileEntityPileCore.PileSegment[this.width];
      this.fuelChannels.clear();
      this.ventilationChannels.clear();
      this.controlChannels.clear();
      int fuelCount = nbt.getByte("fc");
      int ventCount = nbt.getByte("vc");
      int contCount = nbt.getByte("cc");

      for (int i = 0; i < fuelCount; i++) {
         this.fuelChannels.add(this.readChannelFromNBT(nbt, "f" + i));
      }

      for (int i = 0; i < ventCount; i++) {
         this.ventilationChannels.add(this.readChannelFromNBT(nbt, "v" + i));
      }

      for (int i = 0; i < contCount; i++) {
         this.controlChannels.add(this.readChannelFromNBT(nbt, "c" + i));
      }

      this.recalculateSegments();
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("height", this.height);
      nbt.setInteger("width", this.width);
      nbt.setInteger("depth", this.depth);
      nbt.setInteger("left", this.left);
      nbt.setInteger("right", this.right);
      nbt.setInteger("up", this.up);
      nbt.setInteger("orientation", this.orientation.ordinal());
      int fuelCount = this.fuelChannels.size();
      int ventCount = this.ventilationChannels.size();
      int contCount = this.controlChannels.size();
      nbt.setByte("fc", (byte)fuelCount);
      nbt.setByte("vc", (byte)ventCount);
      nbt.setByte("cc", (byte)contCount);

      for (int i = 0; i < fuelCount; i++) {
         this.fuelChannels.get(i).writeChannelToNBT(nbt, "f" + i);
      }

      for (int i = 0; i < ventCount; i++) {
         this.ventilationChannels.get(i).writeChannelToNBT(nbt, "v" + i);
      }

      for (int i = 0; i < contCount; i++) {
         this.controlChannels.get(i).writeChannelToNBT(nbt, "c" + i);
      }
   }

   public TileEntityPileCore.PileChannel getFuelChannel(int x, int y, int z) {
      return this.getChannel(x, y, z, this.fuelChannels);
   }

   public TileEntityPileCore.PileChannel getVentilationChannel(int x, int y, int z) {
      return this.getChannel(x, y, z, this.ventilationChannels);
   }

   public TileEntityPileCore.PileChannel getControlChannel(int x, int y, int z) {
      return this.getChannel(x, y, z, this.controlChannels);
   }

   public TileEntityPileCore.PileChannel getChannel(int x, int y, int z, List<TileEntityPileCore.PileChannel> list) {
      for (TileEntityPileCore.PileChannel channel : list) {
         if (channel.entry.compare(x, y, z)) {
            return channel;
         }
      }

      return null;
   }

   public int getFuelChannelNum(TileEntityPileCore.PileChannel chan) {
      return this.getChannelNum(chan, this.fuelChannels);
   }

   public int getVentilationChannelNum(TileEntityPileCore.PileChannel chan) {
      return this.getChannelNum(chan, this.ventilationChannels);
   }

   public int getControlChannelNum(TileEntityPileCore.PileChannel chan) {
      return this.getChannelNum(chan, this.controlChannels);
   }

   public int getChannelNum(TileEntityPileCore.PileChannel chan, List<TileEntityPileCore.PileChannel> list) {
      return list.indexOf(chan);
   }

   public TileEntityPileCore setupSize(int up, int down, int l, int r, int d) {
      this.height = up + 1 + down;
      this.width = l + 1 + r;
      this.depth = d;
      this.left = l;
      this.right = r;
      this.up = up;
      this.segments = new TileEntityPileCore.PileSegment[this.width];
      return this;
   }

   public List<TileEntityPileCore.PileChannel> getChannelList(TileEntityPileCore.PileChannelType type) {
      if (type == TileEntityPileCore.PileChannelType.FUEL) {
         return this.fuelChannels;
      } else {
         return type == TileEntityPileCore.PileChannelType.VENTILATION ? this.ventilationChannels : this.controlChannels;
      }
   }

   public boolean drillChannel(int x, int y, int z, ForgeDirection dir, EntityPlayer player) {
      int startMeta = this.worldObj.getBlockMetadata(x, y, z);
      TileEntityPileCore.PileChannelType type = TileEntityPileCore.PileChannelType.getChannelType(dir, this.orientation);
      int size = type == TileEntityPileCore.PileChannelType.CONTROL ? this.height : (type == TileEntityPileCore.PileChannelType.FUEL ? this.depth : this.width);
      List<TileEntityPileCore.PileChannel> list = this.getChannelList(type);
      if (startMeta == 3 || startMeta == 5 || startMeta == 7) {
         for (int i = 0; i < list.size(); i++) {
            TileEntityPileCore.PileChannel chan = list.get(i);
            if (chan.entry.compare(x, y, z) && chan.entry.getDir() == dir) {
               if (chan.type == TileEntityPileCore.PileChannelType.FUEL) {
                  chan.ejectAll();
               }

               list.remove(i);

               for (int j = 0; j < size; j++) {
                  int iX = x + dir.offsetX * j;
                  int iY = y + dir.offsetY * j;
                  int iZ = z + dir.offsetZ * j;
                  this.worldObj.setBlockMetadataWithNotify(iX, iY, iZ, 0, 3);
               }

               this.worldObj.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "random.break", 1.0F, 0.75F);
               this.recalculateSegments();
               return true;
            }
         }
      }

      boolean error = false;

      for (int ix = 0; ix < size; ix++) {
         int iX = x + dir.offsetX * ix;
         int iY = y + dir.offsetY * ix;
         int iZ = z + dir.offsetZ * ix;
         if (this.worldObj.getBlock(iX, iY, iZ) != ModBlocks.pile_block) {
            MachinePWRController.sendError(this.worldObj, iX, iY, iZ, "Foreign block in reactor", player);
            error = true;
         }

         int meta = this.worldObj.getBlockMetadata(iX, iY, iZ);
         if (meta == 8) {
            MachinePWRController.sendError(this.worldObj, iX, iY, iZ, "Cannot drill along edge", player);
            error = true;
         } else if (meta == 1) {
            MachinePWRController.sendError(this.worldObj, iX, iY, iZ, "Cannot intersect core", player);
            error = true;
         } else if (meta == 2) {
            MachinePWRController.sendError(this.worldObj, iX, iY, iZ, "Cannot intersect channel", player);
            error = true;
         } else if (meta != 0) {
            MachinePWRController.sendError(this.worldObj, iX, iY, iZ, "Cannot intersect channel IO", player);
            error = true;
         }
      }

      if (error) {
         return false;
      } else {
         for (int ix = 0; ix < size; ix++) {
            int iXx = x + dir.offsetX * ix;
            int iYx = y + dir.offsetY * ix;
            int iZx = z + dir.offsetZ * ix;
            if (ix == 0) {
               if (type == TileEntityPileCore.PileChannelType.FUEL) {
                  this.worldObj.setBlockMetadataWithNotify(iXx, iYx, iZx, 3, 3);
               }

               if (type == TileEntityPileCore.PileChannelType.VENTILATION) {
                  this.worldObj.setBlockMetadataWithNotify(iXx, iYx, iZx, 5, 3);
               }

               if (type == TileEntityPileCore.PileChannelType.CONTROL) {
                  this.worldObj.setBlockMetadataWithNotify(iXx, iYx, iZx, 7, 3);
               }
            } else if (ix == size - 1) {
               if (type == TileEntityPileCore.PileChannelType.FUEL) {
                  this.worldObj.setBlockMetadataWithNotify(iXx, iYx, iZx, 4, 3);
               }

               if (type == TileEntityPileCore.PileChannelType.VENTILATION) {
                  this.worldObj.setBlockMetadataWithNotify(iXx, iYx, iZx, 6, 3);
               }

               if (type == TileEntityPileCore.PileChannelType.CONTROL) {
                  this.worldObj.setBlockMetadataWithNotify(iXx, iYx, iZx, 7, 3);
               }
            } else {
               this.worldObj.setBlockMetadataWithNotify(iXx, iYx, iZx, 2, 3);
            }
         }

         list.add(new TileEntityPileCore.PileChannel(x, y, z, dir, size, type));
         this.worldObj.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "random.break", 1.0F, 1.25F);
         this.markChanged();
         this.recalculateSegments();
         return true;
      }
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.runSimulation();
         this.handleVentilation();
         this.handleMeltdown();
         this.networkPackNT(25);
      }
   }

   @Override
   public void invalidate() {
      super.invalidate();

      for (TileEntityPileCore.PileChannel chan : this.fuelChannels) {
         chan.ejectAll();
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeDouble(this.highestHeat);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.highestHeat = buf.readDouble();
   }

   protected void runSimulation() {
      for (TileEntityPileCore.PileChannel chan : this.fuelChannels) {
         if (chan.length > 0) {
            double producedNeutrons = 0.0;

            for (int i = 0; i < chan.rods.length; i++) {
               ItemStack stack = chan.rods[i];
               if (stack != null && stack.getItem() instanceof ItemPileRodMK2) {
                  double neut = ItemPileRodMK2.getReactivity(stack, chan.incomingNeutrons / chan.length);
                  producedNeutrons += neut;
                  chan.heat = chan.heat + neut * ItemPileRodMK2.getHeatPerNeutron(stack);
                  chan.rods[i] = ItemPileRodMK2.react(stack, neut);
               }
            }

            chan.outgoingNeutrons = producedNeutrons;
            chan.incomingNeutrons = 0.0;
         }
      }

      for (TileEntityPileCore.PileSegment seg : this.segments) {
         if (seg != null && seg.segType == TileEntityPileCore.PileChannelType.FUEL) {
            double outgoing = 0.0;

            for (TileEntityPileCore.PileChannel chanx : seg.channels) {
               outgoing += chanx.outgoingNeutrons;
            }

            for (TileEntityPileCore.PileChannel chanx : seg.channels) {
               chanx.incomingNeutrons += outgoing;
            }
         }
      }

      for (int ix = 1; ix < this.segments.length - 1; ix++) {
         TileEntityPileCore.PileSegment segx = this.segments[ix];
         if (segx != null && segx.segType == TileEntityPileCore.PileChannelType.FUEL) {
            double outgoing = 0.0;

            for (TileEntityPileCore.PileChannel chanx : segx.channels) {
               outgoing += chanx.outgoingNeutrons;
            }

            double mult = 1.0;

            for (int j = ix - 1; j >= 1; j--) {
               TileEntityPileCore.PileSegment neighbor = this.segments[j];
               if (neighbor != null) {
                  mult *= neighbor.getNeutronMult(this);
                  if (neighbor.segType == TileEntityPileCore.PileChannelType.FUEL) {
                     for (TileEntityPileCore.PileChannel chanx : neighbor.channels) {
                        chanx.incomingNeutrons += outgoing * mult;
                     }
                  }
               }
            }

            mult = 1.0;

            for (int jx = ix + 1; jx < this.segments.length - 1; jx++) {
               TileEntityPileCore.PileSegment neighbor = this.segments[jx];
               if (neighbor != null) {
                  mult *= neighbor.getNeutronMult(this);
                  if (neighbor.segType == TileEntityPileCore.PileChannelType.FUEL) {
                     for (TileEntityPileCore.PileChannel chanx : neighbor.channels) {
                        chanx.incomingNeutrons += outgoing * mult;
                     }
                  }
               }
            }
         }
      }
   }

   protected void handleVentilation() {
      for (TileEntityPileCore.PileChannel chan : this.ventilationChannels) {
         if (chan.air > 0) {
            double airCap = chan.air / 1000.0;

            for (TileEntityPileCore.PileChannel fuel : this.fuelChannels) {
               if (Math.abs(fuel.entry.getY() - chan.entry.getY()) <= 1) {
                  fuel.heat *= 1.0 - airCap * 0.05;
               }
            }

            int toUse = (int)Math.ceil(airCap * 5.0);
            chan.air -= toUse;
            if (this.worldObj.getTotalWorldTime() % 3L == 0L) {
               double x = chan.entry.getX() + 0.5 + chan.entry.getDir().offsetX * (this.width - 0.375);
               double y = chan.entry.getY() + 0.5;
               double z = chan.entry.getZ() + 0.5 + chan.entry.getDir().offsetZ * (this.width - 0.375);
               Random rand = this.worldObj.rand;
               NBTTagCompound data = new NBTTagCompound();
               data.setString("type", "tower");
               data.setFloat("lift", 1.0F);
               data.setFloat("base", (0.125F + rand.nextFloat() * 0.125F) * (float)airCap);
               data.setFloat("max", 1.0F * (float)airCap);
               data.setFloat("strafe", 0.0025F);
               data.setBoolean("noWind", true);
               data.setInteger("life", 20 + this.worldObj.rand.nextInt(30));
               data.setInteger("color", 10526880);
               PacketDispatcher.wrapper
                  .sendToAllAround(
                     new AuxParticlePacketNT(data, x, y, z), new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 150.0)
                  );
            }
         }
      }

      for (TileEntityPileCore.PileChannel chanx : this.fuelChannels) {
         chanx.heat *= 0.999;
         if (chanx.heat < 20.0) {
            chanx.heat = 20.0;
         }
      }
   }

   protected void handleMeltdown() {
      this.highestHeat = 0.0;

      for (TileEntityPileCore.PileChannel chan : this.fuelChannels) {
         if (chan.heat > this.highestHeat) {
            this.highestHeat = chan.heat;
         }
      }

      if (this.highestHeat > 800.0) {
         this.destroy();
         double avgX = 0.0;
         double avgZ = 0.0;

         for (TileEntityPileCore.PileChannel chanx : this.fuelChannels) {
            avgX += chanx.entry.getX() + 0.5 + chanx.entry.getDir().offsetX * (chanx.length - 1) / 2.0;
            avgZ += chanx.entry.getZ() + 0.5 + chanx.entry.getDir().offsetZ * (chanx.length - 1) / 2.0;
         }

         avgX /= this.fuelChannels.size();
         avgZ /= this.fuelChannels.size();
         meltingDown = true;
         this.worldObj.newExplosion(null, avgX, this.yCoord + this.up, avgZ, 15.0F, true, true);
         meltingDown = false;

         for (int i = 0; i < 15; i++) {
            double mY = this.worldObj.rand.nextDouble() * 0.5 + 1.0;
            EntityBulletBaseMK4 fragment = new EntityBulletBaseMK4(
               this.worldObj, null, pile_debris, 100.0F, 0.35F, avgX, this.yCoord + this.up + 1, avgZ, 0.0, mY, 0.0
            );
            this.worldObj.spawnEntityInWorld(fragment);
         }
      }
   }

   protected void recalculateSegments() {
      this.segments = new TileEntityPileCore.PileSegment[this.width];

      for (TileEntityPileCore.PileChannel chan : this.fuelChannels) {
         int index = this.getChannelVerticalIndex(chan);
         if (index >= 0 && index < this.segments.length) {
            if (this.segments[index] == null) {
               this.segments[index] = new TileEntityPileCore.PileSegment(TileEntityPileCore.PileChannelType.FUEL).addChan(chan);
            } else if (this.segments[index].segType == TileEntityPileCore.PileChannelType.FUEL) {
               this.segments[index].addChan(chan);
            }
         }
      }

      for (TileEntityPileCore.PileChannel chanx : this.controlChannels) {
         int index = this.getChannelVerticalIndex(chanx);
         if (index >= 0 && index < this.segments.length) {
            if (this.segments[index] == null) {
               this.segments[index] = new TileEntityPileCore.PileSegment(TileEntityPileCore.PileChannelType.CONTROL).addChan(chanx);
            } else if (this.segments[index].segType == TileEntityPileCore.PileChannelType.CONTROL) {
               this.segments[index].addChan(chanx);
            }
         }
      }
   }

   protected int getChannelVerticalIndex(TileEntityPileCore.PileChannel chan) {
      DirPos pos = chan.entry;
      ForgeDirection right = pos.getDir().getRotation(ForgeDirection.UP);
      int deltaX = (pos.getX() - this.xCoord) * right.offsetX;
      int deltaZ = (pos.getZ() - this.zCoord) * right.offsetZ;
      int abs = deltaX == 0 ? deltaZ : deltaX;
      return abs + this.left;
   }

   public void destroy() {
      this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, ModBlocks.pile_brick);
   }

   public TileEntityPileCore.PileChannel readChannelFromNBT(NBTTagCompound nbt, String name) {
      int x = nbt.getInteger(name + "_x");
      int y = nbt.getInteger(name + "_y");
      int z = nbt.getInteger(name + "_z");
      ForgeDirection dir = ForgeDirection.getOrientation(nbt.getByte(name + "_d"));
      TileEntityPileCore.PileChannel chan = new TileEntityPileCore.PileChannel(x, y, z, dir);
      if (chan.type == TileEntityPileCore.PileChannelType.FUEL) {
         NBTTagList list = nbt.getTagList(name + "items", 10);

         for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound nbt1 = list.getCompoundTagAt(i);
            byte b0 = nbt1.getByte("slot");
            if (b0 >= 0 && b0 < chan.rods.length) {
               chan.rods[b0] = ItemStack.loadItemStackFromNBT(nbt1);
            }
         }

         chan.heat = nbt.getDouble(name + "heat");
         chan.incomingNeutrons = nbt.getDouble(name + "neutrons");
      }

      if (chan.type == TileEntityPileCore.PileChannelType.VENTILATION) {
         chan.air = nbt.getInteger(name + "air");
      }

      if (chan.type == TileEntityPileCore.PileChannelType.CONTROL) {
         chan.control = nbt.getDouble(name + "control");
      }

      return chan;
   }

   public class PileChannel {
      public final DirPos entry;
      public final int length;
      public final TileEntityPileCore.PileChannelType type;
      public final ItemStack[] rods;
      public double heat = 0.0;
      public double outgoingNeutrons = 0.0;
      public double incomingNeutrons = 0.0;
      public static final int MAX_AIR = 1000;
      public int air;
      public double control = 1.0;

      public PileChannel(int x, int y, int z, ForgeDirection dir) {
         this.entry = new DirPos(x, y, z, dir);
         this.type = TileEntityPileCore.PileChannelType.getChannelType(dir, TileEntityPileCore.this.orientation);
         this.length = this.type == TileEntityPileCore.PileChannelType.CONTROL
            ? TileEntityPileCore.this.height
            : (this.type == TileEntityPileCore.PileChannelType.FUEL ? TileEntityPileCore.this.depth : TileEntityPileCore.this.width);
         this.rods = new ItemStack[this.length];
      }

      public PileChannel(int x, int y, int z, ForgeDirection dir, int length, TileEntityPileCore.PileChannelType type) {
         this.entry = new DirPos(x, y, z, dir);
         this.type = type;
         this.length = length;
         this.rods = new ItemStack[length];
      }

      public void writeChannelToNBT(NBTTagCompound nbt, String name) {
         nbt.setInteger(name + "_x", this.entry.getX());
         nbt.setInteger(name + "_y", this.entry.getY());
         nbt.setInteger(name + "_z", this.entry.getZ());
         nbt.setByte(name + "_d", (byte)this.entry.getDir().ordinal());
         if (this.type == TileEntityPileCore.PileChannelType.FUEL) {
            NBTTagList list = new NBTTagList();

            for (int i = 0; i < this.rods.length; i++) {
               if (this.rods[i] != null) {
                  NBTTagCompound nbt1 = new NBTTagCompound();
                  nbt1.setByte("slot", (byte)i);
                  this.rods[i].writeToNBT(nbt1);
                  list.appendTag(nbt1);
               }
            }

            nbt.setTag(name + "items", list);
            nbt.setDouble(name + "heat", this.heat);
            nbt.setDouble(name + "neutrons", this.incomingNeutrons);
         }

         if (this.type == TileEntityPileCore.PileChannelType.VENTILATION) {
            nbt.setInteger(name + "air", this.air);
         }

         if (this.type == TileEntityPileCore.PileChannelType.CONTROL) {
            nbt.setDouble(name + "control", this.control);
         }
      }

      public void loadItem(ItemStack stack) {
         if (stack != null) {
            if (this.rods.length <= 0) {
               this.dropItem(stack, -1);
            } else {
               for (int i = 0; i < this.rods.length; i++) {
                  if (this.rods[i] == null) {
                     this.rods[i] = stack;
                     return;
                  }

                  ItemStack prev = this.rods[i];
                  this.rods[i] = stack;
                  stack = prev;
               }

               if (stack != null) {
                  this.dropItem(stack, this.length);
               }
            }
         }
      }

      public void ejectAll() {
         for (int i = 0; i < this.rods.length; i++) {
            this.dropItem(this.rods[i], this.length);
            this.rods[i] = null;
         }
      }

      public void dropItem(ItemStack stack, int depth) {
         if (stack != null) {
            int x = this.entry.getX() + this.entry.getDir().offsetX * depth;
            int y = this.entry.getY();
            int z = this.entry.getZ() + this.entry.getDir().offsetZ * depth;
            if (stack.hasTagCompound() && stack.stackTagCompound.hasKey("depletion")) {
               stack.stackTagCompound.removeTag("depletion");
               if (stack.stackTagCompound.hasNoTags()) {
                  stack.stackTagCompound = null;
               }
            }

            EntityItem item = new EntityItem(TileEntityPileCore.this.worldObj, x + 0.5, y + 0.5, z + 0.5, stack);
            TileEntityPileCore.this.worldObj.spawnEntityInWorld(item);
         }
      }
   }

   public static enum PileChannelType {
      FUEL,
      VENTILATION,
      CONTROL;

      public static TileEntityPileCore.PileChannelType getChannelType(ForgeDirection channelDir, TileEntityPileCore.PileOrientation pileOrientation) {
         if (channelDir != ForgeDirection.UP && channelDir != ForgeDirection.DOWN) {
            return TileEntityPileCore.PileOrientation.getOrientation(channelDir) == pileOrientation ? FUEL : VENTILATION;
         } else {
            return CONTROL;
         }
      }
   }

   public static enum PileOrientation {
      NORTH_SOUTH,
      EAST_WEST,
      NEITHER;

      public static TileEntityPileCore.PileOrientation getOrientation(ForgeDirection dir) {
         if (dir == ForgeDirection.NORTH || dir == ForgeDirection.SOUTH) {
            return NORTH_SOUTH;
         } else {
            return dir != ForgeDirection.EAST && dir != ForgeDirection.WEST ? NEITHER : EAST_WEST;
         }
      }
   }

   public static class PileSegment {
      public List<TileEntityPileCore.PileChannel> channels = new ArrayList<>();
      public final TileEntityPileCore.PileChannelType segType;

      public PileSegment(TileEntityPileCore.PileChannelType segType) {
         this.segType = segType;
      }

      public TileEntityPileCore.PileSegment addChan(TileEntityPileCore.PileChannel chan) {
         this.channels.add(chan);
         return this;
      }

      public double getNeutronMult(TileEntityPileCore core) {
         if (this.segType != TileEntityPileCore.PileChannelType.CONTROL) {
            return 1.0;
         } else {
            int size = core.depth - 1;
            if (size < 3) {
               return 0.0;
            } else {
               double total = 0.0;

               for (TileEntityPileCore.PileChannel chan : this.channels) {
                  total += chan.control;
               }

               return MathHelper.clamp_double(total / size, 0.0, 0.5);
            }
         }
      }
   }
}
