package com.hbm.world.gen.component;

import com.hbm.blocks.ModBlocks;
import com.hbm.itempool.ItemPool;
import com.hbm.world.gen.ProceduralStructureStart;
import java.util.List;
import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.MapGenStructureIO;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;

public class BunkerComponents {
   private static Component.ConcreteBricks ConcreteBricks = new Component.ConcreteBricks();

   public static void registerComponents() {
      MapGenStructureIO.func_143031_a(BunkerComponents.StartingHub.class, "NTMBStartingHub");
      MapGenStructureIO.func_143031_a(BunkerComponents.Corridor.class, "NTMBCorridor");
      MapGenStructureIO.func_143031_a(BunkerComponents.BedroomL.class, "NTMBBedroomL");
      MapGenStructureIO.func_143031_a(BunkerComponents.FunJunction.class, "NTMBFunJunction");
      MapGenStructureIO.func_143031_a(BunkerComponents.BathroomL.class, "NTMBBathroomL");
      MapGenStructureIO.func_143031_a(BunkerComponents.Laboratory.class, "NTMBLaboratory");
      MapGenStructureIO.func_143031_a(BunkerComponents.PowerRoom.class, "NTMBPowerRoom");
   }

   public static class BathroomL extends Component implements ProceduralStructureStart.ProceduralComponent {
      private boolean path;

      public BathroomL() {
      }

      public BathroomL(int componentType, StructureBoundingBox box, int coordMode) {
         super(componentType);
         this.boundingBox = box;
         this.coordBaseMode = coordMode;
      }

      @Override
      protected void func_143012_a(NBTTagCompound nbt) {
         super.func_143012_a(nbt);
         nbt.setBoolean("p", this.path);
      }

      @Override
      protected void func_143011_b(NBTTagCompound nbt) {
         super.func_143011_b(nbt);
         this.path = nbt.getBoolean("p");
      }

      @Override
      public void buildComponent(ProceduralStructureStart start, Random rand) {
         this.path = this.getNextComponentEast(start, this, this.coordBaseMode, rand, 3, 1) != null;
      }

      public boolean addComponentParts(World world, Random rand, StructureBoundingBox box) {
         this.fillWithAir(world, box, 1, 1, 1, 7, 3, 9);
         this.fillWithMetadataBlocks(world, box, 1, 0, 1, 7, 0, 9, ModBlocks.vinyl_tile, 1);
         this.fillWithBlocks(world, box, 1, 4, 1, 7, 4, 9, ModBlocks.vinyl_tile);
         this.fillWithBlocks(world, box, 0, 5, 0, 8, 5, 10, ModBlocks.reinforced_stone);
         this.fillWithRandomizedBlocks(world, box, 0, 0, 0, 0, 4, 10, rand, BunkerComponents.ConcreteBricks);
         this.fillWithRandomizedBlocks(world, box, 1, 0, 10, 7, 4, 10, rand, BunkerComponents.ConcreteBricks);
         this.fillWithRandomizedBlocks(world, box, 8, 0, 0, 8, 4, 10, rand, BunkerComponents.ConcreteBricks);
         this.fillWithRandomizedBlocks(world, box, 1, 0, 0, 7, 4, 0, rand, BunkerComponents.ConcreteBricks);
         this.placeBlockAtCurrentPosition(world, ModBlocks.reinforced_lamp_off, 0, 2, 5, 3, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.reinforced_lamp_off, 0, 2, 5, 7, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.reinforced_lamp_off, 0, 5, 5, 7, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.reinforced_lamp_off, 0, 5, 5, 3, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.fan, 0, 2, 4, 3, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.fan, 0, 2, 4, 7, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.fan, 0, 5, 4, 7, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.fan, 0, 5, 4, 3, box);

         for (int i = 2; i <= 8; i += 2) {
            this.placeBlockAtCurrentPosition(world, Blocks.cauldron, rand.nextInt(4), 1, 1, i, box);
            this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_slab, 8, 1, 1, i + 1, box);
            this.placeBlockAtCurrentPosition(world, Blocks.tripwire_hook, this.getTripwireMeta(3), 1, 2, i, box);
         }

         this.placeBlockAtCurrentPosition(world, ModBlocks.steel_beam, 3, 4, 1, 9, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.fan, this.getDecoMeta(2), 4, 2, 9, box);
         this.placeBlockAtCurrentPosition(world, Blocks.stone_button, this.getButtonMeta(2), 3, 2, 9, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.steel_beam, 3, 6, 1, 9, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.fan, this.getDecoMeta(2), 6, 2, 9, box);
         this.placeBlockAtCurrentPosition(world, Blocks.stone_button, this.getButtonMeta(1), 7, 2, 9, box);

         for (int i = 1; i <= 5; i += 2) {
            this.placeDoor(world, box, ModBlocks.door_metal, 0, false, rand.nextBoolean(), 5, 1, i);
            this.fillWithMetadataBlocks(world, box, 5, 1, i + 1, 5, 2, i + 1, ModBlocks.steel_corner, this.getDecoMeta(2));
            this.fillWithMetadataBlocks(world, box, 6, 1, i + 1, 7, 2, i + 1, ModBlocks.steel_wall, this.getDecoMeta(2));
            this.placeBlockAtCurrentPosition(world, ModBlocks.deco_pipe_rim, 0, 7, 1, i, box);
            this.placeBlockAtCurrentPosition(world, Blocks.trapdoor, this.getDecoModelMeta(2) >> 2, 7, 2, i, box);
         }

         this.placeDoor(world, box, ModBlocks.door_bunker, 1, true, rand.nextBoolean(), 2, 1, 0);
         this.placeDoor(world, box, ModBlocks.door_bunker, 1, false, rand.nextBoolean(), 3, 1, 0);
         if (this.path) {
            this.fillWithAir(world, box, 8, 1, 7, 8, 2, 8);
         }

         return true;
      }

