package com.hbm.blocks.generic;

import com.hbm.blocks.ModBlocks;
import com.hbm.interfaces.Spaghetti;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemBatteryPack;
import com.hbm.items.weapon.grenade.ItemGrenadeExtra;
import com.hbm.items.weapon.grenade.ItemGrenadeFilling;
import com.hbm.items.weapon.grenade.ItemGrenadeFuze;
import com.hbm.items.weapon.grenade.ItemGrenadeShell;
import com.hbm.items.weapon.grenade.ItemGrenadeUniversal;
import com.hbm.items.weapon.sedna.factory.GunFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.material.Material;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

@Spaghetti("this is implemented in the most braindead fucking way imaginable")
public class BlockCrate extends BlockFalling {
   List<ItemStack> crateList;
   List<ItemStack> weaponList;
   List<ItemStack> leadList;
   List<ItemStack> metalList;
   List<ItemStack> redList;

   public BlockCrate(Material p_i45394_1_) {
      super(p_i45394_1_);
   }

   public boolean onBlockActivated(
      World world, int x, int y, int z, EntityPlayer player, int p_149727_6_, float p_149727_7_, float p_149727_8_, float p_149727_9_
   ) {
      if (player.getHeldItem() != null && player.getHeldItem().getItem().equals(ModItems.crowbar)) {
         if (!world.isRemote) {
            this.dropItems(world, x, y, z);
            world.setBlockToAir(x, y, z);
            world.playSoundEffect(x, y, z, "hbm:block.crateBreak", 0.5F, 1.0F);
         }

         return true;
      } else {
         return false;
      }
   }

