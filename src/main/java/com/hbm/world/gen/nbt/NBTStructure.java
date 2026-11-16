package com.hbm.world.gen.nbt;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockWand;
import com.hbm.blocks.generic.BlockWandTandem;
import com.hbm.config.GeneralConfig;
import com.hbm.config.ServerConfig;
import com.hbm.config.StructureConfig;
import com.hbm.handler.ThreeInts;
import com.hbm.interfaces.Untested;
import com.hbm.main.MainRegistry;
import com.hbm.util.Tuple;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.world.gen.nbt.selector.BiomeBlockSelector;
import cpw.mods.fml.common.registry.GameRegistry;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.block.BlockButton;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockLadder;
import net.minecraft.block.BlockLever;
import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.BlockSign;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockTorch;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.BlockTripWireHook;
import net.minecraft.block.BlockVine;
import net.minecraft.client.Minecraft;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.structure.MapGenStructure;
import net.minecraft.world.gen.structure.MapGenStructureIO;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureStart;
import net.minecraft.world.gen.structure.StructureComponent.BlockSelector;
import net.minecraftforge.common.util.ForgeDirection;
import org.apache.commons.io.IOUtils;

public class NBTStructure {
   private static Map<String, SpawnCondition> namedMap = new HashMap<>();
   protected static Map<Integer, List<SpawnCondition>> spawnMap = new HashMap<>();
   protected static Map<Integer, List<SpawnCondition>> customSpawnMap = new HashMap<>();
   private static Map<Integer, Map<Integer, NBTStructure.WeightedSpawnList>> validBiomeCache = new HashMap<>();
   private String name;
   private boolean isLoaded;
   protected ThreeInts size;
   private List<Tuple.Pair<Short, String>> itemPalette;
   private NBTStructure.BlockState[][][] blockArray;
   private List<List<NBTStructure.JigsawConnection>> fromConnections;
   private Map<String, List<NBTStructure.JigsawConnection>> toTopConnections;
   private Map<String, List<NBTStructure.JigsawConnection>> toBottomConnections;
   private Map<String, List<NBTStructure.JigsawConnection>> toHorizontalConnections;
   @Untested
   private static Map<String, NBTStructure.BlockMigration> substitutions = new HashMap() {
      {
         this.put("hbm:tile.ore_coal_oil", new NBTStructure.BlockMigration("coal_ore"));
      }
   };

   public NBTStructure(ResourceLocation resource) {
      InputStream stream = NBTStructure.class.getResourceAsStream("/assets/" + resource.getResourceDomain() + "/" + resource.getResourcePath());
      if (stream != null) {
         this.name = resource.getResourcePath();
         this.loadStructure(stream);
      } else {
         this.name = resource.getResourcePath();
         MainRegistry.logger.error("NBT Structure not found: " + resource.getResourcePath());
      }
   }

   public NBTStructure(String name, InputStream stream) {
      this.name = name;
      this.loadStructure(stream);
   }

   public NBTStructure(File file) throws FileNotFoundException {
      this.name = file.getName();
      InputStream stream = new FileInputStream(file);
      this.loadStructure(stream);
      IOUtils.closeQuietly(stream);
   }

   public String getName() {
      return this.name.substring(0, this.name.length() - 4);
   }

   public int getSizeX() {
      return this.size.x;
   }

   public int getSizeY() {
      return this.size.y;
   }

   public int getSizeZ() {
      return this.size.z;
   }

   public static void register() {
      MapGenStructureIO.registerStructure(NBTStructure.Start.class, "NBTStructures");
      MapGenStructureIO.func_143031_a(NBTStructure.Component.class, "NBTComponents");
   }

   public static void registerStructure(int dimensionId, SpawnCondition spawn) {
      if (namedMap.containsKey(spawn.name) && namedMap.get(spawn.name) != spawn) {
         throw new IllegalStateException(
            "A severe error has occurred in NBTStructure! A SpawnCondition has been registered with the same name as another: " + spawn.name
         );
      } else {
         namedMap.put(spawn.name, spawn);
         if (spawn.checkCoordinates != null) {
            List<SpawnCondition> spawnList = customSpawnMap.computeIfAbsent(dimensionId, integer -> new ArrayList<>());
            spawnList.add(spawn);
         } else {
            List<SpawnCondition> spawnList = spawnMap.computeIfAbsent(dimensionId, integer -> new ArrayList<>());
            spawnList.add(spawn);
         }
      }
   }

   public static void registerStructure(SpawnCondition spawn, int[] dimensionIds) {
      for (int dimensionId : dimensionIds) {
         registerStructure(dimensionId, spawn);
      }
   }

   public static void registerNullWeight(int dimensionId, int weight) {
      registerNullWeight(dimensionId, weight, null);
   }

   public static void registerNullWeight(int dimensionId, int weight, Predicate<BiomeGenBase> predicate) {
      SpawnCondition spawn = new SpawnCondition(weight, predicate);
      List<SpawnCondition> spawnList = spawnMap.computeIfAbsent(dimensionId, integer -> new ArrayList<>());
      spawnList.add(spawn);
   }

   public static List<String> listStructures() {
      List<String> names = new ArrayList<>(namedMap.keySet());
      names.sort((a, b) -> a.compareTo(b));
      return names;
   }

   public static SpawnCondition getStructure(String name) {
      return namedMap.get(name);
   }

