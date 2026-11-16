package com.hbm.blocks.generic;

import api.hbm.block.IToolable;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.util.ParticleUtil;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import java.util.List;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class PartEmitter extends BlockContainer implements IToolable, ITooltipProvider {
   public PartEmitter() {
      super(Material.iron);
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new PartEmitter.TileEntityPartEmitter();
   }

   @Override
   public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, IToolable.ToolType tool) {
      if (tool == IToolable.ToolType.HAND_DRILL) {
         PartEmitter.TileEntityPartEmitter te = (PartEmitter.TileEntityPartEmitter)world.getTileEntity(x, y, z);
         te.effect = (te.effect + 1) % 4;
         te.markDirty();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      list.add(EnumChatFormatting.GOLD + "Use hand drill to cycle special effects");
   }

   public static class TileEntityPartEmitter extends TileEntity {
      public static final int range = 150;
      public int effect = 0;
      public static final int effectCount = 4;

      public void updateEntity() {
         if (!this.worldObj.isRemote) {
            double x = this.xCoord + 0.5;
            double y = this.yCoord + 0.5;
            double z = this.zCoord + 0.5;
            NBTTagCompound data = new NBTTagCompound();
            if (this.effect == 1) {
               ParticleUtil.spawnGasFlame(
                  this.worldObj,
                  this.xCoord + this.worldObj.rand.nextDouble(),
                  this.yCoord + 4.5 + this.worldObj.rand.nextDouble(),
                  this.zCoord + this.worldObj.rand.nextDouble(),
                  this.worldObj.rand.nextGaussian() * 0.2,
                  0.1,
                  this.worldObj.rand.nextGaussian() * 0.2
               );
            }

            if (this.effect == 2) {
               data.setString("type", "tower");
               data.setFloat("lift", 5.0F);
               data.setFloat("base", 0.25F);
               data.setFloat("max", 5.0F);
               data.setInteger("life", 560 + this.worldObj.rand.nextInt(20));
               data.setInteger("color", 4210752);
            }

            if (this.effect == 3) {
               data.setString("type", "tower");
               data.setFloat("lift", 0.5F);
               data.setFloat("base", 1.0F);
               data.setFloat("max", 10.0F);
               data.setInteger("life", 750 + this.worldObj.rand.nextInt(250));
               x = this.xCoord + 0.5 + this.worldObj.rand.nextDouble() * 3.0 - 1.5;
               y = this.yCoord + 1;
               z = this.zCoord + 0.5 + this.worldObj.rand.nextDouble() * 3.0 - 1.5;
            }

            if (data.hasKey("type")) {
               PacketThreading.createAllAroundThreadedPacket(
                  new AuxParticlePacketNT(data, x, y, z), new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 150.0)
               );
            }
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

      public void readFromNBT(NBTTagCompound nbt) {
         super.readFromNBT(nbt);
         this.effect = nbt.getInteger("effect");
      }

      public void writeToNBT(NBTTagCompound nbt) {
         super.writeToNBT(nbt);
         nbt.setInteger("effect", this.effect);
      }
   }
}
