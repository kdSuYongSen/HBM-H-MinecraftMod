package com.hbm.world.gen;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureStart;

public class ProceduralStructureStart extends StructureStart {
   public List<StructureComponent> queuedComponents = new ArrayList<>();
   protected List<ProceduralStructureStart.Weight> componentWeightList;
   protected int sizeLimit = 50;
   protected int distanceLimit = 64;

   public ProceduralStructureStart() {
   }

   public ProceduralStructureStart(int chunkX, int chunkZ) {
      super(chunkX, chunkZ);
   }

   public ProceduralStructureStart buildStart(World world, Random rand, StructureComponent starter, ProceduralStructureStart.Weight... weights) {
      this.prepareWeights(weights);
      this.components.add(starter);
      this.queuedComponents.add(starter);

      while (!this.queuedComponents.isEmpty()) {
         int i = rand.nextInt(this.queuedComponents.size());
         StructureComponent component = this.queuedComponents.remove(i);
         if (component instanceof ProceduralStructureStart.ProceduralComponent) {
            ((ProceduralStructureStart.ProceduralComponent)component).buildComponent(this, rand);
         }
      }

      this.updateBoundingBox();
      return this;
   }

   public void prepareWeights(ProceduralStructureStart.Weight... weights) {
      this.componentWeightList = new ArrayList<>(weights.length);

      for (int i = 0; i < weights.length; i++) {
         weights[i].instancesSpawned = 0;
         this.componentWeightList.add(weights[i]);
      }
   }

   public void func_143017_b(NBTTagCompound nbt) {
   }

   public void func_143022_a(NBTTagCompound nbt) {
   }

   protected int getTotalWeight() {
      boolean flag = false;
      int totalWeight = 0;

      for (ProceduralStructureStart.Weight weight : this.componentWeightList) {
         if (weight.instanceLimit >= 0 && weight.instancesSpawned < weight.instanceLimit) {
            flag = true;
         }

         totalWeight += weight.weight;
      }

      return flag ? totalWeight : -1;
   }

   protected StructureComponent getWeightedComponent(StructureComponent last, Random rand, int minX, int minY, int minZ, int coordMode, int componentType) {
      int totalWeight = this.getTotalWeight();
      if (totalWeight < 0) {
         return null;
      } else {
         for (int i = 0; i < 5; i++) {
            int value = rand.nextInt(totalWeight);

            for (ProceduralStructureStart.Weight weight : this.componentWeightList) {
               value -= weight.weight;
               if (value < 0) {
                  if (!weight.canSpawnStructure(componentType, coordMode, last)) {
                     break;
                  }

                  StructureComponent component = weight.lambda.findValidPlacement(this.components, rand, minX, minY, minZ, coordMode, componentType);
                  if (component != null) {
                     weight.instancesSpawned++;
                     if (!weight.canSpawnMoreStructures()) {
                        this.componentWeightList.remove(weight);
                     }

                     return component;
                  }
               }
            }
         }

         return null;
      }
   }

   protected StructureComponent getNextValidComponent(StructureComponent last, Random rand, int minX, int minY, int minZ, int coordMode, int componentType) {
      if (this.components.size() > this.sizeLimit) {
         return null;
      } else if (Math.abs(minX - (this.func_143019_e() * 16 + 8)) <= this.distanceLimit
         && Math.abs(minZ - (this.func_143018_f() * 16 + 8)) <= this.distanceLimit) {
         StructureComponent structure = this.getWeightedComponent(last, rand, minX, minY, minZ, coordMode, componentType + 1);
         if (structure != null) {
            this.components.add(structure);
            this.queuedComponents.add(structure);
         }

         return structure;
      } else {
         return null;
      }
   }

   public static StructureBoundingBox getComponentToAddBoundingBox(
      int posX, int posY, int posZ, int offsetX, int offsetY, int offsetZ, int maxX, int maxY, int maxZ, int coordMode
   ) {
      switch (coordMode) {
         case 0:
         default:
            return new StructureBoundingBox(
               posX + offsetX, posY + offsetY, posZ + offsetZ, posX + maxX - 1 + offsetX, posY + maxY - 1 + offsetY, posZ + maxZ - 1 + offsetZ
            );
         case 1:
            return new StructureBoundingBox(
               posX - maxZ + 1 - offsetZ, posY + offsetY, posZ + offsetX, posX - offsetZ, posY + maxY - 1 + offsetY, posZ + maxX - 1 + offsetX
            );
         case 2:
            return new StructureBoundingBox(
               posX - maxX + 1 - offsetX, posY + offsetY, posZ - maxZ + 1 - offsetZ, posX - offsetX, posY + maxY - 1 + offsetY, posZ + offsetZ
            );
         case 3:
            return new StructureBoundingBox(
               posX + offsetZ, posY + offsetY, posZ - maxX + 1 - offsetX, posX + maxZ - 1 + offsetZ, posY + maxY - 1 + offsetY, posZ - offsetX
            );
      }
   }

