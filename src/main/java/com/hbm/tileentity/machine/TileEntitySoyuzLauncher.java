package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.item.IDesignatorItem;
import com.hbm.entity.missile.EntityRocketSoyuz;
import com.hbm.inventory.container.ContainerSoyuzLauncher;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUISoyuzLauncher;
import com.hbm.items.ModItems;
import com.hbm.items.special.ItemSatellite;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@Deprecated
public class TileEntitySoyuzLauncher extends TileEntityMachineBase implements ISidedInventory, IEnergyReceiverMK2, IGUIProvider, IFluidCopiable {
   public long power;
   public static final long maxPower = 1000000L;
   public FluidTank[] tanks;
   public byte mode;
   public boolean starting;
   public int countdown;
   public static final int maxCount = 600;
   public byte rocketType = -1;
   private AudioWrapper audio;
   protected List<DirPos> conPos;

   public TileEntitySoyuzLauncher() {
      super(27);
      this.tanks = new FluidTank[2];
      this.tanks[0] = new FluidTank(Fluids.KEROSENE, 128000);
      this.tanks[1] = new FluidTank(Fluids.OXYGEN, 128000);
   }

   @Override
   public String getName() {
      return "container.soyuzLauncher";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.tanks[0].loadTank(4, 5, this.slots);
         this.tanks[1].loadTank(6, 7, this.slots);
         this.power = Library.chargeTEFromItems(this.slots, 8, this.power, 1000000L);
         if (!this.starting || !this.canLaunch()) {
            this.countdown = 600;
            this.starting = false;
         } else if (this.countdown > 0) {
            this.countdown--;
            if (this.countdown % 100 == 0 && this.countdown > 0) {
               this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:alarm.hatch", 100.0F, 1.1F);
            }
         } else {
            this.liftOff();
         }

         this.networkPackNT(250);
      }

