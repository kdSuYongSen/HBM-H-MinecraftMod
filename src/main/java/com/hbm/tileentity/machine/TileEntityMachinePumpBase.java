package com.hbm.tileentity.machine;

import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.IConfigurableMachine;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import java.util.HashSet;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;

public abstract class TileEntityMachinePumpBase
   extends TileEntityLoadedBase
   implements IFluidStandardTransceiverMK2,
   IBufPacketReceiver,
   IConfigurableMachine,
   IFluidCopiable {
   public static final HashSet<Block> validBlocks = new HashSet<>();
   public FluidTank water;
   public boolean isOn = false;
   public float rotor;
   public float lastRotor;
   public boolean onGround = false;
   public int groundCheckDelay = 0;
   public static int groundHeight = 70;
   public static int groundDepth = 4;
   public static int steamSpeed = 1000;
   public static int electricSpeed = 10000;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   @Override
   public String getConfigName() {
      return "waterpump";
   }

   @Override
   public void readIfPresent(JsonObject obj) {
      groundHeight = IConfigurableMachine.grab(obj, "I:groundHeight", groundHeight);
      groundDepth = IConfigurableMachine.grab(obj, "I:groundDepth", groundDepth);
      steamSpeed = IConfigurableMachine.grab(obj, "I:steamSpeed", steamSpeed);
      electricSpeed = IConfigurableMachine.grab(obj, "I:electricSpeed", electricSpeed);
   }

   @Override
   public void writeConfig(JsonWriter writer) throws IOException {
      writer.name("I:groundHeight").value(groundHeight);
      writer.name("I:groundDepth").value(groundDepth);
      writer.name("I:steamSpeed").value(steamSpeed);
      writer.name("I:electricSpeed").value(electricSpeed);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.flare(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         if (this.groundCheckDelay > 0) {
            this.groundCheckDelay--;
         } else {
            this.onGround = this.checkGround();
         }

         this.isOn = false;
         if (this.canOperate() && this.yCoord <= groundHeight && this.onGround) {
            this.isOn = true;
            this.operate();
         }

         this.networkPackNT(150);
      } else {
         this.lastRotor = this.rotor;
         if (this.isOn) {
            this.rotor += 10.0F;
         }

         if (this.rotor >= 360.0F) {
            this.rotor -= 360.0F;
            this.lastRotor -= 360.0F;
            MainRegistry.proxy.playSoundClient(this.xCoord, this.yCoord, this.zCoord, "hbm:block.steamEngineOperate", 0.5F, 0.75F);
            MainRegistry.proxy.playSoundClient(this.xCoord, this.yCoord, this.zCoord, "game.neutral.swim.splash", 1.0F, 0.5F);
         }
      }
   }

   protected boolean checkGround() {
      if (this.worldObj.provider.hasNoSky) {
         return false;
      } else {
         int validBlocks = 0;
         int invalidBlocks = 0;

         for (int x = -1; x <= 1; x++) {
            for (int y = -1; y >= -groundDepth; y--) {
               for (int z = -1; z <= 1; z++) {
                  Block b = this.worldObj.getBlock(this.xCoord + x, this.yCoord + y, this.zCoord + z);
                  if (y == -1 && !b.isNormalCube()) {
                     return false;
                  }

                  if (TileEntityMachinePumpBase.validBlocks.contains(b)) {
                     validBlocks++;
                  } else {
                     invalidBlocks++;
                  }
               }
            }
         }

         return validBlocks >= invalidBlocks;
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeBoolean(this.isOn);
      buf.writeBoolean(this.onGround);
      this.water.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.isOn = buf.readBoolean();
      this.onGround = buf.readBoolean();
      this.water.deserialize(buf);
   }

   protected abstract boolean canOperate();

   protected abstract void operate();

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.water};
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.water};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[0];
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 5, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public FluidTank getTankToPaste() {
      return null;
   }

   static {
      validBlocks.add(Blocks.grass);
      validBlocks.add(Blocks.dirt);
      validBlocks.add(Blocks.sand);
      validBlocks.add(Blocks.mycelium);
      validBlocks.add(ModBlocks.waste_earth);
      validBlocks.add(ModBlocks.dirt_dead);
      validBlocks.add(ModBlocks.dirt_oily);
      validBlocks.add(ModBlocks.sand_dirty);
      validBlocks.add(ModBlocks.sand_dirty_red);
   }
}
