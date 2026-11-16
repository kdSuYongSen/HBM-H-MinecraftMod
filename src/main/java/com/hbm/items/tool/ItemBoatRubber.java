package com.hbm.items.tool;

import com.hbm.entity.item.EntityBoatRubber;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;

public class ItemBoatRubber extends Item {
   public ItemBoatRubber() {
      this.maxStackSize = 1;
      this.setCreativeTab(CreativeTabs.tabTransport);
   }

   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      float f = 1.0F;
      float pitch = player.prevRotationPitch + (player.rotationPitch - player.prevRotationPitch) * f;
      float yaw = player.prevRotationYaw + (player.rotationYaw - player.prevRotationYaw) * f;
      double posX = player.prevPosX + (player.posX - player.prevPosX) * f;
      double posY = player.prevPosY + (player.posY - player.prevPosY) * f + 1.62 - player.yOffset;
      double posZ = player.prevPosZ + (player.posZ - player.prevPosZ) * f;
      float compZ = MathHelper.cos(-yaw * (float) (Math.PI / 180.0) - (float) Math.PI);
      float compX = MathHelper.sin(-yaw * (float) (Math.PI / 180.0) - (float) Math.PI);
      float mult = -MathHelper.cos(-pitch * (float) (Math.PI / 180.0));
      float lookY = MathHelper.sin(-pitch * (float) (Math.PI / 180.0));
      float lookX = compX * mult;
      float lookZ = compZ * mult;
      double reach = 5.0;
      Vec3 pos = Vec3.createVectorHelper(posX, posY, posZ);
      Vec3 target = pos.addVector(lookX * reach, lookY * reach, lookZ * reach);
      MovingObjectPosition mop = world.rayTraceBlocks(pos, target, true);
      if (mop == null) {
         return stack;
      } else {
         Vec3 look = player.getLook(f);
         boolean flag = false;
         double width = 1.0;
         List list = world.getEntitiesWithinAABBExcludingEntity(
            player, player.boundingBox.addCoord(look.xCoord * reach, look.yCoord * reach, look.zCoord * reach).expand(width, width, width)
         );

         for (int i = 0; i < list.size(); i++) {
            Entity entity = (Entity)list.get(i);
            if (entity.canBeCollidedWith()) {
               float f10 = entity.getCollisionBorderSize();
               AxisAlignedBB axisalignedbb = entity.boundingBox.expand(f10, f10, f10);
               if (axisalignedbb.isVecInside(pos)) {
                  flag = true;
               }
            }
         }

         if (flag) {
            return stack;
         } else {
            if (mop.typeOfHit == MovingObjectType.BLOCK) {
               int x = mop.blockX;
               int y = mop.blockY;
               int z = mop.blockZ;
               if (world.getBlock(x, y, z) == Blocks.snow_layer) {
                  y--;
               }

               EntityBoatRubber entityboat = new EntityBoatRubber(world, x + 0.5F, y + 1.0F, z + 0.5F);
               entityboat.rotationYaw = ((MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5) & 3) - 1) * 90;
               if (!world.getCollidingBoundingBoxes(entityboat, entityboat.boundingBox.expand(-0.1, -0.1, -0.1)).isEmpty()) {
                  return stack;
               }

               if (!world.isRemote) {
                  world.spawnEntityInWorld(entityboat);
               }

               if (!player.capabilities.isCreativeMode) {
                  stack.stackSize--;
               }
            }

            return stack;
         }
      }
   }
}
