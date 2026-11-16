package com.hbm.blocks.bomb;

import api.hbm.block.IToolable;
import com.hbm.entity.item.EntityTNTPrimedBase;
import com.hbm.util.ChatBuilder;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public abstract class BlockTNTBase extends BlockDetonatable implements IToolable {
   @SideOnly(Side.CLIENT)
   private IIcon topIcon;
   @SideOnly(Side.CLIENT)
   private IIcon bottomIcon;

   public BlockTNTBase() {
      super(Material.tnt, 15, 100, 20, false, false);
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int meta) {
      return side == 0 ? this.bottomIcon : (side == 1 ? this.topIcon : this.blockIcon);
   }

   public void onBlockAdded(World world, int x, int y, int z) {
      super.onBlockAdded(world, x, y, z);
      if (world.isBlockIndirectlyGettingPowered(x, y, z)) {
         this.onBlockDestroyedByPlayer(world, x, y, z, 1);
         world.setBlockToAir(x, y, z);
      } else {
         this.checkAndIgnite(world, x, y, z);
      }
   }

   @Override
   public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
      if (world.isBlockIndirectlyGettingPowered(x, y, z)) {
         this.onBlockDestroyedByPlayer(world, x, y, z, 1);
         world.setBlockToAir(x, y, z);
      } else {
         this.checkAndIgnite(world, x, y, z);
      }
   }

   public void checkAndIgnite(World world, int x, int y, int z) {
      if (this.shouldIgnite(world, x, y, z)) {
         this.onBlockDestroyedByPlayer(world, x, y, z, 1);
         world.setBlockToAir(x, y, z);
      }
   }

   public int quantityDropped(Random p_149745_1_) {
      return 1;
   }

   public void onBlockDestroyedByPlayer(World world, int x, int y, int z, int meta) {
      this.prime(world, x, y, z, meta, (EntityLivingBase)null);
   }

   public void prime(World world, int x, int y, int z, int meta, EntityLivingBase living) {
      if (!world.isRemote && (meta & 1) == 1) {
         EntityTNTPrimedBase entitytntprimed = new EntityTNTPrimedBase(world, x + 0.5, y + 0.5, z + 0.5, living, this);
         world.spawnEntityInWorld(entitytntprimed);
         world.playSoundAtEntity(entitytntprimed, "game.tnt.primed", 1.0F, 1.0F);
      }
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (player.getCurrentEquippedItem() != null && player.getCurrentEquippedItem().getItem() == Items.flint_and_steel) {
         this.prime(world, x, y, z, 1, player);
         world.setBlockToAir(x, y, z);
         player.getCurrentEquippedItem().damageItem(1, player);
         return true;
      } else {
         return super.onBlockActivated(world, x, y, z, player, side, hitX, hitY, hitZ);
      }
   }

   public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
      if (entity instanceof EntityArrow && !world.isRemote) {
         EntityArrow entityarrow = (EntityArrow)entity;
         if (entityarrow.isBurning()) {
            this.prime(world, x, y, z, 1, entityarrow.shootingEntity instanceof EntityLivingBase ? (EntityLivingBase)entityarrow.shootingEntity : null);
            world.setBlockToAir(x, y, z);
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public void registerBlockIcons(IIconRegister iconRegister) {
      this.blockIcon = iconRegister.registerIcon(this.getTextureName() + "_side");
      this.topIcon = iconRegister.registerIcon(this.getTextureName() + "_top");
      this.bottomIcon = iconRegister.registerIcon(this.getTextureName() + "_bottom");
   }

   @Override
   public boolean onScrew(World world, EntityPlayer player, int x, int y, int z, int side, float fX, float fY, float fZ, IToolable.ToolType tool) {
      if (tool == IToolable.ToolType.DEFUSER) {
         if (!world.isRemote) {
            world.func_147480_a(x, y, z, false);
            this.dropBlockAsItem(world, x, y, z, 0, 0);
         }

         return true;
      } else if (tool != IToolable.ToolType.SCREWDRIVER) {
         return false;
      } else {
         if (!world.isRemote) {
            int meta = world.getBlockMetadata(x, y, z);
            if (meta == 0) {
               world.setBlockMetadataWithNotify(x, y, z, 1, 3);
               player.addChatComponentMessage(ChatBuilder.start("[ Ignite On Break: Enabled ]").color(EnumChatFormatting.RED).flush());
            } else {
               world.setBlockMetadataWithNotify(x, y, z, 0, 3);
               player.addChatComponentMessage(ChatBuilder.start("[ Ignite On Break: Disabled ]").color(EnumChatFormatting.GOLD).flush());
            }
         }

         return true;
      }
   }
}
