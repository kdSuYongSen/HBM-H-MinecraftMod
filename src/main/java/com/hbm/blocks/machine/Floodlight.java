package com.hbm.blocks.machine;

import api.hbm.block.IToolable;
import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.blocks.ModBlocks;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.hbm.util.Compat;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.world.gen.nbt.INBTBlockTransformable;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class Floodlight extends BlockContainer implements IToolable, INBTBlockTransformable {
   public Floodlight(Material mat) {
      super(mat);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new Floodlight.TileEntityFloodlight();
   }

   public int getRenderType() {
      return -1;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public int onBlockPlaced(World world, int x, int y, int z, int side, float fX, float fY, float fZ, int meta) {
      return side;
   }

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
      this.setAngle(world, x, y, z, player, true);
   }

   @Override
   public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, IToolable.ToolType tool) {
      if (tool != IToolable.ToolType.SCREWDRIVER) {
         return false;
      } else {
         this.setAngle(world, x, y, z, player, false);
         return true;
      }
   }

   public void setAngle(World world, int x, int y, int z, EntityLivingBase player, boolean updateMeta) {
      int i = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5) & 3;
      float rotation = player.rotationPitch;
      TileEntity tile = world.getTileEntity(x, y, z);
      if (tile instanceof Floodlight.TileEntityFloodlight) {
         int meta = world.getBlockMetadata(x, y, z) % 6;
         Floodlight.TileEntityFloodlight floodlight = (Floodlight.TileEntityFloodlight)tile;
         if (meta == 0 || meta == 1) {
            if ((i == 0 || i == 2) && updateMeta) {
               world.setBlockMetadataWithNotify(x, y, z, meta + 6, 3);
            }

            if (meta == 1 && (i == 0 || i == 1)) {
               rotation = 180.0F - rotation;
            }

            if (meta == 0 && (i == 0 || i == 3)) {
               rotation = 180.0F - rotation;
            }
         }

         floodlight.rotation = -Math.round(rotation / 5.0F) * 5.0F;
         if (floodlight.isOn) {
            floodlight.destroyLights();
         }

         tile.markDirty();
      }
   }

   @Override
   public int transformMeta(int meta, int coordBaseMode) {
      if (meta < 6) {
         switch (coordBaseMode) {
            case 1:
               switch (meta) {
                  case 2:
                     return 5;
                  case 3:
                     return 4;
                  case 4:
                     return 2;
                  case 5:
                     return 3;
                  default:
                     return meta >= 6 ? this.transformMeta(meta - 6, coordBaseMode) + 6 : meta;
               }
            case 2:
               switch (meta) {
                  case 2:
                     return 3;
                  case 3:
                     return 2;
                  case 4:
                     return 5;
                  case 5:
                     return 4;
                  default:
                     return meta >= 6 ? this.transformMeta(meta - 6, coordBaseMode) + 6 : meta;
               }
            case 3:
               switch (meta) {
                  case 2:
                     return 4;
                  case 3:
                     return 5;
                  case 4:
                     return 3;
                  case 5:
                     return 2;
               }
         }
      }

      return meta >= 6 ? this.transformMeta(meta - 6, coordBaseMode) + 6 : meta;
   }

   @Override
   public Block transformBlock(Block block) {
      return block;
   }

   public static class TileEntityFloodlight extends TileEntityLoadedBase implements IEnergyReceiverMK2 {
      public float rotation;
      protected BlockPos[] lightPos = new BlockPos[15];
      public static final long maxPower = 5000L;
      public long power;
      public int delay;
      public boolean isOn;
      protected TilePort.PortDef[] cachedPorts;
      private boolean isLoaded = true;
      AxisAlignedBB bb = null;

      public TilePort.PortDef[] getPorts() {
         if (this.cachedPorts == null) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() % 6).getOpposite();
            this.cachedPorts = new TilePort.PortDef[]{TilePort.PortDef.make(this.xCoord, this.yCoord, this.zCoord, dir)};
         }

         return this.cachedPorts;
      }

      public void updateEntity() {
         if (!this.worldObj.isRemote) {
            this.setupPowerPorts(this.getPorts());
            this.updateAllPorts();
            this.receivePower();
            if (this.delay > 0) {
               this.delay--;
               return;
            }

            if (this.power >= 100L) {
               this.power -= 100L;
               if (!this.isOn) {
                  this.isOn = true;
                  this.castLights();
                  this.worldObj.markTileEntityChunkModified(this.xCoord, this.yCoord, this.zCoord, this);
                  this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
               } else {
                  long timer = this.worldObj.getTotalWorldTime();
                  if (timer % 5L == 0L) {
                     timer /= 5L;
                     this.castLight((int)Math.abs(timer % this.lightPos.length));
                  }
               }
            } else if (this.isOn) {
               this.isOn = false;
               this.delay = 60;
               this.destroyLights();
               this.worldObj.markTileEntityChunkModified(this.xCoord, this.yCoord, this.zCoord, this);
               this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
            }
         }
      }

      private void castLight(int index) {
         BlockPos newPos = this.getRayEndpoint(index);
         BlockPos oldPos = this.lightPos[index];
         this.lightPos[index] = null;
         if ((newPos == null || !newPos.equals(oldPos)) && oldPos != null) {
            TileEntity tile = Compat.getTileStandard(this.worldObj, oldPos.getX(), oldPos.getY(), oldPos.getZ());
            if (tile instanceof FloodlightBeam.TileEntityFloodlightBeam) {
               FloodlightBeam.TileEntityFloodlightBeam beam = (FloodlightBeam.TileEntityFloodlightBeam)tile;
               if (beam.cache == this) {
                  this.worldObj.setBlock(oldPos.getX(), oldPos.getY(), oldPos.getZ(), Blocks.air, 0, 2);
               }
            }
         }

         if (newPos != null) {
            if (this.worldObj.getBlock(newPos.getX(), newPos.getY(), newPos.getZ()) == Blocks.air) {
               this.worldObj.setBlock(newPos.getX(), newPos.getY(), newPos.getZ(), ModBlocks.floodlight_beam, 0, 2);
               TileEntity tile = Compat.getTileStandard(this.worldObj, newPos.getX(), newPos.getY(), newPos.getZ());
               if (tile instanceof FloodlightBeam.TileEntityFloodlightBeam) {
                  ((FloodlightBeam.TileEntityFloodlightBeam)tile).setSource(this, newPos.getX(), newPos.getY(), newPos.getZ(), index);
               }

               this.lightPos[index] = newPos;
            }

            if (this.worldObj.getBlock(newPos.getX(), newPos.getY(), newPos.getZ()) == ModBlocks.floodlight_beam) {
               this.lightPos[index] = newPos;
            }
         }
      }

      public BlockPos getRayEndpoint(int index) {
         if (index >= 0 && index < this.lightPos.length) {
            int meta = this.getBlockMetadata();
            Vec3 dir = Vec3.createVectorHelper(1.0, 0.0, 0.0);
            float[] angles = this.getVariation(index);
            float rotation = this.rotation;
            if (meta == 1 || meta == 7) {
               rotation = 180.0F - rotation;
            }

            if (meta == 6) {
               rotation = 180.0F - rotation;
            }

            dir.rotateAroundZ((float)(rotation / 180.0 * Math.PI) + angles[0]);
            if (meta == 6) {
               dir.rotateAroundY((float) (Math.PI / 2));
            }

            if (meta == 7) {
               dir.rotateAroundY((float) (Math.PI / 2));
            }

            if (meta == 2) {
               dir.rotateAroundY((float) (Math.PI / 2));
            }

            if (meta == 3) {
               dir.rotateAroundY((float) (-Math.PI / 2));
            }

            if (meta == 4) {
               dir.rotateAroundY((float) Math.PI);
            }

            dir.rotateAroundY(angles[1]);

            for (int i = 1; i < 64; i++) {
               int iX = (int)Math.floor(this.xCoord + 0.5 + dir.xCoord * i);
               int iY = (int)Math.floor(this.yCoord + 0.5 + dir.yCoord * i);
               int iZ = (int)Math.floor(this.zCoord + 0.5 + dir.zCoord * i);
               if (iX != this.xCoord || iY != this.yCoord || iZ != this.zCoord) {
                  Block block = this.worldObj.getBlock(iX, iY, iZ);
                  if (block.getLightOpacity(this.worldObj, iX, iY, iZ) >= 127) {
                     int fX = (int)Math.floor(this.xCoord + 0.5 + dir.xCoord * (i - 1));
                     int fY = (int)Math.floor(this.yCoord + 0.5 + dir.yCoord * (i - 1));
                     int fZ = (int)Math.floor(this.zCoord + 0.5 + dir.zCoord * (i - 1));
                     if (i > 1) {
                        return new BlockPos(fX, fY, fZ);
                     }
                  }
               }
            }

            return null;
         } else {
            return null;
         }
      }

      private void castLights() {
         for (int i = 0; i < this.lightPos.length; i++) {
            this.castLight(i);
         }
      }

      private void destroyLight(int index) {
         BlockPos pos = this.lightPos[index];
         if (pos != null && pos != null && this.worldObj.getBlock(pos.getX(), pos.getY(), pos.getZ()) == ModBlocks.floodlight_beam) {
            this.worldObj.setBlock(pos.getX(), pos.getY(), pos.getZ(), Blocks.air, 0, 2);
         }
      }

      private void destroyLights() {
         for (int i = 0; i < this.lightPos.length; i++) {
            this.destroyLight(i);
         }
      }

      private float[] getVariation(int index) {
         return new float[]{(index / 3 - 2) * 7.5F / 180.0F * (float) Math.PI, (index % 3 - 1) * 15.0F / 180.0F * (float) Math.PI};
      }

      public Packet getDescriptionPacket() {
         NBTTagCompound nbt = new NBTTagCompound();
         this.writeToNBT(nbt);
         return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 0, nbt);
      }

      public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
         this.readFromNBT(pkt.func_148857_g());
      }

      @Override
      public void readFromNBT(NBTTagCompound nbt) {
         super.readFromNBT(nbt);
         this.rotation = nbt.getFloat("rotation");
         this.power = nbt.getLong("power");
         this.isOn = nbt.getBoolean("isOn");
      }

      @Override
      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         nbt.setFloat("rotation", this.rotation);
         nbt.setLong("power", this.power);
         nbt.setBoolean("isOn", this.isOn);
      }

      @Override
      public long getPower() {
         return this.power;
      }

      @Override
      public void setPower(long power) {
         this.power = power;
      }

      @Override
      public long getMaxPower() {
         return 5000L;
      }

      @Override
      public boolean isLoaded() {
         return this.isLoaded;
      }

      @Override
      public void onChunkUnload() {
         this.isLoaded = false;
      }

      public AxisAlignedBB getRenderBoundingBox() {
         if (this.bb == null) {
            this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord - 1, this.zCoord - 1, this.xCoord + 2, this.yCoord + 2, this.zCoord + 2);
         }

         return this.bb;
      }

      @SideOnly(Side.CLIENT)
      public double getMaxRenderDistanceSquared() {
         return 65536.0;
      }
   }
}
