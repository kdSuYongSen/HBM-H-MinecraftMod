package com.hbm.blocks.machine;

import api.hbm.block.IBlowable;
import api.hbm.block.IToolable;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.PlayerInformPacket;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.util.ChatBuilder;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class MachineFan extends BlockContainer implements IToolable, ITooltipProvider {
   public MachineFan() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new MachineFan.TileEntityFan();
   }

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
      int l = BlockPistonBase.determineOrientation(world, x, y, z, player);
      world.setBlockMetadataWithNotify(x, y, z, l, 2);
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

   public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
      int meta = world.getBlockMetadata(x, y, z);
      if (side != ForgeDirection.UP && side != ForgeDirection.DOWN) {
         if (side == ForgeDirection.NORTH || side == ForgeDirection.SOUTH) {
            return meta != 2 && meta != 3;
         } else {
            return side != ForgeDirection.EAST && side != ForgeDirection.WEST ? false : meta != 4 && meta != 5;
         }
      } else {
         return meta != 0 && meta != 1;
      }
   }

   @Override
   public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, IToolable.ToolType tool) {
      if (tool == IToolable.ToolType.SCREWDRIVER) {
         int meta = world.getBlockMetadata(x, y, z);
         if (meta == 0) {
            world.setBlockMetadataWithNotify(x, y, z, 1, 3);
         }

         if (meta == 1) {
            world.setBlockMetadataWithNotify(x, y, z, 0, 3);
         }

         if (meta == 2) {
            world.setBlockMetadataWithNotify(x, y, z, 3, 3);
         }

         if (meta == 3) {
            world.setBlockMetadataWithNotify(x, y, z, 2, 3);
         }

         if (meta == 4) {
            world.setBlockMetadataWithNotify(x, y, z, 5, 3);
         }

         if (meta == 5) {
            world.setBlockMetadataWithNotify(x, y, z, 4, 3);
         }

         return true;
      } else if (tool == IToolable.ToolType.HAND_DRILL) {
         MachineFan.TileEntityFan tile = (MachineFan.TileEntityFan)world.getTileEntity(x, y, z);
         if (tile != null) {
            tile.falloff = !tile.falloff;
            tile.markDirty();
            if (!world.isRemote) {
               PacketDispatcher.wrapper
                  .sendTo(
                     new PlayerInformPacket(
                        ChatBuilder.start("")
                           .nextTranslation(this.getUnlocalizedName() + (tile.falloff ? ".falloffOn" : ".falloffOff"))
                           .color(EnumChatFormatting.GOLD)
                           .flush(),
                        10
                     ),
                     (EntityPlayerMP)player
                  );
               world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "random.click", 0.5F, 0.5F);
            }
         }

         return true;
      } else if (tool == IToolable.ToolType.DEFUSER) {
         MachineFan.TileEntityFan tile = (MachineFan.TileEntityFan)world.getTileEntity(x, y, z);
         if (tile != null) {
            tile.suck = !tile.suck;
            tile.markDirty();
            if (!world.isRemote) {
               PacketDispatcher.wrapper
                  .sendTo(
                     new PlayerInformPacket(
                        ChatBuilder.start("")
                           .nextTranslation(this.getUnlocalizedName() + (tile.suck ? ".suckOn" : ".suckOff"))
                           .color(EnumChatFormatting.GOLD)
                           .flush(),
                        10
                     ),
                     (EntityPlayerMP)player
                  );
               world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "random.click", 0.5F, 0.5F);
            }
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      this.addStandardInfo(stack, player, list, ext);
   }

   public static class TileEntityFan extends TileEntityLoadedBase {
      public float spin;
      public float prevSpin;
      public boolean falloff = true;
      public boolean suck = false;

      public void updateEntity() {
         this.prevSpin = this.spin;
         if (this.worldObj.isBlockIndirectlyGettingPowered(this.xCoord, this.yCoord, this.zCoord)) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata());
            int range = 10;
            int effRange = 0;
            double push = 0.1;

            for (int i = 1; i <= range; effRange = i++) {
               Block block = this.worldObj.getBlock(this.xCoord + dir.offsetX * i, this.yCoord + dir.offsetY * i, this.zCoord + dir.offsetZ * i);
               boolean blowable = block instanceof IBlowable;
               if (block.isNormalCube() || blowable) {
                  if (!this.worldObj.isRemote && blowable) {
                     ((IBlowable)block)
                        .applyFan(this.worldObj, this.xCoord + dir.offsetX * i, this.yCoord + dir.offsetY * i, this.zCoord + dir.offsetZ * i, dir, i);
                  }
                  break;
               }
            }

            int x = dir.offsetX * effRange;
            int y = dir.offsetY * effRange;
            int z = dir.offsetZ * effRange;

            for (Entity e : this.worldObj
               .getEntitiesWithinAABB(
                  Entity.class,
                  AxisAlignedBB.getBoundingBox(
                        this.xCoord + 0.5 + Math.min(x, 0),
                        this.yCoord + 0.5 + Math.min(y, 0),
                        this.zCoord + 0.5 + Math.min(z, 0),
                        this.xCoord + 0.5 + Math.max(x, 0),
                        this.yCoord + 0.5 + Math.max(y, 0),
                        this.zCoord + 0.5 + Math.max(z, 0)
                     )
                     .expand(0.5, 0.5, 0.5)
               )) {
               double coeff = push;
               if (this.falloff) {
                  double dist = e.getDistance(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5);
                  coeff = push * (1.5 * (1.0 - dist / range / 2.0));
               }

               if (this.suck) {
                  coeff *= -1.0;
               }

               e.motionX = e.motionX + dir.offsetX * coeff;
               e.motionY = e.motionY + dir.offsetY * coeff;
               e.motionZ = e.motionZ + dir.offsetZ * coeff;
            }

            if (this.worldObj.isRemote && this.worldObj.rand.nextInt(30) == 0) {
               double speed = this.suck ? -0.2 : 0.2;
               this.worldObj
                  .spawnParticle(
                     "cloud",
                     this.xCoord + 0.5 + dir.offsetX * 0.5,
                     this.yCoord + 0.5 + dir.offsetY * 0.5,
                     this.zCoord + 0.5 + dir.offsetZ * 0.5,
                     dir.offsetX * speed,
                     dir.offsetY * speed,
                     dir.offsetZ * speed
                  );
            }

            this.spin += 30.0F;
         }

         if (this.spin >= 360.0F) {
            this.prevSpin -= 360.0F;
            this.spin -= 360.0F;
         }

         if (!this.worldObj.isRemote) {
            this.networkPackNT(150);
         }
      }

      @SideOnly(Side.CLIENT)
      public double getMaxRenderDistanceSquared() {
         return 65536.0;
      }

      @Override
      public void readFromNBT(NBTTagCompound nbt) {
         super.readFromNBT(nbt);
         this.falloff = nbt.getBoolean("falloff");
         this.suck = nbt.getBoolean("suck");
      }

      @Override
      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         nbt.setBoolean("falloff", this.falloff);
         nbt.setBoolean("suck", this.suck);
      }

      @Override
      public void serialize(ByteBuf buf) {
         buf.writeBoolean(this.falloff);
         buf.writeBoolean(this.suck);
      }

      @Override
      public void deserialize(ByteBuf buf) {
         this.falloff = buf.readBoolean();
         this.suck = buf.readBoolean();
      }
   }
}