      if (this.worldObj.isRemote) {
         if (this.starting && this.canLaunch()) {
            if (this.countdown > 0) {
               if (this.audio == null) {
                  this.audio = this.createAudioLoop();
                  this.audio.updateVolume(100.0F);
                  this.audio.startSound();
               } else if (!this.audio.isPlaying()) {
                  this.audio = this.rebootAudio(this.audio);
               }

               this.countdown--;
            }
         } else {
            if (this.audio != null) {
               this.audio.stopSound();
               this.audio = null;
            }

            this.countdown = 600;
         }

         List<EntityRocketSoyuz> entities = this.worldObj
            .getEntitiesWithinAABB(
               EntityRocketSoyuz.class,
               AxisAlignedBB.getBoundingBox(this.xCoord - 0.5, this.yCoord, this.zCoord - 0.5, this.xCoord + 1.5, this.yCoord + 10, this.zCoord + 1.5)
            );
         if (!entities.isEmpty()) {
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "smoke");
            data.setString("mode", "shockRand");
            data.setInteger("count", 50);
            data.setDouble("strength", this.worldObj.rand.nextGaussian() * 3.0 + 6.0);
            data.setDouble("posX", this.xCoord + 0.5);
            data.setDouble("posY", this.yCoord - 3);
            data.setDouble("posZ", this.zCoord + 0.5);
            MainRegistry.proxy.effectNT(data);
         }
      }
   }

   protected List<DirPos> getConPos() {
      if (this.conPos != null) {
         return this.conPos;
      } else {
         this.conPos = new ArrayList<>();

         for (ForgeDirection dir : new ForgeDirection[]{Library.POS_X, Library.POS_Z, Library.NEG_X, Library.NEG_Z}) {
            ForgeDirection rot = dir.getRotation(ForgeDirection.UP);

            for (int i = -6; i <= 6; i++) {
               this.conPos
                  .add(new DirPos(this.xCoord + dir.offsetX * 7 + rot.offsetX * i, this.yCoord + 0, this.zCoord + dir.offsetZ * 7 + rot.offsetZ * i, dir));
               this.conPos
                  .add(new DirPos(this.xCoord + dir.offsetX * 7 + rot.offsetX * i, this.yCoord - 1, this.zCoord + dir.offsetZ * 7 + rot.offsetZ * i, dir));
            }
         }

         return this.conPos;
      }
   }

   @Override
   public AudioWrapper createAudioLoop() {
      return MainRegistry.proxy.getLoopedSound("hbm:block.soyuzReady", this.xCoord, this.yCoord, this.zCoord, 2.0F, 100.0F, 1.0F);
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

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeByte(this.mode);
      buf.writeBoolean(this.starting);
      buf.writeByte(this.getType());
      this.tanks[0].serialize(buf);
      this.tanks[1].serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.mode = buf.readByte();
      this.starting = buf.readBoolean();
      this.rocketType = buf.readByte();
      this.tanks[0].deserialize(buf);
      this.tanks[1].deserialize(buf);
   }

   public void startCountdown() {
      if (this.canLaunch()) {
         this.starting = true;
      }
   }

   public void liftOff() {
      this.starting = false;
      int req = this.getFuelRequired();
      int pow = this.getPowerRequired();
      EntityRocketSoyuz soyuz = new EntityRocketSoyuz(this.worldObj);
      soyuz.setSkin(this.getType());
      soyuz.mode = this.mode;
      soyuz.setLocationAndAngles(this.xCoord + 0.5, this.yCoord + 1, this.zCoord + 0.5, 0.0F, 0.0F);
      this.worldObj.spawnEntityInWorld(soyuz);
      this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:entity.soyuzTakeoff", 100.0F, 1.1F);
      this.tanks[0].setFill(this.tanks[0].getFill() - req);
      this.tanks[1].setFill(this.tanks[1].getFill() - req);
      this.power -= pow;
      if (this.mode == 0) {
         soyuz.setSat(this.slots[2]);
         if (this.orbital() == 2) {
            this.slots[3] = null;
         }

         this.slots[2] = null;
      }

      if (this.mode == 1) {
         List<ItemStack> payload = new ArrayList<>();

         for (int i = 9; i < 27; i++) {
            payload.add(this.slots[i]);
            this.slots[i] = null;
         }

         soyuz.targetX = this.slots[1].stackTagCompound.getInteger("xCoord");
         soyuz.targetZ = this.slots[1].stackTagCompound.getInteger("zCoord");
         soyuz.setPayload(payload);
      }

      this.slots[0] = null;
   }

   public boolean canLaunch() {
      return this.hasRocket()
         && this.hasFuel()
         && this.hasRocket()
         && this.hasPower()
         && this.designator() != 1
         && this.orbital() != 1
         && this.satellite() != 1;
   }

   public boolean hasFuel() {
      return this.tanks[0].getFill() >= this.getFuelRequired();
   }

   public boolean hasOxy() {
      return this.tanks[1].getFill() >= this.getFuelRequired();
   }

   public int getFuelRequired() {
      return this.mode == 1 ? Math.min(5000 + this.getDist(), 128000) : 128000;
   }

   public int getDist() {
      if (this.designator() == 2) {
         int x = this.slots[1].stackTagCompound.getInteger("xCoord");
         int z = this.slots[1].stackTagCompound.getInteger("zCoord");
         return (int)Vec3.createVectorHelper(this.xCoord - x, 0.0, this.zCoord - z).lengthVector();
      } else {
         return 0;
      }
   }

   public boolean hasPower() {
      return this.power >= this.getPowerRequired();
   }

   public int getPowerRequired() {
      return 750000;
   }

   private byte getType() {
      return !this.hasRocket() ? -1 : (byte)this.slots[0].getItemDamage();
   }

   public long getPowerScaled(long i) {
      return this.power * i / 1000000L;
   }

   public boolean hasRocket() {
      return this.slots[0] != null && this.slots[0].getItem() == ModItems.missile_soyuz;
   }

   public int designator() {
      if (this.mode == 0) {
         return 0;
      } else {
         return this.slots[1] != null
               && this.slots[1].getItem() instanceof IDesignatorItem
               && ((IDesignatorItem)this.slots[1].getItem()).isReady(this.worldObj, this.slots[1], this.xCoord, this.yCoord, this.zCoord)
            ? 2
            : 1;
      }
   }

   public int satellite() {
      if (this.mode == 1) {
         return 0;
      } else {
         return this.slots[2] != null ? 2 : 1;
      }
   }

   public int orbital() {
      if (this.mode == 1) {
         return 0;
      } else if (this.slots[2] != null
         && (this.slots[2].getItem() == ModItems.sat_gerald || this.slots[2].getItemDamage() == ItemSatellite.EnumSatType.MINER_LUNAR.ordinal())) {
         return this.slots[3] != null && this.slots[3].getItem() == ModItems.missile_soyuz_lander ? 2 : 1;
      } else {
         return 0;
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      NBTTagList list = nbt.getTagList("items", 10);
      this.tanks[0].readFromNBT(nbt, "fuel");
      this.tanks[1].readFromNBT(nbt, "oxidizer");
      this.power = nbt.getLong("power");
      this.mode = nbt.getByte("mode");
      this.slots = new ItemStack[this.getSizeInventory()];

      for (int i = 0; i < list.tagCount(); i++) {
         NBTTagCompound nbt1 = list.getCompoundTagAt(i);
         byte b0 = nbt1.getByte("slot");
         if (b0 >= 0 && b0 < this.slots.length) {
            this.slots[b0] = ItemStack.loadItemStackFromNBT(nbt1);
         }
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      NBTTagList list = new NBTTagList();
      this.tanks[0].writeToNBT(nbt, "fuel");
      this.tanks[1].writeToNBT(nbt, "oxidizer");
      nbt.setLong("power", this.power);
      nbt.setByte("mode", this.mode);

      for (int i = 0; i < this.slots.length; i++) {
         if (this.slots[i] != null) {
            NBTTagCompound nbt1 = new NBTTagCompound();
            nbt1.setByte("slot", (byte)i);
            this.slots[i].writeToNBT(nbt1);
            list.appendTag(nbt1);
         }
      }

      nbt.setTag("items", list);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public void setPower(long i) {
      this.power = i;
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public long getMaxPower() {
      return 1000000L;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerSoyuzLauncher(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUISoyuzLauncher(player.inventory, this);
   }

   @Override
   public FluidTank getTankToPaste() {
      return null;
   }
}
