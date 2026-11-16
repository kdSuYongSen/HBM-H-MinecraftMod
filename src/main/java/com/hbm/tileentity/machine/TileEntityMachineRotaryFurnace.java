package com.hbm.tileentity.machine;

import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.container.ContainerMachineRotaryFurnace;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIMachineRotaryFurnace;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.NTMMaterial;
import com.hbm.inventory.recipes.RotaryFurnaceRecipes;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.module.ModuleBurnTime;
import com.hbm.module.portmanager.ModulePortManFluidAdaptive;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.tileentity.IConditionalInvAccess;
import com.hbm.tileentity.IConfigurableMachine;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachinePolluting;
import com.hbm.tileentity.TilePort;
import com.hbm.util.CrucibleUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import java.util.Random;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineRotaryFurnace
   extends TileEntityMachinePolluting
   implements IFluidStandardTransceiverMK2,
   IGUIProvider,
   IFluidCopiable,
   IConditionalInvAccess,
   IConfigurableMachine {
   public FluidTank[] tanks;
   public boolean isProgressing;
   public float progress;
   public int burnTime;
   public double burnHeat = 1.0;
   public int maxBurnTime;
   public int steamUsed = 0;
   public boolean isVenting;
   public Mats.MaterialStack output;
   public static final int maxOutput = MaterialShapes.BLOCK.q(16);
   public int anim;
   public int lastAnim;
   protected ModulePortManFluidAdaptive moduleSteamPorts;
   protected ModulePortManFluidAdaptive moduleFluidPorts;
   public static ModuleBurnTime burnModule = new ModuleBurnTime()
      .setCokeTimeMod(1.25)
      .setRocketTimeMod(1.5)
      .setSolidTimeMod(1.5)
      .setBalefireTimeMod(1.5)
      .setSolidHeatMod(1.5)
      .setRocketHeatMod(3.0)
      .setBalefireHeatMod(10.0);
   public TilePort[] steamPorts;
   public TilePort[] fluidPorts;
   public TilePort[] smokePorts;
   protected TilePort.PortDef[] steamPortDef;
   protected TilePort.PortDef[] fluidPortDef;
   protected TilePort.PortDef[] smokePortDef;
   AxisAlignedBB bb = null;

   public TileEntityMachineRotaryFurnace() {
      super(5, 50);
      this.tanks = new FluidTank[3];
      this.tanks[0] = new FluidTank(Fluids.NONE, 16000);
      this.tanks[1] = new FluidTank(Fluids.STEAM, 12000);
      this.tanks[2] = new FluidTank(Fluids.SPENTSTEAM, 120);
      this.moduleSteamPorts = new ModulePortManFluidAdaptive(this).setInputTanks(this.tanks[1]).setOutputTanks(this.tanks[2]);
      this.moduleFluidPorts = new ModulePortManFluidAdaptive(this).setInputTanks(this.tanks[0]);
   }

   @Override
   public String getName() {
      return "container.machineRotaryFurnace";
   }

   public TilePort.PortDef[] getSteamPorts() {
      if (this.steamPortDef == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.DOWN);
         this.steamPortDef = new TilePort.PortDef[]{
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 1 - rot.offsetX * 2, this.yCoord, this.zCoord - dir.offsetZ * 1 - rot.offsetZ * 2, dir.getOpposite()
            ),
            TilePort.PortDef.make(this.xCoord - dir.offsetX * 1 - rot.offsetX, this.yCoord, this.zCoord - dir.offsetZ * 1 - rot.offsetZ, dir.getOpposite())
         };
      }

      return this.steamPortDef;
   }

   public TilePort.PortDef[] getFluidPorts() {
      if (this.fluidPortDef == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.DOWN);
         this.fluidPortDef = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + dir.offsetX + rot.offsetX * 2, this.yCoord, this.zCoord + dir.offsetZ + rot.offsetZ * 2, rot),
            TilePort.PortDef.make(this.xCoord - dir.offsetX + rot.offsetX * 2, this.yCoord, this.zCoord - dir.offsetZ + rot.offsetZ * 2, rot)
         };
      }

      return this.fluidPortDef;
   }

   public TilePort.PortDef[] getSmokePorts() {
      if (this.smokePortDef == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.DOWN);
         this.smokePortDef = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + rot.offsetX, this.yCoord + 4, this.zCoord + rot.offsetZ, Library.POS_Y)
         };
      }

      return this.smokePortDef;
   }

   @Override
   public void updateEntity() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.DOWN);
      if (!this.worldObj.isRemote) {
         this.moduleSteamPorts.update(this.getSteamPorts());
         this.moduleFluidPorts.update(this.getFluidPorts());
         this.moduleSmokePorts.update(this.getSmokePorts());
         this.tanks[0].setType(3, this.slots);
         if (this.output != null) {
            int prev = this.output.amount;
            Vec3 impact = Vec3.createVectorHelper(0.0, 0.0, 0.0);
            Mats.MaterialStack leftover = CrucibleUtil.pourSingleStack(
               this.worldObj,
               this.xCoord + 0.5 + rot.offsetX * 2.875,
               this.yCoord + 1.25,
               this.zCoord + 0.5 + rot.offsetZ * 2.875,
               6.0,
               true,
               this.output,
               MaterialShapes.INGOT.q(1),
               impact
            );
            this.output = leftover;
            if (prev != this.output.amount) {
               this.output = leftover;
               NBTTagCompound data = new NBTTagCompound();
               data.setString("type", "foundry");
               data.setInteger("color", leftover.material.moltenColor);
               data.setByte("dir", (byte)rot.ordinal());
               data.setFloat("off", 0.625F);
               data.setFloat("base", 0.625F);
               data.setFloat("len", Math.max(1.0F, this.yCoord + 1 - (float)(Math.ceil(impact.yCoord) - 1.125)));
               PacketThreading.createAllAroundThreadedPacket(
                  new AuxParticlePacketNT(data, this.xCoord + 0.5 + rot.offsetX * 2.875, this.yCoord + 0.75, this.zCoord + 0.5 + rot.offsetZ * 2.875),
                  new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord + 0.5, this.yCoord + 1, this.zCoord + 0.5, 50.0)
               );
            }

            if (this.output.amount <= 0) {
               this.output = null;
            }
         }

         RotaryFurnaceRecipes.RotaryFurnaceRecipe recipe = RotaryFurnaceRecipes.getRecipe(
            this.tanks[0].getTankType(), this.slots[0], this.slots[1], this.slots[2]
         );
         this.isProgressing = false;
         if (recipe != null) {
            if (this.burnTime <= 0 && this.slots[4] != null && TileEntityFurnace.isItemFuel(this.slots[4])) {
               this.burnHeat = burnModule.getMod(this.slots[4], burnModule.getModHeat());
               this.maxBurnTime = this.burnTime = burnModule.getBurnTime(this.slots[4]) / 2;
               this.decrStackSize(4, 1);
               this.markChanged();
            }

            float processSpeed = Math.max((float)this.burnHeat, 1.0F);
            float steamUseMult = (float)(10.0 * Math.log10(processSpeed) + 1.0);
            if (this.canProcess(recipe, steamUseMult)) {
               this.progress = this.progress + processSpeed / recipe.duration;
               this.tanks[1].setFill((int)(this.tanks[1].getFill() - recipe.steam * steamUseMult));
               this.steamUsed = (int)(this.steamUsed + recipe.steam * steamUseMult);
               this.isProgressing = true;
               if (this.progress >= 1.0F) {
                  this.progress--;
                  this.consumeItems(recipe);
                  if (this.output == null) {
                     this.output = recipe.output.copy();
                  } else {
                     this.output.amount = this.output.amount + recipe.output.amount;
                  }

                  this.markDirty();
               }

               if (this.burnTime > 0) {
                  this.pollute(PollutionHandler.PollutionType.SOOT, 0.0039999997F);
                  this.burnTime--;
               }
            } else {
               this.progress = 0.0F;
            }

            if (this.steamUsed >= 100) {
               int steamReturn = this.steamUsed / 100;
               int canReturn = this.tanks[2].getMaxFill() - this.tanks[2].getFill();
               int doesReturn = Math.min(steamReturn, canReturn);
               this.steamUsed -= doesReturn * 100;
               this.tanks[2].setFill(this.tanks[2].getFill() + doesReturn);
            }
         } else {
            this.progress = 0.0F;
         }

         this.isVenting = false;
         this.networkPackNT(50);
      } else {
         if (this.burnTime > 0 && MainRegistry.proxy.me().getDistance(this.xCoord, this.yCoord, this.zCoord) < 25.0) {
            Random rand = this.worldObj.rand;
            this.worldObj
               .spawnParticle(
                  "flame",
                  this.xCoord + 0.5 + dir.offsetX * 0.5 + rot.offsetX + rand.nextGaussian() * 0.25,
                  this.yCoord + 0.375,
                  this.zCoord + 0.5 + dir.offsetZ * 0.5 + rot.offsetZ + rand.nextGaussian() * 0.25,
                  0.0,
                  0.0,
                  0.0
               );
         }

         if (this.isVenting && this.worldObj.getTotalWorldTime() % 2L == 0L) {
            NBTTagCompound fx = new NBTTagCompound();
            fx.setString("type", "tower");
            fx.setFloat("lift", 10.0F);
            fx.setFloat("base", 0.25F);
            fx.setFloat("max", 2.5F);
            fx.setInteger("life", 100 + this.worldObj.rand.nextInt(20));
            fx.setInteger("color", 2105376);
            fx.setDouble("posX", this.xCoord + 0.5 + rot.offsetX);
            fx.setDouble("posY", this.yCoord + 5);
            fx.setDouble("posZ", this.zCoord + 0.5 + rot.offsetZ);
            MainRegistry.proxy.effectNT(fx);
         }

         this.lastAnim = this.anim;
         if (this.isProgressing) {
            this.anim = this.anim + (int)Math.max(burnModule.getMod(this.slots[4], burnModule.getModHeat()), 1.0);
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      this.tanks[0].serialize(buf);
      this.tanks[1].serialize(buf);
      this.tanks[2].serialize(buf);
      buf.writeBoolean(this.isVenting);
      buf.writeBoolean(this.isProgressing);
      buf.writeFloat(this.progress);
      buf.writeInt(this.burnTime);
      buf.writeInt(this.maxBurnTime);
      if (this.output != null) {
         buf.writeBoolean(true);
         buf.writeInt(this.output.material.id);
         buf.writeInt(this.output.amount);
      } else {
         buf.writeBoolean(false);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.tanks[0].deserialize(buf);
      this.tanks[1].deserialize(buf);
      this.tanks[2].deserialize(buf);
      this.isVenting = buf.readBoolean();
      this.isProgressing = buf.readBoolean();
      this.progress = buf.readFloat();
      this.burnTime = buf.readInt();
      this.maxBurnTime = buf.readInt();
      if (buf.readBoolean()) {
         this.output = new Mats.MaterialStack(Mats.matById.get(buf.readInt()), buf.readInt());
      } else {
         this.output = null;
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.tanks[0].readFromNBT(nbt, "t0");
      this.tanks[1].readFromNBT(nbt, "t1");
      this.tanks[2].readFromNBT(nbt, "t2");
      this.progress = nbt.getFloat("prog");
      this.burnTime = nbt.getInteger("burn");
      this.burnHeat = nbt.getDouble("heat");
      this.maxBurnTime = nbt.getInteger("maxBurn");
      if (nbt.hasKey("outType")) {
         NTMMaterial mat = Mats.matById.get(nbt.getInteger("outType"));
         this.output = new Mats.MaterialStack(mat, nbt.getInteger("outAmount"));
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.tanks[0].writeToNBT(nbt, "t0");
      this.tanks[1].writeToNBT(nbt, "t1");
      this.tanks[2].writeToNBT(nbt, "t2");
      nbt.setFloat("prog", this.progress);
      nbt.setInteger("burn", this.burnTime);
      nbt.setDouble("heat", this.burnHeat);
      nbt.setInteger("maxBurn", this.maxBurnTime);
      if (this.output != null) {
         nbt.setInteger("outType", this.output.material.id);
         nbt.setInteger("outAmount", this.output.amount);
      }
   }

   public boolean canProcess(RotaryFurnaceRecipes.RotaryFurnaceRecipe recipe, float steamUseMult) {
      if (this.burnTime <= 0) {
         return false;
      } else {
         if (recipe.fluid != null) {
            if (this.tanks[0].getTankType() != recipe.fluid.type) {
               return false;
            }

            if (this.tanks[0].getFill() < recipe.fluid.fill) {
               return false;
            }
         }

         if (this.tanks[1].getFill() < recipe.steam * steamUseMult) {
            return false;
         } else if (this.tanks[2].getMaxFill() - this.tanks[2].getFill() < recipe.steam * steamUseMult / 100.0F) {
            return false;
         } else if (this.steamUsed > 100) {
            return false;
         } else {
            if (this.output != null) {
               if (this.output.material != recipe.output.material) {
                  return false;
               }

               if (this.output.amount + recipe.output.amount > maxOutput) {
                  return false;
               }
            }

            return true;
         }
      }
   }

   public void consumeItems(RotaryFurnaceRecipes.RotaryFurnaceRecipe recipe) {
      for (RecipesCommon.AStack aStack : recipe.ingredients) {
         for (int i = 0; i < 3; i++) {
            ItemStack stack = this.slots[i];
            if (aStack.matchesRecipe(stack, true) && stack.stackSize >= aStack.stacksize) {
               this.decrStackSize(i, aStack.stacksize);
               break;
            }
         }
      }

      if (recipe.fluid != null) {
         this.tanks[0].setFill(this.tanks[0].getFill() - recipe.fluid.fill);
      }
   }

   @Override
   protected void vent() {
      this.isVenting = true;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[0];
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      return slot < 3 || slot == 4;
   }

   @Override
   public boolean canExtractItem(int slot, ItemStack stack, int side) {
      return false;
   }

   @Override
   public boolean isItemValidForSlot(int x, int y, int z, int slot, ItemStack stack) {
      return slot < 3 || slot == 4;
   }

   @Override
   public boolean canExtractItem(int x, int y, int z, int slot, ItemStack stack, int side) {
      return false;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 2, this.yCoord, this.zCoord - 2, this.xCoord + 3, this.yCoord + 5, this.zCoord + 3);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int x, int y, int z, int side) {
      BlockPos pos = new BlockPos(x, y, z);
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      BlockPos core = new BlockPos(this.xCoord, this.yCoord, this.zCoord);
      if (side == dir.getOpposite().ordinal() && pos.equals(core.clone().offset(dir, -1).offset(rot, -2))) {
         return new int[]{0};
      } else if (side == dir.getOpposite().ordinal() && pos.equals(core.clone().offset(dir, -1).offset(rot, -1))) {
         return new int[]{1};
      } else if (side == dir.getOpposite().ordinal() && pos.equals(core.clone().offset(dir, -1))) {
         return new int[]{2};
      } else {
         return side == dir.ordinal() && pos.equals(core.clone().offset(dir, 1).offset(rot, -1)) ? new int[]{4} : new int[0];
      }
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.tanks[0], this.tanks[1], this.tanks[2], this.smoke};
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tanks[2], this.smoke};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0], this.tanks[1]};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineRotaryFurnace(player.inventory, this);
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineRotaryFurnace(player.inventory, this);
   }

   @Override
   public String getConfigName() {
      return "rotaryfurnace";
   }

   @Override
   public void readIfPresent(JsonObject obj) {
      if (obj.has("burnModule")) {
         burnModule.readIfPresent(obj.get("M:burnModule").getAsJsonObject());
      }
   }

   @Override
   public void writeConfig(JsonWriter writer) throws IOException {
      writer.name("M:burnModule").beginObject();
      burnModule.writeConfig(writer);
      writer.endObject();
   }
}
