package com.hbm.saveddata.satellites;

import com.hbm.inventory.recipes.SpaceAssemblerRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemDrive;
import com.hbm.items.special.ItemSatellite;
import com.hbm.util.BobMathUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

public class SatelliteScience extends SatelliteBase {
   public static final int COOLDOWN = 18000;
   public long lastScience;
   public static final int SENSOR_DURATION = 7200000;
   public int sensorProgress;
   public int sensorCount;
   public int assemblerCount;
   public double assemblerProgress;
   public List<SatelliteScience.AssemblerTask> assemblerTasks = new ArrayList<>();

   @Override
   public String getType() {
      return "SCIENCE_PROBE";
   }

   @Override
   public boolean hasData(World world) {
      if (super.hasData(world)) {
         return true;
      } else {
         if (world.getTotalWorldTime() > this.lastScience + 18000L) {
            this.produceData(ItemDrive.EnumDriveType.DISK_EMPTY, ItemDrive.EnumDriveType.DISK_FLIGHTDATA);
            this.lastScience = world.getTotalWorldTime();
            this.markDirty();
         }

         return super.hasData(world);
      }
   }

   @Override
   public void onPartDelivered(World world, ItemStack part) {
      if (part.getItem() == ModItems.satellite) {
         if (part.getItemDamage() == ItemSatellite.EnumSatType.SCIENCE_SENSOR.ordinal()) {
            this.sensorCount++;
         }

         if (part.getItemDamage() == ItemSatellite.EnumSatType.SCIENCE_ASSEMBLER.ordinal()) {
            this.assemblerCount++;
         }

         this.markDirty();
      } else {
         GenericRecipe recipe = SpaceAssemblerRecipes.INSTANCE.getRecipe(part);
         if (recipe != null) {
            this.assemblerTasks.add(new SatelliteScience.AssemblerTask(recipe));
            this.markDirty();
         }
      }
   }

   @Override
   public void onUpdateTick(World world) {
      if (this.sensorProgress < 7200000) {
         if (this.sensorCount > 0) {
            this.sensorProgress = this.sensorProgress + this.sensorCount;
            this.markDirty();
         }
      } else {
         this.sensorProgress = 0;
         this.produceData(ItemDrive.EnumDriveType.DISK_EMPTY, ItemDrive.EnumDriveType.DISK_ORBITDATA);
         this.markDirty();
      }

      if (this.assemblerCount > 0 && this.requestableSlots.length <= 0 && this.assemblerTasks.size() > 0) {
         SatelliteScience.AssemblerTask task = this.assemblerTasks.get(0);
         this.assemblerProgress = this.assemblerProgress + (double)this.assemblerCount / task.duration;
         if (this.assemblerProgress >= 1.0) {
            GenericRecipe recipe = SpaceAssemblerRecipes.INSTANCE.recipeNameMap.get(task.recipe);
            if (recipe != null) {
               this.requestableSlots = new ItemStack[recipe.outputItem.length];

               for (int i = 0; i < recipe.outputItem.length; i++) {
                  this.requestableSlots[i] = recipe.outputItem[i].collapse();
               }
            }

            this.assemblerProgress = 0.0;
            this.assemblerTasks.remove(0);
            this.markDirty();
         }
      }
   }

   @Override
   public IChatComponent[] getInfo(World world) {
      int cooldown = (int)(this.lastScience + 18000L - world.getTotalWorldTime());
      int seconds = cooldown / 20;
      return new IChatComponent[]{
         new ChatComponentTranslation(
            ModItems.satellite.getUnlocalizedName(new ItemStack(ModItems.satellite, 1, ItemSatellite.EnumSatType.SCIENCE.ordinal())) + ".name", new Object[0]
         ),
         cooldown <= 0
            ? new ChatComponentTranslation("satellite.ready", new Object[0])
            : new ChatComponentTranslation("satellite.cooldown", new Object[]{seconds / 60 + "m" + seconds % 60 + "s"}),
         this.sensorCount > 0 ? new ChatComponentTranslation("satellite.sensors", new Object[]{this.sensorCount}) : null,
         this.sensorCount > 0 ? new ChatComponentTranslation("satellite.pending", new Object[]{BobMathUtil.format(7200000 - this.sensorProgress)}) : null,
         this.driveOutput == ItemDrive.EnumDriveType.DISK_ORBITDATA ? new ChatComponentTranslation("satellite.data", new Object[0]) : null,
         this.assemblerCount > 0 ? new ChatComponentTranslation("satellite.assemblers", new Object[]{this.assemblerCount}) : null,
         this.assemblerCount > 0
            ? new ChatComponentTranslation("satellite.progress", new Object[]{(int)Math.round(this.assemblerProgress * 100.0) + "%"})
            : null,
         this.assemblerCount > 0 ? new ChatComponentTranslation("satellite.queue", new Object[]{this.assemblerTasks.size()}) : null
      };
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("lastScience", this.lastScience);
      nbt.setInteger("sensorProgress", this.sensorProgress);
      nbt.setInteger("sensorCount", this.sensorCount);
      nbt.setInteger("assemblerCount", this.assemblerCount);
      nbt.setDouble("assemblerProgress", this.assemblerProgress);
      nbt.setInteger("taskCount", this.assemblerTasks.size());

      for (int i = 0; i < this.assemblerTasks.size(); i++) {
         SatelliteScience.AssemblerTask task = this.assemblerTasks.get(i);
         nbt.setString("task" + i, task.recipe);
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.lastScience = nbt.getLong("lastScience");
      this.sensorProgress = nbt.getInteger("sensorProgress");
      this.sensorCount = nbt.getInteger("sensorCount");
      this.assemblerCount = nbt.getInteger("assemblerCount");
      this.assemblerTasks.clear();
      int taskCount = nbt.getInteger("taskCount");

      for (int i = 0; i < taskCount; i++) {
         this.assemblerTasks.add(new SatelliteScience.AssemblerTask(nbt.getString("task" + i)));
      }
   }

   public class AssemblerTask {
      public String recipe;
      public int duration;
      public ItemStack icon;

      public AssemblerTask(GenericRecipe recipe) {
         if (recipe != null) {
            this.recipe = recipe.getInternalName();
            this.duration = recipe.duration;
            this.icon = recipe.getIcon();
         } else {
            this.recipe = "null";
            this.duration = 1;
            this.icon = new ItemStack(ModItems.nothing);
         }
      }

      public AssemblerTask(String name) {
         this(SpaceAssemblerRecipes.INSTANCE.recipeNameMap.get(name));
      }
   }
}