      public static StructureComponent findValidPlacement(List components, Random rand, int x, int y, int z, int coordMode, int type) {
         StructureBoundingBox box = ProceduralStructureStart.getComponentToAddBoundingBox(x, y, z, -3, -1, 0, 9, 6, 11, coordMode);
         return box.minY > 10 && StructureComponent.findIntersecting(components, box) == null ? new BunkerComponents.BathroomL(type, box, coordMode) : null;
      }
   }

   public static class BedroomL extends Component implements ProceduralStructureStart.ProceduralComponent {
      private boolean path;

      public BedroomL() {
      }

      public BedroomL(int componentType, StructureBoundingBox box, int coordMode) {
         super(componentType);
         this.boundingBox = box;
         this.coordBaseMode = coordMode;
      }

      @Override
      protected void func_143012_a(NBTTagCompound nbt) {
         super.func_143012_a(nbt);
         nbt.setBoolean("p", this.path);
      }

      @Override
      protected void func_143011_b(NBTTagCompound nbt) {
         super.func_143011_b(nbt);
         this.path = nbt.getBoolean("p");
      }

      @Override
      public void buildComponent(ProceduralStructureStart start, Random rand) {
         this.path = this.getNextComponentWest(start, this, this.coordBaseMode, rand, 9, 1) != null;
      }

      public boolean addComponentParts(World world, Random rand, StructureBoundingBox box) {
         this.fillWithAir(world, box, 4, 1, 1, 8, 3, 4);
         this.fillWithAir(world, box, 1, 1, 5, 8, 3, 9);
         this.fillWithMetadataBlocks(world, box, 4, 0, 1, 8, 0, 4, ModBlocks.vinyl_tile, 1);
         this.fillWithMetadataBlocks(world, box, 1, 0, 5, 8, 0, 9, ModBlocks.vinyl_tile, 1);
         this.fillWithBlocks(world, box, 4, 4, 1, 8, 4, 4, ModBlocks.vinyl_tile);
         this.fillWithBlocks(world, box, 1, 4, 5, 8, 4, 9, ModBlocks.vinyl_tile);
         this.fillWithBlocks(world, box, 3, 5, 0, 9, 5, 3, ModBlocks.reinforced_stone);
         this.fillWithBlocks(world, box, 0, 5, 4, 9, 5, 10, ModBlocks.reinforced_stone);
         this.fillWithRandomizedBlocks(world, box, 0, 0, 4, 0, 4, 10, rand, BunkerComponents.ConcreteBricks);
         this.fillWithRandomizedBlocks(world, box, 1, 0, 10, 8, 4, 10, rand, BunkerComponents.ConcreteBricks);
         this.fillWithRandomizedBlocks(world, box, 9, 0, 0, 9, 4, 10, rand, BunkerComponents.ConcreteBricks);
         this.fillWithRandomizedBlocks(world, box, 4, 0, 0, 8, 4, 0, rand, BunkerComponents.ConcreteBricks);
         this.fillWithRandomizedBlocks(world, box, 3, 0, 0, 3, 4, 4, rand, BunkerComponents.ConcreteBricks);
         this.fillWithRandomizedBlocks(world, box, 1, 0, 4, 2, 4, 4, rand, BunkerComponents.ConcreteBricks);
         this.placeBlockAtCurrentPosition(world, ModBlocks.reinforced_lamp_off, 0, 3, 5, 7, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.reinforced_lamp_off, 0, 6, 5, 7, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.reinforced_lamp_off, 0, 6, 5, 3, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.fan, 0, 3, 4, 7, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.fan, 0, 6, 4, 7, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.fan, 0, 6, 4, 3, box);
         int stairMetaW = this.getStairMeta(0);
         int stairMetaE = this.getStairMeta(1);
         int stairMetaN = this.getStairMeta(2);
         int stairMetaS = this.getStairMeta(3);
         this.placeBed(world, box, 1, 5, 1, 1);
         this.placeBed(world, box, 1, 5, 1, 3);
         this.placeBed(world, box, 2, 3, 1, 6);
         this.placeBed(world, box, 2, 1, 1, 6);
         this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_smooth_stairs, stairMetaE | 4, 4, 1, 2, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_smooth_stairs, stairMetaE | 4, 4, 1, 4, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_smooth_stairs, stairMetaS | 4, 4, 1, 5, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_smooth_stairs, stairMetaS | 4, 2, 1, 5, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.radiorec, this.getDecoMeta(4), 4, 2, 4, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_smooth_stairs, stairMetaS | 4, 8, 1, 3, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_smooth_stairs, stairMetaN | 4, 8, 1, 4, box);
         this.placeBlockAtCurrentPosition(world, Blocks.noteblock, 0, 8, 1, 5, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.machine_microwave, this.getDecoMeta(4), 8, 2, 4, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_smooth_stairs, stairMetaW | 4, 6, 1, 9, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_smooth_stairs, stairMetaN | 4, 5, 1, 9, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_smooth_stairs, stairMetaE | 4, 4, 1, 9, box);
         this.placeBlockAtCurrentPosition(world, Blocks.oak_stairs, stairMetaS, 5, 1, 8, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.deco_computer, this.getDecoModelMeta(0), 5, 2, 9, box);
         this.generateInvContents(world, box, rand, ModBlocks.filing_cabinet, this.getDecoModelMeta(0), 3, 1, 9, ItemPool.getPool("POOL_FILING_CABINET"), 5);
         this.generateInvContents(world, box, rand, Blocks.chest, this.getDecoMeta(4), 8, 1, 7, ItemPool.getPool("POOL_VAULT_LOCKERS"), 3);
         this.generateInvContents(world, box, rand, Blocks.chest, this.getDecoMeta(4), 8, 2, 7, ItemPool.getPool("POOL_VAULT_LOCKERS"), 5);
         this.fillWithBlocks(world, box, 8, 1, 8, 8, 2, 8, ModBlocks.deco_tungsten);
         this.generateInvContents(world, box, rand, Blocks.chest, this.getDecoMeta(4), 8, 1, 9, ItemPool.getPool("POOL_VAULT_LOCKERS"), 4);
         this.generateInvContents(world, box, rand, Blocks.chest, this.getDecoMeta(4), 8, 2, 9, ItemPool.getPool("POOL_VAULT_LOCKERS"), 5);
         this.fillWithMetadataBlocks(world, box, 8, 3, 7, 8, 3, 9, Blocks.trapdoor, this.getDecoModelMeta(2) >> 2);
         this.placeDoor(world, box, ModBlocks.door_bunker, 1, true, rand.nextBoolean(), 7, 1, 0);
         this.placeDoor(world, box, ModBlocks.door_bunker, 1, false, rand.nextBoolean(), 8, 1, 0);
         if (this.path) {
            this.fillWithAir(world, box, 0, 1, 8, 0, 2, 9);
         }

         return true;
      }

      public static StructureComponent findValidPlacement(List components, Random rand, int x, int y, int z, int coordMode, int type) {
         StructureBoundingBox box = ProceduralStructureStart.getComponentToAddBoundingBox(x, y, z, -8, -1, 0, 10, 6, 11, coordMode);
         return box.minY > 10 && StructureComponent.findIntersecting(components, box) == null ? new BunkerComponents.BedroomL(type, box, coordMode) : null;
      }
   }

   public static class BunkerStart extends ProceduralStructureStart {
      public BunkerStart() {
      }

      public BunkerStart(World world, Random rand, int chunkX, int chunkZ) {
         super(chunkX, chunkZ);
         this.sizeLimit = 7 + rand.nextInt(6);
         this.distanceLimit = 40;
         int x = chunkX * 16 + 8;
         int z = chunkZ * 16 + 8;
         ProceduralStructureStart.Weight[] weights = new ProceduralStructureStart.Weight[]{
            new ProceduralStructureStart.Weight(6, 3, BunkerComponents.Corridor::findValidPlacement),
            new ProceduralStructureStart.Weight(5, 4, BunkerComponents.BedroomL::findValidPlacement),
            new ProceduralStructureStart.Weight(10, 3, BunkerComponents.FunJunction::findValidPlacement),
            new ProceduralStructureStart.Weight(5, 2, BunkerComponents.BathroomL::findValidPlacement),
            new ProceduralStructureStart.Weight(7, 2, BunkerComponents.Laboratory::findValidPlacement),
            new ProceduralStructureStart.Weight(5, 1, BunkerComponents.PowerRoom::findValidPlacement)
         };
         StructureComponent starter = new BunkerComponents.StartingHub(rand, x, z);
         this.buildStart(world, rand, starter, weights);
         this.markAvailableHeight(world, rand, 20);
      }
   }

   public static class Corridor extends Component implements ProceduralStructureStart.ProceduralComponent {
      private boolean path;
      private int[] decorations = new int[2];

      public Corridor() {
      }

      public Corridor(int componentType, StructureBoundingBox box, int coordMode, Random rand) {
         super(componentType);
         this.boundingBox = box;
         this.coordBaseMode = coordMode;
         this.decorations[0] = rand.nextInt(6);
         this.decorations[1] = rand.nextInt(6);
      }

      @Override
      protected void func_143012_a(NBTTagCompound nbt) {
         super.func_143012_a(nbt);
         nbt.setBoolean("p", this.path);
         nbt.setIntArray("d", this.decorations);
      }

      @Override
      protected void func_143011_b(NBTTagCompound nbt) {
         super.func_143011_b(nbt);
         this.path = nbt.getBoolean("p");
         this.decorations = nbt.getIntArray("d");
      }

      @Override
      public void buildComponent(ProceduralStructureStart start, Random rand) {
         this.path = this.getNextComponentNormal(start, this, this.coordBaseMode, rand, 3, 1) != null;
      }

      public boolean addComponentParts(World world, Random rand, StructureBoundingBox box) {
         this.fillWithAir(world, box, 1, 1, 1, 4, 3, 5);
         this.fillWithMetadataBlocks(world, box, 1, 0, 1, 4, 0, 5, ModBlocks.vinyl_tile, 1);
         this.fillWithBlocks(world, box, 1, 4, 1, 4, 4, 5, ModBlocks.vinyl_tile);
         this.fillWithBlocks(world, box, 0, 5, 0, 5, 5, 6, ModBlocks.reinforced_stone);
         this.fillWithRandomizedBlocks(world, box, 0, 0, 0, 0, 4, 6, rand, BunkerComponents.ConcreteBricks);
         this.fillWithRandomizedBlocks(world, box, 1, 0, 6, 4, 4, 6, rand, BunkerComponents.ConcreteBricks);
         this.fillWithRandomizedBlocks(world, box, 5, 0, 0, 5, 4, 6, rand, BunkerComponents.ConcreteBricks);
         this.fillWithRandomizedBlocks(world, box, 1, 0, 0, 4, 4, 0, rand, BunkerComponents.ConcreteBricks);
         this.fillWithBlocks(world, box, 2, 5, 3, 3, 5, 3, ModBlocks.reinforced_lamp_off);
         this.fillWithBlocks(world, box, 2, 4, 3, 3, 4, 3, ModBlocks.fan);
         int stairMetaW = this.getStairMeta(0);
         int stairMetaE = this.getStairMeta(1);
         int stairMetaN = this.getStairMeta(2);
         int stairMetaS = this.getStairMeta(3);
         int decoMetaE = this.getDecoMeta(4);
         int decoMetaW = this.getDecoMeta(5);

         for (int i = 0; i <= 1; i++) {
            int x = 1 + i * 3;
            switch (this.decorations[i]) {
               case 1:
                  this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_smooth_stairs, stairMetaS | 4, x, 1, 2, box);
                  this.placeBlockAtCurrentPosition(world, Blocks.oak_stairs, stairMetaN, x, 1, 4, box);
                  this.placeBlockAtCurrentPosition(world, ModBlocks.deco_computer, this.getDecoModelMeta(1), x, 2, 2, box);
                  break;
               case 2:
                  this.placeBlockAtCurrentPosition(world, Blocks.oak_stairs, stairMetaS, x, 1, 2, box);
                  this.placeBlockAtCurrentPosition(world, Blocks.oak_stairs, i < 1 ? stairMetaE : stairMetaW, x, 1, 3, box);
                  this.placeBlockAtCurrentPosition(world, Blocks.oak_stairs, stairMetaN, x, 1, 4, box);
                  break;
               case 3:
                  this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_smooth_stairs, stairMetaS | 4, x, 1, 2, box);
                  this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_smooth_stairs, (i < 1 ? stairMetaE : stairMetaW) | 4, x, 1, 3, box);
                  this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_smooth_stairs, stairMetaN | 4, x, 1, 4, box);
                  this.placeBlockAtCurrentPosition(world, Blocks.flower_pot, 0, x, 2, 2, box);
                  break;
               case 4:
                  this.fillWithBlocks(world, box, x, 1, 1, x, 3, 1, ModBlocks.deco_tungsten);
                  this.placeBlockAtCurrentPosition(world, ModBlocks.deco_tungsten, 0, x, 1, 3, box);
                  this.fillWithMetadataBlocks(world, box, x, 3, 2, x, 3, 4, ModBlocks.concrete_smooth_stairs, i < 1 ? stairMetaE : stairMetaW);
                  this.fillWithBlocks(world, box, x, 1, 5, x, 3, 5, ModBlocks.deco_tungsten);
                  this.fillWithMetadataBlocks(world, box, x, 1, 2, x, 2, 2, ModBlocks.tape_recorder, i < 1 ? decoMetaW : decoMetaE);
                  this.fillWithMetadataBlocks(world, box, x, 1, 4, x, 2, 4, ModBlocks.tape_recorder, i < 1 ? decoMetaW : decoMetaE);
                  this.placeBlockAtCurrentPosition(world, ModBlocks.deco_computer, i < 1 ? this.getDecoModelMeta(3) : this.getDecoModelMeta(2), x, 2, 3, box);
                  break;
               case 5:
                  this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, x, 1, 1, box);
                  this.placeBlockAtCurrentPosition(world, Blocks.wooden_pressure_plate, 0, x, 2, 1, box);
                  this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_smooth_stairs, stairMetaS | 4, x, 1, 3, box);
                  this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_smooth_stairs, stairMetaN | 4, x, 1, 4, box);
                  this.placeBlockAtCurrentPosition(world, ModBlocks.radiorec, i < 1 ? decoMetaE : decoMetaW, x, 2, 3, box);
                  break;
               default:
                  this.placeBlockAtCurrentPosition(world, Blocks.oak_stairs, stairMetaS, x, 1, 2, box);
                  this.placeBlockAtCurrentPosition(world, Blocks.oak_stairs, stairMetaN, x, 1, 4, box);
                  this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, x, 1, 3, box);
                  this.placeBlockAtCurrentPosition(world, Blocks.wooden_pressure_plate, 1, x, 2, 3, box);
            }
         }

         this.placeDoor(world, box, ModBlocks.door_bunker, 1, true, rand.nextBoolean(), 2, 1, 0);
         this.placeDoor(world, box, ModBlocks.door_bunker, 1, false, rand.nextBoolean(), 3, 1, 0);
         if (this.path) {
            this.fillWithAir(world, box, 2, 1, 6, 3, 2, 6);
         }

         return true;
      }

      public static StructureComponent findValidPlacement(List components, Random rand, int x, int y, int z, int coordMode, int type) {
         StructureBoundingBox box = ProceduralStructureStart.getComponentToAddBoundingBox(x, y, z, -3, -1, 0, 6, 6, 7, coordMode);
         return box.minY > 10 && StructureComponent.findIntersecting(components, box) == null
            ? new BunkerComponents.Corridor(type, box, coordMode, rand)
            : null;
      }
   }

   public static class FunJunction extends Component implements ProceduralStructureStart.ProceduralComponent {
      private boolean[] paths = new boolean[2];

      public FunJunction() {
      }

      public FunJunction(int componentType, StructureBoundingBox box, int coordMode) {
         super(componentType);
         this.boundingBox = box;
         this.coordBaseMode = coordMode;
      }

      @Override
      protected void func_143012_a(NBTTagCompound nbt) {
         super.func_143012_a(nbt);

         for (int i = 0; i < this.paths.length; i++) {
            nbt.setBoolean("p" + i, this.paths[i]);
         }
      }

      @Override
      protected void func_143011_b(NBTTagCompound nbt) {
         super.func_143011_b(nbt);

         for (int i = 0; i < this.paths.length; i++) {
            this.paths[i] = nbt.getBoolean("p" + i);
         }
      }

      @Override
      public void buildComponent(ProceduralStructureStart start, Random rand) {
         this.paths[0] = this.getNextComponentEast(start, this, this.coordBaseMode, rand, 6, 1) != null;
         this.paths[1] = this.getNextComponentNormal(start, this, this.coordBaseMode, rand, 5, 1) != null;
      }

      public boolean addComponentParts(World world, Random rand, StructureBoundingBox box) {
         this.fillWithAir(world, box, 1, 1, 1, 6, 3, 10);
         this.fillWithMetadataBlocks(world, box, 1, 0, 1, 6, 0, 10, ModBlocks.vinyl_tile, 1);
         this.fillWithBlocks(world, box, 1, 4, 1, 6, 4, 10, ModBlocks.vinyl_tile);
         this.fillWithBlocks(world, box, 0, 5, 0, 7, 5, 11, ModBlocks.reinforced_stone);
         this.fillWithRandomizedBlocks(world, box, 0, 0, 0, 0, 4, 11, rand, BunkerComponents.ConcreteBricks);
         this.fillWithRandomizedBlocks(world, box, 1, 0, 11, 6, 4, 11, rand, BunkerComponents.ConcreteBricks);
         this.fillWithRandomizedBlocks(world, box, 7, 0, 0, 7, 4, 11, rand, BunkerComponents.ConcreteBricks);
         this.fillWithRandomizedBlocks(world, box, 1, 0, 0, 6, 4, 0, rand, BunkerComponents.ConcreteBricks);
         this.placeBlockAtCurrentPosition(world, ModBlocks.reinforced_lamp_off, 0, 2, 5, 3, box);
         this.fillWithBlocks(world, box, 5, 5, 5, 5, 5, 6, ModBlocks.reinforced_lamp_off);
         this.placeBlockAtCurrentPosition(world, ModBlocks.reinforced_lamp_off, 0, 2, 5, 8, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.fan, 0, 2, 4, 3, box);
         this.fillWithBlocks(world, box, 5, 4, 5, 5, 4, 6, ModBlocks.fan);
         this.placeBlockAtCurrentPosition(world, ModBlocks.fan, 0, 2, 4, 8, box);
         int stairMetaW = this.getStairMeta(0);
         int stairMetaE = this.getStairMeta(1);
         int stairMetaN = this.getStairMeta(2);
         int stairMetaS = this.getStairMeta(3);
         this.placeBlockAtCurrentPosition(world, Blocks.oak_stairs, stairMetaE, 1, 1, 1, box);
         this.placeBlockAtCurrentPosition(world, Blocks.oak_stairs, stairMetaS, 2, 1, 1, box);
         this.placeBlockAtCurrentPosition(world, Blocks.oak_stairs, stairMetaW, 3, 1, 1, box);
         this.placeBlockAtCurrentPosition(world, Blocks.oak_stairs, stairMetaS, 1, 1, 4, box);
         this.placeBlockAtCurrentPosition(world, Blocks.oak_stairs, stairMetaE, 1, 1, 5, box);
         this.fillWithMetadataBlocks(world, box, 1, 1, 6, 2, 1, 6, Blocks.oak_stairs, stairMetaN);
         this.placeBlockAtCurrentPosition(world, Blocks.oak_stairs, stairMetaW, 3, 1, 6, box);
         this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 1, 1, 3, box);
         this.placeBlockAtCurrentPosition(world, Blocks.wooden_pressure_plate, 0, 1, 2, 3, box);
         this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 3, 1, 4, box);
         this.placeBlockAtCurrentPosition(world, Blocks.wooden_pressure_plate, 0, 3, 2, 4, box);
         this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 6, 1, 2, box);
         this.placeBlockAtCurrentPosition(world, Blocks.wooden_pressure_plate, 0, 6, 2, 2, box);
         this.generateInvContents(world, box, rand, Blocks.chest, this.getDecoMeta(4), 6, 1, 3, ItemPool.getPool("POOL_VAULT_LOCKERS"), 8);
         this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_smooth_stairs, stairMetaS | 4, 1, 1, 8, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_smooth_stairs, stairMetaE | 4, 1, 1, 9, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_smooth_stairs, stairMetaN | 4, 1, 1, 10, box);
         this.placeBlockAtCurrentPosition(world, Blocks.oak_stairs, stairMetaS, 2, 1, 8, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.deco_computer, this.getDecoModelMeta(3), 1, 2, 9, box);
         if (rand.nextBoolean()) {
            this.placeRandomBobble(world, box, rand, 1, 2, 8);
         }

         this.fillWithBlocks(world, box, 6, 1, 8, 6, 2, 8, Blocks.noteblock);
         this.placeBlockAtCurrentPosition(world, ModBlocks.deco_tungsten, 0, 6, 1, 9, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.tape_recorder, this.getDecoMeta(4), 6, 2, 9, box);
         this.fillWithBlocks(world, box, 6, 3, 8, 6, 3, 9, ModBlocks.concrete_slab);
         this.placeLever(world, box, 2, rand.nextBoolean(), 5, 1, 9);
         this.placeDoor(world, box, ModBlocks.door_bunker, 1, true, rand.nextBoolean(), 4, 1, 0);
         this.placeDoor(world, box, ModBlocks.door_bunker, 1, false, rand.nextBoolean(), 5, 1, 0);
         if (this.paths[0]) {
            this.fillWithAir(world, box, 7, 1, 5, 7, 2, 6);
         }

         if (this.paths[1]) {
            this.fillWithAir(world, box, 4, 1, 11, 5, 2, 11);
         }

         return true;
      }

      public static StructureComponent findValidPlacement(List components, Random rand, int x, int y, int z, int coordMode, int type) {
         StructureBoundingBox box = ProceduralStructureStart.getComponentToAddBoundingBox(x, y, z, -5, -1, 0, 8, 6, 12, coordMode);
         return box.minY > 10 && StructureComponent.findIntersecting(components, box) == null ? new BunkerComponents.FunJunction(type, box, coordMode) : null;
      }
   }

   public static class Laboratory extends Component implements ProceduralStructureStart.ProceduralComponent {
      private boolean[] paths = new boolean[2];

      public Laboratory() {
      }

      public Laboratory(int componentType, StructureBoundingBox box, int coordMode) {
         super(componentType);
         this.boundingBox = box;
         this.coordBaseMode = coordMode;
      }

      @Override
      protected void func_143012_a(NBTTagCompound nbt) {
         super.func_143012_a(nbt);

         for (int i = 0; i < this.paths.length; i++) {
            nbt.setBoolean("p" + i, this.paths[i]);
         }
      }

      @Override
      protected void func_143011_b(NBTTagCompound nbt) {
         super.func_143011_b(nbt);

         for (int i = 0; i < this.paths.length; i++) {
            this.paths[i] = nbt.getBoolean("p" + i);
         }
      }

      @Override
      public void buildComponent(ProceduralStructureStart start, Random rand) {
         this.paths[0] = this.getNextComponentWest(start, this, this.coordBaseMode, rand, 3, 1) != null;
         this.paths[1] = this.getNextComponentNormal(start, this, this.coordBaseMode, rand, 6, 1) != null;
      }

      public boolean addComponentParts(World world, Random rand, StructureBoundingBox box) {
         this.fillWithAir(world, box, 1, 1, 1, 7, 3, 11);
         this.fillWithMetadataBlocks(world, box, 1, 0, 1, 7, 0, 11, ModBlocks.vinyl_tile, 1);
         this.fillWithBlocks(world, box, 1, 4, 1, 7, 4, 11, ModBlocks.vinyl_tile);
         this.fillWithBlocks(world, box, 0, 5, 0, 8, 5, 12, ModBlocks.reinforced_stone);
         this.fillWithBlocks(world, box, 0, 0, 0, 0, 4, 12, ModBlocks.brick_concrete);
         this.fillWithBlocks(world, box, 1, 0, 12, 7, 4, 12, ModBlocks.brick_concrete);
         this.fillWithBlocks(world, box, 8, 0, 0, 8, 4, 12, ModBlocks.brick_concrete);
         this.fillWithBlocks(world, box, 1, 0, 0, 7, 4, 0, ModBlocks.brick_concrete);

         for (int x = 3; x <= 5; x += 2) {
            for (int z = 3; z <= 9; z += 3) {
               this.placeBlockAtCurrentPosition(world, ModBlocks.reinforced_lamp_off, 0, x, 5, z, box);
               this.placeBlockAtCurrentPosition(world, ModBlocks.fan, 0, x, 4, z, box);
            }
         }

         int stairMetaW = this.getStairMeta(0);
         int stairMetaE = this.getStairMeta(1);
         int stairMetaN = this.getStairMeta(2);
         int stairMetaS = this.getStairMeta(3);
         this.placeBlockAtCurrentPosition(world, Blocks.oak_stairs, stairMetaE, 1, 1, 1, box);
         this.placeBlockAtCurrentPosition(world, Blocks.oak_stairs, stairMetaS, 2, 1, 1, box);
         this.placeBlockAtCurrentPosition(world, Blocks.oak_stairs, stairMetaW, 3, 1, 1, box);
         this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 4, 1, 1, box);
         this.placeBlockAtCurrentPosition(world, Blocks.wooden_pressure_plate, 0, 4, 2, 1, box);
         int decoMetaE = this.getDecoMeta(4);
         int decoMetaW = this.getDecoMeta(5);
         int decoModelMetaW = this.getDecoModelMeta(2);
         int decoModelMetaE = this.getDecoModelMeta(3);
         this.fillWithBlocks(world, box, 1, 1, 5, 1, 3, 5, ModBlocks.deco_tungsten);
         this.placeBlockAtCurrentPosition(world, ModBlocks.deco_steel, 0, 1, 1, 6, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.deco_computer, decoModelMetaE, 1, 2, 6, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.tape_recorder, decoMetaW, 1, 3, 6, box);
         this.fillWithMetadataBlocks(world, box, 1, 1, 7, 1, 3, 7, ModBlocks.tape_recorder, decoMetaW);
         this.fillWithBlocks(world, box, 1, 1, 8, 1, 3, 8, ModBlocks.deco_tungsten);
         this.fillWithMetadataBlocks(world, box, 1, 1, 9, 1, 1, 10, ModBlocks.tape_recorder, decoMetaW);
         this.fillWithMetadataBlocks(world, box, 1, 2, 9, 1, 2, 10, ModBlocks.concrete_smooth_stairs, stairMetaE | 4);
         this.fillWithMetadataBlocks(world, box, 1, 3, 9, 1, 3, 10, ModBlocks.tape_recorder, decoMetaW);
         this.fillWithBlocks(world, box, 1, 1, 11, 1, 3, 11, ModBlocks.deco_tungsten);
         this.generateInvContents(world, box, rand, Blocks.chest, this.getDecoMeta(2), 3, 1, 4, ItemPool.getPool("POOL_MACHINE_PARTS"), 6);
         this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_smooth_stairs, stairMetaS | 4, 3, 1, 5, box);
         this.fillWithMetadataBlocks(world, box, 4, 1, 5, 4, 1, 7, ModBlocks.concrete_smooth_stairs, stairMetaW | 4);
         this.placeBlockAtCurrentPosition(world, Blocks.oak_stairs, stairMetaN, 3, 1, 7, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_smooth_stairs, stairMetaS | 4, 3, 1, 9, box);
         this.fillWithMetadataBlocks(world, box, 4, 1, 9, 4, 1, 11, ModBlocks.concrete_smooth_stairs, stairMetaW | 4);
         this.placeBlockAtCurrentPosition(world, Blocks.oak_stairs, stairMetaN, 3, 1, 11, box);
         this.placeBlockAtCurrentPosition(world, Blocks.flower_pot, 0, 3, 2, 5, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.deco_computer, decoModelMetaW, 4, 2, 6, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.deco_computer, decoModelMetaW, 4, 2, 10, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_smooth_stairs, stairMetaW | 4, 7, 1, 3, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.deco_red_copper, 0, 7, 2, 3, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_smooth_stairs, stairMetaW, 7, 3, 3, box);
         this.placeLever(world, box, 2, rand.nextBoolean(), 6, 2, 3);
         this.fillWithMetadataBlocks(world, box, 7, 1, 4, 7, 2, 4, ModBlocks.steel_poles, decoMetaE);
         this.placeBlockAtCurrentPosition(world, ModBlocks.deco_steel, 0, 7, 3, 4, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.deco_tungsten, 0, 7, 1, 5, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.tape_recorder, decoMetaE, 7, 1, 6, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.deco_tungsten, 0, 7, 1, 7, box);
         this.fillWithMetadataBlocks(world, box, 7, 2, 5, 7, 2, 7, ModBlocks.concrete_smooth_stairs, stairMetaW | 4);
         this.fillWithMetadataBlocks(world, box, 7, 3, 5, 7, 3, 7, ModBlocks.tape_recorder, decoMetaE);
         this.placeBlockAtCurrentPosition(world, Blocks.fence, 0, 7, 1, 9, box);
         this.placeBlockAtCurrentPosition(world, Blocks.wooden_pressure_plate, 0, 7, 2, 9, box);
         this.generateInvContents(world, box, rand, Blocks.chest, this.getDecoMeta(4), 7, 1, 10, ItemPool.getPool("POOL_VAULT_LAB"), 8);
         this.placeDoor(world, box, ModBlocks.door_bunker, 1, true, rand.nextBoolean(), 5, 1, 0);
         this.placeDoor(world, box, ModBlocks.door_bunker, 1, false, rand.nextBoolean(), 6, 1, 0);
         if (this.paths[0]) {
            this.fillWithAir(world, box, 0, 1, 2, 0, 2, 3);
         }

         if (this.paths[1]) {
            this.fillWithAir(world, box, 5, 1, 12, 6, 2, 12);
         }

         return true;
      }

      public static StructureComponent findValidPlacement(List components, Random rand, int x, int y, int z, int coordMode, int type) {
         StructureBoundingBox box = ProceduralStructureStart.getComponentToAddBoundingBox(x, y, z, -6, -1, 0, 9, 6, 12, coordMode);
         return box.minY > 10 && StructureComponent.findIntersecting(components, box) == null ? new BunkerComponents.Laboratory(type, box, coordMode) : null;
      }
   }

   public static class PowerRoom extends Component implements ProceduralStructureStart.ProceduralComponent {
      private boolean path;
      private int powerType;

      public PowerRoom() {
      }

      public PowerRoom(int componentType, StructureBoundingBox box, int coordMode, Random rand) {
         super(componentType);
         this.boundingBox = box;
         this.coordBaseMode = coordMode;
         float chance = rand.nextFloat();
         this.powerType = chance < 0.2 ? 2 : (chance < 0.6 ? 1 : 0);
      }

      @Override
      protected void func_143012_a(NBTTagCompound nbt) {
         super.func_143012_a(nbt);
         nbt.setBoolean("p", this.path);
      }

      @Override
      protected void func_143011_b(NBTTagCompound nbt) {
         super.func_143011_b(nbt);
         this.path = nbt.getBoolean("p");
      }

      @Override
      public void buildComponent(ProceduralStructureStart start, Random rand) {
         this.path = this.getNextComponentEast(start, this, this.coordBaseMode, rand, 4, 1) != null;
      }

      public boolean addComponentParts(World world, Random rand, StructureBoundingBox box) {
         this.fillWithAir(world, box, 1, 1, 1, 10, 3, 10);
         this.fillWithMetadataBlocks(world, box, 1, 0, 1, 10, 0, 10, ModBlocks.vinyl_tile, 1);
         this.fillWithBlocks(world, box, 1, 4, 1, 10, 4, 10, ModBlocks.vinyl_tile);
         this.fillWithBlocks(world, box, 0, 5, 0, 11, 5, 11, ModBlocks.reinforced_stone);
         this.fillWithRandomizedBlocks(world, box, 0, 0, 0, 11, 4, 0, rand, BunkerComponents.ConcreteBricks);
         this.fillWithRandomizedBlocks(world, box, 0, 0, 1, 0, 4, 10, rand, BunkerComponents.ConcreteBricks);
         this.fillWithRandomizedBlocks(world, box, 0, 0, 11, 11, 4, 11, rand, BunkerComponents.ConcreteBricks);
         this.fillWithRandomizedBlocks(world, box, 11, 0, 1, 11, 4, 10, rand, BunkerComponents.ConcreteBricks);
         this.fillWithRandomizedBlocks(world, box, 5, 1, 1, 5, 3, 6, rand, BunkerComponents.ConcreteBricks);
         this.fillWithRandomizedBlocks(world, box, 6, 1, 6, 10, 3, 6, rand, BunkerComponents.ConcreteBricks);
         this.placeBlockAtCurrentPosition(world, ModBlocks.reinforced_lamp_off, 0, 3, 5, 2, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.reinforced_lamp_off, 0, 3, 5, 5, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.reinforced_lamp_off, 0, 3, 5, 8, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.reinforced_lamp_off, 0, 6, 5, 8, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.reinforced_lamp_off, 0, 9, 5, 8, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.fan, 0, 3, 4, 2, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.fan, 0, 3, 4, 5, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.fan, 0, 3, 4, 8, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.fan, 0, 6, 4, 8, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.fan, 0, 9, 4, 8, box);
         this.fillWithBlocks(world, box, 7, 2, 6, 9, 2, 6, ModBlocks.reinforced_glass);
         int decoMetaE = this.getDecoMeta(5);
         int decoMetaW = this.getDecoMeta(4);
         int decoMetaN = this.getDecoMeta(3);
         int decoMetaS = this.getDecoMeta(2);
         int stairMetaS = this.getStairMeta(3);
         int stairMetaN = this.getStairMeta(2);
         int stairMetaW = this.getStairMeta(1);
         int stairMetaE = this.getStairMeta(0);
         switch (this.powerType) {
            case 1:
               this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_colored_ext, 5, 6, 1, 1, box);
               this.placeBlockAtCurrentPosition(world, ModBlocks.cable_detector, 0, 6, 2, 1, box);
               this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_colored_ext, 5, 6, 3, 1, box);
               this.placeLever(world, box, 3, false, 6, 2, 2);

               for (int i = 7; i <= 9; i += 2) {
                  this.placeBlockAtCurrentPosition(world, ModBlocks.steel_scaffold, 8, i, 1, 1, box);
                  this.placeBlockAtCurrentPosition(world, ModBlocks.machine_diesel, decoMetaE, i, 2, 1, box);
               }

               this.placeBlockAtCurrentPosition(world, ModBlocks.deco_pipe_rim_rusted, this.getPillarMeta(4), 8, 2, 1, box);
               this.placeBlockAtCurrentPosition(world, ModBlocks.deco_pipe_rim_rusted, this.getPillarMeta(4), 8, 2, 1, box);
               this.fillWithMetadataBlocks(world, box, 7, 3, 1, 9, 3, 1, ModBlocks.concrete_smooth_stairs, stairMetaS);
               this.fillWithBlocks(world, box, 10, 1, 1, 10, 1, 3, ModBlocks.deco_steel);
               this.placeBlockAtCurrentPosition(world, ModBlocks.deco_red_copper, 0, 10, 2, 1, box);
               this.placeBlockAtCurrentPosition(world, ModBlocks.deco_steel, 0, 10, 3, 1, box);
               this.placeBlockAtCurrentPosition(world, ModBlocks.steel_grate, 7, 10, 2, 2, box);
               this.placeBlockAtCurrentPosition(world, ModBlocks.deco_computer, this.getDecoModelMeta(2), 10, 3, 2, box);
               this.fillWithMetadataBlocks(world, box, 10, 2, 3, 10, 3, 3, ModBlocks.tape_recorder, decoMetaW);
               this.fillWithMetadataBlocks(world, box, 9, 1, 2, 9, 1, 3, ModBlocks.steel_grate, 7);
               this.fillWithBlocks(world, box, 9, 1, 5, 10, 1, 5, ModBlocks.barrel_corroded);
               this.placeBlockAtCurrentPosition(world, ModBlocks.barrel_corroded, 0, 10, 2, 5, box);
               this.fillWithBlocks(world, box, 6, 1, 5, 6, 2, 5, ModBlocks.barrel_corroded);
               this.placeBlockAtCurrentPosition(world, ModBlocks.barrel_corroded, 0, 6, 1, 2, box);
               break;
            case 2:
               for (int i = 7; i <= 9; i += 2) {
                  this.fillWithBlocks(world, box, i, 1, 2, i, 1, 4, ModBlocks.deco_lead);
                  this.fillWithBlocks(world, box, i, 2, 2, i, 2, 4, ModBlocks.block_lead);
                  this.fillWithBlocks(world, box, i, 3, 2, i, 3, 4, ModBlocks.deco_lead);
               }

               this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_colored_ext, 5, 8, 1, 4, box);
               this.placeBlockAtCurrentPosition(world, Blocks.redstone_lamp, 0, 8, 2, 4, box);
               this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_colored_ext, 5, 8, 3, 4, box);
               this.placeLever(world, box, 3, rand.nextBoolean(), 8, 2, 5);
               this.placeBlockAtCurrentPosition(world, ModBlocks.pwr_fuel, 0, 8, 1, 3, box);
               this.placeBlockAtCurrentPosition(world, ModBlocks.pwr_control, 0, 8, 2, 3, box);
               this.placeBlockAtCurrentPosition(world, ModBlocks.pwr_fuel, 0, 8, 3, 3, box);
               this.placeBlockAtCurrentPosition(world, ModBlocks.block_copper, 0, 8, 1, 2, box);
               this.placeBlockAtCurrentPosition(world, ModBlocks.block_lead, 0, 8, 2, 2, box);
               this.placeBlockAtCurrentPosition(world, ModBlocks.block_copper, 0, 8, 3, 2, box);
               this.placeBlockAtCurrentPosition(world, ModBlocks.pwr_channel, 0, 8, 1, 1, box);
               this.placeBlockAtCurrentPosition(world, ModBlocks.machine_condenser, 0, 8, 2, 1, box);
               this.placeBlockAtCurrentPosition(world, ModBlocks.pwr_channel, 0, 8, 3, 1, box);
               this.fillWithBlocks(world, box, 9, 1, 1, 9, 3, 1, ModBlocks.deco_steel);
               this.placeBlockAtCurrentPosition(world, ModBlocks.steel_grate, 7, 10, 1, 1, box);
               this.placeBlockAtCurrentPosition(world, ModBlocks.deco_computer, this.getDecoModelMeta(1), 10, 2, 1, box);
               this.placeBlockAtCurrentPosition(world, ModBlocks.tape_recorder, decoMetaN, 10, 3, 1, box);
               this.fillWithMetadataBlocks(world, box, 6, 1, 1, 7, 1, 1, ModBlocks.deco_pipe_quad_rusted, this.getPillarMeta(4));
               this.placeBlockAtCurrentPosition(world, ModBlocks.deco_pipe_quad_rusted, this.getPillarMeta(4), 7, 3, 1, box);
               this.placeBlockAtCurrentPosition(world, ModBlocks.fluid_duct_gauge, decoMetaN, 6, 3, 1, box);
               this.generateInvContents(world, box, rand, Blocks.chest, decoMetaN, 6, 1, 2, ItemPool.getPool("POOL_NUKE_FUEL"), 8);
               break;
            default:
               this.fillWithBlocks(world, box, 6, 1, 1, 6, 3, 1, ModBlocks.deco_pipe_framed_rusted);

               for (int i = 7; i <= 9; i += 2) {
                  this.placeBlockAtCurrentPosition(world, ModBlocks.machine_electric_furnace_off, decoMetaN, i, 1, 1, box);
                  this.placeBlockAtCurrentPosition(world, ModBlocks.steel_beam, 2, i, 2, 1, box);
                  this.placeBlockAtCurrentPosition(world, ModBlocks.machine_electric_furnace_off, decoMetaN, i, 3, 1, box);
               }

               this.placeBlockAtCurrentPosition(world, ModBlocks.deco_red_copper, 0, 8, 1, 1, box);
               this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_colored_ext, 5, 8, 2, 1, box);
               this.placeBlockAtCurrentPosition(world, ModBlocks.deco_red_copper, 0, 8, 3, 1, box);
               this.placeLever(world, box, 3, rand.nextBoolean(), 8, 2, 2);

               for (int i = 1; i <= 3; i += 2) {
                  this.placeBlockAtCurrentPosition(world, ModBlocks.deco_steel, 0, 10, i, 1, box);
                  this.fillWithMetadataBlocks(world, box, 10, i, 2, 10, i, 4, ModBlocks.deco_pipe_quad_rusted, this.getPillarMeta(8));
                  this.placeBlockAtCurrentPosition(world, ModBlocks.deco_steel, 0, 10, i, 5, box);
               }

               this.placeBlockAtCurrentPosition(world, ModBlocks.deco_pipe_framed_rusted, 0, 10, 2, 1, box);
               this.placeBlockAtCurrentPosition(world, ModBlocks.fluid_duct_gauge, decoMetaW, 10, 2, 5, box);
               this.placeBlockAtCurrentPosition(world, ModBlocks.barrel_plastic, 0, 6, 1, 5, box);
               this.generateInvContents(world, box, rand, Blocks.chest, decoMetaS, 7, 1, 5, ItemPool.getPool("POOL_SOLID_FUEL"), 5);
               this.generateInvContents(world, box, rand, Blocks.chest, decoMetaS, 9, 1, 5, ItemPool.getPool("POOL_SOLID_FUEL"), 6);
         }

         this.fillWithMetadataBlocks(world, box, 1, 1, 1, 1, 1, 5, ModBlocks.concrete_smooth_stairs, stairMetaW | 4);
         this.fillWithBlocks(world, box, 1, 1, 6, 1, 3, 6, ModBlocks.concrete_pillar);
         this.fillWithMetadataBlocks(world, box, 1, 3, 1, 1, 3, 5, ModBlocks.concrete_smooth_stairs, stairMetaW);
         this.placeBlockAtCurrentPosition(world, ModBlocks.machine_transformer, 0, 1, 2, 1, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.cable_diode, decoMetaN, 1, 2, 2, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.capacitor_copper, 0, 1, 2, 3, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.deco_red_copper, 0, 1, 2, 4, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.cable_switch, 0, 1, 2, 5, box);

         for (int i = 1; i <= 5; i += 4) {
            this.placeBlockAtCurrentPosition(world, ModBlocks.deco_beryllium, 0, i, 1, 10, box);
            this.placeBlockAtCurrentPosition(world, ModBlocks.steel_scaffold, 0, i, 2, 10, box);
            this.placeBlockAtCurrentPosition(world, ModBlocks.deco_beryllium, 0, i, 3, 10, box);
         }

         this.placeBlockAtCurrentPosition(world, ModBlocks.steel_scaffold, 0, 2, 1, 10, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.deco_tungsten, 0, 3, 1, 10, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.steel_scaffold, 0, 4, 1, 10, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.tape_recorder, decoMetaS, 2, 2, 10, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.deco_computer, this.getDecoModelMeta(0), 3, 2, 10, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.tape_recorder, decoMetaS, 4, 2, 10, box);
         this.fillWithMetadataBlocks(world, box, 2, 3, 10, 4, 3, 10, ModBlocks.tape_recorder, decoMetaS);
         this.fillWithMetadataBlocks(world, box, 8, 1, 10, 10, 1, 10, ModBlocks.concrete_smooth_stairs, stairMetaN | 4);
         this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_smooth_stairs, stairMetaE | 4, 10, 1, 9, box);
         this.placeBlockAtCurrentPosition(world, Blocks.oak_stairs, stairMetaS, 9, 1, 9, box);
         this.placeBlockAtCurrentPosition(world, Blocks.flower_pot, 0, 8, 2, 10, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.deco_computer, this.getDecoModelMeta(0), 9, 2, 10, box);
         this.generateInvContents(world, box, rand, Blocks.chest, decoMetaE, 1, 1, 7, ItemPool.getPool("POOL_MACHINE_PARTS"), 6);
         this.generateInvContents(world, box, rand, ModBlocks.filing_cabinet, this.getDecoModelMeta(0), 7, 1, 10, ItemPool.getPool("POOL_FILING_CABINET"), 4);
         this.placeDoor(world, box, ModBlocks.door_bunker, 1, true, rand.nextBoolean(), 3, 1, 0);
         this.placeDoor(world, box, ModBlocks.door_bunker, 1, false, rand.nextBoolean(), 4, 1, 0);
         this.placeDoor(world, box, ModBlocks.door_bunker, 0, false, false, 5, 1, 3);
         if (this.path) {
            this.fillWithAir(world, box, 11, 1, 7, 11, 2, 8);
         }

         return true;
      }

      public static StructureComponent findValidPlacement(List components, Random rand, int x, int y, int z, int coordMode, int type) {
         StructureBoundingBox box = ProceduralStructureStart.getComponentToAddBoundingBox(x, y, z, -4, -1, 0, 12, 6, 12, coordMode);
         return box.minY > 10 && StructureComponent.findIntersecting(components, box) == null
            ? new BunkerComponents.PowerRoom(type, box, coordMode, rand)
            : null;
      }
   }

   public static class StartingHub extends Component implements ProceduralStructureStart.ProceduralComponent {
      private boolean[] paths = new boolean[3];

      public StartingHub() {
      }

      public StartingHub(Random rand, int x, int z) {
         super(rand, x, 64, z, 7, 5, 7);
      }

      public StartingHub(int componentType, StructureBoundingBox box, int coordMode) {
         super(componentType);
         this.boundingBox = box;
         this.coordBaseMode = coordMode;
      }

      @Override
      protected void func_143012_a(NBTTagCompound nbt) {
         super.func_143012_a(nbt);

         for (int i = 0; i < this.paths.length; i++) {
            nbt.setBoolean("p" + i, this.paths[i]);
         }
      }

      @Override
      protected void func_143011_b(NBTTagCompound nbt) {
         super.func_143011_b(nbt);

         for (int i = 0; i < this.paths.length; i++) {
            this.paths[i] = nbt.getBoolean("p" + i);
         }
      }

      @Override
      public void buildComponent(ProceduralStructureStart start, Random rand) {
         this.paths[0] = this.getNextComponentEast(start, this, this.coordBaseMode, rand, 5, 1) != null;
         this.paths[1] = this.getNextComponentAntiNormal(start, this, this.coordBaseMode, rand, 4, 1) != null;
         this.paths[2] = this.getNextComponentWest(start, this, this.coordBaseMode, rand, 3, 1) != null;
      }

      public boolean addComponentParts(World world, Random rand, StructureBoundingBox box) {
         this.fillWithAir(world, box, 1, 1, 1, 6, 3, 6);
         this.fillWithMetadataBlocks(world, box, 1, 0, 1, 6, 0, 6, ModBlocks.vinyl_tile, 1);
         this.fillWithBlocks(world, box, 1, 4, 1, 6, 4, 6, ModBlocks.vinyl_tile);
         this.fillWithBlocks(world, box, 1, 4, 4, 3, 4, 6, ModBlocks.reinforced_stone);
         this.fillWithBlocks(world, box, 0, 5, 0, 7, 5, 7, ModBlocks.reinforced_stone);
         this.fillWithRandomizedBlocks(world, box, 0, 0, 0, 0, 4, 7, rand, BunkerComponents.ConcreteBricks);
         this.fillWithRandomizedBlocks(world, box, 1, 0, 7, 6, 4, 7, rand, BunkerComponents.ConcreteBricks);
         this.fillWithRandomizedBlocks(world, box, 7, 0, 0, 7, 4, 7, rand, BunkerComponents.ConcreteBricks);
         this.fillWithRandomizedBlocks(world, box, 1, 0, 0, 6, 4, 0, rand, BunkerComponents.ConcreteBricks);
         int hpos = Component.getAverageHeight(world, this.boundingBox, box, this.boundingBox.maxY) - this.boundingBox.minY;
         this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_slab, 1, 0, hpos, 5, box);
         this.fillWithMetadataBlocks(world, box, 1, hpos, 4, 1, hpos, 6, ModBlocks.concrete_smooth_stairs, this.getStairMeta(0));
         this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_slab, 1, 2, hpos, 3, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_smooth_stairs, this.getStairMeta(2), 2, hpos, 4, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.trapdoor_steel, this.getDecoModelMeta(8) >> 2, 2, hpos, 5, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_smooth_stairs, this.getStairMeta(3), 2, hpos, 6, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_slab, 1, 2, hpos, 7, box);
         this.fillWithMetadataBlocks(world, box, 3, hpos, 4, 3, hpos, 6, ModBlocks.concrete_smooth_stairs, this.getStairMeta(1));
         this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_slab, 1, 4, hpos, 5, box);
         this.fillWithBlocks(world, box, 1, 6, 4, 1, hpos - 1, 6, ModBlocks.reinforced_stone);
         this.fillWithBlocks(world, box, 2, 1, 6, 2, hpos - 1, 6, ModBlocks.reinforced_stone);
         this.fillWithBlocks(world, box, 3, 6, 4, 3, hpos - 1, 6, ModBlocks.reinforced_stone);
         this.fillWithBlocks(world, box, 2, 6, 4, 2, hpos - 1, 4, ModBlocks.reinforced_stone);
         this.fillWithMetadataBlocks(world, box, 2, 1, 5, 2, hpos - 1, 5, ModBlocks.ladder_sturdy, this.getDecoMeta(2));
         this.placeBlockAtCurrentPosition(world, ModBlocks.reinforced_lamp_off, 0, 2, 5, 2, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.reinforced_lamp_off, 0, 5, 5, 2, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.reinforced_lamp_off, 0, 5, 5, 5, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.fan, 0, 2, 4, 2, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.fan, 0, 5, 4, 2, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.fan, 0, 5, 4, 5, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.deco_tungsten, 0, 3, 1, 6, box);
         this.generateInvContents(world, box, rand, Blocks.chest, this.getDecoMeta(3), 4, 1, 6, ItemPool.getPool("POOL_ANTENNA"), 5);
         this.placeBlockAtCurrentPosition(world, ModBlocks.deco_tungsten, 0, 5, 1, 6, box);
         this.fillWithMetadataBlocks(world, box, 3, 2, 6, 5, 2, 6, ModBlocks.concrete_smooth_stairs, this.getStairMeta(2) | 4);
         this.fillWithMetadataBlocks(world, box, 3, 3, 6, 5, 3, 6, ModBlocks.tape_recorder, this.getDecoMeta(2));
         this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_smooth_stairs, this.getStairMeta(1) | 4, 3, 1, 4, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_smooth_stairs, this.getStairMeta(3) | 4, 4, 1, 4, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.concrete_smooth_stairs, this.getStairMeta(0) | 4, 5, 1, 4, box);
         this.placeBlockAtCurrentPosition(world, ModBlocks.deco_computer, this.getDecoModelMeta(1), 4, 2, 4, box);
         if (this.paths[0]) {
            this.fillWithAir(world, box, 7, 1, 2, 7, 2, 3);
         }

         if (this.paths[1]) {
            this.fillWithAir(world, box, 3, 1, 0, 4, 2, 0);
         }

         if (this.paths[2]) {
            this.fillWithAir(world, box, 0, 1, 2, 0, 2, 3);
         }

         return true;
      }
   }
}
