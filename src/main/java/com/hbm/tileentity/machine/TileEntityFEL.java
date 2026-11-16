package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.MachineSILEX;
import com.hbm.interfaces.Spaghetti;
import com.hbm.inventory.container.ContainerFEL;
import com.hbm.inventory.gui.GUIFEL;
import com.hbm.items.machine.ItemFELCrystal;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.BufferUtil;
import com.hbm.util.ContaminationUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityFEL extends TileEntityMachineBase implements IEnergyReceiverMK2, IGUIProvider {
   public long power;
   public static final long maxPower = 20000000L;
   public static final int powerReq = 1250;
   public ItemFELCrystal.EnumWavelengths mode = ItemFELCrystal.EnumWavelengths.NULL;
   public boolean isOn;
   public boolean missingValidSilex = true;
   public int distance;
   public List<EntityLivingBase> entities = new ArrayList<>();
   private int audioDuration = 0;
   private AudioWrapper audio;
   protected TilePort.PortDef[] cachedPorts;

   public TileEntityFEL() {
      super(2);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + dir.offsetX * -4, this.yCoord + 1, this.zCoord + dir.offsetZ * -4, dir.getOpposite())
         };
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.machineFEL";
   }

   @Spaghetti("What the fuck were you thinking")
   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupPowerPorts(this.getPorts());
         this.updateAllPorts();
         this.receivePower();
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, 20000000L);
         if (!this.isOn || this.slots[1] == null) {
            this.mode = ItemFELCrystal.EnumWavelengths.NULL;
         } else if (this.slots[1].getItem() instanceof ItemFELCrystal) {
            ItemFELCrystal crystal = (ItemFELCrystal)this.slots[1].getItem();
            this.mode = crystal.wavelength;
         } else {
            this.mode = ItemFELCrystal.EnumWavelengths.NULL;
         }

         int range = 24;
         boolean silexSpacing = false;
         int req = (int)(1250.0 * (this.mode.ordinal() == 0 ? 0.0 : Math.pow(3.0, this.mode.ordinal())));
         if (this.isOn && this.mode != ItemFELCrystal.EnumWavelengths.NULL && this.power < req) {
            this.power = 0L;
         }

         if (this.isOn && this.power >= req && this.mode != ItemFELCrystal.EnumWavelengths.NULL) {
            int distance = this.distance - 1;
            double blx = Math.min(this.xCoord, this.xCoord + dir.offsetX * distance) + 0.2;
            double bux = Math.max(this.xCoord, this.xCoord + dir.offsetX * distance) + 0.8;
            double bly = Math.min(this.yCoord, 1 + this.yCoord + dir.offsetY * distance) + 0.2;
            double buy = Math.max(this.yCoord, 1 + this.yCoord + dir.offsetY * distance) + 0.8;
            double blz = Math.min(this.zCoord, this.zCoord + dir.offsetZ * distance) + 0.2;
            double buz = Math.max(this.zCoord, this.zCoord + dir.offsetZ * distance) + 0.8;

            for (EntityLivingBase entity : this.worldObj
               .getEntitiesWithinAABB(EntityLivingBase.class, AxisAlignedBB.getBoundingBox(blx, bly, blz, bux, buy, buz))) {
               switch (this.mode) {
                  case VISIBLE:
                     entity.addPotionEffect(new PotionEffect(Potion.blindness.id, 235929600, 0));
                  case IR:
                  case UV:
                     entity.setFire(10);
                     break;
                  case GAMMA:
                     ContaminationUtil.contaminate(entity, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.CREATIVE, 25.0F);
                     break;
                  case DRX:
                     ContaminationUtil.applyDigammaData(entity, 0.1F);
               }
            }

            this.power -= req;

            for (int i = 3; i < range; i++) {
               int x = this.xCoord + dir.offsetX * i;
               int y = this.yCoord + 1;
               int z = this.zCoord + dir.offsetZ * i;
               Block b = this.worldObj.getBlock(x, y, z);
               if (!b.getMaterial().isOpaque() && b != Blocks.tnt) {
                  this.distance = range;
                  silexSpacing = false;
               } else if (b == ModBlocks.machine_silex) {
                  TileEntity te = this.worldObj.getTileEntity(x + dir.offsetX, this.yCoord, z + dir.offsetZ);
                  if (te instanceof TileEntitySILEX) {
                     TileEntitySILEX silex = (TileEntitySILEX)te;
                     int meta = silex.getBlockMetadata() - 10;
                     if (!this.rotationIsValid(meta, this.getBlockMetadata() - 10) || i < 5 || silexSpacing) {
                        MachineSILEX silexBlock = (MachineSILEX)silex.getBlockType();
                        silexBlock.breakBlock(this.worldObj, silex.xCoord, silex.yCoord, silex.zCoord, silexBlock, 0);
                        this.worldObj
                           .spawnEntityInWorld(
                              new EntityItem(this.worldObj, x + 0.5, y + 0.5, z + 0.5, new ItemStack(Item.getItemFromBlock(ModBlocks.machine_silex)))
                           );
                     } else if (silex.mode != this.mode) {
                        silex.mode = this.mode;
                        this.missingValidSilex = false;
                        silexSpacing = true;
                     }
                  }
               } else if (b.getMaterial().isOpaque() || b == Blocks.tnt) {
                  this.distance = i;
                  if (b.getMaterial().isLiquid()) {
                     this.worldObj.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "random.fizz", 1.0F, 1.0F);
                     this.worldObj.setBlockToAir(x, y, z);
                  } else {
                     float hardness = b.getExplosionResistance(null);
                     if (hardness < 75.0F && this.worldObj.rand.nextInt(5) == 0) {
                        this.worldObj.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "random.fizz", 1.0F, 1.0F);
                        Block block = (Block)(this.mode != ItemFELCrystal.EnumWavelengths.DRX
                           ? Blocks.fire
                           : (MainRegistry.polaroidID == 11 ? ModBlocks.digamma_matter : ModBlocks.fire_digamma));
                        this.worldObj.setBlock(x, y, z, block);
                        if (this.mode == ItemFELCrystal.EnumWavelengths.DRX) {
                           this.worldObj.setBlock(x, y - 1, z, ModBlocks.ash_digamma);
                        }
                     }
                  }
                  break;
               }
            }
         }

         this.networkPackNT(250);
      } else {
         if (this.power > 1250.0 * Math.pow(2.0, this.mode.ordinal()) && this.isOn && this.mode != ItemFELCrystal.EnumWavelengths.NULL && this.distance - 3 > 0
            )
          {
            this.audioDuration += 2;
         } else {
            this.audioDuration -= 3;
         }

         this.audioDuration = MathHelper.clamp_int(this.audioDuration, 0, 60);
         if (this.audioDuration > 10) {
            if (this.audio == null) {
               this.audio = this.createAudioLoop();
               this.audio.startSound();
            } else if (!this.audio.isPlaying()) {
               this.audio = this.rebootAudio(this.audio);
            }

            this.audio.updateVolume(this.getVolume(2.0F));
            this.audio.updatePitch((this.audioDuration - 10) / 100.0F + 0.5F);
         } else if (this.audio != null) {
            this.audio.stopSound();
            this.audio = null;
         }
      }
   }

   public boolean rotationIsValid(int silexMeta, int felMeta) {
      ForgeDirection silexDir = ForgeDirection.getOrientation(silexMeta);
      ForgeDirection felDir = ForgeDirection.getOrientation(felMeta);
      return silexDir == felDir || silexDir == felDir.getOpposite();
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      BufferUtil.writeString(buf, this.mode.toString());
      buf.writeBoolean(this.isOn);
      buf.writeBoolean(this.missingValidSilex);
      buf.writeInt(this.distance);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.mode = ItemFELCrystal.EnumWavelengths.valueOf(BufferUtil.readString(buf));
      this.isOn = buf.readBoolean();
      this.missingValidSilex = buf.readBoolean();
      this.distance = buf.readInt();
   }

   @Override
   public void handleButtonPacket(int value, int meta) {
      if (meta == 2) {
         this.isOn = !this.isOn;
      }
   }

   public long getPowerScaled(long i) {
      return this.power * i / 20000000L;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.mode = ItemFELCrystal.EnumWavelengths.valueOf(nbt.getString("mode"));
      this.isOn = nbt.getBoolean("isOn");
      this.missingValidSilex = nbt.getBoolean("valid");
      this.distance = nbt.getInteger("distance");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setString("mode", this.mode.toString());
      nbt.setBoolean("isOn", this.isOn);
      nbt.setBoolean("valid", this.missingValidSilex);
      nbt.setInteger("distance", this.distance);
   }

   @Override
   public AudioWrapper createAudioLoop() {
      return MainRegistry.proxy.getLoopedSound("hbm:block.fel", this.xCoord, this.yCoord, this.zCoord, 2.0F, 10.0F, 2.0F);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return INFINITE_EXTENT_AABB;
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
      return 20000000L;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerFEL(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIFEL(player.inventory, this);
   }
}
