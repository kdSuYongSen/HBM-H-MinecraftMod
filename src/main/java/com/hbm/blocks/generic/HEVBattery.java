package com.hbm.blocks.generic;

import api.hbm.energymk2.IBatteryItem;
import com.hbm.items.armor.ArmorFSB;
import com.hbm.items.armor.ArmorFSBPowered;
import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class HEVBattery extends Block {
   public static int renderID = RenderingRegistry.getNextAvailableRenderId();

   public HEVBattery(Material mat) {
      super(mat);
   }

   public int getRenderType() {
      return renderID;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
      float f = 0.0625F;
      this.setBlockBounds(6.0F * f, 0.0F, 6.0F * f, 10.0F * f, 6.0F * f, 10.0F * f);
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      float f = 0.0625F;
      this.setBlockBounds(6.0F * f, 0.0F, 6.0F * f, 10.0F * f, 6.0F * f, 10.0F * f);
      return AxisAlignedBB.getBoundingBox(x + this.minX, y + this.minY, z + this.minZ, x + this.maxX, y + this.maxY, z + this.maxZ);
   }

   public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (world.isRemote) {
         return true;
      } else if (player.isSneaking()) {
         return false;
      } else {
         if (ArmorFSB.hasFSBArmorIgnoreCharge(player) && player.inventory.armorInventory[3].getItem() instanceof ArmorFSBPowered) {
            for (ItemStack st : player.inventory.armorInventory) {
               if (st != null && st.getItem() instanceof IBatteryItem) {
                  long maxcharge = ((IBatteryItem)st.getItem()).getMaxCharge(st);
                  long charge = ((IBatteryItem)st.getItem()).getCharge(st);
                  long newcharge = Math.min(charge + 150000L, maxcharge);
                  ((IBatteryItem)st.getItem()).setCharge(st, newcharge);
               }
            }

            world.playSoundAtEntity(player, "hbm:item.battery", 1.0F, 1.0F);
            world.setBlock(x, y, z, Blocks.air, 0, 3);
         }

         return true;
      }
   }
}
