package com.hbm.blocks.network;

import com.hbm.items.ModItems;
import java.util.Random;
import net.minecraft.item.Item;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class BlockConveyorExpress extends BlockConveyorBendable {
   @Override
   public Vec3 getTravelLocation(World world, int x, int y, int z, Vec3 itemPos, double speed) {
      return super.getTravelLocation(world, x, y, z, itemPos, speed * 3.0);
   }

   public Item getItemDropped(int meta, Random rand, int fortune) {
      return ModItems.conveyor_wand;
   }

   public int damageDropped(int meta) {
      return 1;
   }
}