   public void setDrops() {
      this.crateList = new ArrayList<>();
      this.weaponList = new ArrayList<>();
      this.leadList = new ArrayList<>();
      this.metalList = new ArrayList<>();
      this.redList = new ArrayList<>();
      addToListWithWeight(this.crateList, ModItems.syringe_metal_stimpak, 10);
      addToListWithWeight(this.crateList, ModItems.syringe_antidote, 5);
      addToListWithWeight(
         this.crateList,
         ItemGrenadeUniversal.make(
            ItemGrenadeShell.EnumGrenadeShell.FRAG,
            ItemGrenadeFilling.EnumGrenadeFilling.HE,
            ItemGrenadeFuze.EnumGrenadeFuze.S3,
            ItemGrenadeExtra.EnumGrenadeExtra.FRAG_SLEEVE
         ),
         8
      );
      addToListWithWeight(
         this.crateList,
         ItemGrenadeUniversal.make(ItemGrenadeShell.EnumGrenadeShell.STICK, ItemGrenadeFilling.EnumGrenadeFilling.HE, ItemGrenadeFuze.EnumGrenadeFuze.IMPACT),
         6
      );
      addToListWithWeight(
         this.crateList,
         ItemGrenadeUniversal.make(ItemGrenadeShell.EnumGrenadeShell.FRAG, ItemGrenadeFilling.EnumGrenadeFilling.INC, ItemGrenadeFuze.EnumGrenadeFuze.S7),
         4
      );
      addToListWithWeight(this.crateList, ModItems.ammo_container, 2);
      addToListWithWeight(this.weaponList, ModItems.gun_light_revolver, 10);
      addToListWithWeight(this.weaponList, ModItems.gun_maresleg, 7);
      addToListWithWeight(this.weaponList, ModItems.gun_heavy_revolver, 5);
      addToListWithWeight(this.weaponList, ModItems.gun_greasegun, 5);
      addToListWithWeight(this.weaponList, ModItems.gun_liberator, 2);
      addToListWithWeight(this.weaponList, ModItems.gun_flaregun, 8);
      addToListWithWeight(this.weaponList, ModItems.gun_panzerschreck, 1);
      addToListWithWeight(this.weaponList, ModItems.gun_fliegerfaust, 2);
      addToListWithWeight(this.leadList, ModItems.ingot_uranium, 10);
      addToListWithWeight(this.leadList, ModItems.ingot_u238, 8);
      addToListWithWeight(this.leadList, ModItems.ingot_plutonium, 7);
      addToListWithWeight(this.leadList, ModItems.ingot_pu240, 6);
      addToListWithWeight(this.leadList, ModItems.ingot_neptunium, 7);
      addToListWithWeight(this.leadList, ModItems.ingot_uranium_fuel, 8);
      addToListWithWeight(this.leadList, ModItems.ingot_plutonium_fuel, 7);
      addToListWithWeight(this.leadList, ModItems.ingot_mox_fuel, 6);
      addToListWithWeight(this.leadList, ModItems.nugget_uranium, 10);
      addToListWithWeight(this.leadList, ModItems.nugget_u238, 8);
      addToListWithWeight(this.leadList, ModItems.nugget_plutonium, 7);
      addToListWithWeight(this.leadList, ModItems.nugget_pu240, 6);
      addToListWithWeight(this.leadList, ModItems.nugget_neptunium, 7);
      addToListWithWeight(this.leadList, ModItems.nugget_uranium_fuel, 8);
      addToListWithWeight(this.leadList, ModItems.nugget_plutonium_fuel, 7);
      addToListWithWeight(this.leadList, ModItems.nugget_mox_fuel, 6);
      addToListWithWeight(this.leadList, ModItems.cell_deuterium, 8);
      addToListWithWeight(this.leadList, ModItems.cell_tritium, 8);
      addToListWithWeight(this.leadList, ModItems.cell_uf6, 8);
      addToListWithWeight(this.leadList, ModItems.cell_puf6, 8);
      addToListWithWeight(this.leadList, ModItems.pellet_rtg, 6);
      addToListWithWeight(this.leadList, ModItems.pellet_rtg_weak, 7);
      addToListWithWeight(this.leadList, ModItems.powder_yellowcake, 10);
      addToListWithWeight(this.metalList, Item.getItemFromBlock(ModBlocks.machine_press), 10);
      addToListWithWeight(this.metalList, Item.getItemFromBlock(ModBlocks.machine_reactor_breeding), 6);
      addToListWithWeight(this.metalList, Item.getItemFromBlock(ModBlocks.machine_wood_burner), 10);
      addToListWithWeight(this.metalList, Item.getItemFromBlock(ModBlocks.machine_diesel), 8);
      addToListWithWeight(this.metalList, Item.getItemFromBlock(ModBlocks.machine_rtg), 4);
      addToListWithWeight(this.metalList, Item.getItemFromBlock(ModBlocks.red_pylon), 9);
      addToListWithWeight(this.metalList, new ItemStack(ModItems.battery_pack, 1, ItemBatteryPack.EnumBatteryPack.BATTERY_LEAD.ordinal()), 10);
      addToListWithWeight(this.metalList, Item.getItemFromBlock(ModBlocks.machine_electric_furnace_off), 8);
      addToListWithWeight(this.metalList, Item.getItemFromBlock(ModBlocks.machine_assembly_machine), 10);
      addToListWithWeight(this.metalList, Item.getItemFromBlock(ModBlocks.machine_fluidtank), 7);
      addToListWithWeight(this.metalList, ModItems.centrifuge_element, 6);
      addToListWithWeight(this.metalList, ModItems.motor, 8);
      addToListWithWeight(this.metalList, ModItems.coil_tungsten, 7);
      addToListWithWeight(this.metalList, ModItems.photo_panel, 3);
      addToListWithWeight(this.metalList, ModItems.coil_copper, 10);
      addToListWithWeight(this.metalList, ModItems.blade_titanium, 3);
      addToListWithWeight(this.metalList, ModItems.piston_selenium, 6);
      addToListWithWeight(this.redList, ModItems.mysteryshovel, 1);
      addToListWithWeight(this.redList, ModItems.gun_heavy_revolver_lilmac, 1);
      addToListWithWeight(this.redList, ModItems.gun_autoshotgun_sexy, 1);
      addToListWithWeight(this.redList, ModItems.gun_maresleg_broken, 1);
      addToListWithWeight(this.redList, new ItemStack(ModItems.ammo_secret, 1, GunFactory.EnumAmmoSecret.M44_EQUESTRIAN.ordinal()), 1);
      addToListWithWeight(this.redList, new ItemStack(ModItems.ammo_secret, 1, GunFactory.EnumAmmoSecret.G12_EQUESTRIAN.ordinal()), 1);
      addToListWithWeight(this.redList, new ItemStack(ModItems.ammo_secret, 1, GunFactory.EnumAmmoSecret.BMG50_EQUESTRIAN.ordinal()), 1);
      addToListWithWeight(this.redList, ModItems.battery_spark, 1);
      addToListWithWeight(this.redList, ModItems.bottle_sparkle, 1);
      addToListWithWeight(this.redList, ModItems.bottle_rad, 1);
      addToListWithWeight(this.redList, ModItems.ring_starmetal, 1);
      addToListWithWeight(this.redList, ModItems.flame_pony, 1);
      addToListWithWeight(this.redList, Item.getItemFromBlock(ModBlocks.ntm_dirt), 1);
      addToListWithWeight(this.redList, Item.getItemFromBlock(ModBlocks.broadcaster_pc), 1);
   }

