package com.hbm.blocks;

import com.hbm.handler.MultiblockHandlerXR;
import com.hbm.handler.ThreeInts;
import com.hbm.interfaces.ICopiable;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.IPersistentNBT;
import com.hbm.util.Clock;
import com.hbm.util.EntityDamageUtil;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.world.gen.nbt.INBTBlockTransformable;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.opengl.GL11;

public abstract class BlockDummyable extends BlockContainer implements ICustomBlockHighlight, ICopiable, INBTBlockTransformable {
   public static final int offset = 10;
   public static final int extra = 6;
   public static int overrideTileMeta = 0;
   public static boolean safeRem = false;
   List<ThreeInts> positions = new ArrayList<>();
   public List<AxisAlignedBB> bounding = new ArrayList<>();

   public BlockDummyable(Material mat) {
      super(mat);
   }

   public static void setOverride(int i) {
      overrideTileMeta = i;
   }

   public static void resetOverride() {
      overrideTileMeta = 0;
   }

   public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
      super.onNeighborBlockChange(world, x, y, z, block);
      if (!safeRem) {
         this.destroyIfOrphan(world, x, y, z);
      }
   }

   private void destroyIfOrphan(World world, int x, int y, int z) {
      if (!world.isRemote) {
         int metadata = world.getBlockMetadata(x, y, z);
         if (metadata >= 6) {
            metadata -= 6;
         }

         ForgeDirection dir = ForgeDirection.getOrientation(metadata).getOpposite();
         Block b = world.getBlock(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ);
         if (b != this && world.checkChunksExist(x - 1, y - 1, z - 1, x + 1, y + 1, z + 1)) {
            if (this.isLegacyMonoblock(world, x, y, z)) {
               this.fixLegacyMonoblock(world, x, y, z);
            } else {
               world.setBlockToAir(x, y, z);
            }
         }
      }
   }

   protected boolean isLegacyMonoblock(World world, int x, int y, int z) {
      return false;
   }

   protected void fixLegacyMonoblock(World world, int x, int y, int z) {
      world.setBlockMetadataWithNotify(x, y, z, 10 + world.getBlockMetadata(x, y, z), 3);
   }

   public int[] findCore(IBlockAccess world, int x, int y, int z) {
      this.positions.clear();
      return this.findCoreRec(world, x, y, z);
   }

   public int[] findCoreRec(IBlockAccess world, int x, int y, int z) {
      ThreeInts pos = new ThreeInts(x, y, z);
      int metadata = world.getBlockMetadata(x, y, z);
      if (metadata >= 6) {
         metadata -= 6;
      }

      if (world.getBlock(x, y, z) == this && ForgeDirection.getOrientation(metadata) == ForgeDirection.UNKNOWN) {
         return new int[]{x, y, z};
      } else if (this.positions.contains(pos)) {
         return null;
      } else {
         ForgeDirection dir = ForgeDirection.getOrientation(metadata).getOpposite();
         Block b = world.getBlock(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ);
         if (b != this) {
            return null;
         } else {
            this.positions.add(pos);
            return this.findCoreRec(world, x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ);
         }
      }
   }

   public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack itemStack) {
      if (player instanceof EntityPlayer) {
         safeRem = true;
         world.setBlockToAir(x, y, z);
         safeRem = false;
         EntityPlayer pl = (EntityPlayer)player;
         int i = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5) & 3;
         int o = -this.getOffset();
         y += this.getHeightOffset();
         ForgeDirection dir = ForgeDirection.NORTH;
         if (i == 0) {
            dir = ForgeDirection.getOrientation(2);
         }

         if (i == 1) {
            dir = ForgeDirection.getOrientation(5);
         }

         if (i == 2) {
            dir = ForgeDirection.getOrientation(3);
         }

         if (i == 3) {
            dir = ForgeDirection.getOrientation(4);
         }

         dir = this.getDirModified(dir);
         if (this.checkRequirement(world, x, y, z, dir, o)) {
            if (!world.isRemote) {
               int meta = this.getMetaForCore(world, x + dir.offsetX * o, y + dir.offsetY * o, z + dir.offsetZ * o, (EntityPlayer)player, dir.ordinal() + 10);
               world.setBlock(x + dir.offsetX * o, y + dir.offsetY * o, z + dir.offsetZ * o, this, meta, 3);
               IPersistentNBT.restoreData(world, x + dir.offsetX * o, y + dir.offsetY * o, z + dir.offsetZ * o, itemStack);
               this.fillSpace(world, x, y, z, dir, o);
            }

            y -= this.getHeightOffset();
            world.scheduleBlockUpdate(x, y, z, this, 1);
            world.scheduleBlockUpdate(x, y, z, this, 2);
            super.onBlockPlacedBy(world, x, y, z, player, itemStack);
         } else {
            if (!pl.capabilities.isCreativeMode) {
               ItemStack stack = pl.inventory.mainInventory[pl.inventory.currentItem];
               Item item = Item.getItemFromBlock(this);
               if (stack == null) {
                  pl.inventory.mainInventory[pl.inventory.currentItem] = new ItemStack(this);
               } else if (stack.getItem() == item && stack.stackSize != stack.getMaxStackSize()) {
                  pl.getHeldItem().stackSize++;
               } else {
                  pl.inventory.addItemStackToInventory(new ItemStack(this));
               }
            }
         }
      }
   }

   protected int getMetaForCore(World world, int x, int y, int z, EntityPlayer player, int original) {
      return original;
   }

   protected ForgeDirection getDirModified(ForgeDirection dir) {
      return dir;
   }

   protected boolean checkRequirement(World world, int x, int y, int z, ForgeDirection dir, int o) {
      return MultiblockHandlerXR.checkSpace(world, x + dir.offsetX * o, y + dir.offsetY * o, z + dir.offsetZ * o, this.getDimensions(), x, y, z, dir);
   }

   protected void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      MultiblockHandlerXR.fillSpace(world, x + dir.offsetX * o, y + dir.offsetY * o, z + dir.offsetZ * o, this.getDimensions(), this, dir);
   }

   public void makeExtra(World world, int x, int y, int z) {
      if (world.getBlock(x, y, z) == this) {
         int meta = world.getBlockMetadata(x, y, z);
         if (meta <= 5) {
            safeRem = true;
            world.setBlock(x, y, z, this, meta + 6, 3);
            safeRem = false;
         }
      }
   }

   public void removeExtra(World world, int x, int y, int z) {
      if (world.getBlock(x, y, z) == this) {
         int meta = world.getBlockMetadata(x, y, z);
         if (meta > 5 && meta < 12) {
            safeRem = true;
            world.setBlock(x, y, z, this, meta - 6, 3);
            safeRem = false;
         }
      }
   }

   public boolean hasExtra(int meta) {
      return meta > 5 && meta < 12;
   }

   public void breakBlock(World world, int x, int y, int z, Block b, int i) {
      if (i < 12 && !safeRem) {
         if (i >= 6) {
            i -= 6;
         }

         ForgeDirection d = ForgeDirection.getOrientation(i);
         if (world.getBlock(x - d.offsetX, y - d.offsetY, z - d.offsetZ) == this) {
            world.setBlockToAir(x - d.offsetX, y - d.offsetY, z - d.offsetZ);
         }
      }

      TileEntity te = world.getTileEntity(x, y, z);
      if (te instanceof ISidedInventory) {
         ISidedInventory sidedinv = (ISidedInventory)te;
         if (sidedinv != null) {
            for (int i1 = 0; i1 < sidedinv.getSizeInventory(); i1++) {
               ItemStack itemstack = sidedinv.getStackInSlot(i1);
               if (itemstack != null) {
                  float f = world.rand.nextFloat() * 0.8F + 0.1F;
                  float f1 = world.rand.nextFloat() * 0.8F + 0.1F;
                  float f2 = world.rand.nextFloat() * 0.8F + 0.1F;

                  while (itemstack.stackSize > 0) {
                     int j1 = world.rand.nextInt(21) + 10;
                     if (j1 > itemstack.stackSize) {
                        j1 = itemstack.stackSize;
                     }

                     itemstack.stackSize -= j1;
                     EntityItem entityitem = new EntityItem(world, x + f, y + f1, z + f2, new ItemStack(itemstack.getItem(), j1, itemstack.getItemDamage()));
                     if (itemstack.hasTagCompound()) {
                        entityitem.getEntityItem().setTagCompound((NBTTagCompound)itemstack.getTagCompound().copy());
                     }

                     float f3 = 0.05F;
                     entityitem.motionX = (float)world.rand.nextGaussian() * f3;
                     entityitem.motionY = (float)world.rand.nextGaussian() * f3 + 0.2F;
                     entityitem.motionZ = (float)world.rand.nextGaussian() * f3;
                     world.spawnEntityInWorld(entityitem);
                  }
               }
            }

            world.func_147453_f(x, y, z, b);
         }
      }

      super.breakBlock(world, x, y, z, b, i);
   }

   public int getRenderType() {
      return -1;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public abstract int[] getDimensions();

   public abstract int getOffset();

   public int getHeightOffset() {
      return 0;
   }

   protected boolean standardOpenBehavior(World world, int x, int y, int z, EntityPlayer player, int id) {
      if (world.isRemote) {
         return true;
      } else if (!player.isSneaking()) {
         int[] pos = this.findCore(world, x, y, z);
         if (pos == null) {
            return false;
         } else {
            FMLNetworkHandler.openGui(player, MainRegistry.instance, id, world, pos[0], pos[1], pos[2]);
            return true;
         }
      } else {
         return true;
      }
   }

   public void onBlockHarvested(World world, int x, int y, int z, int meta, EntityPlayer player) {
      if (!player.capabilities.isCreativeMode) {
         this.harvesters.set(player);
         this.dropBlockAsItem(world, x, y, z, meta, 0);
         this.harvesters.set(null);
      }
   }

   public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
      player.addStat(StatList.mineBlockStatArray[getIdFromBlock(this)], 1);
      player.addExhaustion(0.025F);
   }

   public boolean useDetailedHitbox() {
      return !this.bounding.isEmpty();
   }

   public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB entityBounding, List list, Entity entity) {
      if (!this.useDetailedHitbox()) {
         super.addCollisionBoxesToList(world, x, y, z, entityBounding, list, entity);
      } else {
         int[] pos = this.findCore(world, x, y, z);
         if (pos != null) {
            x = pos[0];
            y = pos[1];
            z = pos[2];
            ForgeDirection rot = ForgeDirection.getOrientation(world.getBlockMetadata(x, y, z) - 10).getRotation(ForgeDirection.UP);

            for (AxisAlignedBB aabb : this.bounding) {
               AxisAlignedBB boxlet = getAABBRotationOffset(aabb, x + 0.5, y, z + 0.5, rot);
               if (entityBounding.intersectsWith(boxlet)) {
                  list.add(boxlet);
               }
            }
         }
      }
   }

   public static AxisAlignedBB getAABBRotationOffset(AxisAlignedBB aabb, double x, double y, double z, ForgeDirection dir) {
      AxisAlignedBB newBox = null;
      if (dir == ForgeDirection.NORTH) {
         newBox = AxisAlignedBB.getBoundingBox(aabb.minX, aabb.minY, aabb.minZ, aabb.maxX, aabb.maxY, aabb.maxZ);
      }

      if (dir == ForgeDirection.EAST) {
         newBox = AxisAlignedBB.getBoundingBox(-aabb.maxZ, aabb.minY, aabb.minX, -aabb.minZ, aabb.maxY, aabb.maxX);
      }

      if (dir == ForgeDirection.SOUTH) {
         newBox = AxisAlignedBB.getBoundingBox(-aabb.maxX, aabb.minY, -aabb.maxZ, -aabb.minX, aabb.maxY, -aabb.minZ);
      }

      if (dir == ForgeDirection.WEST) {
         newBox = AxisAlignedBB.getBoundingBox(aabb.minZ, aabb.minY, -aabb.maxX, aabb.maxZ, aabb.maxY, -aabb.minX);
      }

      if (newBox != null) {
         newBox.offset(x, y, z);
         return newBox;
      } else {
         return AxisAlignedBB.getBoundingBox(aabb.minX, aabb.minY, aabb.minZ, aabb.maxX, aabb.maxY, aabb.maxZ).offset(x + 0.5, y + 0.5, z + 0.5);
      }
   }

   public MovingObjectPosition collisionRayTrace(World world, int x, int y, int z, Vec3 startVec, Vec3 endVec) {
      if (!this.useDetailedHitbox()) {
         return super.collisionRayTrace(world, x, y, z, startVec, endVec);
      } else {
         int[] pos = this.findCore(world, x, y, z);
         if (pos == null) {
            return super.collisionRayTrace(world, x, y, z, startVec, endVec);
         } else {
            ForgeDirection rot = ForgeDirection.getOrientation(world.getBlockMetadata(pos[0], pos[1], pos[2]) - 10).getRotation(ForgeDirection.UP);

            for (AxisAlignedBB aabb : this.bounding) {
               AxisAlignedBB boxlet = getAABBRotationOffset(aabb, pos[0] + 0.5, pos[1], pos[2] + 0.5, rot);
               MovingObjectPosition intercept = boxlet.calculateIntercept(startVec, endVec);
               if (intercept != null) {
                  return new MovingObjectPosition(x, y, z, intercept.sideHit, intercept.hitVec);
               }
            }

            return null;
         }
      }
   }

   public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
      if (!this.useDetailedHitbox()) {
         super.setBlockBoundsBasedOnState(world, x, y, z);
      } else {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.999F, 1.0F);
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public boolean shouldDrawHighlight(World world, int x, int y, int z) {
      return !this.bounding.isEmpty();
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void drawHighlight(DrawBlockHighlightEvent event, World world, int x, int y, int z) {
      int[] pos = this.findCore(world, x, y, z);
      if (pos != null) {
         x = pos[0];
         y = pos[1];
         z = pos[2];
         EntityPlayer player = event.player;
         float interp = event.partialTicks;
         double dX = player.lastTickPosX + (player.posX - player.lastTickPosX) * interp;
         double dY = player.lastTickPosY + (player.posY - player.lastTickPosY) * interp;
         double dZ = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * interp;
         float exp = 0.002F;
         ForgeDirection rot = ForgeDirection.getOrientation(world.getBlockMetadata(x, y, z) - 10).getRotation(ForgeDirection.UP);
         ICustomBlockHighlight.setup();

         for (AxisAlignedBB aabb : this.bounding) {
            RenderGlobal.drawOutlinedBoundingBox(
               getAABBRotationOffset(aabb.expand(exp, exp, exp), 0.0, 0.0, 0.0, rot).getOffsetBoundingBox(x - dX + 0.5, y - dY, z - dZ + 0.5), -1
            );
         }

         ICustomBlockHighlight.cleanup();
      }
   }

   @Override
   public NBTTagCompound getSettings(World world, int x, int y, int z) {
      int[] pos = this.findCore(world, x, y, z);
      TileEntity tile = world.getTileEntity(pos[0], pos[1], pos[2]);
      return tile instanceof ICopiable ? ((ICopiable)tile).getSettings(world, pos[0], pos[1], pos[2]) : null;
   }

   @Override
   public void pasteSettings(NBTTagCompound nbt, int index, World world, EntityPlayer player, int x, int y, int z) {
      int[] pos = this.findCore(world, x, y, z);
      if (pos != null) {
         TileEntity tile = world.getTileEntity(pos[0], pos[1], pos[2]);
         if (tile instanceof ICopiable) {
            ((ICopiable)tile).pasteSettings(nbt, index, world, player, pos[0], pos[1], pos[2]);
         }
      }
   }

   @Override
   public String[] infoForDisplay(World world, int x, int y, int z) {
      int[] pos = this.findCore(world, x, y, z);
      TileEntity tile = world.getTileEntity(pos[0], pos[1], pos[2]);
      return tile instanceof ICopiable ? ((ICopiable)tile).infoForDisplay(world, x, y, z) : null;
   }

   @Override
   public int transformMeta(int meta, int coordBaseMode) {
      boolean isOffset = meta >= 12;
      boolean isExtra = !isOffset && meta >= 6;
      if (isOffset) {
         meta -= 10;
      } else if (isExtra) {
         meta -= 6;
      }

      meta = INBTBlockTransformable.transformMetaDeco(meta, coordBaseMode);
      if (isOffset) {
         meta += 10;
      } else if (isExtra) {
         meta += 6;
      }

      return meta;
   }

   public int[][] getAllDimensions() {
      return new int[][]{this.getDimensions()};
   }

   public double[][] getAABBExtras() {
      return new double[0][0];
   }

   public int[][] getAllPorts(ForgeDirection dir) {
      return new int[0][0];
   }

   public int[][] rotatePorts(int[][] ports, ForgeDirection facing) {
      ForgeDirection rot = facing.getRotation(ForgeDirection.UP);
      int[][] result = new int[ports.length][4];

      for (int i = 0; i < ports.length; i++) {
         int nx = ports[i][0];
         int ny = ports[i][1];
         int nz = ports[i][2];
         ForgeDirection face = ForgeDirection.getOrientation(ports[i][3]);
         result[i][0] = nx * rot.offsetX + nz * facing.offsetX;
         result[i][1] = ny;
         result[i][2] = nx * rot.offsetZ + nz * facing.offsetZ;
         int fx = face.offsetX * rot.offsetX + face.offsetZ * facing.offsetX;
         int fz = face.offsetX * rot.offsetZ + face.offsetZ * facing.offsetZ;
         int fy = face.offsetY;
         ForgeDirection rotatedFace = ForgeDirection.UNKNOWN;

         for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            if (dir.offsetX == fx && dir.offsetY == fy && dir.offsetZ == fz) {
               rotatedFace = dir;
               break;
            }
         }

         result[i][3] = rotatedFace.ordinal();
      }

      for (int[] port : result) {
         port[0] += facing.offsetX * -this.getOffset();
         port[2] += facing.offsetZ * -this.getOffset();
      }

      return result;
   }

   @SideOnly(Side.CLIENT)
   public void drawPlacementHighlight(EntityPlayer player, float interp) {
      MovingObjectPosition mop = EntityDamageUtil.getMouseOver(player, 5.0);
      if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK) {
         double dX = player.lastTickPosX + (player.posX - player.lastTickPosX) * interp;
         double dY = player.lastTickPosY + (player.posY - player.lastTickPosY) * interp;
         double dZ = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * interp;
         int i = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5) & 3;
         int o = -this.getOffset();
         int pY = mop.blockY + this.getHeightOffset();
         ForgeDirection facing = ForgeDirection.NORTH;
         if (i == 0) {
            facing = ForgeDirection.getOrientation(2);
         }

         if (i == 1) {
            facing = ForgeDirection.getOrientation(5);
         }

         if (i == 2) {
            facing = ForgeDirection.getOrientation(3);
         }

         if (i == 3) {
            facing = ForgeDirection.getOrientation(4);
         }

         ForgeDirection sideHit = ForgeDirection.getOrientation(mop.sideHit);
         facing = this.getDirModified(facing);
         double originX = mop.blockX + facing.offsetX * o + sideHit.offsetX;
         double originY = pY + sideHit.offsetY;
         double originZ = mop.blockZ + facing.offsetZ * o + sideHit.offsetZ;
         boolean canPlace = this.checkRequirement(player.worldObj, mop.blockX + sideHit.offsetX, pY + sideHit.offsetY, mop.blockZ + sideHit.offsetZ, facing, o);
         Tessellator tess = Tessellator.instance;
         GL11.glPushMatrix();
         GL11.glDisable(2896);
         GL11.glDisable(3553);
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
         GL11.glLineWidth(2.0F);
         GL11.glDepthMask(false);
         tess.startDrawing(1);
         tess.setBrightness(240);
         double timer = Clock.get_ms() % 3141.592653589793 / 250.0;
         double sine = Math.sin(timer);
         int color = (int)(255.0 * (sine * 0.25 + 0.75));
         if (canPlace) {
            tess.setColorRGBA(0, color, 0, 255);
         } else {
            tess.setColorRGBA(color, 0, 0, 255);
         }

         List<BlockPos> blocks = new ArrayList<>();
         Set<BlockPos> set = new HashSet<>();

         for (int[] dims : this.getAllDimensions()) {
            int offBkwd = dims.length > 6 ? dims[6] : 0;
            int offUp = dims.length > 7 ? dims[7] : 0;
            int offLeft = dims.length > 8 ? dims[8] : 0;
            int worldOffY = offUp;
            int worldOffX = facing.offsetX * offBkwd + facing.getRotation(ForgeDirection.UP).offsetX * offLeft;
            int worldOffZ = facing.offsetZ * offBkwd + facing.getRotation(ForgeDirection.UP).offsetZ * offLeft;
            int[] rot = MultiblockHandlerXR.rotate(dims, facing);

            for (int bx = -rot[4] + worldOffX; bx <= rot[5] + worldOffX; bx++) {
               for (int by = -rot[1] + worldOffY; by <= rot[0] + worldOffY; by++) {
                  for (int bz = -rot[2] + worldOffZ; bz <= rot[3] + worldOffZ; bz++) {
                     BlockPos bp = new BlockPos(
                        MathHelper.floor_double(originX) + bx, MathHelper.floor_double(originY) + by, MathHelper.floor_double(originZ) + bz
                     );
                     blocks.add(bp);
                     set.add(bp);
                  }
               }
            }
         }

         for (BlockPos pos : blocks) {
            boolean px = set.contains(pos.add(1, 0, 0));
            boolean nx = set.contains(pos.add(-1, 0, 0));
            boolean ppy = set.contains(pos.add(0, 1, 0));
            boolean ny = set.contains(pos.add(0, -1, 0));
            boolean ppz = set.contains(pos.add(0, 0, 1));
            boolean nz = set.contains(pos.add(0, 0, -1));
            double minX = pos.getX() - dX;
            double maxX = pos.getX() + 1 - dX;
            double minY = pos.getY() - dY;
            double maxY = pos.getY() + 1 - dY;
            double minZ = pos.getZ() - dZ;
            double maxZ = pos.getZ() + 1 - dZ;
            if (!ppy) {
               if (!nx) {
                  tess.addVertex(minX, maxY, minZ);
                  tess.addVertex(minX, maxY, maxZ);
               }

               if (!ppz) {
                  tess.addVertex(minX, maxY, maxZ);
                  tess.addVertex(maxX, maxY, maxZ);
               }

               if (!px) {
                  tess.addVertex(maxX, maxY, maxZ);
                  tess.addVertex(maxX, maxY, minZ);
               }

               if (!nz) {
                  tess.addVertex(maxX, maxY, minZ);
                  tess.addVertex(minX, maxY, minZ);
               }
            }

            if (!ny) {
               if (!nx) {
                  tess.addVertex(minX, minY, minZ);
                  tess.addVertex(minX, minY, maxZ);
               }

               if (!ppz) {
                  tess.addVertex(minX, minY, maxZ);
                  tess.addVertex(maxX, minY, maxZ);
               }

               if (!px) {
                  tess.addVertex(maxX, minY, maxZ);
                  tess.addVertex(maxX, minY, minZ);
               }

               if (!nz) {
                  tess.addVertex(maxX, minY, minZ);
                  tess.addVertex(minX, minY, minZ);
               }
            }

            if (!nz) {
               if (!nx) {
                  tess.addVertex(minX, minY, minZ);
                  tess.addVertex(minX, maxY, minZ);
               }

               if (!ppy) {
                  tess.addVertex(minX, maxY, minZ);
                  tess.addVertex(maxX, maxY, minZ);
               }

               if (!px) {
                  tess.addVertex(maxX, maxY, minZ);
                  tess.addVertex(maxX, minY, minZ);
               }

               if (!ny) {
                  tess.addVertex(maxX, minY, minZ);
                  tess.addVertex(minX, minY, minZ);
               }
            }

            if (!ppz) {
               if (!nx) {
                  tess.addVertex(minX, minY, maxZ);
                  tess.addVertex(minX, maxY, maxZ);
               }

               if (!ppy) {
                  tess.addVertex(minX, maxY, maxZ);
                  tess.addVertex(maxX, maxY, maxZ);
               }

               if (!px) {
                  tess.addVertex(maxX, maxY, maxZ);
                  tess.addVertex(maxX, minY, maxZ);
               }

               if (!ny) {
                  tess.addVertex(maxX, minY, maxZ);
                  tess.addVertex(minX, minY, maxZ);
               }
            }

            if (!nx) {
               if (!nz) {
                  tess.addVertex(minX, minY, minZ);
                  tess.addVertex(minX, maxY, minZ);
               }

               if (!ppy) {
                  tess.addVertex(minX, maxY, minZ);
                  tess.addVertex(minX, maxY, maxZ);
               }

               if (!ppz) {
                  tess.addVertex(minX, maxY, maxZ);
                  tess.addVertex(minX, minY, maxZ);
               }

               if (!ny) {
                  tess.addVertex(minX, minY, maxZ);
                  tess.addVertex(minX, minY, minZ);
               }
            }

            if (!px) {
               if (!nz) {
                  tess.addVertex(maxX, minY, minZ);
                  tess.addVertex(maxX, maxY, minZ);
               }

               if (!ppy) {
                  tess.addVertex(maxX, maxY, minZ);
                  tess.addVertex(maxX, maxY, maxZ);
               }

               if (!ppz) {
                  tess.addVertex(maxX, maxY, maxZ);
                  tess.addVertex(maxX, minY, maxZ);
               }

               if (!ny) {
                  tess.addVertex(maxX, minY, maxZ);
                  tess.addVertex(maxX, minY, minZ);
               }
            }
         }

         for (double[] extra : this.getAABBExtras()) {
            if (extra.length > 6) {
               if (extra[6] == 1.0) {
                  tess.setColorRGBA(255, 165, 0, 255);
               } else {
                  tess.setColorOpaque_I((int)Math.round(extra[6]));
               }
            } else {
               tess.setColorRGBA(0, 0, color, 255);
            }

            ForgeDirection rot = facing.getRotation(ForgeDirection.UP);
            double cX = MathHelper.floor_double(originX) - dX + 0.5;
            double cY = MathHelper.floor_double(originY) - dY;
            double cZ = MathHelper.floor_double(originZ) - dZ + 0.5;
            double upr = extra[0];
            double lwr = extra[1];
            double fwd = extra[2];
            double bwd = extra[3];
            double lft = extra[4];
            double rgt = extra[5];
            double x0 = cX + fwd * facing.offsetX + lft * rot.offsetX;
            double x1 = cX + bwd * facing.offsetX + rgt * rot.offsetX;
            double y0 = cY + lwr;
            double y1 = cY + upr;
            double z0 = cZ + fwd * facing.offsetZ + lft * rot.offsetZ;
            double z1 = cZ + bwd * facing.offsetZ + rgt * rot.offsetZ;
            tess.addVertex(x0, y0, z0);
            tess.addVertex(x0, y0, z1);
            tess.addVertex(x1, y0, z0);
            tess.addVertex(x1, y0, z1);
            tess.addVertex(x0, y0, z0);
            tess.addVertex(x1, y0, z0);
            tess.addVertex(x0, y0, z1);
            tess.addVertex(x1, y0, z1);
            tess.addVertex(x0, y1, z0);
            tess.addVertex(x0, y1, z1);
            tess.addVertex(x1, y1, z0);
            tess.addVertex(x1, y1, z1);
            tess.addVertex(x0, y1, z0);
            tess.addVertex(x1, y1, z0);
            tess.addVertex(x0, y1, z1);
            tess.addVertex(x1, y1, z1);
            tess.addVertex(x0, y0, z0);
            tess.addVertex(x0, y1, z0);
            tess.addVertex(x1, y0, z0);
            tess.addVertex(x1, y1, z0);
            tess.addVertex(x0, y0, z1);
            tess.addVertex(x0, y1, z1);
            tess.addVertex(x1, y0, z1);
            tess.addVertex(x1, y1, z1);
         }

         tess.setColorRGBA(color, color, 0, 255);

         for (int[] port : this.getAllPorts(facing)) {
            double jX = MathHelper.floor_double(originX) + port[0] - dX - facing.offsetX * o;
            double jY = MathHelper.floor_double(originY) + port[1] - dY;
            double jZ = MathHelper.floor_double(originZ) + port[2] - dZ - facing.offsetZ * o;
            double s = 0.3;
            ForgeDirection dir = ForgeDirection.getOrientation(port[3]);
            if (dir == ForgeDirection.UP || dir == ForgeDirection.DOWN) {
               double fy = jY + (dir.offsetY > 0 ? 1 : 0);
               tess.addVertex(jX + 0.5 - s, fy, jZ + 0.5 - s);
               tess.addVertex(jX + 0.5 + s, fy, jZ + 0.5 - s);
               tess.addVertex(jX + 0.5 + s, fy, jZ + 0.5 - s);
               tess.addVertex(jX + 0.5 + s, fy, jZ + 0.5 + s);
               tess.addVertex(jX + 0.5 + s, fy, jZ + 0.5 + s);
               tess.addVertex(jX + 0.5 - s, fy, jZ + 0.5 + s);
               tess.addVertex(jX + 0.5 - s, fy, jZ + 0.5 + s);
               tess.addVertex(jX + 0.5 - s, fy, jZ + 0.5 - s);
            } else if (dir != ForgeDirection.EAST && dir != ForgeDirection.WEST) {
               double fz = jZ + (dir.offsetZ > 0 ? 1 : 0);
               tess.addVertex(jX + 0.5 - s, jY + 0.5 - s, fz);
               tess.addVertex(jX + 0.5 + s, jY + 0.5 - s, fz);
               tess.addVertex(jX + 0.5 + s, jY + 0.5 - s, fz);
               tess.addVertex(jX + 0.5 + s, jY + 0.5 + s, fz);
               tess.addVertex(jX + 0.5 + s, jY + 0.5 + s, fz);
               tess.addVertex(jX + 0.5 - s, jY + 0.5 + s, fz);
               tess.addVertex(jX + 0.5 - s, jY + 0.5 + s, fz);
               tess.addVertex(jX + 0.5 - s, jY + 0.5 - s, fz);
            } else {
               double fx = jX + (dir.offsetX > 0 ? 1 : 0);
               tess.addVertex(fx, jY + 0.5 - s, jZ + 0.5 - s);
               tess.addVertex(fx, jY + 0.5 + s, jZ + 0.5 - s);
               tess.addVertex(fx, jY + 0.5 + s, jZ + 0.5 - s);
               tess.addVertex(fx, jY + 0.5 + s, jZ + 0.5 + s);
               tess.addVertex(fx, jY + 0.5 + s, jZ + 0.5 + s);
               tess.addVertex(fx, jY + 0.5 - s, jZ + 0.5 + s);
               tess.addVertex(fx, jY + 0.5 - s, jZ + 0.5 + s);
               tess.addVertex(fx, jY + 0.5 - s, jZ + 0.5 - s);
            }
         }

         tess.draw();
         tess.setTranslation(0.0, 0.0, 0.0);
         GL11.glDepthMask(true);
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, OpenGlHelper.lastBrightnessX, OpenGlHelper.lastBrightnessY);
         GL11.glEnable(3553);
         GL11.glDisable(2896);
         GL11.glPopMatrix();
      }
   }
}
