package com.hbm.entity.missile;

import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.material.Mats;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.particle.helper.ExplosionCreator;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityMissileStealth extends EntityMissileBaseNT {
   public EntityMissileStealth(World world) {
      super(world);
   }

   public EntityMissileStealth(World world, float x, float y, float z, int a, int b) {
      super(world, x, y, z, a, b);
   }

   @Override
   public List<ItemStack> getDebris() {
      List<ItemStack> list = new ArrayList<>();
      list.add(new ItemStack(ModItems.bolt, 4, Mats.MAT_STEEL.id));
      return list;
   }

   @Override
   public ItemStack getMissileItemForInfo() {
      return new ItemStack(ModItems.missile_stealth);
   }

   @Override
   public boolean canBeSeenBy(Object radar) {
      return false;
   }

   @Override
   public void onMissileImpact(MovingObjectPosition mop) {
      this.explodeStandard(20.0F, 24, false);
      ExplosionCreator.composeEffectStandard(this.worldObj, this.posX, this.posY, this.posZ);
   }

   @Override
   public ItemStack getDebrisRareDrop() {
      return OreDictManager.DictFrame.fromOne(ModItems.powder_ash, ItemEnums.EnumAshType.MISC);
   }
}