   public static NBTTagCompound saveArea(World world, int x1, int y1, int z1, int x2, int y2, int z2, Set<Tuple.Pair<Block, Integer>> exclude) {
      NBTTagCompound structure = new NBTTagCompound();
      NBTTagList nbtBlocks = new NBTTagList();
      NBTTagList nbtPalette = new NBTTagList();
      NBTTagList nbtItemPalette = new NBTTagList();
      Map<Tuple.Pair<Block, Integer>, Integer> palette = new HashMap<>();
      Map<Short, Integer> itemPalette = new HashMap<>();
      structure.setInteger("version", 1);
      int ox = Math.min(x1, x2);
      int oy = Math.min(y1, y2);
      int oz = Math.min(z1, z2);

      for (int x = ox; x <= Math.max(x1, x2); x++) {
         for (int y = oy; y <= Math.max(y1, y2); y++) {
            for (int z = oz; z <= Math.max(z1, z2); z++) {
               Tuple.Pair<Block, Integer> block = new Tuple.Pair<>(world.getBlock(x, y, z), world.getBlockMetadata(x, y, z));
               if (!exclude.contains(block)) {
                  if (block.key instanceof BlockWand) {
                     block.key = ((BlockWand)block.key).exportAs;
                  }

                  int paletteId = palette.size();
                  if (palette.containsKey(block)) {
                     paletteId = palette.get(block);
                  } else {
                     palette.put(block, paletteId);
                     NBTTagCompound nbtBlock = new NBTTagCompound();
                     nbtBlock.setString("Name", GameRegistry.findUniqueIdentifierFor(block.key).toString());
                     NBTTagCompound nbtProp = new NBTTagCompound();
                     nbtProp.setString("meta", block.value.toString());
                     nbtBlock.setTag("Properties", nbtProp);
                     nbtPalette.appendTag(nbtBlock);
                  }

                  NBTTagCompound nbtBlock = new NBTTagCompound();
                  nbtBlock.setInteger("state", paletteId);
                  NBTTagList nbtPos = new NBTTagList();
                  nbtPos.appendTag(new NBTTagInt(x - ox));
                  nbtPos.appendTag(new NBTTagInt(y - oy));
                  nbtPos.appendTag(new NBTTagInt(z - oz));
                  nbtBlock.setTag("pos", nbtPos);
                  TileEntity te = world.getTileEntity(x, y, z);
                  if (te != null) {
                     NBTTagCompound nbt = new NBTTagCompound();
                     te.writeToNBT(nbt);
                     nbt.removeTag("x");
                     nbt.removeTag("y");
                     nbt.removeTag("z");
                     nbtBlock.setTag("nbt", nbt);
                     String itemKey = null;
                     if (nbt.hasKey("items")) {
                        itemKey = "items";
                     }

                     if (nbt.hasKey("Items")) {
                        itemKey = "Items";
                     }

                     if (nbt.hasKey(itemKey)) {
                        NBTTagList items = nbt.getTagList(itemKey, 10);

                        for (int i = 0; i < items.tagCount(); i++) {
                           NBTTagCompound item = items.getCompoundTagAt(i);
                           short id = item.getShort("id");
                           String name = GameRegistry.findUniqueIdentifierFor(Item.getItemById(id)).toString();
                           if (!itemPalette.containsKey(id)) {
                              int itemPaletteId = itemPalette.size();
                              itemPalette.put(id, itemPaletteId);
                              NBTTagCompound nbtItem = new NBTTagCompound();
                              nbtItem.setShort("ID", id);
                              nbtItem.setString("Name", name);
                              nbtItemPalette.appendTag(nbtItem);
                           }
                        }
                     }
                  }

                  nbtBlocks.appendTag(nbtBlock);
               }
            }
         }
      }

      structure.setTag("blocks", nbtBlocks);
      structure.setTag("palette", nbtPalette);
      structure.setTag("itemPalette", nbtItemPalette);
      NBTTagList nbtSize = new NBTTagList();
      nbtSize.appendTag(new NBTTagInt(Math.abs(x1 - x2) + 1));
      nbtSize.appendTag(new NBTTagInt(Math.abs(y1 - y2) + 1));
      nbtSize.appendTag(new NBTTagInt(Math.abs(z1 - z2) + 1));
      structure.setTag("size", nbtSize);
      structure.setTag("entities", new NBTTagList());
      return structure;
   }

   public static File quickSaveArea(String filename, World world, int x1, int y1, int z1, int x2, int y2, int z2, Set<Tuple.Pair<Block, Integer>> exclude) {
      NBTTagCompound structure = saveArea(world, x1, y1, z1, x2, y2, z2, exclude);

      try {
         File structureDirectory = new File(Minecraft.getMinecraft().mcDataDir, "structures");
         structureDirectory.mkdir();
         File structureFile = new File(structureDirectory, filename);
         CompressedStreamTools.writeCompressed(structure, new FileOutputStream(structureFile));
         return structureFile;
      } catch (Exception var12) {
         MainRegistry.logger.warn("Failed to save NBT structure", var12);
         return null;
      }
   }

