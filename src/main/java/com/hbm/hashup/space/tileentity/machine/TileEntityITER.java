// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityITER.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.hashup.space.api.fluid.IFluidStandardTransceiver;
import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import api.hbm.tile.IInfoProviderEC;
import com.hbm.blocks.ModBlocks;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.explosion.ExplosionNT;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.hashup.space.inventory.container.ContainerITER;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Heatable;
import com.hbm.hashup.space.inventory.gui.GUIITER;
import com.hbm.inventory.recipes.BreederRecipes;
import com.hbm.hashup.space.inventory.recipes.FusionRecipesLegacy;
import com.hbm.items.ModItems;
import com.hbm.items.special.ItemFusionShield;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.content.SpacePlanetBlocks;
import com.hbm.hashup.space.content.SpaceMiscItems;
import com.hbm.hashup.space.api.SpaceEnergyCompat;
import com.hbm.hashup.space.api.SpaceFluidCompat;

@Deprecated
public class TileEntityITER
   extends TileEntityMachineBase
   implements IEnergyReceiverMK2,
   IFluidStandardTransceiver,
   IGUIProvider,
   IInfoProviderEC,
   IFluidCopiable,
   IRORValueProvider,
   IRORInteractive {
   public long power;
   public static final long maxPower = 10000000L;
   public static final int powerReq = 100000;
   public FluidTank[] tanks;
   public FluidTank plasma;
   public int progress;
   public static final int duration = 100;
   public long totalRuntime;
   @SideOnly(Side.CLIENT)
   public int blanket;
   public float rotor;
   public float lastRotor;
   public boolean isOn;
   private float rotorSpeed = 0.0F;
   private AudioWrapper audio;
   protected List<DirPos> connections;
   AxisAlignedBB bb = null;

   public TileEntityITER() {
      super(6);
      this.tanks = new FluidTank[4];
      this.tanks[0] = new FluidTank(Fluids.WATER, 1280000);
      this.tanks[1] = new FluidTank(Fluids.ULTRAHOTSTEAM, 128000);
      this.tanks[2] = new FluidTank(Fluids.COOLANT, 16000);
      this.tanks[3] = new FluidTank(Fluids.COOLANT_HOT, 16000);
      this.plasma = new FluidTank(Fluids.PLASMA_DT, 16000);
   }

   @Override
   public String getName() {
      return "container.machineITER";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.updateConnections();
         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, 10000000L);
         if (this.tanks[2].getTankType().hasTrait(FT_Heatable.class)) {
            FT_Heatable trait = this.tanks[2].getTankType().getTrait(FT_Heatable.class);
            FT_Heatable.HeatingStep step = trait.getFirstStep();
            this.tanks[3].setTankType(step.typeProduced);
         } else {
            this.tanks[2].setTankType(Fluids.NONE);
            this.tanks[3].setTankType(Fluids.NONE);
         }

         if (!this.isOn) {
            this.plasma.setFill(0);
         }

         if (this.plasma.getFill() > 0
            && (
               this.plasma.getTankType().temperature >= this.getShield()
                  || this.isOn && this.power < 100000L
                  || this.tanks[2].getFill() == 0
                  || this.tanks[3].getFill() == this.tanks[3].getMaxFill()
            )) {
            this.explode();
         }

         if (this.isOn && this.power >= 100000L) {
            this.power -= 100000L;
            if (this.plasma.getFill() > 0) {
               this.totalRuntime++;
               int delay = FusionRecipesLegacy.getByproductDelay(this.plasma.getTankType());
               if (delay > 0 && this.totalRuntime % delay == 0L) {
                  this.produceByproduct();
               }
            }

            if (this.plasma.getFill() > 0 && this.getShield() != 0) {
               ItemFusionShield.setShieldDamage(this.slots[3], ItemFusionShield.getShieldDamage(this.slots[3]) + 1L);
               if (ItemFusionShield.getShieldDamage(this.slots[3]) > ((ItemFusionShield)this.slots[3].getItem()).maxDamage) {
                  this.slots[3] = null;
                  this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, "hbm:block.shutdown", 5.0F, 1.0F);
                  this.isOn = false;
                  this.markDirty();
               }
            }

            int prod = FusionRecipesLegacy.getSteamProduction(this.plasma.getTankType());
            int lod = FusionRecipesLegacy.getCoolant(this.plasma.getTankType());

            for (int i = 0; i < 20; i++) {
               if (this.plasma.getFill() > 0) {
                  if (this.tanks[0].getFill() >= prod * 10) {
                     this.tanks[0].setFill(this.tanks[0].getFill() - prod * 10);
                     this.tanks[1].setFill(this.tanks[1].getFill() + prod);
                  }

                  if (this.tanks[1].getFill() > this.tanks[1].getMaxFill()) {
                     this.tanks[1].setFill(this.tanks[1].getMaxFill());
                     this.tanks[0].setFill(this.tanks[0].getMaxFill());
                  }

                  if (this.tanks[2].getFill() >= lod) {
                     int coolantToDrain = Math.min(this.tanks[3].getMaxFill(), this.tanks[2].getFill());
                     coolantToDrain = Math.min(lod, this.tanks[1].getMaxFill() - this.tanks[1].getFill());
                     this.tanks[2].setFill(this.tanks[2].getFill() - coolantToDrain);
                     this.tanks[3].setFill(this.tanks[3].getFill() + coolantToDrain);
                  }

                  if (this.tanks[3].getFill() > this.tanks[3].getMaxFill()) {
                     this.tanks[3].setFill(this.tanks[3].getMaxFill());
                     this.tanks[2].setFill(this.tanks[2].getMaxFill());
                  }

                  this.plasma.setFill(this.plasma.getFill() - 1);
               }
            }
         }

         this.doBreederStuff();

         for (DirPos pos : this.getConPos()) {
            if (this.tanks[1].getFill() > 0) {
               com.hbm.hashup.space.api.SpaceFluidCompat.sendFluid(this, this.tanks[1], this.worldObj, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
            }

            if (this.tanks[3].getFill() > 0) {
               com.hbm.hashup.space.api.SpaceFluidCompat.sendFluid(this, this.tanks[3], this.worldObj, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
            }
         }

         this.networkPackNT(250);
      } else {
         this.lastRotor = this.rotor;
         this.rotor = this.rotor + this.rotorSpeed;
         if (this.rotor >= 360.0F) {
            this.rotor -= 360.0F;
            this.lastRotor -= 360.0F;
         }

         if (this.isOn && this.power >= 100000L) {
            this.rotorSpeed = Math.max(0.0F, Math.min(15.0F, this.rotorSpeed + 0.05F));
            if (this.audio == null) {
               this.audio = MainRegistry.proxy.getLoopedSound("hbm:block.fusionReactorRunning", this.xCoord, this.yCoord, this.zCoord, 1.0F, 30.0F, 1.0F);
               this.audio.startSound();
            }

            float rotorSpeed = this.rotorSpeed / 15.0F;
            this.audio.updateVolume(this.getVolume(0.5F * rotorSpeed));
            this.audio.updatePitch(0.25F + 0.75F * rotorSpeed);
         } else {
            this.rotorSpeed = Math.max(0.0F, Math.min(15.0F, this.rotorSpeed - 0.1F));
            if (this.audio != null) {
               if (this.rotorSpeed > 0.0F) {
                  float rotorSpeed = this.rotorSpeed / 15.0F;
                  this.audio.updateVolume(this.getVolume(0.5F * rotorSpeed));
                  this.audio.updatePitch(0.25F + 0.75F * rotorSpeed);
               } else {
                  this.audio.stopSound();
                  this.audio = null;
               }
            }
         }
      }
   }

   private void updateConnections() {
      for (DirPos pos : this.getConPos()) {
         com.hbm.hashup.space.api.SpaceEnergyCompat.trySubscribe(this, this.worldObj, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
         com.hbm.hashup.space.api.SpaceFluidCompat.subscribe(this, this.tanks[0].getTankType(), this.worldObj, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
         com.hbm.hashup.space.api.SpaceFluidCompat.subscribe(this, this.tanks[2].getTankType(), this.worldObj, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
      }
   }

   protected List<DirPos> getConPos() {
      if (this.connections != null && !this.connections.isEmpty()) {
         return this.connections;
      } else {
         this.connections = new ArrayList<>();
         this.connections.add(new DirPos(this.xCoord, this.yCoord + 3, this.zCoord, ForgeDirection.UP));
         this.connections.add(new DirPos(this.xCoord, this.yCoord - 3, this.zCoord, ForgeDirection.DOWN));
         Vec3 vec = Vec3.createVectorHelper(5.75, 0.0, 0.0);

         for (int i = 0; i < 16; i++) {
            vec.rotateAroundY((float) (Math.PI / 8));
            this.connections.add(new DirPos(this.xCoord + (int)vec.xCoord, this.yCoord + 3, this.zCoord + (int)vec.zCoord, ForgeDirection.UP));
            this.connections.add(new DirPos(this.xCoord + (int)vec.xCoord, this.yCoord - 3, this.zCoord + (int)vec.zCoord, ForgeDirection.DOWN));
         }

         return this.connections;
      }
   }

   private void explode() {
      this.disassemble();
      if (this.plasma.getTankType() == Fluids.PLASMA_BF) {
         this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, "hbm:weapon.mukeExplosion", 15.0F, 1.0F);
         ExplosionLarge.spawnShrapnels(this.worldObj, this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, 50);
         ExplosionNT exp = new ExplosionNT(this.worldObj, null, this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, 20.0F)
            .addAttrib(ExplosionNT.ExAttrib.BALEFIRE)
            .addAttrib(ExplosionNT.ExAttrib.NOPARTICLE)
            .addAttrib(ExplosionNT.ExAttrib.NOSOUND)
            .addAttrib(ExplosionNT.ExAttrib.NODROP)
            .overrideResolution(64);
         exp.doExplosionA();
         exp.doExplosionB(false);
         NBTTagCompound data = new NBTTagCompound();
         data.setString("type", "muke");
         data.setBoolean("balefire", true);
         PacketThreading.createAllAroundThreadedPacket(
            new AuxParticlePacketNT(data, this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5),
            new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 250.0)
         );
      } else {
         Vec3 vec = Vec3.createVectorHelper(5.5, 0.0, 0.0);
         vec.rotateAroundY(this.worldObj.rand.nextFloat() * (float) Math.PI * 2.0F);
         this.worldObj
            .newExplosion(
               null,
               this.xCoord + 0.5 + vec.xCoord,
               this.yCoord + 0.5 + this.worldObj.rand.nextGaussian() * 1.5,
               this.zCoord + 0.5 + vec.zCoord,
               2.5F,
               true,
               true
            );
      }
   }

   private void doBreederStuff() {
      if (this.plasma.getFill() == 0) {
         this.progress = 0;
      } else {
         BreederRecipes.BreederRecipe out = BreederRecipes.getOutput(this.slots[1]);
         if (this.slots[1] != null && this.slots[1].getItem() == ModItems.meteorite_sword_irradiated) {
            out = new BreederRecipes.BreederRecipe(ModItems.meteorite_sword_fused, 1000);
         }

         if (this.slots[1] != null && this.slots[1].getItem() == ModItems.meteorite_sword_fused) {
            out = new BreederRecipes.BreederRecipe(ModItems.meteorite_sword_baleful, 4000);
         }

         if (this.slots[1] != null && this.slots[1].getItem() == Item.getItemFromBlock(SpacePlanetBlocks.lattice_log)) {
            out = new BreederRecipes.BreederRecipe(SpaceMiscItems.woodemium_briquette, 4000);
         }

         if (out == null) {
            this.progress = 0;
         } else if (this.slots[2] != null && this.slots[2].stackSize >= this.slots[2].getMaxStackSize()) {
            this.progress = 0;
         } else {
            int level = FusionRecipesLegacy.getBreedingLevel(this.plasma.getTankType());
            if (out.flux > level) {
               this.progress = 0;
            } else {
               this.progress++;
               if (this.progress > 100) {
                  this.progress = 0;
                  if (this.slots[2] != null) {
                     this.slots[2].stackSize++;
                  } else {
                     this.slots[2] = out.output.copy();
                  }

                  this.slots[1].stackSize--;
                  if (this.slots[1].stackSize <= 0) {
                     this.slots[1] = null;
                  }

                  this.markDirty();
               }
            }
         }
      }
   }

   @Override
   public boolean canExtractItem(int slot, ItemStack stack, int side) {
      return slot == 2 || slot == 4;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{1, 2, 4};
   }

   @Override
   public boolean isItemValidForSlot(int i, ItemStack stack) {
      return i == 1 && BreederRecipes.getOutput(stack) != null;
   }

   private void produceByproduct() {
      ItemStack by = FusionRecipesLegacy.getByproduct(this.plasma.getTankType());
      if (by != null) {
         if (this.slots[4] == null) {
            this.slots[4] = by;
         } else {
            if (this.slots[4].getItem() == by.getItem()
               && this.slots[4].getItemDamage() == by.getItemDamage()
               && this.slots[4].stackSize < this.slots[4].getMaxStackSize()) {
               this.slots[4].stackSize++;
            }
         }
      }
   }

   public int getShield() {
      return this.slots[3] != null && this.slots[3].getItem() instanceof ItemFusionShield ? ((ItemFusionShield)this.slots[3].getItem()).maxTemp : 0;
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(this.isOn);
      buf.writeLong(this.power);
      buf.writeInt(this.progress);

      for (FluidTank tank : this.tanks) {
         tank.serialize(buf);
      }

      this.plasma.serialize(buf);
      if (this.slots[3] == null) {
         buf.writeInt(0);
      } else if (this.slots[3].getItem() == ModItems.fusion_shield_tungsten) {
         buf.writeInt(1);
      } else if (this.slots[3].getItem() == ModItems.fusion_shield_desh) {
         buf.writeInt(2);
      } else if (this.slots[3].getItem() == ModItems.fusion_shield_chlorophyte) {
         buf.writeInt(3);
      } else if (this.slots[3].getItem() == ModItems.fusion_shield_vaporwave) {
         buf.writeInt(4);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.isOn = buf.readBoolean();
      this.power = buf.readLong();
      this.progress = buf.readInt();

      for (FluidTank tank : this.tanks) {
         tank.deserialize(buf);
      }

      this.plasma.deserialize(buf);
      this.blanket = buf.readInt();
   }

   @Override
   public void handleButtonPacket(int value, int meta) {
      if (meta == 0) {
         this.isOn = !this.isOn;
      }
   }

   public long getPowerScaled(long i) {
      return this.power * i / 10000000L;
   }

   public long getProgressScaled(long i) {
      return this.progress * i / 100L;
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
      return 10000000L;
   }

   @Override
   public void onChunkUnload() {
      super.onChunkUnload();
      if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   public void invalidate() {
      super.invalidate();
      if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.isOn = nbt.getBoolean("isOn");
      this.totalRuntime = nbt.getLong("totalRuntime");
      this.tanks[0].readFromNBT(nbt, "water");
      this.tanks[1].readFromNBT(nbt, "steam");
      this.tanks[2].readFromNBT(nbt, "coolant");
      this.tanks[3].readFromNBT(nbt, "hotlant");
      this.plasma.readFromNBT(nbt, "plasma");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setBoolean("isOn", this.isOn);
      nbt.setLong("totalRuntime", this.totalRuntime);
      this.tanks[0].writeToNBT(nbt, "water");
      this.tanks[1].writeToNBT(nbt, "steam");
      this.tanks[2].writeToNBT(nbt, "coolant");
      this.tanks[3].writeToNBT(nbt, "hotlant");
      this.plasma.writeToNBT(nbt, "plasma");
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(
            this.xCoord + 0.5 - 8.0,
            this.yCoord + 0.5 - 3.0,
            this.zCoord + 0.5 - 8.0,
            this.xCoord + 0.5 + 8.0,
            this.yCoord + 0.5 + 3.0,
            this.zCoord + 0.5 + 8.0
         );
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   public void disassemble() {
      this.worldObj.func_147480_a(this.xCoord, this.yCoord, this.zCoord, false);
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tanks[1], this.tanks[3]};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0], this.tanks[2]};
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public boolean canConnect(ForgeDirection dir) {
      return dir == ForgeDirection.UP || dir == ForgeDirection.DOWN;
   }

   @Override
   public boolean canConnect(FluidType type, ForgeDirection dir) {
      return dir == ForgeDirection.UP || dir == ForgeDirection.DOWN;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerITER(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIITER(player.inventory, this);
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setBoolean("active", this.isOn && this.plasma.getFill() > 0);
      int output = FusionRecipesLegacy.getSteamProduction(this.plasma.getTankType());
      data.setDouble("consumption", output * 10);
      data.setDouble("outputmb", output);
   }

   @Override
   public FluidTank getTankToPaste() {
      return null;
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:durability", "VAL:durabilitypercent", "FUN:toggle", "FUN:switch!on/off"};
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:durability".equals(name)) {
         return this.slots[3] != null && this.slots[3].getItem() instanceof ItemFusionShield
            ? "" + (((ItemFusionShield)this.slots[3].getItem()).maxDamage - ItemFusionShield.getShieldDamage(this.slots[3]))
            : "0";
      } else if (!"VAL:durabilitypercent".equals(name)) {
         return null;
      } else {
         return this.slots[3] != null && this.slots[3].getItem() instanceof ItemFusionShield
            ? ""
               + (((ItemFusionShield)this.slots[3].getItem()).maxDamage - ItemFusionShield.getShieldDamage(this.slots[3]))
                  * 100L
                  / ((ItemFusionShield)this.slots[3].getItem()).maxDamage
            : "0";
      }
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:toggle".equals(name)) {
         this.isOn = !this.isOn;
         this.markChanged();
         return null;
      } else {
         if ("FUN:switch".equals(name) && params.length > 0) {
            if ("on".equals(params[0])) {
               this.isOn = true;
               this.markChanged();
               return null;
            }

            if ("off".equals(params[0])) {
               this.isOn = false;
               this.markChanged();
               return null;
            }
         }

         return null;
      }
   }
}