   public interface ProceduralComponent {
      default void buildComponent(ProceduralStructureStart start, Random rand) {
      }

      default StructureComponent getNextComponentNormal(
         ProceduralStructureStart start, StructureComponent caller, int coordMode, Random rand, int offset, int offsetY
      ) {
         StructureBoundingBox box = caller.getBoundingBox();
         switch (coordMode) {
            case 0:
               return start.getNextValidComponent(caller, rand, box.minX + offset, box.minY + offsetY, box.maxZ + 1, coordMode, caller.getComponentType());
            case 1:
               return start.getNextValidComponent(caller, rand, box.minX - 1, box.minY + offsetY, box.minZ + offset, coordMode, caller.getComponentType());
            case 2:
               return start.getNextValidComponent(caller, rand, box.maxX - offset, box.minY + offsetY, box.minZ - 1, coordMode, caller.getComponentType());
            case 3:
               return start.getNextValidComponent(caller, rand, box.maxX + 1, box.minY + offsetY, box.maxZ - offset, coordMode, caller.getComponentType());
            default:
               return null;
         }
      }

      default StructureComponent getNextComponentAntiNormal(
         ProceduralStructureStart start, StructureComponent caller, int coordMode, Random rand, int offset, int offsetY
      ) {
         StructureBoundingBox box = caller.getBoundingBox();
         switch (coordMode) {
            case 0:
               return start.getNextValidComponent(caller, rand, box.maxX - offset, box.minY + offsetY, box.minZ - 1, 2, caller.getComponentType());
            case 1:
               return start.getNextValidComponent(caller, rand, box.maxX + 1, box.minY + offsetY, box.maxZ - offset, 3, caller.getComponentType());
            case 2:
               return start.getNextValidComponent(caller, rand, box.minX + offset, box.minY + offsetY, box.maxZ + 1, 0, caller.getComponentType());
            case 3:
               return start.getNextValidComponent(caller, rand, box.minX - 1, box.minY + offsetY, box.minZ + offset, 1, caller.getComponentType());
            default:
               return null;
         }
      }

      default StructureComponent getNextComponentWest(
         ProceduralStructureStart start, StructureComponent caller, int coordMode, Random rand, int offset, int offsetY
      ) {
         StructureBoundingBox box = caller.getBoundingBox();
         switch (coordMode) {
            case 0:
               return start.getNextValidComponent(caller, rand, box.minX - 1, box.minY + offsetY, box.minZ + offset, 1, caller.getComponentType());
            case 1:
               return start.getNextValidComponent(caller, rand, box.maxX - offset, box.minY + offsetY, box.minZ - 1, 2, caller.getComponentType());
            case 2:
               return start.getNextValidComponent(caller, rand, box.maxX + 1, box.minY + offsetY, box.maxZ - offset, 3, caller.getComponentType());
            case 3:
               return start.getNextValidComponent(caller, rand, box.minX + offset, box.minY + offsetY, box.maxZ + 1, 0, caller.getComponentType());
            default:
               return null;
         }
      }

      default StructureComponent getNextComponentEast(
         ProceduralStructureStart start, StructureComponent caller, int coordMode, Random rand, int offset, int offsetY
      ) {
         StructureBoundingBox box = caller.getBoundingBox();
         switch (coordMode) {
            case 0:
               return start.getNextValidComponent(caller, rand, box.maxX + 1, box.minY + offsetY, box.maxZ - offset, 3, caller.getComponentType());
            case 1:
               return start.getNextValidComponent(caller, rand, box.minX + offset, box.minY + offsetY, box.maxZ + 1, 0, caller.getComponentType());
            case 2:
               return start.getNextValidComponent(caller, rand, box.minX - 1, box.minY + offsetY, box.minZ + offset, 1, caller.getComponentType());
            case 3:
               return start.getNextValidComponent(caller, rand, box.maxX - offset, box.minY + offsetY, box.minZ - 1, 2, caller.getComponentType());
            default:
               return null;
         }
      }
   }

   protected static class Weight {
      public final ProceduralStructureStart.instantiateStructure lambda;
      public final int weight;
      public int instancesSpawned;
      public int instanceLimit;

      public Weight(int weight, int limit, ProceduralStructureStart.instantiateStructure lambda) {
         this.weight = weight;
         this.instanceLimit = limit;
         this.lambda = lambda;
      }

      public boolean canSpawnStructure(int componentAmount, int coordMode, StructureComponent component) {
         return this.instanceLimit < 0 || this.instancesSpawned < this.instanceLimit;
      }

      public boolean canSpawnMoreStructures() {
         return this.instanceLimit < 0 || this.instancesSpawned < this.instanceLimit;
      }
   }

   @FunctionalInterface
   protected interface instantiateStructure {
      StructureComponent findValidPlacement(List var1, Random var2, int var3, int var4, int var5, int var6, int var7);
   }
}
