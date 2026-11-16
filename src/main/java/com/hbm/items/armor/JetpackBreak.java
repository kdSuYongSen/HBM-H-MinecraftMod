package com.hbm.items.armor;

import com.hbm.extprop.HbmPlayerProps;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.util.ArmorUtil;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class JetpackBreak extends JetpackFueledBase {
   public static int maxFuel = 1200;

   public JetpackBreak(FluidType fuel, int maxFuel) {
      super(fuel, maxFuel);
   }

   public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
      return "hbm:textures/models/JetPackBlue.png";
   }

   public void onArmorTick(World world, EntityPlayer player, ItemStack stack) {
      HbmPlayerProps props = HbmPlayerProps.getData(player);
      if (!world.isRemote && getFuel(stack) > 0 && (props.isJetpackActive() || !player.onGround && !player.isSneaking() && props.enableBackpack)) {
         NBTTagCompound data = new NBTTagCompound();
         data.setString("type", "jetpack");
         data.setInteger("player", player.getEntityId());
         PacketThreading.createAllAroundThreadedPacket(
            new AuxParticlePacketNT(data, player.posX, player.posY, player.posZ),
            new TargetPoint(world.provider.dimensionId, player.posX, player.posY, player.posZ, 100.0)
         );
      }

      if (getFuel(stack) > 0) {
         boolean playerTriesToHover = player.isSneaking() && props.isJetpackActive();
         boolean playerShouldHover = playerTriesToHover || !player.isSneaking();
         if (props.isJetpackActive() && !playerTriesToHover) {
            player.fallDistance = 0.0F;
            if (player.motionY < 0.4) {
               player.motionY += 0.1;
            }

            world.playSoundEffect(player.posX, player.posY, player.posZ, "hbm:weapon.flamethrowerShoot", 0.25F, 1.5F);
            this.useUpFuel(player, stack, 5);
         } else if (playerShouldHover && !player.onGround && props.enableBackpack) {
            player.fallDistance = 0.0F;
            if (player.motionY < -1.0) {
               player.motionY += 0.2;
            } else if (player.motionY < -0.1) {
               player.motionY += 0.1;
            } else if (player.motionY < 0.0) {
               player.motionY = 0.0;
            }

            player.motionX *= 1.025;
            player.motionZ *= 1.025;
            world.playSoundEffect(player.posX, player.posY, player.posZ, "hbm:weapon.flamethrowerShoot", 0.25F, 1.5F);
            this.useUpFuel(player, stack, 10);
         }

         ArmorUtil.resetFlightTime(player);
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      list.add("Regular jetpack that will automatically hover mid-air.");
      list.add("Sneaking will stop hover mode.");
      list.add("Hover mode will consume less fuel and increase air-mobility.");
      super.addInformation(stack, player, list, ext);
   }
}
