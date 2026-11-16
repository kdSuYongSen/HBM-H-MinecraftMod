package com.hbm.blocks.machine;

import api.hbm.block.ICrucibleAcceptor;
import api.hbm.block.IToolable;
import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ILookOverlay;
import com.hbm.handler.MultiblockHandlerXR;
import com.hbm.inventory.material.Mats;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemScraps;
import com.hbm.tileentity.TileEntityProxyCombo;
import com.hbm.tileentity.machine.TileEntityMachineStrandCaster;
import com.hbm.util.i18n.I18nUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemTool;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.util.ForgeDirection;

public class MachineStrandCaster extends BlockDummyable implements ICrucibleAcceptor, ILookOverlay, IToolable {
   public MachineStrandCaster() {
      super(Material.iron);
   }

   @Override
   public int[] getDimensions() {
      return new int[]{0, 0, 6, 0, 1, 0};
   }

   @Override
   public int getOffset() {
      return 0;
   }

   @Override
   public int[][] getAllDimensions() {
      return new int[][]{{0, 0, 6, 0, 1, 0}, {2, 0, 1, 0, 1, 0}};
   }

   public TileEntity createNewTileEntity(World world, int meta) {
      if (meta >= 12) {
         return new TileEntityMachineStrandCaster();
      } else {
         return meta >= 6 ? new TileEntityProxyCombo(true, false, true).moltenMetal() : null;
      }
   }

   @Override
   public int[][] getAllPorts(ForgeDirection dir) {
      return this.rotatePorts(
         new int[][]{
            {1, 0, -1, ForgeDirection.EAST.ordinal()},
            {0, 0, -1, ForgeDirection.WEST.ordinal()},
            {0, 0, -5, ForgeDirection.WEST.ordinal()},
            {1, 0, -5, ForgeDirection.EAST.ordinal()}
         },
         dir
      );
   }

   @Override
   public void fillSpace(World world, int x, int y, int z, ForgeDirection dir, int o) {
      super.fillSpace(world, x, y, z, dir, o);
      x += dir.offsetX * o;
      z += dir.offsetZ * o;
      ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
      MultiblockHandlerXR.fillSpace(world, x, y, z, new int[]{2, 0, 1, 0, 1, 0}, this, dir);

      for (int[] offset : this.getAllPorts(dir)) {
         this.makeExtra(world, x + offset[0], y + offset[1], z + offset[2]);
      }

      this.makeExtra(world, x + rot.offsetX - dir.offsetX, y + 2, z + rot.offsetZ - dir.offsetZ);
      this.makeExtra(world, x - dir.offsetX, y + 2, z - dir.offsetZ);
      this.makeExtra(world, x + rot.offsetX, y + 2, z + rot.offsetZ);
      this.makeExtra(world, x, y + 2, z);
   }

   @Override
   public boolean canAcceptPartialPour(World world, int x, int y, int z, double dX, double dY, double dZ, ForgeDirection side, Mats.MaterialStack stack) {
      TileEntity poured = world.getTileEntity(x, y, z);
      if (poured instanceof TileEntityProxyCombo && ((TileEntityProxyCombo)poured).moltenMetal) {
         int[] pos = this.findCore(world, x, y, z);
         if (pos == null) {
            return false;
         } else {
            TileEntity tile = world.getTileEntity(pos[0], pos[1], pos[2]);
            if (!(tile instanceof TileEntityMachineStrandCaster)) {
               return false;
            } else {
               TileEntityMachineStrandCaster caster = (TileEntityMachineStrandCaster)tile;
               return caster.canAcceptPartialPour(world, x, y, z, dX, dY, dZ, side, stack);
            }
         }
      } else {
         return false;
      }
   }

