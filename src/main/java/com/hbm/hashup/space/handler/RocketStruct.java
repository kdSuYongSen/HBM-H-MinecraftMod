// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/handler/RocketStruct.java（1:1，仅重写包名）
package com.hbm.hashup.space.handler;

import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.SolarSystem;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.items.ModItems;
import com.hbm.hashup.space.items.weapon.SpaceItemCustomMissilePart;
import com.hbm.hashup.space.render.util.SpaceMissilePart;
import com.hbm.util.BufferUtil;
import com.hbm.util.Tuple;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.entity.DataWatcher;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import com.hbm.hashup.space.content.SpaceMissileParts;

public class RocketStruct {
   public SpaceMissilePart capsule;
   public ArrayList<RocketStruct.RocketStage> stages = new ArrayList<>();
   public int satFreq = 0;
   public List<String> extraIssues = new ArrayList<>();
   public static final int MAX_STAGES = 5;

   public RocketStruct() {
   }

   public RocketStruct(ItemStack capsule) {
      this.capsule = SpaceMissilePart.getPart(capsule);
   }

   public RocketStruct(SpaceMissilePart capsule) {
      this.capsule = capsule;
   }

   public void addStage(ItemStack fuselage, ItemStack fins, ItemStack thruster) {
      this.addStage(
         SpaceMissilePart.getPart(fuselage),
         SpaceMissilePart.getPart(fins),
         SpaceMissilePart.getPart(thruster),
         fuselage != null ? fuselage.stackSize : 1,
         thruster != null ? thruster.stackSize : 1
      );
   }

   public void addStage(SpaceMissilePart fuselage, SpaceMissilePart fins, SpaceMissilePart thruster, int fuselageCount, int thrusterCount) {
      RocketStruct.RocketStage stage = new RocketStruct.RocketStage();
      stage.fuselage = fuselage;
      stage.fins = fins;
      stage.thruster = thruster;
      stage.fuselageCount = fuselageCount;
      stage.thrusterCount = thrusterCount;
      this.stages.add(0, stage);
   }

   public boolean validate() {
      if (this.extraIssues.size() > 0) {
         return false;
      } else if (this.capsule != null && this.capsule.type == SpaceItemCustomMissilePart.PartType.WARHEAD) {
         if (this.capsule.part.attributes[0] != SpaceItemCustomMissilePart.WarheadType.APOLLO
            && this.capsule.part.attributes[0] != SpaceItemCustomMissilePart.WarheadType.SATELLITE) {
            return false;
         } else if (this.stages.size() == 0) {
            return false;
         } else {
            for (RocketStruct.RocketStage stage : this.stages) {
               if (stage.fuselage != null && stage.fuselage.type == SpaceItemCustomMissilePart.PartType.FUSELAGE) {
                  if (stage.fins != null && stage.fins.type != SpaceItemCustomMissilePart.PartType.FINS) {
                     return false;
                  }

                  if (stage.thruster != null && stage.thruster.type == SpaceItemCustomMissilePart.PartType.THRUSTER) {
                     if (stage.thrusterCount <= stage.fuselageCount && stage.fuselageCount % stage.thrusterCount == 0) {
                        if (stage.fuselage.part.attributes[0] != SpaceItemCustomMissilePart.FuelType.ANY
                           && stage.fuselage.part.attributes[0] != stage.thruster.part.attributes[0]) {
                           return false;
                        }
                        continue;
                     }

                     return false;
                  }

                  return false;
               }

               return false;
            }

            return true;
         }
      } else {
         return false;
      }
   }

   public void addIssue(String issue) {
      this.extraIssues.add(issue);
   }

