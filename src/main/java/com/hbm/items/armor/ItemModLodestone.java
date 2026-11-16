package com.hbm.items.armor;

import com.hbm.extprop.HbmPlayerProps;
import com.hbm.util.TrackerUtil;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityTrackerEntry;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.Vec3;
import net.minecraft.world.WorldServer;

public class ItemModLodestone extends ItemArmorMod {
   int range;

   public ItemModLodestone(int range) {
      super(7, true, true, true, true);
      this.range = range;
   }

   @Override
   public void addInformation(ItemStack itemstack, EntityPlayer player, List list, boolean bool) {
      list.add(EnumChatFormatting.DARK_GRAY + "Attracts nearby items");
      list.add(EnumChatFormatting.DARK_GRAY + "Item attraction range: " + this.range);
      list.add("");
      super.addInformation(itemstack, player, list, bool);
   }

   @Override
   public void addDesc(List list, ItemStack stack, ItemStack armor) {
      list.add(EnumChatFormatting.DARK_GRAY + "  " + stack.getDisplayName() + " (Magnetic range: " + this.range + ")");
   }

   @Override
   public void modUpdate(EntityLivingBase entity, ItemStack armor) {
      if (!entity.worldObj.isRemote) {
         if (!(entity instanceof EntityPlayer) || HbmPlayerProps.getData((EntityPlayer)entity).isMagnetActive()) {
            for (EntityItem item : entity.worldObj.getEntitiesWithinAABB(EntityItem.class, entity.boundingBox.expand(this.range, this.range, this.range))) {
               Vec3 vec = Vec3.createVectorHelper(entity.posX - item.posX, entity.posY - item.posY, entity.posZ - item.posZ);
               vec = vec.normalize();
               item.motionX = item.motionX + vec.xCoord * 0.75;
               item.motionY = item.motionY + vec.yCoord * 0.75;
               item.motionZ = item.motionZ + vec.zCoord * 0.75;
               if (vec.yCoord > 0.0 && item.motionY < 0.04) {
                  item.motionY += 0.2;
               }

               if (!entity.worldObj.isRemote && entity.worldObj instanceof WorldServer) {
                  EntityTrackerEntry entry = TrackerUtil.getTrackerEntry((WorldServer)entity.worldObj, item.getEntityId());
                  entry.func_151259_a(new S12PacketEntityVelocity(item.getEntityId(), item.motionX, item.motionY, item.motionZ));
               }
            }
         }
      }
   }
}