   public void dropItems(World world, int x, int y, int z) {
      Random rand = new Random();
      this.setDrops();
      List<ItemStack> list = new ArrayList<>();
      int i = rand.nextInt(3) + 3;
      if (this == ModBlocks.crate_weapon) {
         i = 1 + rand.nextInt(2);
         if (rand.nextInt(100) == 34) {
            i = 25;
         }
      }

      for (int j = 0; j < i; j++) {
         if (this == ModBlocks.crate) {
            list.add(this.crateList.get(rand.nextInt(this.crateList.size())));
         }

         if (this == ModBlocks.crate_weapon) {
            list.add(this.weaponList.get(rand.nextInt(this.weaponList.size())));
         }

         if (this == ModBlocks.crate_lead) {
            list.add(this.leadList.get(rand.nextInt(this.leadList.size())));
         }

         if (this == ModBlocks.crate_metal) {
            list.add(this.metalList.get(rand.nextInt(this.metalList.size())));
         }

         if (this == ModBlocks.crate_red) {
            list.add(this.redList.get(rand.nextInt(this.redList.size())));
         }
      }

      if (this == ModBlocks.crate_red) {
         list.clear();

         for (int k = 0; k < this.redList.size(); k++) {
            list.add(this.redList.get(k));
         }
      }

      for (ItemStack stack : list) {
         float f = rand.nextFloat() * 0.8F + 0.1F;
         float f1 = rand.nextFloat() * 0.8F + 0.1F;
         float f2 = rand.nextFloat() * 0.8F + 0.1F;
         EntityItem entityitem = new EntityItem(world, x + f, y + f1, z + f2, stack.copy());
         float f3 = 0.05F;
         entityitem.motionX = (float)rand.nextGaussian() * f3;
         entityitem.motionY = (float)rand.nextGaussian() * f3 + 0.2F;
         entityitem.motionZ = (float)rand.nextGaussian() * f3;
         if (!world.isRemote) {
            world.spawnEntityInWorld(entityitem);
         }
      }
   }

   public static void addToListWithWeight(List<ItemStack> list, Item item, int weight) {
      for (int i = 0; i < weight; i++) {
         list.add(new ItemStack(item));
      }
   }

   public static void addToListWithWeight(List<ItemStack> list, ItemStack item, int weight) {
      for (int i = 0; i < weight; i++) {
         list.add(item);
      }
   }
}