   public List<String> findIssues(int stageNum, CelestialBody from, CelestialBody to, boolean fromOrbit, boolean toOrbit) {
      List<String> issues = new ArrayList<>();
      if (this.capsule == null && this.stages.size() == 0) {
         return issues;
      } else {
         if (this.capsule == null
            || this.capsule.part.attributes[0] != SpaceItemCustomMissilePart.WarheadType.APOLLO
               && this.capsule.part.attributes[0] != SpaceItemCustomMissilePart.WarheadType.SATELLITE) {
            issues.add(EnumChatFormatting.RED + "Invalid Capsule/Satellite");
         }

         if (stageNum < this.stages.size()) {
            RocketStruct.RocketStage stage = this.stages.get(stageNum);
            issues.add("Dry mass: " + this.getLaunchMass(stageNum) + "kg");
            issues.add("Wet mass: " + this.getWetMass(stageNum) + "kg");
            if (stage.thruster != null) {
               issues.add("Thrust: " + this.getThrust(stage) + "N");
               issues.add("ISP: " + this.getISP(stage) + "s");
            }
         }

         for (int i = 0; i < this.stages.size(); i++) {
            RocketStruct.RocketStage stage = this.stages.get(i);
            if (stage.fuselage == null) {
               issues.add(EnumChatFormatting.RED + "Stage " + (i + 1) + " missing fuselage");
            }

            if (stage.thruster == null) {
               issues.add(EnumChatFormatting.RED + "Stage " + (i + 1) + " missing thruster");
            }

            if (stage.fuselage != null && stage.thruster != null) {
               if (stage.thrusterCount > stage.fuselageCount) {
                  issues.add(EnumChatFormatting.RED + "Stage " + (i + 1) + " too many thrusters");
               }

               if (stage.fuselageCount % stage.thrusterCount != 0) {
                  issues.add(EnumChatFormatting.RED + "Stage " + (i + 1) + " uneven thrusters");
               }

               if (stage.fuselage.part.attributes[0] != SpaceItemCustomMissilePart.FuelType.ANY
                  && stage.fuselage.part.attributes[0] != stage.thruster.part.attributes[0]) {
                  issues.add(EnumChatFormatting.RED + "Stage " + (i + 1) + " fuel mismatch");
               }

               if (i > 0 && stage.fins == null) {
                  issues.add(EnumChatFormatting.YELLOW + "Stage " + (i + 1) + " lacks landing legs");
               }
            }
         }

         if (from != null && to != null) {
            int fuelRequirement = this.getFuelRequired(stageNum, from, to, fromOrbit, toOrbit);
            int fuelCapacity = this.getFuelCapacity(stageNum);
            if (fuelRequirement == Integer.MAX_VALUE) {
               issues.add(EnumChatFormatting.YELLOW + "Insufficient thrust");
            } else if (fuelCapacity < fuelRequirement) {
               issues.add(EnumChatFormatting.YELLOW + "Insufficient fuel: " + fuelCapacity + "/" + fuelRequirement + "mB");
            } else if (fuelCapacity > 0 && fuelRequirement > 0) {
               issues.add(EnumChatFormatting.GREEN + "Trip possible! " + fuelCapacity + "/" + fuelRequirement + "mB");
            }
         }

         for (String issue : this.extraIssues) {
            issues.add(issue);
         }

         return issues;
      }
   }

   public Map<FluidType, Integer> getFillRequirement() {
      Map<FluidType, Integer> tanks = new HashMap<>();

      for (RocketStruct.RocketStage stage : this.stages) {
         if (stage.thruster != null && stage.fuselage != null) {
            FluidType fuel = stage.thruster.part.getFuel();
            FluidType oxidizer = stage.thruster.part.getOxidizer();
            if (fuel != null) {
               int amount = stage.fuselage.part.getTankSize() * stage.fuselageCount;
               if (tanks.containsKey(fuel)) {
                  amount += tanks.get(fuel);
               }

               tanks.put(fuel, amount);
            }

            if (oxidizer != null) {
               int amount = stage.fuselage.part.getTankSize() * stage.fuselageCount;
               if (tanks.containsKey(oxidizer)) {
                  amount += tanks.get(oxidizer);
               }

               tanks.put(oxidizer, amount);
            }
         }
      }

      return tanks;
   }

   public boolean hasSufficientFuel(CelestialBody from, CelestialBody to, boolean fromOrbit, boolean toOrbit) {
      if (this.capsule.part == SpaceMissileParts.rp_pod_20) {
         return from == to && (fromOrbit || toOrbit);
      } else if (this.stages.size() != 0) {
         int fuelRequirement = this.getFuelRequired(0, from, to, fromOrbit, toOrbit);
         int fuelCapacity = this.getFuelCapacity(0);
         return fuelCapacity >= fuelRequirement;
      } else {
         return from == to && fromOrbit && !toOrbit;
      }
   }

   private int getFuelCapacity(int stageNum) {
      if (stageNum >= this.stages.size()) {
         return -1;
      } else {
         RocketStruct.RocketStage stage = this.stages.get(stageNum);
         return stage.fuselage == null ? -1 : stage.fuselage.part.getTankSize() * stage.fuselageCount;
      }
   }

   private int getFuelRequired(int stageNum, CelestialBody from, CelestialBody to, boolean fromOrbit, boolean toOrbit) {
      if (stageNum >= this.stages.size()) {
         return -1;
      } else {
         RocketStruct.RocketStage stage = this.stages.get(stageNum);
         if (stage.fuselage != null && stage.thruster != null) {
            int rocketMass = this.getLaunchMass(stageNum);
            int thrust = this.getThrust(stage);
            int isp = this.getISP(stage);
            return SolarSystem.getCostBetween(from, to, rocketMass, thrust, isp, fromOrbit, toOrbit);
         } else {
            return -1;
         }
      }
   }

   public int getThrust() {
      return this.getThrust(this.stages.get(0));
   }