   @Override
   public Mats.MaterialStack pour(World world, int x, int y, int z, double dX, double dY, double dZ, ForgeDirection side, Mats.MaterialStack stack) {
      TileEntity poured = world.getTileEntity(x, y, z);
      if (poured instanceof TileEntityProxyCombo && ((TileEntityProxyCombo)poured).moltenMetal) {
         int[] pos = this.findCore(world, x, y, z);
         if (pos == null) {
            return stack;
         } else {
            TileEntity tile = world.getTileEntity(pos[0], pos[1], pos[2]);
            if (!(tile instanceof TileEntityMachineStrandCaster)) {
               return stack;
            } else {
               TileEntityMachineStrandCaster caster = (TileEntityMachineStrandCaster)tile;
               return caster.pour(world, x, y, z, dX, dY, dZ, side, stack);
            }
         }
      } else {
         return stack;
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

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (world.isRemote) {
         return true;
      } else {
         int[] coords = this.findCore(world, x, y, z);
         TileEntityMachineStrandCaster cast = (TileEntityMachineStrandCaster)world.getTileEntity(coords[0], coords[1], coords[2]);
         if (cast != null) {
            if (player.getHeldItem() != null && player.getHeldItem().getItem() == ModItems.mold && cast.slots[0] == null) {
               cast.slots[0] = player.getHeldItem().copy();
               cast.slots[0].stackSize = 1;
               player.getHeldItem().stackSize--;
               world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "hbm:item.upgradePlug", 1.0F, 1.0F);
               cast.markDirty();
               return true;
            }

            if (player.getHeldItem() != null
               && player.getHeldItem().getItem() instanceof ItemTool
               && player.getHeldItem().getItem().getToolClasses(player.getHeldItem()).contains("shovel")) {
               if (cast.amount > 0) {
                  ItemStack scrap = ItemScraps.create(new Mats.MaterialStack(cast.type, cast.amount));
                  if (!player.inventory.addItemStackToInventory(scrap)) {
                     EntityItem item = new EntityItem(world, x + 0.5, y + this.maxY, z + 0.5, scrap);
                     world.spawnEntityInWorld(item);
                  } else {
                     player.inventoryContainer.detectAndSendChanges();
                  }

                  cast.amount = 0;
                  cast.type = null;
                  cast.markDirty();
               }

               return true;
            }
         }

         return this.standardOpenBehavior(world, x, y, z, player, 0);
      }
   }

   @Override
   public void breakBlock(World world, int x, int y, int z, Block b, int i) {
      TileEntity te = world.getTileEntity(x, y, z);
      if (te instanceof TileEntityMachineStrandCaster) {
         TileEntityMachineStrandCaster cast = (TileEntityMachineStrandCaster)te;
         if (cast.amount > 0) {
            ItemStack scrap = ItemScraps.create(new Mats.MaterialStack(cast.type, cast.amount));
            EntityItem item = new EntityItem(world, x + 0.5, y + this.maxY, z + 0.5, scrap);
            world.spawnEntityInWorld(item);
            cast.amount = 0;
         }
      }

      super.breakBlock(world, x, y, z, b, i);
   }

   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      int[] coords = this.findCore(world, x, y, z);
      if (coords != null) {
         TileEntityMachineStrandCaster cast = (TileEntityMachineStrandCaster)world.getTileEntity(coords[0], coords[1], coords[2]);
         List<String> text = new ArrayList<>();
         if (cast != null) {
            if (cast.slots[0] == null) {
               text.add(EnumChatFormatting.RED + I18nUtil.resolveKey("foundry.noCast"));
            } else if (cast.slots[0].getItem() == ModItems.mold) {
               text.add(EnumChatFormatting.BLUE + cast.getInstalledMold().getTitle());
            }
         }

         ILookOverlay.printGeneric(event, I18nUtil.resolveKey(this.getUnlocalizedName() + ".name"), 16728064, 4198400, text);
      }
   }

   @Override
   protected boolean checkRequirement(World world, int x, int y, int z, ForgeDirection dir, int o) {
      x += dir.offsetX * o;
      z += dir.offsetZ * o;
      return !MultiblockHandlerXR.checkSpace(world, x, y, z, this.getDimensions(), x, y, z, dir)
         ? false
         : MultiblockHandlerXR.checkSpace(world, x, y, z, new int[]{2, 0, 1, 0, 1, 0}, x, y, z, dir);
   }

   @Override
   public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, IToolable.ToolType tool) {
      if (tool != IToolable.ToolType.SCREWDRIVER) {
         return false;
      } else {
         int[] coords = this.findCore(world, x, y, z);
         TileEntityMachineStrandCaster cast = (TileEntityMachineStrandCaster)world.getTileEntity(coords[0], coords[1], coords[2]);
         if (cast.slots[0] == null) {
            return false;
         } else {
            if (!player.inventory.addItemStackToInventory(cast.slots[0].copy())) {
               EntityItem item = new EntityItem(world, x + 0.5, y + this.maxY, z + 0.5, cast.slots[0].copy());
               world.spawnEntityInWorld(item);
            } else {
               player.inventoryContainer.detectAndSendChanges();
            }

            cast.slots[0] = null;
            cast.markDirty();
            return true;
         }
      }
   }
}