   private void loadStructure(InputStream inputStream) {
      try {
         NBTTagCompound data = CompressedStreamTools.readCompressed(inputStream);
         this.size = this.parsePos(data.getTagList("size", 3));
         NBTTagList paletteList = data.getTagList("palette", 10);
         NBTStructure.BlockDefinition[] palette = new NBTStructure.BlockDefinition[paletteList.tagCount()];

         for (int i = 0; i < paletteList.tagCount(); i++) {
            NBTTagCompound p = paletteList.getCompoundTagAt(i);
            String blockName = p.getString("Name");
            int meta = 0;
            NBTTagCompound prop = p.getCompoundTag("Properties");
            if (substitutions.containsKey(blockName)) {
               NBTStructure.BlockMigration mig = substitutions.get(blockName);
               blockName = mig.block;
               meta = mig.meta;
            }

            try {
               meta = Integer.parseInt(prop.getString("meta"));
            } catch (NumberFormatException var34) {
               MainRegistry.logger.info("Failed to parse: " + prop.getString("meta"));
               meta = 0;
            }

            palette[i] = new NBTStructure.BlockDefinition(blockName, meta);
            if (ServerConfig.STRUCTURE_DEBUG.get() && palette[i].block == Blocks.air) {
               palette[i] = new NBTStructure.BlockDefinition(ModBlocks.wand_air, meta);
            }
         }

         if (data.hasKey("itemPalette")) {
            NBTTagList itemPaletteList = data.getTagList("itemPalette", 10);
            this.itemPalette = new ArrayList<>(itemPaletteList.tagCount());

            for (int i = 0; i < itemPaletteList.tagCount(); i++) {
               NBTTagCompound px = itemPaletteList.getCompoundTagAt(i);
               short id = px.getShort("ID");
               String name = px.getString("Name");
               this.itemPalette.add(new Tuple.Pair<>(id, name));
            }
         } else {
            this.itemPalette = null;
         }

         NBTTagList blockData = data.getTagList("blocks", 10);
         this.blockArray = new NBTStructure.BlockState[this.size.x][this.size.y][this.size.z];
         List<NBTStructure.JigsawConnection> connections = new ArrayList<>();

         for (int i = 0; i < blockData.tagCount(); i++) {
            NBTTagCompound block = blockData.getCompoundTagAt(i);
            int state = block.getInteger("state");
            ThreeInts pos = this.parsePos(block.getTagList("pos", 3));
            NBTStructure.BlockState blockState = new NBTStructure.BlockState(palette[state]);
            if (block.hasKey("nbt")) {
               NBTTagCompound nbt = block.getCompoundTag("nbt");
               blockState.nbt = nbt;
               if (blockState.definition.block == ModBlocks.wand_jigsaw) {
                  if (this.toTopConnections == null) {
                     this.toTopConnections = new HashMap<>();
                  }

                  if (this.toBottomConnections == null) {
                     this.toBottomConnections = new HashMap<>();
                  }

                  if (this.toHorizontalConnections == null) {
                     this.toHorizontalConnections = new HashMap<>();
                  }

                  int selectionPriority = nbt.getInteger("selection");
                  int placementPriority = nbt.getInteger("placement");
                  ForgeDirection direction = ForgeDirection.getOrientation(nbt.getInteger("direction"));
                  String poolName = nbt.getString("pool");
                  String ourName = nbt.getString("name");
                  String targetName = nbt.getString("target");
                  String replaceBlock = nbt.getString("block");
                  int replaceMeta = nbt.getInteger("meta");
                  boolean isRollable = nbt.getBoolean("roll");
                  NBTStructure.JigsawConnection connection = new NBTStructure.JigsawConnection(
                     pos, direction, poolName, targetName, isRollable, selectionPriority, placementPriority
                  );
                  connections.add(connection);
                  Map<String, List<NBTStructure.JigsawConnection>> toConnections = null;
                  if (direction == ForgeDirection.UP) {
                     toConnections = this.toTopConnections;
                  } else if (direction == ForgeDirection.DOWN) {
                     toConnections = this.toBottomConnections;
                  } else {
                     toConnections = this.toHorizontalConnections;
                  }

                  List<NBTStructure.JigsawConnection> namedConnections = toConnections.computeIfAbsent(ourName, name -> new ArrayList<>());
                  namedConnections.add(connection);
                  if (!ServerConfig.STRUCTURE_DEBUG.get()) {
                     blockState = new NBTStructure.BlockState(new NBTStructure.BlockDefinition(replaceBlock, replaceMeta));
                  }
               }
            }

            this.blockArray[pos.x][pos.y][pos.z] = blockState;
         }

         if (connections.size() > 0) {
            this.fromConnections = new ArrayList<>();
            connections.sort((a, b) -> b.selectionPriority - a.selectionPriority);
            List<NBTStructure.JigsawConnection> innerList = null;
            int currentPriority = 0;

            for (NBTStructure.JigsawConnection connectionx : connections) {
               if (innerList == null || currentPriority != connectionx.selectionPriority) {
                  innerList = new ArrayList<>();
                  this.fromConnections.add(innerList);
                  currentPriority = connectionx.selectionPriority;
               }

               innerList.add(connectionx);
            }
         }

         this.isLoaded = true;
      } catch (Exception var35) {
         MainRegistry.logger.error("Exception reading NBT Structure format", var35);
      } finally {
         try {
            inputStream.close();
         } catch (IOException var33) {
         }
      }
   }

   private HashMap<Short, Short> getWorldItemPalette() {
      if (this.itemPalette == null) {
         return null;
      } else {
         HashMap<Short, Short> worldItemPalette = new HashMap<>();

         for (Tuple.Pair<Short, String> entry : this.itemPalette) {
            Item item = (Item)Item.itemRegistry.getObject(entry.getValue());
            worldItemPalette.put(entry.getKey(), (short)Item.getIdFromItem(item));
         }

         return worldItemPalette;
      }
   }

   private TileEntity buildTileEntity(
      World world, Block block, HashMap<Short, Short> worldItemPalette, NBTTagCompound nbt, int coordBaseMode, String structureName
   ) {
      nbt = (NBTTagCompound)nbt.copy();
      if (worldItemPalette != null) {
         this.relinkItems(worldItemPalette, nbt);
      }

      TileEntity te = TileEntity.createAndLoadEntity(nbt);
      if (te instanceof INBTTileEntityTransformable) {
         ((INBTTileEntityTransformable)te).transformTE(world, coordBaseMode);
      }

      if (te instanceof BlockWandTandem.TileEntityWandTandem) {
         ((BlockWandTandem.TileEntityWandTandem)te).arm(getStructure(structureName));
      }

      return te;
   }

   public void build(World world, int x, int y, int z) {
      this.build(world, x, y, z, 0, true, false);
   }

   public void build(World world, int x, int y, int z, int coordBaseMode) {
      this.build(world, x, y, z, coordBaseMode, true, false);
   }