   private int getThrust(RocketStruct.RocketStage stage) {
      return stage.thruster.part.getThrust() * stage.thrusterCount;
   }

   private int getISP(RocketStruct.RocketStage stage) {
      return stage.thruster.part.getISP();
   }

   public int getLaunchMass() {
      return this.getMass(0, false);
   }

   public int getLaunchMass(int stageNum) {
      return this.getMass(stageNum, false);
   }

   public int getWetMass(int stageNum) {
      return this.getMass(stageNum, true);
   }

   private int getMass(int stageNum, boolean wet) {
      int mass = 0;
      if (this.capsule != null) {
         mass += this.capsule.part.mass;
      }

      for (int i = stageNum; i < this.stages.size(); i++) {
         RocketStruct.RocketStage stage = this.stages.get(i);
         if (stage.fuselage != null) {
            mass += stage.fuselage.part.mass * stage.fuselageCount;
         }

         if (stage.thruster != null) {
            mass += stage.thruster.part.mass * stage.thrusterCount;
         }

         if (stage.fuselage != null && (i > stageNum || wet)) {
            mass += stage.fuselage.part.getTankSize() * stage.fuselageCount / 4;
         }
      }

      return MathHelper.ceiling_float_int(mass);
   }

   public double getHeight() {
      double height = 0.0;
      if (this.capsule != null) {
         height += this.capsule.height;
      }

      boolean isDeployed = true;

      for (RocketStruct.RocketStage stage : this.stages) {
         if (stage.fuselage != null) {
            height += stage.fuselage.height * stage.getStack();
         }

         height += Math.max(stage.thruster != null ? stage.thruster.height : 0.0, isDeployed && stage.fins != null ? stage.fins.height : 0.0);
         isDeployed = false;
      }

      return height;
   }

   public double getHeight(int stageNum) {
      double height = 0.0;
      if (this.stages.size() > 0) {
         RocketStruct.RocketStage stage = this.stages.get(Math.min(stageNum, this.stages.size() - 1));
         if (stage.fuselage != null) {
            height += stage.fuselage.height * stage.getStack();
         }

         height += Math.max(stage.thruster != null ? stage.thruster.height : 0.0, stageNum == 0 && stage.fins != null ? stage.fins.height : 0.0);
      }

      if ((this.stages.size() == 0 || stageNum == this.stages.size() - 1) && this.capsule != null) {
         height += this.capsule.height;
      }

      return height;
   }

   public double getOffset(int stageNum) {
      double height = 0.0;

      for (int i = 0; i < Math.min(stageNum, this.stages.size() - 1); i++) {
         RocketStruct.RocketStage stage = this.stages.get(i);
         if (stage.fuselage != null) {
            height += stage.fuselage.height * stage.getStack();
         }

         height += Math.max(stage.thruster != null ? stage.thruster.height : 0.0, i == 0 && stage.fins != null ? stage.fins.height : 0.0);
      }

      return height;
   }

   public void writeToByteBuffer(ByteBuf buf) {
      buf.writeInt(SpaceMissilePart.getId(this.capsule));
      buf.writeInt(this.stages.size());

      for (RocketStruct.RocketStage stage : this.stages) {
         buf.writeInt(SpaceMissilePart.getId(stage.fuselage));
         buf.writeInt(SpaceMissilePart.getId(stage.fins));
         buf.writeInt(SpaceMissilePart.getId(stage.thruster));
         buf.writeByte(stage.fuselageCount);
         buf.writeByte(stage.thrusterCount);
      }

      buf.writeInt(this.extraIssues.size());

      for (String issue : this.extraIssues) {
         BufferUtil.writeString(buf, issue);
      }
   }

   public static RocketStruct readFromByteBuffer(ByteBuf buf) {
      RocketStruct rocket = new RocketStruct();
      rocket.capsule = SpaceMissilePart.getPart(buf.readInt());
      int count = buf.readInt();

      for (int i = 0; i < count; i++) {
         RocketStruct.RocketStage stage = new RocketStruct.RocketStage();
         stage.fuselage = SpaceMissilePart.getPart(buf.readInt());
         stage.fins = SpaceMissilePart.getPart(buf.readInt());
         stage.thruster = SpaceMissilePart.getPart(buf.readInt());
         stage.fuselageCount = buf.readByte();
         stage.thrusterCount = buf.readByte();
         rocket.stages.add(stage);
      }

      count = buf.readInt();

      for (int i = 0; i < count; i++) {
         rocket.extraIssues.add(BufferUtil.readString(buf));
      }

      return rocket;
   }

