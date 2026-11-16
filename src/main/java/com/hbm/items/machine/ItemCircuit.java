package com.hbm.items.machine;

import com.hbm.items.ItemEnumMulti;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ItemCircuit extends ItemEnumMulti {
   public ItemCircuit() {
      super(ItemCircuit.EnumCircuitType.class, true, true);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void getSubItems(Item item, CreativeTabs tab, List list) {
      list.add(new ItemStack(item, 1, ItemCircuit.EnumCircuitType.VACUUM_TUBE.ordinal()));
      list.add(new ItemStack(item, 1, ItemCircuit.EnumCircuitType.NUMITRON.ordinal()));
      list.add(new ItemStack(item, 1, ItemCircuit.EnumCircuitType.CAPACITOR.ordinal()));
      list.add(new ItemStack(item, 1, ItemCircuit.EnumCircuitType.CAPACITOR_TANTALIUM.ordinal()));
      list.add(new ItemStack(item, 1, ItemCircuit.EnumCircuitType.ATOMIC_CLOCK.ordinal()));
      list.add(new ItemStack(item, 1, ItemCircuit.EnumCircuitType.PCB.ordinal()));
      list.add(new ItemStack(item, 1, ItemCircuit.EnumCircuitType.SILICON.ordinal()));
      list.add(new ItemStack(item, 1, ItemCircuit.EnumCircuitType.CHIP.ordinal()));
      list.add(new ItemStack(item, 1, ItemCircuit.EnumCircuitType.CHIP_BISMOID.ordinal()));
      list.add(new ItemStack(item, 1, ItemCircuit.EnumCircuitType.CHIP_QUANTUM.ordinal()));
      list.add(new ItemStack(item, 1, ItemCircuit.EnumCircuitType.ANALOG.ordinal()));
      list.add(new ItemStack(item, 1, ItemCircuit.EnumCircuitType.BASIC.ordinal()));
      list.add(new ItemStack(item, 1, ItemCircuit.EnumCircuitType.ADVANCED.ordinal()));
      list.add(new ItemStack(item, 1, ItemCircuit.EnumCircuitType.CAPACITOR_BOARD.ordinal()));
      list.add(new ItemStack(item, 1, ItemCircuit.EnumCircuitType.BISMOID.ordinal()));
      list.add(new ItemStack(item, 1, ItemCircuit.EnumCircuitType.QUANTUM.ordinal()));
      list.add(new ItemStack(item, 1, ItemCircuit.EnumCircuitType.CRYSTAL.ordinal()));
      list.add(new ItemStack(item, 1, ItemCircuit.EnumCircuitType.CONTROLLER_CHASSIS.ordinal()));
      list.add(new ItemStack(item, 1, ItemCircuit.EnumCircuitType.CONTROLLER.ordinal()));
      list.add(new ItemStack(item, 1, ItemCircuit.EnumCircuitType.CONTROLLER_ADVANCED.ordinal()));
      list.add(new ItemStack(item, 1, ItemCircuit.EnumCircuitType.CONTROLLER_QUANTUM.ordinal()));
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
   }

   public static enum EnumCircuitType {
      VACUUM_TUBE,
      CAPACITOR,
      CAPACITOR_TANTALIUM,
      PCB,
      SILICON,
      CHIP,
      CHIP_BISMOID,
      ANALOG,
      BASIC,
      ADVANCED,
      CAPACITOR_BOARD,
      BISMOID,
      CONTROLLER_CHASSIS,
      CONTROLLER,
      CONTROLLER_ADVANCED,
      QUANTUM,
      CHIP_QUANTUM,
      CONTROLLER_QUANTUM,
      ATOMIC_CLOCK,
      NUMITRON,
      CRYSTAL;
   }
}
