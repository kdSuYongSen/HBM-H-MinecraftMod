package com.hbm.particle.helper;

import com.hbm.handler.threading.PacketThreading;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public interface IParticleCreator {
   @SideOnly(Side.CLIENT)
   void makeParticle(World var1, EntityPlayer var2, TextureManager var3, Random var4, double var5, double var7, double var9, NBTTagCompound var11);

   static void sendPacket(World world, double x, double y, double z, int range, NBTTagCompound data) {
      PacketThreading.createAllAroundThreadedPacket(new AuxParticlePacketNT(data, x, y, z), new TargetPoint(world.provider.dimensionId, x, y, z, range));
   }
}
