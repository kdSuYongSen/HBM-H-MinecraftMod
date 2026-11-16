package com.hbm.util;

import api.hbm.energymk2.IEnergyHandlerMK2;
import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidRegisterListener;
import api.hbm.fluidmk2.IFluidUserMK2;
import api.hbm.recipe.IRecipeRegisterListener;
import com.hbm.blocks.BlockDummyable;
import com.hbm.entity.missile.EntityMissileCustom;
import com.hbm.explosion.ExplosionNukeSmall;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.recipes.loader.SerializableRecipe;
import com.hbm.items.weapon.ItemCustomMissilePart;
import com.hbm.tileentity.machine.TileEntityDummy;
import com.hbm.tileentity.turret.TileEntityTurretSentry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class CompatExternal {
   public static Set<Class> turretTargetPlayer = new HashSet<>();
   public static Set<Class> turretTargetFriendly = new HashSet<>();
   public static Set<Class> turretTargetHostile = new HashSet<>();
   public static Set<Class> turretTargetMachine = new HashSet<>();
   public static Set<Class> turretTargetBlacklist = new HashSet<>();
   public static HashMap<Class, BiFunction<Entity, Object, Integer>> turretTargetCondition = new HashMap<>();

   public static TileEntity getCoreFromPos(World world, int x, int y, int z) {
      Block b = world.getBlock(x, y, z);
      if (b instanceof BlockDummyable) {
         BlockDummyable dummy = (BlockDummyable)b;
         int[] pos = dummy.findCore(world, x, y, z);
         if (pos != null) {
            return world.getTileEntity(pos[0], pos[1], pos[2]);
         }
      }

      TileEntity tile = world.getTileEntity(x, y, z);
      if (tile instanceof TileEntityDummy) {
         TileEntityDummy dummy = (TileEntityDummy)tile;
         return world.getTileEntity(dummy.targetX, dummy.targetY, dummy.targetZ);
      } else {
         return tile;
      }
   }

   public static long getBufferedPowerFromTile(TileEntity tile) {
      return tile instanceof IEnergyHandlerMK2 ? ((IEnergyHandlerMK2)tile).getPower() : 0L;
   }

   public static long getMaxPowerFromTile(TileEntity tile) {
      return tile instanceof IEnergyHandlerMK2 ? ((IEnergyHandlerMK2)tile).getMaxPower() : 0L;
   }

   public static int getEnergyPriorityFromTile(TileEntity tile) {
      return tile instanceof IEnergyReceiverMK2 ? ((IEnergyReceiverMK2)tile).getPriority().ordinal() : -1;
   }

   public static ArrayList<Object[]> getFluidInfoFromTile(TileEntity tile) {
      ArrayList<Object[]> list = new ArrayList<>();
      if (!(tile instanceof IFluidUserMK2)) {
         return list;
      } else {
         IFluidUserMK2 container = (IFluidUserMK2)tile;

         for (FluidTank tank : container.getAllTanks()) {
            FluidType type = tank.getTankType();
            list.add(new Object[]{type.getConditionalName(), type.getID(), type.getColor(), tank.getFill(), tank.getMaxFill()});
         }

         return list;
      }
   }

   public static void registerTurretTargetSimple(Class clazz, int type) {
      switch (type) {
         case 0:
            turretTargetPlayer.add(clazz);
            break;
         case 1:
            turretTargetFriendly.add(clazz);
            break;
         case 2:
            turretTargetHostile.add(clazz);
            break;
         case 3:
            turretTargetMachine.add(clazz);
      }
   }

   public static void registerTurretTargetBlacklist(Class clazz) {
      turretTargetBlacklist.add(clazz);
   }

   public static void registerTurretTargetingCondition(Class clazz, BiFunction<Entity, Object, Integer> bi) {
      turretTargetCondition.put(clazz, bi);
   }

   public static void setWarheadLabel(ItemCustomMissilePart.WarheadType type, String label) {
      type.labelCustom = label;
   }

   public static void setWarheadImpact(ItemCustomMissilePart.WarheadType type, Consumer<EntityMissileCustom> impact) {
      type.impactCustom = impact;
   }

   public static void setWarheadUpdate(ItemCustomMissilePart.WarheadType type, Consumer<EntityMissileCustom> update) {
      type.updateCustom = update;
   }

   public static void registerRecipeRegisterListener(IRecipeRegisterListener listener) {
      SerializableRecipe.additionalListeners.add(listener);
   }

   public static void registerFluidRegisterListener(IFluidRegisterListener listener) {
      Fluids.additionalListeners.add(listener);
   }

   public static void compatExamples() {
      registerTurretTargetSimple(EntityCow.class, 0);
      registerTurretTargetBlacklist(EntityChicken.class);
      registerTurretTargetingCondition(EntityPlayer.class, (entity, turret) -> {
         if (entity.getCommandSenderName().equals("Target Practice")) {
            return 1;
         } else {
            return turret instanceof TileEntityTurretSentry ? -1 : 0;
         }
      });
      setWarheadLabel(ItemCustomMissilePart.WarheadType.CUSTOM0, EnumChatFormatting.YELLOW + "Micro Nuke");
      setWarheadImpact(
         ItemCustomMissilePart.WarheadType.CUSTOM0,
         missile -> ExplosionNukeSmall.explode(missile.worldObj, missile.posX, missile.posY + 0.5, missile.posZ, ExplosionNukeSmall.PARAMS_MEDIUM)
      );
   }
}
