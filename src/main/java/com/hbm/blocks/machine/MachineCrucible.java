package com.hbm.blocks.machine;

import api.hbm.block.ICrucibleAcceptor;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ICustomBlockHighlight;
import com.hbm.blocks.ITooltipProvider;
import com.hbm.inventory.material.Mats;
import com.hbm.items.machine.ItemScraps;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityCrucible;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemTool;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.common.util.ForgeDirection;

public class MachineCrucible extends BlockDummyable implements ICrucibleAcceptor, ITooltipProvider {
   public MachineCrucible() {
      super(Material.rock);
      this.bounding.add(AxisAlignedBB.getBoundingBox(-1.5, 0.0, -1.5, 1.5, 0.5, 1.5));
      this.bounding.add(AxisAlignedBB.getBoundingBox(-1.25, 0.5, -1.25, 1.25, 1.5, -1.0));
      this.bounding.add(AxisAlignedBB.getBoundingBox(-1.25, 0.5, -1.25, -1.0, 1.5, 1.25));
      this.bounding.add(AxisAlignedBB.getBoundingBox(-1.25, 0.5, 1.0, 1.25, 1.5, 1.25));
      this.bounding.add(AxisAlignedBB.getBoundingBox(1.0, 0.5, -1.25, 1.25, 1.5, 1.25));
      this.maxY = 0.999;
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      return (TileEntity)(meta >= 12 ? new TileEntityCrucible() : new TileEntityProxyCombo().inventory());
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (world.isRemote) {
         return true;
      } else if (!player.isSneaking()) {
         int[] pos = this.findCore(world, x, y, z);
         if (pos == null) {
            return false;
         } else {
            if (player.getHeldItem() != null
               && player.getHeldItem().getItem() instanceof ItemTool
               && ((ItemTool)player.getHeldItem().getItem()).getToolClasses(player.getHeldItem()).contains("shovel")) {
               TileEntityCrucible crucible = (TileEntityCrucible)world.getTileEntity(pos[0], pos[1], pos[2]);
               List<Mats.MaterialStack> stacks = new ArrayList<>();
               stacks.addAll(crucible.recipeStack);
               stacks.addAll(crucible.wasteStack);

               for (Mats.MaterialStack stack : stacks) {
                  ItemStack scrap = ItemScraps.create(new Mats.MaterialStack(stack.material, stack.amount));
                  if (!player.inventory.addItemStackToInventory(scrap)) {
                     EntityItem item = new EntityItem(world, x + hitX, y + hitY, z + hitZ, scrap);
                     world.spawnEntityInWorld(item);
                  }
               }

               player.inventoryContainer.detectAndSendChanges();
               crucible.recipeStack.clear();
               crucible.wasteStack.clear();
               crucible.markDirty();
            } else {
               FMLNetworkHandler.openGui(player, MainRegistry.instance, 0, world, pos[0], pos[1], pos[2]);
            }

            return true;
         }
      } else {
         return true;
      }
   }

   @Override
   public int[] getDimensions() {
      return new int[]{1, 0, 1, 1, 1, 1};
   }

   @Override
   public int getOffset() {
      return 1;
   }

   @Override
   public double[][] getAABBExtras() {
      return new double[][]{{0.0, 0.0, 0.5, -0.3, 0.4, -0.4, 1.0}};
   }

   @Override
   public void breakBlock(World world, int x, int y, int z, Block b, int i) {
      TileEntity te = world.getTileEntity(x, y, z);
      if (te instanceof TileEntityCrucible) {
         TileEntityCrucible crucible = (TileEntityCrucible)te;
         List<Mats.MaterialStack> stacks = new ArrayList<>();
         stacks.addAll(crucible.recipeStack);
         stacks.addAll(crucible.wasteStack);

         for (Mats.MaterialStack stack : stacks) {
            ItemStack scrap = ItemScraps.create(new Mats.MaterialStack(stack.material, stack.amount));
            EntityItem item = new EntityItem(world, x + 0.5, y + 0.5, z + 0.5, scrap);
            world.spawnEntityInWorld(item);
         }

         crucible.recipeStack.clear();
         crucible.wasteStack.clear();
      }

      super.breakBlock(world, x, y, z, b, i);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public boolean shouldDrawHighlight(World world, int x, int y, int z) {
      return true;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void drawHighlight(DrawBlockHighlightEvent event, World world, int x, int y, int z) {
      int[] pos = this.findCore(world, x, y, z);
      if (pos != null) {
         TileEntity tile = world.getTileEntity(pos[0], pos[1], pos[2]);
         if (tile instanceof TileEntityCrucible) {
            TileEntityCrucible crucible = (TileEntityCrucible)tile;
            x = crucible.xCoord;
            y = crucible.yCoord;
            z = crucible.zCoord;
            EntityPlayer player = event.player;
            float interp = event.partialTicks;
            double dX = player.lastTickPosX + (player.posX - player.lastTickPosX) * interp;
            double dY = player.lastTickPosY + (player.posY - player.lastTickPosY) * interp;
            double dZ = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * interp;
            float exp = 0.002F;
            ICustomBlockHighlight.setup();

            for (AxisAlignedBB aabb : this.bounding) {
               RenderGlobal.drawOutlinedBoundingBox(aabb.expand(exp, exp, exp).getOffsetBoundingBox(x - dX + 0.5, y - dY, z - dZ + 0.5), -1);
            }

            ICustomBlockHighlight.cleanup();
         }
      }
   }

   @Override
   public boolean canAcceptPartialPour(World world, int x, int y, int z, double dX, double dY, double dZ, ForgeDirection side, Mats.MaterialStack stack) {
      int[] pos = this.findCore(world, x, y, z);
      if (pos == null) {
         return false;
      } else {
         TileEntity tile = world.getTileEntity(pos[0], pos[1], pos[2]);
         if (!(tile instanceof TileEntityCrucible)) {
            return false;
         } else {
            TileEntityCrucible crucible = (TileEntityCrucible)tile;
            return crucible.canAcceptPartialPour(world, x, y, z, dX, dY, dZ, side, stack);
         }
      }
   }

   @Override
   public Mats.MaterialStack pour(World world, int x, int y, int z, double dX, double dY, double dZ, ForgeDirection side, Mats.MaterialStack stack) {
      int[] pos = this.findCore(world, x, y, z);
      if (pos == null) {
         return stack;
      } else {
         TileEntity tile = world.getTileEntity(pos[0], pos[1], pos[2]);
         if (!(tile instanceof TileEntityCrucible)) {
            return stack;
         } else {
            TileEntityCrucible crucible = (TileEntityCrucible)tile;
            return crucible.pour(world, x, y, z, dX, dY, dZ, side, stack);
         }
      }
   }

   @Override
   public boolean canAcceptPartialFlow(World world, int x, int y, int z, ForgeDirection side, Mats.MaterialStack stack) {
      return false;
   }

   @Override
   public Mats.MaterialStack flow(World world, int x, int y, int z, ForgeDirection side, Mats.MaterialStack stack) {
      return null;
   }

   @Override
   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      this.addStandardInfo(stack, player, list, ext);
   }
}