   public void build(World world, int x, int y, int z, int coordBaseMode, boolean center, boolean wipeExisting) {
      if (!this.isLoaded) {
         MainRegistry.logger.info("NBTStructure is invalid");
      } else {
         HashMap<Short, Short> worldItemPalette = this.getWorldItemPalette();
         if (center) {
            boolean swizzle = coordBaseMode == 1 || coordBaseMode == 3;
            x -= (swizzle ? this.size.z : this.size.x) / 2;
            z -= (swizzle ? this.size.x : this.size.z) / 2;
         }

         int maxX = this.size.x;
         int maxZ = this.size.z;

         for (int bx = 0; bx < maxX; bx++) {
            for (int bz = 0; bz < maxZ; bz++) {
               int rx = this.rotateX(bx, bz, coordBaseMode) + x;
               int rz = this.rotateZ(bx, bz, coordBaseMode) + z;

               for (int by = 0; by < this.size.y; by++) {
                  NBTStructure.BlockState state = this.blockArray[bx][by][bz];
                  if (state == null) {
                     if (wipeExisting) {
                        world.setBlock(rx, by + y, rz, Blocks.air, 0, 2);
                     }
                  } else {
                     int ry = by + y;
                     Block block = this.transformBlock(state.definition, null, world.rand);
                     int meta = this.transformMeta(state.definition, null, coordBaseMode);
                     if (ry >= 1) {
                        world.setBlock(rx, ry, rz, block, meta, 2);
                        if (state.nbt != null) {
                           TileEntity te = this.buildTileEntity(world, block, worldItemPalette, state.nbt, coordBaseMode, null);
                           world.setTileEntity(rx, ry, rz, te);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public void build(World world, JigsawPiece piece, int x, int y, int z, int coordBaseMode, String structureName) {
      StructureBoundingBox bb;
      switch (coordBaseMode) {
         case 1:
         case 3:
            bb = new StructureBoundingBox(x, y, z, x + piece.structure.size.z - 1, y + piece.structure.size.y - 1, z + piece.structure.size.x - 1);
            break;
         default:
            bb = new StructureBoundingBox(x, y, z, x + piece.structure.size.x - 1, y + piece.structure.size.y - 1, z + piece.structure.size.z - 1);
      }

      this.build(world, piece, bb, bb, coordBaseMode, structureName);
   }

   protected boolean build(
      World world, JigsawPiece piece, StructureBoundingBox totalBounds, StructureBoundingBox generatingBounds, int coordBaseMode, String structureName
   ) {
      if (!this.isLoaded) {
         MainRegistry.logger.info("NBTStructure is invalid");
         return false;
      } else {
         HashMap<Short, Short> worldItemPalette = this.getWorldItemPalette();
         int sizeX = totalBounds.maxX - totalBounds.minX;
         int sizeZ = totalBounds.maxZ - totalBounds.minZ;
         boolean swizzle = coordBaseMode == 1 || coordBaseMode == 3;
         int expectedX = (swizzle ? this.size.z : this.size.x) - 1;
         int expectedZ = (swizzle ? this.size.x : this.size.z) - 1;
         if (sizeX == expectedX && sizeZ == expectedZ) {
            int absMinX = Math.max(generatingBounds.minX - totalBounds.minX, 0);
            int absMaxX = Math.min(generatingBounds.maxX - totalBounds.minX, sizeX);
            int absMinZ = Math.max(generatingBounds.minZ - totalBounds.minZ, 0);
            int absMaxZ = Math.min(generatingBounds.maxZ - totalBounds.minZ, sizeZ);
            if (absMinX <= sizeX && absMaxX >= 0 && absMinZ <= sizeZ && absMaxZ >= 0) {
               int rotMinX = this.unrotateX(absMinX, absMinZ, coordBaseMode);
               int rotMaxX = this.unrotateX(absMaxX, absMaxZ, coordBaseMode);
               int rotMinZ = this.unrotateZ(absMinX, absMinZ, coordBaseMode);
               int rotMaxZ = this.unrotateZ(absMaxX, absMaxZ, coordBaseMode);
               int minX = Math.min(rotMinX, rotMaxX);
               int maxX = Math.max(rotMinX, rotMaxX);
               int minZ = Math.min(rotMinZ, rotMaxZ);
               int maxZ = Math.max(rotMinZ, rotMaxZ);
               if (piece.blockTable != null || piece.platform != null) {
                  BiomeGenBase biome = world.getWorldChunkManager().getBiomeGenAt(generatingBounds.getCenterX(), generatingBounds.getCenterZ());
                  if (piece.blockTable != null) {
                     for (BlockSelector selector : piece.blockTable.values()) {
                        if (selector instanceof BiomeBlockSelector) {
                           ((BiomeBlockSelector)selector).nextBiome = biome;
                        }
                     }
                  }

                  if (piece.platform instanceof BiomeBlockSelector) {
                     ((BiomeBlockSelector)piece.platform).nextBiome = biome;
                  }
               }

               for (int bx = minX; bx <= maxX; bx++) {
                  for (int bz = minZ; bz <= maxZ; bz++) {
                     int rx = this.rotateX(bx, bz, coordBaseMode) + totalBounds.minX;
                     int rz = this.rotateZ(bx, bz, coordBaseMode) + totalBounds.minZ;
                     int oy = piece.conformToTerrain ? world.getTopSolidOrLiquidBlock(rx, rz) + piece.heightOffset : totalBounds.minY;
                     boolean hasBase = false;

                     for (int by = 0; by < this.size.y; by++) {
                        NBTStructure.BlockState state = this.blockArray[bx][by][bz];
                        if (state != null) {
                           int ry = by + oy;
                           Block block = this.transformBlock(state.definition, piece.blockTable, world.rand);
                           int meta = this.transformMeta(state.definition, piece.blockTable, coordBaseMode);
                           if (ry >= 1) {
                              world.setBlock(rx, ry, rz, block, meta, 2);
                              if (state.nbt != null) {
                                 TileEntity te = this.buildTileEntity(world, block, worldItemPalette, state.nbt, coordBaseMode, structureName);
                                 world.setTileEntity(rx, ry, rz, te);
                              }

                              if (by == 0 && piece.platform != null && !block.getMaterial().isReplaceable()) {
                                 hasBase = true;
                              }
                           }
                        }
                     }

                     if (hasBase && !piece.conformToTerrain) {
                        for (int y = oy - 1; y > 0 && world.getBlock(rx, y, rz).isReplaceable(world, rx, y, rz); y--) {
                           piece.platform.selectBlocks(world.rand, 0, 0, 0, false);
                           world.setBlock(rx, y, rz, piece.platform.func_151561_a(), piece.platform.getSelectedBlockMetaData(), 2);
                        }
                     }
                  }
               }

               return true;
            } else {
               return true;
            }
         } else {
            MainRegistry.logger
               .warn(
                  "NBT structure {} bounds mismatch (saved {}x{}, expected {}x{}) - structure changed since worldgen, skipping piece",
                  new Object[]{this.name, sizeX, sizeZ, expectedX, expectedZ}
               );
            return false;
         }
      }
   }

   public List<NBTStructure.JigsawConnection> getConnectionPool(ForgeDirection dir, String target) {
      if (dir == ForgeDirection.DOWN) {
         return this.toTopConnections.get(target);
      } else {
         return dir == ForgeDirection.UP ? this.toBottomConnections.get(target) : this.toHorizontalConnections.get(target);
      }
   }

   private ThreeInts parsePos(NBTTagList pos) {
      NBTBase xb = (NBTBase)pos.tagList.get(0);
      int x = ((NBTTagInt)xb).func_150287_d();
      NBTBase yb = (NBTBase)pos.tagList.get(1);
      int y = ((NBTTagInt)yb).func_150287_d();
      NBTBase zb = (NBTBase)pos.tagList.get(2);
      int z = ((NBTTagInt)zb).func_150287_d();
      return new ThreeInts(x, y, z);
   }

   private void relinkItems(HashMap<Short, Short> palette, NBTTagCompound nbt) {
      NBTTagList items = null;
      if (nbt.hasKey("items")) {
         items = nbt.getTagList("items", 10);
      }

      if (nbt.hasKey("Items")) {
         items = nbt.getTagList("Items", 10);
      }

      if (items != null) {
         for (int i = 0; i < items.tagCount(); i++) {
            NBTTagCompound item = items.getCompoundTagAt(i);
            item.setShort("id", palette.getOrDefault(item.getShort("id"), (short)0));
         }
      }
   }

   private Block transformBlock(NBTStructure.BlockDefinition definition, Map<Block, BlockSelector> blockTable, Random rand) {
      if (blockTable != null && blockTable.containsKey(definition.block)) {
         BlockSelector selector = blockTable.get(definition.block);
         selector.selectBlocks(rand, 0, 0, 0, false);
         return selector.func_151561_a();
      } else {
         return definition.block instanceof INBTBlockTransformable
            ? ((INBTBlockTransformable)definition.block).transformBlock(definition.block)
            : definition.block;
      }
   }

   private int transformMeta(NBTStructure.BlockDefinition definition, Map<Block, BlockSelector> blockTable, int coordBaseMode) {
      if (blockTable != null && blockTable.containsKey(definition.block)) {
         return blockTable.get(definition.block).getSelectedBlockMetaData();
      } else if (definition.block instanceof INBTBlockTransformable) {
         return ((INBTBlockTransformable)definition.block).transformMeta(definition.meta, coordBaseMode);
      } else if (coordBaseMode == 0) {
         return definition.meta;
      } else if (definition.block instanceof BlockStairs) {
         return INBTBlockTransformable.transformMetaStairs(definition.meta, coordBaseMode);
      } else if (definition.block instanceof BlockRotatedPillar) {
         return INBTBlockTransformable.transformMetaPillar(definition.meta, coordBaseMode);
      } else if (definition.block instanceof BlockDirectional) {
         return INBTBlockTransformable.transformMetaDirectional(definition.meta, coordBaseMode);
      } else if (definition.block instanceof BlockTorch) {
         return INBTBlockTransformable.transformMetaTorch(definition.meta, coordBaseMode);
      } else if (definition.block instanceof BlockButton) {
         return INBTBlockTransformable.transformMetaTorch(definition.meta, coordBaseMode);
      } else if (definition.block instanceof BlockDoor) {
         return INBTBlockTransformable.transformMetaDoor(definition.meta, coordBaseMode);
      } else if (definition.block instanceof BlockLever) {
         return INBTBlockTransformable.transformMetaLever(definition.meta, coordBaseMode);
      } else if (definition.block instanceof BlockSign) {
         return INBTBlockTransformable.transformMetaDeco(definition.meta, coordBaseMode);
      } else if (definition.block instanceof BlockLadder) {
         return INBTBlockTransformable.transformMetaDeco(definition.meta, coordBaseMode);
      } else if (definition.block instanceof BlockTripWireHook) {
         return INBTBlockTransformable.transformMetaDirectional(definition.meta, coordBaseMode);
      } else if (definition.block instanceof BlockVine) {
         return INBTBlockTransformable.transformMetaVine(definition.meta, coordBaseMode);
      } else {
         return definition.block instanceof BlockTrapDoor ? INBTBlockTransformable.transformMetaTrapdoor(definition.meta, coordBaseMode) : definition.meta;
      }
   }

   public int rotateX(int x, int z, int coordBaseMode) {
      switch (coordBaseMode) {
         case 1:
            return this.size.z - 1 - z;
         case 2:
            return this.size.x - 1 - x;
         case 3:
            return z;
         default:
            return x;
      }
   }

   public int rotateZ(int x, int z, int coordBaseMode) {
      switch (coordBaseMode) {
         case 1:
            return x;
         case 2:
            return this.size.z - 1 - z;
         case 3:
            return this.size.x - 1 - x;
         default:
            return z;
      }
   }

   private int unrotateX(int x, int z, int coordBaseMode) {
      switch (coordBaseMode) {
         case 1:
            return z;
         case 2:
            return this.size.x - 1 - x;
         case 3:
            return this.size.x - 1 - z;
         default:
            return x;
      }
   }

   private int unrotateZ(int x, int z, int coordBaseMode) {
      switch (coordBaseMode) {
         case 1:
            return this.size.z - 1 - x;
         case 2:
            return this.size.z - 1 - z;
         case 3:
            return x;
         default:
            return z;
      }
   }

   private static class BlockDefinition {
      final Block block;
      final int meta;

      BlockDefinition(String name, int meta) {
         Block block = Block.getBlockFromName(name);
         if (block == null) {
            block = Blocks.air;
         }

         this.block = block;
         this.meta = meta;
      }

      BlockDefinition(Block block, int meta) {
         this.block = block;
         this.meta = meta;
      }
   }

   public static class BlockMigration {
      public String block;
      public int meta;
      public Consumer<TileEntity> tileEntityTransformerObject;

      public BlockMigration(String block) {
         this(block, 0, null);
      }

      public BlockMigration(String block, int meta) {
         this(block, meta, null);
      }

      public BlockMigration(String block, Consumer<TileEntity> teto) {
         this(block, 0, teto);
      }

      public BlockMigration(String block, int meta, Consumer<TileEntity> teto) {
         this.block = block;
         this.meta = meta;
         this.tileEntityTransformerObject = teto;
      }
   }

   private static class BlockState {
      final NBTStructure.BlockDefinition definition;
      NBTTagCompound nbt;

      BlockState(NBTStructure.BlockDefinition definition) {
         this.definition = definition;
      }
   }

   public static class Component extends StructureComponent {
      JigsawPiece piece;
      int minHeight = 1;
      int maxHeight = 128;
      boolean heightUpdated = false;
      int priority;
      private NBTStructure.Start parent;
      private NBTStructure.JigsawConnection connectedFrom;

      public Component() {
      }

      public Component(SpawnCondition spawn, JigsawPiece piece, Random rand, int x, int z) {
         this(spawn, piece, rand, x, 0, z, rand.nextInt(4));
      }

      public Component(SpawnCondition spawn, JigsawPiece piece, Random rand, int x, int y, int z, int coordBaseMode) {
         super(0);
         this.coordBaseMode = coordBaseMode;
         this.piece = piece;
         this.minHeight = spawn.minHeight;
         this.maxHeight = spawn.maxHeight;
         switch (this.coordBaseMode) {
            case 1:
            case 3:
               this.boundingBox = new StructureBoundingBox(
                  x, y, z, x + piece.structure.size.z - 1, y + piece.structure.size.y - 1, z + piece.structure.size.x - 1
               );
               break;
            default:
               this.boundingBox = new StructureBoundingBox(
                  x, y, z, x + piece.structure.size.x - 1, y + piece.structure.size.y - 1, z + piece.structure.size.z - 1
               );
         }
      }

      public NBTStructure.Component connectedFrom(NBTStructure.JigsawConnection connection) {
         this.connectedFrom = connection;
         return this;
      }

      protected void func_143012_a(NBTTagCompound nbt) {
         nbt.setString("piece", this.piece != null ? this.piece.name : "NULL");
         nbt.setInteger("min", this.minHeight);
         nbt.setInteger("max", this.maxHeight);
         nbt.setBoolean("hasHeight", this.heightUpdated);
      }

      protected void func_143011_b(NBTTagCompound nbt) {
         this.piece = JigsawPiece.jigsawMap.get(nbt.getString("piece"));
         this.minHeight = nbt.getInteger("min");
         this.maxHeight = nbt.getInteger("max");
         this.heightUpdated = nbt.getBoolean("hasHeight");
      }

      public boolean addComponentParts(World world, Random rand, StructureBoundingBox box) {
         if (this.piece == null) {
            return false;
         } else {
            if (!this.piece.conformToTerrain && !this.heightUpdated) {
               int averageHeight = this.getAverageHeight(world, box) + this.piece.heightOffset;
               boolean isFlatWorld = world.getWorldInfo().getTerrainType() == WorldType.FLAT;
               int y = isFlatWorld ? averageHeight : MathHelper.clamp_int(averageHeight, this.minHeight, this.maxHeight);
               if (!this.piece.alignToTerrain) {
                  this.parent.offsetYHeight(y);
               } else {
                  this.offsetYHeight(y);
               }
            }

            return this.piece.structure.build(world, this.piece, this.boundingBox, box, this.coordBaseMode, this.parent.name);
         }
      }

      public void offsetYHeight(int y) {
         this.boundingBox.minY += y;
         this.boundingBox.maxY += y;
         this.heightUpdated = true;
      }

      protected int getXWithOffset(int x, int z) {
         return this.boundingBox.minX + this.piece.structure.rotateX(x, z, this.coordBaseMode);
      }

      protected int getYWithOffset(int y) {
         return this.boundingBox.minY + y;
      }

      protected int getZWithOffset(int x, int z) {
         return this.boundingBox.minZ + this.piece.structure.rotateZ(x, z, this.coordBaseMode);
      }

      private ForgeDirection rotateDir(ForgeDirection dir) {
         if (dir != ForgeDirection.UP && dir != ForgeDirection.DOWN) {
            switch (this.coordBaseMode) {
               case 1:
                  return dir.getRotation(ForgeDirection.UP);
               case 2:
                  return dir.getOpposite();
               case 3:
                  return dir.getRotation(ForgeDirection.DOWN);
               default:
                  return dir;
            }
         } else {
            return dir;
         }
      }

      private int getAverageHeight(World world, StructureBoundingBox box) {
         int total = 0;
         int iterations = 0;

         for (int z = box.minZ; z <= box.maxZ; z++) {
            for (int x = box.minX; x <= box.maxX; x++) {
               total += world.getTopSolidOrLiquidBlock(x, z);
               iterations++;
            }
         }

         return iterations == 0 ? 64 : total / iterations;
      }

      private int getNextCoordBase(NBTStructure.JigsawConnection fromConnection, NBTStructure.JigsawConnection toConnection, Random rand) {
         if (fromConnection.dir != ForgeDirection.DOWN && fromConnection.dir != ForgeDirection.UP) {
            return this.directionOffsetToCoordBase(fromConnection.dir.getOpposite(), toConnection.dir);
         } else {
            return fromConnection.isRollable ? rand.nextInt(4) : this.coordBaseMode;
         }
      }

      private int directionOffsetToCoordBase(ForgeDirection from, ForgeDirection to) {
         for (int i = 0; i < 4; i++) {
            if (from == to) {
               return (i + this.coordBaseMode) % 4;
            }

            from = from.getRotation(ForgeDirection.DOWN);
         }

         return this.coordBaseMode;
      }

      protected boolean hasIntersectionIgnoringSelf(LinkedList<StructureComponent> components, StructureBoundingBox box) {
         for (StructureComponent component : components) {
            if (component != this && component.getBoundingBox() != null && component.getBoundingBox().intersectsWith(box)) {
               return true;
            }
         }

         return false;
      }

      protected boolean isInsideIgnoringSelf(LinkedList<StructureComponent> components, int x, int y, int z) {
         for (StructureComponent component : components) {
            if (component != this && component.getBoundingBox() != null && component.getBoundingBox().isVecInside(x, y, z)) {
               return true;
            }
         }

         return false;
      }
   }

   public static class GenStructure extends MapGenStructure {
      private SpawnCondition nextSpawn;

      public void generateStructures(World world, Random rand, IChunkProvider chunkProvider, int chunkX, int chunkZ) {
         try {
            this.func_151539_a(chunkProvider, world, chunkX, chunkZ, null);
            this.generateStructuresInChunk(world, rand, chunkX, chunkZ);
         } catch (Exception var7) {
            MainRegistry.logger
               .error(
                  "NTM structure gen failed at chunk {}, {} ({}) - chunk generates without it",
                  new Object[]{chunkX, chunkZ, this.nextSpawn != null ? this.nextSpawn.name : "unknown", var7}
               );
         }
      }

      public String func_143025_a() {
         return "NBTStructures";
      }

      protected boolean canSpawnStructureAtCoords(int chunkX, int chunkZ) {
         this.nextSpawn = this.getSpawnAtCoords(chunkX, chunkZ);
         return this.nextSpawn != null;
      }

      public SpawnCondition getStructureAt(World world, int chunkX, int chunkZ) {
         this.worldObj = world;
         this.rand.setSeed(world.getSeed());
         long l = this.rand.nextLong();
         long i1 = this.rand.nextLong();
         long l1 = chunkX * l;
         long i2 = chunkZ * i1;
         this.rand.setSeed(l1 ^ i2 ^ world.getSeed());
         this.rand.nextInt();
         return this.getSpawnAtCoords(chunkX, chunkZ);
      }

      private SpawnCondition getSpawnAtCoords(int chunkX, int chunkZ) {
         if (NBTStructure.customSpawnMap.containsKey(this.worldObj.provider.dimensionId)) {
            SpawnCondition.WorldCoordinate coords = new SpawnCondition.WorldCoordinate(this.worldObj, new ChunkCoordIntPair(chunkX, chunkZ), this.rand);

            for (SpawnCondition spawn : NBTStructure.customSpawnMap.get(this.worldObj.provider.dimensionId)) {
               if ((spawn.pools != null || spawn.structure != null) && spawn.checkCoordinates.test(coords)) {
                  return spawn;
               }
            }
         }

         if (!NBTStructure.spawnMap.containsKey(this.worldObj.provider.dimensionId)) {
            return null;
         } else {
            int x = chunkX;
            int z = chunkZ;
            if (chunkX < 0) {
               x = chunkX - (StructureConfig.structureMaxChunks - 1);
            }

            if (chunkZ < 0) {
               z = chunkZ - (StructureConfig.structureMaxChunks - 1);
            }

            x /= StructureConfig.structureMaxChunks;
            z /= StructureConfig.structureMaxChunks;
            this.rand.setSeed(x * 341873128712L + z * 132897987541L + this.worldObj.getWorldInfo().getSeed() + 996996996L - this.worldObj.provider.dimensionId);
            x *= StructureConfig.structureMaxChunks;
            z *= StructureConfig.structureMaxChunks;
            x += this.rand.nextInt(StructureConfig.structureMaxChunks - StructureConfig.structureMinChunks);
            z += this.rand.nextInt(StructureConfig.structureMaxChunks - StructureConfig.structureMinChunks);
            if (chunkX == x && chunkZ == z) {
               BiomeGenBase biome = this.worldObj.getWorldChunkManager().getBiomeGenAt(chunkX * 16 + 8, chunkZ * 16 + 8);
               SpawnCondition spawnx = this.findSpawn(biome);
               if (spawnx != null && (spawnx.pools != null || spawnx.start != null || spawnx.structure != null)) {
                  return spawnx;
               }
            }

            return null;
         }
      }

      protected StructureStart getStructureStart(int chunkX, int chunkZ) {
         return (StructureStart)(this.nextSpawn.start != null
            ? this.nextSpawn.start.apply(new Tuple.Quartet<>(this.worldObj, this.rand, chunkX, chunkZ))
            : new NBTStructure.Start(this.worldObj, this.rand, this.nextSpawn, chunkX, chunkZ));
      }

      private SpawnCondition findSpawn(BiomeGenBase biome) {
         Map<Integer, NBTStructure.WeightedSpawnList> dimensionCache = NBTStructure.validBiomeCache
            .computeIfAbsent(this.worldObj.provider.dimensionId, integer -> new HashMap<>());
         NBTStructure.WeightedSpawnList filteredList;
         if (!dimensionCache.containsKey(biome.biomeID)) {
            List<SpawnCondition> spawnList = NBTStructure.spawnMap.get(this.worldObj.provider.dimensionId);
            filteredList = new NBTStructure.WeightedSpawnList();

            for (SpawnCondition spawn : spawnList) {
               if (spawn.isValid(biome)) {
                  filteredList.add(spawn);
                  filteredList.totalWeight = filteredList.totalWeight + spawn.spawnWeight;
               }
            }

            dimensionCache.put(biome.biomeID, filteredList);
         } else {
            filteredList = dimensionCache.get(biome.biomeID);
         }

         if (filteredList.totalWeight == 0) {
            return null;
         } else {
            int weight = this.rand.nextInt(filteredList.totalWeight);

            for (SpawnCondition spawnx : filteredList) {
               weight -= spawnx.spawnWeight;
               if (weight < 0) {
                  return spawnx;
               }
            }

            return null;
         }
      }
   }

   public static class JigsawConnection {
      public final ThreeInts pos;
      public final ForgeDirection dir;
      private final String poolName;
      private final String targetName;
      private final boolean isRollable;
      private final int selectionPriority;
      private final int placementPriority;

      private JigsawConnection(
         ThreeInts pos, ForgeDirection dir, String poolName, String targetName, boolean isRollable, int selectionPriority, int placementPriority
      ) {
         this.pos = pos;
         this.dir = dir;
         this.poolName = poolName;
         this.targetName = targetName;
         this.isRollable = isRollable;
         this.selectionPriority = selectionPriority;
         this.placementPriority = placementPriority;
      }
   }

   public static class Start extends StructureStart {
      public String name;

      public Start() {
      }

      public Start(World world, Random rand, SpawnCondition spawn, int chunkX, int chunkZ) {
         super(chunkX, chunkZ);
         this.name = spawn.name;
         int x = chunkX << 4;
         int z = chunkZ << 4;
         JigsawPiece startPiece = spawn.structure != null ? spawn.structure : spawn.pools.get(spawn.startPool).get(rand);
         NBTStructure.Component startComponent = new NBTStructure.Component(spawn, startPiece, rand, x, z);
         startComponent.parent = this;
         this.components.add(startComponent);
         List<NBTStructure.Component> queuedComponents = new ArrayList<>();
         if (spawn.structure == null) {
            queuedComponents.add(startComponent);
         }

         Set<JigsawPiece> requiredPieces = this.findRequiredPieces(spawn);

         while (!queuedComponents.isEmpty()) {
            queuedComponents.sort((a, b) -> b.priority - a.priority);
            int matchPriority = queuedComponents.get(0).priority;
            int max = 1;

            while (max < queuedComponents.size() && queuedComponents.get(max).priority == matchPriority) {
               max++;
            }

            int i = rand.nextInt(max);
            NBTStructure.Component fromComponent = queuedComponents.remove(i);
            if (fromComponent.piece.structure.fromConnections != null) {
               int distance = this.getDistanceTo(fromComponent.getBoundingBox());
               boolean fallbacksOnly = requiredPieces.size() == 0 && (this.components.size() >= spawn.sizeLimit || distance >= spawn.rangeLimit)
                  || this.components.size() > 1024;

               for (List<NBTStructure.JigsawConnection> unshuffledList : fromComponent.piece.structure.fromConnections) {
                  List<NBTStructure.JigsawConnection> connectionList = new ArrayList<>(unshuffledList);
                  Collections.shuffle(connectionList, rand);

                  for (NBTStructure.JigsawConnection fromConnection : connectionList) {
                     if (fromComponent.connectedFrom != fromConnection) {
                        if (fallbacksOnly) {
                           String fallback = spawn.pools.get(fromConnection.poolName).fallback;
                           if (fallback != null) {
                              NBTStructure.Component fallbackComponent = this.buildNextComponent(
                                 rand, spawn, spawn.pools.get(fallback), fromComponent, fromConnection
                              );
                              this.addComponent(fallbackComponent, fromConnection.placementPriority);
                           }
                        } else {
                           JigsawPool nextPool = spawn.getPool(fromConnection.poolName);
                           if (nextPool == null) {
                              MainRegistry.logger.warn("[Jigsaw] Jigsaw block points to invalid pool: " + fromConnection.poolName);
                           } else {
                              NBTStructure.Component nextComponent = null;

                              while (true) {
                                 if (nextPool.totalWeight > 0) {
                                    nextComponent = this.buildNextComponent(rand, spawn, nextPool, fromComponent, fromConnection);
                                    if (nextComponent == null || fromComponent.hasIntersectionIgnoringSelf(this.components, nextComponent.getBoundingBox())) {
                                       nextComponent = null;
                                       continue;
                                    }
                                 }

                                 if (nextComponent != null) {
                                    this.addComponent(nextComponent, fromConnection.placementPriority);
                                    queuedComponents.add(nextComponent);
                                    requiredPieces.remove(nextComponent.piece);
                                 } else if (nextPool.fallback != null) {
                                    BlockPos checkPos = this.getConnectionTargetPosition(fromComponent, fromConnection);
                                    if (!fromComponent.isInsideIgnoringSelf(this.components, checkPos.getX(), checkPos.getY(), checkPos.getZ())) {
                                       nextComponent = this.buildNextComponent(rand, spawn, spawn.pools.get(nextPool.fallback), fromComponent, fromConnection);
                                       this.addComponent(nextComponent, fromConnection.placementPriority);
                                    }
                                 }
                                 break;
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         if (GeneralConfig.enableDebugMode) {
            MainRegistry.logger
               .info("[Debug] Spawning NBT structure " + this.name + " with " + this.components.size() + " piece(s) at: " + chunkX * 16 + ", " + chunkZ * 16);
            String componentList = "[Debug] Components: ";

            for (Object component : this.components) {
               componentList = componentList + ((NBTStructure.Component)component).piece.structure.name + " ";
            }

            MainRegistry.logger.info(componentList);
         }

         this.updateBoundingBox();
      }

      private void addComponent(NBTStructure.Component component, int placementPriority) {
         if (component != null) {
            this.components.add(component);
            component.parent = this;
            component.priority = placementPriority;
         }
      }

      private BlockPos getConnectionTargetPosition(NBTStructure.Component component, NBTStructure.JigsawConnection connection) {
         ForgeDirection extendDir = component.rotateDir(connection.dir);
         int x = component.getXWithOffset(connection.pos.x, connection.pos.z) + extendDir.offsetX;
         int y = component.getYWithOffset(connection.pos.y) + extendDir.offsetY;
         int z = component.getZWithOffset(connection.pos.x, connection.pos.z) + extendDir.offsetZ;
         return new BlockPos(x, y, z);
      }

      private Set<JigsawPiece> findRequiredPieces(SpawnCondition spawn) {
         Set<JigsawPiece> requiredPieces = new HashSet<>();
         if (spawn.pools == null) {
            return requiredPieces;
         } else {
            for (JigsawPool pool : spawn.pools.values()) {
               for (Tuple.Pair<JigsawPiece, Integer> weight : pool.pieces) {
                  if (weight.getKey().required) {
                     requiredPieces.add(weight.getKey());
                  }
               }
            }

            return requiredPieces;
         }
      }

      private NBTStructure.Component buildNextComponent(
         Random rand, SpawnCondition spawn, JigsawPool pool, NBTStructure.Component fromComponent, NBTStructure.JigsawConnection fromConnection
      ) {
         JigsawPiece nextPiece = pool.get(rand);
         if (nextPiece == null) {
            MainRegistry.logger.warn("[Jigsaw] Pool returned null piece: " + fromConnection.poolName);
            return null;
         } else {
            if (nextPiece.instanceLimit > 0) {
               int instances = 0;

               for (Object component : this.components) {
                  if (component instanceof NBTStructure.Component && ((NBTStructure.Component)component).piece == nextPiece) {
                     if (++instances >= nextPiece.instanceLimit) {
                        return null;
                     }
                  }
               }
            }

            List<NBTStructure.JigsawConnection> connectionPool = nextPiece.structure.getConnectionPool(fromConnection.dir, fromConnection.targetName);
            if (connectionPool != null && !connectionPool.isEmpty()) {
               NBTStructure.JigsawConnection toConnection = connectionPool.get(rand.nextInt(connectionPool.size()));
               int nextCoordBase = fromComponent.getNextCoordBase(fromConnection, toConnection, rand);
               BlockPos pos = this.getConnectionTargetPosition(fromComponent, fromConnection);
               int ox = nextPiece.structure.rotateX(toConnection.pos.x, toConnection.pos.z, nextCoordBase);
               int oy = toConnection.pos.y;
               int oz = nextPiece.structure.rotateZ(toConnection.pos.x, toConnection.pos.z, nextCoordBase);
               return new NBTStructure.Component(spawn, nextPiece, rand, pos.getX() - ox, pos.getY() - oy, pos.getZ() - oz, nextCoordBase)
                  .connectedFrom(toConnection);
            } else {
               MainRegistry.logger.warn("[Jigsaw] No valid connections for: " + fromConnection.targetName + " - in piece: " + nextPiece.name);
               return null;
            }
         }
      }

      private int getDistanceTo(StructureBoundingBox box) {
         int x = box.getCenterX();
         int z = box.getCenterZ();
         return Math.max(Math.abs(x - (this.func_143019_e() << 4)), Math.abs(z - (this.func_143018_f() << 4)));
      }

      public void func_143017_b(NBTTagCompound nbt) {
         this.name = nbt.getString("name");

         for (Object o : this.components) {
            ((NBTStructure.Component)o).parent = this;
         }
      }

      public void func_143022_a(NBTTagCompound nbt) {
         nbt.setString("name", this.name);
      }

      public void offsetYHeight(int y) {
         for (Object o : this.components) {
            NBTStructure.Component component = (NBTStructure.Component)o;
            if (!component.heightUpdated && !component.piece.conformToTerrain && !component.piece.alignToTerrain) {
               component.offsetYHeight(y);
            }
         }
      }
   }

   private static class WeightedSpawnList extends ArrayList<SpawnCondition> {
      public int totalWeight = 0;

      private WeightedSpawnList() {
      }
   }
}
