package com.hbm.blocks.generic;

import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.factory.GunFactory;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class BlockAmmoCrate extends Block {
   @SideOnly(Side.CLIENT)
   private IIcon iconTop;
   @SideOnly(Side.CLIENT)
   private IIcon iconBottom;
   Random rand = new Random();

   public BlockAmmoCrate(Material mat) {
      super(mat);
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister iconRegister) {
      this.iconTop = iconRegister.registerIcon("hbm:crate_ammo_top");
      this.iconBottom = iconRegister.registerIcon("hbm:crate_ammo_bottom");
      this.blockIcon = iconRegister.registerIcon("hbm:crate_ammo_side");
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      return side == 0 ? this.iconBottom : (side == 1 ? this.iconTop : this.blockIcon);
   }

   public boolean onBlockActivated(
      World world, int x, int y, int z, EntityPlayer player, int p_149727_6_, float p_149727_7_, float p_149727_8_, float p_149727_9_
   ) {
      if (player.getHeldItem() != null && player.getHeldItem().getItem().equals(ModItems.crowbar)) {
         if (!world.isRemote) {
            this.dropContents(world, x, y, z);
            world.setBlockToAir(x, y, z);
            world.playSoundEffect(x, y, z, "hbm:block.crateBreak", 0.5F, 1.0F);
         }

         return true;
      } else {
         return false;
      }
   }

   public void dropContents(World world, int x, int y, int z) {
      for (ItemStack item : this.getContents(world, x, y, z)) {
         this.dropBlockAsItem(world, x, y, z, item);
      }
   }

   public ArrayList<ItemStack> getContents(World world, int x, int y, int z) {
      ArrayList<ItemStack> ret = new ArrayList<>();
      ret.add(new ItemStack(ModItems.cap_nuka, 12 + this.rand.nextInt(21)));
      ret.add(new ItemStack(ModItems.syringe_metal_stimpak, 1 + this.rand.nextInt(3)));
      if (this.rand.nextBoolean()) {
         ret.add(new ItemStack(ModItems.ammo_standard, 16 + this.rand.nextInt(17), GunFactory.EnumAmmo.P9_SP.ordinal()));
      }

      if (this.rand.nextBoolean()) {
         ret.add(new ItemStack(ModItems.ammo_standard, 16 + this.rand.nextInt(17), GunFactory.EnumAmmo.P9_FMJ.ordinal()));
      }

      if (this.rand.nextBoolean()) {
         ret.add(new ItemStack(ModItems.ammo_standard, 16 + this.rand.nextInt(17), GunFactory.EnumAmmo.M357_SP.ordinal()));
      }

      if (this.rand.nextBoolean()) {
         ret.add(new ItemStack(ModItems.ammo_standard, 16 + this.rand.nextInt(17), GunFactory.EnumAmmo.M357_FMJ.ordinal()));
      }

      if (this.rand.nextBoolean()) {
         ret.add(new ItemStack(ModItems.ammo_standard, 16 + this.rand.nextInt(17), GunFactory.EnumAmmo.M44_SP.ordinal()));
      }

      if (this.rand.nextBoolean()) {
         ret.add(new ItemStack(ModItems.ammo_standard, 16 + this.rand.nextInt(17), GunFactory.EnumAmmo.M44_FMJ.ordinal()));
      }

      if (this.rand.nextBoolean()) {
         ret.add(new ItemStack(ModItems.ammo_standard, 16 + this.rand.nextInt(17), GunFactory.EnumAmmo.R556_SP.ordinal()));
      }

      if (this.rand.nextBoolean()) {
         ret.add(new ItemStack(ModItems.ammo_standard, 16 + this.rand.nextInt(17), GunFactory.EnumAmmo.R556_FMJ.ordinal()));
      }

      if (this.rand.nextBoolean()) {
         ret.add(new ItemStack(ModItems.ammo_standard, 16 + this.rand.nextInt(17), GunFactory.EnumAmmo.R762_SP.ordinal()));
      }

      if (this.rand.nextBoolean()) {
         ret.add(new ItemStack(ModItems.ammo_standard, 16 + this.rand.nextInt(17), GunFactory.EnumAmmo.R762_FMJ.ordinal()));
      }

      if (this.rand.nextBoolean()) {
         ret.add(new ItemStack(ModItems.ammo_standard, 16 + this.rand.nextInt(17), GunFactory.EnumAmmo.G12.ordinal()));
      }

      if (this.rand.nextBoolean()) {
         ret.add(new ItemStack(ModItems.ammo_standard, 16 + this.rand.nextInt(17), GunFactory.EnumAmmo.G12_SLUG.ordinal()));
      }

      if (this.rand.nextBoolean()) {
         ret.add(new ItemStack(ModItems.ammo_standard, 2 + this.rand.nextInt(3), GunFactory.EnumAmmo.G40_HE.ordinal()));
      }

      if (this.rand.nextBoolean()) {
         ret.add(new ItemStack(ModItems.ammo_standard, 2 + this.rand.nextInt(3), GunFactory.EnumAmmo.ROCKET_HE.ordinal()));
      }

      if (this.rand.nextInt(10) == 0) {
         ret.add(new ItemStack(ModItems.syringe_metal_super, 2));
      }

      return ret;
   }
}
