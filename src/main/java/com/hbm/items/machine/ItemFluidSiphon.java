package com.hbm.items.machine;

import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import com.hbm.inventory.FluidContainer;
import com.hbm.inventory.FluidContainerRegistry;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FluidTraitSimple;
import com.hbm.items.ModItems;
import com.hbm.items.tool.ItemPipette;
import com.hbm.util.CompatExternal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class ItemFluidSiphon extends Item {
   public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int i, float f0, float f1, float f2) {
      TileEntity te = CompatExternal.getCoreFromPos(world, x, y, z);
      if (te != null && te instanceof IFluidStandardReceiverMK2) {
         FluidTank[] tanks = ((IFluidStandardReceiverMK2)te).getReceivingTanks();
         boolean hasDrainedTank = false;

         for (FluidTank tank : tanks) {
            if (tank.getFill() > 0) {
               ItemStack availablePipette = null;
               FluidType tankType = tank.getTankType();
               if (!tankType.hasTrait(FluidTraitSimple.FT_Unsiphonable.class)) {
                  for (int j = 0; j < player.inventory.mainInventory.length; j++) {
                     ItemStack inventoryStack = player.inventory.mainInventory[j];
                     if (inventoryStack != null) {
                        FluidContainer container = FluidContainerRegistry.getContainer(tankType, inventoryStack);
                        if (availablePipette == null && inventoryStack.getItem() instanceof ItemPipette) {
                           ItemPipette pipette = (ItemPipette)inventoryStack.getItem();
                           if (!pipette.willFizzle(tankType) && pipette != ModItems.pipette_laboratory) {
                              availablePipette = inventoryStack;
                           }
                        }

                        if (container != null) {
                           ItemStack full = FluidContainerRegistry.getFullContainer(inventoryStack, tankType);

                           while (tank.getFill() >= container.content && inventoryStack.stackSize > 0) {
                              hasDrainedTank = true;
                              inventoryStack.stackSize--;
                              if (inventoryStack.stackSize <= 0) {
                                 player.inventory.mainInventory[j] = null;
                              }

                              ItemStack filledContainer = full.copy();
                              tank.setFill(tank.getFill() - container.content);
                              player.inventory.addItemStackToInventory(filledContainer);
                           }
                        }
                     }
                  }

                  if (availablePipette != null && tank.getFill() < 1000) {
                     ItemPipette pipette = (ItemPipette)availablePipette.getItem();
                     if (pipette.acceptsFluid(tankType, availablePipette)) {
                        hasDrainedTank = true;
                        tank.setFill(pipette.tryFill(tankType, tank.getFill(), availablePipette));
                     }
                  }

                  if (hasDrainedTank) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }
}