   public void writeToNBT(NBTTagCompound nbt) {
      nbt.setInteger("capsule", SpaceMissilePart.getId(this.capsule));
      NBTTagList stagesTag = new NBTTagList();

      for (RocketStruct.RocketStage stage : this.stages) {
         NBTTagCompound stageTag = new NBTTagCompound();
         stageTag.setInteger("fuselage", SpaceMissilePart.getId(stage.fuselage));
         stageTag.setInteger("fins", SpaceMissilePart.getId(stage.fins));
         stageTag.setInteger("thruster", SpaceMissilePart.getId(stage.thruster));
         stageTag.setInteger("fc", stage.fuselageCount);
         stageTag.setInteger("tc", stage.thrusterCount);
         stagesTag.appendTag(stageTag);
      }

      nbt.setTag("stages", stagesTag);
      nbt.setInteger("freq", this.satFreq);
   }

   public static RocketStruct readFromNBT(NBTTagCompound nbt) {
      RocketStruct rocket = new RocketStruct();
      rocket.capsule = SpaceMissilePart.getPart(nbt.getInteger("capsule"));
      NBTTagList stagesTag = nbt.getTagList("stages", 10);

      for (int i = 0; i < stagesTag.tagCount(); i++) {
         NBTTagCompound stageTag = stagesTag.getCompoundTagAt(i);
         RocketStruct.RocketStage stage = new RocketStruct.RocketStage();
         stage.fuselage = SpaceMissilePart.getPart(stageTag.getInteger("fuselage"));
         stage.fins = SpaceMissilePart.getPart(stageTag.getInteger("fins"));
         stage.thruster = SpaceMissilePart.getPart(stageTag.getInteger("thruster"));
         stage.fuselageCount = Math.max(stageTag.getInteger("fc"), 1);
         stage.thrusterCount = Math.max(stageTag.getInteger("tc"), 1);
         rocket.stages.add(stage);
      }

      return rocket;
   }

   public static void setupDataWatcher(DataWatcher watcher, int start) {
      watcher.addObject(start, 0);
      watcher.addObject(start + 1, 0);

      for (int i = 0; i < 5; i++) {
         watcher.addObject(start + i * 2 + 2, 0);
         watcher.addObject(start + i * 2 + 3, 0);
      }
   }

   public void writeToDataWatcher(DataWatcher watcher, int start) {
      watcher.updateObject(start, SpaceMissilePart.getId(this.capsule));
      watcher.updateObject(start + 1, this.stages.size());

      for (int i = 0; i < this.stages.size(); i++) {
         Tuple.Pair<Integer, Integer> watchable = this.stages.get(i).zipWatchable();
         watcher.updateObject(start + i * 2 + 2, watchable.key);
         watcher.updateObject(start + i * 2 + 3, watchable.value);
      }
   }

   public static RocketStruct readFromDataWatcher(DataWatcher watcher, int start) {
      RocketStruct rocket = new RocketStruct();
      rocket.capsule = SpaceMissilePart.getPart(watcher.getWatchableObjectInt(start));
      int count = watcher.getWatchableObjectInt(start + 1);

      for (int i = 0; i < count; i++) {
         Tuple.Pair<Integer, Integer> watchable = new Tuple.Pair<>(
            watcher.getWatchableObjectInt(start + i * 2 + 2), watcher.getWatchableObjectInt(start + i * 2 + 3)
         );
         rocket.stages.add(RocketStruct.RocketStage.unzipWatchable(watchable));
      }

      if (rocket.capsule == null) {
         rocket.capsule = SpaceMissilePart.getPart(SpaceMissileParts.rp_capsule_20);
      }

      return rocket;
   }

   public static class RocketStage {
      public SpaceMissilePart fuselage;
      public SpaceMissilePart fins;
      public SpaceMissilePart thruster;
      public int fuselageCount = 1;
      public int thrusterCount = 1;

      public Tuple.Pair<Integer, Integer> zipWatchable() {
         int first = SpaceMissilePart.getId(this.fuselage) << 16 | SpaceMissilePart.getId(this.fins);
         int second = SpaceMissilePart.getId(this.thruster) << 16 | this.fuselageCount << 8 | this.thrusterCount;
         return new Tuple.Pair<>(first, second);
      }

      public static RocketStruct.RocketStage unzipWatchable(Tuple.Pair<Integer, Integer> pair) {
         RocketStruct.RocketStage stage = new RocketStruct.RocketStage();
         stage.fuselage = SpaceMissilePart.getPart(pair.key >> 16);
         stage.fins = SpaceMissilePart.getPart(pair.key & 65535);
         stage.thruster = SpaceMissilePart.getPart(pair.value >> 16);
         stage.fuselageCount = pair.value >> 8 & 0xFF;
         stage.thrusterCount = pair.value & 0xFF;
         return stage;
      }

      public int getStack() {
         return Math.max(this.fuselageCount / this.thrusterCount, 1);
      }

      public int getCluster() {
         return Math.max(this.fuselageCount / this.getStack(), 1);
      }
   }
}
