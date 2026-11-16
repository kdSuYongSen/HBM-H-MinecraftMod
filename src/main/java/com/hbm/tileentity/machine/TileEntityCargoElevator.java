package com.hbm.tileentity.machine;

import api.hbm.redstoneoverradio.IRORInteractive;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.util.Compat;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;

public class TileEntityCargoElevator extends TileEntityLoadedBase implements IRORInteractive {
   public int height = 0;
   public int targetExtension;
   public double extension;
   public double prevExtension;
   public double syncExtension;
   private int sync;
   public static final double speed = 0.1;
   public boolean renderPlatform = false;
   AxisAlignedBB bb = null;

   public void updateEntity() {
      this.prevExtension = this.extension;
      if (!this.worldObj.isRemote) {
         if (this.worldObj.getBlock(this.xCoord, this.yCoord - 1, this.zCoord) == ModBlocks.cargo_elevator) {
            int[] pos = ((BlockDummyable)ModBlocks.cargo_elevator).findCore(this.worldObj, this.xCoord, this.yCoord - 1, this.zCoord);
            if (pos != null && pos[0] == this.xCoord && pos[2] == this.zCoord) {
               TileEntityCargoElevator lower = (TileEntityCargoElevator)this.worldObj.getTileEntity(pos[0], pos[1], pos[2]);
               lower.height = lower.height + this.height + 1;

               for (int x = this.xCoord - 1; x < this.xCoord + 2; x++) {
                  for (int z = this.zCoord - 1; z < this.zCoord + 2; z++) {
                     for (int y = this.yCoord; y <= this.yCoord + this.height; y++) {
                        this.worldObj.setBlock(x, y, z, ModBlocks.cargo_elevator, 1, 3);
                     }
                  }
               }

               return;
            }
         }

         if (this.extension < this.targetExtension) {
            this.extension += 0.1;
            this.extension = MathHelper.clamp_double(this.extension, 0.0, this.targetExtension);
         } else if (this.extension > this.targetExtension) {
            this.extension -= 0.1;
            this.extension = MathHelper.clamp_double(this.extension, this.targetExtension, this.height);
         }

         this.extension = MathHelper.clamp_double(this.extension, 0.0, this.height);
         this.renderPlatform = true;
         this.networkPackNT(300);
      } else if (this.sync > 0) {
         this.extension = this.extension + (this.syncExtension - this.extension) / this.sync;
         this.sync--;
      } else {
         this.extension = this.syncExtension;
      }

      if (this.extension != this.prevExtension) {
         double liftUpper = this.yCoord + 1 + Math.max(this.extension, this.prevExtension);
         double liftLower = this.yCoord + 1 + Math.min(this.extension, this.prevExtension);

         for (Entity e : this.worldObj
            .getEntitiesWithinAABB(
               Entity.class, AxisAlignedBB.getBoundingBox(this.xCoord - 0.99, liftLower, this.zCoord - 0.99, this.xCoord + 1.99, liftUpper, this.zCoord + 1.99)
            )) {
            if ((!(e instanceof EntityPlayer) || this.worldObj.isRemote) && e.boundingBox.minY >= liftLower && e.boundingBox.minY <= liftUpper) {
               double delta = e.boundingBox.minY - (this.yCoord + 1 + this.extension);
               e.moveEntity(0.0, -delta, 0.0);
               e.onGround = true;
               e.moveEntity(0.0, -0.125, 0.0);
            }
         }
      }
   }

   public void toggleElevator() {
      if (this.targetExtension == 0) {
         this.targetExtension = this.height;
      } else {
         this.targetExtension = 0;
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(this.renderPlatform);
      buf.writeShort((short)this.height);
      buf.writeDouble(this.extension);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.renderPlatform = buf.readBoolean();
      this.height = buf.readShort();
      this.syncExtension = buf.readDouble();
      if (this.syncExtension > 0.0 && this.syncExtension < this.height) {
         this.sync = 3;
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.extension = nbt.getDouble("extension");
      this.targetExtension = nbt.getInteger("targetExtension");
      this.height = nbt.getInteger("height");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setDouble("extension", this.extension);
      nbt.setInteger("targetExtension", this.targetExtension);
      nbt.setInteger("height", this.height);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      int h = Compat.isModLoaded("angelica") ? 256 - this.yCoord : 1 + this.height;
      if (this.bb == null || this.bb.maxY - this.bb.minY < h) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + h, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:setextension".equals(name) && params.length > 0) {
         this.targetExtension = IRORInteractive.parseInt(params[0], 0, this.height);
         return null;
      } else {
         return null;
      }
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:extension", "FUN:setextension!amount"};
   }
}
