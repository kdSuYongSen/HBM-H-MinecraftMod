package com.hbm.items.special;

import com.hbm.blocks.rail.IRailNTM;
import com.hbm.entity.train.EntityRailCarBase;
import com.hbm.entity.train.TrainCargoTram;
import com.hbm.entity.train.TrainCargoTramTrailer;
import com.hbm.items.ItemEnumMulti;
import com.hbm.util.EnumUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class ItemTrain extends ItemEnumMulti {
   public ItemTrain() {
      super(ItemTrain.EnumTrainType.class, true, true);
      this.setCreativeTab(null);
      this.setMaxStackSize(1);
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      ItemTrain.EnumTrainType train = EnumUtil.grabEnumSafely(this.theEnum, stack.getItemDamage());
      if (train.engine != null) {
         list.add(EnumChatFormatting.GREEN + "Engine: " + EnumChatFormatting.RESET + train.engine);
      }

      list.add(EnumChatFormatting.GREEN + "Gauge: " + EnumChatFormatting.RESET + train.gauge);
      if (train.maxSpeed != null) {
         list.add(EnumChatFormatting.GREEN + "Max Speed: " + EnumChatFormatting.RESET + train.maxSpeed);
      }

      if (train.acceleration != null) {
         list.add(EnumChatFormatting.GREEN + "Acceleration: " + EnumChatFormatting.RESET + train.acceleration);
      }

      if (train.brakeThreshold != null) {
         list.add(EnumChatFormatting.GREEN + "Engine Brake Threshold: " + EnumChatFormatting.RESET + train.brakeThreshold);
      }

      if (train.parkingBrake != null) {
         list.add(EnumChatFormatting.GREEN + "Parking Brake: " + EnumChatFormatting.RESET + train.parkingBrake);
      }
   }

   public boolean onItemUse(ItemStack stack, EntityPlayer entity, World world, int x, int y, int z, int side, float fx, float fy, float fz) {
      Block b = world.getBlock(x, y, z);
      if (b instanceof IRailNTM) {
         ItemTrain.EnumTrainType type = EnumUtil.grabEnumSafely(this.theEnum, stack.getItemDamage());
         EntityRailCarBase train = null;

         try {
            train = type.train.getConstructor(World.class).newInstance(world);
         } catch (Exception var18) {
         }

         if (train != null && train.getGauge() == ((IRailNTM)b).getGauge(world, x, y, z)) {
            train.setPosition(x + fx, y + fy, z + fz);
            BlockPos anchor = train.getCurrentAnchorPos();
            train.rotationYaw = entity.rotationYaw;
            Vec3 corePos = train.getRelPosAlongRail(anchor, 0.0, new IRailNTM.MoveContext(IRailNTM.RailCheckType.CORE, 0.0));
            if (corePos != null) {
               train.setPosition(corePos.xCoord, corePos.yCoord, corePos.zCoord);
               Vec3 frontPos = train.getRelPosAlongRail(
                  anchor, train.getLengthSpan(), new IRailNTM.MoveContext(IRailNTM.RailCheckType.FRONT, train.getCollisionSpan() - train.getLengthSpan())
               );
               Vec3 backPos = train.getRelPosAlongRail(
                  anchor, -train.getLengthSpan(), new IRailNTM.MoveContext(IRailNTM.RailCheckType.BACK, train.getCollisionSpan() - train.getLengthSpan())
               );
               if (frontPos != null && backPos != null) {
                  if (!world.isRemote) {
                     train.rotationYaw = EntityRailCarBase.generateYaw(frontPos, backPos);
                     world.spawnEntityInWorld(train);
                  }

                  stack.stackSize--;
                  return true;
               }
            }
         }
      }

      return false;
   }

   public static enum EnumTrainType {
      CARGO_TRAM(TrainCargoTram.class, "Electric", "Standard Gauge", "10m/s", "0.2m/s\u00b2", "<1m/s", "Yes"),
      CARGO_TRAM_TRAILER(TrainCargoTramTrailer.class, null, "Standard Gauge", "Yes", null, null, "No");

      public Class<? extends EntityRailCarBase> train;
      public String engine;
      public String maxSpeed;
      public String acceleration;
      public String brakeThreshold;
      public String parkingBrake;
      public String gauge;

      private EnumTrainType(
         Class<? extends EntityRailCarBase> train,
         String engine,
         String gauge,
         String maxSpeed,
         String acceleration,
         String brakeThreshold,
         String parkingBrake
      ) {
         this.train = train;
         this.engine = engine;
         this.maxSpeed = maxSpeed;
         this.acceleration = acceleration;
         this.brakeThreshold = brakeThreshold;
         this.parkingBrake = parkingBrake;
         this.gauge = gauge;
      }
   }
}
