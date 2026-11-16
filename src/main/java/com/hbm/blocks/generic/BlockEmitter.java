package com.hbm.blocks.generic;

import api.hbm.block.IToolable;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.tileentity.TileEntityLoadedBase;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.awt.Color;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockEmitter extends BlockContainer implements IToolable, ITooltipProvider {
   public BlockEmitter() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new BlockEmitter.TileEntityEmitter();
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
      int l = BlockPistonBase.determineOrientation(world, x, y, z, player);
      world.setBlockMetadataWithNotify(x, y, z, l, 2);
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int i, float fx, float fy, float fz) {
      if (world.isRemote) {
         return true;
      } else {
         BlockEmitter.TileEntityEmitter te = (BlockEmitter.TileEntityEmitter)world.getTileEntity(x, y, z);
         if (player.getHeldItem() != null && player.getHeldItem().getItem() instanceof ItemDye) {
            te.color = ItemDye.field_150922_c[player.getHeldItem().getItemDamage()];
            te.markDirty();
            world.markBlockForUpdate(x, y, z);
            player.getHeldItem().stackSize--;
            return true;
         } else {
            return false;
         }
      }
   }

   @Override
   public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, IToolable.ToolType tool) {
      BlockEmitter.TileEntityEmitter te = (BlockEmitter.TileEntityEmitter)world.getTileEntity(x, y, z);
      if (tool == IToolable.ToolType.SCREWDRIVER) {
         te.girth += 0.125F;
         te.markDirty();
         return true;
      } else if (tool == IToolable.ToolType.DEFUSER) {
         te.girth -= 0.125F;
         if (te.girth < 0.125F) {
            te.girth = 0.125F;
         }

         te.markDirty();
         return true;
      } else if (tool == IToolable.ToolType.HAND_DRILL) {
         te.effect = (te.effect + 1) % 5;
         te.markDirty();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      list.add(EnumChatFormatting.GOLD + "Use screwdriver to widen beam");
      list.add(EnumChatFormatting.GOLD + "Use defuser to narrow beam");
      list.add(EnumChatFormatting.GOLD + "Use hand drill to cycle special effects");
      list.add(EnumChatFormatting.GOLD + "Use dye to change color");
   }

   public static class TileEntityEmitter extends TileEntityLoadedBase {
      public static final int range = 100;
      public int color;
      public int beam;
      public float girth = 0.5F;
      public int effect = 0;
      public static final int effectCount = 5;

      public void updateEntity() {
         if (!this.worldObj.isRemote) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata());
            if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
               for (int i = 1; i <= 100; i++) {
                  this.beam = i;
                  int x = this.xCoord + dir.offsetX * i;
                  int y = this.yCoord + dir.offsetY * i;
                  int z = this.zCoord + dir.offsetZ * i;
                  Block b = this.worldObj.getBlock(x, y, z);
                  if (b.isBlockSolid(this.worldObj, x, y, z, dir.ordinal())) {
                     break;
                  }
               }
            }

            if (this.effect == 4 && this.beam > 0 && this.worldObj.getTotalWorldTime() % 5L == 0L) {
               double x = (int)(this.xCoord + dir.offsetX * (this.worldObj.getTotalWorldTime() / 5L) % this.beam) + 0.5;
               double y = (int)(this.yCoord + dir.offsetY * (this.worldObj.getTotalWorldTime() / 5L) % this.beam) + 0.5;
               double z = (int)(this.zCoord + dir.offsetZ * (this.worldObj.getTotalWorldTime() / 5L) % this.beam) + 0.5;
               int prevColor = this.color;
               if (this.color == 0) {
                  this.color = Color.HSBtoRGB((float)this.worldObj.getTotalWorldTime() / 50.0F, 0.5F, 0.25F) & 16777215;
               }

               NBTTagCompound data = new NBTTagCompound();
               data.setString("type", "plasmablast");
               data.setFloat("r", ((this.color & 0xFF0000) >> 16) / 256.0F);
               data.setFloat("g", ((this.color & 0xFF00) >> 8) / 256.0F);
               data.setFloat("b", (this.color & 0xFF) / 256.0F);
               data.setFloat("scale", this.girth * 5.0F);
               if (this.getBlockMetadata() == 2) {
                  data.setFloat("pitch", 90.0F);
               }

               if (this.getBlockMetadata() == 3) {
                  data.setFloat("pitch", -90.0F);
               }

               if (this.getBlockMetadata() == 4) {
                  data.setFloat("pitch", 90.0F);
                  data.setFloat("yaw", 90.0F);
               }

               if (this.getBlockMetadata() == 5) {
                  data.setFloat("pitch", -90.0F);
                  data.setFloat("yaw", 90.0F);
               }

               PacketThreading.createAllAroundThreadedPacket(
                  new AuxParticlePacketNT(data, x, y, z), new TargetPoint(this.worldObj.provider.dimensionId, x, y, z, 100.0)
               );
               this.color = prevColor;
            }

            this.networkPackNT(150);
         }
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
         this.color = nbt.getInteger("color");
         this.girth = nbt.getFloat("girth");
         this.effect = nbt.getInteger("effect");
      }

      @Override
      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         nbt.setInteger("color", this.color);
         nbt.setFloat("girth", this.girth);
         nbt.setInteger("effect", this.effect);
      }

      public AxisAlignedBB getRenderBoundingBox() {
         return TileEntity.INFINITE_EXTENT_AABB;
      }

      @SideOnly(Side.CLIENT)
      public double getMaxRenderDistanceSquared() {
         return 65536.0;
      }

      @Override
      public void serialize(ByteBuf buf) {
         buf.writeInt(this.beam);
         buf.writeInt(this.color);
         buf.writeFloat(this.girth);
         buf.writeInt(this.effect);
      }

      @Override
      public void deserialize(ByteBuf buf) {
         this.beam = buf.readInt();
         this.color = buf.readInt();
         this.girth = buf.readFloat();
         this.effect = buf.readInt();
      }
   }
}
