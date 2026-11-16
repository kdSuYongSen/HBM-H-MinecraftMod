package com.hbm.entity.mob;

import com.hbm.items.ModItems;
import com.hbm.tileentity.machine.TileEntityTesla;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.world.World;

public class EntityTeslaCrab extends EntityCyberCrab {
   public List<double[]> targets = new ArrayList<>();

   public EntityTeslaCrab(World p_i1733_1_) {
      super(p_i1733_1_);
      this.setSize(0.75F, 1.25F);
      this.ignoreFrustumCheck = true;
   }

   @Override
   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(10.0);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.5);
   }

   public void onLivingUpdate() {
      this.targets = TileEntityTesla.zap(this.worldObj, this.posX, this.posY + 1.0, this.posZ, 3.0, this);
      super.onLivingUpdate();
   }

   protected void dropRareDrop(int p_70600_1_) {
      this.dropItem(ModItems.coil_copper, 1);
   }
}
