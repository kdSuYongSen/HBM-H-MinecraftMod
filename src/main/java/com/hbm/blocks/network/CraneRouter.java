package com.hbm.blocks.network;

import api.hbm.conveyor.IConveyorBelt;
import api.hbm.conveyor.IConveyorItem;
import api.hbm.conveyor.IConveyorPackage;
import api.hbm.conveyor.IEnterableBlock;
import com.hbm.blocks.IBlockMultiPass;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.entity.item.EntityMovingItem;
import com.hbm.entity.item.EntityMovingPackage;
import com.hbm.items.tool.ItemConveyorWand;
import com.hbm.main.MainRegistry;
import com.hbm.module.ModulePatternMatcher;
import com.hbm.render.block.RenderBlockMultipass;
import com.hbm.tileentity.network.TileEntityCraneRouter;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class CraneRouter extends BlockContainer implements IBlockMultiPass, IEnterableBlock, ITooltipProvider {
   @SideOnly(Side.CLIENT)
   protected IIcon iconOverlay;

   public CraneRouter() {
      super(Material.iron);
      this.setBlockTextureName("hbm:crane_in");
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return new TileEntityCraneRouter();
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister iconRegister) {
      super.registerBlockIcons(iconRegister);
      this.iconOverlay = iconRegister.registerIcon("hbm:crane_router_overlay");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      return RenderBlockMultipass.currentPass == 0 ? this.blockIcon : this.iconOverlay;
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (player.getHeldItem() != null && player.getHeldItem().getItem() instanceof ItemConveyorWand) {
         return false;
      } else if (world.isRemote) {
         return true;
      } else if (!player.isSneaking()) {
         FMLNetworkHandler.openGui(player, MainRegistry.instance, 0, world, x, y, z);
         return true;
      } else {
         return false;
      }
   }

   @SideOnly(Side.CLIENT)
   public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
      if (RenderBlockMultipass.currentPass == 0) {
         return 16777215;
      } else {
         switch (RenderBlockMultipass.currentPass - 1) {
            case 0:
               return 16711680;
            case 1:
               return 16744448;
            case 2:
               return 16776960;
            case 3:
               return 65280;
            case 4:
               return 33023;
            case 5:
               return 8388863;
            default:
               return 16777215;
         }
      }
   }

   public int getRenderType() {
      return IBlockMultiPass.getRenderType();
   }

   @SideOnly(Side.CLIENT)
   public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
      return RenderBlockMultipass.currentPass == 0 ? true : side == RenderBlockMultipass.currentPass - 1;
   }

   @Override
   public int getPasses() {
      return 7;
   }

   @Override
   public boolean canItemEnter(World world, int x, int y, int z, ForgeDirection dir, IConveyorItem entity) {
      return true;
   }

   @Override
   public boolean canPackageEnter(World world, int x, int y, int z, ForgeDirection dir, IConveyorPackage entity) {
      return true;
   }

   @Override
   public void onItemEnter(World world, int x, int y, int z, ForgeDirection dir, IConveyorItem entity) {
      List<ItemStack>[] sort = sort(world, x, y, z, entity.getItemStack());

      for (int i = 0; i < 7; i++) {
         ForgeDirection d = ForgeDirection.getOrientation(i);
         List<ItemStack> list = sort[i];
         if (d == ForgeDirection.UNKNOWN) {
            for (ItemStack stack : list) {
               world.spawnEntityInWorld(new EntityItem(world, x + 0.5, y + 0.5, z + 0.5, stack));
            }
         } else {
            for (ItemStack stack : list) {
               this.sendOnRoute(world, x, y, z, stack, d);
            }
         }
      }
   }

   protected void sendOnRoute(World world, int x, int y, int z, ItemStack item, ForgeDirection dir) {
      IConveyorBelt belt = null;
      Block block = world.getBlock(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ);
      if (block instanceof IConveyorBelt) {
         belt = (IConveyorBelt)block;
      }

      if (belt != null) {
         EntityMovingItem moving = new EntityMovingItem(world);
         Vec3 pos = Vec3.createVectorHelper(x + 0.5 + dir.offsetX * 0.55, y + 0.5 + dir.offsetY * 0.55, z + 0.5 + dir.offsetZ * 0.55);
         Vec3 snap = belt.getClosestSnappingPosition(world, x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ, pos);
         moving.setPosition(snap.xCoord, snap.yCoord, snap.zCoord);
         moving.setItemStack(item);
         world.spawnEntityInWorld(moving);
      } else {
         world.spawnEntityInWorld(new EntityItem(world, x + 0.5 + dir.offsetX * 0.55, y + 0.5 + dir.offsetY * 0.55, z + 0.5 + dir.offsetZ * 0.55, item));
      }
   }

   @Override
   public void onPackageEnter(World world, int x, int y, int z, ForgeDirection dir, IConveyorPackage entity) {
      List<ItemStack>[] sort = sort(world, x, y, z, entity.getItemStacks());

      for (int i = 0; i < 7; i++) {
         ForgeDirection d = ForgeDirection.getOrientation(i);
         List<ItemStack> list = sort[i];
         if (!list.isEmpty()) {
            if (d == ForgeDirection.UNKNOWN) {
               for (ItemStack stack : list) {
                  world.spawnEntityInWorld(new EntityItem(world, x + 0.5, y + 0.5, z + 0.5, stack));
               }
            } else {
               IConveyorBelt belt = null;
               Block block = world.getBlock(x + d.offsetX, y + d.offsetY, z + d.offsetZ);
               if (block instanceof IConveyorBelt) {
                  belt = (IConveyorBelt)block;
               }

               if (belt != null) {
                  EntityMovingPackage moving = new EntityMovingPackage(world);
                  Vec3 pos = Vec3.createVectorHelper(x + 0.5 + d.offsetX * 0.55, y + 0.5 + d.offsetY * 0.55, z + 0.5 + d.offsetZ * 0.55);
                  Vec3 snap = belt.getClosestSnappingPosition(world, x + d.offsetX, y + d.offsetY, z + d.offsetZ, pos);
                  moving.setPosition(snap.xCoord, snap.yCoord, snap.zCoord);
                  moving.setItemStacks(list.toArray(new ItemStack[0]));
                  world.spawnEntityInWorld(moving);
               } else {
                  for (ItemStack stack : list) {
                     world.spawnEntityInWorld(new EntityItem(world, x + 0.5 + d.offsetX * 0.55, y + 0.5 + d.offsetY * 0.55, z + 0.5 + d.offsetZ * 0.55, stack));
                  }
               }
            }
         }
      }
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      this.addStandardInfo(stack, player, list, ext);
   }

   public static List<ItemStack>[] sort(World world, int x, int y, int z, ItemStack... stacks) {
      TileEntityCraneRouter router = (TileEntityCraneRouter)world.getTileEntity(x, y, z);
      List<ItemStack>[] output = new List[7];

      for (int i = 0; i < 7; i++) {
         output[i] = new ArrayList<>();
      }

      for (ItemStack stack : stacks) {
         if (stack != null) {
            ForgeDirection dir = getOutputDir(router, stack.copy());
            output[dir.ordinal()].add(stack);
         }
      }

      return output;
   }

   public static ForgeDirection getOutputDir(TileEntityCraneRouter router, ItemStack stack) {
      List<ForgeDirection> validDirs = new ArrayList<>();

      for (int side = 0; side < 6; side++) {
         ModulePatternMatcher matcher = router.patterns[side];
         int mode = router.modes[side];
         if (mode != 0 && mode != 3) {
            boolean matchesFilter = false;

            for (int slot = 0; slot < 5; slot++) {
               ItemStack filter = router.slots[side * 5 + slot];
               if (filter != null && matcher.isValidForFilter(filter, slot, stack)) {
                  matchesFilter = true;
                  break;
               }
            }

            if (mode == 1 && matchesFilter || mode == 2 && !matchesFilter) {
               validDirs.add(ForgeDirection.getOrientation(side));
            }
         }
      }

      if (validDirs.isEmpty()) {
         for (int sidex = 0; sidex < 6; sidex++) {
            if (router.modes[sidex] == 3) {
               validDirs.add(ForgeDirection.getOrientation(sidex));
            }
         }
      }

      if (validDirs.isEmpty()) {
         return ForgeDirection.UNKNOWN;
      } else {
         int i = router.getWorldObj().rand.nextInt(validDirs.size());
         return validDirs.get(i);
      }
   }
}
